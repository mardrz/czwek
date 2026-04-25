// SPDX-FileCopyrightText: Adam Evyčędo
//
// SPDX-License-Identifier: GPL-3.0-or-later

// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    id("com.android.application") version "9.1.0" apply false
    id("com.android.library") version "9.1.0" apply false
    id("org.openapi.generator") version "7.21.0" apply false
    id("de.undercouch.download") version "5.7.0" apply false
    kotlin("android") version "2.3.20" apply false
    kotlin("jvm") version "2.3.20" apply false
    kotlin("plugin.parcelize") version "2.3.20" apply false
    kotlin("plugin.serialization") version "2.3.20" apply false
}
