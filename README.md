# ⚔️ 불꽃 슬라임 RPG — Android APK 프로젝트

달빛 고성에서 천공의 황금 신전까지 **다섯 세계(5개 바이옴 · 25스테이지 + 무한 회랑)** 를 누비는
16비트 픽셀 판타지 RPG입니다. 순수 Android 프레임워크(`Activity` + `WebView`)만 사용해
외부 라이브러리·인터넷 없이 **100% 오프라인**으로 동작하며, 게임 전체는 `app/src/main/assets/www/` 안에 들어 있습니다.

---

## 🆕 v1.1 업데이트 (versionCode 2 · versionName 1.1)

- **캐릭터·몬스터 크기 축소**: 전투 스프라이트를 기존 대비 약 68%로 줄이고(보스는 일반 대비 1.25배), 발밑 접지 그림자·검기·피격 폭발·데미지 숫자 좌표를 축소 스케일에 맞춰 재계산했습니다.
- **살아 움직이는 모션**: 용사 — 호흡 대기, 대시 전진 → 검 휘두르기(콤보별 내려베기/올려베기/찌르기 + 검기 궤적·모션 고스트) → 복귀 3단계 공격, 방어/패링(황금 반격 스윙), 스킬 시전 도약, 피격 넉백·적/백 플래시, 스테이지 전환 시 오른쪽으로 달려 나가는 질주(먼지 파티클 + 배경 스크롤 가속). 몬스터 — 종류별 대기 바운스(슬라임 squash & stretch, 드래곤 부유 등), 오른쪽 밖에서 뛰어 들어오는 등장, 공격 전 웅크림·떨림·수렴하는 붉은/주황 충전 링 → 돌진 → 복귀, 피격 찌그러짐, 회전·축소되며 빛·연기로 흩어지는 소멸.
- **장비 외형 실시간 변화**: 장착 무기·갑옷의 등급(일반/고급/희귀/영웅/전설/신화)에 따라 갑옷 색·망토·오라·날개·후광·룬이 바뀌고(`assets/hero_skin_r0~r5.png`), 손에 쥔 검의 형태·색·검기 궤적 색이 무기 등급에 따라 달라집니다. 장비 탭 장착 카드에 외형 프리뷰 썸네일 추가.
- **호환성**: 기존 앱 위에 덮어쓰기 업데이트 가능(versionCode 2).

---

## ✨ 주요 기능

| 항목 | 내용 |
|---|---|
| 🗺️ **5개 환경 · 25스테이지 + 무한 회랑** | 달빛 고성 대교(1–5) → 발광 버섯 숲(6–10) → 용암 화산 동굴(11–15) → 서리빛 얼음 성채(16–20) → 천공의 황금 신전(21–25). 5스테이지마다 **보스전**(거대 크기·필살기·보상 2배·확정 장비 드랍). 25스테이지 클리어 후 끝없이 강해지는 **무한 회랑** 개방 |
| 👹 **몬스터 5종** | 불꽃 뿔 슬라임 · 독포자 고블린 · 해골 기사 · 용암 골렘 · 빙결 드래곤 새끼 (+ 바이옴별 보스) |
| ⚔️ **장비 시스템** | 무기·갑옷 2슬롯 × 6등급(일반/고급/희귀/영웅/전설/신화). 사냥 드랍(더 좋으면 자동 장착), **마법 상자 뽑기**, **강화(+1~+15)**, **분해(골드 환원)**, 보관함 24칸 |
| 🌟 **화려한 스킬 4종** | **룬 슬래시**(청록 초승달 4연속 참격) · **천둥 낙뢰**(다중 번개 + 암전/섬광 + 기절) · **화염 유성우**(불꽃 유성 폭발 + 화상 도트) · **성스러운 수호**(황금 빛기둥 + 대량 회복 + 보호막). 골드로 스킬 레벨업(최대 Lv.10) |
| 🤖 **자동사냥 & 오프라인 자동사냥** | `AUTO` 토글 시 공격·스킬·패링·물약 자동. **폰을 잠그거나 앱을 종료해도 최대 12시간까지** 경과 시간을 정산해 처치 수·골드·경험치·레벨·장비 드랍을 시뮬레이션하고 **「오프라인 자동사냥 보상」** 팝업으로 수령(광고 없이 **보너스 100%** — 골드·경험치 2배) |
| 💡 **화면 꺼짐 방지(절전 자동사냥 모드)** | `FLAG_KEEP_SCREEN_ON` 연동 토글 — 화면을 켜 둔 채로 자동사냥 |
| 🎨 **다크 판타지 UI** | 유리질감 옵시디언 + 샴페인 골드 테마. 상단 HUD(환경 배지·스테이지·HP/XP·전투력·골드·AUTO/소리/화면유지/일시정지), 하단 4탭(**전투 · 장비 · 스킬 · 월드맵**). 가로/세로 모두 대응 |
| 🎵 **사운드** | Web Audio API 기반 레트로 8/16비트 효과음(공격·치명타·패링·4스킬·레벨업·보상 등) + 음소거 토글 |
| 💾 **저장** | `localStorage`에 레벨·골드·장비·스킬·스테이지·최고 기록·설정·`lastActiveAt` 영구 저장 |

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

