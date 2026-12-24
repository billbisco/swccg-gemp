package com.gempukku.swccgo.cards.set13.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_13_020_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("fall", "13_20");
                    put("quigon", "11_10");
                    put("obiwan", "11_6");
                    put("oldObiwan", "1_21");
                    put("hallway", "14_51");
                    put("luke", "9_24");
                }},
                new HashMap<>() {{
                    put("maul", "11_54");
                    put("card1", "1_249");
                    put("card2", "1_267");
                }},
                35, 35,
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
    public void FallOfAJediStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("fall").getBlueprint();

        assertEquals("Fall Of A Jedi", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.REFLECTIONS_III, card.getExpansionSet());
        assertEquals(Rarity.PM, card.getRarity());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REFLECTIONS_III);
            add(Icon.EPISODE_I);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private static final String REVEAL = "Reveal opponent's combat cards";
    private static final String SEARCH = "Search Lost Pile or Reserve Deck";

    /**
     * Maul initiates lightsaber combat against the given Jedi at Theed Palace Hallway, using At Last We Will Have
     * Revenge. Stops once results are determined.
     */
    private VirtualTableScenario lightsaberCombat(String jedi, boolean jediLoses, boolean combatCards) {
        var scn = GetScenario();
        var maul = scn.GetDSCard("maul");
        scn.MoveCardsToLSHand(scn.GetLSCard("fall"));
        scn.StartGame();
        var objective = (PhysicalCardImpl) scn.gameState().createPhysicalCard(scn.DS, VirtualTableScenario._cardLibrary, "13_73");
        scn.gameState().addCardToZone(objective, Zone.HAND, scn.DS, true, false, false);
        scn.MoveCardsToDSSideOfTable(objective);
        objective.setObjectiveDeploymentComplete(true);
        scn.gameState().flipCard(scn.game(), objective, true);

        scn.MoveLocationToTable(scn.GetLSCard("hallway"));
        scn.MoveCardsToLocation(scn.GetLSCard("hallway"), maul, scn.GetLSCard(jedi));
        if (combatCards) {
            scn.StackCardsFaceDownOn(maul, scn.GetDSCard("card1"), scn.GetDSCard("card2"));
            scn.GetDSCard("card1").setCombatCard(true);
            scn.GetDSCard("card2").setCombatCard(true);
        }
        scn.SkipToPhase(Phase.MOVE);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSDestiny(jediLoses ? 6 : 1), scn.GetDSDestiny(jediLoses ? 5 : 2));
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSDestiny(jediLoses ? 1 : 6), scn.GetLSDestiny(jediLoses ? 2 : 5));
        scn.DSUseCardAction(objective, "Initiate lightsaber combat");
        scn.DSChooseCard(maul);
        scn.DSChooseCard(scn.GetLSCard(jedi));
        String resultStep = jediLoses ? "winner and loser determined" : "LIGHTSABER_COMBAT_RESULT_DETERMINED";
        for (int i = 0; i < 75 && !scn.GetCurrentDecision().getText().contains(resultStep); i++) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        scn.ExpectDecision(scn.GetDecidingPlayer(), resultStep);
        return scn;
    }

    @Test
    public void FallOfAJediRevealsDarkJedisCombatCardsAndPlacesOneInOpponentsLostPile() {
        var scn = lightsaberCombat("quigon", true, true);
        var maul = scn.GetDSCard("maul");
        var card1 = scn.GetDSCard("card1");
        var card2 = scn.GetDSCard("card2");
        scn.LSPlayCard(scn.GetLSCard("fall"), REVEAL);
        scn.LSChooseCard(maul);
        scn.PassAllResponses();
        scn.ChooseCardBPFromSelection(scn.LS, card1);
        scn.PassAllResponsesUntil("Force to lose");
        assertInZone(Zone.TOP_OF_LOST_PILE, card1);
        assertTrue(scn.IsStackedOn(maul, card2));
        assertTrue(card2.isCombatCard());
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("fall"));
    }

    @Test
    public void FallOfAJediMayNotRevealWithoutCombatCards() {
        var scn = lightsaberCombat("quigon", true, false);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("fall"), REVEAL));
        assertTrue(scn.LSCardPlayAvailable(scn.GetLSCard("fall"), SEARCH));
    }

    @Test
    public void FallOfAJediMayNotBePlayedIfYourJediWon() {
        var scn = lightsaberCombat("quigon", false, true);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("fall")));
    }

    @Test
    public void FallOfAJediMayNotPlaceQuiGonOutOfPlayIfHeIsNotOnTable() {
        var scn = lightsaberCombat("luke", true, true);
        assertTrue(scn.LSCardPlayAvailable(scn.GetLSCard("fall"), REVEAL));
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("fall"), SEARCH));
    }

    @Test
    public void FallOfAJediPlacesQuiGonOutOfPlayAndTakesEpisodeOneObiWanFromReserveDeck() {
        var scn = lightsaberCombat("quigon", true, false);
        var obiwan = scn.GetLSCard("obiwan");
        scn.LSPlayCard(scn.GetLSCard("fall"), SEARCH);
        scn.PassAllResponses();
        assertInZone(Zone.OUT_OF_PLAY, scn.GetLSCard("quigon"));
        //not the other Obi-Wan
        assertEquals(1, scn.LSGetSelectableCount());
        scn.ChooseCardBPFromSelection(scn.LS, obiwan);
        scn.PassAllResponses();
        assertInHand(obiwan);
    }

    @Test
    public void FallOfAJediMayTakeEpisodeOneObiWanFromLostPile() {
        var scn = lightsaberCombat("quigon", true, false);
        var obiwan = scn.GetLSCard("obiwan");
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("oldObiwan"), obiwan);
        scn.LSPlayCard(scn.GetLSCard("fall"), SEARCH);
        scn.PassAllResponses();
        scn.LSChooseNo();
        //not the other Obi-Wan
        assertEquals(1, scn.LSGetSelectableCount());
        scn.ChooseCardBPFromSelection(scn.LS, obiwan);
        scn.PassAllResponses();
        assertInHand(obiwan);
        assertInZone(Zone.OUT_OF_PLAY, scn.GetLSCard("quigon"));
    }
}
