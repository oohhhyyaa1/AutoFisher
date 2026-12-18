pluginManagement {
    repositories {
        gradlePluginPortal()
        mavenCentral()
        maven("https://repo.essential.gg/repository/maven-public")
        maven("https://maven.architectury.dev")
        maven("https://maven.fabricmc.net")
        maven("https://maven.minecraftforge.net")
    }
    plugins {
        val egtVersion = "0.7.5"
        id("gg.essential.multi-version.root") version egtVersion
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

rootProject.name = "autofisher"
rootProject.buildFileName = "root.gradle.kts"

// Add a new Minecraft version by adding it here AND in root.gradle.kts.
listOf(
    "1.8.9-forge",
    "1.12.2-forge",
).forEach { version ->
    include(":$version")
    project(":$version").apply {
        projectDir = file("versions/$version")
        buildFileName = "../../build.gradle.kts"
    }
}
