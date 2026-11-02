# Feeling Android 구현 계획서

## 현재 실행 범위와 검증 현황 — 2026-11-02

아래 원안보다 이후 사용자 지시가 우선한다. OneDrive 저장과 Play 배포는 하지 않는다. 원어민 검수는 AI 자체 검수로 대체하며, 초안 HTML 화면을 Android에 그대로 적용하지 않는다. 현재 파란색 Android 화면을 유지한다. 버튼은 왼쪽 NOT YET / 오른쪽 I KNOW이며, 스와이프 방향은 사용자 확인대로 기존 규칙을 유지한다. 사용자 앱 이름은 **Feeling(s)**, 별도 검사 앱은 **Feeling**이다.

- Phase 1~18: 도메인·저장소·콘텐츠·주요 화면 구현 및 회귀 검사가 존재한다. 추가로 카테고리별 숙련 통계, 복습 썸네일/카테고리/즐겨찾기, 화면별 스크롤 복원, 손상된 설정 복구를 보완했다. 전체 수용 기준 통과와 동의어는 아니다.
- Phase 19: 런타임 의존성 186개를 OSV에 대조하고 Guava 취약점을 수정했다. 재검사에서 일치 항목 0건. CI 검사 단계와 186개 라이선스 선언 목록을 추가했고, 실제 학습 명령의 동의·철회·커밋 순서·중복 이벤트도 기기에서 검증했다.
- Phase 20: 기존 4개 논리적 화면 크기 × 3개 언어 × 2개 글자 크기 검사를 통과했다. 추가된 한국어는 Galaxy S25+에서 언어 전환과 200% 큰 글자 주요 화면 접근을 별도 확인했다. 360×640, 200%의 긴 pseudo 문구·RTL과 실제 TalkBack 자동재생 억제도 검사했다. 물리적 태블릿과 TalkBack 전체 수동 발화 순서 검수를 의미하지 않는다.
- Phase 21: 실제 Galaxy S25+ Macrobenchmark와 Baseline Profile 생성·적용 비교를 완료했다. 적용 후 준비 완료 중앙값 201.9ms, 최대 216.1ms. 카드 전환 5회는 33~39ms였고 심각한 정지는 없었다. 프레임 overrun P95 18.6ms로 일부 지연 프레임은 남는다. 640회 상세 표시·10회 Activity 재생성과 3×20장 세션에서 OOM/잔존 Activity가 없음을 확인했다.
- Phase 22: [115개 추적표](android-app/docs/ACCEPTANCE-TRACEABILITY.md)를 유지한다. 현재 DEVICE VERIFIED 60, DEVICE PARTIAL 19, BUILD/SCAN VERIFIED 6, POLICY COVERED 19, SCOPE ADAPTED 7, OUT OF SCOPE 4, PENDING 0이다. 부분·정책 검사를 전체 통과로 취급하지 않는다.
- Phase 23: 사용자 결정으로 Play 배포·서명·내부 테스트 제외.
- Phase 24: 출시 승인이 아닌 로컬 APK·개발 인수인계로 범위 변경.

2026-11-01 추가 완료: 약국 음성 앞뒤 잘림 방지를 위한 무음 여유 및 콘텐츠 v3 업데이트, 재생의 일시 정지를 완료로 오인하던 판정 수정, API 26에서 발견한 상태 역행·카테고리 버튼 가림 수정. 양쪽 저장소 검사는 확장된 12개가 통과했고, 분석·경합·카드 스택·RTL·장시간·TalkBack 검사를 추가했다. Galaxy에서 실패 migration의 원본 보존과 transaction Flow의 커밋 상태 단일 방출을 추가 검증했다. 직접 청취 확인은 사용자 사정으로 보류.

2026-11-02 추가 완료: 기존 약국 녹음에서 첫 음절이 들리지 않는 문제를 피하기 위해 로컬 Microsoft Heami ko-KR로 `약국` 음성을 새로 생성했다. 약 0.91초 lead-in과 0.53초 tail을 포함한 콘텐츠 v4로 교체했고, 전체 품질 게이트 및 Galaxy S25+의 세 공급자 선호 재생 완료 검사 1/1을 통과했다. 최종 사용자 청취 확인만 별도로 남긴다.

2026-11-02 한국어 지원 완료: 언어 선택에 한국어를 추가하고, UI 125개 문구와 64개 카드의 한국어 의미·설명을 콘텐츠 v5에 포함했다. 번역 총 256개와 네 UI 사전의 키·placeholder·영어 fallback 방지 검사가 통과했다. Galaxy S25+에서 한국어 전환과 200% 큰 글자 접근 검사 2/2를 통과했다.

2026-11-02 마감 검증: 빈/손상 세션 복구 오류, 모션 감소 분기, 33~39ms 카드 전환을 Galaxy에서 확인했다. 안정 API 36 영문 경로에서 최종 qualityGate와 debug APK·instrumentation 컴파일이 통과했으며 추적표 PENDING은 0개다.

2026-11-02 API 31 TalkBack·다국어 QA: Android 12 에뮬레이터에서 한국어로 모든 주요 버튼을 실제로 눌러 확인했고, 4개 언어 흐름의 화면 문구를 수집했다. 재현된 결함 3건을 수정했다. (1) 시작 화면 이미지의 접근성 이름이 항상 영어였다. (2) 언어 선택 상태가 접근성에 노출되지 않았다. (3) 일본어·중국어 용어가 불일치했다(콘텐츠 v7, AI 자체 검수). 신규 `LocalizedAccessibilityTest`는 수정 전 2/2 실패, 수정 후 2/2 통과했다. 전체 instrumentation은 API 31에서 전제 조건 충족 시 42/42, API 26에서 41/42다(API 26은 TalkBack 미설치). API 26 화면 전환 회귀는 없었다. 다만 adb·에뮬레이터 콘솔 입력이 TalkBack 제스처로 인식되지 않아 **실제 TalkBack 발화 순서와 제스처 탐색은 사람이 확인해야 한다.** 약국 음성은 자동 검사(전체 프레임 전달, 앞 0.91초·뒤 0.63초 무음)만 했고 청취 확인은 남아 있다. 세트 시트의 `Close sheet`/`Drag handle`이 시스템 언어로 읽히는 문제(P3)는 미수정이다. 상세: [API 31 QA 보고서](android-app/qa-evidence/2026-11-02-api31/QA_API31_TALKBACK_REPORT.md). 최종 APK SHA-256 `F2E64C45FED6471B521E479C999D5B8CA7D0CFD5B0E916B2E34B1D251B89CBD3`.

