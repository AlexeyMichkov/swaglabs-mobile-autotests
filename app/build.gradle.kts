plugins {
    alias(libs.plugins.android.application)
    id("io.qameta.allure")
}

android {
    namespace = "com.swaglabsmobileapp.tests"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.swaglabsmobileapp.tests"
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
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.core.ktx)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)

    // Appium, Selenium, JUnit 5 Рё Allure
    implementation("io.appium:java-client:11.0.0")
    implementation("org.seleniumhq.selenium:selenium-java:4.27.0")
    implementation("io.qameta.allure:allure-java-commons:2.24.0")
    testImplementation("org.junit.jupiter:junit-jupiter:5.10.0")
    testImplementation("io.qameta.allure:allure-junit5:2.24.0")
    androidTestImplementation(libs.androidx.espresso.core)
}

allure {
    version.set("2.24.0")
    adapter {
        autoconfigure.set(true)
        frameworks {
            junit5 {
                autoconfigure.set(true)
            }
        }
    }
}

tasks.withType<Test> {
    useJUnitPlatform()
}
configurations.all {
    resolutionStrategy {
        eachDependency {
            if (requested.group == "org.seleniumhq.selenium") {
                useVersion("4.27.0")
            }
        }
        force("org.seleniumhq.selenium:selenium-api:4.27.0")
    }
}