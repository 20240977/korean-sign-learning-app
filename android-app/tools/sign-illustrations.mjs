// Code-drawn sign illustrations for the expansion cards (960x720, Korean text only).
// Usage: node tools/sign-illustrations.mjs <html-output-dir>
// Then render with tools/render-sign-illustrations.ps1 (headless Chrome -> PNG -> JPEG).
import fs from 'node:fs';
import path from 'node:path';
import { expansionCards } from './expansion-cards.mjs';

const font = "'Malgun Gothic','Noto Sans KR',sans-serif";
const emoji = "'Segoe UI Emoji','Noto Color Emoji',sans-serif";

const base = `*{box-sizing:border-box;margin:0;padding:0}
html,body{width:960px;height:720px;overflow:hidden;font-family:${font}}
.scene{position:relative;width:960px;height:720px;overflow:hidden}
.pict{font-family:${emoji};line-height:1}
.shadow{box-shadow:0 18px 40px rgba(0,0,0,.35)}
div,span{white-space:nowrap}`;

// Grey facade, upper windows and a glass shop front shared by every storefront card.
function facade(inner) {
  return `<div class="scene" style="background:linear-gradient(#bcd3e6 0 18%,#c9c3b8 18%)">
  <div style="position:absolute;inset:130px 0 0;background:repeating-linear-gradient(90deg,#cfc8bd 0 118px,#c4bdb1 118px 120px),#cfc8bd"></div>
  ${[60, 300, 540, 780].map(x => `<div style="position:absolute;left:${x}px;top:22px;width:130px;height:90px;background:linear-gradient(160deg,#9fb8cc,#6d8aa3);border:6px solid #8d877d"></div>`).join('')}
  <div style="position:absolute;left:0;right:0;top:470px;height:180px;background:linear-gradient(#2c3a44,#46596a);border-top:10px solid #5d5a55"></div>
  ${[30, 270, 510, 750].map(x => `<div style="position:absolute;left:${x}px;top:490px;width:200px;height:150px;background:linear-gradient(170deg,rgba(255,255,255,.35),rgba(170,200,220,.15) 40%,rgba(255,240,200,.25));border:5px solid #6b6e70"></div>`).join('')}
  <div style="position:absolute;left:0;right:0;top:650px;bottom:0;background:repeating-linear-gradient(90deg,#9a958c 0 78px,#8b867e 78px 80px)"></div>
  ${inner}</div>`;
}

