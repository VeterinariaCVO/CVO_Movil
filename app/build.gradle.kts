plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.example.cvo_movil"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.cvo_movil"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    kotlinOptions {
        jvmTarget = "11"
    }

    buildFeatures {
        compose = true
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.04.01")
    implementation(composeBom)
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.activity:activity-compose:1.9.0")

    // dependencias de Navigation es como el vue-router
    implementation("androidx.navigation:navigation-compose:2.7.7")

    // dependencias de ViewModel es como el Pinia de vue
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.7.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.7.0")

    // dependencias de Retrofit es el ApiUseFetch del proyecto Vue en este caso Retrofit hace las peticiones al backend y el  Gson convierte el JSON a objetos Kotlin automáticamente.
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")

    // OkHttp
    //  dependencias de OkHttp es el motor debajo de Retrofit — como el fetch nativo del browser practicamente el interceptor es como tener el Network tab de DevTools en Logcat.
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")

    // dependencias de Coil (imágenes) carga imágenes desde URLs de forma asíncrona y lo usaremos para mostrar fotos de mascotas y perfileses lo mismo que poner <img :src="url"> en Vue pero para Android.
    implementation("io.coil-kt:coil-compose:2.6.0")

    // dependencias de SharedPreferences para mayor seguridad pero en este caso no la vamos a usar
    //implementation("androidx.security:security-crypto:1.1.0-alpha06")

    //  dependencias de Coroutines aqui permite hacer operaciones asíncronas sin bloquear la UI es lo mismo a async/await de JavaScript
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.0")

    implementation("androidx.core:core-ktx:1.13.0")
    testImplementation("junit:junit:4.13.2")
    debugImplementation("androidx.compose.ui:ui-tooling")
}