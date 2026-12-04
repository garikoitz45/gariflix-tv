const fs = require('fs');
const path = require('path');
const src = path.resolve(__dirname, '../../apps/web/out');
const dest = path.resolve(__dirname, '../renderer');
if (!fs.existsSync(src)) throw new Error(`Next export not found: ${src}`);
fs.rmSync(dest, { recursive: true, force: true });
fs.cpSync(src, dest, { recursive: true });
console.log(`Renderer copied to ${dest}`);