2026-11-02 카테고리 확장(콘텐츠 v8): 사용자 요청에 따라 숙박·관광 3장, 쇼핑·일상생활 14장, 안전·규칙 19장 등 36장을 추가했다. 이제 다섯 카테고리가 모두 20장이고 전체 100장이다. 따라서 원안과 SRS의 64장·20/20/17/6/1 구성은 이 결정으로 대체된다. 새 이미지는 사진이 아니라 코드로 그린 간판 일러스트(`tools/sign-illustrations.mjs`)이고 한글만 표기한다. 발음은 Windows ko-KR 음성으로 로컬 생성했다(앞 약 0.9초·뒤 약 0.5초 무음). 4개 언어 문구는 AI 자체 검수다. 콘텐츠 검증은 100장·번역 400개·음성 112개, 이미지 디코드 100장 모두 통과했다. 기기 테스트는 API 26·API 31 각각 데이터 모듈 16/16을 통과했다. 앱 모듈은 SAFETY 1장을 전제로 하던 테스트 2개를 5장 세트에 맞게 고친 뒤 통과했고, TalkBack 테스트는 API 31에서 TalkBack을 켠 상태로 통과했다. 사람의 청취·시각 확인은 남아 있다. 최종 APK SHA-256 `A8B9C79E016F44CBA9A3FD91440576EA84F885D19DD222381C96DB2B04035927`. 상세: `android-app/qa-evidence/2026-11-02-expansion/`.

2026-11-02 연보라 UI·새 기능(콘텐츠 v9): 사용자가 디자인 방향을 바꿨다. 타깃은 20~30대 여성이고 색감은 연한 보라색이다. 따라서 "파란색 유지" 규칙과 HTML 초안 비교 제외 결정 중 색상 부분은 이 결정으로 대체된다. 연보라 테마와 홈 리디자인, 간판 퀴즈(XP·콤보·레벨·하루 5문제), 위로 스와이프 즐겨찾기, 장소별 한국어 표현을 추가했다. 간판 카메라 + 나만의 단어장은 오프라인 빌드에서 새 의존성을 받을 수 없어 미착수이며 `CODEX_HANDOFF.md`에 인계했다. qualityGate와 데이터 모듈 기기 테스트를 통과했다. 앱 모듈은 두 에뮬레이터 동시 실행에서 일부 시간 초과가 났고, 단독 재실행으로 통과했다. 상세: `android-app/qa-evidence/2026-11-02-lavender-ui/LAVENDER_UI_REPORT.md`. 최종 APK SHA-256 `1D6C7618E6BA66F66BE79177A0C75B8A2FA78B381EAAED369D764B5215595F4D`.

2026-11-03 간판 카메라(OCR, 콘텐츠 v10): 사용자 결정에 따라 원안의 "런타임 OCR 제외" 범위를 바꿔 기기 내 OCR만 추가했다(유료 AI·온라인 번역 없음). 번들형 ML Kit 한국어 인식으로 사진(시스템 카메라 또는 갤러리, CAMERA 권한 없음)의 글자를 읽고 앱의 100개 카드와 매칭한다. 비행기 모드에서 기기 OCR 테스트를 통과했고, 두 에뮬레이터의 전체 기기 테스트도 통과했다(환경 조건 실패 제외). APK는 77MB로 커졌다. 상세: `android-app/qa-evidence/2026-11-03-ocr/OCR_REPORT.md`. 최종 APK SHA-256 `5E09BCC14DA6ED36DCD839B44D13658692A8DAF8DD6DD5D509EA874276ED632B`.

2026-11-03 시작 흐름 개편(콘텐츠 v11): 사용자 요청에 따라 시작 흐름을 바꿨다. 순서는 읽까치 마스코트와 Quicksand 둥근 글꼴 'Feeling' 인트로(콘텐츠 준비 후 1초) → '한국어를 더 쉽고 편하게 배워요!' + 시작하기 → 언어 선택 + 다음 → 홈이다. 원안의 관심 분야·튜토리얼·연습 결과와 시작 화면 사진·Skip은 첫 실행 흐름에서 빠졌다(화면 코드는 남아 있음). 두 번째 실행부터는 인트로 → 홈. 증거: `android-app/qa-evidence/2026-11-03-intro/`. API 26 기기 테스트 데이터 16/16, 앱 45/46(TalkBack 미설치 1). 최종 APK SHA-256 `044113EA5919DD99D69F7AEDA97C4E1CB7CBE8D823FE155F121DAFEA4C2A0D3C`.

**현재 사용자가 정한 로컬 개발 범위의 PENDING 항목은 0개다.** 다만 DEVICE PARTIAL·POLICY COVERED를 완전한 기기 수용 통과로 바꾸지 않으며, 출시·외부 검수 제외 범위도 완료로 가장하지 않는다. 최신 상세 결과는 [후속 검증 기록](android-app/docs/FOLLOWUP-VALIDATION-2026-11-01.md)을 기준으로 한다.

---

| 항목 | 내용 |
|---|---|
| 문서 버전 | 1.0 |
| 작성일 | 2026-10-21 |
| 개발 형태 | Android 네이티브 / Kotlin / Jetpack Compose |
| 개발 인원 | Android 개발자 1명 |
| 총 개발량 | **72 man-day** |
| 순수 개발 기간 | 주 5일 기준 약 **14주 2일**(외부 검수·Play 심사 대기 제외) |
| Phase 구성 | **24 Phase × 3 man-day** |
| 구현 기준 | `korean-sign-learning-prototype.html` → `PRD_SRS_한국_간판_읽기_앱.md` → `ANDROID_IMPLEMENTATION_DESIGN.md` |
| 품질 원칙 | 경량 헥사고날, 생성자 주입/Hilt, TDD, Offline-first, 문화권 현지화 |

---

## 0. 계획의 목적과 우선순위

이 계획은 HTML 프로토타입의 모든 화면과 상호작용을 Kotlin Android 앱으로 재현하고, SRS에 정의된 데이터 정합성·오프라인·접근성·보안·Google Play 요구를 제품 수준으로 보완하기 위한 실행 순서다.

충돌이 생기면 다음 순서로 판단한다.

1. **사용자가 직접 조작하고 확인하는 기능·화면·전환은 HTML 프로토타입이 최우선**이다.
2. 저장 규칙, 실제 통계, 접근성, 보안, Android 생명주기처럼 HTML이 표현하지 못한 부분은 SRS를 따른다.
3. 클래스 책임, 의존성 방향, DI, 트랜잭션, 테스트 방식은 구현설계서를 따른다.
4. 세 문서에 없는 세부사항은 변경 비용이 낮고 테스트 가능한 방향으로 결정하고 ADR에 기록한다.

