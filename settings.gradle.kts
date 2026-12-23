/*
 * Created by Muhamad Syafii
 * 23/12/2026 - muhamadsyafii4@gmail.com
 * Copyright (c) 2026.
 * All Rights Reserved
 */

pluginManagement {
    includeBuild("build-logic")
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

dependencyResolutionManagement {
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
    }
}

rootProject.name = "Lytorbit"
include(":core:domain", ":core:utils", ":core:data")
include(":lytorbit-core", ":lytorbit-compose")
project(":lytorbit-compose").projectDir = file("ui/compose")
include(":sample:composeApp", ":sample:androidApp", ":sample:desktopApp", ":sample:webApp")

include(":lytorbit-android-xml")
project(":lytorbit-android-xml").projectDir = file("ui/android-xml")
