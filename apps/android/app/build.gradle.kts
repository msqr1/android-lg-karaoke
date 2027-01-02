import org.gradle.api.attributes.Bundling
import org.gradle.api.attributes.Category
import org.gradle.api.attributes.DocsType
import org.gradle.api.attributes.Usage
import javax.inject.Inject
import org.gradle.api.DefaultTask
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputDirectory
import org.gradle.api.tasks.OutputDirectory
import org.gradle.api.tasks.TaskAction
import org.gradle.kotlin.dsl.register
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.tasks.InputFiles
import org.gradle.api.tasks.Internal

plugins {
  alias(libs.plugins.android.application)
  alias(libs.plugins.compose.compiler)
  alias(libs.plugins.ktlint)
  alias(libs.plugins.kotlin.serialization)
}

android {
  namespace = "mobilekaraoke.mic"
  compileSdk {
    version =
      release(37) {
        minorApiLevel = 2
      }
  }
  buildToolsVersion = "37.0.0"

  defaultConfig {
    applicationId = "mobilekaraoke.mic"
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

  // Jetpack Compose (BOM-aligned versions)
  implementation(platform("androidx.compose:compose-bom:2026.12.00"))
  implementation("androidx.compose.ui:ui")
  implementation("androidx.compose.material3:material3")
  implementation("androidx.compose.material:material-icons-core")
  debugImplementation("androidx.compose.ui:ui-tooling-preview") // Android Studio
  debugImplementation("androidx.compose.ui:ui-tooling") // Android Studio

  // Jetpack Compose
  implementation("androidx.activity:activity-compose:1.12.2")
  implementation("androidx.navigation:navigation-compose:2.10.2")

  // Data Storage
  implementation("androidx.datastore:datastore-preferences:1.3.0")

  // Lifecycle and ViewModel
  val lifecycleVer = "2.11.1"
  implementation("androidx.lifecycle:lifecycle-viewmodel-compose:$lifecycleVer")
  implementation("androidx.lifecycle:lifecycle-runtime-compose:$lifecycleVer")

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

abstract class NativeBindingsTask : DefaultTask() {

  @get:Inject
  abstract val execOps: ExecOperations

  @get:Internal
  abstract val repoRoot: DirectoryProperty

  @get:Input
  abstract val release: Property<Boolean>

  @get:InputDirectory
  abstract val androidNativeDir: DirectoryProperty

  @get:OutputDirectory
  abstract val jniLibsDir: DirectoryProperty

  @get:OutputDirectory
  abstract val bindingsDir: DirectoryProperty

  @TaskAction
  fun run() {
    val repoRootFile = repoRoot.get().asFile
    val jniDirFile = jniLibsDir.get().asFile
    val bindingsDirFile = bindingsDir.get().asFile
    jniDirFile.mkdirs()
    bindingsDirFile.mkdirs()

    val buildCmd = mutableListOf(
      "cargo", "ndk", "build",
      "-o", jniDirFile.absolutePath,
      "-t", "arm64-v8a",
      "-t", "armeabi-v7a",
      "-p", "android-native"
    )
    if (release.get()) {
      buildCmd += "--release"
    }

    execOps.exec {
      workingDir(repoRootFile)
      commandLine(buildCmd)
    }

    val bindgenCmd = mutableListOf(
      repoRoot.file("target/release/kotlin-jni").get().asFile.absolutePath,
      "bindings",
      "src:android-native",
      bindingsDirFile.absolutePath
    )

    execOps.exec {
      workingDir(repoRootFile)
      commandLine(bindgenCmd)
    }
  }
}

androidComponents {
  onVariants { variant ->
    val rootDirProvider = rootProject.layout.projectDirectory.dir("../..")
    val taskProvider = tasks.register<NativeBindingsTask>("ensureNativeBindings${variant.name.replaceFirstChar { it.uppercase() }}") {
      release.set(variant.buildType == "release")
      repoRoot.set(rootDirProvider)
      androidNativeDir.set(rootDirProvider.dir("libs/android-native"))
      jniLibsDir.set(layout.buildDirectory.dir("generated/native/jniLibs/${variant.name}"))
      bindingsDir.set(layout.buildDirectory.dir("generated/native/src"))
    }
    variant.sources.kotlin?.addGeneratedSourceDirectory(
      taskProvider,
      NativeBindingsTask::bindingsDir
    )
    variant.sources.jniLibs?.addGeneratedSourceDirectory(
      taskProvider,
      NativeBindingsTask::jniLibsDir
    )
  }
}
android {
  buildTypes {
    release {
      signingConfig = signingConfigs.getByName("debug")
      optimization {
        enable = true
      }
    }
  }
}
