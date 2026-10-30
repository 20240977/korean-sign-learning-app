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
  'DB-001': 'ContentPackImporterTest: initial seed contains exactly 64 cards, 192 translations and 76 audio sources',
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
  const exceptions = {
    'SET-008': 'Pending reset recovered after actual force-stop; kill exactly between Room/DataStore commits still untested',
    'NFR-004': 'Background am kill followed by record recovery passed; actual RAM-pressure kill not reproduced',
    'NFR-005': 'Airplane mode with Wi-Fi off: five-card session, review/favorites and 76 recording starts passed; not every screen/state',
  };
  if (exceptions[id]) { status = 'DEVICE PARTIAL'; evidence = exceptions[id] + '; EXCEPTION-VALIDATION-2026-10-30.md'; }
  return `| ${parts.join(' | ')} | ${status} | ${evidence} |`;
});
const header = `# Acceptance traceability — 115 design cases\n\nGenerated by tools/build-traceability.mjs from the user-owned implementation design.\n\nThis is a coverage inventory, not a 115-test pass report. POLICY COVERED means a narrower JVM rule is tested; storage/UI/OS acceptance still requires its own evidence. DEVICE VERIFIED refers only to the named scenario on Galaxy S25+, not all devices or manual accessibility acceptance. PENDING includes missing automated coverage and unexecuted acceptance scenarios; see DEVICE-VALIDATION-2026-10-30.md for broader partial evidence. The user excludes Play publication, external native review and matching the draft HTML layout.\n\n| ID | Given | When | Then | Status | Evidence / remaining work |\n|---|---|---|---|---|---|\n`;
writeFileSync(fileURLToPath(new URL('../docs/ACCEPTANCE-TRACEABILITY.md', import.meta.url)), header + output.join('\n') + '\n');
console.log(`Recorded ${output.length} cases without promoting partial evidence to acceptance passes.`);
