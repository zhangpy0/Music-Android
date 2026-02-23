plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
}

android {
    namespace = "top.zhangpy.music"
    compileSdk = 36

    defaultConfig {
        applicationId = "top.zhangpy.music"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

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
    buildFeatures {
        compose = true
    }
    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.15"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
//    kotlinOptions {
//        jvmTarget = "11"
//    }
    kotlin {
        compilerOptions {
            jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_11)
        }
    }
}


dependencies {
//    implementation(libs.androidx.core.ktx)
//    implementation(libs.androidx.appcompat)
//    implementation(libs.material)
//    implementation(libs.androidx.material3)
//    implementation(libs.androidx.navigation.compose)
//    implementation(libs.androidx.ui.tooling.preview)
//    testImplementation(libs.junit)
//    androidTestImplementation(libs.androidx.junit)
//    androidTestImplementation(libs.androidx.espresso.core)
//
//    // network
//
//    // https://mvnrepository.com/artifact/com.squareup.retrofit2/retrofit
//    implementation("com.squareup.retrofit2:retrofit:3.0.0")
//    // https://mvnrepository.com/artifact/com.squareup.retrofit2/converter-gson
//    implementation("com.squareup.retrofit2:converter-gson:3.0.0")
//    // https://mvnrepository.com/artifact/com.squareup.okhttp3/okhttp
//    implementation("com.squareup.okhttp3:okhttp:5.3.2")
//    // https://mvnrepository.com/artifact/com.squareup.okhttp3/logging-interceptor
//    implementation("com.squareup.okhttp3:logging-interceptor:5.3.2")
//    debugImplementation(libs.androidx.ui.tooling)
//
//    // database
//    val room_version = "2.8.4"
//
//    implementation("androidx.room:room-runtime:$room_version")
//
//    // If this project uses any Kotlin source, use Kotlin Symbol Processing (KSP)
//    // See Add the KSP plugin to your project
//    ksp("androidx.room:room-compiler:$room_version")
//
//    // If this project only uses Java source, use the Java annotationProcessor
//    // No additional plugins are necessary
//    annotationProcessor("androidx.room:room-compiler:$room_version")
//
//    // optional - Kotlin Extensions and Coroutines support for Room
//    implementation("androidx.room:room-ktx:$room_version")
//
////    // optional - RxJava2 support for Room
////    implementation("androidx.room:room-rxjava2:$room_version")
////
////    // optional - RxJava3 support for Room
////    implementation("androidx.room:room-rxjava3:$room_version")
////
////    // optional - Guava support for Room, including Optional and ListenableFuture
////    implementation("androidx.room:room-guava:$room_version")
//
//    // optional - Test helpers
//    testImplementation("androidx.room:room-testing:$room_version")
//
//    // optional - Paging 3 Integration
//    implementation("androidx.room:room-paging:$room_version")
//
//    // hilt
//    implementation("com.google.dagger:hilt-android:2.57.1")
//    ksp("com.google.dagger:hilt-android-compiler:2.57.1")
//    implementation("androidx.hilt:hilt-lifecycle-viewmodel-compose:1.3.0")
//
//    // gson
//    // https://mvnrepository.com/artifact/com.google.code.gson/gson
//    implementation("com.google.code.gson:gson:2.13.2")
//
//    // lifecycle
//    val lifecycle_version = "2.10.0"
//    val arch_version = "2.2.0"
//
//    // ViewModel
//    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:$lifecycle_version")
//    // ViewModel utilities for Compose
//    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:$lifecycle_version")
//    // LiveData
//    implementation("androidx.lifecycle:lifecycle-livedata-ktx:$lifecycle_version")
//    // Lifecycles only (without ViewModel or LiveData)
//    implementation("androidx.lifecycle:lifecycle-runtime-ktx:$lifecycle_version")
//    // Lifecycle utilities for Compose
//    implementation("androidx.lifecycle:lifecycle-runtime-compose:$lifecycle_version")
//
//    // Saved state module for ViewModel
//    implementation("androidx.lifecycle:lifecycle-viewmodel-savedstate:$lifecycle_version")
//
//    // ViewModel integration with Navigation3
//    implementation("androidx.lifecycle:lifecycle-viewmodel-navigation3:2.10.0")
//
//    // Annotation processor
//    ksp("androidx.lifecycle:lifecycle-compiler:$lifecycle_version")
//    // alternately - if using Java8, use the following instead of lifecycle-compiler
//    implementation("androidx.lifecycle:lifecycle-common-java8:$lifecycle_version")
//
//    // optional - helpers for implementing LifecycleOwner in a Service
//    implementation("androidx.lifecycle:lifecycle-service:$lifecycle_version")
//
//    // optional - ProcessLifecycleOwner provides a lifecycle for the whole application process
//    implementation("androidx.lifecycle:lifecycle-process:$lifecycle_version")
//
//    // optional - ReactiveStreams support for LiveData
//    implementation("androidx.lifecycle:lifecycle-reactivestreams-ktx:$lifecycle_version")
//
//    // optional - Test helpers for LiveData
//    testImplementation("androidx.arch.core:core-testing:$arch_version")
//
//    // optional - Test helpers for Lifecycle runtime
//    testImplementation ("androidx.lifecycle:lifecycle-runtime-testing:$lifecycle_version")
//
//    // media3
//    val media3_version = "1.9.0"
//
//    // For media playback using ExoPlayer
//    implementation("androidx.media3:media3-exoplayer:$media3_version")
//
//    // For DASH playback support with ExoPlayer
////    implementation("androidx.media3:media3-exoplayer-dash:$media3_version")
//    // For HLS playback support with ExoPlayer
////    implementation("androidx.media3:media3-exoplayer-hls:$media3_version")
//    // For SmoothStreaming playback support with ExoPlayer
//    implementation("androidx.media3:media3-exoplayer-smoothstreaming:$media3_version")
//    // For RTSP playback support with ExoPlayer
////    implementation("androidx.media3:media3-exoplayer-rtsp:$media3_version")
//    // For MIDI playback support with ExoPlayer (see additional dependency requirements in
//    // https://github.com/androidx/media/blob/release/libraries/decoder_midi/README.md)
////    implementation("androidx.media3:media3-exoplayer-midi:$media3_version")
//    // For ad insertion using the Interactive Media Ads SDK with ExoPlayer
////    implementation("androidx.media3:media3-exoplayer-ima:$media3_version")
//
//    // For loading data using the Cronet network stack
////    implementation("androidx.media3:media3-datasource-cronet:$media3_version")
//    // For loading data using the OkHttp network stack
//    implementation("androidx.media3:media3-datasource-okhttp:$media3_version")
//    // For loading data using librtmp
////    implementation("androidx.media3:media3-datasource-rtmp:$media3_version")
//
//    // For building media playback UIs using Compose
//    implementation("androidx.media3:media3-ui-compose:$media3_version")
//    // For building media playback UIs using Views
//    implementation("androidx.media3:media3-ui:$media3_version")
//    // For building media playback UIs using Jetpack Compose
//    implementation("androidx.media3:media3-ui-compose:$media3_version")
//    // For building media playback UIs for Android TV using the Jetpack Leanback library
//    implementation("androidx.media3:media3-ui-leanback:$media3_version")
//
//    // For exposing and controlling media sessions
//    implementation("androidx.media3:media3-session:$media3_version")
//
//    // For extracting data from media containers
//    implementation("androidx.media3:media3-extractor:$media3_version")
//
//    // For integrating with Cast
//    implementation("androidx.media3:media3-cast:$media3_version")
//
//    // For scheduling background operations using Jetpack Work's WorkManager with ExoPlayer
//    implementation("androidx.media3:media3-exoplayer-workmanager:$media3_version")
//
//    // For transforming media files
//    implementation("androidx.media3:media3-transformer:$media3_version")
//
//    // For applying effects on video frames
//    implementation("androidx.media3:media3-effect:$media3_version")
//
//    // For muxing media files
//    implementation("androidx.media3:media3-muxer:$media3_version")
//
//    // Utilities for testing media components (including ExoPlayer components)
//    implementation("androidx.media3:media3-test-utils:$media3_version")
//    // Utilities for testing media components (including ExoPlayer components) via Robolectric
//    implementation("androidx.media3:media3-test-utils-robolectric:$media3_version")
//
//    // Common functionality for reading and writing media containers
//    implementation("androidx.media3:media3-container:$media3_version")
//    // Common functionality for media database components
//    implementation("androidx.media3:media3-database:$media3_version")
//    // Common functionality for media decoders
//    implementation("androidx.media3:media3-decoder:$media3_version")
//    // Common functionality for loading data
//    implementation("androidx.media3:media3-datasource:$media3_version")
//    // Common functionality used across multiple media libraries
//    implementation("androidx.media3:media3-common:$media3_version")
//    // Common Kotlin-specific functionality
//    implementation("androidx.media3:media3-common-ktx:$media3_version")
//
//
//    // compose
//    implementation("androidx.compose.material3:material3:1.4.0")
//    implementation("androidx.compose.material3:material3-window-size-class:1.4.0")
//    implementation("androidx.compose.material3:material3-adaptive-navigation-suite:1.5.0-alpha11")
//    implementation("androidx.compose.material:material:1.10.0")
//    // https://mvnrepository.com/artifact/androidx.compose.material/material-icons-extended
//    implementation("androidx.compose.material:material-icons-extended:1.7.8")
//    // https://mvnrepository.com/artifact/androidx.compose.material/material-icons-core
//    implementation("androidx.compose.material:material-icons-core:1.7.8")
//
//    // coil
//    // https://mvnrepository.com/artifact/io.coil-kt.coil3/coil
//    implementation("io.coil-kt.coil3:coil:3.3.0")
//    // https://mvnrepository.com/artifact/io.coil-kt.coil3/coil-compose
//    implementation("io.coil-kt.coil3:coil-compose:3.3.0")
//    // https://mvnrepository.com/artifact/io.coil-kt.coil3/coil-network-okhttp
//    implementation("io.coil-kt.coil3:coil-network-okhttp:3.3.0")
//
//    // datastore
//    // Preferences DataStore (SharedPreferences like APIs)
//    implementation("androidx.datastore:datastore-preferences:1.2.0")
//
//    // Alternatively - without an Android dependency.
//    implementation("androidx.datastore:datastore-preferences-core:1.2.0")
//    // Typed DataStore for custom data objects (for example, using Proto or JSON).
//    implementation("androidx.datastore:datastore:1.2.0")
//
//    // Alternatively - without an Android dependency.
//    implementation("androidx.datastore:datastore-core:1.2.0")
//
//    // Activity Result API for image picking
//    // https://mvnrepository.com/artifact/androidx.activity/activity-compose
//    implementation("androidx.activity:activity-compose:1.12.2")
//
//    // UCrop for image cropping
//    // https://mvnrepository.com/artifact/com.github.yalantis/ucrop
//    implementation("com.github.yalantis:ucrop:2.2.11")
    // 基础库
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)

    // 使用 Bundle 一次性导入 Compose 相关
    implementation(libs.bundles.compose.ui)
    implementation(libs.androidx.compose.icons.extended)
    debugImplementation(libs.androidx.ui.tooling)

    // 使用 Bundle 导入 Lifecycle
    implementation(libs.bundles.lifecycle)

    // 使用 Bundle 导入网络库
    implementation(libs.bundles.network)

    // Hilt
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.hilt.lifecycle.viewmodel.compose)

    // Room
    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    ksp(libs.room.compiler)

    // Media3 (示例)
    implementation(libs.media3.exoplayer)
    implementation(libs.media3.session)
    implementation(libs.media3.datasource.okhttp)
    implementation(libs.media3.database)
    implementation(libs.media3.ui)

    // Coil & Datastore
    implementation(libs.coil.compose)
    implementation(libs.coil.network)
    implementation(libs.datastore.prefs)
    implementation(libs.ucrop)
    implementation(libs.juniversalchardet)
    implementation(libs.reorderable)

    // 测试
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}