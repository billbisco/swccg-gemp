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
});

// AC1: a file that keeps "?" is requested with %3F.
metals.forEach(function (metal) {
    var urls = Images.urls("Judge Me By My Size, Do You?", metal);
    assert.ok(urls[0].indexOf("%3F") >= 0, urls[0]);
    assert.strictEqual(urls[0], wiki["Achievement_Judge_Me_By_My_Size,_Do_You?_" + metal + ".png"]);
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
        assert.strictEqual(urls[0], wiki[pair[1] + metal + ".png"], pair[0] + " " + metal);
        assert.ok(urls[0].indexOf("?") < 0, urls[0]);
        assert.ok(urls[0].indexOf(":") < 0 || urls[0].indexOf("https:") === 0);
    });
});

// AC3: an ordinary name loads black, silver and gold from the existing files.
metals.forEach(function (metal) {
    var urls = Images.urls("Got Him!", metal);
    assert.strictEqual(urls[0], wiki["Achievement_Got_Him!_" + metal + ".png"]);
    assert.ok(urls[0].indexOf("%21") >= 0);
});

// Apostrophes and other marks are encoded.
assert.ok(Images.urls("Ackbar's Command", "black")[0].indexOf("%27") >= 0);
assert.strictEqual(Images.urls("—Hkk!", "gold")[0], wiki["Achievement_—Hkk!_gold.png"]);
assert.ok(Images.urls("Name With # And &", "black")[0].indexOf("%23") >= 0);
assert.ok(Images.urls("Name With # And &", "black")[0].indexOf("%26") >= 0);

// fileImg falls back to the other name and stays visible; a later miss hides it. No extra retry.
var img = Images.fileImg("Going Somewhere, Solo?", "black");
assert.strictEqual(img.attrs.src, wiki["Achievement_Going_Somewhere,_Solo_black.png"]);
img.handlers.error.call(img);
assert.strictEqual(img.hidden, false);
assert.ok(img.src.indexOf("Going_Somewhere") >= 0);
img.handlers.error.call(img);
assert.strictEqual(img.hidden, true);
var again = Images.fileImg("Going Somewhere, Solo?", "silver");
again.handlers.error.call(again);
again.handlers.error.call(again);
again.handlers.error.call(again);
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
assert.strictEqual(later.length, 1);
assert.strictEqual(later[0], wikiUrl("Achievement_A_Brand_New_Achievement_gold.png"));
var laterQ = Images.urls("Later Question?", "silver");
assert.strictEqual(laterQ.length, 2);
assert.strictEqual(laterQ[0], wikiUrl("Achievement_Later_Question?_silver.png"));
assert.strictEqual(laterQ[1], wikiUrl("Achievement_Later_Question_silver.png"));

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
            assert.ok(existing.indexOf(urls[0]) >= 0, name + " " + metal + " first " + urls[0]);
            assert.ok(urls[0].indexOf("/wiki/Special:") < 0);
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
assert.strictEqual(noPicture.length, 13);
assert.strictEqual(withPicture, catalog.length - 13);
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
assert.ok(gameSrc.indexOf("Special:FilePath") < 0);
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

// Pages load the shared builder, and no script still builds Special:FilePath achievement addresses.
["hall.html", "game.html", "index.html", "deckBuild.html", "merchant.html", "soloDraft.html"].forEach(function (page) {
    var html = fs.readFileSync(path.join(jsDir, "../..", page), "utf8");
    var files = html.indexOf("js/gemp-016/achievementWikiFiles.js");
    var images = html.indexOf("js/gemp-016/achievementImages.js");
    var gameUi = html.indexOf("js/gemp-016/gameUi.js");
    assert.ok(files >= 0 && images > files && gameUi > images, page);
});
var hall = fs.readFileSync(path.join(jsDir, "../..", "hall.html"), "utf8");
assert.ok(hall.indexOf("js/gemp-016/achievementImages.js") < hall.indexOf("js/gemp-016/achievementsUi.js"));
assert.ok(fs.readFileSync(path.join(jsDir, "achievementsUi.js"), "utf8").indexOf("Special:FilePath") < 0);

console.log("catalog achievements: " + catalog.length);
console.log("resolve on first request: " + withPicture);
console.log("picture slots on first request: " + firstHits);
console.log("no picture: " + noPicture.join("; "));
console.log("achievement image URLs passed");
