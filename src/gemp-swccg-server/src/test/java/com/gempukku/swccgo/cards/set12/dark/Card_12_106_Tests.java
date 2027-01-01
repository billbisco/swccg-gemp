package com.gempukku.swccgo.cards.set12.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.LoseCardFromTableEffect;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_12_106_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
            new HashMap<>() {{
            }},
            new HashMap<>() {{
                put("gardulla", "12_106");
            }},
            10,
            10,
            StartingSetup.DefaultLSGroundLocation,
            StartingSetup.DefaultDSGroundLocation,
            StartingSetup.NoLSStartingInterrupts,
            StartingSetup.NoDSStartingInterrupts,
            StartingSetup.NoLSShields,
            StartingSetup.NoDSShields,
            VirtualTableScenario.Open
        );
    }

    private static void EmptyLSReserveDeck(VirtualTableScenario scn) {
        while (scn.GetLSReserveDeckCount() > 0) {
            scn.MoveCardsToTopOfLSUsedPile(scn.GetTopOfLSReserveDeck());
        }
    }

    @Test
    public void GardullaTheHuttStatsAreCorrect() {
        /**
         * Title: Gardulla The Hutt
         * Side: Dark
         * Type: Alien
         * Uniqueness: UNIQUE
         * Destiny: 2
         * Deploy: 3
         * Power: 3
         * Ability: 3
         * Forfeit: 5
         * Icons: Alien, Coruscant, Episode I
         * Keywords: Gangster, Gambler, Female
         * Species: Hutt
         * Set: Coruscant
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("gardulla").getBlueprint();

        assertEquals("Gardulla The Hutt", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals(Species.HUTT, card.getSpecies());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(Rarity.U, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GANGSTER);
            add(Keyword.GAMBLER);
            add(Keyword.FEMALE);
        }});
    }

    @Test
    public void GardullaTheHuttDrawActionOfferedWhenOpponentHasNoReserveDeck() {
        var scn = GetScenario();

        var gardulla = scn.GetDSCard("gardulla");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, gardulla);

        scn.SkipToPhase(Phase.CONTROL);
        EmptyLSReserveDeck(scn);

        assertTrue(scn.DSCardActionAvailable(gardulla, "Make opponent draw destiny"));
    }

    @Test
    public void GardullaTheHuttRetrievesWhenOpponentFailsDestinyDraw() {
        //test1: opponent's failed destiny draw resolves in Gardulla's favor (retrieve 1 Force)
        var scn = GetScenario();

        var gardulla = scn.GetDSCard("gardulla");
        var lostCard = scn.GetDSFiller(1);
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, gardulla);
        scn.MoveCardsToTopOfDSLostPile(lostCard);

        scn.SkipToPhase(Phase.CONTROL);
        EmptyLSReserveDeck(scn);
        int lsLostBefore = scn.GetLSLostPileCount();

        scn.DSUseCardAction(gardulla);
        scn.PassAllResponses();

        assertEquals(0, scn.GetDSLostPileCount()); //test1
        assertEquals(lsLostBefore, scn.GetLSLostPileCount()); //test1
        assertFalse(scn.AwaitingDSForceLossPayment()); //test1
    }

    @Test
    public void GardullaTheHuttRetrievesWhenDestinyGreaterThanTwo() {
        var scn = GetScenario();

        var gardulla = scn.GetDSCard("gardulla");
        var lostCard = scn.GetDSFiller(1);
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, gardulla);
        scn.MoveCardsToTopOfDSLostPile(lostCard);

        scn.SkipToPhase(Phase.CONTROL);
        scn.PrepareLSDestiny(3);

        scn.DSUseCardAction(gardulla);
        scn.PassAllResponses();

        assertEquals(0, scn.GetDSLostPileCount());
    }

    @Test
    public void GardullaTheHuttLosesForceWhenDestinyTwoOrLess() {
        var scn = GetScenario();

        var gardulla = scn.GetDSCard("gardulla");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, gardulla);

        scn.SkipToPhase(Phase.CONTROL);
        scn.PrepareLSDestiny(2);

        scn.DSUseCardAction(gardulla);
        scn.PassAllResponses();

        scn.DSPayForceLossFromReserveDeck();
        assertEquals(1, scn.GetDSLostPileCount());
    }

    @Test
    public void GardullaTheHuttNeedsOneForceToMakeOpponentDrawDestiny() {
        for (int force : new int[]{0, 1}) {
            var scn = GetScenario();
            var gardulla = scn.GetDSCard("gardulla");
            scn.StartGame();
            var other = scn.GetDSFiller(1);
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), gardulla, other);
            scn.SkipToPhase(Phase.CONTROL);
            scn.DrainDSForcePileTo(force);
            // any other action first, so that the choices are worked out with this Force Pile
            scn.DSExecuteAdHocEffect(gardulla, new LoseCardFromTableEffect(new TopLevelGameTextAction(gardulla, gardulla.getCardId()), other));
            scn.PassAllResponses();
            scn.LSPass();
            assertTrue(scn.AwaitingDSControlPhaseActions());
            assertEquals(force, scn.GetDSForcePileCount());
            assertEquals(force == 1, scn.DSCardActionAvailable(gardulla));
        }
    }
}
