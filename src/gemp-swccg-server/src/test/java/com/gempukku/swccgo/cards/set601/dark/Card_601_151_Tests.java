package com.gempukku.swccgo.cards.set601.dark;

import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_601_151_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>()
                {{
                    put("skull", "6_74");
                    put("rebel", "1_28");
                    put("jawa", "1_12");
                }},
                new HashMap<>()
                {{
                    put("gardulla", "601_151");
                    put("bargain", "601_149");
                    put("oldbargain", "7_233");
                    put("trooper", "1_194");
                    put("trooper2", "1_194");
                    put("cantina", "1_290");
                    put("docks", "1_291");
                    put("vader", "1_168");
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

    @Test
    public void GardullaTheHuttStatsAndKeywordsAreCorrect() {
        /**
         * Title: Gardulla The Hutt
         * Side: Dark
         * Type: Character
         * Subtype: Alien
         * Uniqueness: Unique
         * Destiny: 2
         * Deploy: 3
         * Power: 3
         * Ability: 3
         * Landspeed: 1
         * Forfeit: 5
         * Icons: Episode I
         * Lore: Well-known as a '''gambler''' and a gangster, Gardulla was the former owner of Shmi and Anakin Skywalker before she lost them in a bet to the Toydarian junk dealer, Watto.
         * Game Text: During battle, if [Virtual Block 4] No Bargain (V){{!}}No Bargain on table, may lose 2 Force to
         *              cancel a non-[Immune to Sense] Interrupt. Once per game, during your move phase, may relocate
         *              any of your characters here to a site you occupy as a regular move (or vice versa). Immune to
         *              attrition < 3.
         */
        var scn = GetScenario();

        var card = scn.GetDSCard("gardulla").getBlueprint();

        assertEquals("Gardulla The Hutt", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals(CardCategory.CHARACTER, card.getCardCategory());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EPISODE_I);
            add(Icon.ALIEN);
            add(Icon.LEGACY_BLOCK_7);
            add(Icon.CORUSCANT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GANGSTER);
            add(Keyword.GAMBLER);
            add(Keyword.FEMALE);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>());
        assertEquals(Species.HUTT, card.getSpecies());
    }

    @Test
    public void GardullaTheHuttIsImmuneToAttritionLessThanThree() {
        var scn = GetScenario();

        var gardulla = scn.GetDSCard("gardulla");

        scn.StartGame();

        scn.MoveCardsToLocation(scn.GetDSCard("starting-location"), gardulla);
        assertEquals(3, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), gardulla), scn.epsilon);
    }

    @Test
    public void GardullaTheHuttRelocatesCharactersFromHereToSiteYouOccupyOncePerGame() {
        var scn = GetScenario();

        var gardulla = scn.GetDSCard("gardulla");
        var trooper = scn.GetDSCard("trooper");
        var trooper2 = scn.GetDSCard("trooper2");
        var vader = scn.GetDSCard("vader");
        var cantina = scn.GetDSCard("cantina");
        var docks = scn.GetDSCard("docks");
        var rebel = scn.GetLSCard("rebel");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveLocationToTable(cantina);
        scn.MoveLocationToTable(docks);
        scn.MoveCardsToLocation(marketplace, gardulla, trooper, rebel);
        scn.MoveCardsToLocation(cantina, trooper2);
        scn.SkipToPhase(Phase.BATTLE);
        assertFalse(scn.DSCardActionAvailable(gardulla));
        scn.SkipToPhase(Phase.MOVE);
        scn.DSUseCardAction(gardulla, "Relocate characters from here");
        scn.PassAllResponses();
        //only the site you occupy
        assertTrue(scn.DSHasCardChoiceAvailable(cantina));
        assertFalse(scn.DSHasCardChoiceAvailable(docks));
        scn.DSChooseCard(cantina);
        assertTrue(scn.DSHasCardChoicesAvailable(gardulla, trooper));
        scn.DSChooseCards(gardulla, trooper);
        scn.PassAllResponses();
        assertAtLocation(cantina, gardulla, trooper, trooper2);
        scn.LSPass();
        //moving was the regular move, and once per game covers both directions
        assertFalse(scn.DSCardActionAvailable(gardulla, "Relocate"));
        scn.SkipToDSTurn(Phase.MOVE);
        assertFalse(scn.DSCardActionAvailable(gardulla, "Relocate"));
    }

    @Test
    public void GardullaTheHuttRelocatesCharactersToHereFromSiteYouOccupy() {
        var scn = GetScenario();

        var gardulla = scn.GetDSCard("gardulla");
        var trooper = scn.GetDSCard("trooper");
        var trooper2 = scn.GetDSCard("trooper2");
        var vader = scn.GetDSCard("vader");
        var cantina = scn.GetDSCard("cantina");
        var docks = scn.GetDSCard("docks");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(marketplace, gardulla);
        scn.MoveCardsToLocation(cantina, trooper, trooper2);
        scn.SkipToPhase(Phase.MOVE);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(gardulla, "Relocate characters to here");
        scn.DSChooseCard(cantina);
        scn.DSChooseCard(trooper);
        scn.PassAllResponses();
        assertAtLocation(marketplace, gardulla, trooper);
        assertAtLocation(cantina, trooper2);
        assertEquals(force, scn.GetDSForcePileCount());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(gardulla, "Relocate"));
        scn.SkipToDSTurn(Phase.MOVE);
        assertFalse(scn.DSCardActionAvailable(gardulla, "Relocate"));
    }

    @Test
    public void GardullaTheHuttDoesNotOfferToRelocateWithoutOtherSiteOccupied() {
        var scn = GetScenario();

        var gardulla = scn.GetDSCard("gardulla");
        var trooper = scn.GetDSCard("trooper");
        var cantina = scn.GetDSCard("cantina");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(marketplace, gardulla, trooper);
        scn.SkipToPhase(Phase.MOVE);
        assertFalse(scn.DSCardActionAvailable(gardulla, "Relocate"));
    }

    @Test
    public void GardullaTheHuttCancelsInterruptForTwoForceDuringBattleWithNoBargain() {
        var scn = GetScenario();

        var skull = scn.GetLSCard("skull");
        var rebel = scn.GetLSCard("rebel");
        var jawa = scn.GetLSCard("jawa");
        var gardulla = scn.GetDSCard("gardulla");
        var bargain = scn.GetDSCard("bargain");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToDSSideOfTable(bargain);
        scn.MoveCardsToLocation(marketplace, gardulla, rebel);
        scn.MoveCardsToTopOfOwnLostPile(jawa);
        scn.MoveCardsToLSHand(skull);
        scn.DSActivateForceCheat(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(marketplace);
        scn.PassBattleStartResponses();
        scn.DSPass();
        scn.LSPlayCard(skull, "Place");
        scn.LSChooseCard(jawa);
        scn.PassResponses("ABOUT_TO_BE_PLACED");
        scn.PassResponses("PLACED_OUT_OF_PLAY");
        scn.PassResponses("REMOVE_FROM_CARD_PILE");
        scn.PassResponses("LOOKED_AT_CARDS");
        scn.DSUseCardAction(gardulla);
        scn.PassAllResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, skull);
        assertEquals(2, scn.GetDSLostPileCount());
    }

    @Test
    public void GardullaTheHuttDoesNotCancelInterruptWithOtherNoBargain() {
        var scn = GetScenario();

        var skull = scn.GetLSCard("skull");
        var rebel = scn.GetLSCard("rebel");
        var jawa = scn.GetLSCard("jawa");
        var gardulla = scn.GetDSCard("gardulla");
        var oldbargain = scn.GetDSCard("oldbargain");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToDSSideOfTable(oldbargain);
        scn.MoveCardsToLocation(marketplace, gardulla, rebel);
        scn.MoveCardsToTopOfOwnLostPile(jawa);
        scn.MoveCardsToLSHand(skull);
        scn.DSActivateForceCheat(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(marketplace);
        scn.PassBattleStartResponses();
        scn.DSPass();
        scn.LSPlayCard(skull, "Place");
        scn.LSChooseCard(jawa);
        PassAllResponsesNeverOffering(scn, gardulla);
        assertInZone(Zone.USED_PILE, skull);
    }

    /** Passes every optional response and checks that none of them offered the given card. */
    private void PassAllResponsesNeverOffering(VirtualTableScenario scn, PhysicalCardImpl card) {
        while (scn.GetCurrentDecision().getText().toLowerCase().contains("optional response")) {
            var offered = scn.GetADParamAsList(scn.GetDecidingPlayer(), "cardId");
            assertFalse(offered != null && offered.contains(String.valueOf(card.getCardId())));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
    }
}