HTML의 시연용 고정 수치와 브라우저 전용 구현은 그대로 복제하지 않는다. 화면의 외형과 흐름은 유지하되 `localStorage`는 Room/DataStore, JavaScript 오디오는 Media3, 고정 진행률은 실제 학습 데이터로 구현한다.

---

## 1. 일정 산정 전제

### 1.1 man-day 정의

- 1 man-day는 개발자 1명의 정상 근무일이다.
- 각 날짜는 기능 코드만이 아니라 RED 테스트 작성, GREEN 구현, 리팩터링, 코드 리뷰 체크리스트, 문서 갱신을 포함한다.
- Phase 내부에서 미완료된 테스트가 있으면 다음 Phase로 기능 범위를 늘리지 않는다.
- 외부 원어민 검수 대기, Play Console 심사 대기, 사용자 의사결정 대기는 72 man-day에 포함하지 않는다.

### 1.2 포함 범위

- HTML의 14개 화면·다이얼로그와 모든 화면 전환
- 64장, 5개 카테고리, 카드 적층, 좌우 스와이프, 버튼 판정
- 답변 공개, 즐겨찾기, 답변 변경, 세션 결과
- Not yet/Favorites/Recent, Progress, Settings, 데이터 초기화
- Typecast/Gemini/Legacy 오프라인 음성 선택과 fallback
- 영어·한국어·일본어·중국어 UI와 64장 언어별 설명
- Room, DataStore, 상태 복원, 비행기 모드
- TalkBack, 200% 글자, 모션 감소, 휴대전화·태블릿 대응
- 익명 분석 동의 구조, 보안 검사, AAB 및 Play 내부 테스트
- 구현설계서의 115개 테스트 케이스와 요구사항 추적

### 1.3 제외 범위

- iOS, 웹 제품화, 계정·로그인·클라우드 동기화
- 런타임 TTS 생성, OCR, 사용자 사진 업로드
- 결제·광고·푸시 알림
- SRS의 후속 후보 기능

### 1.4 착수 시 필요한 사용자 결정

| 필요 시점 | 결정 항목 | 미확정 시 처리 |
|---|---|---|
| Day 1 전 | 최종 `applicationId` | 임시 `com.feelingkorea.app` 사용, Play 등록 금지 |
| Day 1 전 | 저장소와 기본 브랜치 정책 | 현재 저장소와 보호 브랜치 가정 |
| Day 10 전 | 이미지·음성 상업 배포 권리 기록 위치 | `content/rights` 임시 폴더 사용 |
| Day 13 전 | 영어·한국어·일본어·중국어 검수 책임자 | 사용자 결정에 따라 로컬 개발은 AI 자체 검수, 출시 Gate는 미통과 |
| Day 61 전 | 개인정보처리방침·지원 URL | 내부 AAB까지만 진행 |
| Day 67 전 | Play Console·서명 소유자 | 로컬 signed AAB까지만 진행 |

---

## 2. 매일 공통 작업 방식

각 man-day는 다음 순서를 지킨다.

1. 해당 날짜의 요구사항과 테스트 ID를 작업 브랜치/이슈에 연결한다.
2. 실패하는 도메인 또는 UI 테스트를 먼저 작성한다.
3. 최소 구현으로 테스트를 통과시킨다.
4. UI가 있는 날은 HTML과 Android 스크린샷을 나란히 비교한다.
5. 리팩터링 후 전체 회귀 테스트를 실행한다.
6. `lint`, `detekt`, `ktlint`, 단위 테스트 결과를 남긴다.
7. 발견된 결함은 재현 테스트를 추가한 뒤 수정한다.

완료되지 않은 기능을 숨기기 위한 하드코딩, 무조건 성공 처리, 테스트 비활성화는 허용하지 않는다.

---

## 3. Phase별 구현 일정

## Phase 1. 프로젝트 기반과 품질 파이프라인 — Day 1~3

**목표:** 이후 모든 기능을 같은 구조와 품질 기준으로 추가할 수 있는 빌드 가능한 뼈대를 만든다.

| Day | 구현 작업 | 테스트·검증 산출물 |
|---:|---|---|
| 1 | `applicationId`, minSdk 26, targetSdk, Kotlin/JDK/AGP 버전을 확정한다. `:app`, `:core:domain`, `:core:data`, `:core:ui` 모듈과 버전 카탈로그를 만든다. | Debug 앱 최초 실행, 모듈 의존성 그래프, ADR-001 초안 |
| 2 | Compose, Navigation, Hilt, Room, DataStore, Media3, Coil, Serialization 의존성을 구성한다. Debug/Release 빌드 타입과 테스트 source set을 만든다. | 각 모듈 smoke test, Hilt instrumentation smoke test |
| 3 | CI에 compile, unit test, lint, detekt, ktlint, secret scan을 연결한다. 커버리지 기준과 금지 의존성 검사를 추가한다. | 깨끗한 초기 CI, `:core:domain` Android 의존 금지 테스트 |

**Phase Gate:** 빈 앱이 API 26 에뮬레이터와 최신 Android 에뮬레이터에서 실행되고 CI가 동일 커밋을 검증해야 한다.

---

## Phase 2. 순수 Kotlin 도메인 모델과 정책 — Day 4~6

**목표:** UI·DB 없이 핵심 학습 규칙을 테스트로 고정한다.

| Day | 구현 작업 | 테스트·검증 산출물 |
|---:|---|---|
| 4 | `CardId`, `SessionId`, `LocaleTag`, `ContentCard`, `CardTranslation`, `AudioSource`, `StudySession`, `SessionAnswer`, `CardProgress`를 구현한다. 불변식을 값 객체에 둔다. | 잘못된 ID·locale·빈 번역·중복 카드 거부 단위 테스트 |
| 5 | `SessionSelectionPolicy`, `RecentPolicy`, `MasteryPolicy`, `LocaleResolutionPolicy`를 RED부터 구현한다. | TC-SES-001~010, TC-REV 핵심 분기, locale fallback 테스트 |
| 6 | `AudioSourceResolutionPolicy`, 세션 상태 머신, 도메인 오류를 구현한다. Inbound UseCase와 Outbound Port 인터페이스를 확정한다. | TC-STA-001~010, 음성 우선순위 단위 테스트, ADR-002 |

**Phase Gate:** `:core:domain`이 순수 JVM 테스트만으로 빌드되고 Android/Room/Hilt import가 0개여야 한다.

---

## Phase 3. Room·DataStore·트랜잭션 — Day 7~9

**목표:** 모든 사용자 기록과 설정에 단일 진실 공급원을 만든다.

