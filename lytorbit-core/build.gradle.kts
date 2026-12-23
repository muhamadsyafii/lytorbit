/*
 * Created by Muhamad Syafii
 * 23/12/2026 - muhamadsyafii4@gmail.com
 * Copyright (c) 2026.
 * All Rights Reserved
 */

plugins {
    id("lytorbit.kmp-library")
    id("lytorbit.publishing")
}

kotlin {
    sourceSets.commonMain.dependencies {
        api(project(":core:domain"))
        api(project(":core:utils"))
        api(libs.kotlinx.coroutines.core)
    }
    sourceSets.commonTest.dependencies { implementation(libs.kotlinx.coroutines.test) }
}
