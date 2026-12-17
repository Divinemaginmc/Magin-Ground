plugins {
    id("com.android.application")
}

// Match engine dependency resolution for the isolated Android consumer: the FindBugs annotations jar duplicates
// jsr305's javax.annotation types, and upstream Reflections conflicts with Terasology's patched fork.
configurations.configureEach {
    exclude(group = "com.google.code.findbugs", module = "annotations")
    resolutionStrategy.dependencySubstitution {
        substitute(module("org.reflections:reflections"))
            .using(module("org.terasology:reflections:0.9.12-MB"))
    }
}

android {
    namespace = "org.terasology.android"
    compileSdk = 35

    defaultConfig {
        applicationId = "org.terasology.android"
        // Engine runtime dependencies require framework APIs available from Android 8.0 / API 26.
        minSdk = 26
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

    packaging {
        resources {
            // Preserve and combine Gestalt's per-jar class indexes into the APK's single runtime classpath.
            merges += "META-INF/gestalt-indexes-present"
            merges += "META-INF/subtypes/**"
            merges += "META-INF/annotations/**"
            // ServiceLoader needs all providers when jars contribute the same service descriptor.
            merges += "META-INF/services/**"
            // Preserve duplicate third-party license/notice metadata from the bundled dependencies.
            merges += "META-INF/AL2.0"
            merges += "META-INF/LGPL2.1"
            merges += "META-INF/DEPENDENCIES"
            merges += "META-INF/NOTICE*"
            merges += "META-INF/LICENSE*"
            // Netty contributes this version inventory from several core modules and native classifiers.
            merges += "META-INF/io.netty.versions.properties"
            // JVM JAR index metadata has no meaning in the Android DEX/APK class loader.
            excludes += "META-INF/INDEX.LIST"
        }
    }
}

dependencies {
    // Link and package the real engine project. MainActivity still does not initialize it or provide Android systems;
    // that remains a later rendering/runtime milestone rather than an implied game-ready integration.
    implementation("org.terasology.engine:engine:5.4.0-SNAPSHOT")

    testImplementation("junit:junit:4.13.2")
}
