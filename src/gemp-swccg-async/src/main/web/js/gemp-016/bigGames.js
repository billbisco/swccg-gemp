/**
 * Games for more than two players in plain words, for the hall and for the game page
 * (docs/multiplayer.md, docs/multiplayer-battles.md).
 */
var BigGames = {
    /** What a player should know before the first big game; a table may have chosen other rules, see RULES. */
    HOW: [
        "Players take turns in seat order. A round is one turn for everybody.",
        "You are out when you have no Life Force left or concede. The last player or team wins.",
        "Everybody shares the locations. You control one if you have presence there and no opponent has.",
        "Force drain: you choose which opponent loses the Force. A team can drain the same player only once a round from one location.",
        "Battle: you choose whom to battle. A team defends together; your own teammates stay out of your attack.",
        "Without teams, others at that location may join either side or stay out. The original attacker and defenders are asked first, players who joined after them.",
        "A side adds up its power, and pays attrition and battle damage together. Whoever paid most so far chooses first and may pass; the last one has to pay.",
        "When your card says \"opponent\", you pick one. A lasting effect counts for all your opponents.",
        "Unique cards: each player may have their own, and a card out of play is out for its owner only.",
        "These games are not recorded and do not count for statistics."
    ],

    /** The options of a table (GameOptions): what each choice means while playing. */
    RULES: {
        battlePayments: {
            mostPaid: "Attrition and battle damage: whoever of the side paid most so far in the battle chooses first and may pass.",
            lastPayer: "Attrition and battle damage: whoever of the side paid last chooses first and may pass.",
            fixed: "Attrition and battle damage: a side always chooses in the same order; the first may pass."
        },
        teamForceDrains: {
            once: "Force drains: a team can drain the same player once a round from one location.",
            noLimit: "Force drains: every teammate may drain the same player from one location."
        },
        partnersJoinAttack: {
            "true": "Attacks: teammates with cards there are asked whether they join.",
            "false": "Attacks: teammates of the attacker stay out of the battle."
        },
        trueOutOfPlay: {
            owner: "Cards out of play: only their owner cannot play them again.",
            everyone: "Cards out of play: nobody can play them again. Copies already on the table stay."
        }
    },

    /** "battlePayments:mostPaid,trueOutOfPlay:owner" as sentences; what this page does not know is left out. */
    rulesOf: function (sent) {
        var lines = [];
        (sent || "").split(",").forEach(function (rule) {
            var at = rule.indexOf(":"), choices = BigGames.RULES[rule.slice(0, at)];
            if (choices && choices[rule.slice(at + 1)])
                lines.push(choices[rule.slice(at + 1)]);
        });
        return lines;
    }
};
