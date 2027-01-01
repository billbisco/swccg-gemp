// Achievement picture addresses: direct wiki image URLs, fallback names, and no request when there is no picture.
// Run with node. argv: js/gemp-016 directory, wiki file list, catalog directory, gameUi.js
var assert = require("assert");
var crypto = require("crypto");
var fs = require("fs");
var path = require("path");
var vm = require("vm");

var jsDir = process.argv[2];
var wikiList = process.argv[3];
var catalogDir = process.argv[4];
var gameUiPath = process.argv[5];

function $(sel) {
    if (typeof sel === "string" && sel.indexOf("<img") === 0) {
        var el = {
            attrs: {alt: ""},
            hidden: false,
            handlers: {},
            attr: function (k, v) {
                if (v === undefined)
                    return this.attrs[k];
                this.attrs[k] = v;
                if (k === "src")
                    this.src = v;
                return this;
            },
            hide: function () { this.hidden = true; return this; },
            show: function () { this.hidden = false; return this; },
            on: function (ev, fn) { this.handlers[ev] = fn; return this; }
        };
        return el;
    }
    return sel;
}

var context = {
    AchievementImages: undefined,
    AchievementWikiFiles: undefined,
    AchievementWikiMissing: undefined,
    encodeURIComponent: encodeURIComponent,
    $: $
};
vm.createContext(context);
vm.runInContext(fs.readFileSync(path.join(jsDir, "achievementWikiFiles.js"), "utf8"), context);
vm.runInContext(fs.readFileSync(path.join(jsDir, "achievementImages.js"), "utf8"), context);
var Images = context.AchievementImages;

function wikiUrl(file) {
    var hash = crypto.createHash("md5").update(file, "utf8").digest("hex");
    var encoded = encodeURIComponent(file).replace(/[!'()*]/g, function (ch) {
        return "%" + ch.charCodeAt(0).toString(16).toUpperCase();
    });
    return "https://swccg.com/wiki/images/" + hash.charAt(0) + "/" + hash.substring(0, 2) + "/" + encoded;
}

/** The wiki's 160 px picture of an original. */
function thumb(original) {
    var at = original.lastIndexOf("/");
    return original.replace("/wiki/images/", "/wiki/images/thumb/") + "/160px-" + original.substring(at + 1);
}

function loadWiki() {
    var files = {};
    fs.readFileSync(wikiList, "utf8").split(/\n/).forEach(function (line) {
        if (!line)
            return;
        var parts = line.split("\t");
        files[parts[0]] = parts[1];
    });
    return files;
}

function loadCatalog() {
    var rows = [];
    var seen = {};
    function read(file) {
        if (!fs.existsSync(file))
            return;
        JSON.parse(fs.readFileSync(file, "utf8")).forEach(function (row) {
            if (row && row.id && !seen[row.id]) {
                seen[row.id] = true;
                rows.push(row);
            }
        });
    }
    read(path.join(catalogDir, "catalog.json"));
    for (var i = 1; i <= 99; i++)
        read(path.join(catalogDir, "catalog-b" + (i < 10 ? "0" : "") + i + ".json"));
    return rows.filter(function (row) { return String(row.id).indexOf("test-") !== 0; });
}

var wiki = loadWiki();
var metals = ["black", "silver", "gold"];

// MD5 and encoding match every saved wiki URL, including ?, ', !, comma and the em dash.
Object.keys(wiki).forEach(function (file) {
    assert.strictEqual(Images.md5(file), crypto.createHash("md5").update(file, "utf8").digest("hex"), file);
    assert.strictEqual(Images.urlOf(file), wiki[file], file);
    assert.strictEqual(wikiUrl(file), wiki[file], file);
    assert.strictEqual(Images.thumbOf(file), thumb(wiki[file]), file);
});
assert.strictEqual(Images.thumbOf("Achievement_Lapti_Nek_gold.png"), "https://swccg.com/wiki/images/thumb/6/69/Achievement_Lapti_Nek_gold.png/160px-Achievement_Lapti_Nek_gold.png");

// AC1: a file that keeps "?" is requested with %3F.
metals.forEach(function (metal) {
    var urls = Images.urls("Judge Me By My Size, Do You?", metal);
    assert.ok(urls[0].indexOf("%3F") >= 0, urls[0]);
    assert.strictEqual(urls[1], wiki["Achievement_Judge_Me_By_My_Size,_Do_You?_" + metal + ".png"]);
    assert.strictEqual(urls[0], thumb(urls[1]));
    assert.ok(urls[0].indexOf("/wiki/images/") >= 0);
    assert.ok(urls[0].indexOf("Special:") < 0);
});

