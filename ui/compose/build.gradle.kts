/*
 * Created by Muhamad Syafii
 * 23/12/2026 - muhamadsyafii4@gmail.com
 * Copyright (c) 2026.
 * All Rights Reserved
 */

plugins {
    id("lytorbit.kmp-library")
    id("lytorbit.compose")
    id("lytorbit.publishing")
}

kotlin {
    sourceSets.commonMain.dependencies {
        api(project(":lytorbit-core"))
        api(libs.compose.runtime)
        api(libs.compose.ui)
        api(libs.compose.foundation)
        implementation(libs.coil.compose)
        implementation(libs.coil.network)
        implementation(libs.lifecycle.compose)
    }
    sourceSets.androidMain.dependencies { implementation(libs.ktor.android) }
    sourceSets.jvmMain.dependencies { implementation(libs.ktor.desktop) }
    sourceSets.jvmTest.dependencies { runtimeOnly(compose.desktop.currentOs) }
    sourceSets.iosMain.dependencies { implementation(libs.ktor.apple) }
    sourceSets.webMain.dependencies { implementation(libs.ktor.browser) }
}
