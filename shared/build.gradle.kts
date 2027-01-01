import com.android.build.gradle.internal.tasks.factory.dependsOn
import de.undercouch.gradle.tasks.download.Download
import org.jetbrains.kotlin.gradle.plugin.mpp.apple.XCFramework
import org.jetbrains.kotlin.gradle.tasks.KotlinCompilationTask

// SPDX-FileCopyrightText: Adam Evyčędo
//
// SPDX-License-Identifier: GPL-3.0-or-later

plugins {
	id("org.jetbrains.kotlin.multiplatform")
	id("com.android.kotlin.multiplatform.library")
	id("com.android.lint")
	id("org.openapi.generator")
	id("de.undercouch.download")
	kotlin("plugin.serialization")
}

tasks.register<Download>("downloadMotisApi") {
	description = "Download MOTIS OpenAPI spec"
	src("https://raw.githubusercontent.com/motis-project/motis/refs/tags/v2.11.4/openapi.yaml")
	dest("${layout.buildDirectory.get()}/motis2_openapi.yml")
	overwrite(false)
}

/**
 * OpenStreetMap IDs do not fit in 32 bits, but the specification declares them as plain integers.
 * Without this, every response with walking steps near a recent OSM node fails to decode.
 */
val patchMotisApi = tasks.register("patchMotisApi") {
	description = "Mark OpenStreetMap IDs in the MOTIS specification as 64-bit"
	dependsOn("downloadMotisApi")
	val original = layout.buildDirectory.file("motis2_openapi.yml")
	val patched = layout.buildDirectory.file("motis2_openapi_patched.yml")
	inputs.file(original)
	outputs.file(patched)
	doLast {
		val osmId = Regex("""^( +)(osmWay|fromOsmNode|toOsmNode):\n( +description: .*\n)? +type: integer\n""", RegexOption.MULTILINE)
		val text = original.get().asFile.readText()
		check(osmId.findAll(text).count() == 3) { "OpenStreetMap ID fields changed in the MOTIS specification" }
		patched.get().asFile.writeText(
			osmId.replace(text) { "${it.value}${it.groupValues[1]}  format: int64\n" }
		)
	}
}

tasks.named("openApiGenerate").dependsOn(patchMotisApi)

openApiGenerate {
	configOptions.set(
		mapOf(
			"library" to "multiplatform",
			"dateLibrary" to "kotlinx-datetime"
		)
	)
	generatorName.set("kotlin")
	inputSpec.set("${layout.buildDirectory.get()}/motis2_openapi_patched.yml")
	outputDir.set("${layout.buildDirectory.get()}/generated")
	packageName.set("xyz.apiote.bimba.czwek.shared.api.transitous")
	apiPackage.set("xyz.apiote.bimba.czwek.shared.api.transitous.api")
	invokerPackage.set("xyz.apiote.bimba.czwek.shared.api.transitous.invoker")
	modelPackage.set("xyz.apiote.bimba.czwek.shared.api.transitous.model")
}

/**
 * Keeps the generated client out of the Objective-C header: its suspend functions have no @Throws,
 * so any failure there would terminate an iOS app, and its class names clash with the domain models.
 */
tasks.named("openApiGenerate") {
	val sources = layout.buildDirectory.dir("generated/src/main/kotlin")
	doLast {
		val declaration = Regex(
			"""^(?=(?:(?:data|open|enum|abstract|sealed) )*(?:class|interface|object) |(?:inline |suspend )*fun |va[lr] )""",
			RegexOption.MULTILINE
		)
		val hidden = "@OptIn(kotlin.experimental.ExperimentalObjCRefinement::class)\n@kotlin.native.HiddenFromObjC\n"
		sources.get().asFile.walk().filter { it.extension == "kt" }.forEach { file ->
			file.writeText(declaration.replace(file.readText(), hidden))
		}
	}
}

tasks.withType<KotlinCompilationTask<*>>().configureEach {
	dependsOn("openApiGenerate")
}

tasks.matching {
	it.name.endsWith("SourcesJar") || it.name.startsWith("lintAnalyze") ||
			it.name.startsWith("generate") && it.name.contains("Lint")
}.configureEach { dependsOn("openApiGenerate") }

kotlin {
	android {
		namespace = "xyz.apiote.bimba.czwek.shared"
		compileSdk {
			version = release(37) {
				minorApiLevel = 2
			}
		}
		minSdk = 26

		withHostTestBuilder { }

		withDeviceTestBuilder {
			sourceSetTreeName = "test"
		}.configure {
			instrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
		}
	}

//	sourceSets {
//		getByName("main") {
//			kotlin.directories.add("${layout.buildDirectory.get()}/generated/src/main/kotlin")
//		}
//	}

	val frameworkName = "sharedKit"
	val xcFramework = XCFramework(frameworkName)

	listOf(iosX64(), iosArm64(), iosSimulatorArm64()).forEach { target ->
		target.binaries.framework {
			baseName = frameworkName
			isStatic = true
			binaryOption("bundleId", "xyz.apiote.bimba.czwek.shared")
			binaryOption("objcExportSuspendFunctionLaunchThreadRestriction", "none")
			xcFramework.add(this)
		}
	}

	linuxX64 { }

	linuxArm64 { }

	sourceSets {
		commonMain {
			kotlin.srcDir(layout.buildDirectory.dir("generated/src/main/kotlin"))
			dependencies {
				implementation("org.jetbrains.kotlin:kotlin-stdlib:2.5.0")
				implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.13.0")
				implementation(ktorLibs.client.core)
				implementation(ktorLibs.client.contentNegotiation)
				implementation(ktorLibs.serialization.kotlinx.json)
				implementation("io.github.aughtone:openlocationcode:0.0.1-alpha3")
				implementation("org.jetbrains.kotlinx:kotlinx-datetime:0.9.1")
			}
		}

		commonTest {
			dependencies {
				implementation(kotlin("test"))
				implementation(ktorLibs.client.mock)
				implementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.11.0")
			}
		}

		androidMain {
			dependencies {
				implementation("androidx.annotation:annotation:1.11.0")
			}
		}

		getByName("androidDeviceTest") {
			dependencies { }
		}

		iosMain {
			dependencies {
				implementation(ktorLibs.client.darwin)
			}
		}

		linuxMain {
			dependencies {
				implementation(ktorLibs.client.curl)
			}
		}
	}

}