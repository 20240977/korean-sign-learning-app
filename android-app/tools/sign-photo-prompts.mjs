// Writes docs/SIGN_PHOTO_PROMPTS.md: image-generation prompts for replacing the code-drawn expansion signs with photos.
import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';
import { expansionCards } from './expansion-cards.mjs';

const scenes = {
  storefront: 'a Korean street-level shopfront with a large illuminated signboard above the entrance',
  'wall-plate': 'an indoor hotel lobby wall with a metal sign plate above the reception counter',
  'tourist-brown': 'a brown Korean tourist direction sign on a pole along a city sidewalk',
  'window-banner': 'a Korean shop window with a big red promotional banner',
  'door-hanger': 'a glass shop door with a small hanging sign',
  prohibit: 'a white Korean prohibition sign with a red circle-and-slash pictogram mounted on a wall',
  warning: 'a yellow Korean warning sign with a black triangle pictogram mounted on a wall',
  danger: 'a Korean danger sign with a red header on an industrial wall',
  'fire-info': 'a red Korean fire-equipment sign above a fire extinguisher in a building corridor',
  'safe-info': 'a green Korean safety information sign in a subway station or building corridor',
  'floor-sticker': 'a yellow-and-black floor sticker at the edge of steps in a Korean station',
  road: 'a Korean roadside traffic sign on a pole next to a road',
  construction: 'a Korean construction-site barrier with a yellow sign',
  door: 'a glass entrance door of a Korean building with a sticker on the glass',
};

const fence = '```';
let markdown = `# 새 간판 36장 실사 이미지 생성 프롬프트

코드로 그린 일러스트를 실사 사진으로 바꾸기 위한 프롬프트입니다. ChatGPT 등 이미지 생성 도구에 하나씩 넣어 생성하세요.

## 공통 규칙 (모든 프롬프트에 포함됨)
- 가로 4:3, 실제 한국 거리 사진 같은 자연광 실사
- 간판의 한글이 **정확히** 보여야 함 (오탈자가 있으면 다시 생성)
- 영어·일본어·중국어 글자 없음, 실제 상호·전화번호·로고·워터마크 없음, 얼굴 식별 불가

## 교체 방법
1. 생성한 이미지를 한 폴더에 \`<카드 ID>.png\` 또는 \`.jpg\` 이름으로 저장 (예: \`bank.png\`)
2. PowerShell: \`android-app\\tools\\import-sign-photos.ps1 -InputDirectory <폴더>\` → 960×720 JPEG로 \`assets/generated/travel/\`에 교체
3. \`tools/reviewed-copy.mjs\`의 \`contentVersion\`을 1 올리고 \`node tools/export-content.mjs\`, \`node --test tools/verify-content.test.mjs\` 실행 후 빌드

## 카드별 프롬프트

`;
for (const card of expansionCards) {
  const [id, category, korean, , english] = card;
  const scene = scenes[card[11]];
  markdown += `### ${id} — ${korean} (${english}, ${category})\n${fence}\n` +
    `Photorealistic travel photo, 4:3 landscape, natural daylight, shot in South Korea: ${scene}. ` +
    `The sign shows only the Korean text "${korean}" in clear, correctly spelled Hangul, large and fully visible. ` +
    'No English or other languages, no real brand names, no phone numbers, no logos, no watermark, no identifiable faces. ' +
    `Realistic materials, slight depth of field, the whole sign in frame.\n${fence}\n\n`;
}
const target = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '../docs/SIGN_PHOTO_PROMPTS.md');
fs.writeFileSync(target, markdown);
console.log(`Wrote ${expansionCards.length} prompts to ${target}`);
