package com.gempukku.swccgo.cards.set2.light;

import com.gempukku.swccgo.cards.textstates.TextStateTestBase;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import java.time.LocalDate;
import java.util.Map;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Text states of Attack Run (2_42o; docs/legacy-versions.md "Text states").
 * Z counts every TIE pilot present, as 2_42d. As printed Proton Torpedoes are immune to Overload only during an Attack Run
 * (the errata: always).
 */
public class Card_2_042_TextStates_Tests extends TextStateTestBase {
    @Test
    public void AttackRunPrintedTextAndStatsAreCorrect() {
        var scn = ground(Map.of("card", "2_42o"), Map.of());
        var card = scn.GetLSCard("card");
        assertTextState(card, "2_42", "Printed",
                "Deploy on Death Star: Trench. During your move phase, you may make an Attack Run as follows: Enter Trench: Move up to 3 of your starfighters into trench (for free). Dark Side may immediately follow with up to 3 TIEs (for free). Provide Cover: Identify your lead starfighter (Proton Torpedoes* required) and wingmen (if any). Turbolaser Batteries and TIEs with weapons may now target your starfighters (wingmen first, then lead if no wingmen remaining). Hit starfighters are immediately lost. It's Away!: Draw two destiny. Pull Up!: All starfighters now move to Death Star system (for free). If (total destiny + X + Y - Z) > 15, Death Star is 'blown away.' X = ability of lead pilot or 3 if Targeting Computer is present. Y = total sites at largest Rebel Base (Yavin 4 or Hoth). Z = highest ability of TIE pilots present. *Immune to Overload during Attack Run.",
                LocalDate.of(1996, 7, 1), LocalDate.of(2002, 1, 29));
        var blueprint = card.getBlueprint();
        assertEquals(Uniqueness.UNIQUE, blueprint.getUniqueness());
        assertEquals(0, blueprint.getDestiny(), VirtualTableScenario.epsilon);
    }

    private static VirtualTableScenario attackRun(String id) {
        var scn = ground(Map.of("attackRun", id, "warRoom", "1_139", "trench", "2_62", "deathStar", "7_117", "red1", "1_144", "leader", "1_29", "torpedoes", "1_158"), Map.of());
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("warRoom"));
        scn.MoveLocationToTable(scn.GetLSCard("deathStar"));
        scn.MoveLocationToTable(scn.GetLSCard("trench"));
        scn.AttachCardsTo(scn.GetLSCard("trench"), scn.GetLSCard("attackRun"));
        scn.MoveCardsToLocation(scn.GetLSCard("deathStar"), scn.GetLSCard("red1"));
        scn.BoardAsPilot(scn.GetLSCard("red1"), scn.GetLSCard("leader"));
        scn.AttachCardsTo(scn.GetLSCard("red1"), scn.GetLSCard("torpedoes"));
        scn.SkipToLSTurn(Phase.MOVE);
        return scn;
    }

    private static boolean torpedoesImmuneToOverload(VirtualTableScenario scn) {
        return scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), scn.GetLSCard("torpedoes"), Title.Overload);
    }

    @Test
    public void AttackRunPrintedMakesTorpedoesImmuneToOverloadOnlyDuringTheAttackRun() {
        var scn = attackRun("2_42o");
        assertFalse(torpedoesImmuneToOverload(scn));
        scn.PrepareLSDestiny(7);
        scn.PrepareLSDestiny(6);
        scn.LSUseCardAction(scn.GetLSCard("attackRun"));
        scn.PassAllResponses();
        scn.LSExpectDecision("Choose provide cover action");
        assertTrue(torpedoesImmuneToOverload(scn));
        scn.PassResponses("Choose provide cover action");
        scn.PassAllResponses();
        // 7 + 6 + 3 (Red Leader 2, one Yavin 4 site) = 16
        assertTrue(scn.game().getModifiersQuerying().isBlownAway(scn.gameState(), Filters.title(Title.Death_Star, true)));

        assertTrue(torpedoesImmuneToOverload(attackRun("2_42")));
    }
}
