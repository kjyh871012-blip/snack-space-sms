plugins { id("com.android.application") }
android {
  namespace = "kr.snack.spacesms"
  compileSdk = 35
  defaultConfig {
    applicationId = "kr.snack.spacesms"
    minSdk = 26
    targetSdk = 35
    versionCode = 1
    versionName = "0.1.0-prototype"
  }
  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
  }
}
