plugins {
    id("com.android.application")
    kotlin("android")
    id("org.jetbrains.kotlin.plugin.compose")
}

val dhunReleaseChannel = providers.gradleProperty("dhunReleaseChannel").getOrElse("development")
require(dhunReleaseChannel in setOf("development", "beta", "public")) {
    "dhunReleaseChannel must be development, beta, or public"
}

android {
    namespace = "dev.dhun.android"
    compileSdk = 35

    defaultConfig {
        applicationId = "dev.dhun.android"
        // Android 7.0. The floor is API 24, not 21: AndroidConnectivityMonitor
        // calls registerDefaultNetworkCallback unconditionally (API 24+).
        // Media3 1.5.1 / Compose / AndroidX allow 21; do not drop below 24
        // without a connectivity fallback. shared's minSdk must stay <= this.
        minSdk = 24
        targetSdk = 35
        versionCode = 7
        versionName = "1.00.002"
        // Beta builds advance on every workflow run/rerun; public identity stays fixed.
        val betaName = providers.gradleProperty("dhunBetaVersionName").orNull
        val betaCode = providers.gradleProperty("dhunBetaVersionCode").orNull
        require((betaName == null) == (betaCode == null)) { "Supply both beta version properties" }
        if (betaName != null && betaCode != null) {
            // Version identity and experimental feature flags are independent:
            // Build APK keeps the development channel while receiving an
            // upgrade-safe beta version. Only the fixed public channel is forbidden.
            require(dhunReleaseChannel != "public") { "Beta identity requires a non-public channel" }
            require(Regex("1\\.00\\.[1-9][0-9]*-beta\\.[1-9][0-9]*").matches(betaName)) { "Invalid beta version name" }
            val code = betaCode.toIntOrNull()
            require(code != null && code in 1001..2_100_000_000) { "Invalid beta version code" }
            versionName = betaName
            versionCode = code
        }
        buildConfigField("String", "DHUN_RELEASE_CHANNEL", "\"$dhunReleaseChannel\"")
    }

    // ABI splits plus a universal APK. The rolling release publishes all three:
    // dhun-beta.apk (universal) + dhun-beta-arm64-v8a.apk + dhun-beta-armeabi-v7a.apk.
    // Do not assume the per-ABI APKs match the universal. The repo has no
    // jniLibs, but packaging run 37748364969 measured them ~50KB apart (the
    // apk job prints size + SHA-256; a difference does not fail the build).
    // Version codes are intentionally NOT overridden:
    // these are sideload alternatives of one build, not Play multi-APK, and a
    // version override would make the bytes differ and could block installing
    // the universal over a split.
    //
    // Removing this block is the one-line change that ships a single universal
    // APK again, if the user confirms the splits are redundant.
    splits {
        abi {
            isEnable = true
            reset()
            include("arm64-v8a", "armeabi-v7a")
            isUniversalApk = true
        }
    }

    signingConfigs {
        // Stable signing for debug/beta builds.
        //
        // WHY: with no explicit config, AGP signs debug builds with a
        // per-machine ~/.android/debug.keystore. CI runners are ephemeral, so
        // every CI-built development APK had a DIFFERENT signature and Android
        // refused updates over an existing install ("package conflicts with an
        // existing package"). This committed key makes all debug/beta builds —
        // CI or local — share one signature so updates install cleanly.
        //
        // It is a PUBLIC throwaway test key (passwords 'android', repo is
        // public, development/beta builds only). Real release signing is Phase 14
        // (see ROADMAP.md); .gitignore keeps real *.jks/*.keystore out.
        create("testBuild") {
            storeFile = file("keystores/dhun-test.p12")
            storePassword = "android"
            keyAlias = "androiddebugkey"
            keyPassword = "android"
        }
    }

    buildTypes {
        debug {
            signingConfig = signingConfigs.getByName("testBuild")
        }
        release {
            isMinifyEnabled = false
        }
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    packaging {
        resources.excludes += "/META-INF/{AL2.0,LGPL2.1}"
    }
    // API-floor gate for minSdk 24 (CURRENT ACTIVE TASK, session arena/dd43b627).
    // Android Lint's NewApi check is the only static tool that knows which
    // framework call needs API > 24 (for example NotificationChannel, API 26, or
    // View.setOutlineSpotShadowColor, API 28). checkOnly keeps the gate to that
    // one rule, so unrelated lint warnings cannot turn the build red. It runs in
    // CI as `./gradlew :app-android:lintDebug`; it is not part of assembleDebug.
    lint {
        checkOnly += setOf("NewApi")
        abortOnError = true
        checkReleaseBuilds = false
    }
    testOptions {
        unitTests {
            // The shortcut-XML and nav-state tests read real app resources
            // (R.xml.shortcuts, strings) and real framework classes through
            // Robolectric.
            isIncludeAndroidResources = true
            // Robolectric loads the full framework jar per test class — the
            // Gradle default test heap is too small for it alongside the
            // Compose/Koin classpath.
            all { test -> test.maxHeapSize = "1024m" }
        }
    }
}

kotlin {
    jvmToolchain(17)
}

dependencies {
    implementation(project(":shared"))
    // shared's InnerTubeClient exposes Ktor types in its public signature
    implementation("io.ktor:ktor-client-core:3.1.3")

    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")

    // Playback (Media3): ExoPlayer engine, session service, resolving data source,
    // Phase 14 bounded audio-segment cache (SimpleCache + StandaloneDatabaseProvider).
    implementation("androidx.media3:media3-exoplayer:1.5.1")
    implementation("androidx.media3:media3-session:1.5.1")
    implementation("androidx.media3:media3-datasource:1.5.1")
    implementation("androidx.media3:media3-database:1.5.1")

    implementation("io.insert-koin:koin-android:4.0.2")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.10.2")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-guava:1.10.2")

    debugImplementation("androidx.compose.ui:ui-tooling")

    // ---- Unit tests (Phase 15 scaffold) -------------------------------------
    // This module previously had NO test source set at all (known gap,
    // ROADMAP "CI follow-up": add :app-android:testDebugUnitTest + Robolectric
    // incl. a Koin graph test). Versions chosen for JDK 17 / AGP 8.7 / Kotlin
    // 2.1 compatibility; Robolectric 4.14.1 is the first line that supports
    // the API levels this app targets.
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.robolectric:robolectric:4.14.1")
    testImplementation("androidx.test:core:1.6.1")
    testImplementation("androidx.test.ext:junit:1.2.1")
}

