package com.gempukku.swccgo.cards.set200.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_200_028_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "200_28");
                    put("luke", "1_19");
                    put("rebel", "1_28");
                    put("site", "4_87");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("tk", "1_194");
                    put("tk2", "1_194");
                    put("eisley", "1_295");
                    put("strike", "7_229");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void SimpleTricksAndNonsenseStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Simple Tricks And Nonsense", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_0, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEFENSIVE_SHIELD);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEFENSIVE_SHIELD);
            add(Icon.REFLECTIONS_III);
            add(Icon.VIRTUAL_DEFENSIVE_SHIELD);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Dark Side drains at the Dagobah Swamp (not a battleground); Light Side may occupy a battleground, Dark Side one or two. */
    private VirtualTableScenario Drain(boolean lightOccupies, boolean twoDark) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToSideOfTable(scn.GetLSCard("card"));
        scn.MoveLocationToTable(scn.GetDSCard("eisley"));
        scn.MoveLocationToTable(scn.GetLSCard("site"));
        scn.MoveCardsToLocation(scn.GetLSCard("site"), scn.GetDSCard("vader"));
        if (lightOccupies)
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        if (twoDark) {
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("tk"));
            scn.MoveCardsToLocation(scn.GetDSCard("eisley"), scn.GetDSCard("tk2"));
        }
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(scn.GetLSCard("site"));
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void SimpleTricksAndNonsenseCancelsForceDrainAtNonBattleground() {
        assertFalse(Drain(true, false).AwaitingLSForceLossPayment());
    }

    @Test
    public void SimpleTricksAndNonsenseRequiresYouToOccupyBattlegroundAndOpponentFewerThanTwo() {
        assertTrue(Drain(false, false).AwaitingLSForceLossPayment());
        assertTrue(Drain(true, true).AwaitingLSForceLossPayment());
    }

    @Test
    public void SimpleTricksAndNonsenseCancelsOpponentsForceRetrieval() {
        for (boolean lightOccupies : new boolean[]{true, false}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveCardsToSideOfTable(scn.GetLSCard("card"), scn.GetDSCard("strike"));
            scn.MoveLocationToTable(scn.GetDSCard("eisley"));
            scn.MoveCardsToLocation(scn.GetDSCard("eisley"), scn.GetDSCard("vader"), scn.GetLSCard("rebel"));
            if (lightOccupies)
                scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
            scn.MoveCardsToTopOfDSLostPile(scn.GetDSFiller(1));
            if (!lightOccupies)
                scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("tk"));
            scn.SkipToPhase(Phase.BATTLE);
            scn.DSUseCardAction(scn.GetDSCard("eisley"), "Initiate battle");
            scn.PassAllResponses();
            assertEquals(lightOccupies ? 1 : 0, scn.GetDSLostPileCount());
        }
    }
}
