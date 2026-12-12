import assert from 'node:assert/strict';
import test from 'node:test';
import { once } from 'node:events';
import { LyricsService } from '../src/lrclib.mjs';
import { createServer } from '../src/server.mjs';

const payload = { id: 7, trackName: 'Event Horizon', artistName: 'Nova Vale', plainLyrics: 'A complete lyric line that is long enough to be useful\nAnother complete line for validation and display', syncedLyrics: '[00:01.00]A complete lyric line\n[00:04.00]Another complete line\n[00:08.00]Final complete line' };

test('deduplicates concurrent upstream requests and caches results', async () => {
  let calls = 0;
  const service = new LyricsService({ fetchImpl: async () => { calls++; await new Promise(r => setTimeout(r, 10)); return new Response(JSON.stringify(payload)); } });
  const query = { track: 'Event Horizon', artist: 'Nova Vale', duration: 228 };
  const [first, second] = await Promise.all([service.find(query), service.find(query)]);
  assert.equal(first.id, 7);
  assert.equal(second.id, 7);
  await service.find(query);
  assert.equal(calls, 1);
  assert.equal(service.stats.hits, 1);
});

test('validates requests and returns normalized lyrics', async () => {
  const service = new LyricsService({ fetchImpl: async () => new Response(JSON.stringify(payload)) });
  const server = createServer({ service });
  server.listen(0, '127.0.0.1');
  await once(server, 'listening');
  const { port } = server.address();
  const invalid = await fetch(`http://127.0.0.1:${port}/v1/lyrics?track=x`);
  assert.equal(invalid.status, 400);
  const valid = await fetch(`http://127.0.0.1:${port}/v1/lyrics?track=Event%20Horizon&artist=Nova%20Vale&duration=228`);
  assert.equal(valid.status, 200);
  assert.match((await valid.json()).data.syncedLyrics, /Final complete line/);
  server.close();
});

test('rejects poisoned exact result and selects a healthy search candidate', async () => {
  const healthy = { ...payload, id: 9, duration: 228 };
  let calls = 0;
  const service = new LyricsService({ fetchImpl: async url => {
    calls++;
    return new Response(JSON.stringify(url.includes('/api/search') ? [healthy] : { ...payload, plainLyrics: 'probe', syncedLyrics: '[00:00.00]probe' }));
  } });
  const result = await service.find({ track: 'Event Horizon', artist: 'Nova Vale', duration: 228 });
  assert.equal(result.id, 9);
  assert.equal(calls, 2);
});
