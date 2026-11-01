# Local development follow-up

Scope: local Feeling(s), no OneDrive writes or distribution. This report separates implemented changes from observed acceptance; it is not an all-Phase completion report.

## Implemented

- Category mastery counts exclude unpublished/orphan records and handle empty categories.
- Review rows include thumbnails, localized categories and favorite markers; screen scroll positions survive navigation.
- The production DataStore factory replaces corrupt preferences with safe defaults; learning records remain in Room.
- OSV runtime dependency audit and CI invocation. Guava upgraded to 33.7.2-android for CVE-2026-102554. Official fix: https://github.com/google/guava/releases/tag/v33.7.2
- License inventory covers 186 resolved components (Apache 2.0 / BSD-3-Clause declarations), with zero missing declarations. Maven metadata was used; javax.inject:1 is documented by the upstream source header. This is a declared-license inventory, not approval of the image/audio content rights. See `dependency-licenses-2026-11-01.json` and `tools/inventory-licenses.py`.
- Opt-in `-PperformanceTests` benchmark module, isolated `.benchmark` application and actual-device-generated baseline profile. Benchmark is non-debuggable but unminified, signed only with the local debug key. Release content-rights gate remains intact.
- Playback completion now changes to IDLE only at Media3 `STATE_ENDED`; temporary buffering or `isPlaying=false` no longer masquerades as a completed clip. Audio-focus suppression still stops the visible playback state.
- Actual learning analytics integration verifies consent off/on/revocation, committed event order and duplicate answer/completion suppression. Rapid start and mixed swipe/button commands are also covered.

## Pharmacy audio report

The user reported clipped speech on 2026-11-01 and later heard only the final syllable. Pharmacy uses the packaged LEGACY WAV as fallback for either preferred provider; no network TTS runs in the app. On 2026-11-02 the old prototype recording was replaced, rather than padded again, with a newly synthesized Korean `약국` pronunciation from the locally installed Microsoft Heami ko-KR voice. The PCM WAV is 1946.625 ms: measurable signal begins at 911.438 ms and ends at 1411.688 ms, leaving about 911 ms of output-device lead-in and 535 ms of tail.

The canonical replacement is `assets/audio/korean/pharmacy.wav`; the exporter packages it without changing the original HTML. Content pack version increased from 3 to 4 so an existing install imports the replacement. Node regression tests verify the WAV header plus at least 800 ms leading and 500 ms trailing silence. `PharmacyPronunciationTest` presses the real speaker button for all three preferences, observes PLAYING through actual media end and checks no error/card change. The v4 replacement passed that test on Galaxy S25+ on 2026-11-02 (1/1, 16.736 s). Audible pronunciation/clipping should still be confirmed by the listener on the previously affected output route.

## Observed checks

