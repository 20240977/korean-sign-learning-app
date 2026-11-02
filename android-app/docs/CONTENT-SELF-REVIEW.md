# Content self-review — 2026-10-29

## Scope and decision

The user requested AI self-review instead of a separate native-speaker review. This is the local-development content gate only. Content version 5 records `SELF_REVIEWED`, not `APPROVED`; distribution rights remain `UNVERIFIED`. No external reviewer, pronunciation listening approval, or commercial permission is implied.

Reviewed all 64 cards in English, Korean, Japanese and Simplified Chinese (256 meaning/explanation pairs), plus all four UI dictionaries. Checks covered meaning, misleading generalizations, natural wording, terminology, language-selection labels, interpolation placeholders, English fallback in Korean, and internal implementation notes leaking into copy.

## Corrections

- Removed an implementation/source-ID note from the traditional-market explanation.
- Removed the claim that emergency exits are exclusively for evacuation.
- Avoided implying every railway station serves high-speed trains.
- Removed an unconditional taxi-stand safety claim and clarified reading the vacant-taxi wording rather than relying on lamp colors.
- Corrected Chinese transport-card terminology and Japanese tourist-information wording.
- Improved Japanese tonkatsu, driver-restaurant and sundae-soup descriptions.
- Narrowed gopchang descriptions to intestines and removed the implication that all cold noodles use the same flour.
- Preserved language names as autonyms in every locale; made Chinese “Not yet” terminology consistent.
- Translated dynamic category values in UI templates and added image/audio failure messages.
- Replaced draft/native-review messaging with an accurate AI-self-review notice. App/content versions now come from build/manifest metadata.
- 2026-11-02, content version 8: added 36 cards (STAY +3, DAILY +14, SAFETY +19) so every category has 20 cards and the pack has 100. Card copy for English, Korean, Japanese and Simplified Chinese is in `tools/expansion-cards.mjs` and was AI self-reviewed only. Images are code-drawn illustrations (`tools/sign-illustrations.mjs` rendered by `tools/render-sign-illustrations.ps1`), not photographs, so their style differs from the earlier photo-like images; they show Korean text only. Pronunciations were synthesized locally with the Windows ko-KR voice (`tools/generate-korean-pronunciation.ps1`, about 0.9 s lead-in and 0.5 s tail) and have not been listened to by a person.
- 2026-11-02, content version 7 (AI self-review of on-device screens in all four languages): Japanese “today's set” no longer says “Korean-language set”, the Japanese summary counter uses 枚 like other screens, and Chinese uses 招牌 instead of mixing 招牌/标识. The Welcome image description now follows the selected language. Still AI self-review, not native-speaker approval.

The reproducible corrections are in `tools/reviewed-copy.mjs` and `tools/korean-copy.mjs`; generated evidence is `core/data/src/main/assets/content/review.json`. Export preserves source card IDs and commercial-rights restrictions.

## Limits

No further obvious textual issue was found in this pass; this is not a guarantee of perfect native fluency. Audio pronunciation has not been listened to and approved. On-device clipping, TalkBack pronunciation, timing and locale rendering remain pending. Automated checks verify completeness, hashes, placeholders and metadata, not linguistic correctness.

## Deferred/out-of-scope work

- Phone-connected tests are paused at the user's request; compilation is not device execution.
- Native-speaker review is excluded by user decision, replaced by this documented self-review for local development.
- Play publication is excluded. Release checks still reject unapproved assets; no bypass, signing or upload is performed.
