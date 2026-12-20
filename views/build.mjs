// Writes the country views (scenes-*.mjs) to app/src/main/assets/views.txt, which the app, the phone app and the site
// read. Run after changing a drawing: `node views/build.mjs` (or `npm run views` in site/). --check fails when the
// file is out of date.
import { readFileSync, writeFileSync } from 'node:fs';
import { pen } from './pen.mjs';
import * as one from './scenes-1.mjs';
import * as two from './scenes-2.mjs';
import { WORDS } from './words.mjs';

/** The order they come round in, one a day: neighbours look unlike each other. */
const ORDER = ['ps', 'ma', 'id', 'sy', 'uz', 'eg', 'my', 'tr', 'sa', 'ir', 'tn', 'ye', 'iq', 'dz'];
const all = { ...one, ...two };
if (ORDER.length !== Object.keys(all).length) throw new Error('every view needs a place in ORDER');
const lines = [];
for (const id of ORDER) lines.push(`# ${[id, ...WORDS[id].flat()].join('|')}`);
for (const id of ORDER) for (const layer of ['far', 'near']) {
  const p = pen();
  all[id][layer](p);
  lines.push(`@ ${id} ${layer}`, ...p.g.lines);
}
const out = new URL('../app/src/main/assets/views.txt', import.meta.url), text = lines.join('\n') + '\n';
if (process.argv.includes('--check')) {
  if (readFileSync(out, 'utf8') !== text) { console.error('views.txt is out of date: run node views/build.mjs'); process.exit(1); }
} else {
  writeFileSync(out, text);
  console.log(`${ORDER.length} views, ${lines.length} lines, ${Math.round(text.length / 1024)} KB`);
}
