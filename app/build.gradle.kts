plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.artcatalog"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.artcatalog"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        javaCompileOptions {
            annotationProcessorOptions {
                arguments += mapOf("room.schemaLocation" to "$projectDir/schemas")
            }
        }

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    // Важно для работы с картинками из галереи (Android 13+)
    buildFeatures {
        viewBinding = true
    }
}

dependencies {
    // Основные библиотеки Material и AndroidX
    implementation("com.squareup.picasso:picasso:2.8")
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)

    // RecyclerView + CardView + Coordinator
    implementation("androidx.recyclerview:recyclerview:1.3.2")
    implementation("androidx.cardview:cardview:1.0.0")
    implementation("androidx.coordinatorlayout:coordinatorlayout:1.3.0")

    // Room (база данных)
    implementation("androidx.room:room-runtime:2.6.1")
    annotationProcessor("androidx.room:room-compiler:2.6.1")

    // Picasso для загрузки картинок (если используешь URL)
    implementation("com.squareup.picasso:picasso:2.8")

    // Для выбора фото из галереи (Activity Result API)
    implementation("androidx.activity:activity:1.9.2")

    // Тесты
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
}