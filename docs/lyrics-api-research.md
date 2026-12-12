# LYVORA — Lyrics API research

Research date: 2026-10-19

## Recommendation

Use **LRCLIB** for the first backend prototype.

- Free and open source (MIT-licensed server implementation).
- Public API does not require an API key.
- Returns plain lyrics, line-synchronized LRC lyrics, and newer word-level `lyricsfile` data when available.
- Supports exact lookup using title, artist, album, and duration.
- Public database dumps and self-hosting are possible.

Base URL: `https://lrclib.net`

Recommended request:

```http
GET /api/get?track_name={title}&artist_name={artist}&album_name={album}&duration={seconds}
User-Agent: LYVORA/0.1 (contact@example.com)
```

Important implementation rules:

- Send the required identifying `User-Agent`, `X-User-Agent`, or `Lrclib-Client` header.
- Cache successful matches locally.
- Respect `429` and its `Retry-After` header.
- Send batch requests sequentially with a 200–500 ms delay.
- Prefer title + artist + album + duration matching; duration improves accuracy substantially.

## Reality check

There is no credible, legally safe, completely free API that guarantees lyrics for “hundreds of millions” of commercial tracks. Lyrics are copyrighted separately from recordings. Large licensed catalogs normally require a commercial agreement.

LRCLIB is excellent for an MVP, but it cannot promise complete catalog coverage or production-grade commercial lyrics rights. Before a public commercial launch, legal/licensing review is required.

## Alternatives

- **Musixmatch**: the strongest licensed commercial direction and a very large catalog, but not a free/open-source unlimited solution.
- **Genius**: useful song and annotation metadata, but the official API does not provide a clean full-lyrics endpoint suitable for this use case.
- **lyrics.ovh**: free and open-source wrapper, but it scrapes third-party lyric sites; reliability and licensing risk make it unsuitable as LYVORA's primary production source.

## Sources

- LRCLIB API documentation: https://lrclib.net/docs
- LRCLIB open-source server: https://github.com/tranxuanthang/lrclib
- LRCLIB database dumps: https://lrclib.net/db-dumps
- Musixmatch developer documentation: https://developer.musixmatch.com/documentation
- Genius API documentation: https://docs.genius.com/
- lyrics.ovh source: https://github.com/NTag/lyrics.ovh