- 2026-11-02: Korean UI support added in content v5: 125 UI entries and all 64 Korean card explanations. Content verification covers 256 translations and rejects missing Korean UI, placeholder changes and English fallback. Galaxy S25+ language switching plus 200% font reachability passed 2/2 (6.398 s).
- 2026-10-31: storage instrumentation 10/10 passed, including actual corrupt-preferences recovery.
- 2026-11-01: storage instrumentation 11/11 passed (2.470 s), now including v2-to-v3 audio pack update preserving pharmacy seenCount and favorite.
- 2026-10-31: viewport + existing device + exception regression instrumentation 16/16 passed on Galaxy S25+.
- Viewport matrix: 360x640, 390x844, 412x915, 800x1280 logical dp; en/ja/zh-Hans; font 100%/200%. Welcome start, Settings reset, Reveal Korean/speaker/back action reachable in all combinations. 72 screenshots in ignored `build/device-evidence-2026-10-31/viewport-evidence`. Logical tablet viewport is not tablet hardware validation. Captures are scrolled to the asserted control, not full-page screenshots.
- 2026-11-01: Pharmacy pronunciation plus three consecutive 20-card button sessions passed on Galaxy S25+ (2 tests, 17.258 s); 60 answers, no duplicate seen counts.
- Content verifier + PCM regression: 17 Node tests passed.
- 2026-11-02: the regenerated `약국` v4 pack passed the full quality gate and Galaxy S25+ playback completion test (1/1, 16.736 s).
- JVM tests: 41 passed, zero failures in the current compiled reports.
- OSV snapshot: 186 resolved Maven components, zero advisory matches after update; see `dependency-audit-2026-10-31.json`. Covers app runtime components, not every build tool or future vulnerability.
- Initial API 26 UI run: 12 tests, 3 failures. Two exposed delayed Room history overwriting the command result; one exposed a partially expanded sheet hiding the start button. Fixes retain the current committed session, query active sessions from Room when starting, and open the category sheet fully. Final rerun passed 12/12 (51.928 s). API 26 storage passed 11/11 (4.771 s).
- Final Galaxy S25+ UI/exception/pharmacy/repeated-session rerun passed 17/17 (67.001 s). The expanded storage suite passed 12/12 on Galaxy S25+ and API 26.
- Analytics, card-stack, viewport and lifecycle additions passed 7/7 on both devices. Lifecycle evidence: 640 detail displays and ten Activity recreations, with all retired Activity references collected; three consecutive 20-card sessions also passed.
- Real TalkBack touch exploration passed on Galaxy S25+: autoplay was suppressed, the question image did not expose the answer, and Reveal exposed Korean plus the named pronunciation control. TalkBack settings were restored to off afterward.
- Rapid start/mixed input and repeated-correction/favorite/review integration passed on both devices. Galaxy S25+ audio behavior passed 3/3, Review empty states passed 2/2, and Settings verified Gemini 12 enabled, Gemini 0 disabled and unknown-provider fallback.
- Final data follow-up passed 6/6 on Galaxy S25+: a missing migration preserves readable v1 data, transaction progress Flow exposes only the committed state once, and deleting content cascades its progress without an observed orphan. The last item is partial UI evidence because the Review composable itself was not rendered. The acceptance trace now records 57 device-verified, 19 device-partial, 6 build/scan-verified and 3 pending cases out of 115.
- Reduced-motion validation passed 1/1 on Galaxy S25+: with animator scale 0 the study card selected the no-rotation branch and a physical swipe still recorded I_KNOW. The animator setting was restored to 1.0 after execution. The acceptance trace now records 58 device-verified, 19 device-partial, 6 build/scan-verified and 2 pending cases out of 115.
- Corrupt-session recovery passed 1/1 on Galaxy S25+: both an empty card list and malformed JSON produced the visible retry error, retained the current screen and did not crash the isolated app. The acceptance trace now records 59 device-verified, 19 device-partial, 6 build/scan-verified and 1 pending case out of 115.
- Baseline-profile Macrobenchmark passed 5/5 direct card-transition limits on Galaxy S25+: 33, 36, 36, 37 and 39 ms from answer tap to Reveal semantics, all below 300 ms. Frame CPU P95 was 24.6 ms and frame overrun P95 18.6 ms; some delayed frames remain, but no severe stall occurred. The acceptance trace now records 60 device-verified, 19 device-partial, 6 build/scan-verified and 0 pending cases out of 115.
- Final runtime-source qualityGate passed again on 2026-11-02 using the stable API 36 English-path mirror: Detekt, ktlint, Lint, JVM/content tests, domain isolation, secret scan, debug APK assembly and app/data instrumentation compilation. The follow-up dependency export task and Kotlin build-script check also passed.

## Installed local handoff

Updated existing `com.feeling.koreansigns.debug` with install -r on 2026-11-02 after checking the **Feeling(s)** label. Launch succeeded and user learning data was not reset. Temporary benchmark, instrumentation and Feeling UI-test packages were removed; only the user app package remains.

APK: `build/local-handoff/Feeling-debug.apk`.
SHA-256: `FD80C50F7FE5654BE3C63D9E4BF7B50F9325E90DF25E4093D46BA0964655E39A`.
The user deferred listening verification; subjective clipping confirmation is not counted as passed.

## Performance evidence

Galaxy S25+, Android 17, non-debuggable unminified benchmark build, CompilationMode.None, five cold launches: full display min 229.5 ms / median 236.7 ms / max 768.1 ms; initial display median 169.9 ms. This is a local benchmark, not release performance.

Tutorial frame CPU P50 3.6 ms, P90 42.3 ms, P95 44.6 ms, P99 47.2 ms. Frame overrun P95 40.3 ms: some missed deadlines remain, so this is NOT a no-jank pass. These metrics do not directly prove a 300 ms end-to-end card transition. BaselineProfileGenerator passed (88.085 s); its real output is `app/src/main/baseline-prof.txt`.

2026-11-01 comparison: 3 benchmark tests passed (56.473 s). Without profile, full-display median 240.6 ms / max 814.6 ms; with `CompilationMode.Partial(BaselineProfileMode.Require)`, median 201.9 ms / max 216.1 ms. Profile installation/compilation was required, not optional. The final direct transition run also required the profile: 33~39 ms over five iterations, frame CPU P95 24.6 ms and overrun P95 18.6 ms. Some frames missed their deadline, so this is not a zero-jank claim. These are local-device observations, not a guarantee or a statistically controlled performance claim. The profile is intended for non-debuggable builds; no speed improvement is claimed for the ordinary debuggable Feeling(s) APK.

## Still open

- No acceptance case remains PENDING in `ACCEPTANCE-TRACEABILITY.md`; partial, policy, adapted and excluded evidence remain explicitly distinct from full device verification.
- Full TalkBack manual speech order and whole-session navigation, every-screen viewport coverage, and physical tablet coverage.
- Broader frame pacing optimization remains desirable because the measured transition still contains delayed frames; the 300 ms transition target and no-severe-stall criterion passed on the named Galaxy run.
- Exact low-memory kill and all interruption points; existing force-stop/background kill and reset recovery checks are narrower.
- Subjective pharmacy listening on the previously affected output route.

Play publication, external native approval, original draft HTML matching and commercial distribution are excluded by the user, not silently marked passed.
