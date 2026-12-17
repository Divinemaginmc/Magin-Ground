pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven {
            name = "Terasology Artifactory"
            url = uri("https://artifactory.terasology.io/artifactory/virtual-repo-live")
        }
    }
}

// Resolve the Android app's engine dependency from this checkout rather than a released desktop artifact.
includeBuild("../..") {
    dependencySubstitution {
        substitute(module("org.terasology.engine:engine")).using(project(":engine"))
    }
}

rootProject.name = "TerasologyAndroidPort"
include(":app")
