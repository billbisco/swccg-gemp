package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/** Limited Resources */
public class Card_1_255_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146"); // X-wing
                    put("tatooine", "1_127"); // Tatooine
                    put("tanks", "1_36"); // Fusion Generator Supply Tanks
                }},
                new HashMap<>() {{
                    put("card", "1_255"); // Limited Resources
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void LimitedResourcesStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Limited Resources", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private int GetForceLost(boolean yourTurn, boolean tanksAboard) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("xwing"));
        if (tanksAboard)
            scn.AttachCardsTo(scn.GetLSCard("xwing"), scn.GetLSCard("tanks"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.MoveCardsToLSHand(scn.GetLSFillerRange(2));
        if (yourTurn)
            scn.SkipToPhase(Phase.CONTROL);
        else {
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.LSPass();
        }
        int lost = scn.GetLSLostPileCount();
        scn.DSPlayCard(scn.GetDSCard("card"));
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("card"));
        return scn.GetLSLostPileCount() - lost;
    }

    @Test
    public void LimitedResourcesMakesOpponentLoseTwoForceOrFourDuringYourTurn() {
        assertEquals(4, GetForceLost(true, false));
        assertEquals(2, GetForceLost(false, false));
    }

    @Test
    public void LimitedResourcesLossIsReducedByTwoIfOpponentHasFusionGeneratorSupplyTanksAboardStarship() {
        assertEquals(4 - 2, GetForceLost(true, true));
    }

    @Test
    public void LimitedResourcesRequiresOpponentToHaveTwoCardsOrLessInHand() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.MoveCardsToLSHand(scn.GetLSFillerRange(3));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("card")));
    }
}
