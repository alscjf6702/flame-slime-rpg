# ⚔️ 불꽃 슬라임 RPG — Android APK 프로젝트

달빛 고성에서 천공의 황금 신전까지 **다섯 세계(5개 바이옴 · 25스테이지 + 무한 회랑)** 를 누비는
16비트 픽셀 판타지 RPG입니다. 순수 Android 프레임워크(`Activity` + `WebView`)만 사용해
외부 라이브러리·인터넷 없이 **100% 오프라인**으로 동작하며, 게임 전체는 `app/src/main/assets/www/` 안에 들어 있습니다.

---

## 🆕 v2.0 업데이트 (versionCode 3 · versionName 2.0) — 풀스크린 WebGL 그래픽 캔버스 엔진

HTML/CSS UI를 **완전히 제거**했습니다. 문서(`index.html`)의 `<body>`에는 오직 **전체화면 `<canvas id="glCanvas">` 하나**와 스크립트만 존재하며,
`<button>`·`<div>`·`<span>`·`<input>`·`<section>` 등 UI용 DOM 요소는 **0개**입니다. 모든 화면(타이틀·HUD·전투·장비·스킬·월드맵·모달·토스트)은
단일 WebGL 캔버스 안에서 그려집니다.

### 🎨 렌더링 파이프라인 (진짜 WebGL)
- **Pass 1 — 씬 FBO**: 배경은 WebGL 텍스처 쿼드(패럴랙스·스크롤·타이틀 슬로우 줌)로 직접 렌더하고, 그 위에 오프스크린 2D 캔버스에 그린 월드 레이어
  (스프라이트·장비 외형·스킬 이펙트·파티클·데미지 숫자)를 premultiplied WebGL 텍스처로 합성합니다.
- **Pass 2 — 블룸**: 밝기 추출(threshold) → 가우시안 블러 H/V (FBO 2장, 9-tap) → 합성 시 가산.
- **Pass 3 — 최종 합성**: 스크린 셰이크(UV 오프셋), 비네팅, 스킬 암전(darken), 피격·스킬 플래시, 스테이지 페이드, 모달 배경 블러(9-tap)를
  프래그먼트 셰이더로 처리합니다.
- **Pass 4 — UI 레이어**: 오프스크린 2D 캔버스에 그린 100% 캔버스 RPG UI(한국어 텍스트·베벨 석판·게이지·메달리온)를
  WebGL 텍스처로 올려 `ONE / ONE_MINUS_SRC_ALPHA` 합성합니다.
- **WebGL 미지원 폴백**: 같은 단일 캔버스의 2D 컨텍스트로 동일 레이어를 합성합니다(UI/DOM는 동일하게 0개).

### 🏰 100% 캔버스 RPG UI (웹 버튼 느낌 0%)
- **9-slice 풍 입체 석판 패널**: 옵시디언 그라데이션 몸체 + 이중 청동/골드 베벨 테두리 + 네 귀퉁이 다이아몬드 리벳 + 안쪽 하이라이트·하단 그림자.
- **유리관 게이지**: HP/XP/적 HP 바에 광택 스트라이프·세그먼트 눈금·깎일 때 따라오는 **지연 잔상 바(trailing damage bar)**·보호막 골드 오버레이.
- **버튼 물리 피드백**: 누르는 순간 2~3px 꺼짐 + 스케일 축소 + 골드 글로우 + 셰이프트 sheen 스윕 + 거부 시 좌우 흔들림(deny shake).
- **스킬 메달리온 4개**: 황금 이중 링 + 8개 스터드 + 오브 + 시계방향 쿨타임 부채꼴 마스크 + 준비 완료 시 회전하는 룬 글로우 링·초록 LED.
- **하단 가죽/강철 리본 탭 바**: 선택 탭이 위로 솟으며 골드 테두리·보석·빛기둥 강조, 장비 탭 알림 도트.
- **모달(일시정지·오프라인 보상·게임오버·장비 개봉·확인)**: 어두운 딤드 + 배경 블러 + 회전 광선 버스트 + 금장 9-slice 창(모서리 장식·상단 보석).
- **모든 터치/드래그 처리**: `canvas`의 pointer 이벤트 + 자체 히트박스 매니저(`UI.hits`) — 장비 보관함·스킬·월드맵 **드래그/관성 스크롤**, 오프라인 모달 스크롤 지원.

