import net.fabricmc.loom.api.LoomGradleExtensionAPI
import org.gradle.kotlin.dsl.getByType

plugins {
    id("idea")
    id("fabric-loom") version "1.19-SNAPSHOT" apply false
    id("net.fabricmc.fabric-loom") version "1.19-SNAPSHOT" apply false
    id("net.neoforged.moddev") version "2.0.147" apply false
    id("maven-publish")
    id("me.modmuss50.mod-publish-plugin") version "1.1.0"
    id("org.jetbrains.kotlin.jvm") version "2.4.20"
    id("com.google.devtools.ksp") version "2.3.6"
    id("dev.kikugie.fletching-table.fabric") version "0.1.0-alpha.23" apply false
    id("dev.kikugie.fletching-table.neoforge") version "0.1.0-alpha.23" apply false
}

val modVersion: String = providers.gradleProperty("mod_version").get()
val mavenGroup: String = providers.gradleProperty("maven_group").get()

version = modVersion
group = mavenGroup

// val isFabric = stonecutter.current.project.endsWith("-fabric")
// val isNeoForge = stonecutter.current.project.endsWith("-neoforge")
// val mcVersion = stonecutter.current.version
val isFabric = project.name.endsWith("-fabric")
val isNeoForge = project.name.endsWith("-neoforge")
val mcVersion = stonecutter.current.version  // This one is fine, version is global state

val loader = when {
    isFabric -> "fabric"
    isNeoForge -> "neoforge"
    else -> error("Unknown loader for project ${project.name}")
}

println("[${project.rootDir}] ${project.version} - Minecraft Version is $mcVersion ($loader)")

stonecutter {
    constants.match(loader, "fabric", "neoforge")
}

base {
    archivesName.set("${rootProject.name}-$mcVersion-$loader")
}

sourceSets {
    main {
        if (isFabric) {
        	kotlin.srcDir(rootProject.file("src/fabric/kotlin"))
        	resources.srcDir(rootProject.file("src/fabric/resources"))
        } else
        if (isNeoForge) {
            kotlin.srcDir(rootProject.file("src/neoforge/kotlin"))
            resources.srcDir(rootProject.file("src/neoforge/resources"))
        }
    }
}

if (isFabric) {
    apply(
        plugin = if (mcVersion == "1.21.11") {
            "fabric-loom"
        } else {
            "net.fabricmc.fabric-loom"
        }
    )
    apply(plugin = "dev.kikugie.fletching-table.fabric")
} else if (isNeoForge) {
    apply(plugin = "net.neoforged.moddev")
}

data class FabricVersionSet(
    val loader: String,
    val fabricApi: String,
    val fabricKotlin: String
)

val fabricVersions = when (mcVersion) {
    "1.21.11" -> FabricVersionSet(
        loader = "0.19.5",
        fabricApi = "0.141.6+1.21.11",
        fabricKotlin = "1.14.1+kotlin.2.4.20"
    )

    "26.1.2" -> FabricVersionSet(
        loader = "0.19.5",
        fabricApi = "0.155.3+26.1.2",
        fabricKotlin = "1.14.1+kotlin.2.4.20"
    )

    "26.2" -> FabricVersionSet(
        loader = "0.19.5",
        fabricApi = "0.160.0+26.2",
        fabricKotlin = "1.14.1+kotlin.2.4.20"
    )

    "26.3" -> FabricVersionSet(
        loader = "0.19.5",
        fabricApi = "0.160.5+26.3",
        fabricKotlin = "1.14.1+kotlin.2.4.20"
    )

    // Fabric API for 26.4 requires Fabric Loader >=0.20.0.
    "26.4" -> FabricVersionSet(
        loader = "0.20.1",
        fabricApi = "0.169.2+26.4",
        fabricKotlin = "1.14.1+kotlin.2.4.20"
    )

    "26.4.1" -> FabricVersionSet(
        loader = "0.20.1",
        fabricApi = "0.170.0+26.4.1",
        fabricKotlin = "1.14.1+kotlin.2.4.20"
    )

    else -> error("No Fabric versions configured for $mcVersion")
}

