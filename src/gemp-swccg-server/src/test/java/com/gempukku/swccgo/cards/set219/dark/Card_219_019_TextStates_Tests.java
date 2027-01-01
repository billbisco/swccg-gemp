package com.gempukku.swccgo.cards.set219.dark;

import com.gempukku.swccgo.cards.textstates.ModernTextStateTestBase;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.time.LocalDate;
import java.util.List;

import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** The Emperor, Relentless (219_19): older texts.  */
public class Card_219_019_TextStates_Tests extends ModernTextStateTestBase {
    private VirtualTableScenario start(String id) {
        var scn = game(cards("projection", "6_56", "luke", "1_19", "jedi", "9_24", "obiwan", "1_21", "yoda", "15_17", "qui", "11_10", "mace", "12_35", "lobot", "1_28"),
                cards("emperor", id, "city", "201_38", "xizor", "10_45", "guri", "10_41", "vigo", "10_53", "coruscant", "12_165", "bay", "12_166", "drawer", "1_194"));
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("coruscant"));
        scn.MoveLocationToTable(scn.GetDSCard("city"));
        scn.MoveLocationToTable(scn.GetDSCard("bay"));
        return scn;
    }

    @Test
    public void TheEmperorPrintedText() {
        var emperor = start("219_19o").GetDSCard("emperor");
        assertTextState(emperor, "219_19", "Printed", LocalDate.of(2022, 8, 10));
        assertGameText("Destiny +1 for each Black Sun agent or Jedi on table (limit +5) when drawn for destiny. Deploys only to Coruscant. Never deploys or moves (even if carried) to a site opponent occupies. May cancel Projection Of A Skywalker here. Immune to attrition.", emperor);
        assertEquals("The Emperor", emperor.getBlueprint().getDisplayTitle());
        assertEquals(1, emperor.getBlueprint().getDestiny(), 0);
        assertEquals(5, emperor.getBlueprint().getDeployCost(), 0);
        assertEquals(4, emperor.getBlueprint().getPower(), 0);
        assertEquals(7, emperor.getBlueprint().getAbility(), 0);
        assertEquals(9, emperor.getBlueprint().getForfeit(), 0);
    }

    @Test
    public void TheEmperorPrintedDeploysOnlyToCoruscantNotWhereOpponentOccupies() {
        for (String id : List.of("219_19o", "219_19")) {
            var scn = start(id);
            scn.MoveCardsToLocation(scn.GetDSCard("bay"), scn.GetLSCard("luke"));
            scn.MoveCardsToDSHand(scn.GetDSCard("emperor"));
            ready(scn, DS, Phase.DEPLOY, 8);
            scn.DSDeployCard(scn.GetDSCard("emperor"));
            if (id.equals("219_19o")) {
                if (scn.DSDecisionAvailable("Choose where to deploy")) {
                    assertTrue(scn.DSHasCardChoiceAvailable(scn.GetDSCard("city")));
                    assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("bay")));
                    assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSStartingLocation()));
                    scn.DSChooseCard(scn.GetDSCard("city"));
                }
                scn.PassAllResponses();
                assertAtLocation(scn.GetDSCard("city"), scn.GetDSCard("emperor"));
            } else {
                assertTrue(scn.DSHasCardChoiceAvailable(scn.GetDSStartingLocation()));
            }
        }
    }

    /** Dark Side draws The Emperor for its only battle destiny. */
    private int destinyDrawn(String... jediAndAgents) {
        var scn = start("219_19o");
        for (String name : jediAndAgents) {
            boolean light = List.of("jedi", "obiwan", "yoda", "qui").contains(name);
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), light ? scn.GetLSCard(name) : scn.GetDSCard(name));
        }
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("lobot"), scn.GetDSFiller(1), scn.GetDSFiller(2), scn.GetDSFiller(3), scn.GetDSFiller(4));
        ready(scn, DS, Phase.BATTLE, 3);
        scn.DSInitiateBattle(site);
        stepUntil(scn, scn::AwaitingDSWeaponsSegmentActions);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("emperor"));
        stepUntil(scn, scn::IsReachedDamageSegment);
        return scn.GetDSTotalDestiny();
    }

    @Test
    public void TheEmperorPrintedDestinyPlusOneForEachBlackSunAgentOrJediOnTable() {
        assertEquals(1, destinyDrawn());
        assertEquals(1 + 2, destinyDrawn("jedi", "vigo"));
        assertEquals(1 + 5, destinyDrawn("jedi", "obiwan", "yoda", "qui", "vigo", "guri"));
    }

    @Test
    public void TheEmperorPrintedMayCancelProjectionOfASkywalkerHere() {
        var scn = start("219_19o");
        scn.MoveCardsToLocation(scn.GetDSCard("city"), scn.GetDSCard("emperor"));
        scn.AttachCardsTo(scn.GetDSCard("city"), scn.GetLSCard("projection"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(scn.GetDSCard("emperor"), "Cancel Projection");
        if (mayChoose(scn, DS, scn.GetLSCard("projection"))) scn.DSChooseCard(scn.GetLSCard("projection"));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("projection"));
    }
}
