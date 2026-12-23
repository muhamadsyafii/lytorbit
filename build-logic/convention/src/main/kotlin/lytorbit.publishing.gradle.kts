/*
 * Created by Muhamad Syafii
 * 23/12/2026 - muhamadsyafii4@gmail.com
 * Copyright (c) 2026.
 * All Rights Reserved
 */

plugins {
    id("com.vanniktech.maven.publish")
}

group = "io.github.muhamadsyafii"

mavenPublishing {
    coordinates(artifactId = "lytorbit-" + project.name.removePrefix("lytorbit-"))
}
