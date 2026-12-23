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
        implementation(libs.compose.runtime)
        implementation(libs.compose.ui)
    }
}