tasks.withType<Test>().configureEach {
    // Robolectric downloads android-all-instrumented jars at test runtime.
    // repo1.maven.org can rate-limit shared CI runners; use Google's Maven
    // Central mirror. Robolectric still validates the downloaded SHA-512s.
    systemProperty(
        "robolectric.dependency.repo.url",
        "https://maven-central.storage-download.googleapis.com/maven2/",
    )
}

// ---------------------------------------------------------------------------
// PACKAGING EXECUTION COUPLING — keep this block.
//
// ci.yml now names `:app-android:testDebugUnitTest` as its own step (session
// arena/01a0aa5e-dhun), so a red Android suite fails a step called "Unit
// tests — Android" instead of masquerading as a compile error. beta-release.yml
// and build-apk.yml still invoke ONLY assembleDebug; without this dependsOn a
// red suite would still produce a downloadable APK. The extra CI cost is
// UP-TO-DATE: the named test step runs first, assembleDebug then finds the
// suite already executed in the same workspace.
// ---------------------------------------------------------------------------
// HOW (lazy wiring): AGP creates assembleDebug AFTER the script body is
// evaluated — an eager tasks.named("assembleDebug") throws
// UnknownTaskException during configuration and kills EVERY job in the
// multi-project build (even desktop/msi). matching+configureEach defers
// until the task actually exists.
// ---------------------------------------------------------------------------
tasks.matching { it.name == "assembleDebug" }.configureEach { dependsOn("testDebugUnitTest") }
