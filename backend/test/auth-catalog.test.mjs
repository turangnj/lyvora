import assert from 'node:assert/strict';
import test from 'node:test';
import { AuthService } from '../src/auth.mjs';
import { AudiusService } from '../src/audius.mjs';

test('registers, hashes credentials, logs in and verifies session token', async () => {
  const auth = new AuthService({ secret: 'test-secret' });
  const created = await auth.register({ name: 'Lyvora User', email: 'USER@example.com', password: 'strong-pass' });
  assert.equal(created.user.email, 'user@example.com');
  assert.ok(!JSON.stringify([...auth.users.values()]).includes('strong-pass'));
  const loggedIn = await auth.login({ email: 'user@example.com', password: 'strong-pass' });
  assert.equal(auth.verify(loggedIn.token).email, 'user@example.com');
  await assert.rejects(() => auth.login({ email: 'user@example.com', password: 'wrong-pass' }), { status: 401 });
});

test('normalizes and caches Audius tracks with artwork and stream URL', async () => {
  let calls = 0;
  const service = new AudiusService({ fetchImpl: async () => {
    calls++;
    return new Response(JSON.stringify({ data: [{ id: 'abc', title: 'Signal', duration: 180, user: { id: 'u1', name: 'Nova' }, artwork: { '480x480': 'https://images.test/cover.jpg' } }] }));
  } });
  const first = await service.trending(10);
  const second = await service.trending(10);
  assert.equal(first[0].artwork, 'https://images.test/cover.jpg');
  assert.match(first[0].streamUrl, /tracks\/abc\/stream/);
  assert.deepEqual(second, first);
  assert.equal(calls, 1);
});
