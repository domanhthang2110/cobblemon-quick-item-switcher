plugins {
	id("java")
	id("dev.architectury.loom") version "1.9-SNAPSHOT"
	id("architectury-plugin") version "3.4-SNAPSHOT"
	id("maven-publish")
	kotlin("jvm") version "2.2.20"
}

version = property("mod_version") as String
group = property("maven_group") as String

val minecraft_version: String by project
val yarn_mappings: String by project
val loader_version: String by project
val fabric_api_version: String by project
val fabric_kotlin_version: String by project
val cobblemon_version: String by project

architectury {
	platformSetupLoomIde()
	fabric()
}

loom {
	splitEnvironmentSourceSets()
	silentMojangMappingsLicense()

	mixin {
		defaultRefmapName.set("mixins.${project.name}.refmap.json")
	}

	mods {
		create("cobblemon-quick-item-switcher") {
			sourceSet(sourceSets["main"])
			sourceSet(sourceSets["client"])
		}
	}
}

repositories {
	mavenCentral()
	maven("https://maven.impactdev.net/repository/development/")
	maven("https://oss.sonatype.org/content/repositories/snapshots")
	exclusiveContent {
		forRepository {
			maven {
				name = "Modrinth"
				url = uri("https://api.modrinth.com/maven")
			}
		}
		filter {
			includeGroup("maven.modrinth")
		}
	}
}

dependencies {
	minecraft("com.mojang:minecraft:$minecraft_version")
	mappings("net.fabricmc:yarn:$yarn_mappings:v2")
	modImplementation("net.fabricmc:fabric-loader:$loader_version")

	modImplementation("net.fabricmc.fabric-api:fabric-api:$fabric_api_version")
	modImplementation(fabricApi.module("fabric-command-api-v2", fabric_api_version))
	modImplementation("net.fabricmc:fabric-language-kotlin:$fabric_kotlin_version")

	modImplementation("com.cobblemon:fabric:$cobblemon_version")
}

tasks.processResources {
	inputs.property("version", project.version)

	filesMatching("fabric.mod.json") {
		expand("version" to project.version)
	}
}

tasks.withType<JavaCompile>().configureEach {
	options.release.set(21)
}

java {
	withSourcesJar()
	sourceCompatibility = JavaVersion.VERSION_21
	targetCompatibility = JavaVersion.VERSION_21
}

tasks.jar {
	val projectName = project.name
	inputs.property("projectName", projectName)

	from("LICENSE") {
		rename { "${it}_$projectName" }
	}
}

publishing {
	publications {
		create<MavenPublication>("mavenJava") {
			from(components["java"])
		}
	}
}
