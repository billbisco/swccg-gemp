package com.gempukku.swccgo.cards.set217.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Unlimited Power! */
public class Card_217_024_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("card", "217_24"); // Unlimited Power!
                    put("emperor", "9_109"); // Emperor Palpatine
                    put("maul", "11_54"); // Darth Maul
                    put("vader", "1_168"); // Darth Vader
                    put("sidious", "14_78"); // Darth Sidious
                    put("city", "7_277"); // Coruscant: Imperial City
                    put("trooper", "3_91"); // Snowtrooper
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
    public void UnlimitedPowerStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Unlimited Power!", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(ExpansionSet.SET_17, card.getExpansionSet());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.VIRTUAL_SET_17);
            add(Icon.SIDIOUS);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void UnlimitedPowerMakesEmperorAndMaulLost() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var emperor = scn.GetDSCard("emperor");
        var maul = scn.GetDSCard("maul");
        var vader = scn.GetDSCard("vader");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, emperor, maul, vader);
        scn.MoveCardsToDSHand(card);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(card);
        scn.PassAllResponses();
        scn.DSChooseCard(emperor);
        scn.PassAllResponses();
        assertTrue(scn.GetDSLostPile().contains(emperor));
        assertTrue(scn.GetDSLostPile().contains(maul));
        assertAtLocation(dsSite, vader);
    }

    @Test
    public void UnlimitedPowerSwapsTwoCardsFromHandAtStartOfYourTurnWithSidiousOnCoruscant() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var vader = scn.GetDSCard("vader");

        SkipToStartOfDarkTurn(scn, true);
        int hand = scn.GetDSHandCount();
        int reserve = scn.GetDSReserveDeckCount();
        scn.DSUseCardAction(card);
        scn.DSChooseCard(vader); // the other card is the only one left in hand
        scn.PassAllResponses();
        assertEquals(hand, scn.GetDSHandCount());
        assertEquals(reserve, scn.GetDSReserveDeckCount());
    }

    @Test
    public void UnlimitedPowerOffersNothingWithoutSidiousOnCoruscant() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");

        SkipToStartOfDarkTurn(scn, false);
        assertFalse(scn.DSCardActionAvailable(card));
    }

    private void SkipToStartOfDarkTurn(VirtualTableScenario scn, boolean sidiousOnCoruscant) {
        var city = scn.GetDSCard("city");
        scn.StartGame();
        scn.MoveLocationToTable(city);
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        scn.MoveCardsToLocation(sidiousOnCoruscant ? city : scn.GetDSStartingLocation(), scn.GetDSCard("sidious"));
        scn.MoveCardsToDSHand(scn.GetDSCard("vader"), scn.GetDSCard("trooper"));
        scn.SkipToDSTurn();
    }
}
