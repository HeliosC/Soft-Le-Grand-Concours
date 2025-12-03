import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.jetbrainsCompose)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.kotlinxSerialization)
}

kotlin {
    jvm("desktop")
    
    sourceSets {
        val desktopMain by getting
        
        commonMain.dependencies {
            //val composeBom = project.dependencies.platform("androidx.compose:compose-bom:2025.10.01")
            implementation(project.dependencies.platform(libs.androidx.compose.bom))

            implementation(compose.runtime)
            implementation(compose.foundation)
            implementation(compose.material)
            implementation(compose.ui)
            implementation(compose.components.resources)
            implementation(compose.components.uiToolingPreview)
            implementation(libs.androidx.lifecycle.viewmodel)
            implementation(libs.androidx.lifecycle.runtime.compose)

            implementation(libs.ktor.client.content.negociation)
            implementation(libs.ktor.client.serialization.kotlin.json)
            implementation(libs.ktor.client.core)
            implementation(libs.ktor.client.cio)

            implementation(compose.preview)
            implementation(libs.ktor.client.okhttp)

            implementation(libs.coil.compose.core)
            implementation(libs.coil.compose)
            implementation(libs.coil.mp)
            implementation(libs.coil.network.okhttp)

            implementation(libs.korau)

            implementation(libs.ktor.server.core)
            implementation(libs.ktor.server.netty)
            implementation(libs.ktor.server.core)
            implementation(libs.ktor.server.config.yaml)
            implementation(libs.ktor.server.content.negotiation)
        }
        desktopMain.dependencies {
            implementation(compose.desktop.currentOs)
            implementation(libs.kotlinx.coroutines.swing)
            //implementation(libs.ktor.client.darwin)

            implementation("com.squareup.okhttp3:okhttp:4.9.1") // pour les requêtes HTTP

        }
    }
}


compose.desktop {
    application {
        mainClass = "org.helios.quizlegrandconcours.MainKt"

        nativeDistributions {
            targetFormats(TargetFormat.Msi, TargetFormat.Exe)
            packageName = "org.helios.quizlegrandconcours"
            packageVersion = "1.0.0"
        }
    }
}
