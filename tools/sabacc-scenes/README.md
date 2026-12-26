# How the Sabacc scenes' pictures, flights and sounds are made (swccg-guild/work#1802)

One-off Python helpers, kept so the next scene doesn't start from nothing. Paths at the top of each file (worktree, source folder, `/tmp/v`) are absolute: change them first, and make the folders.
Needs: `pip install numpy opencv-python pillow scipy matplotlib playwright`, ffmpeg; `coins.py` also `pip install bpy` (Blender, Python 3.13).

**Card scans.** The wiki has real scans, 1497x2073: `https://wiki.swccg.com/api.php?action=query&list=allimages&aiprefix=JP-D-&aiprop=url|size` (JP, JPSD, SE, Premiere; then -L- or -D-; names end in `-hires.webp`). Save each as `H-<name>` in the source folder. Far sharper than the 350x490 pictures the client shows.

**palace/** (campaign-scenes.json), in this order:
1. `lib.py`: loads a scan, takes the printed dots out (`descreen`), sizes and grades it (`finish`).
2. `rooms.py`: images/sabacc/campaign/rooms. `art.py`: people, sandcrawler and tracks, dunes, gate.
3. `snd.py`: the sounds, synthesised, plus a waveform and spectrogram sheet.
4. `story.py`: writes campaign-scenes.json. Change words and flights here, not in the JSON.
5. `python3 fly.py <flight> <scene> 1440 900 out.jpg 0,1000,2000`: frames of one flight, held still, without a server.
6. `final.py`: contact sheets of every flight and scene, desktop and phone.

**prologue/**: the same for round 4 (ship, sky, desert, figure, credits, sounds). Its `story.py` rewrites an old commit's prologue.json: read it as an example, don't run it.

The fields a scene may use are in the header of `sabaccScenes.js`. Things on the ground need their shadow in the same picture, or it comes loose on a phone.
