plugins {
    kotlin("jvm") version "2.3.20"

    alias(libs.plugins.antlr)
    alias(libs.plugins.dotenv)
    alias(libs.plugins.publish)
    alias(libs.plugins.commons)
}

group = project.property("group") as String
version = project.property("version") as String

repositories {
    mavenCentral()
}

dependencies {
    antlr(libs.antlr)
    implementation(libs.antlr.runtime)
}

kotlin {
    jvmToolchain(21)
}

publishing {
    publications {
        create<MavenPublication>("maven") {
            artifactId = project.property("artifact") as String

            from(components["java"])
        }
    }

    repositories {
        maven {
            url = uri("https://repo.repsy.io/lyranie/maven")
            credentials {
                username = env.fetch("REPSY_USERNAME", "")
                password = env.fetch("REPSY_PASSWORD", "")
            }
        }
    }
}

tasks {
    publish {
        dependsOn(build)
    }

    generateGrammarSource {
        arguments = listOf("-visitor", "-no-listener")
    }

    compileKotlin {
        dependsOn(generateGrammarSource)
    }

    compileTestKotlin {
        dependsOn(generateTestGrammarSource)
    }

    runKtlintCheckOverMainSourceSet {
        dependsOn(generateGrammarSource)
    }

    runKtlintCheckOverTestSourceSet {
        dependsOn(generateTestGrammarSource)
    }
}