const styles = {
  storefront: (k, c, p) => facade(`<div class="shadow" style="position:absolute;left:70px;right:70px;top:170px;height:250px;border-radius:22px;background:linear-gradient(${c},${shade(c, -25)});border:10px solid #f4f4f4;display:flex;align-items:center;justify-content:center;gap:40px">
    <div class="pict" style="width:160px;height:160px;border-radius:50%;background:#fff;display:flex;align-items:center;justify-content:center;font-size:96px;color:${c}">${p}</div>
    <div style="color:#fff;font-weight:800;font-size:${size(k, 150, 560)}px;letter-spacing:4px;text-shadow:0 4px 0 rgba(0,0,0,.25)">${k}</div></div>`),
  'wall-plate': (k, c, p) => `<div class="scene" style="background:linear-gradient(#efe5d3 0 66%,#7a5c2e 66% 70%,#a07a46 70%)">
    <div class="shadow" style="position:absolute;left:180px;right:180px;top:120px;height:230px;border-radius:14px;background:linear-gradient(135deg,#d9d9d9,#a9a9a9 45%,#e8e8e8);display:flex;align-items:center;justify-content:center;gap:34px;border:4px solid #8a8a8a">
      <span class="pict" style="font-size:110px">${p}</span><span style="font-size:${size(k, 140, 420)}px;font-weight:800;color:${c}">${k}</span></div>
    <div style="position:absolute;left:120px;right:120px;top:500px;height:220px;background:linear-gradient(#5b4220,#3e2d16);border-top:14px solid #c9a46a"></div></div>`,
  'tourist-brown': (k, c, p) => `<div class="scene" style="background:linear-gradient(#a9d2ef,#e4f1f8 60%,#7aa36b 60%)">
    ${[90, 230, 700, 820].map(x => `<div style="position:absolute;left:${x}px;top:250px;width:120px;height:200px;border-radius:50%;background:#4f8a46"></div>`).join('')}
    <div style="position:absolute;left:465px;top:300px;width:30px;height:420px;background:linear-gradient(90deg,#777,#bbb,#777)"></div>
    <div class="shadow" style="position:absolute;left:150px;right:150px;top:110px;height:230px;background:${c};border:8px solid #fff;border-radius:10px;display:flex;align-items:center;justify-content:center;gap:40px">
      <span class="pict" style="font-size:100px;filter:grayscale(1) brightness(3)">${p}</span><span style="color:#fff;font-size:${size(k, 120, 330)}px;font-weight:800">${k}</span><span style="color:#fff;font-size:100px;font-weight:900">→</span></div></div>`,
  'window-banner': (k, c, p) => facade(`<div class="shadow" style="position:absolute;left:120px;right:120px;top:160px;height:330px;background:${c};border-radius:8px;transform:rotate(-3deg);display:flex;flex-direction:column;align-items:center;justify-content:center">
    <div style="color:#fff;font-size:${size(k, 220, 600)}px;font-weight:900;letter-spacing:20px">${k}</div>
    <div style="color:#ffe14d;font-size:110px;font-weight:900">30~50${p}</div></div>`),
  'door-hanger': (k, c) => door(`<div style="position:absolute;left:330px;top:110px;width:300px;height:10px"></div>
    <div style="position:absolute;left:478px;top:120px;width:4px;height:110px;background:#888;transform:rotate(25deg);transform-origin:top"></div>
    <div style="position:absolute;left:478px;top:120px;width:4px;height:110px;background:#888;transform:rotate(-25deg);transform-origin:top"></div>
    <div class="shadow" style="position:absolute;left:310px;top:215px;width:340px;height:200px;background:#fff;border:10px solid ${c};border-radius:16px;display:flex;align-items:center;justify-content:center"><span style="font-size:${size(k, 130, 300)}px;font-weight:900;color:${c}">${k}</span></div>`),
  prohibit: (k, c, p) => plate('#ffffff', '#222', k, `<div style="position:relative;width:250px;height:250px;border-radius:50%;border:26px solid ${c};display:flex;align-items:center;justify-content:center;background:#fff">
      <span class="pict" style="font-size:120px">${p}</span><div style="position:absolute;width:26px;height:250px;background:${c};transform:rotate(45deg)"></div></div>`, c),
  warning: (k, c, p) => plate(c, '#111', k, `<div style="width:0;height:0;border-left:150px solid transparent;border-right:150px solid transparent;border-bottom:260px solid #111;position:relative">
      <div style="position:absolute;left:-118px;top:40px;width:0;height:0;border-left:118px solid transparent;border-right:118px solid transparent;border-bottom:205px solid ${c}"></div>
      <span class="pict" style="position:absolute;left:-60px;top:105px;width:120px;text-align:center;font-size:${p === '!' ? '120px;font-family:Arial;font-weight:900;top:90px' : '96px'}">${p}</span></div>`, '#111'),
  danger: (k, c, p) => `<div class="scene" style="background:repeating-linear-gradient(0deg,#8f8f8f 0 60px,#858585 60px 62px)">
    <div class="shadow" style="position:absolute;left:150px;right:150px;top:90px;bottom:90px;background:#fff;border:10px solid #111;border-radius:12px;overflow:hidden">
      <div style="height:210px;background:${c};display:flex;align-items:center;justify-content:center;gap:30px"><span class="pict" style="font-size:110px">${p}</span><span style="color:#fff;font-size:${size(k, 150, 360)}px;font-weight:900">${k}</span></div>
      <div class="pict" style="height:220px;display:flex;align-items:center;justify-content:center;font-size:150px">⚡</div><div style="height:40px;background:repeating-linear-gradient(45deg,#111 0 30px,#f2c200 30px 60px)"></div></div></div>`,
  'fire-info': (k, c, p) => `<div class="scene" style="background:linear-gradient(#e9e6df 0 80%,#b9b2a4 80%)">
    <div class="shadow" style="position:absolute;left:250px;right:250px;top:70px;height:200px;background:${c};border-radius:12px;display:flex;align-items:center;justify-content:center;gap:24px"><span class="pict" style="font-size:100px">${p}</span><span style="color:#fff;font-size:${size(k, 130, 300)}px;font-weight:900">${k}</span></div>
    <div style="position:absolute;left:420px;top:330px;width:120px;height:250px;border-radius:40px 40px 18px 18px;background:linear-gradient(90deg,#9e1c18,#e2382f,#9e1c18)"></div>
    <div style="position:absolute;left:440px;top:300px;width:80px;height:50px;background:#222;border-radius:8px"></div></div>`,
  'safe-info': (k, c, p) => plate(c, '#fff', k, `<div style="width:260px;height:260px;border-radius:24px;background:#fff;display:flex;align-items:center;justify-content:center"><span class="pict" style="font-size:150px;color:${c};font-family:Arial,${emoji};font-weight:900">${p}</span></div>`, '#fff'),
  'floor-sticker': (k, c, p) => `<div class="scene" style="background:linear-gradient(#d8d3c8,#a39d92)">
    <div style="position:absolute;left:0;right:0;top:300px;height:40px;background:#6d675e"></div>
    <div style="position:absolute;left:120px;right:120px;top:380px;height:270px;transform:perspective(600px) rotateX(38deg);background:repeating-linear-gradient(45deg,#111 0 40px,${c} 40px 80px);display:flex;align-items:center;justify-content:center">
      <div style="background:${c};padding:20px 50px;display:flex;align-items:center;gap:20px"><span class="pict" style="font-size:90px">${p}</span><span style="font-size:${size(k, 130, 480)}px;font-weight:900;color:#111">${k}</span></div></div></div>`,
  road: (k, c, p) => `<div class="scene" style="background:linear-gradient(#b3d6f2,#e8f3fa 55%,#8d8d8d 55% 75%,#6f6f6f 75%)">
    <div style="position:absolute;left:0;right:0;top:560px;height:60px;background:repeating-linear-gradient(90deg,#fff 0 70px,transparent 70px 120px)"></div>
    <div style="position:absolute;left:465px;top:330px;width:30px;height:390px;background:linear-gradient(90deg,#777,#ccc,#777)"></div>
    <div class="shadow" style="position:absolute;left:200px;right:200px;top:60px;height:300px;background:${c};border:10px solid #fff;outline:6px solid ${c === '#f2c200' ? '#d0312d' : c};border-radius:16px;display:flex;flex-direction:column;align-items:center;justify-content:center;gap:10px">
      <span class="pict" style="font-size:120px">${p}</span><span style="font-size:${size(k, 100, 500)}px;font-weight:900;color:${c === '#f2c200' ? '#111' : '#fff'}">${k}</span></div></div>`,
  construction: (k, c, p) => `<div class="scene" style="background:linear-gradient(#cfe1ee 0 50%,#9b9488 50%)">
    <div style="position:absolute;left:60px;right:60px;top:430px;height:110px;background:repeating-linear-gradient(-45deg,#111 0 50px,${c} 50px 100px);border-radius:10px"></div>
    <div style="position:absolute;left:120px;top:540px;width:30px;height:150px;background:#555"></div><div style="position:absolute;right:120px;top:540px;width:30px;height:150px;background:#555"></div>
    <div class="shadow" style="position:absolute;left:220px;right:220px;top:100px;height:290px;background:${c};border:12px solid #111;border-radius:14px;display:flex;flex-direction:column;align-items:center;justify-content:center"><span class="pict" style="font-size:110px">${p}</span><span style="font-size:${size(k, 150, 440)}px;font-weight:900;color:#111">${k}</span></div></div>`,
  door: (k, c, p) => door(`<div class="shadow" style="position:absolute;left:280px;top:210px;width:400px;height:170px;background:#fff;border-radius:85px;border:8px solid ${c};display:flex;align-items:center;justify-content:center;gap:14px"><span style="font-size:${size(k, 90, 260)}px;font-weight:900;color:${c}">${k}</span><span style="font-size:64px;font-weight:900;color:${c}">${p}</span></div>
    <div style="position:absolute;left:640px;top:400px;width:22px;height:200px;border-radius:11px;background:linear-gradient(90deg,#888,#eee,#888)"></div>`),
};

