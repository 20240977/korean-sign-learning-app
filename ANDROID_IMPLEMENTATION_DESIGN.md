# Feeling Android 구현 설계서

| 항목 | 값 |
|---|---|
| 문서 버전 | 1.0 Android Implementation Baseline |
| 작성일 | 2026-10-21 |
| 제품 | Feeling 한국 간판 읽기 앱 |
| 플랫폼 | Android Native |
| 언어 | Kotlin |
| UI | Jetpack Compose |
| 기준 문서 | `PRD_SRS_한국_간판_읽기_앱.md` |
| 화면 기준 | `korean-sign-learning-prototype.html` |
| 핵심 원칙 | 경량 헥사고날, 의존성 주입, TDD, Offline-first, 문화권 현지화 |
| 상태 | 구현 착수 기준선 |

---

## 0. 목적과 적용 규칙

이 문서는 HTML 프로토타입의 화면·상호작용과 PRD/SRS의 기능·품질 요구사항을 Kotlin Android 네이티브 앱으로 구현하기 위한 기술 설계 기준이다. 개발자, 디자이너, 콘텐츠 담당자, 번역 담당자, QA가 같은 경계를 사용하도록 클래스 책임, 의존성 방향, 데이터 구조, 상태 전이, 테스트 케이스와 출시 기준을 정의한다.

### 0.1 산출물 우선순위

충돌 시 다음 순서를 적용한다.

1. `PRD_SRS_한국_간판_읽기_앱.md`의 명시적 기능·데이터·품질 규칙
2. 본 구현 설계서의 아키텍처·클래스 책임·테스트 규칙
3. `korean-sign-learning-prototype.html`의 시각적 위계와 상호작용
4. 후속 디자인 산출물

HTML의 고정 통계와 브라우저 전용 코드는 제품 로직으로 복제하지 않는다. 실제 앱은 Room과 DataStore의 실제 데이터를 표시한다.

### 0.2 품질 목표의 의미

소프트웨어에서 모든 미래 버그가 절대 발생하지 않는다고 보장할 수는 없다. 이 설계가 요구하는 출시 품질은 다음과 같다.

- 알려진 P0·P1 결함 0건
- 핵심 도메인 규칙 분기 테스트 100%
- 자동화된 회귀 테스트와 콘텐츠 검증 통과
- 프로세스 종료, 오프라인, 손상 자산, 중복 입력을 포함한 실패 경로 검증
- 구조 규칙 위반 시 CI 실패
- 운영 중 결함을 재현 테스트로 먼저 고정한 뒤 수정

### 0.3 구현 시 절대 규칙

- Composable에 학습·숙련·복습·음성 fallback 규칙을 작성하지 않는다.
- ViewModel에 SQL, Room Entity, 파일 경로 또는 Android Media API를 노출하지 않는다.
- Room DAO에 제품 정책을 넣지 않는다.
- 도메인 계층은 Android SDK, Compose, Room, Hilt에 의존하지 않는다.
- 외부 서비스나 저장소는 포트를 통해서만 호출한다.
- 전역 Service Locator와 수동 싱글턴을 금지한다.
- 새 기능은 실패하는 테스트를 먼저 작성한 뒤 구현한다.
- API 키는 앱 코드, 리소스, BuildConfig, APK/AAB에 절대 포함하지 않는다.

---

## 1. 확정 구현 범위

### 1.1 제품 기준

- 카드 64장: 교통 20, 음식 20, 관광 17, 생활 6, 안전 1
- 앱 시작 화면: Welcome
- 기본 안내 언어: 영어
- 현재 지원 언어: 영어, 한국어, 일본어, 중국어 간체
- 기본 세트: 5장
- 선택 세트: 5, 10, 20장
- 카드 뒤에 다음 카드 최대 2장 적층
- 왼쪽 스와이프와 왼쪽 버튼: `I KNOW`
- 오른쪽 스와이프와 오른쪽 버튼: `NOT YET`
- 이미지: 원본 비율 유지, 전체 표시, 크롭 금지
- Typecast/Gemini/레거시 오프라인 음성 fallback
- 회원가입과 서버 동기화 없음

### 1.2 구현 외 범위

- OCR, 카메라, 위치 기반 기능
- 사용자 업로드와 소셜 기능
- 결제, 광고, 구독
- 런타임 외부 TTS 호출
- 운영자 CMS
- 다중 기기 동기화

---

## 2. 아키텍처 원칙

### 2.1 경량 헥사고날

도메인을 중심에 두고 UI, DB, 파일, 오디오, 분석을 교체 가능한 어댑터로 취급한다. 기능별 Gradle 모듈을 과도하게 늘리지 않고 4개 모듈로 시작한다.

```text
┌───────────────────────────────────────────────────────────┐
│ :app                                                      │
│ Android Application, Hilt Composition Root, Navigation    │
└──────────────────────┬──────────────────┬─────────────────┘
                       │                  │
┌──────────────────────▼──────┐  ┌────────▼─────────────────┐
│ :core:ui                    │  │ :core:data               │
│ Compose, ViewModel, UIState │  │ Room, DataStore, Media3  │
│ Inbound adapters           │  │ Outbound adapters        │
└──────────────────────┬──────┘  └────────┬─────────────────┘
                       │                  │ implements ports
                       └────────┬─────────┘
┌───────────────────────────────▼───────────────────────────┐
│ :core:domain                                               │
│ Pure Kotlin models, policies, use cases, inbound/outbound  │
│ ports. No Android/framework dependency.                    │
└────────────────────────────────────────────────────────────┘
```

### 2.2 모듈 의존성

```text
:app         → :core:ui, :core:data, :core:domain
:core:ui     → :core:domain
:core:data   → :core:domain
:core:domain → Kotlin standard library only
```

금지 의존성:

```text
:core:domain ✕→ Android / Room / Compose / Hilt / Media3
:core:ui     ✕→ :core:data
:core:data   ✕→ :core:ui
```

### 2.3 모듈 내부 패키지

```text
app/
  FeelingApplication.kt
  MainActivity.kt
  navigation/
  di/

core/domain/
  model/
  policy/
  port/in/
  port/out/
  usecase/
  error/

core/data/
  content/
  database/
  datastore/
  media/
  analytics/
  clock/
  mapper/
  di/

core/ui/
  designsystem/
  common/
  onboarding/
  learn/
  review/
  progress/
  settings/
```

기능별 패키지는 서로 직접 호출하지 않는다. 공유 동작은 도메인 UseCase 또는 공통 UI 컴포넌트를 통한다.

### 2.4 변경에 강한 경계

| 변경 | 영향 범위 |
|---|---|
| Room을 다른 DB로 교체 | `:core:data` 어댑터와 DI만 변경 |
| Media3 재생기 교체 | `PronunciationPlayerPort` 구현만 변경 |
| 새 언어 추가 | 리소스·콘텐츠 번역·검증 데이터 추가, 도메인 변경 없음 |
| 새 TTS 공급자 추가 | `VoiceProvider` 값과 오디오 매니페스트·Resolver 정책 테스트 추가 |
| 카드 추천 방식 변경 | `SessionSelectionPolicy` 구현 교체 |
| Compose 화면 리디자인 | `:core:ui`만 변경, 도메인 테스트 유지 |
| 분석 SDK 변경 | `AnalyticsPort` 어댑터만 변경 |

---

## 3. 기술 스택과 빌드

### 3.1 기술 선택

