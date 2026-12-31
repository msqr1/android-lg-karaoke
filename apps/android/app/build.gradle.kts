import org.gradle.api.attributes.Bundling
import org.gradle.api.attributes.Category
import org.gradle.api.attributes.DocsType
import org.gradle.api.attributes.Usage

plugins {
  alias(libs.plugins.android.application)
  alias(libs.plugins.compose.compiler)
  alias(libs.plugins.ktlint)
}

android {
  namespace = "com.lgphonemic"
  compileSdk {
    version =
      release(37) {
        minorApiLevel = 2
      }
  }
  buildToolsVersion = "37.0.0"

  defaultConfig {
    applicationId = "com.lgphonemic"
    minSdk = 26
    targetSdk = 37

    versionCode = 1
    versionName = "0.1.0"
  }

  buildFeatures {
    compose = true
  }
}

dependencies {
  // CameraX
  val cameraXVer = "1.7.0"
  implementation("androidx.camera:camera-core:$cameraXVer")
  implementation("androidx.camera:camera-camera2:$cameraXVer")
  implementation("androidx.camera:camera-lifecycle:$cameraXVer")
  implementation("androidx.camera:camera-view:$cameraXVer")
  implementation("androidx.camera:camera-compose:$cameraXVer")

  // Jetpack Compose
  implementation(platform("androidx.compose:compose-bom:2026.12.00"))
  implementation("androidx.compose.ui:ui")
  implementation("androidx.compose.ui:ui-tooling-preview")
  implementation("androidx.compose.material3:material3")
  implementation("androidx.compose.material:material-icons-core")
  implementation("androidx.activity:activity-compose:1.12.2")

  // Data Storage
  implementation("androidx.datastore:datastore-preferences:1.3.0")

  // Lifecycle and ViewModel
  val lifecycleVer = "2.11.1"
  implementation("androidx.lifecycle:lifecycle-viewmodel-compose:$lifecycleVer")
  implementation("androidx.lifecycle:lifecycle-runtime-compose:$lifecycleVer")

  // Debugging and Development
  debugImplementation("androidx.compose.ui:ui-tooling")

  // QR scan
  implementation("com.google.mlkit:barcode-scanning:17.3.0")

  // Coroutines + Play Services Task.await()
  val coroutinesVer = "1.11.0"
  implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:$coroutinesVer")
  implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:$coroutinesVer")
}

// For those who doesn't use Android Studio
abstract class EnsureSrcsTask : DefaultTask() {
  @get:InputFiles
  abstract val sourceFiles: ConfigurableFileCollection

  @TaskAction
  fun run() {
    val files = sourceFiles.files.filter { it.exists() }
    files.forEach { println("SOURCE: $it") }
    println("Total source jars resolved: ${files.size}")
  }
}

tasks.register<EnsureSrcsTask>("ensureSrcs") {
  configurations
    .matching {
      it.name == "debugCompileClasspath" || it.name == "releaseCompileClasspath"
    }.configureEach {
      if (isCanBeResolved) {
        val view =
          incoming.artifactView {
            isLenient = true
            withVariantReselection()
            attributes {
              attribute(Usage.USAGE_ATTRIBUTE, objects.named(Usage.JAVA_RUNTIME))
              attribute(Category.CATEGORY_ATTRIBUTE, objects.named(Category.DOCUMENTATION))
              attribute(Bundling.BUNDLING_ATTRIBUTE, objects.named(Bundling.EXTERNAL))
              attribute(DocsType.DOCS_TYPE_ATTRIBUTE, objects.named(DocsType.SOURCES))
            }
          }
        sourceFiles.from(view.artifacts.artifactFiles)
      }
    }
}
