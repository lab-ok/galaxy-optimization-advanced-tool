pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        // libadb-android(폰 안 무선 디버깅 페어링·연결, GPL-3.0-or-later OR Apache-2.0)와 spake2-java만 JitPack에서 받는다
        maven("https://jitpack.io") { content { includeGroupByRegex("com\\.github\\.MuntashirAkon.*") } }
    }
}
rootProject.name = "GOAT"
include(":app")
// 공통 모듈: 기능들이 함께 쓰는 코드와 모든 리소스
include(":core")
// 기능별 모듈. 상단바 숨기기로 시범
include(":feature:statusbar")
include(":feature:camera")
include(":feature:doze")
include(":feature:dark")
include(":feature:animation")
include(":feature:refresh")
include(":feature:apps")
include(":feature:rotate")
include(":feature:appsize")
include(":feature:update")
include(":feature:stats")
include(":feature:share")
include(":feature:voice")
include(":feature:flex")
include(":feature:dpi")
include(":feature:systemui")
