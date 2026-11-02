import fs from 'node:fs';
import path from 'node:path';
import vm from 'node:vm';
import { createHash } from 'node:crypto';
import { fileURLToPath } from 'node:url';
import { additionalCards } from './additional-cards.mjs';
import { expansionCards } from './expansion-cards.mjs';
import { koreanCardExplanations, koreanUiCopy } from './korean-copy.mjs';
import { uiCopy } from './ui-copy.mjs';
import { cardCorrections, contentReview, reviewedUiCopy } from './reviewed-copy.mjs';

const android = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..');
const root = path.resolve(android, '..');
const destination = path.join(android, 'core/data/src/main/assets/content');
const html = fs.readFileSync(path.join(root, 'korean-sign-learning-prototype.html'), 'utf8');
const start = html.indexOf('const IMAGES=');
const end = html.indexOf('const defaults=', start);
if (start < 0 || end < 0) throw new Error('Unsupported prototype layout');
// Evaluate only the data declaration segment, without DOM, filesystem or network APIs.
const source = vm.runInNewContext(html.slice(start, end) +
  ';({cards,CARD_TEXT,OFFLINE_AUDIO,FOOD_AUDIO,TRANSPORT_AUDIO,I18N})', Object.create(null), { timeout: 3000 });
const sha256 = bytes => createHash('sha256').update(bytes).digest('hex');
const locales = { en: {}, ja: {}, 'zh-Hans': {}, ko: {} };
const rights = [];
function saveAsset(relative, bytes, origin) {
  const target = path.join(destination, relative);
  fs.mkdirSync(path.dirname(target), { recursive: true });
  fs.writeFileSync(target, bytes);
  rights.push({ path: relative, source: origin, status: 'UNVERIFIED', evidence: null });
  return { path: relative, sha256: sha256(bytes), bytes: bytes.length };
}
function dataAsset(relative, uri, origin) {
  const match = /^data:([^;]+);base64,([A-Za-z0-9+/=\r\n]+)$/.exec(uri);
  if (!match) throw new Error(`Not an embedded asset: ${relative}`);
  const original = Buffer.from(match[2], 'base64');
  return { ...saveAsset(relative, original, origin), mimeType: match[1] };
}
function translation(id, locale, meaning, explanation) {
  if (!meaning || !explanation) throw new Error(`Missing ${locale} translation: ${id}`);
  locales[locale][id] = { meaning, explanation, ...cardCorrections[id]?.[locale], reviewStatus: contentReview.status };
}
const cards = source.cards.map((card, sortOrder) => {
  const camel = card.id.replace(/-([a-z])/g, (_, c) => c.toUpperCase());
  const audio = source.TRANSPORT_AUDIO[camel] || source.FOOD_AUDIO[camel] || source.OFFLINE_AUDIO[card.id];
  if (!audio) throw new Error(`Missing legacy audio: ${card.id}`);
  const extension = audio.startsWith('data:audio/wav;') ? 'wav' : 'mp3';
  translation(card.id, 'en', card.en, card.note);
  translation(card.id, 'ko', card.ko, koreanCardExplanations[card.id]);
  for (const [locale, key] of [['ja','ja'],['zh-Hans','zh']]) {
    const copy = source.CARD_TEXT[card.id]?.[key];
    translation(card.id, locale, copy?.[0], copy?.[1]);
  }
  const image = dataAsset(`images/${card.id}.jpg`, card.image, `prototype:${card.id}`);
  const replacement = card.id === 'pharmacy' ? path.join(root, 'assets/audio/korean/pharmacy.wav') : null;
  const pronunciation = replacement
    ? { ...saveAsset(`audio/legacy/${card.id}.wav`, fs.readFileSync(replacement), 'assets/audio/korean/pharmacy.wav'), mimeType: 'audio/wav' }
    : dataAsset(`audio/legacy/${card.id}.${extension}`, audio, `prototype:${card.id}`);
  return { id: card.id, korean: card.ko, romanization: card.roman, categoryId: card.catId.toUpperCase(), sortOrder,
    image,
    audio: [{ provider: 'LEGACY', ...pronunciation }] };
});
for (const [id,korean,romanization,en,note,ja,jaNote,zh,zhNote] of additionalCards) {
  const imageId = id === 'tourist-info-new' ? 'tourist-info' : id;
  const imageSource = `assets/generated/travel/${imageId}.jpg`;
  const image = { ...saveAsset(`images/${id}.jpg`, fs.readFileSync(path.join(root, imageSource)), imageSource), mimeType: 'image/jpeg' };
  const audio = [];
  for (const [provider,extension,mimeType] of [['TYPECAST','mp3','audio/mpeg'],['GEMINI','wav','audio/wav']]) {
    const origin = `assets/audio/${provider.toLowerCase()}/${id}.${extension}`;
    if (fs.existsSync(path.join(root, origin))) audio.push({ provider, mimeType,
      ...saveAsset(`audio/${provider.toLowerCase()}/${id}.${extension}`, fs.readFileSync(path.join(root, origin)), origin) });
  }
  translation(id,'en',en,note); translation(id,'ja',ja,jaNote); translation(id,'zh-Hans',zh,zhNote);
  translation(id,'ko',korean, koreanCardExplanations[id]);
  cards.push({ id,korean,romanization,categoryId: ['cafe','jontong-market','luggage-storage'].includes(id) ? 'DAILY' : 'STAY',
    sortOrder: cards.length,image,audio });
}
for (const [id,categoryId,korean,romanization,en,note,ja,jaNote,zh,zhNote,koNote] of expansionCards) {
  const imageSource = `assets/generated/travel/${id}.jpg`;
  const audioSource = `assets/audio/korean/${id}.wav`;
  const image = { ...saveAsset(`images/${id}.jpg`, fs.readFileSync(path.join(root, imageSource)), imageSource), mimeType: 'image/jpeg' };
  const legacy = { provider: 'LEGACY', mimeType: 'audio/wav',
    ...saveAsset(`audio/legacy/${id}.wav`, fs.readFileSync(path.join(root, audioSource)), audioSource) };
  translation(id,'en',en,note); translation(id,'ja',ja,jaNote); translation(id,'zh-Hans',zh,zhNote);
  translation(id,'ko',korean,koNote);
  cards.push({ id,korean,romanization,categoryId,sortOrder: cards.length,image,audio: [legacy] });
}
function json(relative, value) {
  const target = path.join(destination,relative);
  fs.mkdirSync(path.dirname(target),{recursive:true});
  fs.writeFileSync(target,JSON.stringify(value,null,2)+'\n');
}
json('manifest.json',{ schemaVersion:1,contentVersion:contentReview.contentVersion,developmentOnly:true,
  sourceHash:sha256(Buffer.from(html)),locales:Object.keys(locales),cards });
