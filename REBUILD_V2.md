# PARTY X — Rebuild V2

This branch is the clean rebuild track. The existing `main` branch remains the visual and behavior reference until the replacement screens pass build and device checks.

## Non-negotiable UI requirements

- Keep the current PARTY X visual identity: dark navy surfaces, cyan/violet accents, rounded cards, Persian RTL layout, and existing navigation/click/entrance animations.
- Keep the current home-screen composition and game catalog as the reference.
- Do not remove the original implementation until its replacement has parity and has been tested on an Android device.

## Rebuild sequence

1. **Foundation** — shared design tokens, typed destinations, and immutable session/navigation state.
2. **App shell** — one navigation owner, isolated screen lifecycle, and predictable back handling.
3. **Authentication and profile** — independent UI/state/data layers.
4. **Lobby and social pages** — home, private rooms, chat, clans, store, leaderboard, notifications, settings.
5. **Game runtime** — each game isolated from navigation and network polling; deterministic local state first.
6. **Server integration** — repository layer, bounded requests, explicit loading/error states, and reconnect behavior.
7. **Verification** — compile, static checks, then device testing and crash-log review before replacing the current release.

## Current status

- [x] Rebuild branch created without changing `main`.
- [x] Shared palette and typed navigation/session foundation added.
- [ ] New app shell integrated.
- [ ] Screens migrated one by one.
- [ ] Game modules migrated.
- [ ] Server integration migrated.
- [ ] Android device verification completed.

The foundation is deliberately additive: it does not yet replace the running app. No APK from this branch should be described as the completed rebuild.
