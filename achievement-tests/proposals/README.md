# Proposed new achievements (Decipher era), swccg-guild/work#1673

About 440 new achievements plus their "it happened to you" rows, proposed 15 Dec 2026 for Bill to rule on.
Each follows [../DESIGN.md](../DESIGN.md): the Decipher pool (Premiere - Reflections Gold, sets 1-15 and 101-112),
1/3/5/10 points, inverse rows only where DESIGN §3 allows, and the wording rules.

| File | Theme | Proposals |
|---|---|---|
| [characters-and-factions.md](./characters-and-factions.md) | Musicians, Ewoks, Gungans, Jawas, Tuskens, Jabba's court, Snivvians, Ithorians, Corellians, Wookiees, Bothans, moisture farmers, rainbow decks, droids, trooper units, professions | 91 |
| [ground-war.md](./ground-war.md) | AT-AT / AT-ST, snowspeeders, speeder bikes, Imperial Command and leaders, artillery and mines, Trade Federation army, transports and skiffs, matching pilots, vehicle ladders | 105 + 8 inverse |
| [space-and-admirals-orders.md](./space-and-admirals-orders.md) | Snub fighters, TIE models, A-wing / Y-wing / B-wing / Z-95 / TIE Defender / TIE Scout, capital ships and fleets, starship weapons, all 16 Admiral's Orders | 121 + 9 inverse |
| [strategy-and-card-types.md](./strategy-and-card-types.md) | Force retrieval 5+ / 10+, game results and play styles, Force generation, hand and deck play, Epic Events, Jedi Tests #1-#4, devices, weapons, creatures, locations, podracing and Senate extras | 122 + 31 inverse |

Every card is linked to its wiki page (checked against the wiki's page list on 15 Dec). A card with no wiki page
yet says "(no wiki page yet)". Each file ends with the ideas its author rejected, and why.

## How to rule

For each row: approve, strike, rename, or change points. Anything not struck can be built. Approved rows are built
in batches with real-card tests (README.md), then added to the catalog, the wiki Achievements page and the
picture list (swccg-guild/work#1661).

## Merged across files

Where two files proposed the same idea, one copy was kept: Freeze! (kept in ground-war), Minefield (ground-war),
The First Transport Is Away! (ground-war, plus Begin The Evacuation in strategy). Where two different ideas had
the same name, one was renamed: Blizzard Force, Battle Deployment, Your Droids, They'll Have To Wait Outside,
We've Been Ambushed, Jawa Trading Party, Exactly As Planned, Begin Landing Your Troops, Uh-oh,
I'm Getting Good At This, Send A Detachment Down, I Can See Them, Sharpshooter, Fresh Supplies, Just A Few Dents,
Full Arsenal, It's Operational!, Target That Gun, The Emperor's Shield, Full Deflector Shields.

## Notes for building

- About 20 space rows need one shared change: weapon hits on starships (`onHit` ignores them today).
- The "win a game with only this species" rows need a tracker of deployed characters checked at game end.
- 93 Decipher aliens have no species set in GEMP; the rainbow rows depend on that data.
- Several rows can use engine results the achievement system doesn't watch yet (Hidden Base probes, Womp Rat
  bullseyes, completed Utinni Effects, activated Force, converted locations, damaged Podracers, Mynocks, Hypo,
  Program Traps).