| 영역 | 결정 |
|---|---|
| 언어 | Kotlin, 명시적 null 안전성 |
| UI | Jetpack Compose + Material 3 기반 커스텀 테마 |
| 상태 | ViewModel + StateFlow + 불변 UIState |
| 내비게이션 | Navigation Compose, 타입 안전 Route |
| 비동기 | Coroutines + Flow |
| DB | Room, schema export와 migration test 필수 |
| 설정 | Preferences DataStore |
| DI | Hilt, constructor injection 우선 |
| 이미지 | Coil, 로컬 asset/file 전용 ImageLoader 구성 |
| 오디오 | Media3 기반 단일 플레이어 어댑터 |
| 직렬화 | Kotlinx Serialization |
| 날짜 | `java.time`, `ClockPort`로 주입 |
| 테스트 | JUnit, kotlinx-coroutines-test, Turbine, Compose UI Test, UI Automator, Roborazzi |
| 정적 분석 | Android Lint, Detekt, ktlint |
| 커버리지 | Kover |

라이브러리 버전은 구현 착수 시점의 안정 버전을 Version Catalog에 고정한다. 동적 버전과 `+` 버전을 금지한다.

### 3.2 SDK와 빌드 타입

- minSdk: 26
- compileSdk/targetSdk: 구현·출시 시점 Google Play 요구 최신 안정 버전
- Java/Kotlin toolchain: 프로젝트에서 하나의 버전으로 고정
- 빌드 타입:
  - `debug`: 디버그 메뉴, 테스트 콘텐츠, 엄격한 로그
  - `qa`: release와 동일 최적화 정책, 테스트 분석 어댑터
  - `release`: 난독화·리소스 축소, 비밀정보 검사
- 제품 flavor는 MVP에서 만들지 않는다. 필요가 확인될 때만 추가한다.

### 3.3 applicationId

Play Console에 등록할 최종 applicationId는 변경 비용이 매우 크므로 프로젝트 생성 전에 사용자가 확정해야 한다. 확정 전 문서와 예시는 `com.feelingkorea.app`을 임시 namespace로 사용한다. Play 등록 전 반드시 중복 여부와 소유권을 확인한다.

---

## 4. 도메인 모델

### 4.1 값 객체와 열거형

```kotlin
@JvmInline value class CardId(val value: String)
@JvmInline value class SessionId(val value: String)
@JvmInline value class LocaleTag(val value: String)

enum class RecallAnswer { I_KNOW, NOT_YET }
enum class AnswerInput { SWIPE, BUTTON, ACCESSIBILITY }
enum class VoiceProvider { TYPECAST, GEMINI, LEGACY }
enum class CategoryId { TRANSPORT, FOOD, STAY, DAILY, SAFETY }
enum class SessionStatus { ACTIVE, COMPLETED, ABANDONED }
```

생성 시 값 객체가 검증한다.

- `CardId`: 소문자 kebab-case
- `LocaleTag`: 지원 매니페스트의 BCP 47 태그
- 세트 크기: 5, 10, 20 중 하나
- 카드 순번: 0 이상, 카드 수 미만

### 4.2 핵심 모델

```kotlin
data class LearningCard(
    val id: CardId,
    val korean: String,
    val romanization: String,
    val categoryId: CategoryId,
    val sortOrder: Int,
    val image: ImageAsset,
    val translations: Map<LocaleTag, LocalizedCardCopy>,
    val audio: List<AudioAsset>,
    val contentVersion: Int,
)

data class LocalizedCardCopy(
    val meaning: String,
    val explanation: String,
    val reviewStatus: LocalizationReviewStatus,
)

data class CardProgress(
    val cardId: CardId,
    val lastAnswer: RecallAnswer?,
    val seenCount: Int,
    val knownCompletedSessionIds: Set<SessionId>,
    val mastered: Boolean,
    val favorite: Boolean,
    val lastSeenAt: Instant?,
)

data class StudySession(
    val id: SessionId,
    val cardIds: List<CardId>,
    val currentIndex: Int,
    val status: SessionStatus,
    val startedAt: Instant,
    val completedAt: Instant?,
)
```

### 4.3 불변식

- 세션 카드 ID는 유일하다.
- 세션 카드 수는 1~20이다.
- 현재 인덱스는 활성 세션 카드 범위 안에 있다.
- `(sessionId, cardId)`에는 최종 답변 한 개만 존재한다.
- `mastered = true`는 서로 다른 완료 세션 2개 이상에서 `I_KNOW`이고 마지막 답변이 `NOT_YET`이 아닐 때만 가능하다.
- 즐겨찾기는 판정과 독립적이다.
- 게시 카드에는 이미지, 영어·한국어·일본어·중국어 현지화, 최소 1개 유효 음성이 있어야 한다.

---

## 5. 포트 설계

### 5.1 Inbound Ports / Use Cases

UI가 호출하는 공개 애플리케이션 경계다.

```kotlin
fun interface StartSessionUseCase {
    suspend operator fun invoke(command: StartSessionCommand): Result<StudySession>
}

fun interface AnswerCardUseCase {
    suspend operator fun invoke(command: AnswerCardCommand): Result<AnswerResult>
}

fun interface ObserveReviewCardsUseCase {
    operator fun invoke(filter: ReviewFilter): Flow<List<ReviewCard>>
}
```

필수 UseCase:

- `ObserveCatalogUseCase`
- `SelectLocaleUseCase`
- `UpdateInterestsUseCase`
- `StartSessionUseCase`
- `ObserveActiveSessionUseCase`
- `AnswerCardUseCase`
- `ChangeAnswerUseCase`
- `AdvanceSessionUseCase`
- `LeaveSessionUseCase`
- `CompleteSessionUseCase`
- `ToggleFavoriteUseCase`
- `ObserveReviewCardsUseCase`
- `ObserveProgressUseCase`
- `SelectVoiceProviderUseCase`
- `PlayPronunciationUseCase`
- `StopPronunciationUseCase`
- `ResetLearningDataUseCase`

### 5.2 Outbound Ports

```kotlin
interface CardCatalogPort {
    fun observePublishedCards(): Flow<List<LearningCard>>
    suspend fun getCard(id: CardId): LearningCard?
}

interface LearningProgressPort {
    fun observeProgress(): Flow<List<CardProgress>>
    suspend fun recordAnswer(command: PersistAnswerCommand): PersistAnswerResult
    suspend fun setFavorite(cardId: CardId, favorite: Boolean)
    suspend fun reset()
}

interface SessionPort {
    fun observeActive(): Flow<StudySession?>
    suspend fun create(session: StudySession)
    suspend fun update(session: StudySession)
    suspend fun complete(id: SessionId, completedAt: Instant)
}

interface UserSettingsPort {
    val settings: Flow<UserSettings>
    suspend fun update(transform: (UserSettings) -> UserSettings)
    suspend fun reset()
}

interface PronunciationPlayerPort {
    val state: StateFlow<AudioPlaybackState>
    suspend fun play(asset: AudioAsset): Result<Unit>
    suspend fun stop()
}

interface AnalyticsPort {
    suspend fun track(event: AnalyticsEvent)
}

interface ClockPort { fun now(): Instant }
interface IdGeneratorPort { fun newSessionId(): SessionId }
interface HapticPort { suspend fun accepted(answer: RecallAnswer) }
```

### 5.3 포트의 설계 규칙

- 포트는 Android 타입을 노출하지 않는다.
- `Context`, `Uri`, `Drawable`, `MediaItem`, Room Entity를 인자로 사용하지 않는다.
- 실패는 도메인 오류로 변환한다.
- 읽기 스트림은 `Flow`, 단발 변경은 `suspend` 함수로 표현한다.
- 트랜잭션이 필요한 동작은 DAO 여러 개를 UI에서 조합하지 않고 어댑터의 한 메서드로 제공한다.

---

## 6. 정책과 UseCase 설계

### 6.1 SessionSelectionPolicy

입력:

- 게시 카드 목록
- 관심 카테고리
- 선택 카테고리 또는 전체
- 요청 세트 크기
- 콘텐츠 sortOrder

출력:

- 중복 없는 `List<CardId>`

규칙:

