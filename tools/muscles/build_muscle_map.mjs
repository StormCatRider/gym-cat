/*
 PLAIN-ENGLISH GUIDE — tools/muscles/build_muscle_map.mjs
 Turns the free body drawing "react-native-body-highlighter" (MIT license, by Hicham ELABBASSI)
 into app/src/main/assets/muscle_map.txt, the file the app draws.
   1. reads the 4 figures (man / woman × front / back);
   2. gives each piece one of Gym Cat's 18 muscles (or "REST": hands, feet, head… / "HAIR");
   3. cuts the shoulder in two where the original has one piece (front or rear + side);
   4. puts all figures at the same height (1000) and centers them.
 Each line of the result:  FIGURE|MUSCLE|path     and     FIGURE|BOX|width height
 You only need this to change the drawing. How to run it (Node 18+), from an empty folder:
   npm i react-native-body-highlighter@3.2.0 svgpath svg-path-bounds polygon-clipping
   node <repo>/tools/muscles/build_muscle_map.mjs  <repo>/app/src/main/assets/muscle_map.txt
*/
import fs from 'fs'; import path from 'path'; import { createRequire } from 'module';
const req = createRequire(path.join(process.cwd(), 'x.js'));
const svgpath = req('svgpath'), bounds = req('svg-path-bounds');
const pcm = req('polygon-clipping'), clip = pcm.default ?? pcm;
const SRC = path.join(process.cwd(), 'node_modules/react-native-body-highlighter/dist/');
const out = process.argv[2];

const FIGS = [
  ['MALE_FRONT', 'bodyFront', 'SvgMaleWrapper', 0], ['MALE_BACK', 'bodyBack', 'SvgMaleWrapper', 1],
  ['FEMALE_FRONT', 'bodyFemaleFront', 'SvgFemaleWrapper', 0], ['FEMALE_BACK', 'bodyFemaleBack', 'SvgFemaleWrapper', 1],
];
const SAME = { chest: 'CHEST', obliques: 'OBLIQUES', abs: 'ABS', biceps: 'BICEPS', triceps: 'TRICEPS', trapezius: 'TRAPS',
  adductors: 'ADDUCTORS', quadriceps: 'QUADS', calves: 'CALVES', forearm: 'FOREARMS', 'lower-back': 'LOWER_BACK',
  gluteal: 'GLUTES', hamstring: 'HAMSTRINGS', hair: 'HAIR' };

// Absolute commands only, no arcs → easy and safe for Android's path reader.
const clean = d => svgpath(d).abs().unarc().unshort().abs();

/** Curves → many short straight lines (needed to cut a shape). */
function polygon(d) {
  const pts = []; let x = 0, y = 0;
  clean(d).iterate(s => {
    const [c, ...n] = s;
    if (c === 'M' || c === 'L') { pts.push([n[0], n[1]]); [x, y] = n; }
    else if (c === 'H') { x = n[0]; pts.push([x, y]); } else if (c === 'V') { y = n[0]; pts.push([x, y]); }
    else if (c === 'C' || c === 'Q') {
      const p = [[x, y]]; for (let i = 0; i < n.length; i += 2) p.push([n[i], n[i + 1]]);
      for (let k = 1; k <= 8; k++) {
        const t = k / 8; let q = p;                                  // de Casteljau
        while (q.length > 1) q = q.slice(1).map((b, i) => [q[i][0] + (b[0] - q[i][0]) * t, q[i][1] + (b[1] - q[i][1]) * t]);
        pts.push(q[0]);
      }
      [x, y] = n.slice(-2);
    }
  });
  return [[...pts, pts[0]]];
}

/** Cuts a shoulder in [outer, inner] along the line a→b (0..1 inside its box, for the LEFT side), leaving a gap. */
function cut(d, side, a, b, gap) {
  const [x0, y0, x1, y1] = bounds(clean(d).toString()), w = x1 - x0, h = y1 - y0, m = side === 'right';
  const P = ([u, v]) => [m ? x1 - u * w : x0 + u * w, y0 + v * h];
  const A = P(a), B = P(b), L = Math.hypot(B[0] - A[0], B[1] - A[1]), dir = [(B[0] - A[0]) / L, (B[1] - A[1]) / L];
  let nrm = [dir[1], -dir[0]]; if ((nrm[0] < 0) !== !m) nrm = nrm.map(v => -v);   // points to the outside of the body
  const far = (s, off) => [A[0] + dir[0] * s + nrm[0] * off, A[1] + dir[1] * s + nrm[1] * off];
  const half = k => [[far(-900, k * gap / 2), far(900, k * gap / 2), far(900, k * 900), far(-900, k * 900), far(-900, k * gap / 2)]];
  return [1, -1].map(k => clip.intersection(polygon(d), half(k)).map(p => 'M' + p[0].slice(0, -1).map(q => q.join(' ')).join('L') + 'Z').join(''));
}

const lines = [];
for (const [fig, file, wrap, n] of FIGS) {
  const parts = req(SRC + 'assets/' + file + '.js')[file], back = fig.endsWith('BACK');
  const outline = [...fs.readFileSync(SRC + 'components/' + wrap + '.js', 'utf8').matchAll(/ d="([^"]+)"/g)][n][1];
  const items = [['BODY', outline]];
  for (const { slug, path: sides } of parts) for (const [side, list] of Object.entries(sides)) for (const d of list) {
    const b = bounds(clean(d).toString());
    if (slug === 'upper-back') items.push([b[3] - b[1] > 120 ? 'LATS' : 'UPPER_BACK', d]);
    else if (slug === 'deltoids') {
      const inner = back ? 'REAR_DELTS' : 'FRONT_DELTS';
      if (list.length === 2) items.push([d === list.slice().sort((p, q) => out1(p, side) - out1(q, side))[0] ? 'SIDE_DELTS' : inner, d]);
      else { const [o, i] = back ? cut(d, side, [0.42, 0], [0.30, 1], 6) : cut(d, side, [0.62, 0], [0.10, 0.80], 6);
             items.push(['SIDE_DELTS', o], [inner, i]); }
    } else items.push([SAME[slug] ?? 'REST', d]);
  }
  const all = items.map(i => bounds(clean(i[1]).toString()));
  const X0 = Math.min(...all.map(b => b[0])), X1 = Math.max(...all.map(b => b[2])), Y0 = Math.min(...all.map(b => b[1])), Y1 = Math.max(...all.map(b => b[3]));
  const k = 1000 / (Y1 - Y0), W = 540, ob = all[0], cx = (ob[0] + ob[2]) / 2;
  if ((X1 - X0) * k > W) throw Error(fig + ' wider than the box');
  lines.push(`${fig}|BOX|${W} 1000`);
  for (const [m, d] of items) lines.push(`${fig}|${m}|` + clean(d).translate(-cx, -Y0).scale(k).translate(W / 2, 0).round(1).toString());
}
/** How far from the middle a piece is (smaller = more to the outside, for sorting). */
function out1(d, side) { const b = bounds(clean(d).toString()); return side === 'left' ? b[0] : -b[2]; }
fs.writeFileSync(out, '# Body drawing for the muscle map. Made by tools/muscles/build_muscle_map.mjs\n# Based on react-native-body-highlighter 3.2.0, Copyright (c) 2022 ELABBASSI Hicham, MIT License (assets/licenses/muscle_map_LICENSE.txt)\n' + lines.join('\n') + '\n');
console.log(lines.length, 'lines', fs.statSync(out).size, 'bytes');
