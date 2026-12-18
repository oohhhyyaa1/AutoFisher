plugins {
    id("gg.essential.multi-version")
    id("gg.essential.defaults")
}

val modVersion = "1.0.3"
version = modVersion
group = "dev.autofisher"

base {
    archivesName.set("autofisher-${platform.mcVersionStr}")
}


tasks.processResources {
    inputs.property("modVersion", modVersion)
    filesMatching("mcmod.info") {
        expand("version" to modVersion, "mcversion" to platform.mcVersionStr)
    }
}