| Day | 구현 작업 | 테스트·검증 산출물 |
|---:|---|---|
| 7 | Room Entity, DAO, Database를 작성한다. 콘텐츠, 번역, 오디오, 진행, 세션, 답변, Recent 테이블과 unique index를 구현한다. | in-memory DAO CRUD 테스트, schema export |
| 8 | Repository Adapter와 Room 트랜잭션을 구현한다. 답변 upsert, 진행 갱신, Recent 이동, 세션 완료·숙련 집계를 원자적으로 처리한다. | TC-ANS-007~012, TC-DB-001~007 |
| 9 | Preferences DataStore와 설정 Adapter를 구현한다. locale, 관심사, 세트 크기, 진동, 자동 재생, 음성 공급자, 분석 동의를 저장한다. | TC-SET-001~010, Room migration baseline, Fake/Room 계약 테스트 |

**Phase Gate:** 중복 판정과 동시 입력에도 한 답변만 저장되고 프로세스 재생성 후 설정과 완료 판정이 복원되어야 한다.

---

## Phase 4. 콘텐츠 팩과 빌드 검증 도구 — Day 10~12

**목표:** 64장 콘텐츠를 코드와 분리하고 누락된 자산이 Release에 들어가지 못하게 한다.

| Day | 구현 작업 | 테스트·검증 산출물 |
|---:|---|---|
| 10 | `manifest.json`, locale별 JSON, 이미지·오디오 디렉터리 구조와 rights manifest를 정의한다. HTML 카드 ID를 kebab-case 기준으로 정규화한다. | 64개 ID 목록과 HTML 원본 대조표 |
| 11 | `verifyContentPack` Gradle task를 구현한다. ID 유일성, 64장, 20/20/17/6/1 수량, 파일 존재, 이미지 decode, 오디오 header·0 byte·hash를 검사한다. | 의도적 누락/중복/손상 fixture가 실패하는 자동 테스트 |
| 12 | seed importer와 `contentVersion` 갱신 정책을 구현한다. 같은 버전의 중복 seed와 중간 실패를 안전하게 처리한다. | TC-DB-001~005, seed 재실행·rollback 테스트, 콘텐츠 감사 리포트 |

**Phase Gate:** 검증되지 않은 카드·번역·이미지·음성이 Release build를 실패시켜야 한다.

---

## Phase 5. 64장 이미지·오디오 자산 이전 — Day 13~15

**목표:** HTML의 학습 자산을 Android 오프라인 콘텐츠로 완전 이전한다.

| Day | 구현 작업 | 테스트·검증 산출물 |
|---:|---|---|
| 13 | Transport 20장과 Food 20장 이미지·메타데이터를 이전한다. 실제 상호·전화번호·워터마크가 없는지 rights 기록을 연결한다. | 40장 decode, 비율, ID, 금칙어 검사 |
| 14 | Stay 17장, Shopping 6장, Safety 1장을 이전한다. 모든 이미지를 `ContentScale.Fit`에 적합하게 점검하고 placeholder를 준비한다. | 전체 64장 gallery screenshot, 크롭·왜곡 0건 |
| 15 | Typecast, Gemini, Legacy 음성을 Android asset으로 이전하고 cardId별 공급자 manifest를 작성한다. 손상·누락 fallback fixture를 만든다. | 64/64 최소 1개 재생 가능, provider별 수량·sha256 리포트 |

**Phase Gate:** 비행기 모드에서 64장 이미지와 각 카드의 최소 1개 발음 파일을 읽을 수 있어야 한다.

---

## Phase 6. 문화권별 콘텐츠 현지화 — Day 16~18

**목표:** 영어·한국어·일본어·중국어를 각 언어 사용자가 이해하기 쉬운 설명으로 제공한다.

| Day | 구현 작업 | 테스트·검증 산출물 |
|---:|---|---|
| 16 | 64장 영어 `meaning`·`note`를 여행 상황 중심으로 정리한다. 음식은 주 판매 메뉴, 교통은 사용하는 상황을 설명한다. | 길이·금칙어·placeholder·fallback 검사, 영어 검수표 |
| 17 | 일본어 64장을 일본 여행 서비스의 자연스러운 용어·경어 수준으로 현지화한다. 한국 고유 개념은 짧은 정의를 덧붙인다. | TC-I18N 주요 케이스, 일본어 문화 검수표 |
| 18 | 중국어 간체 64장을 중국어권 여행자가 즉시 이해할 표현으로 현지화한다. 세 locale 승인 상태와 새 locale 등록 API를 완성한다. | TC-I18N-001~014, 64×3 번역 완전성 리포트 |

**Phase Gate:** 미승인 locale은 선택 목록에 나타나지 않고, 승인 locale에는 영어 fallback이나 미번역 키가 없어야 한다. 최종 출시는 원어민 승인 서명이 필요하다.

---

## Phase 7. 디자인 시스템·앱 셸·내비게이션 — Day 19~21

**목표:** HTML 디자인을 재현할 공통 Compose 기반과 14개 목적지의 내비게이션을 만든다.

| Day | 구현 작업 | 테스트·검증 산출물 |
|---:|---|---|
| 19 | 색상·타이포·간격·모서리·그림자 토큰, Primary/Secondary/Icon 버튼, Card, Chip, Progress를 구현한다. | Light theme screenshot, 강제 다크 색상 파손 검사 |
| 20 | App scaffold, status/navigation inset, 하단 Learn/Review/Progress navigation, 최대 폭 레이아웃을 구현한다. | 360×640, 390×844, 412×915 기본 screenshot |
| 21 | 모든 Route, NavGraph, 공통 Loading/Empty/Error 상태, Modal/BottomSheet/Snackbar를 연결한다. | route smoke test, back stack·deep state 테스트 |

**Phase Gate:** 모든 화면 목적지에 임시 화면으로 이동할 수 있고 공통 컴포넌트가 48dp 터치 영역을 만족해야 한다.

---

## Phase 8. Welcome과 Interests — Day 22~24

**목표:** HTML의 첫 진입, 언어 변경, 관심사 선택 흐름을 완성한다.

| Day | 구현 작업 | 테스트·검증 산출물 |
|---:|---|---|
| 22 | OB-01 Welcome의 로고, 기능 문구, Get started, Skip, 좌상단 언어 선택을 구현한다. locale 즉시 반영과 저장을 연결한다. | FR-001, FR-002, 언어 3종 screenshot/UI test |
| 23 | OB-02 Interests의 5개 카테고리 다중 선택, 진행 표시, Continue 활성 조건, 뒤로가기를 구현한다. | 0·1·복수 선택 UI test, FR-003 |
| 24 | Welcome→Interests와 Skip→Tutorial 전환, 앱 재실행 시 Welcome 시작·기록 보존 정책을 구현한다. | FR-005, 회전·재실행 navigation test |

