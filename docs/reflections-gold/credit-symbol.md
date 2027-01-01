# Reflections Gold credit symbol

Live icon: `images/icons/credit.svg`. It is a gold credit coin drawn so it stays sharp from 14px to 48px. A left-facing profile keeps it readable at the small size next to a price. It is not the plain gold set symbol beside the picture.

`images/icons/reflections-gold-credit.png` is the 30 by 30 crop of the coin on the approved A Gift remaster. That crop is the color source. It goes soft when a page scales it, so the pages use the SVG.

Source: https://wiki.swccg.com/wiki/File:RG-GEMP-A-Gift.png
Local reviewed source: `work/refgold-all/output/RG-GEMP-A-Gift.png` (1039 by745).
SHA256: `f3dd1dad88496704f053600a9b4932d90c0e7a7214c8c0910622eaed8de04d24`.

Extraction: crop the upper coin of the lower-right stack, pixel box(932,606,962,636), yielding30 by30. RGB source pixels are unchanged; an antialiased circular alpha mask removes the surrounding card. Rendered numeric costs retain accessible alt text " credits" and a Credits title.