1. 선택 카테고리가 있으면 해당 카테고리만 사용한다.
2. 첫 세션이고 관심사가 있으면 관심 카테고리 합집합을 사용한다.
3. 나머지는 전체 게시 카드를 사용한다.
4. `sortOrder`, 그다음 `cardId`로 안정 정렬한다.
5. `min(requestedSize, availableCount)`만 반환한다.
6. 가용 카드가 0개면 `NoCardsAvailable` 오류를 반환한다.

### 6.2 AnswerPolicy

`AnswerCardUseCase`는 다음 데이터 변경을 하나의 Room 트랜잭션으로 처리한다.

1. 활성 세션과 현재 카드 확인
2. 이미 다음 카드로 넘어간 요청인지 검사
3. `(sessionId, cardId)` upsert
4. CardProgress의 마지막 답변·횟수·최근 시각 갱신
5. Recent 순서 갱신
6. `AnswerResult` 반환

트랜잭션 커밋 후 진동과 분석 이벤트를 실행한다. 진동 또는 분석 기록 실패는 이미 저장된 학습 답변을 되돌리지 않는다. 분석 이벤트의 전달 보장이 필요해지는 시점에는 별도 Outbox 테이블을 ADR로 도입한다.

동일 명령이 중복 도착해도 `seenCount`가 두 번 증가하지 않아야 한다.

### 6.3 MasteryPolicy

```text
lastAnswer == NOT_YET → mastered = false
lastAnswer == I_KNOW && distinctCompletedKnownSessions >= 2 → mastered = true
otherwise → mastered = false
```

현재 활성 세션의 답변은 세션 완료 전까지 `knownCompletedSessionIds`에 포함하지 않는다.

### 6.4 RecentPolicy

- 가장 최근에 공개된 카드가 첫 번째
- 동일 카드 재학습 시 기존 위치 제거 후 앞으로 이동
- 최대 100개
- 삭제된 콘텐츠 ID는 조회 결과에서 제외하되 기록 삭제는 콘텐츠 마이그레이션 정책에 따른다.

### 6.5 AudioSourceResolutionPolicy

```kotlin
fun resolve(
    preferred: VoiceProvider,
    assets: List<AudioAsset>,
): AudioAsset?
```

우선순위:

| 사용자 선택 | 순서 |
|---|---|
| TYPECAST | TYPECAST → GEMINI → LEGACY |
| GEMINI | GEMINI → TYPECAST → LEGACY |
| LEGACY | LEGACY → TYPECAST → GEMINI |

후보 파일이 존재하고, 지원 MIME이며, 무결성 검사에 통과한 경우만 반환한다.

### 6.6 LocaleResolutionPolicy

```text
정확한 BCP 47 태그 → 같은 언어 기본 태그 → 영어 → MissingTranslation
```

출시 빌드는 광고한 지원 언어에서 영어 fallback이 발생하면 콘텐츠 검증을 실패시킨다. fallback은 개발·손상 복구용이지 번역 미완성을 숨기는 수단이 아니다.

---

## 7. 의존성 주입 설계

### 7.1 원칙

- 객체는 필요한 의존성을 생성자에서 받는다.
- 도메인 객체는 Hilt annotation 없이 순수 Kotlin으로 유지한다.
- Hilt 모듈은 `:app`과 `:core:data`에만 둔다.
- 인터페이스와 구현 바인딩은 Composition Root에서 수행한다.
- 테스트는 Hilt 없이 가짜 포트를 직접 주입할 수 있어야 한다.
- 앱 전역 수명이 필요한 DB, DataStore, AudioPlayer만 Singleton scope를 사용한다.

### 7.2 Hilt 구성

```kotlin
@Module
@InstallIn(SingletonComponent::class)
abstract class PortBindingModule {
    @Binds abstract fun bindCardCatalog(
        adapter: RoomCardCatalogAdapter,
    ): CardCatalogPort

    @Binds abstract fun bindProgress(
        adapter: RoomLearningProgressAdapter,
    ): LearningProgressPort

    @Binds abstract fun bindPlayer(
        adapter: Media3PronunciationPlayerAdapter,
    ): PronunciationPlayerPort
}
```

도메인 UseCase 생성은 `@Provides`에서 명시적으로 조립한다.

```kotlin
@Provides
fun provideAnswerCardUseCase(
    progress: LearningProgressPort,
    sessions: SessionPort,
    settings: UserSettingsPort,
    clock: ClockPort,
    analytics: AnalyticsPort,
    haptic: HapticPort,
): AnswerCardUseCase = AnswerCardService(
    progress, sessions, settings, clock, analytics, haptic,
)
```

### 7.3 금지 패턴

- `object Repository`
- `lateinit var globalContext`
- Composable 내부에서 DB 또는 DataStore 생성
- ViewModel이 DAO를 직접 주입받음
- UseCase가 `Context`를 주입받음
- 테스트에서 전역 DI 컨테이너를 필수로 사용

---

## 8. 데이터 계층 설계

### 8.1 단일 진실 공급원

- 콘텐츠와 사용자 진행 조회의 런타임 Source of Truth는 Room이다.
- 번들 JSON과 자산 매니페스트는 초기 seed 입력이다.
- 사용자 설정은 DataStore가 Source of Truth다.
- 재생 중 상태는 AudioPlayer adapter의 StateFlow가 Source of Truth다.

### 8.2 Room 테이블

#### `content_card`

| 열 | 타입/제약 |
|---|---|
| `id` | TEXT PK, kebab-case |
| `korean` | TEXT NOT NULL |
| `romanization` | TEXT NOT NULL |
| `category_id` | TEXT NOT NULL |
| `sort_order` | INTEGER NOT NULL |
| `image_asset` | TEXT NOT NULL |
| `content_version` | INTEGER NOT NULL |
| `published` | INTEGER NOT NULL |

#### `card_translation`

PK: `(card_id, locale_tag)`

| 열 | 설명 |
|---|---|
| `card_id` | FK content_card |
| `locale_tag` | BCP 47 |
| `meaning` | 현지화 의미 |
| `explanation` | 문화권 맞춤 설명 |
| `review_status` | DRAFT, NATIVE_REVIEWED, APPROVED |

#### `audio_asset`

PK: `(card_id, provider)`

| 열 | 설명 |
|---|---|
| `card_id` | FK |
| `provider` | TYPECAST/GEMINI/LEGACY |
| `asset_path` | 앱 전용 상대 경로 |
| `mime_type` | MIME |
| `duration_ms` | 길이 |
| `sha256` | 해시 |

#### `card_progress`

| 열 | 설명 |
|---|---|
| `card_id` | PK |
| `last_answer` | nullable |
| `seen_count` | 0 이상 |
| `mastered` | Boolean |
| `favorite` | Boolean |
| `last_seen_at` | nullable epoch millis |
| `favorited_at` | nullable epoch millis |

#### `study_session`

| 열 | 설명 |
|---|---|
| `id` | PK |
| `card_ids_json` | 순서 보존 |
| `current_index` | 현재 카드 |
| `status` | ACTIVE/COMPLETED/ABANDONED |
| `started_at` | 시각 |
| `completed_at` | nullable |

#### `session_answer`

PK: `(session_id, card_id)`

| 열 | 설명 |
|---|---|
| `answer` | I_KNOW/NOT_YET |
| `input_method` | SWIPE/BUTTON/ACCESSIBILITY |
| `response_ms` | 0 이상 |
| `answered_at` | 시각 |

#### `recent_card`

| 열 | 설명 |
|---|---|
| `card_id` | PK |
| `sequence` | 단조 증가 순번 |

### 8.3 트랜잭션

다음 작업은 `RoomDatabase.withTransaction`으로 묶는다.

- 답변 upsert + CardProgress + Recent 갱신
- 세션 완료 + 완료 세션 숙련 집계 + 세션 상태 갱신
- 콘텐츠 seed 교체
- 학습 데이터 초기화