**Phase Gate:** 세 언어 각각에서 Get started와 Skip 흐름이 HTML과 동일하게 동작해야 한다.

---

## Phase 9. Swipe Tutorial과 Practice Result — Day 25~27

**목표:** 실제 학습과 동일한 방향 규칙을 온보딩에서 체험하게 한다.

| Day | 구현 작업 | 테스트·검증 산출물 |
|---:|---|---|
| 25 | OB-03 Tutorial 카드, 뒤 카드 최대 2장, 안내 문구, 왼쪽 Know/오른쪽 Not yet 버튼을 구현한다. | 카드 0·1·2 preview screenshot, 접근성 focus 제외 검사 |
| 26 | Tutorial 스와이프 임계값·회전·배지·원위치 복귀를 구현하고 실제 `AnswerCard` 명령으로 수렴시킨다. | TC-ANS-001~006의 tutorial 변형, 방향 회귀 테스트 |
| 27 | OB-04 Practice Result의 전체 이미지, 판정 칩, 원문·로마자·의미·설명·음성·첫 세트 CTA를 구현한다. | FR-004, FR-023, 자동 재생 Off/On UI test |

**Phase Gate:** 왼쪽은 항상 I KNOW, 오른쪽은 항상 NOT YET이며 버튼과 스와이프 결과가 동일해야 한다.

---

## Phase 10. Learn Home과 Category Sheet — Day 28~30

**목표:** HTML 홈을 실제 Room 데이터로 구현하고 세트 진입 경로를 완성한다.

| Day | 구현 작업 | 테스트·검증 산출물 |
|---:|---|---|
| 28 | LN-01의 인사말, 오늘의 세트, Start/Practice CTA, streak, Review due 조건부 영역을 구현한다. | 기록 0·일부·완료 상태 screenshot |
| 29 | 5개 카테고리 2열 그리드, 실제 카드 수, 실제 진행률을 구현한다. HTML의 고정 수치를 모두 제거한다. | 20/20/17/6/1 수량과 진행률 단위/UI 테스트 |
| 30 | LN-02 BottomSheet, 5/10/20 세트 크기, Beginner, 실제 가능 장수 CTA, 바깥 탭·뒤로가기·드래그 닫기를 구현한다. | FR-010~012, category/start source 테스트 |

**Phase Gate:** 홈·카테고리·Review CTA가 올바른 카드 ID로 중복 없는 세션을 시작해야 한다.

---

## Phase 11. Study Card와 카드 적층 — Day 31~33

**목표:** HTML의 핵심 사진 카드 화면을 Android에서 정확히 재현한다.

| Day | 구현 작업 | 테스트·검증 산출물 |
|---:|---|---|
| 31 | ST-01 상단 닫기, 순번, 진행 표시, 질문, 고정 판정 버튼 영역을 구현한다. | 1/5·5/5·1/1 상태 screenshot |
| 32 | 현재 카드 뒤 다음 2장의 9dp/18dp offset, 97%/94% scale, opacity와 입력 차단을 구현한다. | TC-UI stack 0·1·2장, semantics tree 검사 |
| 33 | 로컬 이미지 loader, 다음 2장 prefetch, `ContentScale.Fit`, 비율 보존, decode 오류 placeholder를 구현한다. | FR-013~014, 다양한 종횡비 screenshot, 손상 이미지 테스트 |

**Phase Gate:** 남은 카드 수와 무관하게 현재 카드 크기가 흔들리지 않고 이미지 전체가 보여야 한다.

---

## Phase 12. 실제 스와이프·판정·중복 입력 방지 — Day 34~36

**목표:** 학습의 핵심 입력과 저장을 멱등하고 장애에 안전하게 완성한다.

| Day | 구현 작업 | 테스트·검증 산출물 |
|---:|---|---|
| 34 | 폭의 36% 임계값, ±16° 회전, 판정 배지 opacity, 미달 시 복귀, 150~240ms 이탈 애니메이션을 구현한다. | gesture threshold·velocity·cancel Compose test |
| 35 | 왼쪽/오른쪽 버튼과 접근성 action을 같은 `AnswerCardUseCase`에 연결하고 설정 기반 진동을 추가한다. | FR-020~022, 입력 방법별 동일 결과 테스트 |
| 36 | 빠른 더블 탭, 스와이프+버튼 경쟁, stale command, DB 실패 시 advance 금지를 구현한다. | TC-ANS-001~012 전체 통과, 트랜잭션 장애 테스트 |

**Phase Gate:** 어떤 입력 경쟁에서도 `seenCount`와 SessionAnswer가 한 번만 증가해야 한다.

---

## Phase 13. Answer Reveal과 오프라인 음성 — Day 37~39

**목표:** 판정 후 HTML의 학습 정보와 두 음성 공급자를 완성한다.

| Day | 구현 작업 | 테스트·검증 산출물 |
|---:|---|---|
| 37 | ST-02의 전체 이미지, 결과 칩, 원문, 로마자, locale 의미·설명, 카테고리, 고정 CTA와 본문 스크롤을 구현한다. | 긴 일본어·중국어·200% 글자 screenshot |
| 38 | Favorite, Change answer, Next sign/See results를 구현한다. 단일 카드 보기와 세션 보기를 구분한다. | FR-024, FR-034, 마지막 카드 navigation test |
| 39 | Media3 AudioPlayer Adapter, Typecast/Gemini 선택, Legacy fallback, 재생 상태·오류·재시도·autoplay를 구현한다. | TC-AUD-001~014, 비행기 모드 재생, 백그라운드 정지 |

**Phase Gate:** 선택 음성이 없거나 손상돼도 앱이 중단되지 않고 실제 사용한 공급자를 표시·기록해야 한다.

---

## Phase 14. 세션 완료·숙련·결과 — Day 40~42

**목표:** 실제 세션 데이터로 결과와 숙련 상태를 계산한다.

| Day | 구현 작업 | 테스트·검증 산출물 |
|---:|---|---|
| 40 | session started/completed 시각, 실제 경과 시간, known/not yet/favorite 집계를 구현한다. | clock fake 기반 duration·집계 테스트 |
| 41 | 서로 다른 완료 세션 Know 2회 숙련, 이후 Not yet 숙련 해제, 카테고리 숙련 변화량을 구현한다. | TC-REV-001~005, 동시 완료 transaction test |
| 42 | ST-03 Summary와 Review now/Practice another set/Back to Learn 전환을 구현한다. | FR-025, known 0/all/mixed screenshot/UI test |

**Phase Gate:** Summary의 모든 숫자가 저장된 세션과 일치하고 같은 세션의 답변 변경은 숙련 횟수를 부풀리지 않아야 한다.

---

