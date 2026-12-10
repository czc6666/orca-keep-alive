plugins {
    id("com.android.application")
}

android {
    namespace = "dev.czc.orcakeepalive"
    compileSdk = 35

    defaultConfig {
        applicationId = "dev.czc.orcakeepalive"
        minSdk = 26
        targetSdk = 35
        versionCode = 2
        versionName = "1.1.0"
    }

    flavorDimensions += "mode"
    productFlavors {
        create("headless") {
            dimension = "mode"
        }
        create("launcher") {
            dimension = "mode"
        }
    }

    signingConfigs {
        create("release") {
            val ks = rootProject.file("release.jks")
            if (ks.exists()) {
                storeFile = ks
                storePassword = System.getenv("KS_PASS") ?: "orcakeepalive"
                keyAlias = "orcakeepalive"
                keyPassword = System.getenv("KS_PASS") ?: "orcakeepalive"
                enableV1Signing = true
                enableV2Signing = true
                enableV3Signing = true
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            isShrinkResources = false
            val relSigning = signingConfigs.findByName("release")
            if (relSigning?.storeFile?.exists() == true) {
                signingConfig = relSigning
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    compileOnly("de.robv.android.xposed:api:82")
}
