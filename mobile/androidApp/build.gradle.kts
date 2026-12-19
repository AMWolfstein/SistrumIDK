import org.gradle.process.ExecOperations
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.util.Properties
import javax.inject.Inject

abstract class SubsetMaterialSymbolsFontTask @Inject constructor(
    private val execOperations: ExecOperations,
) : DefaultTask() {

    @get:InputFile
    abstract val symbolsKt: RegularFileProperty

    @get:InputFile
    abstract val sourceFont: RegularFileProperty

    @get:InputFile
    abstract val subsetScript: RegularFileProperty

    @get:OutputFile
    abstract val outputFont: RegularFileProperty

    @get:Input
    @get:Optional
    abstract val python3Executable: Property<String>

    @TaskAction
    fun run() {
        val out = outputFont.get().asFile
        out.parentFile.mkdirs()
        execOperations.exec {
            commandLine(
                python3(),
                subsetScript.get().asFile.absolutePath,
                symbolsKt.get().asFile.absolutePath,
                sourceFont.get().asFile.absolutePath,
                out.absolutePath,
            )
        }
    }

    private fun python3(): String =
        python3Executable.orNull?.takeIf { it.isNotBlank() } ?: "python3"
}

val localProperties = Properties().apply {
    rootProject.file("local.properties").takeIf { it.isFile }?.inputStream()?.use { load(it) }
}
val releaseKeystoreFile = providers.environmentVariable("MOBILE_KEYSTORE_FILE").orNull
val releaseKeystorePassword = providers.environmentVariable("MOBILE_KEYSTORE_PASSWORD").orNull
val releaseKeyAlias = providers.environmentVariable("MOBILE_KEY_ALIAS").orNull
val releaseKeyPassword = providers.environmentVariable("MOBILE_KEY_PASSWORD").orNull
val hasReleaseSigning = listOf(
    releaseKeystoreFile,
    releaseKeystorePassword,
    releaseKeyAlias,
    releaseKeyPassword,
).all { !it.isNullOrBlank() }

plugins {
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.ksp)
    alias(libs.plugins.kotlinSerialization)
}

val subsetMaterialSymbolsFont =
    tasks.register<SubsetMaterialSymbolsFontTask>("subsetMaterialSymbolsFont") {
        symbolsKt = file("src/main/kotlin/com/amwolfstein/sistrum/ui/components/MaterialSymbols.kt")
        sourceFont = rootProject.file("tools/fonts/material_symbols_rounded.ttf")
        subsetScript = rootProject.file("tools/font-subset/subset_font.py")
        outputFont = file("src/main/res/font/material_symbols_rounded.ttf")

        // Honour an explicit path set in local.properties:  python3=/path/to/python3
        localProperties.getProperty("python3")?.let { python3Executable = it }
    }

val lyricsPluginAssets = tasks.register<Sync>("lyricsPluginAssets") {
    from(rootProject.file("../plugins/LyricsPlugins.bundle"))
    include("*/plugin.json", "*/main.lua")
    into(layout.buildDirectory.dir("generated/lyricsPluginAssets/lyrics-plugins"))
}

val artistArtworkPluginAssets = tasks.register<Sync>("artistArtworkPluginAssets") {
    from(rootProject.file("../plugins/ArtistArtworkPlugins.bundle"))
    include("*/plugin.json", "*/main.lua")
    into(layout.buildDirectory.dir("generated/artistArtworkPluginAssets/artist-artwork"))
}

tasks.named("preBuild") { dependsOn(subsetMaterialSymbolsFont, lyricsPluginAssets, artistArtworkPluginAssets) }

tasks.withType<Test>().configureEach {
    systemProperty("sistrum.lyrics.bundle", rootProject.file("../plugins/LyricsPlugins.bundle").absolutePath)
    systemProperty("sistrum.artistArtwork.bundle", rootProject.file("../plugins/ArtistArtworkPlugins.bundle").absolutePath)
    providers.gradleProperty("lyricsHostLibrary").orNull?.let {
        systemProperty("sistrum.lyrics.hostLibrary", rootProject.file(it).absolutePath)
    }
    providers.gradleProperty("hostJniDir").orNull?.let {
        systemProperty("sistrum.player.hostLibrary", rootProject.file("$it/libsistrum_player.so").absolutePath)
        systemProperty("sistrum.tags.hostLibrary", rootProject.file("$it/libsistrum_tags.so").absolutePath)
        systemProperty("sistrum.analysis.hostLibrary", rootProject.file("$it/libsistrum_analysis.so").absolutePath)
    }
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_21
    }
}
// Some third-party Compose libraries publish Kotlin Multiplatform metadata that
// pulls JetBrains' Android wrapper artifacts. The app uses AndroidX directly.
configurations.configureEach {
    listOf(
        "org.jetbrains.compose.animation",
        "org.jetbrains.compose.foundation",
        "org.jetbrains.compose.material",
        "org.jetbrains.compose.material3",
        "org.jetbrains.compose.runtime",
        "org.jetbrains.compose.ui",
        "org.jetbrains.androidx.lifecycle",
        "org.jetbrains.androidx.savedstate",
    ).forEach { group -> exclude(group = group) }
}

