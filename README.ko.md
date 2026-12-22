<p align="center">
  <img src="docs/branding/readme-banner-ko.png" alt="GOAT — Galaxy Optimization Advanced Tool" width="100%" />
</p>

<p align="center">
  <a href="README.md">English</a> · <b>한국어</b>
</p>

<p align="center">
  <a href="../../releases/latest"><img src="https://img.shields.io/github/v/release/lab-ok/galaxy-goat?label=%EC%B5%9C%EC%8B%A0&color=6E4E75&style=flat-square" alt="최신 버전" /></a>
  <img src="https://img.shields.io/badge/Android-12%2B-3DDC84?style=flat-square&logo=android&logoColor=white" alt="Android 12 이상" />
  <img src="https://img.shields.io/badge/One%20UI-Galaxy-1428A0?style=flat-square" alt="Samsung One UI" />
  <a href="LICENSE"><img src="https://img.shields.io/github/license/lab-ok/galaxy-goat?color=555&style=flat-square" alt="라이선스" /></a>
  <a href="../../stargazers"><img src="https://img.shields.io/github/stars/lab-ok/galaxy-goat?color=E3B341&style=flat-square" alt="스타" /></a>
</p>

**GOAT**는 **G**alaxy **O**ptimization **A**dvanced **T**ool(갤럭시 최적화 고급 도구)의 머리글자를 딴 이름입니다. 앱 아이콘의 염소(goat)도 이 약자에서 나왔으며, 저장소 이름 `galaxy-goat`는 갤럭시용 GOAT라는 뜻입니다.

GOAT는 삼성 갤럭시 기기용 오픈소스 설정 도구입니다. One UI 설정 앱에서 제공하지 않거나 `adb` 명령으로만 변경할 수 있는 시스템 설정을 앱 화면에서 변경할 수 있도록 합니다. 루팅이 필요하지 않으며 시스템 파일을 수정하지 않습니다. `adb shell settings` 등 셸 명령으로 바꾸는 것과 같은 시스템 설정을 변경합니다.

<p align="center">
  <a href="../../releases/latest"><img src="https://img.shields.io/badge/APK%20%EB%8B%A4%EC%9A%B4%EB%A1%9C%EB%93%9C-6E4E75?style=for-the-badge&logo=android&logoColor=white" alt="APK 다운로드" height="44" /></a>
  &nbsp;
  <a href="https://apps.obtainium.imranr.dev/redirect?r=obtainium://add/https://github.com/lab-ok/galaxy-goat"><img src="https://raw.githubusercontent.com/ImranR98/Obtainium/main/assets/graphics/badge_obtainium.png" alt="Obtainium으로 설치" height="44" /></a>
</p>

<p align="center">
  <img src="docs/screenshots/home.png" width="19%" alt="홈" />
  <img src="docs/screenshots/home-dark.png" width="19%" alt="홈(다크 테마)" />
  <img src="docs/screenshots/dpi.png" width="19%" alt="고급 화면 배율" />
  <img src="docs/screenshots/anim.png" width="19%" alt="애니메이션 속도" />
  <img src="docs/screenshots/doze-dark.png" width="19%" alt="잠자기 모드 끄기" />
</p>

<details>
<summary><b>동작 화면(GIF)</b></summary>
<p align="center"><br/><img src="docs/screenshots/tour.gif" width="300" alt="홈, 고급 화면 배율, 애니메이션 속도, 흔들어서 화면 회전, 잠자기 모드 끄기 화면" /></p>
</details>

## 목차

