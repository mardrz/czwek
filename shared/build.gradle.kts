// SPDX-FileCopyrightText: Adam Evyčędo
//
// SPDX-License-Identifier: GPL-3.0-or-later

plugins {
	id("org.jetbrains.kotlin.multiplatform")
	id("com.android.kotlin.multiplatform.library")
	id("com.android.lint")
}

kotlin {
	android {
		namespace = "xyz.apiote.bimba.czwek.shared"
		compileSdk {
			version = release(37)
		}
		minSdk = 24

		withHostTestBuilder {
		}

		withDeviceTestBuilder {
			sourceSetTreeName = "test"
		}.configure {
			instrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
		}
	}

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

	sourceSets {
		commonMain {
			dependencies {
				implementation("org.jetbrains.kotlin:kotlin-stdlib:2.4.21")
			}
		}

		commonTest {
			dependencies {
				implementation("org.jetbrains.kotlin:kotlin-test:2.3.20")
			}
		}

		androidMain {
			dependencies {
			}
		}

		getByName("androidDeviceTest") {
			dependencies {
				implementation("androidx.test.ext:junit:1.3.0")
				implementation("androidx.test:core:1.7.0")
				implementation("androidx.test:runner:1.7.0")
			}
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
	}

}