data class NeoForgeVersionSet(
    val kotlinforforge: String,
    val neoforgeVersion: String,
    val neoforgeVersionRange: String,
    val minecraftVersionRange: String
)

val neoforgeVersions = when (mcVersion) {
    "1.21.11" -> NeoForgeVersionSet(
        kotlinforforge = "6.3.0",
        neoforgeVersion = "21.11.45",
        neoforgeVersionRange = "[21.11,)",
        minecraftVersionRange = "[1.21.11,)"
    )

    "26.1.2" -> NeoForgeVersionSet(
        kotlinforforge = "6.3.0",
        neoforgeVersion = "26.1.2.109",
        neoforgeVersionRange = "[26.1,)",
        minecraftVersionRange = "[26.1,)"
    )

    "26.2" -> NeoForgeVersionSet(
        kotlinforforge = "6.4.0",
        neoforgeVersion = "26.2.0.90",
        neoforgeVersionRange = "[26.2,)",
        minecraftVersionRange = "[26.2,)"
    )

    "26.3" -> NeoForgeVersionSet(
        kotlinforforge = "6.4.0",
        neoforgeVersion = "26.3.0.76",
        neoforgeVersionRange = "[26.3.0.76,)",
        minecraftVersionRange = "[26.3,)"
    )

    "26.4" -> NeoForgeVersionSet(
        kotlinforforge = "6.6.0",
        neoforgeVersion = "26.4.0.21-beta",
        neoforgeVersionRange = "[26.4.0.21-beta,)",
        minecraftVersionRange = "[26.4,)"
    )

    "26.4.1" -> NeoForgeVersionSet(
        kotlinforforge = "6.6.0",
        neoforgeVersion = "26.4.1.3-beta",
        neoforgeVersionRange = "[26.4.1.0-beta,)",
        minecraftVersionRange = "[26.4.1,)"
    )

    else -> error("No NeoForge versions configured for $mcVersion")
}

repositories {
    maven {
        name = "Kotlin for Forge"
        url = uri("https://thedarkcolour.github.io/KotlinForForge/")
    }
    maven {
        name = "CaffeineMC"
        url = uri("https://maven.caffeinemc.net/releases")
    }
}

if (isFabric) {
    configure<net.fabricmc.loom.api.LoomGradleExtensionAPI> {
        mods {
            create("no-fog-perfected") {
                sourceSet(sourceSets.main.get())
            }
        }
    }
} else if (isNeoForge) {
    configure<net.neoforged.moddevgradle.dsl.NeoForgeExtension> {
        version = neoforgeVersions.neoforgeVersion
        runs {
            create("client") {
                client()
            }
        }
        mods {
            create("no_fog_perfected") {
                sourceSet(sourceSets.main.get())
            }
        }
    }
}

// Kotlin for Forge caps its supported Minecraft range; for versions newer than the
// latest KFF release we repackage kffmod with the upper bound removed. This only fixes the
// dev environment - players still run the real KFF, which refuses to load on these versions,
// so publishing is skipped for them (see `publishMods` below).
val kffNeedsPatch = false

val patchedKff = configurations.create("patchedKff")

