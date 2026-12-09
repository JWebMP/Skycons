import test from 'node:test';
import assert from 'node:assert/strict';

const { openFixture, assertCleanLoad, closeBrowser } = await import(process.env.JWEBMP_BROWSER_HARNESS);
const dir = process.env.PLUGIN_DIR;

test.after(closeBrowser);

/** Runs in the page: summarises what a canvas currently shows. */
const SNAPSHOT = () => (id) => {
  const c = document.getElementById(id);
  if (!c) return null;
  const d = c.getContext('2d', { willReadFrequently: true }).getImageData(0, 0, c.width, c.height).data;
  let ink = 0, r = 0, g = 0, b = 0, strong = 0, h = 7, minX = c.width, maxX = -1, minY = c.height, maxY = -1;
  for (let i = 0; i < d.length; i += 4) {
    const a = d[i + 3]; h = (h * 31 + a + d[i]) >>> 0;
    if (a > 8) { ink++; const p = i / 4, x = p % c.width, y = Math.floor(p / c.width); minX = Math.min(minX, x); maxX = Math.max(maxX, x); minY = Math.min(minY, y); maxY = Math.max(maxY, y); }
    if (a > 200) { strong++; r += d[i]; g += d[i + 1]; b += d[i + 2]; }
  }
  return { id, width: c.width, height: c.height, ink, strong, hash: String(h), mean: strong ? [Math.round(r / strong), Math.round(g / strong), Math.round(b / strong)] : null, bbox: ink ? [minX, minY, maxX, maxY] : null };
};
const snap = (page, id) => page.evaluate(`(${SNAPSHOT.toString()})()(${JSON.stringify(id)})`);
const settle = (page, ms = 250) => page.waitForTimeout(ms);

test('every SkyIcon draws its own animated picture on its canvas', async () => {
  const f = await openFixture(dir, 'skycons-all', { jwScript: false });
  try {
    assertCleanLoad(f);
    const ids = await f.page.evaluate(() => [...document.querySelectorAll('#all canvas')].map((c) => c.id));
    assert.equal(ids.length, 10);
    // each name the plugin emits is a drawing function of the loaded package
    const names = await f.page.evaluate(() => ({ list: window.skycons.list.map((o) => o.element.id), fns: ['CLEAR_DAY', 'CLEAR_NIGHT', 'PARTLY_CLOUDY_DAY', 'PARTLY_CLOUDY_NIGHT', 'CLOUDY', 'RAIN', 'SLEET', 'SNOW', 'WIND', 'FOG'].map((n) => typeof Skycons[n]) }));
    assert.deepEqual(names.fns, Array(10).fill('function'));
    assert.deepEqual([...names.list].sort(), [...ids].sort(), 'every canvas must be registered with the shared instance');
    const first = [], second = [];
    for (const id of ids) first.push(await snap(f.page, id));
    await settle(f.page, 400);
    for (const id of ids) second.push(await snap(f.page, id));
    const blank = first.filter((s) => s.ink === 0).map((s) => s.id);
    assert.deepEqual(blank, [], 'blank canvases: ' + blank);
    // all drawn in the default colour: black
    for (const s of first) assert.ok(s.mean && s.mean.every((v) => v < 40), `${s.id} must be drawn in black, mean ${s.mean}`);
    // ten different pictures
    assert.equal(new Set(first.map((s) => s.hash)).size, 10, 'icons must look different from each other');
    // and they animate: the shared instance is playing
    const frozen = first.filter((s, i) => s.hash === second[i].hash).map((s) => s.id);
    assert.deepEqual(frozen, [], 'canvases that did not animate: ' + frozen);
    // the picture stays inside its canvas
    for (const s of first) assert.ok(s.bbox[0] >= 0 && s.bbox[2] < s.width && s.bbox[3] < s.height);
  } finally { await f.close(); }
});

test('each icon is drawn in its own colour option, the page default for the others', async () => {
  const f = await openFixture(dir, 'skycons-colours', { jwScript: false });
  try {
    assertCleanLoad(f);
    const expected = { red: [255, 0, 0], blue: [0, 0, 255], default: [0, 0, 0], green: [0, 128, 0] };
    const wrong = [];
    for (const [id, rgb] of Object.entries(expected)) {
      const s = await snap(f.page, id);
      assert.ok(s.strong > 20, `${id} drew nothing`);
      const off = Math.max(...s.mean.map((v, i) => Math.abs(v - rgb[i])));
      if (off > 12) wrong.push(`${id}: mean colour ${s.mean} expected ${rgb}`);
    }
    assert.deepEqual(wrong, [], 'the colour option of an icon was ignored:\n' + wrong.join('\n'));
    // still true a moment later: animation frames keep each icon's colour
    await settle(f.page, 300);
    for (const [id, rgb] of Object.entries(expected)) {
      const s = await snap(f.page, id);
      assert.ok(Math.max(...s.mean.map((v, i) => Math.abs(v - rgb[i]))) <= 12, `${id} lost its colour while animating: ${s.mean}`);
    }
  } finally { await f.close(); }
});

