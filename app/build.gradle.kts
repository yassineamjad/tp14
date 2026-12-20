plugins { id("com.android.application"); id("org.jetbrains.kotlin.android") }
android {
    namespace = "edu.mlia.androidbank"
    compileSdk = 35
    defaultConfig {
        applicationId = "edu.mlia.androidbank"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
        buildConfigField("String", "REST_URL", "\"${providers.gradleProperty("restUrl").getOrElse("http://10.0.2.2:8080/")}\"")
        buildConfigField("String", "SOAP_URL", "\"${providers.gradleProperty("soapUrl").getOrElse("http://10.0.2.2:18066/services/ws")}\"")
    }
    buildFeatures { buildConfig = true }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
}
kotlin { jvmToolchain(21); compilerOptions { jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17) } }
val legacySoap by configurations.creating
val soapClasses by tasks.registering(Jar::class) {
    archiveBaseName.set("ksoap2-android-runtime")
    from({ zipTree(legacySoap.singleFile) }) {
        include("org/ksoap2/**", "org/kxml2/**", "org/kobjects/**", "META-INF/LICENSE*", "META-INF/NOTICE*")
    }
}
dependencies {
    implementation("androidx.activity:activity-ktx:1.9.3")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("androidx.recyclerview:recyclerview:1.3.2")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("com.google.android.material:material:1.12.0")
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")
    implementation("com.squareup.retrofit2:converter-simplexml:2.11.0")
    legacySoap("com.google.code.ksoap2-android:ksoap2-android-assembly:3.6.4:jar-with-dependencies@jar")
    implementation(files(soapClasses))
    testImplementation("junit:junit:4.13.2")
    testImplementation("com.squareup.okhttp3:mockwebserver:3.14.9")
}