# 2) 브라우저에서 게임만 미리 실행 (PC/모바일 브라우저)
cd app/src/main/assets/www
python3 -m http.server 8080
# → http://localhost:8080
```

---

## 🎮 플레이 방법

- **전투 탭**: 4개의 스킬 버튼 + `공격` / `방어(패링)` / `물약`
  - 적이 공격을 준비할 때(느낌표 ⚠) **방어**를 누르면 **패링** — 피해 대폭 감소 + 적 기절 + 다음 공격 **반격 찬스(확정 치명타·피해 +60%)**
  - 몬스터는 일반 공격 · 강공격(예고 모션) · 2연타 · (보스)필살기를 사용합니다
  - 콤보를 쌓으면 공격력이 최대 +60%까지 상승합니다
- **장비 탭**: 장착 중인 무기·갑옷 강화(골드), **마법 상자 열기**, 보관함에서 장착/분해
- **스킬 탭**: 골드로 4개 스킬 레벨업 (위력·효과·쿨타임 개선)
- **월드맵 탭**: 바이옴·스테이지 현황, 클리어한 스테이지로 이동·반복 사냥, 무한 회랑 도전
- **상단 아이콘**: `AUTO`(자동사냥) · 🔊 소리 · 💡 화면 유지 · ⏸ 일시정지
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
   ├─ build.gradle                   # namespace/applicationId com.mincheol.flameslimerpg, compileSdk 34, minSdk 24, 외부 의존성 없음
   ├─ proguard-rules.pro
   └─ src/main/
      ├─ AndroidManifest.xml         # 앱 이름 '불꽃 슬라임 RPG', 풀스크린 테마, VIBRATE만(인터넷 권한 없음)
      ├─ java/com/mincheol/flameslimerpg/MainActivity.java
      ├─ res/
      │  ├─ values/{colors,strings,styles}.xml
      │  └─ mipmap-{mdpi,hdpi,xhdpi,xxhdpi,xxxhdpi}/ic_launcher.png · ic_launcher_round.png
      └─ assets/www/
         ├─ index.html               # 게임 전체 (HTML/CSS/JS/Canvas/WebAudio — 오프라인 단일 파일)
         └─ assets/
            ├─ hero.png  monster.png  hero_face.png
            ├─ mon_goblin.png  mon_skeleton.png  mon_golem.png  mon_ice_dragon.png
            └─ bg.png  bg_forest.png  bg_volcano.png  bg_ice.png  bg_sky.png
```

### 에셋 규격

- 스프라이트: 512px RGBA PNG (단색 배경 제거 + 부드러운 그림자 포함, 외곽선 정리 완료)
- 배경: 1200×675 PNG (256컬러 최적화, 캐릭터·텍스트 없음)
- 런처 아이콘: 둥근 사각형/원형 — 남색 배경 + 골드 프레임 + 용사 얼굴 (48/72/96/144/192px)

---

## 🔧 기술 메모

- **패키지**: `com.mincheol.flameslimerpg` · versionCode 2 · versionName 1.1
- **권한**: `VIBRATE`만 사용 (인터넷 권한 없음 → 완전 오프라인)
- **JS 브리지** (`window.AndroidFSRPG`): `setKeepScreenOn(boolean)` · `vibrate(ms)` · `getPlatform()`
- **JS 복귀/저장 훅** (`window.FSRPG`): `onPause()` · `onResume()` · `handleBack()` · `isPlaying()`
- **데스크톱/모바일 브라우저**에서도 `index.html`을 그대로 열어 플레이할 수 있습니다. (화면 유지 토글은 브라우저에서는 Screen Wake Lock API로 대체 동작)
