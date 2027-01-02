# The 3D table

The third way to see a game, beside Classic and Art: the cards lie on a table in space, and my hand is a fan in front of it.
It is chosen in Settings, under Display, with the button beside the chat's tabs, or with `?view=3d`. For 2 to 8
players, on a computer and on a phone.

## How it is made

It is the Art table with another middle. Questions, dialogs, menus, chat, clocks, hotkeys, the enlarged card and what a click
does are the Art table's own code, so the 3D table cannot answer a question differently.

| File (`js/gemp-016/table/`) | What it does |
|---|---|
| `table3dLayout.js` | Says where everything lies, as plain numbers. Any number of players. No page, no WebGL: tested with Node (`table3dTests.js`) |
| `table3dScene.js` | Draws that plan with Three.js, moves the camera, says which card is under the mouse. Knows nothing of the game |
| `table3dView.js` | `Table3dView extends TableView`: joins the two to the page |
| `gameViews.js` | Loads these files when somebody first asks for 3D, and shows another table when 3D cannot be shown |

Every card on the table also has an element on the page, without a look of its own, where the card is. The keyboard goes to
it, a screen reader reads it, and whatever asks "where is this card" finds it.

- **Many players:** the seats of a side stand in several rows, and so do the players at a location. `Table3dLayout.plan` tries
  how many rows and takes what shows the largest cards. A click on a player's name goes to their side of the table.
- **Which way cards face:** all face me. `Table3dLayout.OPPONENTS_FACE_THEMSELVES = true` turns the opponent's around.
- **Rooms** (#2018): `Rooms` in `table3dScene.js` has the convention hall and the kitchen; the others are in `table3dRooms.js`, loaded when somebody
  chooses one of them. Everything is made there, no picture is loaded. `Kit` puts a room's things together into a few shapes and keeps the light
  in their colors. What is higher than the table belongs to a wall (`wall: "n"`), which is left out while the camera is behind it. Nothing may
  move, and the cards must stay the brightest thing. `roomPicker.js` is the choice (the 3D table's Display, the free table's menu): the account and the
  browser remember it, nobody else sees it, and one that is not bought can be looked at until the menu closes.
- **Another room:** an entry there with the id that `looks.json` has; then `tools/paint-room-pictures.py` for the shop's picture.
- **Keepsakes** (#2016): `keepsake` in the same file, at the left end of their owner's edge (`layKeepsakes`).

## What keeps it light

- Who does not use it loads nothing of it. Who does loads about 150 KB once (compressed).
- A frame is drawn only when something changes. A table where nothing moves costs the graphics card nothing.
- All cards share one shape. Their edges, shadows and glows are one draw call each. No lights, no shadow maps.
- A table mat that a player bought (docs/credits.md, "Looks") is one picture of 15 to 50 KB, loaded once. Without one nothing is loaded.
- Cards use the small pictures (200 pixels). The whole scan is used only for the cards that are large on the screen, at most
  24 (8 on a phone). Pictures nobody shows are given back, all but the last 30.
- Leaving 3D gives back everything. "Simple graphics" takes all movement away.

`tools/table-3d-check.py` checks this in a browser, for every change on GitHub.

## Pictures of other addresses

WebGL takes a picture of another address only when that server allows it (`Access-Control-Allow-Origin`). On Play the pictures
come from swccg.com itself. `wiki.swccg.com` only redirects to `swccg.com/wiki/images`, without that permission, so the scene
asks `swccg.com` directly. The Test server is another address: swccg.com has to allow `https://test.swccg.com` for `/cards/` and
`/wiki/images/`. The card backs come with GEMP (`images/cardback-light.jpg`, `-dark.jpg`). A picture that does not come is replaced by the card's name.

## The hand as a fan

`TableLayout.fan` says how large the cards are, how far they overlap and how much they are turned; it never scrolls. The 3D and the
Art table show it unless it is turned off under Display, each for itself. The Classic table shows it when it is turned on in the
Settings tab (`NormalCardGroup.layoutFan`). A hand with a large card keeps its usual lines.

## Three.js

`js/three/three-r188-table.min.js` holds only the parts used here. To make it again, in an empty folder, with the export list
at the top of `table3dScene.js` (every `THREE.` name) in `entry.js`:

    npm install three@0.188.0 esbuild
    npx esbuild entry.js --bundle --minify --format=esm --target=es2020 --legal-comments=none --outfile=three-r188-table.min.js

It is under the MIT license (`LICENSES/three.js-MIT.txt`).
