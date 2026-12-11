plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

// Assinatura fixa: vem dos Secrets SALVAJA_CHAVE e SALVAJA_SENHA do GitHub.
// Sem eles, usa a assinatura de teste (aí não atualiza por cima).
val chaveArquivo = System.getenv("SALVAJA_KEYSTORE")
val senhaAssinatura = System.getenv("SALVAJA_SENHA")
val temAssinatura = !chaveArquivo.isNullOrBlank() && file(chaveArquivo).exists() && !senhaAssinatura.isNullOrBlank()

android {
    namespace = "com.monteirosincera.salvaja"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.monteirosincera.salvaja"
        minSdk = 24
        targetSdk = 35
        versionCode = (System.getenv("GITHUB_RUN_NUMBER") ?: "1").toInt()
        versionName = "1.0." + (System.getenv("GITHUB_RUN_NUMBER") ?: "0")
    }

    signingConfigs {
        if (temAssinatura) {
            create("lancamento") {
                storeFile = file(chaveArquivo!!)
                storeType = "pkcs12"
                storePassword = senhaAssinatura
                keyAlias = "salvaja"
                keyPassword = senhaAssinatura
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = if (temAssinatura) signingConfigs.getByName("lancamento")
                            else signingConfigs.getByName("debug")
        }
    }

    // um APK para cada tipo de processador (fica bem menor)
    splits {
        abi {
            isEnable = true
            reset()
            include("arm64-v8a", "armeabi-v7a", "x86_64")
            isUniversalApk = false
        }
    }

    packaging {
        jniLibs { useLegacyPackaging = true }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures { compose = true }
}

kotlin {
    compilerOptions { jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17) }
}

dependencies {
    // motor de download (yt-dlp + ffmpeg dentro do app)
    val ytdl = "0.18.1"
    implementation("io.github.junkfood02.youtubedl-android:library:$ytdl")
    implementation("io.github.junkfood02.youtubedl-android:ffmpeg:$ytdl")

    implementation("androidx.core:core-ktx:1.16.0")
    implementation("androidx.webkit:webkit:1.12.1")
    implementation("androidx.activity:activity-compose:1.10.1")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.9.1")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.10.2")

    implementation(platform("androidx.compose:compose-bom:2025.06.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-core")

    // player de vídeo e música (toca com a tela desligada)
    val media3 = "1.6.1"
    implementation("androidx.media3:media3-exoplayer:$media3")
    implementation("androidx.media3:media3-ui:$media3")
    implementation("androidx.media3:media3-session:$media3")
    implementation("com.google.guava:guava:33.4.0-android")

    // capas dos vídeos
    implementation("io.coil-kt:coil-compose:2.7.0")
}
