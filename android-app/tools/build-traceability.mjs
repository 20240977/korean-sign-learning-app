import { readFileSync, writeFileSync } from 'node:fs';
import { fileURLToPath } from 'node:url';

const design = readFileSync(new URL('../../ANDROID_IMPLEMENTATION_DESIGN.md', import.meta.url), 'utf8');
const rows = design.split(/\r?\n/).filter(line => /^\| TC-/.test(line));
const ids = rows.map(row => row.split('|')[1].trim());
if (rows.length !== 115 || new Set(ids).size !== 115) throw new Error('Expected 115 unique design cases');
const policy = new Set([
  'SES-004', 'SES-005', 'SES-008', 'SES-009',
  'REV-001', 'REV-002', 'REV-003', 'REV-004', 'REV-006', 'REV-007',
  'AUD-002', 'AUD-005', 'I18N-004', 'I18N-005',
]);
const state = new Set(['STA-001', 'STA-002', 'STA-003', 'STA-004', 'STA-006', 'ANS-009']);
const excluded = new Set(['NFR-006', 'NFR-007', 'NFR-008', 'NFR-009']);
const adapted = new Set(['I18N-001', 'I18N-002', 'I18N-003', 'I18N-013', 'I18N-014']);
const device = {
  'ANS-010': 'ExceptionRegressionTest: transaction rollback on injected write failure; same question, retry writes once',
  'DB-010': 'ExceptionRegressionTest: reset retry clears progress and retains 64 content cards',
  'DB-001': 'ContentPackImporterTest: initial seed contains exactly 64 cards, 256 translations and 76 audio sources',
  'DB-003': 'ContentPackImporterTest: repeated same-version seed returns false without duplication',
  'DB-004': 'DatabaseMigrationTest: v1 to v2 retains seen count and favorite',
  'ANS-001': 'physicalSwipesPersistTheCorrectDirections: left swipe records I_KNOW',
  'ANS-002': 'physicalSwipesPersistTheCorrectDirections: right swipe records NOT_YET and SWIPE',
  'STA-001': 'buttonsCompleteFiveCardsAndRecreationPreservesSummary: question to reveal',
  'STA-002': 'buttonsCompleteFiveCardsAndRecreationPreservesSummary: Next to question',
  'STA-003': 'buttonsCompleteFiveCardsAndRecreationPreservesSummary: final result is COMPLETED',
  'STA-008': 'ProcessRestartTest: separate runs around actual force-stop preserve committed answer/favorite/session',
  'AUD-001': 'everyPackagedRecordingStartsWithoutFallback: all 76 sources start with requested provider',
  'AUD-003': 'everyPackagedRecordingStartsWithoutFallback: Gemini sources start as Gemini',
  'AUD-008': 'verifiedAudioPlaysAndStopsOnBackground: playback reaches IDLE on background',
  'UI-010': 'buttonsCompleteFiveCardsAndRecreationPreservesSummary: five cards completed using buttons',
};
const latestDevice = {
  'SES-001': 'PackSelectionTest: real 64-card pack returns the first five in stable order without duplicates',
  'SES-002': 'PackSelectionTest: Food 10 returns ten distinct Food cards',
  'SES-003': 'PackSelectionTest: Safety 20 request returns its single available card',
  'SES-005': 'PackSelectionTest: first-session Food and Transport interests restrict every candidate',
  'SES-006': 'PackSelectionTest: no interests uses the complete pack',
  'SES-007': 'PackSelectionTest: equal sortOrder is deterministically resolved by cardId',
  'SES-010': 'AnalyticsIntegrationTest: ten rapid start commands retain one QUESTION or REVEAL session',
  'ANS-007': 'AnalyticsIntegrationTest: three repeated answer commands create one answer row and one event',
  'ANS-008': 'AnalyticsIntegrationTest: same-loop swipe and button commands persist only the first input',
  'ANS-011': 'AnalyticsIntegrationTest: a NOT_YET answer appears in the observed Review filter immediately',
  'ANS-012': 'AnalyticsIntegrationTest: three corrections retain one answer row and the final value',
  'REV-005': 'AnalyticsIntegrationTest: favorite remains selected through three answer corrections',
  'REV-009': 'RemainingUiAcceptanceTest: empty NOT_YET filter renders the exact empty state',
  'REV-010': 'RemainingUiAcceptanceTest: empty FAVORITES filter renders the exact empty state',
  'STA-005': 'DeviceRegressionTest: Keep learning cancellation dismisses the dialog without leaving Study',
  'STA-009': 'AnalyticsIntegrationTest: three final advance commands produce one completion event',
  'AUD-006': 'AudioBehaviorTest: selecting and playing card B after card A leaves only B active',
  'AUD-007': 'AudioBehaviorTest: navigating away from the playing detail returns playback to IDLE',
  'AUD-009': 'AudioBehaviorTest: autoplay off produces no pronunciation event or playback',
  'AUD-010': 'AudioBehaviorTest: autoplay on produces exactly one pronunciation event',
  'AUD-011': 'AudioBehaviorTest: Activity recreation on Reveal does not restart playback',
  'SET-001': 'PreferencesUserSettingsAdapterTest: clean settings use safe defaults',
  'SET-002': 'PreferencesUserSettingsAdapterTest and StorageDurabilityTest: locale survives store recreation',
  'SET-003': 'RemainingUiAcceptanceTest: a zero-file Gemini fixture disables the Gemini control',
  'SET-004': 'RemainingUiAcceptanceTest: the real pack exposes twelve verified Gemini files and enables the control',
  'SET-005': 'PreferencesUserSettingsAdapterTest: an UNKNOWN stored provider resolves to Typecast',
  'SET-006': 'DeviceRegressionTest: reset cancellation preserves settings and dismisses the dialog',
  'SET-007': 'DeviceRegressionTest and ExceptionRegressionTest: confirmed reset clears user state and retains 64 content cards',
  'SET-009': 'AnalyticsIntegrationTest: consent off records no learning events and revocation clears prior events',
  'SET-010': 'AnalyticsIntegrationTest: consent on records allowed events in committed order only',
  'DB-002': 'ContentPackImporterTest: injected seed failure rolls back all rows and retry succeeds',
  'DB-006': 'FeelingDatabaseTest and AnalyticsIntegrationTest: repeated answer writes retain one row',
  'UI-001': 'CardStackTest: sessions with three or more remaining cards render two back cards',
  'UI-002': 'CardStackTest: two remaining cards render one back card',
  'UI-003': 'CardStackTest: last card renders no back card and keeps the study root',
  'UI-008': 'TalkBackIntegrationTest: real touch exploration exposes a question label without the answer',
  'UI-011': 'DeviceRegressionTest: every answer state remains distinguishable by explicit I KNOW or NOT YET text and check/cross symbols',
  'NFR-003': 'LifecycleStressTest and ExtendedSessionTest: 640 card-detail displays, ten recreations and three 20-card sessions complete without OOM',
};
const galaxyLatest = {
  'DB-005': 'DatabaseMigrationTest: a missing v1-to-v2 migration reports failure while the v1 card row remains readable',
  'DB-007': 'FeelingDatabaseTest: progress observation suppresses duplicate invalidations and exposes only the committed transaction state',
  'STA-010': 'ExceptionRegressionTest: empty and malformed active-session decks show the recovery error while the app remains on the current screen',
  'UI-012': 'DeviceRegressionTest: animator scale 0 selects the no-rotation card branch and a physical swipe still records I_KNOW',
  'NFR-002': 'Macrobenchmark with required Baseline Profile: five card transitions completed in 33/36/36/37/39 ms; frame CPU P95 24.6 ms and overrun P95 18.6 ms with no severe stall',
};
const categories = {
  SES: 'LearningPoliciesTest / LearningServiceTest; full content-fixture coverage pending',
  ANS: 'StudySessionTest / DeviceRegressionTest; UI and persistence evidence pending',
  REV: 'LearningPoliciesTest / LearningServiceTest; UI evidence pending',
  STA: 'StudySessionTest / DeviceRegressionTest; OS lifecycle evidence pending',
  AUD: 'PronunciationControllerTest / DeviceRegressionTest; actual audio evidence pending',
  SET: 'PreferencesUserSettingsAdapterTest / LearningResetCoordinatorTest; device evidence pending',
  I18N: 'InterfaceLocalizationTest / verify-content.test.mjs; rendering evidence pending',
  DB: 'core/data/src/androidTest; latest content-v2 run pending',
  UI: 'DeviceRegressionTest; screenshot and TalkBack execution pending',
  NFR: 'DeviceRegressionTest / startup diagnostics; measured acceptance pending',
};
const output = rows.map(row => {
  const parts = row.split('|').slice(1, -1).map(part => part.trim());
  const id = parts[0].slice(3);
  const category = id.slice(0, id.lastIndexOf('-'));
  let status = 'PENDING';
  let evidence = categories[category];
  if (policy.has(id)) { status = 'POLICY COVERED'; evidence = 'LearningPoliciesTest (JVM; not end-to-end acceptance)'; }
  if (state.has(id)) { status = 'POLICY COVERED'; evidence = 'StudySessionTest (JVM; not persistence/UI acceptance)'; }
  if (['ANS-001', 'ANS-002', 'ANS-005', 'ANS-006'].includes(id)) {
    status = 'POLICY COVERED'; evidence = 'SwipeDecisionPolicyTest; physical gestures and persistence pending';
  }
  if (['SET-009', 'SET-010'].includes(id)) {
    status = 'POLICY COVERED'; evidence = 'ConsentAnalyticsTest; full UI event integration not asserted';
  }
  if (id === 'SET-008') evidence = 'LearningResetCoordinatorTest: interruption recovery; OS-kill test pending';
  if (excluded.has(id)) { status = 'OUT OF SCOPE'; evidence = 'User excludes Play/release distribution; debug checks are not release evidence'; }
  if (adapted.has(id)) { status = 'SCOPE ADAPTED'; evidence = 'CONTENT-SELF-REVIEW.md; AI self-review replaces human approval for local development'; }
  if (device[id]) { status = 'DEVICE VERIFIED'; evidence = device[id] + '; Galaxy S25+, 2026-10-30, see DEVICE-VALIDATION-2026-10-30.md'; }
  if (latestDevice[id]) { status = 'DEVICE VERIFIED'; evidence = latestDevice[id] + '; Galaxy S25+ and API 26 emulator, 2026-11-01'; }
  if (galaxyLatest[id]) { status = 'DEVICE VERIFIED'; evidence = galaxyLatest[id] + '; Galaxy S25+, 2026-11-01'; }
  const exceptions = {
    'SET-008': 'Pending reset recovered after actual force-stop; kill exactly between Room/DataStore commits still untested',
    'NFR-004': 'Background am kill followed by record recovery passed; actual RAM-pressure kill not reproduced',
    'NFR-005': 'Airplane mode with Wi-Fi off: five-card session, review/favorites and 76 recording starts passed; not every screen/state',
  };
  if (exceptions[id]) { status = 'DEVICE PARTIAL'; evidence = exceptions[id] + '; EXCEPTION-VALIDATION-2026-10-30.md'; }
  if (['ANS-003', 'ANS-004'].includes(id)) {
    status = 'SCOPE ADAPTED'; evidence = 'User explicitly reversed button positions: left NOT YET, right I KNOW. Physical swipe directions unchanged; button-only flow verified.';
  }
  if (id === 'DB-008') {
    status = 'DEVICE VERIFIED'; evidence = 'PreferencesUserSettingsAdapterTest.corruptedPreferencesAreReplacedAndRemainWritable; actual malformed preferences, defaults and subsequent write; Galaxy S25+, 2026-10-31';
  }
  if (['UI-006', 'UI-007', 'UI-014', 'UI-015'].includes(id)) {
    status = 'DEVICE PARTIAL'; evidence = 'ViewportRegressionTest: 4 logical sizes x 3 locales x 2 font scales plus 360x640 long pseudo RTL; Welcome/Settings/Study/Reveal controls reachable. Not all screens or physical tablet hardware.';
  }
  if (['UI-004', 'UI-005'].includes(id)) {
    status = 'DEVICE PARTIAL'; evidence = 'DeviceRegressionTest renders all 64 packaged images and Study/Reveal use ContentScale.Fit; automated pixel-level crop comparison is not implemented.';
  }
  if (['I18N-010', 'I18N-012'].includes(id)) {
    status = 'DEVICE PARTIAL'; evidence = 'ViewportRegressionTest: 360x640, 200% long pseudo copy in RTL keeps Welcome/Settings/Study/Reveal controls reachable; not a shipped RTL locale or every screen.';
  }
  if (['AUD-012', 'UI-009'].includes(id)) {
    status = 'DEVICE PARTIAL'; evidence = 'TalkBackIntegrationTest with real touch exploration: autoplay suppressed and Korean plus named pronunciation control exposed; full manual speech order traversal remains subjective.';
  }
  if (id === 'STA-007') {
    status = 'DEVICE PARTIAL'; evidence = 'DeviceRegressionTest: summary and selected review card survive Activity recreation; active-question event de-duplication is not directly counted.';
  }
  if (id === 'AUD-004') {
    status = 'DEVICE PARTIAL'; evidence = 'ExceptionRegressionTest: missing preferred asset errors, retry advances to the valid fallback and plays; exact Gemini-to-Typecast corrupt fixture is not packaged.';
  }
  if (id === 'AUD-013') {
    status = 'POLICY COVERED'; evidence = 'LearningPoliciesTest: a verified source with audio/ogg MIME is excluded and no candidate is returned.';
  }
  if (id === 'AUD-014') {
    status = 'BUILD VERIFIED'; evidence = 'verify-content.test.mjs rejects a hash mismatch and LearningPoliciesTest excludes an unverified source.';
  }
  if (id === 'I18N-011') {
    status = 'DEVICE PARTIAL'; evidence = 'DeviceRegressionTest switches en, ko, ja and zh-Hans in Settings without losing stored data; switching during an active question is not directly asserted.';
  }
  if (id === 'DB-009') {
    status = 'DEVICE PARTIAL'; evidence = 'ExceptionRegressionTest and AnalyticsIntegrationTest inject an SQLite write abort, show error, retain the question and retry once; actual full-disk exhaustion was not induced.';
  }
  if (id === 'REV-008') {
    status = 'DEVICE PARTIAL'; evidence = 'FeelingDatabaseTest: deleting a content card cascades its progress and removes it from observed review data without failure; Galaxy S25+, 2026-11-01. Full Review composable rendering was not exercised.';
  }
  if (id === 'UI-013') {
    status = 'DEVICE PARTIAL'; evidence = 'Galaxy S25+ gesture-navigation runs reached and pressed bottom CTAs across onboarding, learning and settings; inset geometry was not numerically measured.';
  }
  if (['I18N-006', 'I18N-007', 'I18N-008', 'I18N-009'].includes(id)) {
    status = 'BUILD VERIFIED'; evidence = 'verify-content.test.mjs negative fixture fails the content/release gate for this condition; qualityGate passed 2026-11-01.';
  }
  if (id === 'NFR-001') {
    status = 'DEVICE VERIFIED'; evidence = 'Macrobenchmark coldStartup: 5 iterations, full display median 236.7 ms, max 768.1 ms; Galaxy S25+, non-debuggable unminified local benchmark variant, 2026-10-31';
  }
  if (id === 'NFR-010') {
    status = 'SCAN VERIFIED'; evidence = 'dependency-audit-2026-10-31.json: 186 Maven components, zero OSV matches after Guava 33.7.2-android update; CI audit step added (remote CI execution not claimed)';
  }
  return `| ${parts.join(' | ')} | ${status} | ${evidence} |`;
});
const header = `# Acceptance traceability — 115 design cases\n\nGenerated by tools/build-traceability.mjs from the user-owned implementation design.\n\nThis is a coverage inventory, not a 115-test pass report. POLICY COVERED means a narrower JVM rule is tested; storage/UI/OS acceptance still requires its own evidence. DEVICE VERIFIED refers only to the named scenario on Galaxy S25+, not all devices or manual accessibility acceptance. PENDING includes missing automated coverage and unexecuted acceptance scenarios; see DEVICE-VALIDATION-2026-10-30.md for broader partial evidence. The user excludes Play publication, external native review and matching the draft HTML layout.\n\n| ID | Given | When | Then | Status | Evidence / remaining work |\n|---|---|---|---|---|---|\n`;
writeFileSync(fileURLToPath(new URL('../docs/ACCEPTANCE-TRACEABILITY.md', import.meta.url)), header + output.join('\n') + '\n');
console.log(`Recorded ${output.length} cases without promoting partial evidence to acceptance passes.`);