### 8.4 마이그레이션

- Room schema JSON을 Git에 저장한다.
- destructive migration을 릴리스에서 금지한다.
- 각 DB 버전 간 MigrationTest를 작성한다.
- 콘텐츠 seed 버전과 사용자 DB 스키마 버전을 분리한다.
- 콘텐츠 업데이트가 실패하면 기존 게시 콘텐츠를 유지한다.

### 8.5 DataStore 키

```text
locale_tag = "en"
interest_ids = string set
set_size = 5
haptic_enabled = true
autoplay_enabled = false
voice_provider = "TYPECAST"
analytics_enabled = false
content_seed_version = 0
```

알 수 없는 enum 값은 안전한 기본값으로 복구하고 telemetry 대신 로컬 진단 로그만 남긴다.

---

## 9. 콘텐츠 패키지와 검증

### 9.1 디렉터리

```text
app/src/main/assets/content/
  manifest.json
  cards.json
  images/{card-id}.webp
  audio/typecast/{card-id}.mp3
  audio/gemini/{card-id}.wav
  audio/legacy/{card-id}.mp3
```

### 9.2 `manifest.json`

```json
{
  "schemaVersion": 1,
  "contentVersion": 1,
  "cardCount": 64,
  "supportedLocales": ["en", "ja", "zh-CN"],
  "generatedAt": "2026-10-21T00:00:00Z",
  "cardsSha256": "..."
}
```

### 9.3 빌드 검증 태스크

`verifyContentPack` Gradle task가 빌드 전에 다음을 검사한다.

- 카드 64개 및 카테고리 수 20/20/17/6/1
- ID 유일성과 kebab-case
- 모든 이미지 존재·디코딩·최소 해상도
- 모든 광고 언어의 번역 존재와 APPROVED 상태
- 모든 카드에 최소 1개 오디오
- 오디오 ID와 파일명 일치
- MP3/WAV 헤더, 0바이트, 최대 길이, MIME
- SHA-256 일치
- 한국어·로마자·의미·설명 공백 금지
- 이미지 권리 검수 상태

실패 시 debug를 포함한 모든 빌드를 기본적으로 실패시킨다. 콘텐츠 작업 중 명시적 개발 플래그로만 누락 검사를 완화하며 CI에서는 완화할 수 없다.

---

## 10. 다국어와 문화권 현지화 설계

### 10.1 목표

지원 언어 사용자가 “번역된 문장”이 아니라 자신의 문화권에서 자연스럽고 즉시 이해되는 여행 안내를 읽게 한다. 한국어 원문은 학습 대상이므로 변경하지 않지만 의미와 설명은 언어별로 새로 작성한다.

### 10.2 기술 구조

- UI 공통 문구: Android string resources
- 카드 의미·설명: 콘텐츠 JSON의 locale map
- locale 식별: BCP 47
- `LocaleTag`는 도메인 값 객체로 전달
- 언어별 카드 수와 승인 상태를 빌드 시 검증
- 언어 목록은 `SupportedLocaleRegistry` 어댑터에서 매니페스트 기반으로 제공
- 새 언어 추가 시 `when(locale)` 도메인 분기 추가 금지

### 10.3 문화권 현지화 원칙

- 단어 대 단어 직역을 금지한다.
- 여행자가 실제 상황에서 취할 행동을 기준으로 설명한다.
- 해당 문화권에 익숙하지 않은 한국 고유 개념은 짧은 정의와 사용 상황을 함께 쓴다.
- 유머, 존칭, 경고 강도, 음식 표현, 교통 용어는 대상 문화권의 자연스러운 관습에 맞춘다.
- 로마자만으로 의미를 설명하지 않는다.
- 음식의 낯선 재료는 숨기지 않되 불필요하게 혐오감을 유발하는 표현도 피한다.
- 원문의 법적·안전 의미를 약화하거나 과장하지 않는다.
- 문자열 이어붙이기를 금지하고 언어별 완전한 문장 템플릿을 사용한다.
- 복수형, 날짜, 시간, 숫자는 Android locale API를 사용한다.

### 10.4 언어별 작성 브리프

#### 영어

- 국제 여행자가 이해하는 간결한 plain English 사용
- 한국 고유 음식은 익숙한 범주와 핵심 재료를 함께 설명
- 미국식/영국식 지역 표현보다 국제적으로 중립적인 용어 우선

#### 일본어

- 여행 안내 앱에서 자연스러운 일본어 어순과 정중체 사용
- 한국 고유 음식명은 가타카나 음역만 하지 말고 조리 방식·핵심 재료 병기
- 일본 교통 체계와 다르게 오해할 수 있는 용어는 한국에서의 사용 맥락 설명

#### 중국어 간체

- 중국 본토 여행자가 자연스럽게 이해하는 간체 용어와 여행 표현 사용
- 한자 모양이 같아도 의미가 다른 단어는 한국에서의 실제 의미를 분명히 설명
- 음식명은 음역보다 메뉴의 성격과 조리법을 우선 설명

위 항목은 번역문을 자동 생성하기 위한 규칙이 아니라 원어민 편집자의 품질 기준이다.

### 10.5 현지화 워크플로

```text
영문 기준 의미·한국 현지 맥락 작성
  → 대상 언어 전문 번역가의 transcreation
  → 한국 문화 검수
  → 해당 언어 원어민 여행자 관점 검수
  → 앱 화면 길이·접근성 검수
  → APPROVED 상태
```

각 번역에는 다음 메타데이터를 둔다.

```text
localeTag
translatorId 또는 공급자 기록
culturalReviewerId
nativeReviewerId
reviewedAt
sourceContentVersion
status
notes
```

개인 식별자를 앱에 포함하지 않고 제작 시스템 기록에만 보관한다.

### 10.6 새 언어 추가 절차

1. BCP 47 태그 확정
2. UI string resource 전체 작성
3. 64장 카드 meaning/explanation transcreation
4. 용어집과 금칙 표현 작성
5. 원어민 문화 검수
6. 길이·줄바꿈·TalkBack 검수
7. 번역 완전성 테스트 통과
8. 매니페스트 `supportedLocales`에 추가
9. 언어 선택 화면 노출

1~7이 완료되기 전에는 언어 선택 화면에 노출하지 않는다.

### 10.7 현지화 자동 테스트

- 지원 locale마다 UI 필수 key 100% 존재
- 카드 64장마다 meaning/explanation 존재
- placeholder 이름과 수 일치
- 앞뒤 공백과 빈 문자열 금지
- 최대 길이 경고
- bidi 제어 문자 검사
- 번역 상태 APPROVED 확인
- pseudo-locale로 확장 길이와 레이아웃 검사
- 스크린샷 회귀 테스트를 locale별 실행

---

## 11. UI 아키텍처

### 11.1 단방향 데이터 흐름

```text
User action
  → UiIntent
  → ViewModel
  → UseCase
  → Port
  → StateFlow/domain result
  → immutable UiState
  → Stateless Composable
```

Composable은 상태를 렌더링하고 `UiIntent`만 전달한다.

```kotlin
@Composable
fun StudyRoute(viewModel: StudyViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    StudyScreen(state = state, onIntent = viewModel::onIntent)
}

@Composable
fun StudyScreen(
    state: StudyUiState,
    onIntent: (StudyIntent) -> Unit,
) { /* rendering only */ }
```

### 11.2 UIState 규칙

- `data class` 또는 sealed interface의 불변 구조
- 로딩, 콘텐츠, 빈 상태, 오류를 명시적으로 표현
- 일회성 이벤트를 Boolean field로 저장하지 않는다.
- 내비게이션·Snackbar는 Channel/SharedFlow의 수명과 재수집 정책을 명확히 한다.
- 화면 회전 시 중복 음성·중복 내비게이션이 발생하지 않아야 한다.

