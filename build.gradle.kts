import org.slf4j.event.Level

val modVer:   String by project
val modGroup: String by project
val authors:  String by project
val modID:    String by project
val mc:       String by project
val neo:      String by project
val kff:      String by project
val mappings: String by project

version = modVer
group   = modGroup
base.archivesName = modID

plugins {
    id("net.neoforged.moddev") version "2.0.106"
    kotlin("jvm") version "2.2.0"
    kotlin("plugin.serialization") version "2.2.0"
    idea
}

repositories {
    mavenCentral()

    /* KotlinForForge */
    maven {
        name = "DarkColour's Maven (KotlinForForge)"
        url  = uri("https://thedarkcolour.github.io/KotlinForForge/")
        content { includeGroup("thedarkcolour") }
    }
}

dependencies {
    implementation("thedarkcolour:kotlinforforge-neoforge:$kff")
}

neoForge {
    version = "21.1.$neo"

    parchment {
        mappingsVersion  = mappings
        minecraftVersion = mc
    }

    runs {

        create("client") {
            client()
            systemProperty("neoforge.enabledGameTestNamespaces", modID)
        }

        configureEach {
            systemProperty("forge.logging.markers", "REGISTRIES")
            logLevel = Level.DEBUG
        }
    }

    mods {
        create(modID) {
            sourceSet(sourceSets.main.get())
        }
    }
}

val genMetadata = tasks.register<ProcessResources>("genMetadata") {
    val replaceProperties = mapOf(
        "version" to modVer,
        "authors" to authors
    )

    filesMatching("META-INF/neoforge.mods.toml") {
        expand(replaceProperties)
        from("src/main/resources")
        into("build/generated/sources/modMetadata")
    }
}
sourceSets.main {
    resources { srcDir(genMetadata) }
}
neoForge.ideSyncTask(genMetadata)



java.toolchain.languageVersion = JavaLanguageVersion.of(21)

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
}

idea {
    module {
        isDownloadSources = true
        isDownloadJavadoc = true
    }
}

tasks.withType<Wrapper>() { distributionType = Wrapper.DistributionType.BIN }