## Phase 15. Review 전체 기능 — Day 43~45

**목표:** HTML의 Not yet·Favorites·Recent 복습 경험을 완성한다.

| Day | 구현 작업 | 테스트·검증 산출물 |
|---:|---|---|
| 43 | RV-01 탭, 목록 카드, 썸네일, 원문·의미·카테고리·별 표시, 탭별 빈 상태를 구현한다. | 세 탭 데이터 있음/없음 screenshot |
| 44 | Not yet/Favorites/Recent query, Recent 중복 제거·최신 우선·100개 제한을 구현한다. | TC-REV-006~010, FR-040~042 |
| 45 | 목록 카드→ST-02 단일 카드, Review all 세션, 탭·스크롤 위치 생명주기 유지와 즉시 갱신을 구현한다. | navigation back·Flow 갱신·프로세스 내 복원 UI test |

**Phase Gate:** 판정·즐겨찾기 변경이 앱 재시작 없이 즉시 정확한 탭에 반영되어야 한다.

---

## Phase 16. Progress와 실제 통계 — Day 46~48

**목표:** HTML의 고정 숫자를 모두 제거하고 설명 가능한 실제 지표를 제공한다.

| Day | 구현 작업 | 테스트·검증 산출물 |
|---:|---|---|
| 46 | 오늘/이번 주 고유 카드 수, 최근 7일 판정 수, 실제 streak를 시간대 주입으로 계산한다. | 자정·DST·빈 기록·연속/비연속 날짜 테스트 |
| 47 | mastered 수와 카테고리별 mastered/total/percent를 계산한다. Not started 상태를 구현한다. | denominator 0, 삭제 카드, 0/100% 테스트 |
| 48 | PG-01 metric 카드와 7일 막대그래프를 구현하고 날짜·수치 semantics를 제공한다. | FR-043~044, NFR-037, screenshot/TalkBack 검사 |

**Phase Gate:** 화면의 모든 통계는 DB에서 재계산 가능하고 시연용 상수는 코드에 없어야 한다.

---

## Phase 17. Settings·초기화·설정 즉시 반영 — Day 49~51

**목표:** HTML Settings의 모든 항목과 안전한 초기화를 구현한다.

| Day | 구현 작업 | 테스트·검증 산출물 |
|---:|---|---|
| 49 | Typecast/Gemini radio, 다운로드 수, 0개 공급자 비활성, Auto-play, Haptic, Interests를 구현한다. | TC-SET-001~006, 즉시 저장·재실행 테스트 |
| 50 | Anonymous analytics 동의, About의 앱/콘텐츠/음성팩 버전과 정보 화면을 구현한다. | 동의 Off 전송 0건, 버전 값 build metadata 일치 |
| 51 | DLG-02 Reset 확인/취소와 사용자 Room 데이터·DataStore 설정 삭제를 구현한다. 콘텐츠 seed는 유지하고 Welcome으로 이동한다. | TC-SET-007~010, NFR-024, 취소/성공/부분 실패 테스트 |

**Phase Gate:** 저장 버튼 없이 모든 설정이 반영되고 Reset은 명시적 확인 없이는 어떤 데이터도 삭제하지 않아야 한다.

---

## Phase 18. 상태 복원·세션 이탈·오류 상태 — Day 52~54

**목표:** Android 생명주기와 부분 자산 장애에도 학습 기록을 보존한다.

| Day | 구현 작업 | 테스트·검증 산출물 |
|---:|---|---|
| 52 | SavedStateHandle과 Room 세션 레코드로 현재 session/card/index/reveal 상태를 복원한다. Welcome 시작 정책과 완료 기록 보존을 결합한다. | FR-051~052, 회전·Don't keep activities 테스트 |
| 53 | DLG-01 Leave session/Keep learning, 이미 판정한 카드 보존, 홈 복귀를 구현한다. 백그라운드에서 음성을 정지한다. | FR-053, leave 전후 DB 검증 |
| 54 | 이미지·오디오 손상, DB 읽기 실패, 저장 공간 부족, 카테고리 0장, 번역 누락의 오류·빈 상태·재시도를 구현한다. | 오류 fixture E2E, 데이터 임의 초기화 0건 |

**Phase Gate:** 강제 종료·회전·백그라운드 전환 후 중복 판정이나 데이터 손실이 없어야 한다.

---

## Phase 19. 분석·보안·개인정보 — Day 55~57

**목표:** 선택적 익명 분석과 비밀정보 없는 배포 구조를 완성한다.

| Day | 구현 작업 | 테스트·검증 산출물 |
|---:|---|---|
| 55 | `AnalyticsPort`, NoOp/Recording Adapter와 SRS 이벤트 13종을 구현한다. DB commit 뒤에만 이벤트를 기록한다. | 이벤트 이름·허용 속성 contract test |
| 56 | 동의 Off 차단, 민감 속성 금지, 이벤트 중복 방지와 analytics 실패가 학습을 롤백하지 않는 처리를 구현한다. | NFR-023, failure injection test |
| 57 | manifest 권한 최소화, release logging redaction, API key/토큰/개인 경로 secret scan, dependency·license 점검을 수행한다. | NFR-020~025 보안 리포트, 금지 권한/API 키 0건 |

**Phase Gate:** 분석 Off에서 네트워크 분석 호출이 0건이고 AAB/소스에 TTS 키가 없어야 한다.

---

## Phase 20. 접근성·반응형·문화권 UI 검수 — Day 58~60

**목표:** 스와이프를 사용할 수 없는 사용자와 다양한 화면·언어에서도 전 기능을 사용할 수 있게 한다.

| Day | 구현 작업 | 테스트·검증 산출물 |
|---:|---|---|
| 58 | TalkBack label/action/focus 순서, 버튼만으로 전체 세션, 색 외 아이콘·텍스트 상태 표현을 완성한다. | NFR-030~034, accessibility scanner 결과 |
| 59 | 200% 글자, 긴 일본어·중국어, 360×640, 390×844, 412×915, 태블릿 최대 폭과 inset을 조정한다. | locale×기기 screenshot matrix |
| 60 | 시스템 모션 감소 시 회전·큰 이동 제거, TalkBack 발화 후 autoplay, 그래프 대체 설명을 구현한다. | NFR-035~037, TC-UI-001~015 |

**Phase Gate:** TalkBack과 판정 버튼만으로 온보딩부터 5장 세션 완료까지 가능해야 한다.

---

## Phase 21. 성능·메모리·안정성 강화 — Day 61~63

**목표:** SRS의 성능·안정성 기준을 계측 가능한 상태로 충족한다.

