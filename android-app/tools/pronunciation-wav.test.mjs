import test from 'node:test';
import assert from 'node:assert/strict';
import { readFileSync } from 'node:fs';
import { padPronunciationWav } from './pronunciation-wav.mjs';

test('padding preserves every original speech sample and adds exact silent frames', () => {
  const header = Buffer.alloc(44);
  header.write('RIFF'); header.writeUInt32LE(40, 4); header.write('WAVEfmt ', 8);
  header.writeUInt32LE(16, 16); header.writeUInt16LE(1, 20); header.writeUInt16LE(1, 22);
  header.writeUInt32LE(16000, 24); header.writeUInt32LE(32000, 28);
  header.writeUInt16LE(2, 32); header.writeUInt16LE(16, 34); header.write('data', 36); header.writeUInt32LE(4, 40);
  const speech = Buffer.from([23, 45, 67, 89]);
  const result = padPronunciationWav(Buffer.concat([header, speech]));
  assert.equal(result.length, 48 + 12800);
  assert.equal(result.readUInt32LE(4), result.length - 8);
  assert.equal(result.readUInt32LE(40), 12804);
  assert.deepEqual(result.subarray(44, 8044), Buffer.alloc(8000));
  assert.deepEqual(result.subarray(8044, 8048), speech);
  assert.deepEqual(result.subarray(8048), Buffer.alloc(4800));
  assert.throws(() => padPronunciationWav(Buffer.from('not wav')));
});

test('packaged pharmacy has output-device lead-in and a silent tail', () => {
  const wav = readFileSync(new URL('../core/data/src/main/assets/content/audio/legacy/pharmacy.wav', import.meta.url));
  const data = wav.indexOf(Buffer.from('data')) + 8;
  assert.equal(wav.toString('ascii', 0, 4), 'RIFF');
  assert.equal(wav.toString('ascii', 8, 12), 'WAVE');
  assert.ok(wav.length > 50_000, 'new Korean pronunciation should contain the full utterance and pauses');
  assert.deepEqual(wav.subarray(data, data + 25_600), Buffer.alloc(25_600));
  let tailPeak = 0;
  for (let offset = wav.length - 16_000; offset < wav.length; offset += 2) {
    tailPeak = Math.max(tailPeak, Math.abs(wav.readInt16LE(offset)));
  }
  assert.ok(tailPeak <= 100, `trailing pause is too loud: ${tailPeak}`);
});
