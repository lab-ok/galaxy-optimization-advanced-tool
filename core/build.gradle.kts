// 공통 모듈: 여러 기능이 함께 쓰는 코드(리퀴드 UI·공통 컴포넌트·문구·그림 도구·기록·Shizuku·기기 판별·새 기능 점)와 모든 리소스.
// 기능 모듈과 앱이 이 모듈에 기대고, 이 모듈은 어떤 기능도 모른다(기능별 연결은 앱이 시작할 때 등록한다).
plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.labok.goat.core"
    compileSdk = 35

    defaultConfig {
        minSdk = 31
        consumerProguardFiles("consumer-rules.pro")
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    api(libs.androidx.core.ktx)
    api(platform(libs.androidx.compose.bom))
    api(libs.androidx.compose.material3)
    api(libs.androidx.compose.ui)
    api(libs.kotlinx.coroutines.core)
    api(libs.shizuku.api)
    // 폰 안 무선 디버깅으로 GOAT 셸 도우미를 띄운다(Shizuku 없이, 261211). TLS는 플랫폼 Conscrypt를 숨은 API로 쓴다(hiddenapibypass는 아래에 이미 있음).
    implementation(libs.libadb)
    // 페어링용 자체 서명 인증서를 만든다(libadb가 쓰는 bcprov와 같은 판)
    implementation(libs.bcpkix)
    // 기능 모듈들이 함께 쓰는 Android 라이브러리(화면 상태·액티비티·예약 작업·접힘 감지·블러)
    api(libs.androidx.lifecycle.runtime.compose)
    api(libs.androidx.lifecycle.viewmodel.compose)
    api(libs.androidx.activity.compose)
    api(libs.androidx.work.runtime.ktx)
    api(libs.androidx.window)
    api(libs.haze)
    api(libs.hiddenapibypass)
    testImplementation(libs.junit)
}
