# gemp-swccg-frontend

The new Angular front end for SWCCG GEMP ([swccg-guild/work#1460](https://github.com/swccg-guild/work/issues/1460),
Epic [#1458](https://github.com/swccg-guild/work/issues/1458)). It replaces the classic jQuery pages in
`gemp-swccg-async/src/main/web` one page at a time; the classic pages stay as they are until their new version is
ready.

It is adapted from LOTR GEMP's Angular rework,
[PlayersCouncil/gemp-lotr#1124](https://github.com/PlayersCouncil/gemp-lotr/pull/1124) (kermit and tad) and
[#1137](https://github.com/PlayersCouncil/gemp-lotr/pull/1137) (ketura). Files copied from it say so in their first
line.

|                |                                                                                             |
| -------------- | ------------------------------------------------------------------------------------------- |
| URL            | `/gemp-swccg/ng/` (first page: `/gemp-swccg/ng/formats`)                                    |
| Classic client | unchanged at `/gemp-swccg/`                                                                 |
| Build output   | `../gemp-swccg-async/src/main/web/ng/` (gitignored, generated), served as `/gemp-swccg/ng/` |
| Stack          | Angular 22 (standalone components, signals), Vitest, ESLint, Prettier                       |

## Pages

- `formats`: the hall's formats, searchable and grouped by name (the seed of the format picker in #1478). It proves
  the pipeline: build, serving beside the classic pages, the same-origin sign-in cookie and a server call.

The server answers any GET under `/gemp-swccg/ng/` whose last path segment has no extension with `ng/index.html`
(`WebRequestHandler`), so a page's address can be reloaded or linked to. A missing asset is still a 404.

## Building

With Maven (downloads its own Node into `node/`; no system Node needed). The module is only in the build with the
`frontend` profile for now, so the normal build and deploy are unchanged:

```
cd src
mvn -Pfrontend install                           # everything, including the front end's lint, tests and build
mvn -Pfrontend -pl gemp-swccg-frontend install   # just the front end
```

With npm (Node 24.15+ or 22.22+):

```
cd src/gemp-swccg-frontend
npm ci
npm run verify   # lint, typecheck, format check, unit tests
npm run build    # writes ../gemp-swccg-async/src/main/web/ng/
npm start        # dev server on http://localhost:4200/gemp-swccg/ng/, proxying the API to GEMP_SERVER
```

The server reads static files from disk, so a rebuild is served at once, without a restart.

## Code layout

- `src/core/`: state, rules and server calls, no view code.
  - `api/`: `GempHttp` and the interceptors every server call needs (participant, no caching, `ApiError`).
  - `formats/`: reading and grouping the hall's formats.
  - `platform/`: paths, cookies, page location. `session/`: `?participantId=`.
- `src/ui/`: pages and their components. `app/`: the shell and routes. `formats/`: the formats page.
- `src/styles/`: the base look (`app.css`, light and dark). Themes come later (#1482).

## Next

- #1461: parity checks comparing each new page with the classic one (LOTR's approach).
- #1462: the deck builder, ported from gemp-lotr#1124, as the first full page.
