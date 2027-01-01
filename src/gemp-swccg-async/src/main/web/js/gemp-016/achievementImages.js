/**
 * Achievement pictures on the wiki. Direct /wiki/images/ addresses, not Special:FilePath,
 * so a visitor who is not logged in to the wiki is not held to the Special-page rate limit.
 * MediaWiki stores a file under the MD5 of its underscore name; the path is that hash.
 * A few files drop "?" or write ": " as " - ". AchievementWikiFiles names the files that
 * exist, so the first request is the file that is there. A name missing from that snapshot
 * is still tried, so a picture uploaded later can show. Refresh: tools/achievement-wiki-files.py.
 * The originals are 1024x1024. Play shows a plaque at 80 px or less, so it asks for the wiki's
 * 160 px thumbnail (sharp on a phone too) and for the original only when that is missing (#1965).
 * gameUi.js carries a copy of this file; after a change run tools/achievement-wiki-files.py.
 */
var AchievementImages = {
    METALS: {black: 1, silver: 1, gold: 1},
    THUMB: 160
};

AchievementImages.fileName = function (name, metal) {
    return ("Achievement " + name + " " + metal + ".png").replace(/ /g, "_");
};

/** File names to try, the wiki's usual name first, then the spelling a few files use. */
AchievementImages.candidateFiles = function (name, metal) {
    var names = [String(name)];
    var plain = String(name).replace(/\?/g, "").replace(/: /g, " - ").replace(/:/g, " - ");
    if (plain !== names[0])
        names.push(plain);
    return names.map(function (n) { return AchievementImages.fileName(n, metal); });
};

/** Percent-encode a wiki file name the way the /wiki/images/ URLs do (?, ', !, comma, UTF-8). */
AchievementImages.encodeFile = function (file) {
    return encodeURIComponent(file).replace(/[!'()*]/g, function (ch) {
        return "%" + ch.charCodeAt(0).toString(16).toUpperCase();
    });
};

AchievementImages.urlOf = function (file) {
    var hash = AchievementImages.md5(file);
    return "https://swccg.com/wiki/images/" + hash.charAt(0) + "/" + hash.substring(0, 2) + "/" + AchievementImages.encodeFile(file);
};

AchievementImages.thumbOf = function (file) {
    return AchievementImages.urlOf(file).replace("/wiki/images/", "/wiki/images/thumb/")
        + "/" + AchievementImages.THUMB + "px-" + AchievementImages.encodeFile(file);
};

/**
 * Picture addresses for one metal, best first: each file's thumbnail, then its original. Empty when this snapshot knows the
 * achievement has no picture, so the blank plaque stays and nothing is requested.
 */
AchievementImages.urls = function (name, metal) {
    if (name == null || name === "" || !AchievementImages.METALS[metal])
        return [];
    var candidates = AchievementImages.candidateFiles(name, metal);
    var known = typeof AchievementWikiFiles !== "undefined" ? AchievementWikiFiles : null;
    var missing = typeof AchievementWikiMissing !== "undefined" ? AchievementWikiMissing : null;
    var present = [];
    var rest = [];
    for (var i = 0; i < candidates.length; i++) {
        if (known && known[candidates[i]])
            present.push(candidates[i]);
        else
            rest.push(candidates[i]);
    }
    if (!present.length && missing && missing[String(name)])
        return [];
    var urls = [];
    present.concat(rest).forEach(function (file) {
        urls.push(AchievementImages.thumbOf(file), AchievementImages.urlOf(file));
    });
    return urls;
};

/** An <img> that loads when it comes near the screen, tries the next address if one is missing, then hides. */
AchievementImages.fileImg = function (name, metal) {
    var urls = AchievementImages.urls(name, metal);
    var img = $("<img alt=''>");
    if (!urls.length) {
        img.hide();
        return img;
    }
    img.attr("loading", "lazy");        // before src, or the browser has already asked for it
    img.attr("src", urls[0]);
    var attempt = 0;
    img.on("error", function () {
        attempt++;
        if (attempt < urls.length) {
            this.src = urls[attempt];
            $(this).show();
        } else {
            $(this).hide();
        }
    });
    return img;
};

