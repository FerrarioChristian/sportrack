import com.android.build.gradle.internal.cxx.configure.gradleLocalProperties

plugins {
    id("com.android.application")
    id("com.google.gms.google-services")
    id("androidx.navigation.safeargs")
    id("org.jetbrains.dokka")
    id("checkstyle")
    id("pmd")
    id("jacoco")
}
android {
    namespace = "it.unimib.icasiduso.sportrack"
    compileSdk = 34

    defaultConfig {
        applicationId = "it.unimib.icasiduso.sportrack"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        val properties = gradleLocalProperties(rootDir, providers)
        resValue(
            "string",
            "api_key",
            properties.getProperty("api_key") ?: ""
        )

        resValue(
            "string",
            "google_search_api_key",
            properties.getProperty("google_search_api_key") ?: ""
        )

        resValue(
            "string",
            "google_search_cx",
            properties.getProperty("google_search_cx") ?: ""
        )

        resValue(
            "bool",
            "debug_mode",
            properties.getProperty("debug_mode") ?: "false"
        )
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        debug {
            enableUnitTestCoverage = true
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        viewBinding = true
        dataBinding = true
    }

    testOptions {
        unitTests {
            isIncludeAndroidResources = true
        }
    }

    lint {
        abortOnError = true
        checkReleaseBuilds = false
        xmlReport = true
        htmlReport = true
    }
}

configure<CheckstyleExtension> {
    toolVersion = "10.12.5"
    configFile = file("${project.rootDir}/config/checkstyle/checkstyle.xml")
    isIgnoreFailures = true
}

tasks.register<Checkstyle>("checkstyle") {
    description = "Runs Checkstyle"
    group = "verification"
    source("src/main/java")
    include("**/*.java")
    classpath = files()
}

configure<PmdExtension> {
    toolVersion = "7.0.0"
    isIgnoreFailures = true
    ruleSetFiles = files("${project.rootDir}/config/pmd/ruleset.xml")
}

tasks.register<Pmd>("pmd") {
    description = "Runs PMD"
    group = "verification"
    source("src/main/java")
    include("**/*.java")
}

dependencies {
    implementation("com.google.firebase:firebase-database:21.0.0")
    val navVersion = "2.7.7"
    implementation("androidx.navigation:navigation-fragment:$navVersion")
    implementation("androidx.navigation:navigation-ui:$navVersion")

    val workVersion = "2.9.0"
    implementation("androidx.work:work-runtime:$workVersion")


    val roomVersion = "2.6.1"
    implementation("androidx.room:room-runtime:$roomVersion")
    annotationProcessor("androidx.room:room-compiler:$roomVersion")

    implementation("com.squareup.retrofit2:retrofit:2.10.0")
    implementation("com.squareup.retrofit2:converter-gson:2.10.0")
    implementation("com.google.code.gson:gson:2.10.1")
    implementation("commons-validator:commons-validator:1.7")
    implementation("com.fasterxml.jackson.core:jackson-databind:2.15.2")

    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("com.google.android.material:material:1.12.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")


    implementation(platform("com.google.firebase:firebase-bom:34.11.0"))
    implementation("com.google.firebase:firebase-analytics")
    implementation("com.google.firebase:firebase-auth")
    implementation("com.google.android.gms:play-services-auth:21.2.0")

    implementation("com.google.firebase:firebase-ai")
    implementation("com.google.guava:guava:31.0.1-android")
    implementation("org.reactivestreams:reactive-streams:1.0.4")
    implementation("com.google.firebase:firebase-appcheck-playintegrity")
    implementation("com.google.firebase:firebase-appcheck-debug")

    implementation("androidx.security:security-crypto:1.1.0-alpha06")

    // Testing
    testImplementation("junit:junit:4.13.2")
    testImplementation("androidx.test:core:1.7.0")
    testImplementation("org.robolectric:robolectric:4.14.1")
    testImplementation("org.mockito:mockito-core:5.11.0")
    testImplementation("org.mockito:mockito-inline:5.2.0")
    testImplementation("androidx.arch.core:core-testing:2.2.0")
    testImplementation("androidx.work:work-testing:$workVersion")

    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.6.1")


    implementation("androidx.credentials:credentials:1.2.2")
    implementation("androidx.credentials:credentials-play-services-auth:1.2.2")
    implementation("com.google.android.libraries.identity.googleid:googleid:1.1.1")
    implementation("it.xabaras.android:recyclerview-swipedecorator:1.4")

    implementation("com.github.yashovardhan99:TimeIt:1.2.0")


    implementation("com.github.bumptech.glide:glide:4.16.0")
}

tasks.withType<org.jetbrains.dokka.gradle.DokkaTask>().configureEach {
    dokkaSourceSets {
        register("main") {
            sourceRoots.from(file("src/main/java"))
            moduleName.set("SporTrack API")
            noAndroidSdkLink.set(false)
        }
    }
}

jacoco {
    toolVersion = "0.8.11"
}

// Map the user requested task to the built-in Android coverage task
tasks.register("testDebugUnitTestCoverage") {
    dependsOn("createDebugUnitTestCoverageReport")
    group = "Reporting"
    description = "Alias for createDebugUnitTestCoverageReport"
}
