/*
 * Counts visits and clicks on links to the wiki and swccg.com (docs/statistics.md). The browser remembers only the day it
 * was last counted, so a page counts once a day however often it is opened. No cookie, no id of its own. Of a link only its
 * kind is sent, never its address.
 */
var VisitStats = {
    /** "hall" or "start" for the pages that are counted, else null. */
    pageOf: function (path) {
        var file = path.substring(path.lastIndexOf("/") + 1);
        if (file === "hall.html")
            return "hall";
        return file === "" || file === "index.html" || file === "guest.html" ? "start" : null;
    },

    /** What kind of page a link opens: {target, path}, or null for a link that is not counted. */
    linkOf: function (host, path, query, ownHost) {
        var wiki = host === "wiki.swccg.com";
        if (!wiki && host !== "swccg.com" && host !== "www.swccg.com" && host !== ownHost)
            return null;
        if (!wiki && /^\/wiki(\/|$)/.test(path)) {
            wiki = true;
            path = path.substring(5);
        }
        if (wiki) {
            if (/[?&]title=Card(:|%3A)/i.test(query) || /^(\/wiki)?\/Card(:|%3A)/i.test(path))
                return {target: "wiki", path: "/card"};
            return {target: "wiki", path: (path === "" || path === "/") && !query ? "/" : "/article"};
        }
        if (/^\/(play|gemp-swccg|gemp-swccg-server)(\/|$)/.test(path))
            return null;
        var part = /^\/(forum|login)(\/|$)/.exec(path);
        return {target: "site", path: part ? "/" + part[1] : (path === "" || path === "/" ? "/" : "/other")};
    },

    send: function (what, values) {
        var server = window.location.pathname.indexOf("/play/") === 0 ? "/play/gemp-swccg-server" : "/gemp-swccg-server";
        var body = [];
        for (var key in values)
            body.push(key + "=" + encodeURIComponent(values[key]));
        // Goes out even when the page is being left, and nothing waits for it
        if (navigator.sendBeacon)
            navigator.sendBeacon(server + "/metrics/" + what, new Blob([body.join("&")], {type: "application/x-www-form-urlencoded"}));
    },

    visit: function () {
        var page = VisitStats.pageOf(window.location.pathname);
        if (page == null)
            return;
        var today = new Date().toISOString().substring(0, 10);
        var key = "gempCounted." + page;
        // A browser that keeps nothing is not counted: it would be counted at every page
        if (window.localStorage.getItem(key) === today)
            return;
        window.localStorage.setItem(key, today);
        VisitStats.send("visit", {page: page});
    },

    clicked: function (event) {
        var element = event.target;
        while (element && !(element.tagName === "A" && element.href))
            element = element.parentNode;
        var link = element && element.host ? VisitStats.linkOf(element.hostname, element.pathname, element.search, window.location.hostname) : null;
        if (link != null)
            VisitStats.send("click", link);
    }
};

if (typeof window !== "undefined" && window.document) {
    try {
        VisitStats.visit();
    } catch (e) {
        // Counting never gets in the way of the page
    }
    document.addEventListener("click", function (event) {
        try {
            VisitStats.clicked(event);
        } catch (e) {
            // As above
        }
    }, true);
}
if (typeof module !== "undefined")
    module.exports = VisitStats;