- [기능](#기능)
- [지원 환경](#지원-환경)
- [설치](#설치)
- [권한](#권한)
- [재부팅 후 동작](#재부팅-후-동작)
- [개인정보 처리](#개인정보-처리)
- [문제 해결](#문제-해결)
- [릴리스](#릴리스)
- [소스 빌드](#소스-빌드)
- [기여자](#기여자)
- [라이선스](#라이선스)

## 기능

기능 분류와 이름은 앱 홈 화면과 같습니다. 기기에서 지원하지 않는 기능(예: 60Hz 화면의 주사율 고정)은 표시하지 않으며, 표시할 기능이 없는 분류도 숨깁니다.

### 화면 크기

| 기능 | 설명 | 요구 사항 |
|---|---|---|
| **고급 화면 배율** | 폴더블 기기의 커버 화면과 메인 화면에서 글자와 아이콘이 같은 실제 크기로 보이도록 화면 밀도(DPI)를 설정합니다. 두 화면에 같은 값을 적용할 수도 있습니다. | `WRITE_SECURE_SETTINGS` |
| **앱별 배율** | One UI의 앱별 화면 배율 기능으로 앱마다 표시 배율을 설정합니다. 현재 실행 중인 앱의 배율은 알림에서도 변경할 수 있습니다. One UI가 이 설정을 제공하는 기기에서만 사용할 수 있습니다. | Shizuku |
| **해상도 낮추기** | 글자 크기를 유지한 채 렌더링 해상도를 낮춥니다. 15초 안에 **유지**를 누르지 않으면 이전 해상도로 되돌립니다. 폴더블 기기에서는 제공하지 않습니다. | `WRITE_SECURE_SETTINGS` |

### 화면 표시

| 기능 | 설명 | 요구 사항 |
|---|---|---|
| **주사율 고정** | 화면 주사율을 최대값 또는 60Hz로 고정합니다. 최대 주사율이 60Hz를 넘는 기기에서만 표시합니다. | Shizuku |
| **애니메이션 속도** | 창 애니메이션, 전환 애니메이션, 애니메이터 길이 배율을 함께 또는 항목별로 변경합니다. | `WRITE_SECURE_SETTINGS` |
| **강제 다크 모드** | 다크 테마가 없는 앱에 Android 강제 다크 렌더링을 적용합니다. | Shizuku |

### 상태 표시줄·조작

| 기능 | 설명 | 요구 사항 |
|---|---|---|
| **상태 표시줄** | 알람, 진동, 블루투스 등 선택한 상태 표시줄 아이콘이나 상태 표시줄 전체를 숨깁니다. | `WRITE_SECURE_SETTINGS`(상태 표시줄 전체 숨기기는 Shizuku 필요) |
| **흔들어서 화면 회전** | 자동 회전은 끈 채로 두고, 기기를 든 방향으로 흔들면 화면을 한 번 회전합니다. | `WRITE_SECURE_SETTINGS` |
| **제스처바로 회전 고정** | 제스처 바 가운데를 세 번 터치해 자동 회전을 전환하거나, 화면을 한 번 회전한 뒤 고정합니다. 터치 영역은 조절할 수 있습니다. [설정 방법과 제한 사항](docs/gesture-bar-minimum-permissions.md)을 참고하십시오. [@Arc-Jung](https://github.com/Arc-Jung)이 기여한 기능입니다. | 다른 앱 위에 표시, 시스템 설정 변경 |
| **볼륨 버튼 회전** | 화면 방향에 맞춰 볼륨 올리기·내리기 버튼의 방향을 바꿉니다. | `WRITE_SECURE_SETTINGS`(GOAT 접근성 서비스 사용) |

### 폴더블

| 기능 | 설명 | 요구 사항 |
|---|---|---|
| **플렉스 모드** | 기기를 노트북처럼 반쯤 접어 세우면 YouTube, 카메라, 갤러리를 플렉스 모드 화면으로 전환합니다. 반쯤 접힌 상태를 앱에 알리지 않는 Galaxy Z Fold8(SM-F971)에서만 표시합니다. | Shizuku |

### 배터리·성능

| 기능 | 설명 | 요구 사항 |
|---|---|---|
| **GOS 끄기** | 게임 중 성능을 제한하는 게임 최적화 서비스(GOS)를 끕니다. 기기 발열이 늘어날 수 있습니다. | Shizuku |
| **잠자기 모드 끄기** | 잠자기 모드(Doze)를 꺼 화면이 꺼진 동안의 알림 지연을 줄입니다. 대기 중 배터리 소모가 크게 늘어납니다. | Shizuku |

### 소리·연결

| 기능 | 설명 | 요구 사항 |
|---|---|---|
| **카메라 촬영음 끄기** | 촬영음이 강제되는 지역용 모델에서 촬영음 강제 설정을 해제해, 촬영음이 기기의 소리 모드를 따르도록 합니다. 해당 설정이 있는 기기에서만 표시합니다. | Shizuku |
| **비행기 모드 무선 유지** | 비행기 모드를 켜도 선택한 무선 기능(Wi‑Fi, 블루투스, NFC)을 유지합니다. | `WRITE_SECURE_SETTINGS` |

### 앱 정리

| 기능 | 설명 | 요구 사항 |
|---|---|---|
| **기본 앱 정리** | 사전 설치 앱을 삭제하지 않고 현재 사용자에 대해 비활성화합니다. 비활성화한 앱은 언제든지 다시 활성화할 수 있습니다. | Shizuku |

### 공유

| 기능 | 설명 | 요구 사항 |
|---|---|---|
| **클립보드 공유** | 복사하거나 공유한 텍스트를 `.txt` 파일로 변환해 다른 앱으로 공유합니다. | 없음 |

### 기록

| 기능 | 설명 | 요구 사항 |
|---|---|---|
| **사용 통계** | 일별 화면 켜짐 시간과 자주 실행한 앱을 표시합니다. 데이터는 기기에만 저장합니다. | 사용 기록 접근 |

앱은 한국어와 영어를 지원합니다. 언어는 **앱 설정 → 언어**에서 변경하며, Android 13 이상에서는 Android의 앱별 언어 설정에서도 변경할 수 있습니다.

## 지원 환경

- Android 12(API 31) 이상, `arm64-v8a`
- One UI를 사용하는 삼성 갤럭시 기기. 대부분의 기능이 One UI 설정을 사용하며, GOAT는 기능별로 기기 지원 여부를 확인해 사용할 수 없는 기능을 숨깁니다.
- **Shizuku**가 필요한 기능: [Shizuku](https://shizuku.rikka.app/) 서비스가 실행 중이거나, PC에서 `adb`로 GOAT 셸 도우미를 실행한 상태여야 합니다. 1.61.0부터는 Shizuku 없이 무선 디버깅으로 시작하는 내장 도우미(**Shizuku 없이 연결**)도 사용할 수 있습니다.

## 설치

1. [Releases](../../releases/latest)에서 `GOAT-x.x.x.apk`를 다운로드해 설치하거나, 이 저장소를 [Obtainium](https://apps.obtainium.imranr.dev/redirect?r=obtainium://add/https://github.com/lab-ok/galaxy-goat)에 추가해 설치합니다. 처음 설치할 때는 출처를 알 수 없는 앱 설치를 허용해야 합니다.
2. GOAT를 실행합니다. 필요한 권한이 없으면 권한 설정 안내가 자동으로 열립니다. 홈의 **처음 한 번 설정이 필요합니다** 카드에서 **시작하기**를 눌러 열 수도 있습니다.
3. 다음 중 한 가지 방법으로 권한을 부여합니다.
   - **Shizuku 없이 연결**(1.61.3부터 단계 안내): 권한 설정 안내에서 **Shizuku 없이**를 고르고 **Shizuku 없이 연결**을 누릅니다. Wi-Fi 연결, 개발자 옵션, 무선 디버깅, 페어링 코드 순서로 GOAT가 지금 할 일을 알림으로 알리고 해당 설정 화면을 엽니다. 마지막에 화면에 표시된 6자리 코드를 알림에 입력하면 연결됩니다. 다른 앱이나 PC가 필요 없으며, 연결되면 GOAT가 `WRITE_SECURE_SETTINGS`와 사용 기록 접근 권한을 직접 부여합니다.
   - **PC에서 USB 디버깅으로**(가장 안정적인 방법):
     ```bash
     adb shell pm grant com.labok.goat android.permission.WRITE_SECURE_SETTINGS
     ```
   - **Shizuku**: Shizuku를 설치해 실행한 뒤, GOAT의 권한 요청을 허용합니다. Shizuku가 연결되면 GOAT가 `WRITE_SECURE_SETTINGS`와 사용 기록 접근 권한을 직접 부여합니다.

GOAT는 이 저장소에서 새 버전을 확인하고, 새 버전이 있으면 홈에 **지금 업데이트** 카드를 표시합니다. 업데이트는 기존 앱 위에 설치하십시오. 앱을 삭제하면 부여한 권한도 함께 해제됩니다.

> [!IMPORTANT]
> 공식 빌드는 이 저장소의 Releases에서만 배포합니다(Obtainium도 같은 릴리스에서 설치합니다). 다른 사이트나 GitHub 미러에 올라온 APK는 이 프로젝트가 배포한 파일이 아닙니다. 다른 경로로 받은 APK는 릴리스 페이지의 파일 옆에 표시된 SHA-256 값과 일치하는지 확인하십시오.

## 권한

| 권한 | 사용 목적 | 부여 방법 |
|---|---|---|
| `WRITE_SECURE_SETTINGS` | 화면 밀도, 해상도, 애니메이션 배율, 상태 표시줄 아이콘, 화면 회전, 비행기 모드 무선 설정, 볼륨 버튼용 접근성 서비스 | `adb shell pm grant` 또는 Shizuku 연결 시 자동 부여 |
| Shizuku(셸 권한) | `shell` 사용자 권한이 필요한 명령: 주사율, 강제 다크, 잠자기 모드, GOS, 촬영음, 기본 앱 정리, 앱별 배율, 상태 표시줄 전체 숨기기 | Shizuku 또는 GOAT 셸 도우미 |
| `SYSTEM_ALERT_WINDOW`(다른 앱 위에 표시) | 제스처바로 회전 고정의 터치 영역, 상태 표시줄 전체 숨기기와 플렉스 모드의 오버레이 | Android 설정(요청 시) 또는 Shizuku 연결 시 자동 부여 |
| `WRITE_SETTINGS`(시스템 설정 변경) | 제스처바로 회전 고정의 화면 회전 변경 | Android 설정(요청 시) |
| `PACKAGE_USAGE_STATS`(사용 기록 접근) | 사용 통계, 홈의 자주 쓰는 기능 | Android 설정 또는 Shizuku 연결 시 자동 부여 |
| `POST_NOTIFICATIONS` | 연결 상태 알림, 앱별 배율 조절 알림, 포그라운드 서비스 | Android 권한 요청 |
| `INTERNET` | GitHub Releases를 통한 업데이트 확인과 APK 다운로드, 플렉스 모드 패널의 앨범 이미지 | 설치 시 부여 |
| `REQUEST_INSTALL_PACKAGES` | 앱 내 업데이트로 받은 APK 설치 | Android 설정(첫 업데이트 시) |

이 밖에 부팅 시 설정 재적용, 백그라운드 서비스, 진동 피드백을 위해 `RECEIVE_BOOT_COMPLETED`, `FOREGROUND_SERVICE`, `VIBRATE`를 선언합니다.

## 재부팅 후 동작

| 기능 | 재부팅 또는 시스템 업데이트 후 |
|---|---|
| 해상도 낮추기, 애니메이션 속도, 상태 표시줄 아이콘, 비행기 모드 무선 유지, 주사율 고정, 기본 앱 정리, 앱별 배율 | 시스템에 저장되어 유지됩니다. 개발자 옵션을 꺼서 애니메이션 배율이 초기화되면 GOAT가 복원합니다. |
| 고급 화면 배율 | **자동 적용**을 켠 경우 부팅 시 GOAT가 다시 적용합니다. 끈 경우 기기 기본 밀도로 돌아갑니다. |
| 잠자기 모드 끄기, 강제 다크 모드 | 부팅 시 시스템이 초기화합니다. Shizuku(또는 GOAT 셸 도우미)가 연결되면 GOAT가 다시 적용합니다. |
| GOS 끄기, 카메라 촬영음 끄기 | 시스템에 저장되어 유지됩니다. 시스템 업데이트로 기본값이 복원된 경우에 대비해, Shizuku가 연결되면 GOAT가 다시 확인하고 적용합니다. |
| 흔들어서 화면 회전, 제스처바로 회전 고정, 볼륨 버튼 회전, 플렉스 모드 | 부팅 시 GOAT가 서비스를 다시 시작합니다. 플렉스 모드는 Shizuku 연결도 필요합니다. |
| 상태 표시줄 전체 숨기기 | 유지되지 않습니다. 재부팅하면 상태 표시줄이 다시 표시됩니다. |

## 개인정보 처리

- GOAT에는 분석, 광고, 오류 보고 SDK가 포함되어 있지 않습니다.
- 네트워크는 GitHub Releases API로 업데이트를 확인하고 업데이트 APK를 다운로드하는 데 사용합니다. 다운로드한 APK는 설치 전에 SHA-256을 검증합니다. 플렉스 모드 패널은 재생 중인 미디어 앱이 제공한 주소에서 앨범 이미지를 불러올 수 있습니다.
- 사용 통계 데이터는 앱 전용 저장소에 저장하며, 앱 백업은 사용하지 않습니다.
- **문제 신고**는 진단 파일과 당일 로그를 생성한 뒤 메일 작성 화면이나 공유 화면을 엽니다. 사용자가 직접 보내기 전에는 아무것도 전송하지 않습니다. 진단 파일에는 기기·앱 상태, 당일 사용 통계 요약, 배율을 변경한 앱의 패키지 이름, GOAT의 최근 로그가 포함됩니다.

## 문제 해결

<details>
<summary><b>화면 밀도 변경 후 글자나 화면 크기가 맞지 않는 경우</b></summary>

**고급 화면 배율**에서 **⋮ → 초기화 → 기본 DPI로 복원**을 선택합니다. 앱을 열 수 없으면 PC에서 `adb shell wm density reset`을 실행합니다.
</details>

<details>
<summary><b>변경한 설정을 되돌리는 방법</b></summary>

기능의 스위치를 끄거나 해당 화면에서 시스템 기본값을 선택합니다. **상태 표시줄**과 **비행기 모드 무선 유지**에는 **원래대로** 버튼이 있습니다. **고급 화면 배율**과 **앱별 배율**은 **⋮ → 초기화**를 제공합니다.
</details>

<details>
<summary><b>재부팅 후 기능이 동작하지 않는 경우</b></summary>

Shizuku가 필요한 기능은 재부팅 후 Shizuku가 다시 실행되어야 동작합니다. 연결이 끊기면 GOAT가 알림을 표시하며, 알림의 **다시 연결**을 눌러 다시 연결할 수 있습니다.
</details>

<details>
<summary><b>문제 신고 방법</b></summary>

**⋮ → 문제 신고**에서 **메일로 보내기** 또는 **다른 앱으로 공유**를 선택합니다. [Issues](../../issues)나 [Discussions](../../discussions)에 남길 수도 있습니다.
</details>

## 릴리스

정식 버전은 [Releases](../../releases) 페이지에 **Latest**로 표시되며 앱 내 업데이트로 제공됩니다. 시험판은 제목에 `(test)`를 붙여 사전 릴리스(Pre-release)로 게시합니다. 버전별 변경 사항은 [변경 기록](CHANGELOG.md)에 있습니다(1.57.1부터 한국어·영어 병기).

## 소스 빌드

```bash
./build-apk.sh --release      # 단위 테스트 실행 후 릴리스 APK 빌드
./build-apk.sh --skip-tests   # 테스트 없이 빌드
```

- **모듈 구성:** 공통 UI 구성 요소와 설정·셸 접근을 담당하는 `:core`, 기능별 모듈 16개(`:feature:*`), 이를 조립하는 `:app`으로 구성됩니다. 기능 모듈은 `:core`에만 의존합니다.
- **테스트:** `WiringTest`는 모듈 의존 관계, 매니페스트 선언, 사용되지 않는 공개 함수를 검사합니다. `TranslationTest`는 모든 문자열이 영어(`values`)와 한국어(`values-ko`)에 모두 있고 서식 인자가 일치하는지 검사합니다. `AccessibilityRulesTest`는 공용 구성 요소의 터치 영역 크기, 접근성 레이블, 제목(heading) 의미 정보를 검사합니다.

## 기여자

- [@Arc-Jung](https://github.com/Arc-Jung): 제스처바로 회전 고정. 전원 버튼 단축 동작으로 시작해 제스처 바 방식으로 발전시켰습니다([#2](../../pull/2), [#3](../../pull/3)).

## 라이선스

Copyright (C) 2026 lala5bok

GOAT는 [GNU General Public License v3.0](LICENSE)으로 배포되는 자유 소프트웨어입니다. 라이선스 조건에 따라 사용, 수정, 재배포할 수 있으며, 수정본이나 파생 저작물을 배포할 때에는 해당 소스 코드도 GPL-3.0으로 공개해야 합니다. 별도의 상용 라이선스가 필요하면 lala5bok@gmail.com으로 문의하십시오.

서드파티 라이브러리: AndroidX와 Jetpack Compose, Kotlin Coroutines, HiddenApiBypass, Haze(Apache-2.0), Shizuku API(MIT). 1.61.0부터 libadb-android(GPL-3.0-or-later 또는 Apache-2.0), spake2-java(LGPL-3.0), Bouncy Castle(MIT 계열 라이선스)이 추가로 포함됩니다.
