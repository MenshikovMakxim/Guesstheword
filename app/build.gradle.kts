plugins {
    alias(libs.plugins.android.application)
}

    android {
    namespace = "com.example.guesstheword"
        compileSdk {
            version = release(37)
        }

        defaultConfig {
      applicationId = "com.example.guesstheword"
    minSdk = 24
    targetSdk = 37
    versionCode = 1
    versionName = "1.0"

      testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
          release {
              optimization {
                  enable = true
                  packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
              }
          }
      }
        compileOptions {
            sourceCompatibility = JavaVersion.VERSION_11
            targetCompatibility = JavaVersion.VERSION_11
        }
    }

  dependencies {
      implementation(libs.androidx.runtime)
      implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.10.2")
      implementation(libs.androidx.appcompat)
      implementation(libs.androidx.core.ktx)
      implementation(libs.material)
      testImplementation(libs.junit)
      androidTestImplementation(libs.androidx.espresso.core)
      androidTestImplementation(libs.androidx.junit)
  }