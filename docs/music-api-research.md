# Music API research

Reviewed: 17 October 2026

## Recommendation: Audius

Audius is the best fit for LYVORA's first functional prototype.

- Public REST API for tracks, users, playlists, search, and trending content
- Official stream endpoint: `GET /v1/tracks/{track_id}/stream`
- Most read-only endpoints work without credentials; an API key raises rate limits
- Designed for third-party music players and discovery products
- Open Music License exists for participating/licensed material

Suggested integration sequence:

1. Use `GET /v1/tracks/trending` for Home.
2. Use `GET /v1/tracks/search?query=` for Explore.
3. Resolve artwork returned by the track payload for cards and ambient colors.
4. Pass `/tracks/{id}/stream` to Android Media3.
5. Keep local favorites and history in Room until accounts are added.

Official references:

- https://docs.audius.co/api/
- https://docs.audius.co/
- https://audius.org/open-music-license.pdf

## Secondary option: Jamendo

Jamendo exposes a catalog of roughly half a million tracks with search, radios, and stream URLs. It requires a client ID. Download availability varies per track through `audiodownload_allowed`. Commercial use and subscription monetization must be checked against Jamendo's licensing terms rather than inferred from API access.

Official references:

- https://developer.jamendo.com/v3.0/docs
- https://developer.jamendo.com/v3.0/tracks

## Not suitable as LYVORA's primary catalog

### Spotify Web API

Spotify is useful for metadata and account-linked experiences, but it does not grant LYVORA an unrestricted full-track catalog. The preview field is nullable/deprecated, preview clips cannot form a standalone service, and Spotify content cannot be downloaded.

Reference: https://developer.spotify.com/documentation/web-api/reference/get-track

### Apple iTunes Search API

The API returns metadata, artwork, and 30-second previews, but Apple documents these as promotional assets used near a store badge—not as an entertainment streaming catalog.

Reference: https://developer.apple.com/library/archive/documentation/AudioVideo/Conceptual/iTuneSearchAPI/

## Product implication

The free API solves the prototype catalog, not the complete Spotify-scale business model. A commercial service with mainstream label music, offline downloads, ads, and paid subscriptions needs direct catalog/licensing agreements or an approved licensed provider.
