/*
 * Created by Muhamad Syafii
 * 23/12/2026 - muhamadsyafii4@gmail.com
 * Copyright (c) 2026.
 * All Rights Reserved
 */

plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.plugin.compose")
    id("lytorbit.publishing")
}

android {
    namespace = "io.github.muhamadsyafii.lytorbit.xml"
    compileSdk = libs.versions.android.compileSdk.get().toInt()
    defaultConfig { minSdk = libs.versions.android.minSdk.get().toInt() }
    buildFeatures { compose = true }
}

kotlin { explicitApi() }

dependencies { api(project(":lytorbit-compose")) }