| Day | 구현 작업 | 테스트·검증 산출물 |
|---:|---|---|
| 61 | Macrobenchmark로 cold start, 카드 피드백, 화면 전환을 측정한다. Baseline Profile을 추가한다. | NFR-001~002 benchmark 리포트 |
| 62 | 다음 2장 prefetch, Coil cache, 이미지 downsample, 저메모리 cache 해제, 오디오 player 수명과 누수 여부를 최적화한다. | NFR-003~004, heap·LeakCanary 개발 검사 |
| 63 | StrictMode, 메인 스레드 I/O, 빠른 연속 입력, 64장 장시간 세션, 반복 회전·백그라운드 stress test를 수행하고 수정한다. | NFR-005, ANR/crash/transaction 손상 0건 |

**Phase Gate:** 기준 기기에서 Welcome 3초 이내, 입력 피드백 100ms 이내, 전환 300ms 이내 목표를 만족해야 한다.

---

## Phase 22. 전체 회귀·요구사항 추적 — Day 64~66

**목표:** HTML과 SRS의 모든 기능이 빠짐없이 연결됐음을 증명한다.

| Day | 구현 작업 | 테스트·검증 산출물 |
|---:|---|---|
| 64 | 구현설계서의 115개 TC를 전수 실행하고 누락 테스트를 보충한다. Domain/Data/UI 결과를 통합한다. | 115개 테스트 결과와 커버리지 리포트 |
| 65 | HTML 화면별 golden screenshot과 Android screenshot을 비교한다. 14개 화면, modal, 빈 상태, 오류 상태, 언어 3종을 검수한다. | 프로토타입 일치 체크리스트와 승인 이미지 |
| 66 | FR-001~053, NFR-001~037 추적표를 실제 테스트·커밋·화면에 연결하고 비행기 모드 E2E를 수행한다. | 미추적 Must 0건, 오프라인 E2E 영상/로그 |

**Phase Gate:** HTML 기능 목록, SRS Must 요구사항, 테스트 중 서로 연결되지 않은 항목이 0개여야 한다.

---

## Phase 23. Google Play 배포 준비와 내부 테스트 — Day 67~69

**목표:** 설치 가능한 Release AAB와 스토어 제출 자료를 만든다.

| Day | 구현 작업 | 테스트·검증 산출물 |
|---:|---|---|
| 67 | 앱 이름, adaptive icon, feature graphic, 스크린샷, 버전 정책, ProGuard/R8, 서명 구성을 준비한다. | signed AAB, bundletool 설치 smoke test |
| 68 | 개인정보처리방침, Data safety, 콘텐츠 등급, 대상 연령, 광고 없음, 권한 설명을 실제 코드와 대조한다. | 정책-구현 일치 체크리스트 |
| 69 | Play 내부 테스트에 업로드하고 새 설치·업데이트·오프라인 핵심 시나리오와 Pre-launch report를 검증한다. | 내부 테스트 결과, crash/ANR/접근성 이슈 목록 |

**Phase Gate:** 내부 테스트 AAB가 API 26과 최신 Android 기기에 설치되고 핵심 흐름을 완료해야 한다.

---

## Phase 24. 결함 소진·Release Candidate·인수인계 — Day 70~72

**목표:** 알려진 중대 결함을 제거하고 재현 가능한 출시 후보를 넘긴다.

| Day | 구현 작업 | 테스트·검증 산출물 |
|---:|---|---|
| 70 | Pre-launch와 회귀 결과의 P0/P1을 우선 수정한다. 모든 수정은 재현 테스트를 먼저 추가한다. | P0/P1 0건, 결함별 regression test |
| 71 | locale·기기·오프라인·복원·접근성 최종 회귀와 Release Gate를 실행한다. 콘텐츠·권리·음성 리포트를 동결한다. | 출시 체크리스트 전 항목 통과 기록 |
| 72 | RC tag/AAB를 만들고 빌드·콘텐츠 갱신·새 언어 추가·음성 생성·DB migration·롤백 절차를 문서화한다. | Release Candidate, 운영·개발 인수인계 문서 |

**Phase Gate:** P0/P1 결함 0건, 미승인 번역 0건, 유효 음성 누락 0건, secret 0건, Must 요구사항 미구현 0건이어야 한다.

---

## 4. 기능별 구현 시점 추적표

### 4.1 HTML 기능 추적

| HTML/SRS 기능 | 구현 Phase | 최종 검증 Phase |
|---|---:|---:|
| Welcome·언어 선택·Skip | 8 | 20, 22 |
| Interests | 8 | 20, 22 |
| Swipe tutorial·Practice result | 9 | 20, 22 |
| Learn home·streak·Review due | 10, 16 | 22 |
| Category sheet·5/10/20장 | 10 | 22 |
| Study card·전체 이미지·카드 적층 | 11 | 20~22 |
| 왼쪽 I KNOW·오른쪽 NOT YET | 12 | 22 |
| 판정 버튼·접근성 action | 12 | 20, 22 |
| Answer reveal·Change answer | 13 | 22 |
| Favorite | 13 | 15, 22 |
| Typecast·Gemini·fallback·autoplay | 5, 13, 17 | 22 |
| Session summary·실제 시간 | 14 | 22 |
| Not yet·Favorites·Recent | 15 | 22 |
| Progress·streak·7일 그래프·숙련 | 14, 16 | 20, 22 |
| Settings·Interests 변경 | 17 | 22 |
| Leave session·Reset data | 17, 18 | 22 |
| 앱 재실행·회전·프로세스 복원 | 18 | 21, 22 |
| 오류·빈 상태·손상 자산 | 18 | 21, 22 |
| 분석 동의·이벤트 | 19 | 22 |
| 영어·한국어·일본어·중국어 현지화 | 6 | 20, 22 |
| 향후 locale 확장 구조 | 2, 6 | 22 |
| Offline-first | 3~5, 13 | 22 |
| TalkBack·200% 글자·모션 감소 | 20 | 22 |
| 성능·메모리·안정성 | 21 | 22, 24 |
| Google Play AAB | 23 | 24 |

### 4.2 SRS 요구사항 ID 추적

