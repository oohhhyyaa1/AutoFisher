plugins {
    id("gg.essential.multi-version.root")
}

preprocess {
    // The sources in /src are written against the "main project" (see versions/mainProject)
    // and are converted for every other version by the preprocessor.
    val forge11202 = createNode("1.12.2-forge", 11202, "mcp")
    val forge10809 = createNode("1.8.9-forge", 10809, "mcp")
    forge11202.link(forge10809, file("versions/1.12.2-1.8.9.txt"))
}
