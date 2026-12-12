import http from 'node:http';
import { pathToFileURL } from 'node:url';
import { LyricsService } from './lrclib.mjs';
import { AudiusService } from './audius.mjs';
import { AuthService } from './auth.mjs';
import path from 'node:path';

const json = (response, status, body, headers = {}) => {
  response.writeHead(status, {
    'content-type': 'application/json; charset=utf-8',
    'cache-control': status === 200 ? 'public, max-age=300, stale-while-revalidate=86400' : 'no-store',
    'access-control-allow-origin': '*',
    ...headers
  });
  response.end(JSON.stringify(body));
};

const readJson = async request => {
  let body = '';
  for await (const chunk of request) {
    body += chunk;
    if (body.length > 32_768) throw Object.assign(new Error('Request body too large.'), { status: 413 });
  }
  try { return JSON.parse(body || '{}'); } catch { throw Object.assign(new Error('Invalid JSON.'), { status: 400 }); }
};

export function createServer({ service = new LyricsService(), catalog = new AudiusService(), auth = new AuthService({ file: path.resolve('data/users.json') }), now = () => Date.now() } = {}) {
  const startedAt = now();
  return http.createServer(async (request, response) => {
    const url = new URL(request.url, `http://${request.headers.host || 'localhost'}`);
    if (request.method === 'OPTIONS') {
      response.writeHead(204, { 'access-control-allow-origin': '*', 'access-control-allow-methods': 'GET,POST,OPTIONS', 'access-control-allow-headers': 'content-type,authorization' });
      return response.end();
    }
    if (request.method === 'GET' && url.pathname === '/health') {
      return json(response, 200, { status: 'ok', uptimeSeconds: Math.floor((now() - startedAt) / 1000), cacheEntries: service.cache.size });
    }
    if (request.method === 'GET' && url.pathname === '/v1/metrics') {
      return json(response, 200, { ...service.stats, cacheEntries: service.cache.size });
    }
    if (request.method === 'POST' && (url.pathname === '/v1/auth/register' || url.pathname === '/v1/auth/login')) {
      try {
        const body = await readJson(request);
        const session = url.pathname.endsWith('register') ? await auth.register(body) : await auth.login(body);
        return json(response, url.pathname.endsWith('register') ? 201 : 200, { data: session });
      } catch (error) { return json(response, error.status || 500, { error: error.message }); }
    }
    if (request.method === 'GET' && url.pathname === '/v1/catalog/trending') {
      try { return json(response, 200, { data: await catalog.trending(Math.min(Number(url.searchParams.get('limit')) || 20, 50)) }); }
      catch (error) { return json(response, error.status || 500, { error: error.message }); }
    }
    if (request.method === 'GET' && url.pathname === '/v1/catalog/search') {
      const query = url.searchParams.get('q')?.trim() ?? '';
      if (query.length < 2) return json(response, 400, { error: 'Search query must contain at least 2 characters.' });
      try { return json(response, 200, { data: await catalog.search(query) }); }
      catch (error) { return json(response, error.status || 500, { error: error.message }); }
    }
    if (request.method === 'GET' && url.pathname === '/v1/catalog/collections') {
      try { return json(response, 200, { data: await catalog.playlists() }); }
      catch (error) { return json(response, error.status || 500, { error: error.message }); }
    }
    const collectionMatch = url.pathname.match(/^\/v1\/catalog\/collections\/([A-Za-z0-9_-]+)\/tracks$/);
    if (request.method === 'GET' && collectionMatch) {
      try { return json(response, 200, { data: await catalog.playlistTracks(collectionMatch[1]) }); }
      catch (error) { return json(response, error.status || 500, { error: error.message }); }
    }
    if (request.method !== 'GET' || url.pathname !== '/v1/lyrics') {
      return json(response, 404, { error: 'Not found' });
    }

    const query = {
      track: url.searchParams.get('track')?.trim() ?? '',
      artist: url.searchParams.get('artist')?.trim() ?? '',
      album: url.searchParams.get('album')?.trim() || undefined,
      duration: url.searchParams.has('duration') ? Number(url.searchParams.get('duration')) : undefined
    };
    if (!query.track || !query.artist || query.track.length > 200 || query.artist.length > 200 ||
        (query.duration !== undefined && (!Number.isFinite(query.duration) || query.duration < 1 || query.duration > 3600))) {
      return json(response, 400, { error: 'Valid track and artist are required; duration must be 1–3600 seconds.' });
    }

    try {
      const lyrics = await service.find(query);
      if (!lyrics) return json(response, 404, { error: 'Lyrics not found' });
      return json(response, 200, { data: lyrics });
    } catch (error) {
      return json(response, error.status || 500, { error: error.message }, error.retryAfter ? { 'retry-after': String(error.retryAfter) } : {});
    }
  });
}

if (import.meta.url === pathToFileURL(process.argv[1]).href) {
  const port = Number(process.env.PORT || 8787);
  createServer().listen(port, '0.0.0.0', () => console.log(`LYVORA lyrics gateway listening on http://0.0.0.0:${port}`));
}
