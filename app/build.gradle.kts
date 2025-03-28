import java.util.regex.Pattern.compile

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.jetbrains.kotlin.android)
    alias(libs.plugins.dagger.hilt)
    alias(libs.plugins.kotlin.parcelize)
    alias(libs.plugins.ksp)
//    id("kotlin-parcelize")
//    id("kotlin-kapt")

}

android {
    namespace = "com.qurtas.b2b"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.qurtas.b2b"
        minSdk = 24
        targetSdk = 35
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
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
        isCoreLibraryDesugaringEnabled = true
    }
    kotlinOptions {
        jvmTarget = "1.8"
    }
    buildFeatures {
        viewBinding = true
        buildConfig = true
    }
}

dependencies {
    implementation(libs.play.services.location)
    implementation(libs.smart.reply.common)
    implementation(libs.play.services.maps)
    implementation(libs.places)
    coreLibraryDesugaring(libs.desugar.jdk.libs)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.legacy.support.v4)
    implementation(libs.androidx.lifecycle.livedata.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.androidx.fragment.ktx)
    implementation(libs.androidx.navigation.fragment.ktx)
    implementation(libs.androidx.navigation.ui.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.googleid)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    implementation(libs.sdp.android)
    implementation(libs.ssp.android)
    implementation(libs.prefs)
    implementation(libs.ccp)
    implementation(libs.otp.view)
    // retrofit
    implementation(libs.retrofit)
    implementation(libs.converter.gson)

    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)


    // lifecycle
    implementation(libs.lifecycle.extensions)
    implementation(libs.androidx.activity)
    implementation(libs.lifecycle.common.java8)
    // Logging interceptor
    implementation(libs.okhttp)
    implementation(libs.circle.image.view)
    implementation(libs.glide)
    // Google Sign-In dependency
    implementation(libs.play.services.auth)
    // Facebook Sign-In dependency
//    implementation(libs.facebook.login)
    // Firebase
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.auth)

    implementation("com.itextpdf:itext7-core:7.1.15")
    implementation("androidx.recyclerview:recyclerview:1.2.1")


    implementation("androidx.credentials:credentials:1.5.0-rc01")
    implementation("androidx.credentials:credentials-play-services-auth:1.5.0-rc01")
    implementation("com.google.android.flexbox:flexbox:3.0.0")
    implementation("com.tbuonomo:dotsindicator:5.1.0")

    //fb auth
    implementation("com.facebook.android:facebook-android-sdk:16.0.0")


    implementation("com.faltenreich:skeletonlayout:6.0.0")

    //rating bar
    implementation("com.github.fuzz-productions:RatingBar:1.0.6")

}