// Keep the original PCM speech intact; allow the output device time to open before speech.
export function padPronunciationWav(input, leadMs = 250, tailMs = 150) {
  if (input.toString('ascii', 0, 4) !== 'RIFF' || input.toString('ascii', 8, 12) !== 'WAVE') throw new Error('Expected WAV');
  let format;
  for (let offset = 12; offset + 8 <= input.length;) {
    const size = input.readUInt32LE(offset + 4);
    if (offset + 8 + size > input.length) throw new Error('Truncated WAV chunk');
    const tag = input.toString('ascii', offset, offset + 4);
    if (tag === 'fmt ') {
      if (size < 16 || input.readUInt16LE(offset + 8) !== 1 || input.readUInt16LE(offset + 22) !== 16) throw new Error('Expected 16-bit PCM');
      format = { rate: input.readUInt32LE(offset + 12), align: input.readUInt16LE(offset + 20) };
    }
    if (tag === 'data') {
      if (!format || format.align <= 0 || size % format.align !== 0) throw new Error('Invalid PCM format');
      const silence = ms => Buffer.alloc(Math.round(format.rate * ms / 1000) * format.align);
      const lead = silence(leadMs), tail = silence(tailMs);
      const output = Buffer.concat([input.subarray(0, offset + 8), lead, input.subarray(offset + 8, offset + 8 + size), tail, input.subarray(offset + 8 + size)]);
      output.writeUInt32LE(size + lead.length + tail.length, offset + 4);
      output.writeUInt32LE(output.length - 8, 4);
      return output;
    }
    offset += 8 + size + size % 2;
  }
  throw new Error('Missing PCM data');
}