// AC2: drop "?" or write ": " as " - ", and the first request is the file that exists.
[
    ["Going Somewhere, Solo?", "Achievement_Going_Somewhere,_Solo_"],
    ["Vul Tazaene: Superstar", "Achievement_Vul_Tazaene_-_Superstar_"]
].forEach(function (pair) {
    metals.forEach(function (metal) {
        var urls = Images.urls(pair[0], metal);
        assert.strictEqual(urls[0], thumb(wiki[pair[1] + metal + ".png"]), pair[0] + " " + metal);
        assert.strictEqual(urls[1], wiki[pair[1] + metal + ".png"], pair[0] + " " + metal);
        assert.ok(urls[0].indexOf("?") < 0, urls[0]);
        assert.ok(urls[0].indexOf(":") < 0 || urls[0].indexOf("https:") === 0);
    });
});

// AC3: an ordinary name loads black, silver and gold from the existing files.
metals.forEach(function (metal) {
    var urls = Images.urls("Got Him!", metal);
    assert.deepStrictEqual(Array.from(urls), [thumb(wiki["Achievement_Got_Him!_" + metal + ".png"]), wiki["Achievement_Got_Him!_" + metal + ".png"]]);
    assert.ok(urls[0].indexOf("%21") >= 0);
});

// Apostrophes and other marks are encoded.
assert.ok(Images.urls("Ackbar's Command", "black")[0].indexOf("%27") >= 0);
assert.strictEqual(Images.urls("—Hkk!", "gold")[1], wiki["Achievement_—Hkk!_gold.png"]);
assert.ok(Images.urls("Name With # And &", "black")[0].indexOf("%23") >= 0);
assert.ok(Images.urls("Name With # And &", "black")[0].indexOf("%26") >= 0);

// fileImg waits for the screen, falls back from the thumbnail to the original once, and then hides (#1965).
var img = Images.fileImg("Got Him!", "black");
assert.strictEqual(img.attrs.loading, "lazy");
assert.ok(Object.keys(img.attrs).indexOf("loading") < Object.keys(img.attrs).indexOf("src"), "lazy is set before the address");
assert.strictEqual(img.attrs.src, thumb(wiki["Achievement_Got_Him!_black.png"]));
img.handlers.error.call(img);
assert.strictEqual(img.src, wiki["Achievement_Got_Him!_black.png"]);
assert.strictEqual(img.hidden, false);
img.handlers.error.call(img);
img.handlers.error.call(img);
assert.strictEqual(img.src, wiki["Achievement_Got_Him!_black.png"], "no address is tried twice");
assert.strictEqual(img.hidden, true);
// A name with two spellings: the file that exists, then the other one, each address once.
var again = Images.fileImg("Going Somewhere, Solo?", "silver");
var tried = [again.attrs.src];
for (var n = 0; n < 6; n++) {
    again.handlers.error.call(again);
    if (tried[tried.length - 1] !== again.src)
        tried.push(again.src);
}
var solo = wiki["Achievement_Going_Somewhere,_Solo_silver.png"];
var soloAsked = wikiUrl("Achievement_Going_Somewhere,_Solo?_silver.png");
assert.deepStrictEqual(tried, [thumb(solo), solo, thumb(soloAsked), soloAsked]);
assert.strictEqual(again.hidden, true);

// AC7: no picture, no request, blank placeholder.
["Boska!", "Fleeced", "Inspection Passed", "Never Broke", "Old Buddy", "Out Of The Dune Sea", "The Tip"].forEach(function (name) {
    assert.strictEqual(Images.urls(name, "black").length, 0, name);
    var blank = Images.fileImg(name, "black");
    assert.strictEqual(blank.attrs.src, undefined, name);
    assert.strictEqual(blank.hidden, true, name);
});

// A name that is not in the snapshot is still tried, so a picture uploaded later can show.
var later = Images.urls("A Brand New Achievement", "gold");
var laterFile = wikiUrl("Achievement_A_Brand_New_Achievement_gold.png");
assert.deepStrictEqual(Array.from(later), [thumb(laterFile), laterFile]);
var laterQ = Images.urls("Later Question?", "silver");
var laterFiles = [wikiUrl("Achievement_Later_Question?_silver.png"), wikiUrl("Achievement_Later_Question_silver.png")];
assert.deepStrictEqual(Array.from(laterQ), [thumb(laterFiles[0]), laterFiles[0], thumb(laterFiles[1]), laterFiles[1]]);

