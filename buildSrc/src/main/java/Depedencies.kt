import org.gradle.api.JavaVersion

object Config {
    // 24 is enforced by androidx.navigation 2.10.x (navigation-runtime declares minSdk 24).
    const val minSdk = 24
    const val compileSdk = 37
    const val targetSdk = 37
    // 17 is the highest Java target the Android toolchain (D8/R8) accepts, and the JDK the
    // build runs on. Java 25 (newest LTS) is not a valid Android compile target yet.
    val javaVersion = JavaVersion.VERSION_17
}

object Versions {
    const val kotlinVersion = "2.4.21"
    const val kspVersion = "2.3.14"
    const val gradleAndroid = "9.5.2"

    const val junit = "4.13.2"
    const val androidxEspresso = "3.7.0"
    const val androidxTesting = "1.7.0"

    const val appCompatVersion = "1.8.0"
    const val materialVersion = "1.14.0"
    const val constraintLayoutVersion = "2.2.2"
    const val swipeRefreshVersion = "1.2.0"
    // 22.0.0 removes the legacy GoogleSignIn / GoogleSignInClient API this app uses (only the
    // One Tap SignInClient remains). Migrating to Credential Manager changes the sign-in flow
    // and needs owner-side OAuth client work, so 21.0.0 — the last release that still ships
    // the legacy API — is pinned and flagged in the PR.
    const val googleAuthVersion = "21.0.0"

    const val navComponentVersion = "2.10.2"

    const val roomVersion = "2.8.5"
    const val lifecycleVersion = "2.11.1"

    const val kotlinxVersion = "1.11.0"

    const val coilVersion = "2.7.0"
    const val glideVersion = "5.0.10"

    const val retrofitVersion = "3.0.0"
    const val okhttp3Version = "5.5.1"

    const val firebaseBomVersion = "35.2.0"
    const val googleServicesVersion = "4.6.0"
    const val firebaseCrashlyticsGradleVersion = "3.0.8"

    const val materialLoadingButtonVersion = "0.0.1"
    const val circleImageViewVersion = "3.1.0"
    // Upstream tag 3.1.0 exists on GitHub but JitPack has no artifact for it (pom 404,
    // build status "Not found"), and the library is not on Maven Central. 2.2.0 is the
    // newest version that actually resolves.
    const val imagePickerVersion = "2.2.0"
    const val imageCropperVersion = "4.5.0"
    // JitPack serves this repo by tag only; 2.9.2 is the newest tag that resolves.
    const val expandableViewVersion = "2.9.2"
    const val materialCalendarVersion = "1.9.2"
}

object Deps {

    // androidx
    const val androidxConstraintLayout = "androidx.constraintlayout:constraintlayout:${Versions.constraintLayoutVersion}"
    const val androidxAppCompat = "androidx.appcompat:appcompat:${Versions.appCompatVersion}"
    const val androidxSwipeRefresh = "androidx.swiperefreshlayout:swiperefreshlayout:${Versions.swipeRefreshVersion}"

    // navigation component
    const val androidxNavFragment = "androidx.navigation:navigation-fragment-ktx:${Versions.navComponentVersion}"
    const val androidxNavUi = "androidx.navigation:navigation-ui-ktx:${Versions.navComponentVersion}"

    // lifecycle
    const val androidxLifecycleRuntime = "androidx.lifecycle:lifecycle-runtime-ktx:${Versions.lifecycleVersion}"
    const val androidxViewModel = "androidx.lifecycle:lifecycle-viewmodel-ktx:${Versions.lifecycleVersion}"
    const val androidxLivedata = "androidx.lifecycle:lifecycle-livedata-ktx:${Versions.lifecycleVersion}"

    // coroutine
    const val coroutineCore = "org.jetbrains.kotlinx:kotlinx-coroutines-core:${Versions.kotlinxVersion}"
    const val coroutineAndroid = "org.jetbrains.kotlinx:kotlinx-coroutines-android:${Versions.kotlinxVersion}"

    // room
    const val androidxRoom = "androidx.room:room-ktx:${Versions.roomVersion}"
    const val androidxRoomCompiler = "androidx.room:room-compiler:${Versions.roomVersion}"

    // test
    const val testLibJunit = "junit:junit:${Versions.junit}"
    const val testAndroidxRules = "androidx.test:rules:${Versions.androidxTesting}"
    const val testAndroidxRunner = "androidx.test:runner:${Versions.androidxTesting}"
    const val testAndroidxEspressoCore = "androidx.test.espresso:espresso-core:${Versions.androidxEspresso}"

    // google material
    const val googleMaterial = "com.google.android.material:material:${Versions.materialVersion}"
    const val googleAuth = "com.google.android.gms:play-services-auth:${Versions.googleAuthVersion}"

    const val coil = "io.coil-kt:coil:${Versions.coilVersion}"
    // AndroidX-based Glide 5. It replaces the Glide 4.9 that imagepicker 2.2.0 still declares.
    const val glide = "com.github.bumptech.glide:glide:${Versions.glideVersion}"

    // retrofit / okhttp
    const val retrofitConverterGson = "com.squareup.retrofit2:converter-gson:${Versions.retrofitVersion}"
    const val retrofit = "com.squareup.retrofit2:retrofit:${Versions.retrofitVersion}"
    const val okhttp = "com.squareup.okhttp3:okhttp:${Versions.okhttp3Version}"
    const val okhttpLoggingInterceptor = "com.squareup.okhttp3:logging-interceptor:${Versions.okhttp3Version}"

    // others
    const val materialLoadingButton = "com.github.anangkur:Material-Loading-Button:${Versions.materialLoadingButtonVersion}"
    const val circleImageView = "de.hdodenhof:circleimageview:${Versions.circleImageViewVersion}"
    const val imagePicker = "com.github.esafirm.android-image-picker:imagepicker:${Versions.imagePickerVersion}"
    const val imageCropper = "com.github.CanHub:Android-Image-Cropper:${Versions.imageCropperVersion}"
    const val expandableView = "com.github.cachapa:ExpandableLayout:${Versions.expandableViewVersion}"
    const val materialCalendar = "com.applandeo:material-calendar-view:${Versions.materialCalendarVersion}"

    // tools
    const val toolsGradleAndroid = "com.android.tools.build:gradle:${Versions.gradleAndroid}"
    const val toolsKotlin = "org.jetbrains.kotlin:kotlin-gradle-plugin:${Versions.kotlinVersion}"
    const val toolsKsp = "com.google.devtools.ksp:symbol-processing-gradle-plugin:${Versions.kspVersion}"
    const val googleServices = "com.google.gms:google-services:${Versions.googleServicesVersion}"
    const val firebaseCrashlyticsGradle = "com.google.firebase:firebase-crashlytics-gradle:${Versions.firebaseCrashlyticsGradleVersion}"

    // firebase — versions come from the BOM
    const val firebaseBom = "com.google.firebase:firebase-bom:${Versions.firebaseBomVersion}"
    const val firebaseAnalytics = "com.google.firebase:firebase-analytics"
    const val firebaseAuth = "com.google.firebase:firebase-auth"
    const val firebaseFirestore = "com.google.firebase:firebase-firestore"
    const val firebaseMessaging = "com.google.firebase:firebase-messaging"
    const val firebaseStorage = "com.google.firebase:firebase-storage"
    const val firebaseConfig = "com.google.firebase:firebase-config"
}
