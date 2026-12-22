import java.security.MessageDigest

import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    kotlin("jvm") version "2.4.20"
    kotlin("plugin.compose") version "2.4.20"
    kotlin("plugin.serialization") version "2.4.20"
    id("org.jetbrains.compose") version "1.12.2"
    id("com.google.devtools.ksp") version "2.3.12"
}

val desktopVersion = providers.gradleProperty("desktopVersion").get()
val androidBase = providers.gradleProperty("androidBase").get()
val androidCommit = providers.gradleProperty("androidCommit").get()

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin.compilerOptions.jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)

ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
    arg("room.generateKotlin", "true")
}

/**
 * A fingerprint of the code the GPU games depend on (the shaders and Vulkan code, PureTD's C engine, the games search), as on
 * Android: a passing GPU check stays valid until it changes, across app updates.
 */
val gpuCode: String = run {
    val root = projectDir
    val src = "src/main/kotlin/com/boldblot/backgammonplyground/engine"
    val files = listOf("engine/vkgames", "engine/puretd").flatMap { d ->
        File(root, d).walkTopDown().filter { f -> f.isFile && "/out/" !in f.path && !f.name.endsWith(".md") && f.name != ".gitignore" }.toList()
    } + listOf("GpuGames.kt", "VkGamesNative.kt", "GamesSearch.kt").map { File(root, "$src/$it") }
    val md = MessageDigest.getInstance("SHA-256")
    files.sortedBy { it.relativeTo(root).invariantSeparatorsPath }.forEach { f ->
        md.update(f.relativeTo(root).invariantSeparatorsPath.toByteArray()); md.update(f.readBytes())
    }
    md.digest().take(6).joinToString("") { "%02x".format(it) }
}

/** PureTD's version, as engine/puretd/PURETD_VERSION records it: "<commit> <date>" → "<short commit> (<date>)". */
val puretdVersion: String = file("engine/puretd/PURETD_VERSION").readText().trim().split(Regex("\\s+")).let { p ->
    p[0].take(7) + (p.getOrNull(1)?.let { " ($it)" } ?: "")
}

// Generates BuildConfig in the app's package, so code copied from Android compiles unchanged.
val generateBuildConfig = tasks.register("generateBuildConfig") {
    val outDir = layout.buildDirectory.dir("generated/buildconfig")
    val version = "$desktopVersion (A$androidBase)"
    inputs.property("version", version)
    inputs.property("commit", androidCommit)
    inputs.property("gpuCode", gpuCode)
    inputs.property("puretd", puretdVersion)
    outputs.dir(outDir)
    doLast {
        val f = outDir.get().asFile.resolve("com/boldblot/backgammonplyground/BuildConfig.kt")
        f.parentFile.mkdirs()
        f.writeText(
            """
            package com.boldblot.backgammonplyground

            object BuildConfig {
                const val VERSION_NAME = "$version"
                const val VERSION_CODE = 1
                const val BUILD_LABEL = "A$androidBase"
                const val ANDROID_COMMIT = "$androidCommit"
                const val DEBUG = false
                const val GPU_CODE = "$gpuCode"
                const val PURETD_VERSION = "$puretdVersion"
            }
            """.trimIndent() + "\n"
        )
    }
}
kotlin.sourceSets.main { kotlin.srcDir(generateBuildConfig) }

dependencies {
    implementation(compose.desktop.currentOs)
    implementation("org.jetbrains.compose.material3:material3:1.9.0")
    // The core icons only; the others the app uses are copied into the source (scripts/sync-icons.sh).
    implementation("org.jetbrains.compose.material:material-icons-core:1.7.3")
    implementation("org.jetbrains.compose.components:components-resources:1.12.2")
    implementation("org.jetbrains.compose.ui:ui-backhandler:1.12.2")
    implementation("org.jetbrains.androidx.navigation:navigation-compose:2.10.0")
    implementation("org.jetbrains.androidx.lifecycle:lifecycle-viewmodel-compose:2.11.0")
    implementation("org.jetbrains.androidx.lifecycle:lifecycle-runtime-compose:2.11.0")
    implementation("androidx.room:room-runtime:2.8.5")
    ksp("androidx.room:room-compiler:2.8.5")
    implementation("androidx.sqlite:sqlite-bundled:2.7.1")
    implementation("androidx.datastore:datastore-preferences:1.2.1")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.11.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-swing:1.11.0")
    // The QR code of Sync with phone (MIT).
    implementation("io.nayuki:qrcodegen:1.8.0")
    // The video player of File → Transcribe video calls the system's libmpv through it (Apache-2.0 / LGPL).
    implementation("net.java.dev.jna:jna:5.17.0")

    testImplementation("junit:junit:4.13.2")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.11.0")
    testImplementation("androidx.room:room-testing:2.8.5")
}

// The engines: one JNI library per CPU level (engine/CMakeLists.txt), built with CMake and Ninja.
// On Windows: MinGW-w64 gcc and a POSIX sh (the GitHub workflow's MSYS2 and Git for Windows).
val engineLevels = listOf("x86-64", "x86-64-v3")
val onWindows = System.getProperty("os.name").startsWith("Windows")
val nativeOsDir = if (onWindows) "windows-x64" else "linux-x64"
val windowsCompiler = if (onWindows) " -DCMAKE_C_COMPILER=gcc" else ""
val engineBuildTasks = engineLevels.map { level ->
    tasks.register<Exec>("buildEngine-$level") {
        val buildDir = layout.buildDirectory.dir("engine/$level")
        val dir = buildDir.get().asFile.invariantSeparatorsPath   // sh would eat Windows' backslashes
        inputs.dir("engine")
        outputs.dir(buildDir)
        // CMake skips bgjni, without an error, unless JAVA_HOME is set: use the JDK that runs Gradle.
        environment("JAVA_HOME", System.getProperty("java.home"))
        commandLine("sh", "-c",
            "cmake -S engine -B $dir -G Ninja -DCMAKE_BUILD_TYPE=Release -DBG_MARCH=$level$windowsCompiler > /dev/null && " +
                "cmake --build $dir > $dir.log 2>&1 || { grep -A40 '^FAILED' $dir.log || tail -30 $dir.log; exit 1; }")
    }
}

