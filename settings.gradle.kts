pluginManagement { repositories { google(); mavenCentral(); gradlePluginPortal() } }
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven("https://oss.sonatype.org/content/repositories/ksoap2-android-releases/") {
            content { includeGroup("com.google.code.ksoap2-android") }
        }
    }
}
rootProject.name = "AndroidBank"
include(":app")