/** MD5 hex of the UTF-8 bytes of text. MediaWiki hashes the underscore file name. */
AchievementImages.md5 = function (text) {
    var bytes = AchievementImages.utf8(text);
    var words = [];
    for (var i = 0; i < bytes.length; i++)
        words[i >> 2] = (words[i >> 2] || 0) | (bytes[i] << ((i % 4) * 8));
    var bitLen = bytes.length * 8;
    words[bitLen >> 5] = (words[bitLen >> 5] || 0) | (0x80 << (bitLen % 32));
    words[(((bitLen + 64) >>> 9) << 4) + 14] = bitLen;

    var a = 1732584193, b = -271733879, c = -1732584194, d = 271733878;
    for (var j = 0; j < words.length; j += 16) {
        var oa = a, ob = b, oc = c, od = d;
        a = AchievementImages.md5ff(a, b, c, d, words[j], 7, -680876936);
        d = AchievementImages.md5ff(d, a, b, c, words[j + 1], 12, -389564586);
        c = AchievementImages.md5ff(c, d, a, b, words[j + 2], 17, 606105819);
        b = AchievementImages.md5ff(b, c, d, a, words[j + 3], 22, -1044525330);
        a = AchievementImages.md5ff(a, b, c, d, words[j + 4], 7, -176418897);
        d = AchievementImages.md5ff(d, a, b, c, words[j + 5], 12, 1200080426);
        c = AchievementImages.md5ff(c, d, a, b, words[j + 6], 17, -1473231341);
        b = AchievementImages.md5ff(b, c, d, a, words[j + 7], 22, -45705983);
        a = AchievementImages.md5ff(a, b, c, d, words[j + 8], 7, 1770035416);
        d = AchievementImages.md5ff(d, a, b, c, words[j + 9], 12, -1958414417);
        c = AchievementImages.md5ff(c, d, a, b, words[j + 10], 17, -42063);
        b = AchievementImages.md5ff(b, c, d, a, words[j + 11], 22, -1990404162);
        a = AchievementImages.md5ff(a, b, c, d, words[j + 12], 7, 1804603682);
        d = AchievementImages.md5ff(d, a, b, c, words[j + 13], 12, -40341101);
        c = AchievementImages.md5ff(c, d, a, b, words[j + 14], 17, -1502002290);
        b = AchievementImages.md5ff(b, c, d, a, words[j + 15], 22, 1236535329);

        a = AchievementImages.md5gg(a, b, c, d, words[j + 1], 5, -165796510);
        d = AchievementImages.md5gg(d, a, b, c, words[j + 6], 9, -1069501632);
        c = AchievementImages.md5gg(c, d, a, b, words[j + 11], 14, 643717713);
        b = AchievementImages.md5gg(b, c, d, a, words[j], 20, -373897302);
        a = AchievementImages.md5gg(a, b, c, d, words[j + 5], 5, -701558691);
        d = AchievementImages.md5gg(d, a, b, c, words[j + 10], 9, 38016083);
        c = AchievementImages.md5gg(c, d, a, b, words[j + 15], 14, -660478335);
        b = AchievementImages.md5gg(b, c, d, a, words[j + 4], 20, -405537848);
        a = AchievementImages.md5gg(a, b, c, d, words[j + 9], 5, 568446438);
        d = AchievementImages.md5gg(d, a, b, c, words[j + 14], 9, -1019803690);
        c = AchievementImages.md5gg(c, d, a, b, words[j + 3], 14, -187363961);
        b = AchievementImages.md5gg(b, c, d, a, words[j + 8], 20, 1163531501);
        a = AchievementImages.md5gg(a, b, c, d, words[j + 13], 5, -1444681467);
        d = AchievementImages.md5gg(d, a, b, c, words[j + 2], 9, -51403784);
        c = AchievementImages.md5gg(c, d, a, b, words[j + 7], 14, 1735328473);
        b = AchievementImages.md5gg(b, c, d, a, words[j + 12], 20, -1926607734);

        a = AchievementImages.md5hh(a, b, c, d, words[j + 5], 4, -378558);
        d = AchievementImages.md5hh(d, a, b, c, words[j + 8], 11, -2022574463);
        c = AchievementImages.md5hh(c, d, a, b, words[j + 11], 16, 1839030562);
        b = AchievementImages.md5hh(b, c, d, a, words[j + 14], 23, -35309556);
        a = AchievementImages.md5hh(a, b, c, d, words[j + 1], 4, -1530992060);
        d = AchievementImages.md5hh(d, a, b, c, words[j + 4], 11, 1272893353);
        c = AchievementImages.md5hh(c, d, a, b, words[j + 7], 16, -155497632);
        b = AchievementImages.md5hh(b, c, d, a, words[j + 10], 23, -1094730640);
        a = AchievementImages.md5hh(a, b, c, d, words[j + 13], 4, 681279174);
        d = AchievementImages.md5hh(d, a, b, c, words[j], 11, -358537222);
        c = AchievementImages.md5hh(c, d, a, b, words[j + 3], 16, -722521979);
        b = AchievementImages.md5hh(b, c, d, a, words[j + 6], 23, 76029189);
        a = AchievementImages.md5hh(a, b, c, d, words[j + 9], 4, -640364487);
        d = AchievementImages.md5hh(d, a, b, c, words[j + 12], 11, -421815835);
        c = AchievementImages.md5hh(c, d, a, b, words[j + 15], 16, 530742520);
        b = AchievementImages.md5hh(b, c, d, a, words[j + 2], 23, -995338651);

        a = AchievementImages.md5ii(a, b, c, d, words[j], 6, -198630844);
        d = AchievementImages.md5ii(d, a, b, c, words[j + 7], 10, 1126891415);
        c = AchievementImages.md5ii(c, d, a, b, words[j + 14], 15, -1416354905);
        b = AchievementImages.md5ii(b, c, d, a, words[j + 5], 21, -57434055);
        a = AchievementImages.md5ii(a, b, c, d, words[j + 12], 6, 1700485571);
        d = AchievementImages.md5ii(d, a, b, c, words[j + 3], 10, -1894986606);
        c = AchievementImages.md5ii(c, d, a, b, words[j + 10], 15, -1051523);
        b = AchievementImages.md5ii(b, c, d, a, words[j + 1], 21, -2054922799);
        a = AchievementImages.md5ii(a, b, c, d, words[j + 8], 6, 1873313359);
        d = AchievementImages.md5ii(d, a, b, c, words[j + 15], 10, -30611744);
        c = AchievementImages.md5ii(c, d, a, b, words[j + 6], 15, -1560198380);
        b = AchievementImages.md5ii(b, c, d, a, words[j + 13], 21, 1309151649);
        a = AchievementImages.md5ii(a, b, c, d, words[j + 4], 6, -145523070);
        d = AchievementImages.md5ii(d, a, b, c, words[j + 11], 10, -1120210379);
        c = AchievementImages.md5ii(c, d, a, b, words[j + 2], 15, 718787259);
        b = AchievementImages.md5ii(b, c, d, a, words[j + 9], 21, -343485551);

        a = AchievementImages.add(a, oa);
        b = AchievementImages.add(b, ob);
        c = AchievementImages.add(c, oc);
        d = AchievementImages.add(d, od);
    }
    return AchievementImages.hex(a) + AchievementImages.hex(b) + AchievementImages.hex(c) + AchievementImages.hex(d);
};

