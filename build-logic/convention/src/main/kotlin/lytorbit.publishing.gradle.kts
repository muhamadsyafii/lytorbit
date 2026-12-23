/*
 * Created by Muhamad Syafii
 * 23/12/2026 - muhamadsyafii4@gmail.com
 * Copyright (c) 2026.
 * All Rights Reserved
 */

plugins {
    id("com.vanniktech.maven.publish")
}

val artifact = "lytorbit-" + project.name.removePrefix("lytorbit-")
val repositoryUrl = "https://github.com/muhamadsyafii/lytorbit"
group = providers.gradleProperty("GROUP").get()
version = providers.gradleProperty("VERSION_NAME").get()

mavenPublishing {
    coordinates(artifactId = artifact)
    if (providers.gradleProperty("centralRelease").orNull == "true") {
        publishToMavenCentral()
        signAllPublications()
    }
    pom {
        name.set(artifact)
        url.set(repositoryUrl)
        licenses {
            license {
                name.set("The Apache License, Version 2.0")
                url.set("https://www.apache.org/licenses/LICENSE-2.0.txt")
                distribution.set("repo")
            }
        }
        developers {
            developer {
                id.set("muhamadsyafii")
                name.set("Muhamad Syafii")
                email.set("muhamadsyafii4@gmail.com")
                url.set("https://github.com/muhamadsyafii")
            }
        }
        scm {
            url.set(repositoryUrl)
            connection.set("scm:git:$repositoryUrl.git")
            developerConnection.set("scm:git:ssh://git@github.com/muhamadsyafii/lytorbit.git")
        }
    }
}
