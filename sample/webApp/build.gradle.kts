import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import org.jetbrains.kotlin.gradle.targets.js.webpack.KotlinWebpack

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

kotlin {
    js {
        browser()
        binaries.executable()
    }

    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        browser()
        binaries.executable()
    }

    sourceSets {
        commonMain.dependencies {
            implementation(project(":sample"))
            implementation(libs.compose.ui)
        }
    }
}

// The full 1,212-page gallery produces a large production bundle. The default
// Node heap is too small for terser's worker threads, so give webpack more room.
tasks.withType<KotlinWebpack>().configureEach {
    nodeArgs.add("--max-old-space-size=8192")
}
