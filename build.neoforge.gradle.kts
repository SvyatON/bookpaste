import java.util.Properties

plugins {
    id("dev.kikugie.stonecutter")
    id("net.neoforged.moddev") version "2.0.141"
}

val target = Properties().apply {
    rootProject.file("versions/dependencies/${sc.current.version}.properties").inputStream().use { load(it) }
}
fun targetProperty(key: String): String = target.getProperty(key)?.takeIf { it.isNotBlank() }
    ?: error("Missing $key for ${sc.current.project}")
require(sc.current.project.endsWith("-neoforge"))
require(targetProperty("minecraft_version") == sc.current.version)
val javaRelease = targetProperty("java_version").toInt()
version = "${property("mod_version")}+${targetProperty("version_suffix")}"
group = property("maven_group").toString()
base.archivesName.set("${property("archives_base_name")}-neo")
java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(javaRelease))
    withSourcesJar()
}
sourceSets.main {
    java.setSrcDirs(listOf(rootProject.file("src/neoforge/java"), rootProject.file("src/mojang/java")))
    java.source(objects.sourceDirectorySet("sharedJava", "Shared BookPaste code").apply {
        srcDir(rootProject.file("src/main/java"))
        include(
            "**/AtomicConfigFile.java", "**/BookPasteConfig.java", "**/BookPasteConfigLayout.java", "**/BookPageLimitInfo.java",
            "**/BookPasteScreenHandler.java", "**/PasteFormatMode.java", "**/ScholarPageAccess.java",
            "**/ScholarCloseGuardMixin.java", "**/ScholarSignatureGuardMixin.java",
            "**/ScribblePageAccess.java", "**/ServerBookCapabilities.java", "**/PasteUndo.java",
            "**/CursorPaste.java", "**/EditorSelection.java", "**/BookPagePolicy.java", "**/BookLimitNotice.java"
        )
    })
    resources.setSrcDirs(listOf(rootProject.file("src/main/resources")))
    resources.exclude("fabric.mod.json")
}
neoForge {
    version = providers.gradleProperty("neoforge_version").orElse(targetProperty("neoforge_version")).get()
    runs {
        create("client") { client(); gameDirectory.set(project.file("run/client")) }
        create("server") { server(); programArguments.add("--nogui"); gameDirectory.set(project.file("run/server")) }
    }
    mods { create("bookpaste") { sourceSet(sourceSets.main.get()) } }
}
tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release.set(javaRelease)
}
tasks.processResources {
    val props = mapOf(
        "version" to project.version,
        "neoforge_min_version" to targetProperty("neoforge_min_version"),
        "minecraft_dependency" to targetProperty("minecraft_dependency"),
        "mixin_java" to "JAVA_$javaRelease"
    )
    inputs.properties(props)
    filesMatching(listOf("META-INF/neoforge.mods.toml", "bookpaste.mixins.json")) { expand(props) }
    filesMatching("bookpaste.mixins.json") {
        filter { line: String ->
            if (line.contains("BookSigningLimitGuardMixin") || line.contains("BookPasteMixinPlugin")
                    || line.contains("ViaFabric")) null else line
        }
    }
}
tasks.withType<Jar>().configureEach {
    from(rootProject.file("LICENSE"))
    from(rootProject.file("NOTICE"))
    duplicatesStrategy = DuplicatesStrategy.FAIL
}
val releaseDir = rootProject.layout.buildDirectory.dir("release/${property("mod_version")}/neoforge")
tasks.jar { destinationDirectory.set(releaseDir) }
val sourceJar = tasks.named<Jar>("sourcesJar") {
    destinationDirectory.set(releaseDir.map { it.dir("sources") })
}
val releaseFiles = files(tasks.jar.flatMap { it.archiveFile }, sourceJar.flatMap { it.archiveFile })

val collectMod = tasks.register("collectMod") {
    group = "distribution"
    dependsOn(releaseFiles)
}
rootProject.tasks.named("buildAll") {
    inputs.files(releaseFiles)
}
tasks.build { dependsOn(collectMod) }