### 🧭 몬스터 방향 전수 교정 (v2.0)
- 5종 몬스터 원본 아트(`monster.png`, `mon_goblin.png`, `mon_skeleton.png`, `mon_golem.png`, `mon_ice_dragon.png`)를 직접 검수한 결과
  **원본이 모두 왼쪽(용사 방향)을 향하고 있었고**, v1.1 전투 렌더링이 좌우 반전(`scale(-x)`)으로 그려 몬스터가 뒤돌아섰습니다.
- v2.0은 반전 없이 원본 방향 그대로 렌더하며(`MOBS[...].faceLeft: true` 데이터 기반), 전투·월드맵·타이틀 엠블럼 모두 **5종 전부 왼쪽(용사)을 바라봅니다**.

### ⚔️ 용사 공격 모션 5종 (v2.0)
콤보마다 셔플 백으로 5종이 골고루 나오며, 각 모션마다 자세·궤적·이펙트·타격 타이밍이 완전히 다릅니다. (총 피해량·공격 주기는 v1.1과 동일)
1. **내려베기 (Overhead Cleave)** — 살짝 뒤로 젖혔다가 몸을 실어 위→아래 대각선 베기. 두꺼운 하향 초승달 아크 + 지면 파편(모션 고스트 2).
2. **올려베기 (Uppercut Slash)** — 낮게 웅크렸다가 아래→위로 쳐올리는 회전 스윙. 상향 검기 아크 + 상승 기류 스파크 + **몬스터가 살짝 떠오르는 바운스**.
3. **전진 찌르기 (Lunging Thrust)** — 몸을 수평으로 낮춘 고속 대시(잔상 고스트 3) + **길게 뻗는 직선 관통 섬광·스피드라인·스타 히트 스파크**.
4. **회전 베기 (Whirlwind Spin)** — 몸이 **360° 회전**하며 전진, 수평 원형 블레이드 링 + 회전 칼날 아크 + **2연속 다단 타격**.
5. **점프 내려찍기 (Leap Slam)** — 높이 점프(약 1.3 스프라이트 높이) 후 몬스터 앞으로 수직 강하 → **충격파 2겹 링 + 석재 먼지 기둥 4개 + 균열·암석 파편 + 강한 화면 쉐이크**.
- 타격음·데미지 숫자·쉐이크·진동이 각 모션의 실제 타격 프레임에 맞춰 발생합니다(`R.timers` 스케줄).

### 🎮 v1.1 기능 100% 계승
- 5개 바이옴 25스테이지 + 무한 회랑 (`bg.png` 외 4종), 몬스터 5종(+보스), `SPRITE_SCALE 0.68`·보스 1.25배
- 3단계 공격/질주 전환/방어·패링 반격/스킬 도약/몹 등장·충전 링·돌진·피격 찌그러짐·회전 소멸
- 장비 등급별 실시간 외형(`hero_skin_r0~r5.png` + 절차적 무기 + 검기 색), 무기·갑옷 6등급, 강화(+1~+15), 분해, 마법 상자, 자동 장착
- 스킬 4종(룬 슬래시·천둥 낙뢰·화염 유성우·성스러운 수호) + Lv.1~10 강화, AUTO 자동사냥, 오프라인 자동사냥(30초~12시간) 보상 팝업
- `localStorage` 세이브 키/스키마 동일(`flame_slime_rpg_v2`) — **v1.1 세이브 그대로 이어서 플레이**
- `MainActivity.java` / `FSRPG.onPause`·`onResume`·`handleBack` / `AndroidFSRPG.setKeepScreenOn` 인터페이스 그대로 유지
- 에셋은 `assets/*.png` 원본을 유지하며, WebGL 텍스처 업로드가 `file://` 출처 제약에 막히지 않도록 `assets_embedded.js`(data URI 내장본)를 우선 로드합니다.

---

## ✨ 주요 기능 요약

| 항목 | 내용 |
|---|---|
| 🗺️ **5개 환경 · 25스테이지 + 무한 회랑** | 달빛 고성 대교(1–5) → 발광 버섯 숲(6–10) → 용암 화산 동굴(11–15) → 서리빛 얼음 성채(16–20) → 천공의 황금 신전(21–25). 5스테이지마다 보스전. 25스테이지 클리어 후 무한 회랑 개방 |
| 👹 **몬스터 5종** | 불꽃 뿔 슬라임 · 독포자 고블린 · 해골 기사 · 용암 골렘 · 빙결 드래곤 새끼 (+ 바이옴별 보스) |
| ⚔️ **장비 시스템** | 무기·갑옷 2슬롯 × 6등급(일반/고급/희귀/영웅/전설/신화). 사냥 드랍(자동 장착), 마법 상자 뽑기, 강화(+1~+15), 분해, 보관함 24칸 |
| 🌟 **스킬 4종** | 룬 슬래시(청록 4연속 참격) · 천둥 낙뢰(번개 + 기절) · 화염 유성우(폭발 + 화상) · 성스러운 수호(빛기둥 + 회복 + 보호막) |
| 🤖 **자동사냥 & 오프라인** | AUTO 토글, 잠금/백그라운드 시 최대 12시간 정산 + 「보너스 100%」 수령 |
| 💡 **화면 꺼짐 방지** | `FLAG_KEEP_SCREEN_ON` 연동 토글 |
| 💾 **저장** | `localStorage` (`flame_slime_rpg_v2`) — v1.1과 완전 호환 |