### 11.3 공통 화면 상태

```kotlin
sealed interface Loadable<out T> {
    data object Loading : Loadable<Nothing>
    data class Content<T>(val value: T) : Loadable<T>
    data class Empty(val reason: EmptyReason) : Loadable<Nothing>
    data class Error(val message: UserMessage, val retryable: Boolean) : Loadable<Nothing>
}
```

### 11.4 내비게이션 Route

```text
welcome
interests
tutorial
practice-result/{cardId}/{answer}
learn
category/{categoryId}
study/{sessionId}
reveal/{sessionId}/{cardId}
summary/{sessionId}
review?filter={filter}
progress
settings
```

객체 전체를 route argument로 전달하지 않고 ID만 전달한다.

---

## 12. 화면별 구현 매핑

| 화면 | ViewModel | 주요 UseCase | 주요 UIState |
|---|---|---|---|
| Welcome | WelcomeViewModel | SelectLocale | locale, menuOpen |
| Interests | InterestsViewModel | ObserveCatalog, UpdateInterests | categories, selected |
| Tutorial | TutorialViewModel | ObserveCatalog, Answer tutorial | card, drag state |
| Practice result | PracticeResultViewModel | PlayPronunciation | card copy, playback |
| Learn | LearnViewModel | ObserveCatalog, ObserveProgress, StartSession | daily set, category progress, review due |
| Category sheet | CategoryViewModel | ObserveCatalog, StartSession | available count, set size |
| Study | StudyViewModel | ObserveActiveSession, AnswerCard | current card, two previews, progress |
| Reveal | RevealViewModel | ChangeAnswer, ToggleFavorite, PlayPronunciation | localized card, answer, audio |
| Summary | SummaryViewModel | CompleteSession, ObserveProgress | counts, duration, mastery change |
| Review | ReviewViewModel | ObserveReviewCards, StartSession | filter, list, empty state |
| Progress | ProgressViewModel | ObserveProgress | week, streak, mastery, categories |
| Settings | SettingsViewModel | settings use cases, ResetData | voice availability, toggles |

드래그 중의 픽셀 offset은 UI 임시 상태다. 판정 결과만 UseCase로 전달한다.

---

## 13. 카드 제스처와 애니메이션

### 13.1 제스처 판정

- `pointerInput` 또는 anchored draggable 기반 구현
- 임계 거리: 카드 폭의 36%
- 접근성 버튼과 일관된 방향
- 왼쪽 음수 offset: `I_KNOW`
- 오른쪽 양수 offset: `NOT_YET`
- 임계값 미만: spring으로 원위치
- 확정 후 입력 잠금
- 다중 포인터는 첫 포인터만 처리

### 13.2 카드 적층

- 현재 카드 z-index 2
- 첫 미리보기 z-index 1, translateY 9dp, scale 0.97
- 두 번째 미리보기 z-index 0, translateY 18dp, scale 0.94
- 미리보기 이미지는 `ContentScale.Fit`
- 미리보기는 semantics에서 제거
- 마지막 카드에서는 없는 미리보기 공간을 억지로 채우지 않는다.

### 13.3 모션 감소

시스템 animator duration scale이 0이거나 접근성 모션 감소 정책이 활성화되면 회전·큰 이동 없이 100ms 이하 페이드로 전환한다.

---

## 14. 오디오 설계

### 14.1 상태

```kotlin
sealed interface AudioPlaybackState {
    data object Idle : AudioPlaybackState
    data class Loading(val cardId: CardId) : AudioPlaybackState
    data class Playing(val cardId: CardId, val provider: VoiceProvider) : AudioPlaybackState
    data class Paused(val cardId: CardId, val provider: VoiceProvider) : AudioPlaybackState
    data class Error(val cardId: CardId, val reason: AudioError) : AudioPlaybackState
}
```

### 14.2 플레이어 수명

- 앱 프로세스에 플레이어 1개
- 화면/카드 전환 시 현재 재생 중지
- 앱 백그라운드 시 중지
- AudioFocus를 요청하고 손실 시 중지
- 이어폰 분리 시 중지
- 재생 오류는 UIState에 반영하고 세션 진행을 막지 않는다.

### 14.3 자동 재생 경쟁 조건

- Reveal 진입마다 증가하는 `playbackRequestId`를 사용한다.
- 화면을 빠르게 벗어나면 이전 요청을 cancel한다.
- TalkBack 활성 시 화면 안내 완료 뒤 재생하거나 자동 재생을 생략한다.
- 회전 재생성으로 같은 카드가 다시 재생되지 않도록 SavedState에 `autoPlayedCardId`를 기록한다.

---

## 15. 진행률 계산

### 15.1 실제 지표

- `seen`: `seenCount > 0`인 카드 수
- `mastered`: MasteryPolicy가 true인 카드 수
- `notYet`: `lastAnswer == NOT_YET`
- 카테고리 진행률: `mastered / published category cards * 100`
- 오늘 학습 수: 현지 날짜의 고유 판정 카드 수
- 주간 학습 수: 최근 7개 현지 날짜별 판정 수
- streak: 오늘 또는 어제부터 역방향으로 연속된 학습일 수
- 세션 시간: `completedAt - startedAt`, 비정상적으로 긴 백그라운드 시간은 제외 정책 적용

### 15.2 시간대

- `ClockPort`는 Instant를 제공한다.
- 일자 경계는 현재 기기 ZoneId로 계산한다.
- 시간대 변경 후 과거 원본 Instant는 수정하지 않고 표시 집계만 새 ZoneId로 계산한다.
- 테스트에서는 FakeClock과 고정 ZoneId를 사용한다.

---

## 16. 개인정보·보안·관측성

### 16.1 개인정보

- 계정 없음
- 이름, 이메일, 광고 ID, 정밀 위치 수집 없음
- 카메라·마이크·위치·연락처 권한 없음
- 분석 기본 Off
- Reset 시 Room 사용자 테이블과 DataStore 설정 삭제
- 번들 콘텐츠는 유지

### 16.2 비밀정보

- Typecast/Gemini 키는 제작 도구 환경에서만 사용
- Git secret scanning
- release AAB를 unzip해 키 패턴 검색
- 생성 음원만 앱에 포함
- 오류 로그에 파일의 절대 경로와 환경 변수 값 출력 금지

### 16.3 로그

- `Log` 직접 호출 대신 `AppLoggerPort`
- release에서 카드 ID·상태 정도의 비식별 진단만 허용
- 한국어 원문이나 번역 전문은 오류 로그에 남기지 않는다.
- 사용자에게 stack trace를 표시하지 않는다.

### 16.4 분석 어댑터

- `NoOpAnalyticsAdapter`를 기본 제공
- 분석 동의 Off면 DI 레벨 또는 Decorator에서 전송 차단
- 테스트에서 `RecordingAnalyticsFake`로 이벤트 검증
- 분석 실패는 학습 트랜잭션을 롤백하지 않는다.

---

## 17. TDD 개발 원칙

### 17.1 Red-Green-Refactor

모든 제품 규칙은 다음 순서로 구현한다.

1. 요구사항 ID와 실패 사례를 선택한다.
2. 가장 작은 실패 테스트를 작성한다.
3. 테스트 실패 이유가 기능 미구현인지 확인한다.
4. 통과에 필요한 최소 구현을 작성한다.
5. 전체 테스트를 실행한다.
6. 중복과 이름을 리팩터링한다.
7. 회귀·경계 사례를 추가한다.

테스트가 처음부터 통과하면 잘못된 테스트, 이미 구현된 기능 또는 불충분한 assertion인지 확인한다.

### 17.2 테스트 피라미드

```text
            E2E / Play smoke       적음
        Instrumented UI tests
     Adapter integration tests
  Pure Kotlin domain/unit tests     많음
```

