pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
        // ↓↓ ★この1行を追加して、Chaquopyのダウンロード元を教えます ↓↓
        maven { url = uri("https://chaquo.com/maven") }
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        // ↓↓ ★ここにも追加 ↓↓
        maven { url = uri("https://chaquo.com/maven") }
    }
}

rootProject.name = "CodeShadow"
include(":app")