---

## 📱 APK 다운로드 방법 (GitHub Actions)

1. 이 폴더(`android-flame-slime-rpg/`)의 내용을 GitHub 저장소 **루트**에 그대로 푸시합니다. (`.github/workflows/build-apk.yml` 포함)
   - GitHub 연결: `@alscjf6702` 계정
2. `main`(또는 `master`) 브랜치에 푸시하면 **Actions → Build Android APK** 가 자동 실행됩니다.
   수동 실행은 **Actions → Build Android APK → Run workflow**.
3. 워크플로가 성공하면 실행 결과 페이지 하단 **Artifacts**에서 `flame-slime-rpg-debug-apk` ZIP을 내려받습니다.
4. ZIP 안의 `app-debug.apk`를 안드로이드 폰으로 옮겨 설치합니다. (출처를 알 수 없는 앱 설치 허용 필요)

> 워크플로 구성: `ubuntu-latest` · `actions/checkout@v4` · `actions/setup-java@v4`(Temurin 17) ·
> `gradle/actions/setup-gradle@v4`(**Gradle 8.7**) · Android SDK `platforms;android-34`, `build-tools;34.0.0` ·
> `gradle assembleDebug --no-daemon` · `actions/upload-artifact@v4`
> (`gradlew`/`gradle-wrapper.jar` 바이너리는 포함하지 않았습니다 — Actions가 Gradle 8.7을 설치해 빌드합니다.)

### 직접 빌드하기

```bash
# 1) GitHub Actions 없이 로컬에서 (Gradle 8.7 + JDK 17 + Android SDK 34 필요)
gradle assembleDebug
# 결과: app/build/outputs/apk/debug/app-debug.apk

# 2) 브라우저에서 게임만 미리 실행 (PC/모바일 브라우저, WebGL 지원 필요)
cd app/src/main/assets/www
python3 -m http.server 8080
# → http://localhost:8080
```

---

## 🎮 플레이 방법

- **전투 탭**: 4개의 스킬 메달리온 + `공격` / `방어(패링)` / `물약`
  - 적이 공격을 준비할 때(⚠) **방어**를 누르면 **패링** — 피해 대폭 감소 + 적 기절 + 다음 공격 **반격 찬스(확정 치명타·피해 +60%)**
  - 몬스터는 일반 공격 · 강공격(예고 모션) · 2연타 · (보스)필살기를 사용합니다
  - 콤보를 쌓으면 공격력이 최대 +60%까지 상승합니다
  - 공격은 내려베기·올려베기·전진 찌르기·회전 베기·점프 내려찍기 5종 모션이 순환합니다
- **장비 탭**: 장착 무기·갑옷 강화(골드), **마법 상자 열기**, 보관함에서 장착/분해 (드래그 스크롤)
- **스킬 탭**: 골드로 4개 스킬 레벨업 (최대 Lv.10)
- **월드맵 탭**: 바이옴·스테이지 현황, 클리어한 스테이지로 이동·반복 사냥, 무한 회랑 도전
- **상단 도구**: `AUTO`(자동사냥) · 소리 · 화면 유지 · 일시정지
- **키보드(PC 브라우저)**: `A/1` 공격 · `S/2` 방어 · `D/3` 물약 · `Q/4` 룬 슬래시 · `W/5` 천둥 낙뢰 · `E/6` 화염 유성우 · `R/7` 성스러운 수호 · `Esc` 일시정지
- **안드로이드 뒤로가기**: 모달 닫기 → 다른 탭이면 전투 탭으로 → 전투 중이면 일시정지 → 타이틀에서만 앱 종료

### 오프라인 자동사냥 흐름