### 17.3 Fake 우선

- 도메인 테스트는 MockK보다 메모리 Fake를 우선한다.
- Fake는 계약 테스트를 통과해야 한다.
- Mock은 호출 순서 자체가 제품 규칙인 좁은 경계에만 사용한다.
- 시간, ID, locale, 분석, 진동을 주입해 테스트를 결정적으로 만든다.

### 17.4 커버리지 기준

| 영역 | 기준 |
|---|---:|
| 도메인 정책 핵심 분기 | 100% |
| `:core:domain` line coverage | 90% 이상 |
| `:core:data` adapter | 80% 이상 |
| ViewModel | 85% 이상 |
| Composable | 수치 목표 대신 상태·스크린샷·접근성 테스트 |

커버리지는 품질의 보조 지표이며 assertion 없는 테스트로 수치를 채우지 않는다.

### 17.5 결함 수정 규칙

버그 수정 PR에는 반드시 다음이 포함된다.

1. 재현 테스트
2. 수정 구현
3. 인접 경계 회귀 테스트
4. 원인과 방지책 기록

---

## 18. 테스트 더블

필수 Fake:

```text
InMemoryCardCatalogFake
InMemoryProgressFake
InMemorySessionFake
InMemorySettingsFake
FakePronunciationPlayer
FakeClock
SequenceIdGenerator
RecordingAnalyticsFake
RecordingHapticFake
FakeLocaleRegistry
```

Fake와 실제 어댑터가 공유하는 Port Contract Test를 작성한다.

```kotlin
abstract class LearningProgressContract {
    abstract fun createSubject(): LearningProgressPort

    @Test fun duplicate_answer_is_idempotent() { /* ... */ }
    @Test fun flows_emit_committed_state_only() { /* ... */ }
}
```

Room adapter와 InMemory fake가 같은 계약을 통과해야 한다.

---

## 19. 상세 테스트 케이스

### 19.1 콘텐츠·세션 선택

| ID | Given | When | Then |
|---|---|---|---|
| TC-SES-001 | 게시 카드 64장 | 전체 5장 시작 | sortOrder 앞 5장, 중복 없음 |
| TC-SES-002 | Food 20장 | Food 10장 시작 | Food 카드만 10장 |
| TC-SES-003 | Safety 1장 | 20장 요청 | 1장 세션 |
| TC-SES-004 | 가용 카드 0장 | 시작 | `NoCardsAvailable` |
| TC-SES-005 | 관심사 Food+Transport | 첫 세션 | 두 카테고리만 후보 |
| TC-SES-006 | 관심사 없음 | 첫 세션 | 전체 카드 후보 |
| TC-SES-007 | 중복 sortOrder | 시작 | cardId 보조 정렬로 결정적 순서 |
| TC-SES-008 | 비게시 카드 포함 | 시작 | 비게시 카드 제외 |
| TC-SES-009 | 요청 크기 7 | 명령 검증 | InvalidSetSize |
| TC-SES-010 | 동일 시작 명령 연속 탭 | 처리 | 활성 세션 하나만 생성 |

### 19.2 카드 판정과 중복 입력

| ID | Given | When | Then |
|---|---|---|---|
| TC-ANS-001 | 현재 카드 | 왼쪽 임계 통과 | I_KNOW 저장 |
| TC-ANS-002 | 현재 카드 | 오른쪽 임계 통과 | NOT_YET 저장 |
| TC-ANS-003 | 현재 카드 | 왼쪽 버튼 | I_KNOW 저장, input=BUTTON |
| TC-ANS-004 | 현재 카드 | 오른쪽 버튼 | NOT_YET 저장, input=BUTTON |
| TC-ANS-005 | 35% 드래그 | 놓기 | 저장 없이 원위치 |
| TC-ANS-006 | 36% 드래그 | 놓기 | 정확히 한 번 저장 |
| TC-ANS-007 | 버튼 빠른 더블 탭 | 처리 | seenCount 1 증가 |
| TC-ANS-008 | 스와이프 중 버튼 탭 | 처리 | 최초 유효 입력 하나만 반영 |
| TC-ANS-009 | 이전 카드 지연 명령 | 다음 카드 상태에서 도착 | StaleCommand, 현재 카드 변경 없음 |
| TC-ANS-010 | 답변 저장 후 DB 예외 | 처리 | UI 오류, 카드 advance 안 함 |
| TC-ANS-011 | NOT_YET 저장 | Review 관찰 | 즉시 목록에 표시 |
| TC-ANS-012 | Change answer 반복 | 3회 전환 | 최종 값 하나만 집계 |

### 19.3 숙련·복습·최근 목록

| ID | Given | When | Then |
|---|---|---|---|
| TC-REV-001 | 한 세션 Know 1회 | 완료 | mastered=false |
| TC-REV-002 | 서로 다른 완료 세션 Know 2회 | 완료 | mastered=true |
| TC-REV-003 | 같은 세션 answer 변경 반복 | 완료 | distinct session 1회만 계산 |
| TC-REV-004 | mastered 카드 | 다음 세션 Not yet | mastered=false, Review에 표시 |
| TC-REV-005 | favorite true | answer 변경 | favorite 유지 |
| TC-REV-006 | 같은 카드 재학습 | Recent 관찰 | 한 항목이 맨 앞으로 이동 |
| TC-REV-007 | Recent 101개 | 새 카드 추가 | 가장 오래된 1개 제거 |
| TC-REV-008 | 삭제된 카드 진행 기록 | Review 관찰 | UI 목록에서 제외, crash 없음 |
| TC-REV-009 | Not yet 0개 | Review 탭 | 정확한 빈 상태 |
| TC-REV-010 | Favorites 0개 | Favorites 탭 | 정확한 빈 상태 |

### 19.4 세션 상태 머신

| ID | Given | When | Then |
|---|---|---|---|
| TC-STA-001 | ACTIVE/STUDY | 판정 | ACTIVE/REVEAL |
| TC-STA-002 | REVEAL, 다음 카드 있음 | Next | 다음 STUDY |
| TC-STA-003 | REVEAL, 마지막 카드 | See results | COMPLETED/SUMMARY |
| TC-STA-004 | STUDY | Leave confirm | ABANDONED, 완료 답변 유지 |
| TC-STA-005 | STUDY | Keep learning | 상태 변경 없음 |
| TC-STA-006 | COMPLETED | Answer 명령 | InvalidTransition |
| TC-STA-007 | 앱 회전 | 복원 | 동일 카드·인덱스, 중복 이벤트 없음 |
| TC-STA-008 | 프로세스 종료 | 재생성 | 저장된 답변 유지 |
| TC-STA-009 | 마지막 Next 더블 탭 | 처리 | summary 한 번, 완료 이벤트 한 번 |
| TC-STA-010 | 빈/손상 session 카드 목록 | 로드 | 복구 오류 화면, crash 없음 |

### 19.5 음성

| ID | Given | When | Then |
|---|---|---|---|
| TC-AUD-001 | Typecast/Gemini 모두 있음, Typecast 선택 | 재생 | Typecast |
| TC-AUD-002 | Typecast 없음, Gemini 있음, Typecast 선택 | 재생 | Gemini fallback |
| TC-AUD-003 | Gemini 있음, Gemini 선택 | 재생 | Gemini |
| TC-AUD-004 | Gemini 손상, Typecast 정상 | 재생 | Typecast fallback |
| TC-AUD-005 | 모든 파일 없음 | 재생 | AudioUnavailable, 세션 유지 |
| TC-AUD-006 | 카드 A 재생 중 | 카드 B 재생 | A 중지 후 B 재생 |
| TC-AUD-007 | 재생 중 | 화면 이탈 | 중지 |
| TC-AUD-008 | 재생 중 | 앱 background | 중지 |
| TC-AUD-009 | 자동 재생 Off | Reveal 진입 | 재생 호출 없음 |
| TC-AUD-010 | 자동 재생 On | Reveal 진입 | 한 번 재생 |
| TC-AUD-011 | 자동 재생 On | 화면 회전 | 중복 재생 없음 |
| TC-AUD-012 | TalkBack 활성 | Reveal 진입 | 접근성 발화와 겹치지 않음 |
| TC-AUD-013 | 잘못된 MIME | resolve | 후보 제외 |
| TC-AUD-014 | 해시 불일치 | resolve | 후보 제외, fallback |

