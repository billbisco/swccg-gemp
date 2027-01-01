package com.gempukku.swccgo.cards.set200.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.time.LocalDate;
import java.util.HashMap;

import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static com.gempukku.swccgo.cards.textstates.TableStepper.assertTextState;
import static com.gempukku.swccgo.cards.textstates.TableStepper.offeredUntil;
import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/** Sith Fury (V): 200_123o (8 July 2018), 200_123o1 (PC-E1, 12 May 2020) and the current 200_123. */
public class Card_200_123_TextStates_Tests {
    private static final String DEPLOY = "Deploy a Dark Jedi from Reserve Deck";
    private static final String EXCHANGE = "Exchange Dark Jedi with Lost Pile";
    private static final String BOTH = "Take destiny card into hand and cause re-draw";

    private VirtualTableScenario GetScenario(String id) {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("fury", id);
                    put("vader", "1_168"); // Darth Vader (deploy 6)
                    put("maul", "11_54"); // another Dark Jedi
                    put("trooper", "1_194"); // Stormtrooper
                    put("comlink", "1_201"); // destiny 3, no character
                }},
                20, 20, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, "anything_goes");
    }

    @Test
    public void SithFuryTextStatesAreCorrect() {
        var first = GetScenario("200_123o").GetDSCard("fury").getBlueprint();
        assertEquals("USED: If you just drew a character for destiny, take that card into hand to cancel and redraw that destiny. LOST: Once per game, use 4 Force to [download] a Dark Jedi.", first.getGameText());
        assertTextState(first, "200_123", "Printed", LocalDate.of(2018, 7, 8), LocalDate.of(2020, 3, 22));
        var second = GetScenario("200_123o1").GetDSCard("fury").getBlueprint();
        assertEquals("USED: If you just drew a character for destiny, take that card into hand to cancel and redraw that destiny. LOST: Once per game, exchange a Dark Jedi in hand with a Dark Jedi in Lost Pile.", second.getGameText());
        assertTextState(second, "200_123", "PC-E1", LocalDate.of(2020, 3, 22), LocalDate.of(2022, 12, 12));
        for (var card : new com.gempukku.swccgo.game.SwccgCardBlueprint[]{first, second}) {
            assertEquals("Sith Fury", card.getTitle());
            assertTrue(card.hasVirtualSuffix());
            assertEquals(4, card.getDestiny(), VirtualTableScenario.epsilon);
            assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
            assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        }
        assertNull(GetScenario("200_123").GetDSCard("fury").getBlueprint().getTextState());
    }

    /** Dark Side draws the Stormtrooper for battle destiny, with the Comlink (destiny 3) next. */
    private VirtualTableScenario DrawTrooper(String id, String action) {
        var scn = GetScenario(id);
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetLSCard("luke"));
        scn.MoveCardsToDSHand(scn.GetDSCard("fury"));
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("comlink"));
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("trooper"));
        boolean offered = offeredUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("fury"), action, () -> !scn.IsActiveBattle() || scn.IsReachedDamageSegment());
        return offered ? scn : null;
    }

    @Test
    public void SithFuryOldTextsTakeTheCharacterIntoHandAndRedraw() {
        for (String id : new String[]{"200_123o", "200_123o1"}) {
            var scn = DrawTrooper(id, BOTH);
            scn.DSPlayCard(scn.GetDSCard("fury"), BOTH);
            scn.PassAllResponses();
            scn.PassDestinyDrawResponses();
            scn.PassAllResponses();
            assertInZone(Zone.HAND, scn.GetDSCard("trooper"));
            assertTrue(scn.gameState().getUsedPile(scn.DS).contains(scn.GetDSCard("comlink")));
            assertEquals(4, scn.GetDSTotalDestiny()); // 3, and Darth Vader adds 1
        }
    }

    @Test
    public void SithFuryCurrentTextDoesOnlyOneOfTheTwo() {
        assertNull(DrawTrooper("200_123", BOTH));
    }

    private VirtualTableScenario DeployPhase(String id, int force) {
        var scn = GetScenario(id);
        scn.StartGame();
        // The named cards wait in hand, so that they are not in the Force Pile
        scn.MoveCardsToDSHand(scn.GetDSCard("fury"), scn.GetDSCard("vader"), scn.GetDSCard("maul"), scn.GetDSCard("trooper"), scn.GetDSCard("comlink"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(force);
        scn.DrainDSForcePileTo(force);
        return scn;
    }

    @Test
    public void SithFuryFirstTextDeploysADarkJediFromReserveDeckForFourForcePlusItsCost() {
        var scn = DeployPhase("200_123o", 10);
        scn.MoveCardsToBottomOfDSReserveDeck(scn.GetDSCard("vader"), scn.GetDSCard("trooper"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPlayCard(scn.GetDSCard("fury"), DEPLOY);
        scn.PassAllResponses();
        assertTrue(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("vader")));
        assertFalse(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("trooper")));
        scn.DSChooseCard(scn.GetDSCard("vader"));
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        assertEquals(0, scn.GetDSForcePileCount());
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("fury"));
    }

    @Test
    public void SithFuryFirstTextNeedsFourForceAndTheOthersDoNotDeploy() {
        var poor = DeployPhase("200_123o", 3);
        poor.SkipToPhase(Phase.DEPLOY);
        assertFalse(poor.DSCardPlayAvailable(poor.GetDSCard("fury"), DEPLOY));
        for (String id : new String[]{"200_123o1", "200_123"}) {
            var scn = DeployPhase(id, 10);
            scn.SkipToPhase(Phase.DEPLOY);
            assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("fury"), DEPLOY));
        }
    }

    @Test
    public void SithFurySecondTextExchangesDarkJediForNoForceOncePerGame() {
        var scn = DeployPhase("200_123o1", 0);
        var vader = scn.GetDSCard("vader");
        var maul = scn.GetDSCard("maul");
        scn.MoveCardsToDSHand(vader, scn.GetDSCard("trooper"));
        scn.MoveCardsToTopOfDSLostPile(maul, scn.GetDSCard("comlink"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPlayCard(scn.GetDSCard("fury"), EXCHANGE);
        scn.PassAllResponses();
        for (int i = 0; i < 4 && scn.DSGetCardChoices() != null && maul.getZone() != Zone.HAND; ++i) {
            assertFalse(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("trooper")));
            assertFalse(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("comlink")));
            scn.DSChooseCard(vader.getZone() == Zone.HAND && mayChoose(scn, VirtualTableScenario.DS, vader) ? vader : maul);
            scn.PassAllResponses();
        }
        assertInZone(Zone.HAND, maul);
        assertTrue(scn.gameState().getLostPile(scn.DS).contains(vader));
        assertEquals(0, scn.GetDSForcePileCount());

        scn.MoveCardsToDSHand(scn.GetDSCard("fury"));
        scn.SkipToPhase(Phase.MOVE);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("fury"), EXCHANGE));
    }

    @Test
    public void SithFurySecondTextNeedsADarkJediInHand() {
        var scn = DeployPhase("200_123o1", 5);
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("maul"));
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("fury"), EXCHANGE));
    }
}