function plate(bg, fg, k, symbol, textColor) {
  return `<div class="scene" style="background:repeating-linear-gradient(0deg,#d9d4ca 0 90px,#cfc9be 90px 92px)">
    <div class="shadow" style="position:absolute;left:230px;right:230px;top:40px;bottom:40px;background:${bg};border:8px solid #333;border-radius:16px;display:flex;flex-direction:column;align-items:center;justify-content:center;gap:34px">
      ${symbol}<div style="font-size:${size(k, 110, 430)}px;font-weight:900;color:${textColor ?? fg}">${k}</div></div></div>`;
}

function door(inner) {
  return `<div class="scene" style="background:linear-gradient(90deg,#6b6e70 0 22%,#d4d0c8 22% 78%,#6b6e70 78%)">
    <div style="position:absolute;left:250px;right:250px;top:30px;bottom:0;border:14px solid #3d4246;background:linear-gradient(160deg,rgba(210,230,240,.9),rgba(160,190,205,.85) 50%,rgba(220,235,240,.9))"></div>
    ${inner}</div>`;
}

// Fit text to the available width (Korean glyphs are roughly square).
function size(text, max, width) { return Math.min(max, Math.floor(width / Math.max(1, [...text].length) / 1.05)); }
function shade(hex, percent) {
  const n = parseInt(hex.slice(1), 16), f = v => Math.max(0, Math.min(255, Math.round(v * (100 + percent) / 100)));
  return `#${[n >> 16, (n >> 8) & 255, n & 255].map(v => f(v).toString(16).padStart(2, '0')).join('')}`;
}

export function illustration([id, , korean, , , , , , , , , style, colour, pictogram]) {
  const render = styles[style];
  if (!render) throw new Error(`Unknown illustration style ${style} for ${id}`);
  return `<!doctype html><html lang="ko"><head><meta charset="utf-8"><style>${base}</style></head><body>${render(korean, colour, pictogram)}</body></html>`;
}

if (process.argv[2]) {
  fs.mkdirSync(process.argv[2], { recursive: true });
  for (const card of expansionCards) fs.writeFileSync(path.join(process.argv[2], `${card[0]}.html`), illustration(card));
  console.log(`Wrote ${expansionCards.length} sign illustration pages to ${process.argv[2]}`);
}