### 19.6 설정과 초기화

| ID | Given | When | Then |
|---|---|---|---|
| TC-SET-001 | 기본 설치 | 읽기 | en, 5, haptic on, autoplay off, Typecast |
| TC-SET-002 | 일본어 선택 | 재실행 | ja 유지 |
| TC-SET-003 | Gemini 파일 0개 | Settings | Gemini 비활성 |
| TC-SET-004 | Gemini 파일 12개 | Settings | 선택 가능, 12 표시 |
| TC-SET-005 | 알 수 없는 provider 저장 | 읽기 | Typecast로 복구 |
| TC-SET-006 | Reset 취소 | 처리 | 데이터 유지 |
| TC-SET-007 | Reset 확인 | 처리 | 사용자 DB·설정 삭제, 콘텐츠 유지 |
| TC-SET-008 | Reset 중 앱 종료 | 재실행 | 원자적 완료 또는 이전 상태, 반쪽 삭제 없음 |
| TC-SET-009 | 분석 Off | 이벤트 발생 | AnalyticsPort 전송 없음 |
| TC-SET-010 | 분석 On | 이벤트 발생 | 허용 이벤트만 기록 |

### 19.7 다국어·문화권 현지화

| ID | Given | When | Then |
|---|---|---|---|
| TC-I18N-001 | en | 카드 로드 | 승인된 영어 의미·설명 |
| TC-I18N-002 | ja | 카드 로드 | 승인된 일본어 현지화 |
| TC-I18N-003 | zh-CN | 카드 로드 | 승인된 중국어 간체 현지화 |
| TC-I18N-004 | ja-JP 요청 | resolve | ja 콘텐츠 사용 |
| TC-I18N-005 | 미지원 fr-FR | resolve | 영어 fallback, fr 선택에는 미노출 |
| TC-I18N-006 | 광고 locale 카드 1개 누락 | CI | 빌드 실패 |
| TC-I18N-007 | placeholder 불일치 | lint | 실패 |
| TC-I18N-008 | 빈 explanation | content verify | 실패 |
| TC-I18N-009 | DRAFT 번역 | release verify | 실패 |
| TC-I18N-010 | 긴 pseudo-locale | 핵심 화면 | CTA·원문 잘림 없음 |
| TC-I18N-011 | 언어 전환 | 현재 화면 재구성 | 새 언어, 학습 상태 유지 |
| TC-I18N-012 | RTL 신규 언어 시험 | pseudo RTL | 방향 의존 아이콘 외 레이아웃 대응 |
| TC-I18N-013 | 일본어·중국어 번역이 영문과 동일 | 콘텐츠 검수 | 경고 및 사람 검수 요구 |
| TC-I18N-014 | 문화 검수 미완료 | 언어 등록 | 선택 목록에 미노출 |

### 19.8 DB·마이그레이션·장애

| ID | Given | When | Then |
|---|---|---|---|
| TC-DB-001 | 새 설치 | seed | 64장 정확히 1회 삽입 |
| TC-DB-002 | seed 중 종료 | 재실행 | 트랜잭션 롤백 후 재시도 |
| TC-DB-003 | 같은 contentVersion | 실행 | 중복 seed 없음 |
| TC-DB-004 | v1 DB | v2 migration | 진행 데이터 유지 |
| TC-DB-005 | migration 실패 | 실행 | 데이터 파괴 없이 오류 보고 |
| TC-DB-006 | answer 동시 요청 | 저장 | unique key로 한 행 |
| TC-DB-007 | Flow 관찰 중 transaction | commit | 완료 상태만 한 번 방출 |
| TC-DB-008 | DataStore 손상 | 읽기 | 안전 기본값과 복구 경로 |
| TC-DB-009 | 디스크 부족 | 답변 저장 | 실패 표시, advance 안 함 |
| TC-DB-010 | 사용자 초기화 | 콘텐츠 조회 | 64장 유지 |

### 19.9 Compose·접근성·반응형

| ID | Given | When | Then |
|---|---|---|---|
| TC-UI-001 | 카드 3장 이상 | Study | 뒤 카드 2장 |
| TC-UI-002 | 카드 2장 | Study | 뒤 카드 1장 |
| TC-UI-003 | 카드 1장 | Study | 뒤 카드 0장, 크기 유지 |
| TC-UI-004 | 세로형 이미지 | 표시 | 전체 보임, 좌우 여백 허용 |
| TC-UI-005 | 가로형 이미지 | 표시 | 전체 보임, 상하 여백 허용 |
| TC-UI-006 | 360×640dp | 핵심 흐름 | CTA 접근 가능 |
| TC-UI-007 | 글자 200% | Reveal | 원문·Next 잘림 없음 |
| TC-UI-008 | TalkBack | Study | 이미지가 정답을 읽지 않음 |
| TC-UI-009 | TalkBack | Reveal | 한국어·의미·버튼 순서 정확 |
| TC-UI-010 | 스와이프 불가 | 버튼만 사용 | 세션 완료 |
| TC-UI-011 | 색각 이상 | 판정 상태 | 텍스트·아이콘으로 구분 |
| TC-UI-012 | 모션 감소 | 카드 판정 | 회전 없이 짧은 전환 |
| TC-UI-013 | 시스템 gesture nav | 하단 CTA | inset과 겹치지 않음 |
| TC-UI-014 | 태블릿 | 화면 | 최대 폭 중앙 정렬 |
| TC-UI-015 | ja/zh 긴 문구 | Settings | 겹침 없음 |

### 19.10 성능·보안·배포

| ID | Given | When | Then |
|---|---|---|---|
| TC-NFR-001 | 기준 기기 cold start | 측정 | 3초 내 상호작용 |
| TC-NFR-002 | 카드 전환 | Macrobenchmark | 300ms 내 완료, 심각한 jank 없음 |
| TC-NFR-003 | 20장 세션 | 반복 | OOM 없음 |
| TC-NFR-004 | 저메모리 kill | 복원 | 기록 손실 없음 |
| TC-NFR-005 | 비행기 모드 | 전체 흐름 | 성공 |
| TC-NFR-006 | release AAB | secret scan | API 키 0건 |
| TC-NFR-007 | release manifest | 권한 검사 | 금지 권한 0건 |
| TC-NFR-008 | 난독화 release | 실행 | 직렬화·Room 정상 |
| TC-NFR-009 | Play pre-launch | 주요 기기 | P0/P1 0건 |
| TC-NFR-010 | dependency scan | CI | 알려진 critical 취약점 0건 |

---

## 20. 자동화 테스트 배치

| 단계 | 실행 |
|---|---|
| 로컬 저장 전 | ktlint, domain unit test |
| PR | compile, lint, detekt, unit, ViewModel, content verify, Kover |
| main 병합 | Room integration, Compose UI, locale screenshot |
| 야간 | 전체 emulator matrix, mutation test, dependency scan |
| release candidate | Macrobenchmark, baseline profile, process death, offline E2E, AAB secret scan |

Flaky test는 재시도로 숨기지 않는다. 1회 격리 후 원인·소유자·수정 기한을 기록한다. 핵심 흐름 flaky test는 release를 차단한다.

---

## 21. 정적 구조 검증