for(const [locale,entries] of Object.entries(locales)) json(`locales/${locale}.json`,{locale,reviewStatus:contentReview.status,cards:entries});
for (const [locale,sourceLocale,index] of [['en','en',0],['ja','ja',1],['zh-Hans','zh',2]]) {
  const entries = Object.fromEntries(Object.entries(source.I18N.en).map(([key,en])=>[en,source.I18N[sourceLocale][key] ?? en]));
  for (const row of uiCopy) entries[row[0]] = row[index];
  for (const row of reviewedUiCopy) entries[row[0]] = row[index];
  delete entries['Development preview · translations not yet reviewed'];
  delete entries['Translations and commercial asset rights are awaiting review. Not for distribution.'];
  json(`ui/${locale}.json`,entries);
}
const koreanUiSources = [
  ...Object.values(source.I18N.en),
  ...uiCopy.map(row => row[0]),
  ...reviewedUiCopy.map(row => row[0]),
];
const koreanUi = {};
for (const english of koreanUiSources) {
  if (!Object.hasOwn(koreanUiCopy, english)) throw new Error(`Missing Korean UI translation: ${english}`);
  koreanUi[english] = koreanUiCopy[english];
}
delete koreanUi['Development preview · translations not yet reviewed'];
delete koreanUi['Translations and commercial asset rights are awaiting review. Not for distribution.'];
json('ui/ko.json', koreanUi);
json('rights/manifest.json',{status:'UNVERIFIED',assets:rights});
json('review.json', contentReview);
json('source-map.json',cards.map(card=>({id:card.id,source:source.cards.some(c=>c.id===card.id)?'HTML':expansionCards.some(c=>c[0]===card.id)?'Expansion 2026-11-02':'SRS section 5.2',categoryId:card.categoryId})));
console.log(`Exported ${cards.length} AI self-reviewed development cards. Commercial rights remain unverified.`);