// AC5: every catalog achievement with a wiki picture resolves to that file on the first request.
var catalog = loadCatalog();
var withPicture = 0;
var firstHits = 0;
var noPicture = [];
catalog.forEach(function (row) {
    var name = row.name || row.id;
    var found = false;
    metals.forEach(function (metal) {
        var urls = Images.urls(name, metal);
        var existing = [];
        Images.candidateFiles(name, metal).forEach(function (file) {
            if (wiki[file])
                existing.push(wiki[file]);
        });
        if (existing.length) {
            found = true;
            assert.ok(urls.length, name + " " + metal);
            assert.ok(existing.map(thumb).indexOf(urls[0]) >= 0, name + " " + metal + " first " + urls[0]);
            assert.strictEqual(urls[0], thumb(urls[1]), name);
            assert.ok(urls.join().indexOf("/wiki/Special:") < 0);
            firstHits++;
        } else {
            assert.strictEqual(urls.length, 0, name + " " + metal + " has no wiki file");
        }
    });
    if (found)
        withPicture++;
    else
        noPicture.push(name);
});
assert.strictEqual(noPicture.length, 20);
assert.strictEqual(withPicture, catalog.length - 20);
assert.strictEqual(firstHits, withPicture * 3);

// AC4: in-game silver and gold unlocks use the same addresses.
var gameContext = {
    Class: {extend: function (body) { var c = function () {}; c.prototype = body; return c; }},
    AchievementImages: Images,
    $: $,
    window: {},
    document: {}
};
vm.createContext(gameContext);
vm.runInContext(fs.readFileSync(path.join(jsDir, "inheritance.js"), "utf8"), gameContext);
vm.runInContext("var GempSwccgGameUI = Class.extend({achievementImageUrls: null});", gameContext);
// Read the real method from gameUi.js without loading the whole table.
var gameSrc = fs.readFileSync(gameUiPath, "utf8");
var method = /achievementImageUrls: function \(name, metal\) \{[\s\S]*?\n    \},/.exec(gameSrc);
assert.ok(method, "achievementImageUrls is in gameUi.js");
assert.ok(gameSrc.indexOf("/wiki/Special:FilePath/") < 0);
assert.ok(gameSrc.indexOf("urls.slice(1).concat([urls[0]])") < 0, "preload does not retry the first URL");
var Game = {achievementImageUrls: null};
vm.runInNewContext("Game.achievementImageUrls = " + method[0].replace("achievementImageUrls: ", "").replace(/,$/, ""), {
    Game: Game,
    AchievementImages: Images
});
["silver", "gold"].forEach(function (metal) {
    assert.strictEqual(Game.achievementImageUrls("Judge Me By My Size, Do You?", metal).join("\n"), Images.urls("Judge Me By My Size, Do You?", metal).join("\n"));
    assert.strictEqual(Game.achievementImageUrls("Going Somewhere, Solo?", metal).join("\n"), Images.urls("Going Somewhere, Solo?", metal).join("\n"));
    assert.strictEqual(Game.achievementImageUrls("Vul Tazaene: Superstar", metal).join("\n"), Images.urls("Vul Tazaene: Superstar", metal).join("\n"));
    assert.strictEqual(Game.achievementImageUrls("Got Him!", metal).join("\n"), Images.urls("Got Him!", metal).join("\n"));
});
assert.strictEqual(Game.achievementImageUrls("Got Him!", "black").length, 0);

// game.html keeps the builder inside gameUi.js so the first visit stays inside the file budget.
["hall.html", "game.html", "index.html", "deckBuild.html", "merchant.html", "soloDraft.html"].forEach(function (page) {
    var html = fs.readFileSync(path.join(jsDir, "../..", page), "utf8");
    assert.ok(html.indexOf("js/gemp-016/gameUi.js") >= 0, page);
    assert.ok(html.indexOf("achievementWikiFiles.js") < 0 && html.indexOf("achievementImages.js") < 0, page);
});
assert.ok(gameSrc.indexOf("/* achievement-images:begin */") >= 0);
// The copy in gameUi.js is the two files, byte for byte. Not so? Run tools/achievement-wiki-files.py.
var bundled = gameSrc.split("/* achievement-images:begin */\n")[1].split("/* achievement-images:end */")[0];
assert.ok(bundled === fs.readFileSync(path.join(jsDir, "achievementWikiFiles.js"), "utf8") + "\n"
    + fs.readFileSync(path.join(jsDir, "achievementImages.js"), "utf8").trimEnd() + "\n", "gameUi.js carries an older picture builder: run tools/achievement-wiki-files.py");
assert.ok(gameSrc.indexOf("AchievementImages.urls") >= 0);
assert.ok(fs.readFileSync(path.join(jsDir, "achievementsUi.js"), "utf8").indexOf("Special:FilePath") < 0);

