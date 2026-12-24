package com.gempukku.swccgo.cards.set200.light;

import com.gempukku.swccgo.cards.ModernTextStateSupport;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/** Your Insight Serves You Well (V): the first published text (200_32o) against today's card (200_32). */
public class Card_200_032_TextStates_Tests extends ModernTextStateSupport {
    private VirtualTableScenario start(String id) {
        var scn = table(cards("shield=" + id, "luke=1_19", "leia=1_17", "ben=1_21", "cantina=1_128", "boonta=11_24"), cards("wattos=11_75", "scanner=1_266", "insert=1_208", "storm=1_194", "arena=11_94"));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("shield"));
        return scn;
    }

    @Test
    public void YourInsightServesYouWellOriginalText() {
        identity("200_32o", "Printed", "Plays on table. Scanning Crew is canceled. If an 'insert' card was just inserted or revealed, it is canceled. You lose no Force to Boonta Eve Podrace. While you occupy three battlegrounds, Watto's Box is suspended.",
                Icon.DEFENSIVE_SHIELD, Icon.REFLECTIONS_III, Icon.VIRTUAL_DEFENSIVE_SHIELD);
    }

    @Test
    public void YourInsightServesYouWellOriginalSuspendsWattosBoxWhileYouOccupyThreeBattlegrounds() {
        for (String id : List.of("200_32o", "200_32")) {
            var scn = start(id);
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("wattos"));
            scn.MoveLocationToTable(scn.GetLSCard("cantina"));
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("leia"));
            stepTo(scn, DS, Phase.DEPLOY);
            assertFalse(scn.GetDSCard("wattos").isSuspended());
            scn.MoveCardsToLocation(scn.GetLSCard("cantina"), scn.GetLSCard("ben"));
            stepTo(scn, DS, Phase.BATTLE);
            assertEquals(id.endsWith("o"), scn.GetDSCard("wattos").isSuspended());
        }
    }

    @Test
    public void YourInsightServesYouWellOriginalCancelsAnInsertCardWhenInserted() {
        for (String id : List.of("200_32o", "200_32")) {
            var scn = start(id);
            scn.MoveCardsToDSHand(scn.GetDSCard("insert"));
            stepTo(scn, DS, Phase.DEPLOY);
            scn.DSPlayCard(scn.GetDSCard("insert"));
            settle(scn);
            assertEquals(id.endsWith("o"), scn.GetDSLostPile().contains(scn.GetDSCard("insert")));
            assertEquals(!id.endsWith("o"), scn.GetDSCard("insert").isInserted());
        }
    }

    @Test
    public void YourInsightServesYouWellOriginalLosesNoForceToBoontaEvePodrace() {
        for (String id : List.of("200_32o", "200_32")) {
            var scn = start(id);
            scn.MoveLocationToTable(scn.GetDSCard("arena"));
            scn.AttachCardsTo(scn.GetDSCard("arena"), scn.GetLSCard("boonta"));
            stepTo(scn, DS, Phase.DEPLOY);
            assertEquals(id.endsWith("o"), querying(scn).getForceToLoseFromCardLimit(scn.gameState(), LS, scn.GetLSCard("boonta")) == 0);
        }
    }

    @Test
    public void YourInsightServesYouWellOriginalSaysNothingAboutCombatCards() {
        for (String id : List.of("200_32o", "200_32")) {
            var scn = start(id);
            stepTo(scn, DS, Phase.DEPLOY);
            assertEquals(!id.endsWith("o"), querying(scn).hasFlagActive(scn.gameState(), com.gempukku.swccgo.logic.modifiers.ModifierFlag.MAY_ONLY_USE_ONE_COMBAT_CARD_PER_TURN, DS));
        }
    }
}
