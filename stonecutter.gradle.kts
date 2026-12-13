plugins {
    id("dev.kikugie.stonecutter")
    id("net.minecraftforge.gradle") version "7.0.29" apply false
    id("net.minecraftforge.jarjar") version "0.2.3" apply false
    id("net.minecraftforge.renamer") version "1.0.19" apply false
}

val releaseVersion = providers.gradleProperty("mod_version").get()
require(releaseVersion.matches(Regex("[A-Za-z0-9][A-Za-z0-9._+-]*"))) { "Invalid mod_version" }

subprojects {
    layout.buildDirectory.set(rootProject.layout.buildDirectory.dir("work/$releaseVersion/$name"))
}

stonecutter active "1.21.11-fabric"

stonecutter parameters {
    constants {
        match(current.project.substringAfterLast('-'), "fabric", "forge", "neoforge")
    }
}

val nodes = stonecutter.tree.nodes.map { it.project.name }

val releaseDir = layout.buildDirectory.dir("release/$releaseVersion")

tasks.register("buildAll") {
    group = "build"
    description = "Builds all Stonecutter targets and checks their release archives"
    dependsOn(nodes.map { ":$it:build" })

    val expectedCount = nodes.size * 2
    doLast {
        val expected = inputs.files.files
        check(expected.size == expectedCount) { "Expected one mod and one sources JAR per target" }
        val actual = releaseDir.get().asFile.walkTopDown().filter { it.isFile }.toSet()
        check(actual == expected) {
            "Release contents differ from the declared outputs. Missing: ${expected - actual}; " +
                "unexpected (move these elsewhere): ${actual - expected}"
        }
    }
}

tasks.register("buildAndCollect") {
    group = "build"
    dependsOn("buildAll")
}

tasks.register("listTargets") {
    group = "help"
    doLast {
        nodes.forEach { println(it) }
    }
}