// The board makes its pictures once: details and filters hide and show what is there (#1965).
var madePictures = [];
var boardContext = {
    Class: {extend: function (body) { var c = function () {}; c.prototype = body; return c; }},
    AchievementImages: {fileImg: function (name, metal) { madePictures.push(name + " " + metal); return {}; }},
    $: {
        each: function (list, fn) { for (var k = 0; k < list.length; k++) if (fn.call(list[k], k, list[k]) === false) break; },
        grep: function (list, fn) { return list.filter(fn); }
    },
    window: {}
};
vm.createContext(boardContext);
vm.runInContext(fs.readFileSync(path.join(jsDir, "achievementsUi.js"), "utf8"), boardContext);
var Board = boardContext.AchievementsUI;
function part() {
    var el = {props: {}, classes: {}};
    el.prop = function (k, v) { el.props[k] = v; return el; };
    el.addClass = function (c) { el.classes[c] = true; return el; };
    el.removeClass = function (c) { delete el.classes[c]; return el; };
    el.text = function (t) { el.words = t; return el; };
    el.attr = el.append = el.remove = el.children = function () { return el; };
    return el;
}
var tiles = [
    {id: "a", name: "A", side: "Dark Side", points: 2, earns: [{metal: "gold", at: 2, event: "Cup"}, {metal: "silver", at: 1, event: "Casual"}]},
    {id: "b", name: "B", side: "Light Side", points: 1, earns: []}
];
var ui = new Board();
ui.board = {groups: [{name: "One", tiles: [tiles[0]]}, {name: "Two", tiles: [tiles[1]]}]};
ui.sections = ui.board.groups.map(function (g) {
    return {name: g.name, element: part(), cells: g.tiles.map(function (t) { return {tile: t, button: part(), metal: null}; })};
});
ui.parts = {summary: part(), group: part(), eventPage: part(), none: part()};
ui.fillGroups = ui.placePop = function () {};
ui.draw = function () { throw new Error("the whole board is made again"); };
function shownTiles() {
    return ui.sections.map(function (s) { return s.element.props.hidden ? "-" : s.cells[0].tile.id; }).join("");
}
ui.applyFilters();
assert.deepStrictEqual(madePictures, ["A gold", "B black"]);
assert.strictEqual(ui.parts.summary.words, "1 of 2 earned · 1 gold");
ui.select("a");
assert.strictEqual(ui.selectedView.count, 2);
ui.select(null);
assert.strictEqual(ui.selectedView, null);
ui.metalFilter = "locked";
ui.applyFilters();
assert.strictEqual(shownTiles(), "-b");
ui.select("a");
assert.strictEqual(ui.selectedId, null, "a plaque that is filtered out has no details");
ui.metalFilter = "all";
ui.sideFilter = "Dark Side";
ui.applyFilters();
assert.strictEqual(shownTiles(), "a-");
ui.sideFilter = "";
ui.applyFilters();
assert.deepStrictEqual(madePictures, ["A gold", "B black"], "a filter makes no picture again");
ui.eventFilter = "Casual";
ui.applyFilters();
assert.strictEqual(shownTiles(), "a-");
assert.deepStrictEqual(madePictures.slice(2), ["A silver"], "only the metal that differs in this event");
assert.ok(ui.sections[0].cells[0].button.classes["ach-metal-silver"] && !ui.sections[0].cells[0].button.classes["ach-metal-gold"]);
assert.strictEqual(ui.parts.summary.words, "1 earned in this event · 2 points");
ui.groupFilter = "Two";
ui.applyFilters();
assert.strictEqual(ui.parts.none.props.hidden, false, "the line for an empty board");

// The popup in the game: the original when the thumbnail is missing, but no second wait for a wiki that is silent.
var preload = /preloadAchievementImage: (function \(urls\) \{[\s\S]*?\n    \}),/.exec(gameSrc);
function popup(outcomes) {
    var asked = [];
    function FakeImage() {}
    Object.defineProperty(FakeImage.prototype, "src", {set: function (url) {
        var self = this, outcome = outcomes[asked.length];
        asked.push(url);
        self.naturalWidth = outcome === "load" ? 160 : 0;
        if (outcome !== "silent")
            setImmediate(function () { if (outcome === "load") self.onload(); else self.onerror(); });
    }});
    var game = {};
    vm.runInNewContext("game.preload = " + preload[1], {game: game, Image: FakeImage, Promise: Promise, clearTimeout: clearTimeout,
        setTimeout: function (fn) { return setTimeout(fn, 20); }});
    game.preload(["thumb", "original"]);
    return game.achievementImageLoads.thumb.then(function (shown) { return asked.join() + (shown ? " shown" : " blank"); });
}
Promise.all([popup(["load"]), popup(["error", "load"]), popup(["error", "error"]), popup(["silent", "load"])]).then(function (got) {
    assert.deepStrictEqual(got, ["thumb shown", "thumb,original shown", "thumb,original blank", "thumb blank"]);
    console.log("catalog achievements: " + catalog.length);
    console.log("resolve on first request: " + withPicture);
    console.log("picture slots on first request: " + firstHits);
    console.log("no picture: " + noPicture.join("; "));
    console.log("achievement image URLs passed");
}).catch(function (error) {
    console.error(error);
    process.exit(1);
});
