import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidMultiplatformLibrary)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.mavenPublish)
}

kotlin {
    listOf(
        iosArm64(),
        iosSimulatorArm64()
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "SwingTips"
            isStatic = true
        }
    }

    jvm()

    js {
        browser()
    }

    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        browser()
    }

    android {
        namespace = "cn.enaium.swing.tips.sample"
        compileSdk = libs.versions.android.compileSdk.get().toInt()
        minSdk = libs.versions.android.minSdk.get().toInt()

        compilerOptions {
            jvmTarget = JvmTarget.JVM_11
        }
    }

    sourceSets {
        commonMain.dependencies {
            api("cn.enaium.swing:swing-kmp:1.0.1")
            api("cn.enaium.swing:swing-kmp-FlatLaf:1.0.1")
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.ui)
            implementation(libs.compose.uiToolingPreview)
            implementation(libs.kotlinx.datetime)
            implementation(libs.kotlinx.coroutinesCore)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
        jvmTest.dependencies {
            implementation(compose.desktop.currentOs)
            implementation(libs.compose.uiTest)
            implementation(libs.kotlinx.coroutinesSwing)
            implementation(libs.kotlin.testJunit)
            implementation(libs.junit)
        }
    }
}

group = "cn.enaium.swing"
version = providers.gradleProperty("VERSION_NAME").getOrElse("1.0.0")

mavenPublishing {
    coordinates(artifactId = rootProject.name)
    publishToMavenCentral()

    // An explicit signAllPublications property is handled by the plugin itself.
    val hasSigningKey = providers.gradleProperty("signingInMemoryKey").isPresent ||
        providers.gradleProperty("signing.secretKeyRingFile").isPresent
    if (hasSigningKey && !providers.gradleProperty("signAllPublications").isPresent) {
        signAllPublications()
    }

    pom {
        val repository = "github.com/Enaium/${rootProject.name}"
        name.set("Swing KMP Tips")
        description.set("Interactive Compose Multiplatform examples adapted from Java Swing Tips.")
        url.set("https://$repository")
        licenses {
            license {
                name.set("MIT License")
                url.set("https://opensource.org/license/mit/")
                distribution.set("repo")
            }
        }
        developers {
            developer {
                id.set("enaium")
                name.set("Enaium")
                url.set("https://github.com/Enaium")
            }
        }
        scm {
            url.set("https://$repository")
            connection.set("scm:git:https://$repository.git")
            developerConnection.set("scm:git:ssh://git@$repository.git")
        }
    }
}
