import com.android.build.gradle.internal.tasks.factory.dependsOn
import de.undercouch.gradle.tasks.download.Download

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

tasks.named("openApiGenerate").dependsOn("downloadMotisApi")

openApiGenerate {
	configOptions.set(
		mapOf(
			"library" to "multiplatform",
			"dateLibrary" to "kotlinx-datetime"
		)
	)
	generatorName.set("kotlin")
	inputSpec.set("${layout.buildDirectory.get()}/motis2_openapi.yml")
	outputDir.set("${layout.buildDirectory.get()}/generated")
	apiPackage.set("xyz.apiote.bimba.czwek.shared.api.transitous.api")
	invokerPackage.set("xyz.apiote.bimba.czwek.shared.api.transitous.invoker")
	modelPackage.set("xyz.apiote.bimba.czwek.shared.api.transitous.model")
}

tasks.named("compileAndroidMain").dependsOn("openApiGenerate")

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

	// For iOS targets, this is also where you should
	// configure native binary output. For more information, see:
	// https://kotlinlang.org/docs/multiplatform-build-native-binaries.html#build-xcframeworks

	// A step-by-step guide on how to include this library in an XCode
	// project can be found here:
	// https://developer.android.com/kotlin/multiplatform/migrate
	val xcfName = "sharedKit"

	iosX64 {
		binaries.framework {
			baseName = xcfName
		}
	}

	iosArm64 {
		binaries.framework {
			baseName = xcfName
		}
	}

	iosSimulatorArm64 {
		binaries.framework {
			baseName = xcfName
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
			dependencies { }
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
				// Add iOS-specific dependencies here. This a source set created by Kotlin Gradle
				// Plugin (KGP) that each specific iOS target (e.g., iosX64) depends on as
				// part of KMP’s default source set hierarchy. Note that this source set depends
				// on common by default and will correctly pull the iOS artifacts of any
				// KMP dependencies declared in commonMain.
			}
		}

		linuxMain {
			dependencies {

			}
		}
	}

}