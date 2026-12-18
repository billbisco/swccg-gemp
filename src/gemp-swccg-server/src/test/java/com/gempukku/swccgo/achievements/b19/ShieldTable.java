package com.gempukku.swccgo.achievements.b19;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import java.util.HashMap;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Defensive Shields on table. Each player's Starting Effect (Dark: Fear Is My Ally, 13_69; Light: An Unusual Amount
 * Of Fear, 13_5: "Three times per game, may play a Defensive Shield from here, as if from hand") holds one shield,
 * which the player plays for real in a deploy phase; the shields played on earlier turns are put on the table first.
 * Ten different Reflections III shields a side (shields are unique).
 */
final class ShieldTable {
    static final List<String> DARK_SHIELDS = List.of("13_51", "13_52", "13_54", "13_61", "13_63", "13_66", "13_68", "13_72", "13_78", "13_81");
    static final List<String> LIGHT_SHIELDS = List.of("13_1", "13_15", "13_16", "13_22", "13_3", "13_30", "13_35", "13_37", "13_4", "13_44");

    private ShieldTable() {
    }

    static VirtualTableScenario table() {
        return B19Table.open(
                new HashMap<>() {{
                    put("fear", "13_5");
                    for (int i = 0; i < LIGHT_SHIELDS.size(); i++)
                        put("shield" + (i + 1), LIGHT_SHIELDS.get(i));
                }},
                new HashMap<>() {{
                    put("fear", "13_69");
                    for (int i = 0; i < DARK_SHIELDS.size(); i++)
                        put("shield" + (i + 1), DARK_SHIELDS.get(i));
                }});
    }

    /**
     * Dark: shields 1 to {@code onTable} on table, Fear Is My Ally with shield {@code onTable + 1} under it; Dark plays
     * it in its first deploy phase.
     */
    static void darkPlaysShieldWith(VirtualTableScenario scn, int onTable) {
        var fear = scn.GetDSCard("fear");
        var shield = scn.GetDSCard("shield" + (onTable + 1));
        scn.MoveCardsToDSSideOfTable(fear);
        for (int i = 1; i <= onTable; i++)
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("shield" + i));
        scn.StackCardsOn(fear, shield);
        scn.SkipToPhase(Phase.DEPLOY);

        scn.DSUseCardAction(fear, "Defensive Shield");
        scn.DSChooseCard(shield);
        scn.PassAllResponses();

        assertTrue(shield.getZone().isInPlay());
        assertEquals(onTable + 1, onTable(scn, scn.DS));
    }

    /** Light: as {@link #darkPlaysShieldWith}, in Light's first deploy phase. */
    static void lightPlaysShieldWith(VirtualTableScenario scn, int onTable) {
        var fear = scn.GetLSCard("fear");
        var shield = scn.GetLSCard("shield" + (onTable + 1));
        scn.MoveCardsToLSSideOfTable(fear);
        for (int i = 1; i <= onTable; i++)
            scn.MoveCardsToLSSideOfTable(scn.GetLSCard("shield" + i));
        scn.StackCardsOn(fear, shield);
        scn.SkipToLSTurn(Phase.DEPLOY);

        scn.LSUseCardAction(fear, "Defensive Shield");
        scn.LSChooseCard(shield);
        scn.PassAllResponses();

        assertTrue(shield.getZone().isInPlay());
        assertEquals(onTable + 1, onTable(scn, scn.LS));
    }

    /** The player's Defensive Shields in play. */
    static int onTable(VirtualTableScenario scn, String player) {
        return (int) scn.gameState().getCardsInPlay().stream()
                .filter(card -> player.equals(card.getOwner())
                        && card.getBlueprint().getCardCategory() == com.gempukku.swccgo.common.CardCategory.DEFENSIVE_SHIELD)
                .count();
    }
}
