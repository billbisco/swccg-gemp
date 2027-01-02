// Every picture of the story campaigns, by the name the story uses for it (docs/story-campaign.md). To replace a picture,
// put the new file beside the old one under a new name (browsers keep pictures for months) and change its line here.
// placeholder: true marks a picture that stands in until the real one is painted; wanted says what it should show.
// The overworld's tiles are not here: they are listed in tatooine-map.json ("art").
var StoryArt = (function () {
    var CARDS = "images/story/cards/";
    var pictures = {
        // places: the art of the site's card
        "anchorhead": { file: CARDS + "anchorhead.webp" },
        "beggars-canyon": { file: CARDS + "beggars-canyon.webp" },
        "cantina": { file: CARDS + "cantina.webp" },
        "docking-bay-94": { file: CARDS + "docking-bay-94.webp" },
        "dune-sea": { file: CARDS + "dune-sea.webp" },
        "farm": { file: CARDS + "farm.webp" },
        "hidden-landing-site": { file: CARDS + "hidden-landing-site.webp" },
        "imperial-landing-site": { file: CARDS + "imperial-landing-site.webp" },
        "jawa-camp": { file: CARDS + "jawa-camp.webp" },
        "jundland-wastes": { file: CARDS + "jundland-wastes.webp" },
        "marketplace": { file: CARDS + "marketplace.webp" },
        "mos-eisley": { file: CARDS + "mos-eisley.webp" },
        "prefects-office": { file: CARDS + "prefects-office.webp" },
        "tatooine": { file: CARDS + "tatooine.webp" },
        "tosche-station": { file: CARDS + "tosche-station.webp" },
        "town-mos-eisley": { file: "images/story/tatooine/town-mos-eisley.webp", placeholder: true,
            wanted: "Mos Eisley from above, 16:9: a cantina that can be recognized, a fuller town, no crashed ship as tall as the houses" },
        // people, creatures and ships: the art of their card
        "corellian": { file: CARDS + "human.webp" },
        "alderaanian": { file: CARDS + "alderaanian.webp" },
        "ralltiiri": { file: CARDS + "ralltiiri.webp" },
        "gran": { file: CARDS + "gran.webp" },
        "bothan": { file: CARDS + "bothan.webp" },
        "snivvian": { file: CARDS + "snivvian.webp" },
        "hnemthe": { file: CARDS + "hnemthe.webp" },
        "bith": { file: CARDS + "bith.webp" },
        "kitonak": { file: CARDS + "kitonak.webp" },
        "ithorian": { file: CARDS + "ithorian.webp" },
        "jawa": { file: CARDS + "jawa.webp" },
        "saurin": { file: CARDS + "saurin.webp" },
        "elom": { file: CARDS + "elom.webp" },
        "human": { file: CARDS + "human.webp" },
        "rodian": { file: CARDS + "rodian.webp" },
        "twilek": { file: CARDS + "twilek.webp" },
        "wookiee": { file: CARDS + "wookiee.webp" },
        "ishi-tib": { file: CARDS + "ishi-tib.webp" },
        "biggs": { file: CARDS + "biggs.webp" },
        "camie": { file: CARDS + "camie.webp" },
        "fixer": { file: CARDS + "fixer.webp" },
        "leslomy": { file: CARDS + "leslomy.webp" },
        "debnoli": { file: CARDS + "debnoli.webp" },
        "garouf-lafoe": { file: CARDS + "garouf-lafoe.webp" },
        "kalit": { file: CARDS + "kalit.webp" },
        "luke": { file: CARDS + "luke.webp" },
        "momaw-nadon": { file: CARDS + "momaw-nadon.webp" },
        "vapor-crell": { file: CARDS + "vapor-crell.webp" },
        "sandtrooper": { file: CARDS + "sandtrooper.webp" },
        "stormtrooper": { file: CARDS + "stormtrooper.webp" },
        "kosh": { file: CARDS + "squad-leader.webp", placeholder: true,
            wanted: "Captain Kosh, 3:2, head and shoulders: an Imperial officer of the desert sandtroopers at the Mos Eisley docks. No card shows him" },
        "code-cylinder": { file: CARDS + "code-cylinder.webp" },
        "devastator": { file: CARDS + "devastator.webp" },
        "ronto": { file: CARDS + "ronto.webp" },
        "sentinel": { file: CARDS + "sentinel.webp" },
        "freighter": { file: CARDS + "freighter.webp" },
        // the overworld
        "token": { file: "images/story/tatooine/token.webp", placeholder: true,
            wanted: "The walking figure for each species, 4 rows (down, up, left, right) of 4 steps, 48 x 68 each" },
        "farewell": { file: CARDS + "tosche-station.webp", placeholder: true,
            wanted: "The protagonist and Biggs by the ship at dusk, Camie and Fixer seeing them off, 16:9" }
    };

    return {
        pictures: pictures,
        url: function (name) { return pictures[name] ? pictures[name].file : null; }
    };
})();
