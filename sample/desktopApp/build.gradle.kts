/*
 * Created by Muhamad Syafii
 * 23/12/2026 - muhamadsyafii4@gmail.com
 * Copyright (c) 2026.
 * All Rights Reserved
 */

import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    id("org.jetbrains.kotlin.jvm")
    id("lytorbit.compose")
}

dependencies {
    implementation(project(":sample:composeApp"))
    implementation(libs.compose.ui)
    runtimeOnly(compose.desktop.currentOs)
    implementation(libs.kotlinx.coroutinesSwing)
}

compose.desktop.application {
    mainClass = "io.github.muhamadsyafii.lytorbit.MainKt"
    nativeDistributions {
        targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb)
        packageName = "io.github.muhamadsyafii.lytorbit"
        packageVersion = "1.0.0"
        modules("java.net.http", "jdk.crypto.ec")
    }
}