dependencies {
    implementation(project(":sharedLogic"))
    implementation(platform(libs.compose.bom))

    implementation(libs.androidx.window)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.androidx.lifecycle.runtimeCompose)
    implementation(libs.androidx.lifecycle.viewmodelKtx)
    implementation(libs.androidx.work.runtime)

    implementation(libs.compose.material3)
    implementation(libs.compose.uiToolingPreview)
    implementation(libs.haze.core)
    implementation(libs.haze.blur)
    implementation(libs.haze.blur.materials)
    implementation(libs.haze.glass)
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    implementation(libs.reorderable)
    implementation(libs.vico.compose)
    implementation(libs.markwon.core)
    implementation(libs.markwon.image)
    implementation(libs.markwon.html)
    implementation(libs.markwon.strikethrough)
    implementation(libs.markwon.tables)
    implementation(libs.markwon.tasklist)
    implementation(libs.androidsvg)
    implementation(libs.okhttp)
    ksp(libs.room.compiler)

    testImplementation(platform(libs.compose.bom))
    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.room.testing)
    testImplementation(libs.compose.uiTestJunit4)
    testImplementation(libs.compose.uiTestManifest)
    androidTestImplementation(platform(libs.compose.bom))
    androidTestImplementation(libs.androidx.testExt.junit)
    androidTestImplementation(libs.compose.uiTestJunit4)
    androidTestImplementation(libs.androidx.espresso.core)
    debugImplementation(platform(libs.compose.bom))
    debugImplementation(libs.compose.uiTooling)
    debugImplementation(libs.compose.uiTestManifest)
}

android {
    sourceSets.getByName("main").assets.directories.add(layout.buildDirectory.dir("generated/lyricsPluginAssets").get().asFile.path)
    sourceSets.getByName("main").assets.directories.add(layout.buildDirectory.dir("generated/artistArtworkPluginAssets").get().asFile.path)
    // Static analysis libraries are distributed inside the APK, so their
    // notices and upstream license texts travel with it.
    sourceSets.getByName("main").assets.directories.add(rootProject.file("NativeAnalysis/licenses").path)
    // T010 device analysis tests: the shared fixtures and their host reference outputs (test APK only).
    sourceSets.getByName("androidTest").assets.directories.add(rootProject.file("../SistrumTests/LibraryFixtures.bundle").path)
    sourceSets.getByName("androidTest").assets.directories.add(file("src/test/resources/parity/analysis").path)
    namespace = "com.amwolfstein.sistrum"
    compileSdk {
        version = release(libs.versions.android.compileSdk.get().toInt()) {
            minorApiLevel = libs.versions.android.compileSdkMinor.get().toInt()
        }
    }
    buildToolsVersion = "37.0.0"
    ndkVersion = "30.0.16248370"


    defaultConfig {
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = 10000
        versionName = "1.0.0"

        externalNativeBuild {
            cmake {
                cppFlags += listOf("-std=c++20", "-fexceptions", "-frtti")
            }
        }
        ndk {
            abiFilters += setOf("arm64-v8a")
        }
    }
    flavorDimensions += "environment"
    productFlavors {
        create("dev") {
            dimension = "environment"
            applicationId = "com.amwolfstein.sistrum.dev"
        }
        create("prod") {
            dimension = "environment"
            applicationId = "com.amwolfstein.sistrum"
        }
    }
    packaging {
        jniLibs {
            // Store native libraries compressed in the APK; the installer
            // extracts them to app storage. ELF LOAD segments stay 16 KB aligned.
            useLegacyPackaging = true
        }
        dex {
            // Compress classes.dex in the APK; ART extracts it at install.
            useLegacyPackaging = true
        }
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
            excludes += "/META-INF/INDEX.LIST"
            excludes += "/META-INF/io.netty.versions.properties"
        }
    }
    signingConfigs {
        if (hasReleaseSigning) {
            create("release") {
                storeFile = file(releaseKeystoreFile!!)
                storePassword = releaseKeystorePassword!!
                keyAlias = releaseKeyAlias!!
                keyPassword = releaseKeyPassword!!
            }
        }
    }
    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            if (hasReleaseSigning) signingConfig = signingConfigs.getByName("release")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    externalNativeBuild {
        cmake {
            path = file("src/main/cpp/CMakeLists.txt")
            version = "4.1.2"
        }
    }
    // Connected tests need the notification permission, and some phones refuse a grant at run time.
    installation {
        installOptions += "-g"
    }

    testOptions {
        unitTests.isReturnDefaultValues = true
        unitTests.isIncludeAndroidResources = true
    }
}
