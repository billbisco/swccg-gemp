package com.gempukku.swccgo.logic.senate;

/** What one politician does that others do not. */
public enum Perk {
    NONE(""),
    CALMING("Making the case, lowers the rancor by 2 instead of raising it."),
    WHIP("Adds 1 to your roll call."),
    GAVEL("Lowers the rancor by 3 when joining."),
    CLERK("When joining, you draw a card."),
    MIRED("Accusations against him are 2 stronger."),
    TWO_MOUTHS("Thunders with both mouths: draws 2 destiny and you keep one."),
    ROARS("Thunder is worth 2 more."),
    UNDERDOG("Worth 2 more while you are behind."),
    ADVISER_OF_AMIDALA("Worth 2 more with Queen Amidala on the floor."),
    MENTOR("Queen Amidala is worth 1 more while he is on the floor."),
    IMMUNE("Cannot be accused."),
    COMMISSION("After he speaks, the other side's next speech is worth 1 less."),
    SECONDS_AKS_MOE("Worth 2 more with Aks Moe on the floor."),
    SUSPICIOUS("His accusations are 2 stronger."),
    CROWD("Worth 1 more for each delegate the other side has called to the floor."),
    EARNER("When he speaks, you activate 1 Force."),
    AMBITIOUS("Worth 1 more for each other delegate of yours with ambition.");

    private final String _text;

    Perk(String text) {
        _text = text;
    }

    public String getText() {
        return _text;
    }
}
