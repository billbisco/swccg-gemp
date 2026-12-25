/**
 * GameRules: all the rules of one game in a window, the same in the hall, in a game, in a replay and in the game history.
 * They are what the server wrote down when the game was made: {format, options: {label: value}, pool: [lines]}, where a
 * value that is the format's own ends with "(default)". Works with the hall's jQuery 3 and the game page's jQuery 1.6.
 */
class GameRules {
    /** What was chosen first, then what the format has anyway. */
    static show(rules, note) {
        const content = $("<div class='game-rules'></div>");
        if (!rules)
            return content.append($("<p></p>").text(GameRules.MISSING));
        $("<p></p>").text("Format: " + rules.format).appendTo(content);
        if (note)
            $("<p></p>").text(note).appendTo(content);
        const chosen = {}, usual = {};
        Object.keys(rules.options).forEach((label) => (/ \(default\)$/.test(rules.options[label]) ? usual : chosen)[label] = String(rules.options[label]));
        const part = (heading, values) => {
            if (!Object.keys(values).length)
                return;
            $("<h3></h3>").text(heading).appendTo(content);
            const list = $("<dl></dl>").appendTo(content);
            Object.keys(values).forEach((label) => list.append($("<dt></dt>").text(label), $("<dd></dd>").text(GameRules.words(values[label].replace(/ \(default\)$/, "")))));
        };
        part("Chosen for this game", chosen);
        if (rules.pool && rules.pool.length) {
            $("<h3></h3>").text("Card pool").appendTo(content);
            const lines = $("<ul></ul>").appendTo(content);
            rules.pool.forEach((line) => lines.append($("<li></li>").text(line)));
        }
        part("As the format has it", usual);
        return content;
    }

    static words(value) {
        return {true: "Yes", false: "No"}[value] || value;
    }

    /** load(found, failed): found(rules or null for a record without rules), failed(message). */
    static open(title, load, note) {
        const box = $("<div class='game-rules-window' role='status'></div>").text("Loading the rules…");
        box.dialog({title: title, modal: true, width: Math.min(460, $(window).width() - 24), maxHeight: Math.max(160, $(window).height() - 48),
            close: () => box.dialog("destroy").remove()});
        const put = (content) => {
            if (box.closest("body").length)
                box.empty().append(content).dialog("option", "position", box.dialog("option", "position"));
        };
        const fetch = () => load((rules) => put(GameRules.show(rules, note)), (message) => put($("<div></div>").append($("<p></p>").text(message),
            $("<button type='button'></button>").text("Try again").click(() => { box.text("Loading the rules…"); fetch(); }))));
        fetch();
    }

    /** What to say for each way the request can fail. */
    static failures(failed) {
        const say = (message) => () => failed(message), server = say("The server could not show the rules.");
        return {"0": say("The rules could not be loaded: no connection to the server."), "401": say("You are signed out. Sign in again to see the rules."), "403": server,
            "404": say("This game or event is not there any more."), "400": server, "500": server, "502": server, "503": server, "504": server};
    }
}
GameRules.MISSING = "The rules of this game were not saved: it was recorded before replays kept them. Its format may have changed since then, so what it was played with is not known here.";
window.GameRules = GameRules;
