plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.upds.studyplan"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.upds.studyplan"
        minSdk = 26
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

    buildFeatures {
        viewBinding = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    // UI Base oficial (AndroidX + Material 3)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.recyclerview)
    implementation(libs.material)

    // Persistencia local SQLite con Room (Offline-First)
    implementation(libs.androidx.room.runtime)
    annotationProcessor(libs.androidx.room.compiler)

    // Arquitectura MVVM (ViewModel + LiveData)
    implementation(libs.androidx.lifecycle.viewmodel)
    implementation(libs.androidx.lifecycle.livedata)

    // Navegación Single-Activity (NavGraph + BottomNavigationView)
    implementation(libs.androidx.navigation.fragment)
    implementation(libs.androidx.navigation.ui)

    // Pruebas unitarias e instrumentadas
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
}
