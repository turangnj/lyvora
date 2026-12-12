import { TtlLruCache } from './cache.mjs';

const normalize = value => value.trim().toLocaleLowerCase('en-US').replace(/\s+/g, ' ');

export class LyricsService {
  constructor({
    fetchImpl = fetch,
    upstream = 'https://lrclib.net',
    userAgent = 'LYVORA/0.1 (development)',
    cache = new TtlLruCache(),
    negativeTtlMs = 300_000,
    timeoutMs = 6000
  } = {}) {
    this.fetchImpl = fetchImpl;
    this.upstream = upstream;
    this.userAgent = userAgent;
    this.cache = cache;
    this.negativeTtlMs = negativeTtlMs;
    this.timeoutMs = timeoutMs;
    this.inflight = new Map();
    this.stats = { hits: 0, misses: 0, upstream: 0, errors: 0 };
  }

  key(query) {
    return [query.track, query.artist, query.album ?? '', Math.round(query.duration ?? 0)]
      .map(value => normalize(String(value))).join('|');
  }

  async find(query) {
    const key = this.key(query);
    const cached = this.cache.get(key);
    if (cached !== undefined) {
      this.stats.hits++;
      return cached;
    }
    this.stats.misses++;
    if (this.inflight.has(key)) return this.inflight.get(key);
    const request = this.fetchLyrics(query).finally(() => this.inflight.delete(key));
    this.inflight.set(key, request);
    return request;
  }

  async fetchLyrics(query) {
    this.stats.upstream++;
    const params = new URLSearchParams({ track_name: query.track, artist_name: query.artist });
    if (query.album) params.set('album_name', query.album);
    if (query.duration) params.set('duration', String(query.duration));
    const controller = new AbortController();
    const timeout = setTimeout(() => controller.abort(), this.timeoutMs);
    let response;
    try {
      response = await this.fetchImpl(`${this.upstream}/api/get?${params}`, {
        headers: { 'User-Agent': this.userAgent, Accept: 'application/json' },
        signal: controller.signal
      });
    } catch (error) {
      this.stats.errors++;
      throw Object.assign(new Error(error.name === 'AbortError' ? 'Lyrics provider timed out' : 'Lyrics provider unavailable'), { status: 503 });
    } finally {
      clearTimeout(timeout);
    }

    if (response.status === 404) {
      this.cache.set(this.key(query), null, this.negativeTtlMs);
      return null;
    }
    if (response.status === 429) {
      const retryAfter = Number(response.headers.get('retry-after') || 2);
      throw Object.assign(new Error('Lyrics provider rate limited'), { status: 503, retryAfter });
    }
    if (!response.ok) {
      this.stats.errors++;
      throw Object.assign(new Error('Lyrics provider error'), { status: 502 });
    }

    let raw = await response.json();
    if (!this.isUsable(raw)) raw = await this.searchFallback(query);
    if (!raw) {
      this.cache.set(this.key(query), null, this.negativeTtlMs);
      return null;
    }
    const result = this.normalizeResult(raw, query);
    this.cache.set(this.key(query), result);
    return result;
  }

  isUsable(raw) {
    if (raw?.instrumental) return true;
    const plain = raw?.plainLyrics?.trim() ?? '';
    const synced = raw?.syncedLyrics?.trim() ?? '';
    return plain.length >= 80 || (synced.length >= 100 && synced.split('\n').length >= 3);
  }

  async searchFallback(query) {
    const params = new URLSearchParams({ track_name: query.track, artist_name: query.artist });
    const response = await this.fetchImpl(`${this.upstream}/api/search?${params}`, {
      headers: { 'User-Agent': this.userAgent, Accept: 'application/json' }
    });
    if (!response.ok) return null;
    const candidates = (await response.json()).filter(candidate => this.isUsable(candidate));
    const artist = normalize(query.artist);
    return candidates.sort((a, b) => {
      const score = candidate => {
        const candidateArtist = normalize(candidate.artistName ?? '');
        const artistScore = candidateArtist === artist ? 100 : candidateArtist.includes(artist) ? 50 : 0;
        const durationScore = query.duration ? Math.max(0, 20 - Math.abs(Number(candidate.duration) - query.duration)) : 0;
        const syncedScore = candidate.syncedLyrics ? 10 : 0;
        return artistScore + durationScore + syncedScore;
      };
      return score(b) - score(a);
    })[0] ?? null;
  }

  normalizeResult(raw, query) {
    const result = {
      id: raw.id,
      trackName: raw.trackName ?? raw.name ?? query.track,
      artistName: raw.artistName ?? query.artist,
      albumName: raw.albumName ?? query.album ?? '',
      duration: raw.duration ?? query.duration ?? 0,
      instrumental: Boolean(raw.instrumental),
      plainLyrics: raw.plainLyrics ?? null,
      syncedLyrics: raw.syncedLyrics ?? null,
      source: 'LRCLIB'
    };
    return result;
  }
}
