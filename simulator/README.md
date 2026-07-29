# Smart Home Simulator

React web hardware simulator for the Smart Home Monitoring & Control System — a stand-in for
the physical devices, reading and writing the same Firestore schema the backend uses.

## Setup

```bash
npm install
cp .env.example .env   # fill in real values, never commit .env
```

## Scripts

- `npm run dev` — local dev server
- `npm run build` — production build (`dist/`)
- `npm run test:unit` — component tests, no emulator required
- `npm run test:integration` — hook/context/write-path tests against the real Firestore emulator

## Integration test conventions

All `*.integration.test.{ts,tsx}` files share **one Firestore emulator instance** for the
whole `emulators:exec` run (`npm run test:integration`), not a fresh instance per file. Two
rules keep that safe:

1. **Every fixture ID needs a file-unique prefix.** Firestore paths are shared across every
   integration test file in the run — a bare `floor-1` in two files collides. Existing prefixes:
   `floor-1`/`floor-2` (`useFloors`), `floor-x` (`useDevices`), `ctx-floor-*` (`FirestoreContext`),
   `app-floor-*` (`App`), `wp-floor-*` (`writePath`). Pick your own prefix for new files.
2. **Clean up any real floor/device doc you create, in `afterAll`, child docs before parents.**
   `useFloors` and `FirestoreContext`'s tests query `households/demo-household/floors` (or a
   floor's `devices` subcollection) without per-test scoping — a doc left behind by one file can
   surface in another file's assertions. `deviceWrites.integration.test.ts` for the actual
   pattern, or any file with `afterAll`.

There's no login/signup in this project — `firestore.rules` allows all reads/writes, so
integration tests write fixtures directly with no sign-in step.
