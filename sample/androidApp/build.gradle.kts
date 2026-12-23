/*
 * Created by Muhamad Syafii
 * 23/12/2026 - muhamadsyafii4@gmail.com
 * Copyright (c) 2026.
 * All Rights Reserved
 */

plugins {
    id("lytorbit.android-application")
}

android {
    namespace = "io.github.muhamadsyafii.lytorbit"
    defaultConfig {
        applicationId = "io.github.muhamadsyafii.lytorbit"
        versionCode = 1
        versionName = "1.0"
    }
    buildTypes.named("release") {
        proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
    }
}

dependencies {
    implementation(project(":sample:composeApp"))
    implementation(libs.androidx.activity.compose)
    implementation(libs.compose.uiToolingPreview)
    debugImplementation(libs.compose.uiTooling)
}
