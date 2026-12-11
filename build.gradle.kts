// SPDX-FileCopyrightText: Adam Evyčędo
//
// SPDX-License-Identifier: GPL-3.0-or-later

// Top-level build file where you can add configuration options common to all subprojects/modules.
plugins {
    id("com.android.application") version "9.5.3" apply false
    id("com.android.library") version "9.5.3" apply false
    id("org.openapi.generator") version "7.28.0" apply false
    id("de.undercouch.download") version "5.7.0" apply false
    kotlin("jvm") version "2.3.20" apply false
    kotlin("plugin.parcelize") version "2.3.20" apply false
    kotlin("plugin.serialization") version "2.3.20" apply false
    id("org.jetbrains.kotlin.multiplatform") version "2.5.0" apply false
    id("com.android.kotlin.multiplatform.library") version "9.5.3" apply false
    id("com.android.lint") version "9.5.3" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.5.0" apply false
}
