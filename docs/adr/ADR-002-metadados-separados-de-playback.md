# ADR-002 — Metadados separados de playback
**Status:** aceita. Catálogo (TMDB/mock) só descreve títulos; disponibilidade vem de provedores (`ContentProvider`) e o player só recebe descritores validados pela `PlaybackPolicy`. Implementado em `core/domain` (`DetailsUseCase`, `PlaybackService`) e coberto por testes (RF03).