AchievementImages.utf8 = function (text) {
    var bytes = [];
    for (var i = 0; i < text.length; i++) {
        var c = text.charCodeAt(i);
        if (c < 0x80)
            bytes.push(c);
        else if (c < 0x800)
            bytes.push(0xc0 | (c >> 6), 0x80 | (c & 0x3f));
        else if (c >= 0xd800 && c <= 0xdbff) {
            var c2 = text.charCodeAt(++i);
            var u = 0x10000 + ((c & 0x3ff) << 10) + (c2 & 0x3ff);
            bytes.push(0xf0 | (u >> 18), 0x80 | ((u >> 12) & 0x3f), 0x80 | ((u >> 6) & 0x3f), 0x80 | (u & 0x3f));
        } else
            bytes.push(0xe0 | (c >> 12), 0x80 | ((c >> 6) & 0x3f), 0x80 | (c & 0x3f));
    }
    return bytes;
};

AchievementImages.md5cmn = function (q, a, b, x, s, t) {
    a = AchievementImages.add(AchievementImages.add(a, q), AchievementImages.add(x || 0, t));
    return AchievementImages.add((a << s) | (a >>> (32 - s)), b);
};
AchievementImages.md5ff = function (a, b, c, d, x, s, t) {
    return AchievementImages.md5cmn((b & c) | ((~b) & d), a, b, x, s, t);
};
AchievementImages.md5gg = function (a, b, c, d, x, s, t) {
    return AchievementImages.md5cmn((b & d) | (c & (~d)), a, b, x, s, t);
};
AchievementImages.md5hh = function (a, b, c, d, x, s, t) {
    return AchievementImages.md5cmn(b ^ c ^ d, a, b, x, s, t);
};
AchievementImages.md5ii = function (a, b, c, d, x, s, t) {
    return AchievementImages.md5cmn(c ^ (b | (~d)), a, b, x, s, t);
};
AchievementImages.add = function (x, y) {
    var l = (x & 0xffff) + (y & 0xffff);
    return (((x >> 16) + (y >> 16) + (l >> 16)) << 16) | (l & 0xffff);
};
AchievementImages.hex = function (n) {
    var out = "";
    for (var i = 0; i < 4; i++)
        out += ("0" + ((n >> (i * 8)) & 0xff).toString(16)).slice(-2);
    return out;
};
