plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.devtools.ksp")
}

android {
    namespace = "com.vesta.app"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.vesta.app"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
        // Obliga a empaquetar ARM + x86. Si solo aparece x86_64, el móvil rechaza la instalación.
        ndk {
            abiFilters += listOf("armeabi-v7a", "arm64-v8a", "x86", "x86_64")
        }
    }

    splits {
        abi {
            isEnable = false
        }
    }

    packaging {
        jniLibs {
            useLegacyPackaging = false
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            isDebuggable = false
            // Android no instala APKs sin firma en un móvil real (solo emulador/IDE).
            // Para entregar en la escuela: mismo build release, firmado con la keystore debug automática.
            signingConfig = signingConfigs.getByName("debug")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.11.00"))
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.animation:animation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.navigation:navigation-compose:2.8.4")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")

    val roomVersion = "2.6.1"
    implementation("androidx.room:room-runtime:$roomVersion")
    implementation("androidx.room:room-ktx:$roomVersion")
    ksp("androidx.room:room-compiler:$roomVersion")

    testImplementation("junit:junit:4.13.2")
}

// Release para presentación en el móvil (firmado). NO uses app-release-unsigned.apk.
tasks.register<Copy>("apkPresentacion") {
    group = "build"
    description = "Release para la escuela: app/dist/Vesta-presentacion.apk (instalable en el móvil)"
    dependsOn("assembleRelease")
    from(layout.buildDirectory.dir("outputs/apk/release"))
    include("app-release.apk")
    into(layout.projectDirectory.dir("dist"))
    rename { "Vesta-presentacion.apk" }
    doFirst {
        val unsigned = layout.buildDirectory.file("outputs/apk/release/app-release-unsigned.apk").get().asFile
        if (unsigned.exists()) {
            logger.lifecycle(
                "Ignora app-release-unsigned.apk — Android no lo instala en el teléfono. " +
                    "Usa app-release.apk o ejecuta: gradlew :app:apkPresentacion"
            )
        }
    }
}

tasks.register<Copy>("apkParaMovil") {
    group = "build"
    description = "Debug universal en app/dist/Vesta-para-movil.apk"
    dependsOn("assembleDebug")
    from(layout.buildDirectory.dir("outputs/apk/debug"))
    include("app-debug.apk")
    into(layout.projectDirectory.dir("dist"))
    rename { "Vesta-para-movil.apk" }
}

// Las tareas assemble* las crea el plugin Android; hay que enlazarlas después.
afterEvaluate {
    tasks.named("assembleRelease") {
        doLast {
            val signed = layout.buildDirectory.file("outputs/apk/release/app-release.apk").get().asFile
            val unsigned = layout.buildDirectory.file("outputs/apk/release/app-release-unsigned.apk").get().asFile
            if (signed.exists()) {
                logger.lifecycle("Release INSTALABLE (presentación): ${signed.absolutePath}")
            }
            if (unsigned.exists()) {
                logger.lifecycle("Release NO instalable (sin firma): ${unsigned.absolutePath}")
            }
            verifyApkHasArmIfNeeded(signed)
        }
    }

    tasks.named("assembleDebug") {
        doLast {
            val apk = layout.buildDirectory.file("outputs/apk/debug/app-debug.apk").get().asFile
            if (!apk.exists()) return@doLast
            logger.lifecycle("Vesta assembleDebug → ${apk.absolutePath}")
            verifyApkHasArmIfNeeded(apk)
        }
    }
}

fun verifyApkHasArmIfNeeded(apk: java.io.File) {
    if (!apk.exists()) return
    val abis = zipTree(apk)
        .matching { include("lib/*/**") }
        .files
        .map { it.parentFile.name }
        .distinct()
        .sorted()
    if (abis.isEmpty()) return
    logger.lifecycle("ABIs en ${apk.name}: $abis")
    if (abis.none { it.startsWith("arm") }) {
        throw GradleException(
            "El APK no incluye ARM (solo $abis). Build → Clean Project → Build APK(s). " +
                "No copies el APK de app/build/intermediates/apk/."
        )
    }
}
