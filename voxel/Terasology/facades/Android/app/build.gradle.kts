plugins {
    id("com.android.application")
}

android {
    namespace = "org.terasology.android"
    compileSdk = 35

    sourceSets {
        getByName("main").java.srcDir("../../../platform-api/src/main/java")
    }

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
    testImplementation("junit:junit:4.13.2")
}
