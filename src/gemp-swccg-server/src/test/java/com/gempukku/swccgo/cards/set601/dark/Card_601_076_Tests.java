package com.gempukku.swccgo.cards.set601.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_601_076_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("card", "601_76");
                    put("wing", "1_173");
                    put("black2", "1_299");
                    put("tk", "1_194");
                    put("tie", "1_304");
                    put("roll", "1_270");
                    put("kessel", "1_288");
                }},
                20, 20,
                StartingSetup.LSStartingLocation("1_135"),
                StartingSetup.DSStartingLocation("1_289"),
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void CombatResponseVStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Combat Response", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.DEATH_STAR_II);
            add(Icon.LEGACY_BLOCK_7);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void CombatResponseVDeploysMatchingStarfighterAndPilotTogether() {
        for (boolean pilot : new boolean[]{true, false}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveCardsToSideOfTable(scn.GetDSCard("card"));
            scn.MoveCardsToDSHand(pilot ? scn.GetDSCard("wing") : scn.GetDSCard("black2"), scn.GetDSCard("tk"));
            scn.EnsureDSForcePile(10);
            scn.SkipToPhase(Phase.DEPLOY);
            scn.MoveCardsToTopOfDSReserveDeck(pilot ? scn.GetDSCard("black2") : scn.GetDSCard("wing"), scn.GetDSCard("tie"));
            scn.DSUseCardAction(scn.GetDSCard("card"));
            scn.DSChooseCard(pilot ? scn.GetDSCard("wing") : scn.GetDSCard("black2"));
            scn.PassAllResponses();
            assertEquals(1, scn.DSGetSelectableCount());
            scn.DSChooseCard(pilot ? scn.GetDSCard("black2") : scn.GetDSCard("wing"));
            scn.PassAllResponses();
            scn.DSChooseCard(scn.GetDSStartingLocation());
            scn.PassAllResponses();
            assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("black2"));
            assertTrue(scn.IsAboardAsPilot(scn.GetDSCard("black2"), scn.GetDSCard("wing")));
            scn.LSPass();
            assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
        }
    }

    @Test
    public void CombatResponseVRelocatesUniqueTIEToSystemWithinThreeParsecsForOneForce() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToSideOfTable(scn.GetDSCard("card"));
        scn.MoveLocationToTable(scn.GetDSCard("kessel"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("black2"), scn.GetDSCard("tie"));
        scn.BoardAsPilot(scn.GetDSCard("black2"), scn.GetDSCard("wing"));
        scn.EnsureDSForcePile(5);
        scn.SkipToPhase(Phase.MOVE);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("card"));
        scn.DSChooseCard(scn.GetDSCard("black2"));
        scn.DSChooseCard(scn.GetDSCard("kessel"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("kessel"), scn.GetDSCard("black2"));
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("tie"));
        assertEquals(force - 1, scn.GetDSForcePileCount());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }

    @Test
    public void CombatResponseVCancelsTallonRoll() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToSideOfTable(scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("tie"), scn.GetLSCard("xwing"));
        scn.MoveCardsToDSHand(scn.GetDSCard("roll"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(scn.GetDSCard("roll"));
        scn.DSChooseCard(scn.GetDSCard("tie"));
        scn.DSChooseCard(scn.GetLSCard("xwing"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("roll"));
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("tie"), scn.GetLSCard("xwing"));
    }
}