val unzipKff = tasks.register<Copy>("unzipKff") {
    val jarFile = provider { patchedKff.files.firstOrNull() }
    dependsOn(patchedKff)

    from(provider { jarFile.get()?.let { zipTree(it) } ?: files() })
    into(layout.buildDirectory.dir("tmp/unzipKff"))

    doLast {
        val tomlFile = layout.buildDirectory.file("tmp/unzipKff/META-INF/neoforge.mods.toml").get().asFile
        if (tomlFile.exists()) {
            var content = tomlFile.readText()
            content = content.replace(Regex("""versionRange="\[1\.21\.9,[^)\]]*\)""""), "versionRange=\"[1.21.9,)\"")
            tomlFile.writeText(content)
        }
    }
}

val patchKotlinForForge = tasks.register<Zip>("patchKotlinForForge") {
    dependsOn(unzipKff)
    from(layout.buildDirectory.dir("tmp/unzipKff"))
    archiveFileName.set("kffmod-neoforge-patched.jar")
    destinationDirectory.set(layout.buildDirectory.dir("libs"))
}

// Sodium's config API is only additive between 0.8 and 0.9. 1.21.11 has no Mojang-named
// Sodium API artifact, so it compiles against the 26.1.2 one (identical signatures).
val sodiumApiVersion = when (mcVersion) {
    "26.2", "26.3" -> "0.9.2+mc$mcVersion"
    "26.4", "26.4.1" -> "0.9.4+mc26.4"
    else -> "0.9.2+mc26.1.2"
}

dependencies {
    if (kffNeedsPatch) {
        "patchedKff"("thedarkcolour:kffmod-neoforge:${neoforgeVersions.kotlinforforge}")
    }
    if (isFabric) {
        add("minecraft", "com.mojang:minecraft:$mcVersion")

        if (mcVersion == "1.21.11") {
            add("mappings", project.extensions.getByType<LoomGradleExtensionAPI>().officialMojangMappings())

            add("modImplementation", "net.fabricmc:fabric-loader:${fabricVersions.loader}")
            add("modImplementation", "net.fabricmc.fabric-api:fabric-api:${fabricVersions.fabricApi}")
            add("modImplementation", "net.fabricmc:fabric-language-kotlin:${fabricVersions.fabricKotlin}")
        } else {
            add("implementation", "net.fabricmc:fabric-loader:${fabricVersions.loader}")
            add("implementation", "net.fabricmc.fabric-api:fabric-api:${fabricVersions.fabricApi}")
            add("implementation", "net.fabricmc:fabric-language-kotlin:${fabricVersions.fabricKotlin}")
        }
        add("compileOnly", "net.caffeinemc:sodium-fabric-api:$sodiumApiVersion")
    } else if (isNeoForge) {
        add("compileOnly", "net.caffeinemc:sodium-neoforge-api:$sodiumApiVersion")
        if (kffNeedsPatch) {
            val kff = dependencies.create("thedarkcolour:kotlinforforge-neoforge:${neoforgeVersions.kotlinforforge}") as ModuleDependency
            kff.exclude(mapOf("group" to "thedarkcolour", "module" to "kffmod-neoforge"))
            "implementation"(kff)
            "implementation"(files(patchKotlinForForge.map { it.archiveFile.get() }))
        } else {
            "implementation"("thedarkcolour:kotlinforforge-neoforge:${neoforgeVersions.kotlinforforge}")
        }
    }
}

val minecraftDependency = when {
    mcVersion == "1.21.11" -> ">=1.21.11 <1.22"
    mcVersion.startsWith("26.1") -> ">=26.1 <26.2"
    mcVersion.startsWith("26.2") -> ">=26.2 <26.3"
    mcVersion.startsWith("26.3") -> ">=26.3 <26.4"
    mcVersion == "26.4" -> ">=26.4 <26.5"
    mcVersion == "26.4.1" -> ">=26.4.1 <26.5"
    else -> error("No minecraft dependency range configured for $mcVersion")
}

tasks.withType<ProcessResources>().configureEach {
    inputs.property("version", project.version)
    inputs.property("minecraft_dependency", minecraftDependency)

    if (isFabric) {
        inputs.property("loader_version", fabricVersions.loader)
        filesMatching("fabric.mod.json") {
            expand(
                "version" to project.version,
                "minecraft_dependency" to minecraftDependency,
                "loader_version" to fabricVersions.loader
            )
        }
    } else if (isNeoForge) {
        // NeoForge 26.2+'s mod list shows a square `iconFile`; older versions only know `logoFile`.
        val logoProperty = if (stonecutter.eval(mcVersion, ">=26.2")) "iconFile" else "logoFile"
        inputs.property("logo_property", logoProperty)
        inputs.property("neoforge_version_range", neoforgeVersions.neoforgeVersionRange)
        inputs.property("minecraft_version_range", neoforgeVersions.minecraftVersionRange)
        inputs.property("kotlinforforge_version", neoforgeVersions.kotlinforforge)
        filesMatching("META-INF/neoforge.mods.toml") {
            expand(
                "version" to project.version,
                "neoforge_version_range" to neoforgeVersions.neoforgeVersionRange,
                "minecraft_version_range" to neoforgeVersions.minecraftVersionRange,
                "kotlinforforge_version" to neoforgeVersions.kotlinforforge,
                "logo_property" to logoProperty
            )
        }
    }
}

val javaVersion = when {
    mcVersion == "1.21.11" -> JavaVersion.VERSION_21
    mcVersion.startsWith("26.") -> JavaVersion.VERSION_25
    else -> error("No Java version configured for $mcVersion")
}

val kotlinJvmTarget = when {
    mcVersion == "1.21.11" -> org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_21
    mcVersion.startsWith("26.") -> org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_25
    else -> error("No Kotlin JVM target configured for $mcVersion")
}

tasks.withType<JavaCompile>().configureEach {
    options.release.set(
        when {
            mcVersion == "1.21.11" -> 21
            mcVersion.startsWith("26.") -> 25
            else -> error("No Java release configured for $mcVersion")
        }
    )
}

kotlin {
    compilerOptions {
        jvmTarget.set(kotlinJvmTarget)
    }
}


java {
    withSourcesJar()
    sourceCompatibility = javaVersion
    targetCompatibility = javaVersion
}

tasks.named<Jar>("jar").configure {
    inputs.property("projectName", project.name)
    from("LICENSE") {
        rename { "${it}_${project.name}" }
    }
}

publishMods {
    // `DRY_RUN=1 ./gradlew publishMods` builds and validates everything without uploading
    dryRun.set(providers.environmentVariable("DRY_RUN").isPresent)

    // 1. Set the release file based on the active loader
    if (isFabric) {
        if (mcVersion == "1.21.11") {
            file.set(tasks.named<net.fabricmc.loom.task.RemapJarTask>("remapJar").get().archiveFile)
        } else {
            file.set(tasks.named<Jar>("jar").get().archiveFile)
        }
        modLoaders.add("fabric")
    } else if (isNeoForge) {
        file.set(tasks.named<Jar>("jar").get().archiveFile)
        modLoaders.add("neoforge")
    }

    // 2. Read the changelog file from your root project folder
    val changelogFile = rootProject.file("CHANGELOG.md")
    if (changelogFile.exists()) {
        changelog.set(changelogFile.readText())
    } else {
        changelog.set("No changelog provided for this release.")
    }

    // Set release type (STABLE, BETA, or ALPHA)
    type.set(me.modmuss50.mpp.ReleaseType.STABLE)

    displayName.set("mc$mcVersion-$modVersion-$loader")

    // 3. Modrinth Configuration
    // While KFF needs patching, the jar can't load in a real NeoForge install - don't upload it.
    val modrinthToken = providers.environmentVariable("MODRINTH_TOKEN")
    if (modrinthToken.isPresent && !kffNeedsPatch) {
        modrinth {
            accessToken.set(modrinthToken)
            projectId.set("KtwO5TWA") 
            minecraftVersions.add(mcVersion)

            // Adapt dependencies based on the loader
            if (isFabric) {
                requires("fabric-api", "fabric-language-kotlin")
            } else if (isNeoForge) {
                requires("kotlin-for-forge")
            }
        }
    }

    // 4. CurseForge Configuration
    val curseforgeToken = providers.environmentVariable("CURSEFORGE_TOKEN")
    if (curseforgeToken.isPresent && !kffNeedsPatch) {
        curseforge {
            accessToken.set(curseforgeToken)
            projectId.set("1714461")
            projectSlug.set("no-fog-perfected")
            minecraftVersions.add(mcVersion)
            javaVersions.add(javaVersion)
            clientRequired.set(true)
            serverRequired.set(false)

            if (isFabric) {
                requires("fabric-api", "fabric-language-kotlin")
            } else if (isNeoForge) {
                requires("kotlin-for-forge")
            }
        }
    }
}