test('sizes, a missing icon, the resize option and accessibility attributes', async () => {
  const f = await openFixture(dir, 'skycons-variants', { jwScript: false });
  try {
    assertCleanLoad(f);
    const tiny = await snap(f.page, 'tiny'), large = await snap(f.page, 'large');
    assert.deepEqual([tiny.width, tiny.height, large.width, large.height], [16, 16, 200, 200]);
    assert.ok(tiny.ink > 0 && large.ink > 0);
    assert.ok(large.bbox[2] - large.bbox[0] > 100, 'the 200px icon must be drawn large: ' + large.bbox);
    assert.ok(tiny.bbox[2] <= 15 && tiny.bbox[3] <= 15);
    // a canvas without an icon is left blank and breaks nothing (the page loaded cleanly above)
    const missing = await snap(f.page, 'missing');
    assert.equal(missing.ink, 0, 'an icon-less canvas must stay blank');
    assert.equal(await f.page.evaluate(() => window.skycons.list.some((o) => o.element.id === 'missing')), false);
    // the resize option belongs to the shared instance created by the first icon (tiny)
    assert.equal(await f.page.evaluate(() => window.skycons.resizeClear), true);
    // a canvas is exposed to assistive technology only when the page says what it is
    assert.equal(await f.page.getByRole('img', { name: 'Foggy' }).count(), 1);
    assert.equal(await f.page.locator('#decorative').getAttribute('aria-hidden'), 'true');
    const tree = await f.page.locator('body').ariaSnapshot();
    assert.equal((tree.match(/img/g) ?? []).length, 1, 'only the labelled canvas may be an image in the accessibility tree:\n' + tree);
  } finally { await f.close(); }
});

test('the shared instance can be reconfigured and paused after the page rendered', async () => {
  const f = await openFixture(dir, 'skycons-variants', { jwScript: false });
  try {
    assertCleanLoad(f);
    const before = await snap(f.page, 'large');
    await f.page.evaluate(() => window.skycons.set('large', 'rain'));
    const changed = await snap(f.page, 'large');
    assert.notEqual(changed.hash, before.hash, 'changing the icon must change the drawing');
    // pause stops the animation, play resumes it
    await f.page.evaluate(() => window.skycons.pause());
    const a = await snap(f.page, 'large'); await settle(f.page, 200); const b = await snap(f.page, 'large');
    assert.equal(a.hash, b.hash, 'a paused icon must not change');
    await f.page.evaluate(() => window.skycons.play());
    await settle(f.page, 250);
    assert.notEqual((await snap(f.page, 'large')).hash, b.hash, 'a playing icon must animate');
    // removing a canvas from the instance stops drawing it
    await f.page.evaluate(() => window.skycons.remove('large'));
    const c = await snap(f.page, 'large'); await settle(f.page, 200);
    assert.equal((await snap(f.page, 'large')).hash, c.hash);
    assert.deepEqual(f.pageErrors, []);
  } finally { await f.close(); }
});

test('running the page script a second time does not throw and keeps every icon drawn', async () => {
  const f = await openFixture(dir, 'skycons-all', { jwScript: false });
  try {
    assertCleanLoad(f);
    const lengthBefore = await f.page.evaluate(() => window.skycons.list.length);
    await f.page.evaluate(() => { const scripts = [...document.querySelectorAll('script:not([src])')]; scripts.forEach((s) => (0, eval)(s.textContent)); });
    assert.deepEqual(f.pageErrors, []);
    const lengthAfter = await f.page.evaluate(() => window.skycons.list.length);
    assert.equal(lengthBefore, 10);
    assert.ok(lengthAfter >= 10, 'the shared instance must survive');
    await settle(f.page, 100);
    assert.ok((await snap(f.page, 'sky-Rain')).ink > 0);
  } finally { await f.close(); }
});

test('without the skycons script the page fails loudly and the canvases stay blank (regression guard)', async () => {
  const f = await openFixture(dir, 'skycons-all', {
    jwScript: false,
    extraRoutes: { '/node_modules/@foxythemes/skycons/skycons.js': (req, res) => { res.writeHead(404); res.end('gone'); return true; } },
  });
  try {
    assert.ok(f.pageErrors.some((e) => /Skycons is not defined/.test(e)), 'a missing script must surface as a page error: ' + JSON.stringify(f.pageErrors));
    assert.equal((await snap(f.page, 'sky-Rain')).ink, 0);
  } finally { await f.close(); }
});
