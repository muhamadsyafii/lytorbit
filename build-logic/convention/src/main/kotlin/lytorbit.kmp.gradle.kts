/*
 * Created by Muhamad Syafii
 * 23/12/2026 - muhamadsyafii4@gmail.com
 * Copyright (c) 2026.
 * All Rights Reserved
 */

import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("org.jetbrains.kotlin.multiplatform")
    id("com.android.kotlin.multiplatform.library")
}

val catalog = extensions.getByType<VersionCatalogsExtension>().named("libs")
kotlin {
    iosArm64()
    iosSimulatorArm64()
    jvm()
    js { browser() }
    @OptIn(ExperimentalWasmDsl::class)
    wasmJs { browser() }
    android {
        namespace = "io.github.muhamadsyafii.lytorbit." + project.path.removePrefix(":").removePrefix("lytorbit-").replace(':', '.')
        compileSdk {
            version = release(catalog.findVersion("android-compileSdk").get().requiredVersion.toInt()) {
                minorApiLevel = catalog.findVersion("android-compileSdkMinor").get().requiredVersion.toInt()
            }
        }
        minSdk = catalog.findVersion("android-minSdk").get().requiredVersion.toInt()
        compilerOptions { jvmTarget = JvmTarget.JVM_11 }
        withHostTest {}
    }
    sourceSets.commonTest.dependencies { implementation(catalog.findLibrary("kotlin-test").get()) }
}