// What the app reads from its bundle: engine data in common/, native libraries per OS (compose.application.resources.dir).
val stageAppResources = tasks.register<Sync>("stageAppResources") {
    into(layout.buildDirectory.dir("app-resources"))
    from("engine-data") { into("common/engine-data") }
    engineLevels.forEachIndexed { i, level ->
        from(layout.buildDirectory.file("engine/$level/${System.mapLibraryName("bgjni-$level")}")) { into("$nativeOsDir/native") }
        // The GPU games' library: only where libvulkan was found at build time (engine/CMakeLists.txt).
        from(layout.buildDirectory.file("engine/$level/${System.mapLibraryName("vkgames-$level")}")) { into("$nativeOsDir/native") }
    }
    // The video player's library for the Windows packages, given by the GitHub workflow (-PlibmpvDll=... or -PlibmpvDir=...), with its licence.
    providers.gradleProperty("libmpvDll").orNull?.let { dll ->
        require(file(dll).isFile) { "libmpvDll: no such file: $dll" }
        from(dll) { into("$nativeOsDir/native") }
        from("packaging") { include("libmpv-*.txt"); into("$nativeOsDir/native") }
    }
    // Or a folder (-PlibmpvDir=...): libmpv-2.dll with the DLLs of the LGPL build beside it, and the notices (scripts/build-libmpv-lgpl-windows.sh).
    providers.gradleProperty("libmpvDir").orNull?.let { dir ->
        require(file("$dir/libmpv-2.dll").isFile) { "libmpvDir: no libmpv-2.dll in $dir" }
        from(dir) { include("*.dll", "libmpv-*.txt"); into("$nativeOsDir/native") }
    }
    dependsOn(engineBuildTasks)
}

compose.desktop {
    application {
        nativeDistributions.appResourcesRootDir.set(layout.buildDirectory.dir("app-resources"))
        mainClass = "com.boldblot.backgammonplyground.MainKt"
        jvmArgs("--enable-native-access=ALL-UNNAMED")
        nativeDistributions {
            // AppImage here is only the app folder; scripts/package-appimage.sh makes the single file from it.
            // Windows: the .msi; the portable .zip is createDistributable's folder, zipped by the GitHub workflow.
            targetFormats(TargetFormat.AppImage, TargetFormat.Deb, TargetFormat.Msi)
            packageName = "BackgammonPlyGround"
            packageVersion = desktopVersion
            description = "Play a world-class backgammon engine, review every game, learn from every mistake"
            vendor = "Bold Blot"
            licenseFile.set(project.file("LICENSE"))
            modules("java.sql", "jdk.unsupported", "jdk.management")   // jdk.management: the CPU level on Windows (EngineFiles)
            linux {
                packageName = "backgammon-plyground"
                debMaintainer = "support@boldblot.com"
                menuGroup = "Game"
                appCategory = "games"
                shortcut = true
                iconFile.set(project.file("src/main/composeResources/drawable/plyground_logo.png"))
            }
            windows {
                menuGroup = "Backgammon PlyGround"
                shortcut = true
                dirChooser = true
                perUserInstall = true
                // Never change: Windows recognizes an upgrade of the installed app by it.
                upgradeUuid = "f1d70c3f-1822-4627-a026-9814925ec6dc"
                iconFile.set(project.file("packaging/plyground.ico"))
            }
        }
    }
}

compose.resources {
    packageOfResClass = "com.boldblot.backgammonplyground.generated.resources"
    generateResClass = always
}

tasks.test {
    useJUnit()
    // Test classes side by side in several processes: -PbgTestForks=3 (one by default).
    maxParallelForks = providers.gradleProperty("bgTestForks").orNull?.toInt() ?: 1
    // Engine-backed tests run against a host build of the JNI library (-PbgHostLib=...); skipped without it.
    providers.gradleProperty("bgHostLib").orNull?.let { systemProperty("bg.hostlib", it) }
    // The GPU parity tests (T-Roller on the GPU equals the CPU bit for bit): only when asked, with -PbgGpuTests=true.
    providers.gradleProperty("bgGpuTests").orNull?.let { systemProperty("bg.gputests", it) }
    systemProperty("bg.datadir", file("engine-data/puretd").absolutePath)
    providers.gradleProperty("bgCalibrateGames").orNull?.let { systemProperty("bg.calibrate.games", it) }
    providers.gradleProperty("bgCalibrateSet").orNull?.let { systemProperty("bg.calibrate.set", it) }
    systemProperty("bg.exportdir", layout.buildDirectory.dir("mat-export").get().asFile.absolutePath)
    jvmArgs("--enable-native-access=ALL-UNNAMED")
}

tasks.matching { it.name == "prepareAppResources" }.configureEach { dependsOn(stageAppResources) }

// For scripts that start the app directly (no Gradle): java -cp "$(./gradlew -q printClasspath)" com.boldblot.backgammonplyground.MainKt
tasks.register("printClasspath") {
    dependsOn("classes", "prepareAppResources")
    doLast { println((sourceSets.main.get().runtimeClasspath).asPath) }
}
