import org.gradle.plugin.compatibility.compatibility
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinVersion

plugins {
    `kotlin-dsl`
    signing
    alias(libs.plugins.pluginPublish)
    alias(libs.plugins.defaults)
    alias(libs.plugins.metadata)
}

group = "io.github.sgtsilvio.gradle"

metadata {
    moduleName = "$group.oci"
    readableName = "OCI Gradle Plugin"
    description = "Gradle plugin to ease using and producing (multi-arch) OCI images without requiring external tools"
    license {
        apache2()
    }
    developers {
        register("SgtSilvio") {
            fullName = "Silvio Giebl"
        }
    }
    github {
        org = "SgtSilvio"
        issues()
    }
}

kotlin {
    jvmToolchain(25)
    compilerOptions.moduleName = metadata.moduleName
}

tasks.compileKotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_11
        apiVersion = KotlinVersion.KOTLIN_2_0
        languageVersion = KotlinVersion.KOTLIN_2_0
    }
}

tasks.compileJava {
    javaCompiler = javaToolchains.compilerFor {
        languageVersion = JavaLanguageVersion.of(11)
    }
}

repositories {
    mavenCentral()
}

dependencies {
    implementation(libs.caffeine)
    implementation(libs.commons.codec)
    implementation(libs.commons.compress)
    implementation(libs.commons.io)
    implementation(libs.commons.lang)
    implementation(libs.json)
    implementation(libs.reactor.kotlin)
    implementation(libs.reactor.netty) {
        exclude("io.netty", "netty-transport-native-epoll")
        exclude("io.netty.incubator", "netty-incubator-codec-native-quic")
    }
    implementation(platform(libs.netty.bom))
    runtimeOnly(variantOf(libs.netty.resolver.dns.native.macos) { classifier("osx-aarch_64") })
    runtimeOnly(variantOf(libs.netty.resolver.dns.native.macos) { classifier("osx-x86_64") })
    implementation(libs.oci.registry)
}

gradlePlugin {
    plugins {
        create("oci") {
            id = metadata.moduleName.get()
            implementationClass = "${metadata.moduleName.get()}.OciPlugin"
            tags = listOf("oci", "oci-image", "docker", "docker-image", "multi-arch")
            compatibility {
                features {
                    configurationCache = true
                    isolatedProjects = true
                }
            }
        }
    }
}

signing {
    val signingKey = providers.gradleProperty("signingKey").orNull
    val signingPassword = providers.gradleProperty("signingPassword").orNull
    useInMemoryPgpKeys(signingKey, signingPassword)
}

testing {
    suites {
        withType<JvmTestSuite> {
            useJUnitJupiter(libs.versions.junit.jupiter)
        }
        register<JvmTestSuite>("functionalTest") {
            dependencies {
                implementation(libs.json)
            }
            targets.configureEach {
                testTask {
                    systemProperty("java.home.11", javaHome(11))
                    systemProperty("java.home.17", javaHome(17))
                    environment(
                        "ORG_GRADLE_PROJECT_dockerHubUsername" to ToStringProvider(providers.gradleProperty("dockerHubUsername")),
                        "ORG_GRADLE_PROJECT_dockerHubPassword" to ToStringProvider(providers.gradleProperty("dockerHubPassword")),
                    )
                }
            }
        }
    }

    tasks.check {
        dependsOn(suites)
    }

    gradlePlugin {
        testSourceSets(sourceSets["functionalTest"])
    }
}

fun javaHome(javaVersion: Int): String =
    javaToolchains.launcherFor { languageVersion = JavaLanguageVersion.of(javaVersion) }
        .get().metadata.installationPath.asFile.absolutePath

class ToStringProvider(private val provider: Provider<String>) {
    override fun toString() = provider.get()
}
