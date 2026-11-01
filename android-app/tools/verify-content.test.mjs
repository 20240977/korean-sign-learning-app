import test from 'node:test';
import assert from 'node:assert/strict';
import fs from 'node:fs';
import { createHash } from 'node:crypto';
import { validatePack } from './verify-content.mjs';
const root = new URL('../core/data/src/main/assets/content/',import.meta.url);
const read = file=>fs.readFileSync(new URL(file,root));
const original = JSON.parse(read('manifest.json'));
const locales = Object.fromEntries(['en','ko','ja','zh-Hans'].map(l=>[l,JSON.parse(read(`locales/${l}.json`))]));
const rights = JSON.parse(read('rights/manifest.json'));
test('complete development pack passes',()=>assert.deepEqual(validatePack(original,locales,rights,read),[]));

test('self-review is recorded without claiming native or rights approval',()=>{
  const review=JSON.parse(read('review.json'));
  assert.equal(review.status,'SELF_REVIEWED');
  assert.equal(review.contentVersion,original.contentVersion);
  for (const locale of Object.values(locales)) {
    assert.equal(locale.reviewStatus,'SELF_REVIEWED');
    assert.ok(Object.values(locale.cards).every(card=>card.reviewStatus==='SELF_REVIEWED'));
  }
  assert.equal(rights.status,'UNVERIFIED');
  assert.equal(original.developmentOnly,true);
});

test('language labels stay recognizable in every UI locale',()=>{
  for (const locale of ['en','ko','ja','zh-Hans']) {
    const ui=JSON.parse(read(`ui/${locale}.json`));
    for (const label of ['EN','한국어','日本語','中文']) assert.equal(ui[label],label);
  }
});

test('Korean UI is complete and does not fall back to English',()=>{
  const english=JSON.parse(read('ui/en.json'));
  const korean=JSON.parse(read('ui/ko.json'));
  assert.deepEqual(Object.keys(korean).sort(),Object.keys(english).sort());
  for (const key of Object.keys(english)) {
    if (['EN','한국어','日本語','中文'].includes(key)) continue;
    assert.notEqual(korean[key],english[key],`untranslated Korean UI: ${key}`);
  }
});

test('user content excludes source implementation notes',()=>{
  for (const locale of Object.values(locales)) {
    for (const card of Object.values(locale.cards)) {
      assert.doesNotMatch(card.explanation,/source card ID|TODO|FIXME/);
    }
  }
});

test('missing UI language fails',()=>assert.ok(validatePack(original,locales,rights,p=>{
  if (p==='ui/ja.json') throw Error('missing');
  return read(p);
}).some(e=>e.includes('unreadable UI copy'))));

test('UI placeholder corruption fails',()=>assert.ok(validatePack(original,locales,rights,p=>{
  if (p!=='ui/ja.json') return read(p);
  const ui=JSON.parse(read(p));
  const key=Object.keys(ui).find(k=>k.includes('{'));
  ui[key]='missing placeholder';
  return Buffer.from(JSON.stringify(ui));
}).some(e=>e.includes('UI placeholder mismatch'))));
test('duplicate ID fails',()=>{const m=structuredClone(original);m.cards[1].id=m.cards[0].id;assert.ok(validatePack(m,locales,rights,read).some(e=>e.includes('duplicate')));});
test('missing file fails',()=>assert.ok(validatePack(original,locales,rights,()=>{throw Error('missing');}).some(e=>e.includes('unreadable'))));
test('zero byte and bad hash fail',()=>assert.ok(validatePack(original,locales,rights,()=>Buffer.alloc(0)).some(e=>e.includes('hash mismatch'))));
test('wrong category totals fail',()=>{const m=structuredClone(original);m.cards[0].categoryId='STAY';assert.ok(validatePack(m,locales,rights,read).some(e=>e.includes('category count')));});
test('missing translation fails',()=>{const l=structuredClone(locales);delete l.ja.cards[original.cards[0].id];assert.ok(validatePack(original,l,rights,read).some(e=>e.includes('missing translation')));});
test('traversal path fails',()=>{const m=structuredClone(original);m.cards[0].image.path='../secret';assert.ok(validatePack(m,locales,rights,read).some(e=>e.includes('unsafe')));});
test('unapproved drafts block release',()=>assert.ok(validatePack(original,locales,rights,read,true).some(e=>e.includes('unapproved'))));
test('corrupt JPEG fails even with matching hash',()=>{
  const m=structuredClone(original), asset=m.cards[0].image, bytes=Buffer.from(read(asset.path));
  bytes[0]=0;asset.sha256=createHash('sha256').update(bytes).digest('hex');
  assert.ok(validatePack(m,locales,rights,p=>p===asset.path?bytes:read(p)).some(e=>e.includes('invalid JPEG')));
});
test('truncated WAV fails even with matching hash',()=>{
  const m=structuredClone(original), asset=m.cards.flatMap(c=>c.audio).find(a=>a.mimeType==='audio/wav');
  const bytes=read(asset.path).subarray(0,60);asset.bytes=bytes.length;asset.sha256=createHash('sha256').update(bytes).digest('hex');
  assert.ok(validatePack(m,locales,rights,p=>p===asset.path?bytes:read(p)).some(e=>e.includes('truncated WAV')));
});
