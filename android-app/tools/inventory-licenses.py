"""Inventory declared Maven licenses from the exact resolved Gradle cache; no network."""
import json
import sys
import xml.etree.ElementTree as ET
from pathlib import Path

coordinates, output = map(Path, sys.argv[1:3])
cache = Path.home() / '.gradle/caches/modules-2/files-2.1'
ns = {'m': 'http://maven.apache.org/POM/4.0.0'}


def licenses(group, artifact, version, seen=None):
    seen = set() if seen is None else seen
    key = (group, artifact, version)
    if key == ('javax.inject', 'javax.inject', '1'):
        return [{'name': 'Apache License 2.0', 'url': 'https://www.apache.org/licenses/LICENSE-2.0',
                 'evidence': 'https://github.com/javax-inject/javax-inject/blob/master/src/javax/inject/Inject.java'}]
    if key in seen:
        return []
    seen.add(key)
    poms = list((cache / group / artifact / version).glob('*/*.pom'))
    if not poms:
        return []
    root = ET.parse(poms[0]).getroot()
    declared = [{
        'name': node.findtext('m:name', '', ns),
        'url': node.findtext('m:url', '', ns),
    } for node in root.findall('m:licenses/m:license', ns)]
    if declared:
        return declared
    parent = root.find('m:parent', ns)
    if parent is None:
        return []
    return licenses(*(parent.findtext('m:' + field, '', ns)
                      for field in ('groupId', 'artifactId', 'version')), seen=seen)


rows = []
for line in coordinates.read_text().splitlines():
    name, version = line.split('\t')
    group, artifact = name.split(':')
    rows.append({'component': name, 'version': version, 'declaredLicenses': licenses(group, artifact, version)})
missing = [row['component'] for row in rows if not row['declaredLicenses']]
output.parent.mkdir(parents=True, exist_ok=True)
output.write_text(json.dumps({'source': 'Resolved Maven POM metadata and cached parent POMs',
                             'components': rows, 'unresolved': missing}, indent=2, ensure_ascii=False), encoding='utf-8')
print(f'{len(rows)} components; {len(missing)} unresolved license declarations')
if missing:
    print('\n'.join(missing))
    sys.exit(1)
