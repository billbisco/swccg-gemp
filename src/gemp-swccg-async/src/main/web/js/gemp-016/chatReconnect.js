// What a chat poll failure should do. Pure so node can test it. work#1723.
(function (root, factory) {
    var api = factory();
    if (typeof module !== "undefined" && module.exports)
        module.exports = api;
    root.SwccgChatReconnect = api;
})(typeof window !== "undefined" ? window : this, function () {
    var REMOVAL = "will be shortly removed";

    function decide(status, tableClosing) {
        var s = "" + status;
        if (tableClosing && (s === "404" || s === "410" || s === "0"))
            return "closed";
        if (s === "410")
            return "rejoin";
        return "stop";
    }

    function sawRemovalWarning(text) {
        return typeof text === "string" && text.indexOf(REMOVAL) !== -1;
    }

    return {
        decide: decide,
        sawRemovalWarning: sawRemovalWarning,
        RECONNECTING: "Reconnecting\u2026",
        CLOSED: "This table has been closed."
    };
});
