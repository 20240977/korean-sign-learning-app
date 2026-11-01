import { readFileSync, mkdirSync, writeFileSync } from 'node:fs';
import { dirname } from 'node:path';

const [input, output] = process.argv.slice(2);
if (!input || !output) throw new Error('Usage: node audit-dependencies.mjs runtime-dependencies.tsv report.json');
const packages = readFileSync(input, 'utf8').trim().split(/\r?\n/).map(line => {
  const [name, version] = line.split('\t');
  if (!name || !version) throw new Error('Invalid dependency row');
  return { package: { ecosystem: 'Maven', name }, version };
});
const response = await fetch('https://api.osv.dev/v1/querybatch', {
  method: 'POST', headers: { 'Content-Type': 'application/json' },
  body: JSON.stringify({ queries: packages }), signal: AbortSignal.timeout(60000),
});
if (!response.ok) throw new Error(`OSV query failed: ${response.status}`);
const data = await response.json();
if (data.results?.length !== packages.length) throw new Error('Incomplete OSV response');
if (data.results.some(result => result.next_page_token)) throw new Error('Paginated OSV result requires follow-up; not a pass');
const findings = data.results.flatMap((result, index) => (result.vulns ?? []).map(v => ({ ...packages[index], id: v.id })));
const advisories = [];
for (const id of [...new Set(findings.map(v => v.id))]) {
  const result = await fetch(`https://api.osv.dev/v1/vulns/${encodeURIComponent(id)}`, { signal: AbortSignal.timeout(30000) });
  if (!result.ok) throw new Error(`Advisory lookup failed: ${id}`);
  advisories.push(await result.json());
}
mkdirSync(dirname(output), { recursive: true });
writeFileSync(output, JSON.stringify({ checkedAt: new Date().toISOString(), source: 'https://api.osv.dev', packages, findings, advisories }, null, 2));
console.log(`Checked ${packages.length} resolved Maven packages; ${findings.length} advisory matches. Report: ${output}`);
if (findings.length) process.exitCode = 1;
