// What the tables that are played for credits have in common: the last bet, kept in this browser as the first offer at
// the next table, the quick amounts, and what a win pays. No page in here.
var LastBet = (function () {
    var FIRST = 10;

    function key(game) { return "gempLastBet." + game; }

    function storage() {
        try { return window.localStorage; } catch (e) { return null; }
    }

    /** The last bet at this game, else "otherwise" (10), brought between the smallest and the largest bet. */
    function get(game, min, max, otherwise, store) {
        var last = NaN;
        try { last = parseInt((store || storage()).getItem(key(game)), 10); } catch (e) { }
        return Math.max(min, Math.min(max, last > 0 ? last : otherwise || FIRST));
    }

    function set(game, bet, store) {
        try { (store || storage()).setItem(key(game), String(bet)); } catch (e) { }
    }

    /** The quick amounts that can be bet: [{amount, label}]. */
    function amounts(min, max, balance) {
        var seen = {};
        return [[5, "5"], [10, "10"], [25, "25"], [50, "50"], [Math.floor(max / 2), "Half"], [max, balance > max ? "Max" : "All"]].filter(function (a) {
            if (a[0] < min || a[0] > max || seen[a[0]]) return false;
            return seen[a[0]] = true;
        }).map(function (a) { return { amount: a[0], label: a[1] }; });
    }

    /** As the server pays it. */
    function winnings(bet, pays) { return bet > 0 ? Math.max(1, Math.round(bet * pays)) : 0; }

    var api = { get: get, set: set, amounts: amounts, winnings: winnings };
    if (typeof module !== "undefined" && module.exports)
        module.exports = api;
    return api;
})();
