# Scripts, styles and pages in the browser

Write addresses plainly: `js/gemp-016/hallUi.js`, never `hallUi.js?v=20261225-a`. There is nothing to do when a file changes.

How a browser has the current file (`WebRequestHandler`):

- Every script, style, page and include is sent with `Cache-Control: no-cache` and an `ETag`. `no-cache` lets the browser
  keep the file, but it must ask each time whether its copy is still good, and sends the `ETag` of that copy.
- The `ETag` is a hash of the bytes that were sent. The same content gets the answer 304 with no body, also after a
  restart or a new checkout; other content is sent.
- This is true for each address, so includes, files that scripts load, and old addresses with `?v=` need nothing special.

Not covered:

- Pictures, sound, fonts and WebAssembly are kept for six months (`Expires`). Give a changed one a new name.
- `/js/swccg-auth.js` is not in this repository. nginx serves it without `Cache-Control`, so its address keeps a version.

`WebFilesTests` refuses version strings. A branch from before this change brings them back; after merging it, run

    python3 tools/strip-versions.py --merge

It also settles the conflicts that were only about version strings.
