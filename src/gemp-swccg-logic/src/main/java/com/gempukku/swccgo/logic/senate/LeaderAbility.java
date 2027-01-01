package com.gempukku.swccgo.logic.senate;

/** What the leader of a delegation does for it, besides being a politician. */
public enum LeaderAbility {
    LAST_HOPE("You start with 1 more card in hand."),
    STIR("Once each motion he may raise or lower the rancor by 2."),
    CHAIR("He chairs the Senate: a tie goes to you, and you add 1 to your roll call. He never thunders."),
    WOOKIEE("Your accusations are 2 stronger, and accusations against your side 2 weaker. Nobody likes to upset a Wookiee."),
    PATIENT("Making the case raises no rancor for anyone on your side, and is worth 3 more."),
    OBJECTION("Once each motion, when the other side thunders, he may object: they use 1 Force or the speech is worth 2 less."),
    BUY("You activate 1 more Force before each motion, and once each motion you may use up to 3 Force to buy 2 votes for each."),
    DELAY("The first speech of the other side on each motion is worth 1 less."),
    DEFLECT("Once a match, when you would cause an uproar, he blames somebody else: the speech is lost, but not the motion."),
    SALON("When she speaks, you draw a card.");

    private final String _text;

    LeaderAbility(String text) {
        _text = text;
    }

    public String getText() {
        return _text;
    }
}
