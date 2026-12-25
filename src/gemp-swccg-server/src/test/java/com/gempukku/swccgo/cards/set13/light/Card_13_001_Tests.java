package com.gempukku.swccgo.cards.set13.light;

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

public class Card_13_001_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "13_1");
                    put("luke", "1_19");
                    put("leia", "1_17");
                    put("obi", "1_21");
                    put("farm", "1_132");
                    put("cantina", "1_128");
                }},
                new HashMap<>() {{
                    put("arena", "11_94");
                    put("boonta", "11_79");
                    put("box", "11_75");
                }},
                60, 60,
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
    public void ACloseRaceStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("A Close Race", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.REFLECTIONS_III, card.getExpansionSet());
        assertEquals(Rarity.PM, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEFENSIVE_SHIELD);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEFENSIVE_SHIELD);
            add(Icon.REFLECTIONS_III);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void ACloseRaceSuspendsWattosBoxWhileYouOccupyThreeBattlegrounds() {
        for (boolean three : new boolean[]{true, false}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveCardsToSideOfTable(scn.GetLSCard("card"), scn.GetDSCard("box"));
            scn.MoveLocationToTable(scn.GetLSCard("farm"));
            scn.MoveLocationToTable(scn.GetLSCard("cantina"));
            scn.MoveCardsToLocation(scn.GetLSCard("farm"), scn.GetLSCard("luke"));
            scn.MoveCardsToLocation(scn.GetLSCard("cantina"), scn.GetLSCard("leia"));
            if (three)
                scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("obi"));
            scn.SkipToPhase(Phase.CONTROL);
            assertEquals(three, scn.GetDSCard("box").isSuspended());
        }
    }

    /** Dark Side wins a Podrace 25 to the given race total; returns the Force Light Side loses. */
    private int ForceLost(boolean shield, int... destinies) {
        var scn = GetScenario();
        scn.StartGame();
        if (shield)
            scn.MoveCardsToSideOfTable(scn.GetLSCard("card"));
        scn.MoveLocationToTable(scn.GetDSCard("arena"));
        scn.AttachCardsTo(scn.GetDSCard("arena"), scn.GetDSCard("boonta"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(scn.GetDSCard("boonta"), "Initiate a Podrace");
        scn.PassAllResponses();
        for (int n = 3; n <= 7; ++n) {
            scn.StackCardsOn(scn.GetDSCard("arena"), scn.GetDSDestiny(n));
            scn.GetDSDestiny(n).setRaceDestinyForPlayer(scn.DS);
        }
        for (int n : destinies) {
            scn.StackCardsOn(scn.GetDSCard("arena"), scn.GetLSDestiny(n));
            scn.GetLSDestiny(n).setRaceDestinyForPlayer(scn.LS);
        }
        int lost = scn.GetLSLostPileCount();
        scn.SkipToPhase(Phase.MOVE);
        for (int i = 0; i < 20 && scn.GetLSLostPileCount() == lost; ++i) {
            scn.PassAllResponses();
            if (scn.AwaitingLSForceLossPayment())
                scn.LSPayRemainingForceLossFromReserveDeck();
            else if (scn.GetCurrentDecision().getText().contains("performed first"))
                scn.PlayerDecided(scn.GetDecidingPlayer(), "0");
            else
                return 0;
        }
        return scn.GetLSLostPileCount() - lost;
    }

    @Test
    public void ACloseRaceLimitsForceLossToHalfOfRaceTotalDifferenceRoundedUp() {
        //test1: (25 - 18) / 2 = 3.5, rounded up; test2: without the shield; test3: the limit is above the loss
        assertEquals(4, ForceLost(true, 7, 6, 5)); //test1
        assertEquals(6, ForceLost(false, 7, 6, 5)); //test2
        assertEquals(6, ForceLost(true, 7)); //test3
    }
}
