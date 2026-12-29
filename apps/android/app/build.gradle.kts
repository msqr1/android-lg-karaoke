plugins {
  alias(libs.plugins.android.application)
  alias(libs.plugins.compose.compiler)
  alias(libs.plugins.ktlint)
}

android {
  namespace = "com.lgkaraoke"
  compileSdk = 37
  buildToolsVersion = "37.0.0"

  defaultConfig {
    applicationId = "com.lgkaraoke"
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
  implementation(platform("androidx.compose:compose-bom:2026.09.00"))

  implementation("androidx.activity:activity-compose:1.12.2")
  implementation("androidx.compose.ui:ui")
  implementation("androidx.compose.ui:ui-tooling-preview")
  implementation("androidx.compose.material3:material3")

  debugImplementation("androidx.compose.ui:ui-tooling")
}