CI에서 모듈 의존성 또는 ArchUnit 계열 Kotlin 검사를 통해 다음을 강제한다.

- `core.domain`에서 `android.*`, `androidx.*`, `dagger.*`, `room.*` import 금지
- `core.ui`에서 DAO/Entity import 금지
- Composable 함수에서 Repository/DAO 직접 참조 금지
- ViewModel은 Port가 아니라 UseCase를 우선 주입
- `GlobalScope` 금지
- `runBlocking` 제품 코드 금지
- `!!` 사용은 명시적 정당화 없으면 lint 실패
- 하드코딩 사용자 문구 금지
- 절대 파일 경로 금지

---

## 22. 구현 순서

### Increment 0: 프로젝트 뼈대

- 4개 모듈과 Version Catalog
- CI, lint, detekt, Kover
- domain 의존성 금지 검사
- 기본 Hilt Composition Root
- Fake 포트와 테스트 기반

완료 기준: 빈 앱 빌드, 테스트·lint CI 통과.

### Increment 1: 콘텐츠와 현지화

- 콘텐츠 JSON schema
- 64장 매니페스트
- Room seed
- 번역 registry와 content verification
- 이미지 전체 표시 공통 컴포넌트

완료 기준: 카드·카테고리 수와 4개 언어 검증.

### Increment 2: 온보딩

- Welcome, 언어 선택, Interests, Tutorial, Practice result
- DataStore 설정
- 스와이프 방향 테스트

완료 기준: 버튼과 스와이프로 첫 세트 진입.

### Increment 3: 학습 코어

- 세션 정책, Room session/answer
- 카드 적층, Study, Reveal, Summary
- 중복 입력·프로세스 종료 대응

완료 기준: 5/10/20장 세션과 실제 집계.

### Increment 4: 오디오

- 매니페스트와 AudioSourceResolver
- Media3 adapter
- Typecast/Gemini 선택, fallback, autoplay
- 오디오 계약·장애 테스트

완료 기준: 비행기 모드에서 64장 모두 재생 또는 명시적 fallback.

### Increment 5: Review와 Progress

- Not yet, Favorites, Recent
- 숙련 정책
- 주간·streak·카테고리 통계

완료 기준: 고정 데모 숫자 0개, 실제 데이터 일치.

### Increment 6: 접근성·성능·출시

- TalkBack, 200% font, 모션 감소
- Macrobenchmark와 Baseline Profile
- Play AAB, secret scan, Data safety

완료 기준: 24절 release gate 통과.

각 Increment는 수직 슬라이스이며 테스트 없는 다음 단계 진행을 금지한다.

---

## 23. ADR 목록

다음 결정을 `docs/adr/`에 기록한다.

| ADR | 내용 |
|---|---|
| ADR-001 | 4모듈 경량 헥사고날 구조 |
| ADR-002 | Room을 런타임 콘텐츠 Source of Truth로 사용 |
| ADR-003 | DataStore 설정 저장 |
| ADR-004 | 오프라인 TTS 파일과 fallback 정책 |
| ADR-005 | 문화권 현지화와 언어 출시 gate |
| ADR-006 | 왼쪽 Know / 오른쪽 Not yet 방향 고정 |
| ADR-007 | 앱 실행 시 Welcome 표시 정책 |
| ADR-008 | 실제 통계 계산과 prototype demo 수치 배제 |

ADR을 수정할 때 기존 결정을 지우지 않고 superseded 상태와 새 ADR을 연결한다.

---

## 24. 출시 품질 Gate

### 24.1 요구사항-테스트 추적

| PRD 요구사항 | 핵심 검증 묶음 | 주요 자동화 계층 |
|---|---|---|
| FR-001~006 언어·온보딩 | TC-I18N, TC-SET, TC-UI | Unit + Compose UI |
| FR-010~014 홈·카테고리·세션 시작 | TC-SES, TC-UI | Unit + Navigation UI |
| FR-020~025 카드 적층·스와이프·답변 | TC-ANS, TC-STA, TC-UI | Unit + Compose UI + Screenshot |
| FR-030~034 상세·오프라인 음성 | TC-AUD, TC-SET, TC-UI | Unit + Instrumented |
| FR-040~045 완료·복습·통계 | TC-REV, TC-STA, TC-SET | Unit + Room + UI |
| FR-050~053 설정·초기화·오프라인 | TC-SET, TC-DB, TC-NFR | Unit + Instrumented + E2E |
| NFR-001~005 성능·안정성 | TC-NFR, TC-UI | Macrobenchmark + UI |
| NFR-010~013 데이터 정합성 | TC-ANS, TC-DB | Unit + Migration |
| NFR-020~025 보안·개인정보 | TC-SET, TC-NFR | Static check + Instrumented |
| NFR-030~037 접근성·현지화 | TC-UI, TC-I18N, TC-AUD | UI + Screenshot + Locale matrix |

세부 요구사항 ID가 추가되면 해당 PR에서 테스트 ID와 이 표를 동시에 갱신한다. 요구사항에 연결되지 않은 테스트와 테스트에 연결되지 않은 Must 요구사항을 CI 문서 검사에서 실패 처리한다.

### 24.2 출시 체크리스트

모든 항목을 통과해야 release branch를 만들 수 있다.

- [ ] PRD Must 요구사항 전체 구현
- [ ] 64장 콘텐츠와 카테고리 수 검증
- [ ] 각 지원 언어별 64장 APPROVED 번역
- [ ] 64장 최소 1개 유효 오프라인 음성
- [ ] 왼쪽 Know / 오른쪽 Not yet 자동 테스트
- [ ] 카드 적층 0·1·2장 상태 테스트
- [ ] 이미지 크롭 없음 스크린샷 검증
- [ ] 도메인 핵심 분기 100%, domain line 90% 이상
- [ ] Room 모든 migration test 통과
- [ ] Compose 핵심 흐름 UI test 통과
- [ ] TalkBack·200% 글자·모션 감소 검수
- [ ] 비행기 모드 E2E 통과
- [ ] 프로세스 종료 복원 테스트 통과
- [ ] release AAB API 키 0건
- [ ] 금지 권한 0건
- [ ] Android lint·Detekt·ktlint 오류 0건
- [ ] P0·P1 결함 0건
- [ ] Play pre-launch report 치명 문제 0건
- [ ] 개인정보처리방침·Data safety 일치

---

## 25. 구현 착수 전 사용자 확정 항목

아래 항목은 기술적으로 임의 결정하면 출시 자산과 소유권에 영향을 주므로 실제 프로젝트 생성·Play 등록 전에 사용자가 확정한다.

1. 최종 Android `applicationId`
2. Play Console 개발자 계정과 Play App Signing 소유자
3. 개인정보처리방침·지원 페이지 URL
4. 일본어·중국어 및 향후 언어의 최종 원어민 검수 책임자
5. Typecast/Gemini 음성의 상업 배포 권리 기록 보관 위치

이 다섯 항목을 제외한 아키텍처·저장·상태·테스트·현지화 방식은 본 설계서 기준으로 구현한다.

---

## 26. 완료 정의

구현 설계가 준수되었다고 판단하려면 다음 증거가 있어야 한다.

- 모듈 의존성 그래프
- Port/Adapter 목록과 Hilt binding
- 도메인 정책 단위 테스트
- Room schema와 migration test
- 콘텐츠 검증 리포트
- locale별 번역 승인 리포트
- Compose 스크린샷과 접근성 테스트 결과
- 오프라인 E2E 결과
- Macrobenchmark 결과
- AAB secret·permission 검사 결과
- PRD 요구사항 ↔ 테스트 케이스 추적표

본 문서는 기능 추가 시 함께 갱신한다. 구현과 문서가 다르면 구현을 정당화하는 것이 아니라 PRD, ADR, 구현 설계, 테스트를 같은 변경에서 일치시킨다.
