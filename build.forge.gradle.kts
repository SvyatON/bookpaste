import java.util.Properties

plugins {
    `java-library`
    id("dev.kikugie.stonecutter")
    id("net.minecraftforge.gradle")
    id("net.minecraftforge.jarjar")
    id("net.minecraftforge.renamer")
}

val target = Properties().apply {
    rootProject.file("versions/dependencies/${sc.current.version}.properties").inputStream().use { load(it) }
}
fun targetProperty(key: String): String = target.getProperty(key)?.takeIf { it.isNotBlank() }
    ?: error("Missing $key for ${sc.current.project}")
require(sc.current.project.endsWith("-forge"))
val mc = targetProperty("minecraft_version")
val javaRelease = targetProperty("java_version").toInt()
version = "${property("mod_version")}+${targetProperty("forge_version_suffix")}"
group = property("maven_group").toString()
base.archivesName.set("${property("archives_base_name")}-forge")
java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(javaRelease))
    withSourcesJar()
}
sourceSets.main {
    java.setSrcDirs(listOf(rootProject.file("src/forge/java"), rootProject.file("src/mojang/java")))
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
    resources.setSrcDirs(listOf(rootProject.file("src/main/resources"), rootProject.file("src/forge/resources")))
    resources.exclude("fabric.mod.json", "META-INF/neoforge.mods.toml", "bookpaste.mixins.json")
}
minecraft {
    if (gradle.startParameter.isOffline) mavenizerArguments.addAll("--offline", "--cache-only")
    mappings("official", mc)
    runs {
        register("client") { workingDir = layout.projectDirectory.dir("run/client") }
        register("server") {
            workingDir = layout.projectDirectory.dir("run/server")
            args("--nogui")
        }
    }
}
repositories {
    minecraft.mavenizer(this)
    maven(fg.forgeMaven)
    maven(fg.minecraftLibsMaven)
    mavenCentral()
}
configurations.configureEach {
    resolutionStrategy.force("net.sf.jopt-simple:jopt-simple:5.0.4")
}
jarJar.register { archiveClassifier = "dev" }
dependencies {
    implementation(minecraft.dependency(project.name, "net.minecraftforge:forge:$mc-${targetProperty("forge_version")}"))
    annotationProcessor("org.spongepowered:mixin:0.8.5:processor")
    annotationProcessor("io.github.llamalad7:mixinextras-common:0.5.3")
    compileOnly("io.github.llamalad7:mixinextras-common:0.5.3")
    implementation("io.github.llamalad7:mixinextras-forge:0.5.3")
    "jarJar"("io.github.llamalad7:mixinextras-forge:0.5.3") { isTransitive = false }
}
renamer.mappings(minecraft.getDependency(project.name).toSrg)
renamer.enableMixinRefmaps {
    config("bookpaste.forge.mixins.json")
    refMap.set("bookpaste.forge.refmap.json")
    source(sourceSets.main.get())
}
tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release.set(javaRelease)
}
tasks.processResources {
    val props = mapOf(
        "version" to project.version,
        "forge_min_version" to targetProperty("forge_min_version"),
        "minecraft_dependency" to targetProperty("forge_minecraft_dependency"),
        "mixin_java" to "JAVA_$javaRelease"
    )
    inputs.properties(props)
    filesMatching(listOf("META-INF/mods.toml", "bookpaste.forge.mixins.json")) { expand(props) }
}
tasks.withType<Jar>().configureEach {
    duplicatesStrategy = DuplicatesStrategy.FAIL
}
tasks.jar {
    from(rootProject.file("LICENSE"))
    from(rootProject.file("NOTICE"))
    archiveClassifier = "slim"
    manifest.attributes("MixinConfigs" to "bookpaste.forge.mixins.json")
    from(sourceSets.main.get().extensions.extraProperties.get("refMapFile")!!) { rename { "bookpaste.forge.refmap.json" } }
}
val releaseDir = rootProject.layout.buildDirectory.dir("release/${property("mod_version")}/forge")
val sourceJar = tasks.named<Jar>("sourcesJar") {
    destinationDirectory.set(releaseDir.map { it.dir("sources") })
    from(rootProject.file("LICENSE"))
    from(rootProject.file("NOTICE"))
}
val releaseName = "${base.archivesName.get()}-$version.jar"
val releaseJar = renamer.classes("reobfJarJar", tasks.named<Jar>("jarJar")) {
    javaLauncher.set(javaToolchains.launcherFor { languageVersion.set(JavaLanguageVersion.of(javaRelease)) })
    map.setFrom(renamer.mixin.generatedMappings.flatMap { it.output })
    output.set(releaseDir.map { it.file(releaseName) })
}.flatMap { it.output }
val releaseFiles = files(releaseJar, sourceJar.flatMap { it.archiveFile })

val collectMod = tasks.register("collectMod") {
    group = "distribution"
    dependsOn(releaseFiles)
}
rootProject.tasks.named("buildAll") {
    inputs.files(releaseFiles)
}
tasks.build { dependsOn(collectMod) }
