import com.android.build.api.variant.ResValue
import com.android.build.gradle.internal.tasks.factory.dependsOn
import com.android.build.gradle.tasks.ExtractDeepLinksTask
import com.android.build.gradle.tasks.MergeResources
import de.undercouch.gradle.tasks.download.Download
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

// SPDX-FileCopyrightText: Adam Evyčędo
// SPDX-License-Identifier: GPL-3.0-or-later

plugins {
	id("com.android.application")
	kotlin("plugin.parcelize")
	kotlin("plugin.serialization")
	id("org.openapi.generator")
	id("de.undercouch.download")
	id("org.jetbrains.kotlin.plugin.compose")
}

android {
	namespace = "xyz.apiote.bimba.czwek"
	// NOTE apksigner with `--alignment-preserved` https://gitlab.com/fdroid/fdroiddata/-/issues/3299#note_1989808414
	compileSdk {
		version = release(37) {
			minorApiLevel = 2
		}
	}
	buildToolsVersion = "37.0.0"

	defaultConfig {
		applicationId = "xyz.apiote.bimba.czwek"
		minSdk = 26
		targetSdk = 37
		versionCode = 48
		versionName = "3.99"

		testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
		manifestPlaceholders["appAuthRedirectScheme"] = "bimba"
	}

	androidResources {
		@Suppress("UnstableApiUsage")
		localeFilters.addAll(
			listOf(
				"ar",
				"de",
				"en",
				"en-rGB",
				"en-rUS",
				"es",
				"et",
				"fr",
				"it",
				"pl",
				"ru",
				"ta",
				"tr",
			)
		)
	}

	buildTypes {
		getByName("release") {
			isMinifyEnabled = false
			proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
		}
	}

	compileOptions {
		sourceCompatibility = JavaVersion.VERSION_21
		targetCompatibility = JavaVersion.VERSION_21
		isCoreLibraryDesugaringEnabled = true
	}

	buildFeatures {
		viewBinding = true
		resValues = true
		compose = true
	}

	sourceSets {
		getByName("main") {
			kotlin.directories.add("${layout.buildDirectory.get()}/generated/src/main/kotlin")
		}
	}
}

androidComponents {
	onVariants { variant ->
		variant.resValues.put(
			variant.makeResValueKey("string", "applicationId"),
			ResValue(variant.applicationId.get())
		)
	}
}

tasks.register<Download>("downloadFile") {
	description = "Download MOTIS OpenAPI spec"
	src("https://bimba.app/transitous/openapi-20251003.yml")
	dest("${layout.buildDirectory.get()}/motis2.yml")
	overwrite(false)
}

tasks.register<Exec>("lintReuse") {
	description = "Lint Reuse"
	commandLine("reuse", "lint")
}

afterEvaluate {
	tasks.named("preDebugBuild").dependsOn("lintReuse")
	tasks.named("compileDebugNavigationResources").dependsOn("openApiGenerate")
	tasks.named("compileReleaseNavigationResources").dependsOn("openApiGenerate")

	tasks.named("processDebugNavigationResources").dependsOn(":shared:openApiGenerate")
	tasks.named("processReleaseNavigationResources").dependsOn(":shared:openApiGenerate")
}

tasks.named("openApiGenerate").dependsOn("downloadFile")

openApiGenerate {
	generatorName.set("kotlin")
	inputSpec.set("${layout.buildDirectory.get()}/motis2.yml")
	outputDir.set("${layout.buildDirectory.get()}/generated")
	apiPackage.set("xyz.apiote.bimba.czwek.api.transitous.api")
	invokerPackage.set("xyz.apiote.bimba.czwek.api.transitous.invoker")
	modelPackage.set("xyz.apiote.bimba.czwek.api.transitous.model")
}

tasks.withType<KotlinCompile> {
	dependsOn("openApiGenerate")
}
tasks.withType<MergeResources> {
	dependsOn("openApiGenerate")
}
tasks.withType<ExtractDeepLinksTask> {
	dependsOn("openApiGenerate")
}

dependencies {
	implementation(platform("androidx.compose:compose-bom:2026.12.00"))
	implementation("androidx.compose.foundation:foundation:1.14.0-alpha02")
	implementation("androidx.activity:activity-compose:1.13.0")
	implementation("androidx.compose.material3:material3-adaptive-navigation-suite:1.5.0")
	implementation("androidx.compose.material3:material3:1.5.0")
	implementation("androidx.core:core-ktx:1.19.1")
	implementation("androidx.appcompat:appcompat:1.8.0")
	implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.11.1")
	implementation("androidx.navigation:navigation-compose:2.10.2")
	implementation("com.google.android.material:material:1.14.0")
	implementation("androidx.constraintlayout:constraintlayout:2.2.2")
	implementation("androidx.lifecycle:lifecycle-livedata-ktx:2.11.1")
	implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.11.1")
	implementation("androidx.navigation:navigation-fragment-ktx:2.10.2")
	implementation("androidx.navigation:navigation-ui-ktx:2.10.2")
	implementation("androidx.legacy:legacy-support-v4:1.0.0")
	implementation("androidx.core:core-splashscreen:1.2.0")
	implementation("com.google.openlocationcode:openlocationcode:1.0.4")
	implementation("org.osmdroid:osmdroid-android:6.1.20")
	implementation("androidx.activity:activity-ktx:1.13.0")
	implementation("androidx.activity:activity:1.13.0")
	implementation("com.otaliastudios:zoomlayout:1.9.0")
	implementation("dev.bandb.graphview:graphview:0.8.1")
	implementation("org.jetbrains.kotlinx:kotlinx-serialization-core:1.13.0")
	implementation("com.github.jershell:kbson:0.5.0")
	implementation("androidx.preference:preference-ktx:1.2.1")
	implementation("androidx.work:work-runtime-ktx:2.12.0")
	implementation("com.github.doyaaaaaken:kotlin-csv-jvm:1.10.0")
	implementation("com.google.guava:guava:33.8.0-android")
	implementation("ch.acra:acra-http:5.14.2")
	implementation("ch.acra:acra-notification:5.14.2")
	implementation("com.squareup.okhttp3:okhttp:5.5.1")
	implementation("com.squareup.moshi:moshi-kotlin:1.15.2")
	implementation("net.openid:appauth:0.11.1")
	implementation("com.auth0.android:jwtdecode:2.1.0")
	implementation("androidx.fragment:fragment-ktx:1.9.1")
	implementation("org.minidns:minidns-hla:1.1.3")
	implementation("io.ktor:ktor-client-core:3.6.2")
	implementation("io.ktor:ktor-client-websocket:1.1.4")
	implementation("io.ktor:ktor-client-cio:3.6.2")
	implementation("net.orandja.obor:obor:2.1.3")
	implementation("com.ibm.icu:icu4j:79.1")
	implementation("org.maplibre.compose:maplibre-compose:0.22.0")
//	implementation("org.maplibre.compose:maplibre-compose-runtime-vulkan-android:0.21.0")
	implementation("org.maplibre.compose:maplibre-compose-material3:0.22.0")
	implementation("org.maplibre.compose:location:0.22.0")
	implementation("org.jetbrains.kotlinx:kotlinx-datetime:0.9.1")

	debugImplementation("androidx.compose.ui:ui-tooling:1.13.1")

	coreLibraryDesugaring("com.android.tools:desugar_jdk_libs:2.1.5")

	testImplementation("junit:junit:4.13.2")

	androidTestImplementation("androidx.test.ext:junit:1.3.0")
	androidTestImplementation("androidx.test.espresso:espresso-core:3.7.0")

	implementation(project(":shared"))
}