1. 앱이 백그라운드로 가면(`onPause`/`visibilitychange`/`pagehide`) 세이브와 함께 `lastActiveAt`을 기록하고 WebView 타이머를 멈춥니다.
2. 복귀 시(`onResume`/`visibilitychange`/재실행) 경과 시간이 **30초 이상**이면 최대 **12시간**까지 정산합니다.
   현재 전투력(DPS)과 생존력을 추정해 돌파 가능한 스테이지는 계속 밀고, 막히면 직전 클리어 스테이지를 반복 사냥하며
   처치 수 · 골드 · 경험치 · 레벨업 · 장비 드랍(자동 장착/보관/분해)을 계산합니다.
3. **「오프라인 자동사냥 보상」** 팝업에서 내용을 확인하고 **「보너스 100% 수령」**을 누르면 골드·경험치 2배가 적용됩니다.

---

## 📁 프로젝트 구조

```
android-flame-slime-rpg/
├─ .github/workflows/build-apk.yml   # GitHub Actions APK 빌드
├─ .gitignore
├─ README.md
├─ build.gradle                      # AGP 8.5.2 (apply false)
├─ settings.gradle                   # rootProject.name = "FlameSlimeRPG", include ':app'
├─ gradle.properties                 # android.useAndroidX=true, -Xmx2g
└─ app/
   ├─ build.gradle                   # namespace/applicationId com.mincheol.flameslimerpg, compileSdk 34, minSdk 24, versionCode 3 / versionName 2.0
   ├─ proguard-rules.pro
   └─ src/main/
      ├─ AndroidManifest.xml         # 앱 이름 '불꽃 슬라임 RPG', 풀스크린 테마, VIBRATE만(인터넷 권한 없음)
      ├─ java/com/mincheol/flameslimerpg/MainActivity.java
      ├─ res/
      │  ├─ values/{colors,strings,styles}.xml
      │  └─ mipmap-{mdpi,hdpi,xhdpi,xxhdpi,xxxhdpi}/ic_launcher.png · ic_launcher_round.png
      └─ assets/www/
         ├─ index.html               # v2.0 게임 전체 (단일 <canvas> WebGL 엔진 + 100% 캔버스 RPG UI + WebAudio — 오프라인)
         ├─ assets_embedded.js       # PNG 에셋 data URI 내장본 (WebGL 텍스처 업로드용, 원본 PNG 는 assets/ 에 유지)
         └─ assets/
            ├─ hero.png  monster.png  hero_face.png
            ├─ hero_skin_r0.png ~ hero_skin_r5.png
            ├─ mon_goblin.png  mon_skeleton.png  mon_golem.png  mon_ice_dragon.png
            └─ bg.png  bg_forest.png  bg_volcano.png  bg_ice.png  bg_sky.png
```

### 에셋 규격

- 스프라이트: 512px RGBA PNG (단색 배경 제거 + 부드러운 그림자 포함, 외곽선 정리 완료)
- 배경: 1200×675 PNG (256컬러 최적화, 캐릭터·텍스트 없음)
- 런처 아이콘: 둥근 사각형/원형 — 남색 배경 + 골드 프레임 + 용사 얼굴 (48/72/96/144/192px)

---

## 🔧 기술 메모

- **패키지**: `com.mincheol.flameslimerpg` · versionCode 3 · versionName 2.0
- **렌더러**: WebGL 1.0 (`webgl` 컨텍스트, SwiftShader 포함) — 단일 `<canvas id="glCanvas">` 전체화면. 미지원 시 같은 캔버스 2D 폴백.
- **권한**: `VIBRATE`만 사용 (인터넷 권한 없음 → 완전 오프라인)
- **JS 브리지** (`window.AndroidFSRPG`): `setKeepScreenOn(boolean)` · `vibrate(ms)` · `getPlatform()`
- **JS 복귀/저장 훅** (`window.FSRPG`): `onPause()` · `onResume()` · `handleBack()` · `isPlaying()` (+ `debugStats()` · `debugHitboxes()` · `debugSetNextAttack(kind)` · `debugTimeScale(s)` 테스트용)
- **데스크톱/모바일 브라우저**에서도 `index.html`을 그대로 열어 플레이할 수 있습니다. (화면 유지 토글은 브라우저에서는 Screen Wake Lock API로 대체 동작)
- **출처 제약 메모**: `file://` 로딩 시 WebGL 텍스처 업로드가 보안 예외를 내지 않도록 `assets_embedded.js` 의 data URI 이미지를 사용합니다. (Android WebView 의 `setAllowFileAccessFromFileURLs(true)` 환경에서는 원본 파일 경로도 허용)
