import { mkdir, writeFile } from "node:fs/promises";
import path from "node:path";

const apiKey = process.env.TYPECAST_API_KEY;
if (!apiKey) throw new Error("TYPECAST_API_KEY is required");

const voiceId = process.env.TYPECAST_VOICE_ID || "tc_60e5426de8b95f1d3000d7b5";
const outputDir = path.resolve("assets/audio/typecast");
const entries = [
  ["myeongdong", "명동"],
  ["hongdae", "홍대입구"],
  ["seongsu", "성수동"],
  ["ikseondong", "익선동"],
  ["bukchon", "북촌한옥마을"],
  ["gyeongbokgung", "경복궁"],
  ["gwangjang-market", "광장시장"],
  ["namsan-tower", "남산서울타워"],
  ["hangang-park", "한강공원"],
  ["dongdaemun", "동대문"],
  ["insadong", "인사동"],
  ["haeundae", "해운대"],
  ["gamcheon", "감천문화마을"],
  ["jeonju-hanok", "전주한옥마을"],
  ["jeju-olle", "제주올레길"],
  ["cafe", "카페"],
  ["photo-zone", "포토존"],
  ["jontong-market", "전통시장"],
  ["tourist-info-new", "관광안내소"],
  ["luggage-storage", "짐보관"],
];

await mkdir(outputDir, { recursive: true });

for (const [id, text] of entries) {
  const response = await fetch("https://api.typecast.ai/v1/text-to-speech", {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
      "X-API-KEY": apiKey,
    },
    body: JSON.stringify({
      voice_id: voiceId,
      text,
      model: "ssfm-v30",
      output: { audio_format: "mp3", audio_tempo: 0.92 },
    }),
  });

  if (!response.ok) {
    const message = await response.text();
    throw new Error(`${id}: Typecast ${response.status} ${message.slice(0, 300)}`);
  }

  const bytes = Buffer.from(await response.arrayBuffer());
  await writeFile(path.join(outputDir, `${id}.mp3`), bytes);
  console.log(`${id}: ${bytes.length} bytes`);
}