| 요구사항 묶음 | 내용 | 주 구현 Phase | 회귀 검증 |
|---|---|---:|---:|
| FR-001~006 | Welcome, 언어, 관심사, Tutorial, Skip, 설정 | 8, 9, 17 | 20, 22 |
| FR-010~014 | 64장, 세트 크기, 중복 방지, 적층, 전체 이미지 | 4, 5, 10, 11 | 22 |
| FR-020~025 | 좌우 판정, 버튼, Reveal, 답변 변경, Summary | 12~14 | 22 |
| FR-030~034 | 오프라인 음성, 공급자, fallback, autoplay, Favorite | 5, 13, 17 | 22 |
| FR-040~045 | Review, Recent, 실제 통계, 숙련, Reset | 14~17 | 22 |
| FR-050~053 | 번들 콘텐츠, 기록 복원, 화면 복원, 백그라운드 음성 | 3~5, 13, 18 | 21, 22 |
| NFR-001~005 | 시작·전환 성능, prefetch, 저메모리, 메인 스레드 I/O | 11, 18, 21 | 22, 24 |
| NFR-010~013 | 멱등성, 트랜잭션, 손상 자산, Room migration | 3, 12, 18 | 22 |
| NFR-020~025 | 개인정보, 권한, 비밀정보, 분석 동의, Data safety | 17, 19, 23 | 22, 24 |
| NFR-030~037 | 터치 크기, 버튼 대체, 200% 글자, TalkBack, 모션 감소 | 7, 20 | 22, 24 |

위 표의 모든 묶음은 Day 66에 실제 테스트 ID·커밋·화면 증거와 다시 연결한다. 범위 표기 사이에 존재하지 않는 번호를 새 요구사항으로 간주하지 않고, SRS에 실제 정의된 개별 ID만 추적한다.

---

## 5. 테스트 실행 전략

### 5.1 커밋마다

- 순수 Kotlin 도메인 단위 테스트
- DataStore/Mapper 단위 테스트
- formatting, lint, detekt
- forbidden dependency와 secret scan

### 5.2 Pull Request마다

- 전체 JVM 테스트
- Room in-memory와 migration 테스트
- 핵심 Compose UI 테스트
- 콘텐츠 팩 검증
- 변경 화면 screenshot test

### 5.3 Nightly

- API 26 및 최신 API instrumentation
- locale 3종 screenshot matrix
- 비행기 모드·회전·프로세스 재생성 시나리오
- Macrobenchmark와 장시간 반복 입력

### 5.4 Release Candidate마다

- 115개 설계 테스트 전체
- 18개 MVP 수용 기준
- 모든 FR/NFR 추적
- 64장×3 locale 콘텐츠 검증
- 64장 오프라인 음성 검증
- TalkBack·200% 글자·모션 감소 수동 보조 검수
- bundletool 설치와 Play 내부 테스트

---

## 6. 일정 운영 규칙

### 6.1 Phase 완료 판정

Phase는 3일이 지났다고 끝나는 것이 아니라 다음 조건을 만족해야 끝난다.

- Phase 목표의 테스트가 모두 Green이다.
- 새 lint/detekt 경고가 없다.
- 관련 문서와 요구사항 추적표가 갱신됐다.
- 사용자에게 보이는 화면은 HTML과 비교 검수했다.
- 알려진 P0/P1 결함이 없다.

### 6.2 결함 처리

- P0: 데이터 손실, 앱 실행 불가, 보안 유출 — 즉시 현재 Phase 중단
- P1: 핵심 학습·음성·복습 불가, 방향 오기록 — 다음 기능 착수 금지
- P2: 우회 가능한 기능/접근성 문제 — 해당 Phase 또는 안정화 Phase에서 처리
- P3: 경미한 시각 차이 — backlog에 기록하되 HTML 핵심 디자인 불일치는 RC 전 수정

모든 결함은 재현 테스트를 추가한 후 수정한다. 같은 유형이 다시 발생하면 정책 테스트 또는 정적 검사를 강화한다.

### 6.3 일정 변경

- 사용자 요구 추가는 기존 Phase에 몰래 끼우지 않고 man-day와 영향 요구사항을 다시 산정한다.
- 외부 검수 지연은 개발 작업과 구분해 기록한다.
- 하루 이상 밀리면 뒤 기능의 테스트를 줄이지 않고 Release 날짜를 조정한다.
- Phase 22~24는 단순 여유 시간이 아니라 통합 검증·배포 작업이므로 기능 지연을 흡수하는 일반 버퍼로 사용하지 않는다.

---

## 7. 주요 위험과 대응

| 위험 | 영향 | 선행 대응 | 발생 시 대응 |
|---|---|---|---|
| 64장 이미지·음성 권리 불명확 | Play 배포 차단 | Day 10~15 rights manifest | 미승인 자산 교체, 해당 카드 비게시 |
| 일본어·중국어 직역/오역 | 신뢰 저하, 출시 차단 | Day 16~18 문화권 브리프·승인 상태 | locale 미노출, 검수 후 활성화 |
| HTML 내장 자산 ID 불일치 | 음성·이미지 누락 | build-time content verifier | Release build 실패 처리 |
| 스와이프 방향 회귀 | 학습 기록 반전 | 도메인 상수와 TC-ANS 고정 | P1 처리, 배포 중단 |
| 빠른 입력 중복 | 통계 오염 | unique key·멱등 명령·mutex | transaction 회귀 테스트 추가 |
| 큰 이미지로 OOM | 세션 중단 | downsample·2장 prefetch 제한 | placeholder, cache 해제, 계측 |
| 프로세스 종료 데이터 손실 | 사용자 신뢰 저하 | Room 즉시 저장·SavedStateHandle | 복원 E2E 추가, P0/P1 처리 |
| TTS 키 앱 포함 | 보안 사고 | 오프라인 파일만 패키징·secret scan | 키 폐기·재발급, 빌드 회수 |
| 1인 개발 병목 | 일정 지연 | Phase Gate·자동화·범위 고정 | 출시일 조정, 테스트 축소 금지 |

---

## 8. 최종 완료 정의

72 man-day 종료 시 다음이 모두 증명되어야 구현 완료다.

1. HTML 프로토타입의 14개 화면·다이얼로그와 모든 주요 전환이 Android에서 동작한다.
2. 64장과 카테고리 20/20/17/6/1이 정확하다.
3. 이미지 전체 표시, 카드 뒤 2장 적층, 왼쪽 Know·오른쪽 Not yet 규칙이 유지된다.
4. Typecast/Gemini 선택과 오프라인 fallback이 64장 전체에서 동작한다.
5. 영어·한국어·일본어·중국어 64장 설명이 검수를 통과한다.
6. Review, Progress, Settings의 값이 실제 Room/DataStore 데이터다.
7. 앱 재실행·회전·프로세스 재생성·비행기 모드에서 기록이 안전하다.
8. 구현설계서의 115개 테스트와 SRS의 18개 수용 기준이 통과한다.
9. TalkBack과 버튼만으로 전체 학습을 완료할 수 있다.
10. P0/P1 결함, 금지 권한, API 키, 미추적 Must 요구사항이 모두 0건이다.
11. signed Release AAB가 Play 내부 테스트에서 설치·실행된다.
12. 새 언어·카드·음성·DB 버전을 추가하는 절차가 문서화돼 있다.
