package com.gempukku.swccgo.cards.set13.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Conduct Your Search */
public class Card_13_062o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("forest", "8_74"); // Endor: Great Forest
                    put("scout", "8_10"); // Endor Scout Trooper
                    put("trooper", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("card", "13_62o");
                    put("controls", "1_210"); // Blast Door Controls
                    put("shield", "3_111"); // The Shield Doors Must Be Closed
                    put("irol", "8_113"); // Irol
                    put("stormtrooper", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                "anything_goes");
    }

    @Test
    public void ConductYourSearchPrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Conduct Your Search", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.REFLECTIONS_III);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
    }

    @Test
    public void ConductYourSearchPrintedTakesCardWithDoorInTitleIntoHandOncePerTurn() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToBottomOfDSReserveDeck(scn.GetDSCard("controls"), scn.GetDSCard("shield"));
        scn.DSUseCardAction(scn.GetDSCard("card"), "Take card into hand from Reserve Deck");
        scn.PassAllResponses();
        assertEquals(2, scn.DSGetSelectableCount());
        scn.DSChooseCard(scn.GetDSCard("controls"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("controls"));
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }

    @Test
    public void ConductYourSearchPrintedRebelScoutsArePowerMinusOneAndForfeitMinusThreeAtEndorSitesWhereYouHaveScout() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("forest"));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetLSCard("forest"), scn.GetLSCard("scout"), scn.GetLSCard("trooper"), scn.GetDSCard("stormtrooper"));
        assertEquals(2, scn.GetPower(scn.GetLSCard("scout")));
        assertEquals(3, scn.GetForfeit(scn.GetLSCard("scout")));
        scn.MoveCardsToLocation(scn.GetLSCard("forest"), scn.GetDSCard("irol"));
        assertEquals(2 - 1, scn.GetPower(scn.GetLSCard("scout")));
        assertEquals(0, scn.GetForfeit(scn.GetLSCard("scout")));
        assertEquals(1, scn.GetPower(scn.GetLSCard("trooper")));
        assertEquals(2, scn.GetForfeit(scn.GetLSCard("trooper")));
    }
}
