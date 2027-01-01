package com.gempukku.swccgo.cards.set6.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_6_151_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("sense", "1_109");
                }},
                new HashMap<>() {{
                    put("ornament", "6_151");
                    put("ornament2", "6_151");
                    put("chevin", "6_99");
                    put("bib", "6_98");
                    put("vader", "1_168");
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
    public void AbyssinOrnamentStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("ornament").getBlueprint();

        assertEquals("Abyssin Ornament", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Three Stormtroopers are on table and three cards are in the Lost Pile; the Interrupt targets a trooper. */
    private void TargetStormtrooper(VirtualTableScenario scn, int destiny) {
        var ornament = scn.GetDSCard("ornament");
        var ornament2 = scn.GetDSCard("ornament2");
        var vader = scn.GetDSCard("vader");
        var dsLocation = scn.GetDSStartingLocation();
        var lsLocation = scn.GetLSStartingLocation();
        scn.MoveCardsToDSHand(ornament, ornament2);
        scn.MoveCardsToLocation(dsLocation, scn.GetDSFiller(1), scn.GetDSFiller(2));
        scn.MoveCardsToLocation(lsLocation, scn.GetDSFiller(3), vader);
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSFiller(4), scn.GetDSFiller(5), scn.GetDSFiller(6), scn.GetDSFiller(7));
        scn.SkipToPhase(Phase.CONTROL);
        scn.PrepareDSDestiny(destiny);
        scn.DSPlayCard(ornament, "Target non-unique character");
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetDSFiller(1), scn.GetDSFiller(3)));
        assertFalse(scn.DSHasCardChoiceAvailable(vader));
        scn.DSChooseCard(scn.GetDSFiller(1));
        scn.PassAllResponses();
    }

    @Test
    public void AbyssinOrnamentRetrievesForceEqualToCopiesOnTableIfDestinyIsLess() {
        var scn = GetScenario();
        //test1: destiny 2 < 3 copies: 3 of the 4 cards come back
        //test2: a Used Interrupt
        //test3: only once per game
        var ornament = scn.GetDSCard("ornament");
        var ornament2 = scn.GetDSCard("ornament2");

        scn.StartGame();
        TargetStormtrooper(scn, 2);
        assertEquals(1, scn.GetDSLostPileCount()); //test1
        assertInZone(Zone.USED_PILE, ornament); //test2
        scn.LSPass();
        assertFalse(scn.DSCardPlayAvailable(ornament2, "Target non-unique character")); //test3
    }

    @Test
    public void AbyssinOrnamentRetrievesNothingIfDestinyEqualsCopiesOnTable() {
        var scn = GetScenario();
        var ornament = scn.GetDSCard("ornament");

        scn.StartGame();
        TargetStormtrooper(scn, 3);
        assertEquals(4, scn.GetDSLostPileCount());
        assertInZone(Zone.USED_PILE, ornament);
    }

    @Test
    public void AbyssinOrnamentMayTargetOpponentsCharacterButCountsYourCopies() {
        var scn = GetScenario();
        //opponent's Rebel Trooper: you have no copy on table, so destiny 0 is not less than 0
        var ornament = scn.GetDSCard("ornament");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToDSHand(ornament);
        scn.MoveCardsToLocation(dsLocation, scn.GetLSFiller(1), scn.GetLSFiller(2));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSFiller(4));
        scn.SkipToPhase(Phase.CONTROL);
        scn.PrepareDSDestiny(0);
        scn.DSPlayCard(ornament, "Target non-unique character");
        scn.DSChooseCard(scn.GetLSFiller(1));
        scn.PassAllResponses();
        assertEquals(1, scn.GetDSLostPileCount());
    }

    @Test
    public void AbyssinOrnamentRetrievalIsImmuneToSense() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var sense = scn.GetLSCard("sense");
        var ornament = scn.GetDSCard("ornament");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToDSHand(ornament);
        scn.MoveCardsToLSHand(sense);
        scn.MoveCardsToLocation(dsLocation, luke, scn.GetDSFiller(1));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(ornament, "Target non-unique character");
        scn.DSChooseCard(scn.GetDSFiller(1));
        assertFalse(scn.LSCardPlayAvailable(sense));
    }

    @Test
    public void AbyssinOrnamentTakesNonUniqueAlienIntoHandFromReserveDeck() {
        var scn = GetScenario();
        //test1: this use may be canceled with Sense
        //test2: only non-unique aliens may be taken
        var luke = scn.GetLSCard("luke");
        var sense = scn.GetLSCard("sense");
        var ornament = scn.GetDSCard("ornament");
        var chevin = scn.GetDSCard("chevin");
        var bib = scn.GetDSCard("bib");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToDSHand(ornament);
        scn.MoveCardsToLSHand(sense);
        scn.MoveCardsToLocation(dsLocation, luke);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(chevin, bib);
        scn.DSPlayCard(ornament, "Take card into hand from Reserve Deck");
        assertTrue(scn.LSCardPlayAvailable(sense)); //test1
        scn.PassAllResponses();
        assertEquals(1, scn.DSGetSelectableCount()); //test2
        scn.DSChooseCard(chevin);
        scn.PassAllResponses();
        assertInHand(chevin);
        assertInZone(Zone.USED_PILE, ornament);
    }
}
