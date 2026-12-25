package com.gempukku.swccgo.cards.set4.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Do, Or Do Not */
public class Card_4_021o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "4_21o"); // Do, Or Do Not
                    put("luke", "1_19"); // Luke Skywalker
                    put("sense", "1_109"); // Sense
                }},
                new HashMap<>() {{
                    put("back", "1_272"); // The Empire's Back
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void DoOrDoNotPrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Do, Or Do Not", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Dark Side plays an Interrupt, and Light Side plays Sense on it and draws the given destiny. */
    private void SenseInterrupt(VirtualTableScenario scn, int destiny) {
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.MoveCardsToDSHand(scn.GetDSCard("back"));
        scn.EnsureDSForcePile(4);
        scn.MoveCardsToLSHand(scn.GetLSCard("sense"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.PrepareLSDestiny(destiny);
        scn.DSPlayCard(scn.GetDSCard("back"), "Take");
        for (int i = 0; i < 20 && !(scn.LSAnyDecisionsAvailable() && scn.LSCardPlayAvailable(scn.GetLSCard("sense"))); i++) scn.PlayerPass(scn.GetDecidingPlayer());
        scn.LSPlayCard(scn.GetLSCard("sense"));
        scn.LSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
    }

    @Test
    public void DoOrDoNotPrintedMakesPlayerLoseTwoForceAfterSuccessfulSenseWhichIsLostInterrupt() {
        var scn = GetScenario();
        scn.StartGame();
        SenseInterrupt(scn, 1);
        assertTrue(scn.AwaitingLSForceLossPayment());
        scn.LSPayForceLossFromReserveDeck();
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertTrue(scn.GetLSLostPile().contains(scn.GetLSCard("sense")));
        assertEquals(1 + 2, scn.GetLSLostPileCount());
    }

    @Test
    public void DoOrDoNotPrintedDoesNotMakePlayerLoseForceAfterFailedSense() {
        var scn = GetScenario();
        scn.StartGame();
        SenseInterrupt(scn, 5);
        assertTrue(scn.GetLSLostPile().contains(scn.GetLSCard("sense")));
        assertEquals(1, scn.GetLSLostPileCount());
    }
}
