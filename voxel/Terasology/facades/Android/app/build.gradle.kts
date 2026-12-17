plugins {
    id("com.android.application")
}

// The desktop engine graph brings both FindBugs' annotations jar and jsr305; each defines several of the same
// javax.annotation types. Keep jsr305 and drop the duplicate legacy artifact for Android dexing.
configurations.configureEach {
    exclude(group = "com.google.code.findbugs", module = "annotations")
}

android {
    namespace = "org.terasology.android"
    compileSdk = 35

    defaultConfig {
        applicationId = "org.terasology.android"
        minSdk = 23
        targetSdk = 34
        versionCode = 1
        versionName = "0.1.0-probe"
    }

    buildTypes {
        debug {
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
        }
        release {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    // Link and package the real engine project. MainActivity still does not initialize it or provide Android systems;
    // that remains a later rendering/runtime milestone rather than an implied game-ready integration.
    implementation("org.terasology.engine:engine:5.4.0-SNAPSHOT")

    testImplementation("junit:junit:4.13.2")
}
