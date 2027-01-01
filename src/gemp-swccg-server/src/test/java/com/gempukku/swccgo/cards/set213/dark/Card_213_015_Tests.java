package com.gempukku.swccgo.cards.set213.dark;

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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** There Are Many Hunting You Now */
public class Card_213_015_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("han", "1_11"); // Han Solo
                }},
                new HashMap<>() {{
                    put("card", "213_15"); // There Are Many Hunting You Now
                    put("sister", "213_11"); // Ninth Sister
                    put("snowtrooper", "3_91"); // Snowtrooper
                    put("vader", "1_168"); // Darth Vader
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
    public void ThereAreManyHuntingYouNowStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("There Are Many Hunting You Now", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(ExpansionSet.SET_13, card.getExpansionSet());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.VIRTUAL_SET_13);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void ThereAreManyHuntingYouNowStacksTopCardOfLostPileAsHatredCardAndOpponentMayLoseOneForce() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var luke = scn.GetLSCard("luke");
        var snowtrooper = scn.GetDSCard("snowtrooper");

        StackHatredCard(scn);
        assertTrue(scn.IsStackedOn(luke, snowtrooper));
        assertTrue(snowtrooper.isHatredCard());
        int lost = scn.GetLSLostPileCount();
        scn.LSChooseYes();
        scn.PassAllResponses();
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(lost + 1, scn.GetLSLostPileCount());
        assertFalse(luke.isGameTextCanceled());
        scn.LSPass();
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardActionAvailable(card));
    }

    @Test
    public void ThereAreManyHuntingYouNowCancelsGameTextOfCharacterWhenOpponentLosesNoForce() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");

        StackHatredCard(scn);
        scn.LSChooseNo();
        scn.PassAllResponses();
        assertTrue(luke.isGameTextCanceled());
    }

    @Test
    public void ThereAreManyHuntingYouNowNeedsYourInquisitorWithOpponentsCharacter() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var luke = scn.GetLSCard("luke");
        var snowtrooper = scn.GetDSCard("snowtrooper");
        var vader = scn.GetDSCard("vader");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(card);
        scn.MoveCardsToLocation(dsSite, vader, luke);
        scn.MoveCardsToTopOfDSLostPile(snowtrooper);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardActionAvailable(card));
    }

    private void StackHatredCard(VirtualTableScenario scn) {
        var card = scn.GetDSCard("card");
        var dsSite = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(card);
        scn.MoveCardsToLocation(dsSite, scn.GetDSCard("sister"), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("han"));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("snowtrooper"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(card, "Hatred");
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetLSCard("han")));
        scn.DSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
    }
}
