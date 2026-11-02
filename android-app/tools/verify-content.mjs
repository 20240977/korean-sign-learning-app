import fs from 'node:fs';
import path from 'node:path';
import { createHash } from 'node:crypto';
import { fileURLToPath } from 'node:url';
import { spawnSync } from 'node:child_process';

export function validatePack(manifest, locales, rights, read, release = false) {
  const errors = [];
  const demand = (valid, message) => { if (!valid) errors.push(message); };
  const placeholders = text => [...new Set(text.match(/\{[a-zA-Z]+}/g) ?? [])].sort().join(',');
  try {
    const ui = Object.fromEntries(['en','ko','ja','zh-Hans'].map(locale =>
      [locale, JSON.parse(read(`ui/${locale}.json`).toString('utf8'))]));
    const sourceKeys = Object.keys(ui.en).sort();
    demand(sourceKeys.length > 0, 'empty UI copy');
    for (const [locale, entries] of Object.entries(ui)) {
      demand(JSON.stringify(Object.keys(entries).sort()) === JSON.stringify(sourceKeys), `UI key mismatch: ${locale}`);
      for (const [key, value] of Object.entries(entries)) {
        demand(typeof value === 'string' && value.trim().length > 0, `empty UI translation: ${locale}:${key}`);
        if (typeof value === 'string') {
          demand(placeholders(key) === placeholders(value), `UI placeholder mismatch: ${locale}:${key}`);
        }
      }
    }
  } catch (error) { errors.push(`unreadable UI copy: ${error.message}`); }
  demand(manifest.schemaVersion === 1, 'unsupported schema');
  demand(Number.isSafeInteger(manifest.contentVersion) && manifest.contentVersion > 0, 'invalid version');
  demand(JSON.stringify([...(manifest.locales ?? [])].sort())===JSON.stringify(['en','ja','ko','zh-Hans']), 'invalid locale registry');
  demand(Array.isArray(manifest.cards) && manifest.cards.length === 100, 'expected 100 cards');
  const ids = new Set(), orders = new Set(), counts = {}, files = [];
  for (const card of manifest.cards ?? []) {
    demand(/^[a-z0-9]+(?:-[a-z0-9]+)*$/.test(card.id) && !ids.has(card.id), `duplicate/invalid ID: ${card.id}`);
    ids.add(card.id);
    demand(Number.isInteger(card.sortOrder) && card.sortOrder >= 0 && !orders.has(card.sortOrder), `invalid sort order: ${card.id}`);
    orders.add(card.sortOrder);
    demand(Boolean(card.korean?.trim() && card.romanization?.trim()), `empty card: ${card.id}`);
    counts[card.categoryId] = (counts[card.categoryId] ?? 0) + 1;
    demand(card.audio?.length > 0, `no audio: ${card.id}`);
    const providers = new Set();
    for (const audio of card.audio ?? []) {
      demand(['LEGACY','TYPECAST','GEMINI'].includes(audio.provider) && !providers.has(audio.provider), `invalid provider: ${card.id}`);
      providers.add(audio.provider);
    }
    for (const [kind, asset] of [['image',card.image], ...(card.audio ?? []).map(a=>['audio',a])]) {
      if (!asset || !/^(images|audio)\/[a-z0-9/.-]+$/.test(asset.path) || asset.path.split('/').includes('..')) {
        errors.push(`unsafe asset path: ${card.id}`); continue;
      }
      files.push(asset.path);
      try {
        const bytes = read(asset.path);
        demand(bytes.length > 0 && bytes.length === asset.bytes, `size mismatch: ${asset.path}`);
        demand(createHash('sha256').update(bytes).digest('hex') === asset.sha256, `hash mismatch: ${asset.path}`);
        if (kind === 'image') demand(bytes[0]===255 && bytes[1]===216 && bytes.at(-2)===255 && bytes.at(-1)===217, `invalid JPEG: ${asset.path}`);
        else if (asset.mimeType === 'audio/wav') {
          demand(bytes.length > 44 && bytes.toString('ascii',0,4)==='RIFF' && bytes.toString('ascii',8,12)==='WAVE', `invalid WAV: ${asset.path}`);
          demand(bytes.length >= 8 && bytes.readUInt32LE(4)+8 === bytes.length, `truncated WAV: ${asset.path}`);
        } else {
          demand(asset.mimeType === 'audio/mpeg', `unknown audio MIME: ${asset.path}`);
          const id3 = bytes.toString('ascii',0,3)==='ID3';
          const frame = bytes[0]===255 && (bytes[1]&224)===224;
          demand(bytes.length > 100 && (id3 || frame), `invalid MP3: ${asset.path}`);
        }
      } catch (error) { errors.push(`unreadable asset: ${asset.path}: ${error.message}`); }
    }
    for (const locale of ['en','ko','ja','zh-Hans']) {
      const copy = locales[locale]?.cards?.[card.id];
      demand(Boolean(copy?.meaning?.trim() && copy?.explanation?.trim()), `missing translation ${locale}:${card.id}`);
      if (release) demand(copy?.reviewStatus==='APPROVED', `unapproved translation ${locale}:${card.id}`);
    }
  }
  for (const [category,count] of Object.entries({TRANSPORT:20,FOOD:20,STAY:20,DAILY:20,SAFETY:20})) {
    demand(counts[category]===count, `category count: ${category}`);
  }
  demand(Object.keys(counts).length===5, 'unknown category');
  for (const locale of ['en','ko','ja','zh-Hans']) {
    demand(Object.keys(locales[locale]?.cards ?? {}).length===100, `locale count: ${locale}`);
    if (release) demand(locales[locale]?.reviewStatus==='APPROVED', `unapproved locale: ${locale}`);
  }
  const byPath = new Map((rights.assets ?? []).map(a=>[a.path,a]));
  demand(byPath.size===(rights.assets ?? []).length, 'duplicate rights entry');
  for (const file of files) {
    demand(byPath.has(file), `missing rights entry: ${file}`);
    if (release) demand(byPath.get(file)?.status==='APPROVED' && byPath.get(file)?.evidence, `unapproved rights: ${file}`);
  }
  if (release) demand(manifest.developmentOnly===false, 'development-only content cannot ship');
  return errors;
}

if (process.argv[1] && path.resolve(process.argv[1])===fileURLToPath(import.meta.url)) {
  const tools = path.dirname(fileURLToPath(import.meta.url));
  const root = path.resolve(tools,'../core/data/src/main/assets/content');
  const json = file=>JSON.parse(fs.readFileSync(path.join(root,file),'utf8'));
  const manifest = json('manifest.json');
  const locales = Object.fromEntries(['en','ko','ja','zh-Hans'].map(l=>[l,json(`locales/${l}.json`)]));
  const errors = validatePack(manifest,locales,json('rights/manifest.json'),p=>fs.readFileSync(path.join(root,p)),process.argv.includes('--release'));
  if (errors.length) { console.error(errors.join('\n')); process.exit(1); }
  const java = process.env.JAVA_HOME ? path.join(process.env.JAVA_HOME,'bin','java') : 'java';
  const decoded = spawnSync(java,[path.join(tools,'DecodeImages.java'),...manifest.cards.map(c=>path.join(root,c.image.path))],{encoding:'utf8'});
  if (decoded.status!==0) throw new Error(`Image decode failed: ${decoded.error?.message ?? decoded.stderr}`);
  console.log(decoded.stdout.trim());
  console.log(`Verified ${manifest.cards.length} cards, 400 translations, ${manifest.cards.flatMap(c=>c.audio).length} audio files (${process.argv.includes('--release')?'release':'development'}).`);
}
