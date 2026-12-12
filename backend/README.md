# LYVORA Lyrics Gateway

A dependency-free Node.js gateway between LYVORA and LRCLIB.

## Endpoints

- `GET /health`
- `GET /v1/metrics`
- `GET /v1/lyrics?track=...&artist=...&album=...&duration=...`

## Reliability features

- bounded TTL/LRU response cache;
- short negative-result cache;
- concurrent request coalescing;
- upstream timeout and normalized errors;
- LRCLIB `429`/`Retry-After` propagation;
- malformed/poisoned lyrics rejection;
- healthy-candidate search fallback scored by artist, duration, and synchronized-lyrics availability;
- strict input validation and compact normalized responses;
- no third-party runtime dependencies.

Run tests with `node --test` and start with `node src/server.mjs`. Set `PORT` to override the default port `8787`.
