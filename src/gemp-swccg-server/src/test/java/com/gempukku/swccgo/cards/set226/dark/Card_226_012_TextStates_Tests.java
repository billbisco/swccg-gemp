package com.gempukku.swccgo.cards.set226.dark;

import java.util.List;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import org.junit.Test;

import java.time.LocalDate;
import java.util.HashMap;

import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static com.gempukku.swccgo.cards.textstates.TableStepper.assertTextState;
import static com.gempukku.swccgo.cards.textstates.TableStepper.offered;
import static com.gempukku.swccgo.cards.textstates.TableStepper.offeredUntil;
import static com.gempukku.swccgo.cards.textstates.TableStepper.step;
import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * This Deal Is Getting Worse All The Time / Pray I Don't Alter It Any Further (V): 226_12o (as released, December 2025),
 * 226_12o1 (PC-E1, March 2026) and the current 226_12 (PC-E2, September 2026).
 */
public class Card_226_012_TextStates_Tests {
    private static final String UPLOAD = "Take card into hand from Reserve Deck";
    private static final String MOVE_LANDO = "Have your Lando make a regular move";
    private static final String FORFEIT = "Reset forfeit to 0";
    private static final String[] ALL = {"226_12o", "226_12o1", "226_12"};

    /** The Objective and the cards it deploys at the start of the game. */
    private static StartingSetup objective(String id) {
        return new StartingSetup() {
            @Override
            public HashMap<String, String> Cards() {
                return new HashMap<>() {{
                    put("deal", id);
                    put("dining", "226_1"); // Cloud City: Dining Room
                    put("sorry", "226_6"); // I'm Sorry
                }};
            }

            @Override
            public void Setup(VirtualTableScenario scn) {
                for (int i = 0; i < 20 && !scn.AwaitingDSActivatePhaseActions(); ++i) {
                    if (mayChoose(scn, scn.DS, scn.GetDSCard("dining"))) scn.DSChooseCard(scn.GetDSCard("dining"));
                    else step(scn);
                }
            }
        };
    }

    private VirtualTableScenario Start(String id) {
        var scn = new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("trooper", "1_28"); // Rebel Trooper
                    put("sense", "1_109"); // Sense
                    put("alter", "1_71"); // Alter
                    put("order", "9_1"); // an Admiral's Order
                    put("corvette", "1_140"); // Corellian Corvette
                    put("pilot", "2_17"); // its pilot
                }},
                new HashMap<>() {{
                    put("lando", "5_99"); // Lando Calrissian (alien)
                    put("lobot", "7_187"); // Lobot
                    put("vader", "1_168"); // Darth Vader
                    put("storm", "1_194"); // Stormtrooper
                    put("storm2", "1_194");
                    put("chamber", "5_166"); // Cloud City: Carbonite Chamber
                    put("marketplace", "12_176"); // Tatooine: Marketplace
                    put("freezing", "5_114"); // Carbon-Freezing
                    put("occupation", "7_223"); // Cloud City Occupation
                    put("darkDeal", "5_115"); // Dark Deal
                    put("bounty", "5_125"); // Vader's Bounty
                    put("bespin", "223_8"); // Bespin ([Special Edition])
                    put("executor", "9_157"); // Flagship Executor ([Death Star II] starship)
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                    put("disturbance", "1_213"); // I Find Your Lack Of Faith Disturbing (an Effect to Alter)
                    put("prepare", "5_148"); // Prepare The Chamber
                    put("comlink", "1_201"); // no choice of any version
                    put("dsOrder", "9_92"); // an Admiral's Order
                    put("shield", "9_124"); // Endor Shield
                    put("endor", "8_157");
                    put("bunker", "8_160");
                    put("maul", "11_54"); // [Episode I]
                    put("prison", "5_155"); // an Interrupt playable at any time
                    put("phasma", "204_38"); // [Episode VII]
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, objective(id),
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, "anything_goes");
        scn.StartGame();
        assertEquals(Zone.LOCATIONS, scn.GetDSCard("dining").getZone());
        scn.MoveOutOfPlay(scn.GetDSCard("sorry")); // it has its own effects on Lando and freezing
        scn.MoveLocationToTable(scn.GetDSCard("chamber"));
        scn.MoveLocationToTable(scn.GetDSCard("marketplace"));
        return scn;
    }

    /** Dark Side controls Chasm Walkway, the Dining Room (Lando) and the Carbonite Chamber (Vader): the Objective flips. */
    private VirtualTableScenario StartFlipped(String id) {
        var scn = Start(id);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("storm"));
        scn.MoveCardsToLocation(scn.GetDSCard("dining"), scn.GetDSCard("lando"));
        scn.MoveCardsToLocation(scn.GetDSCard("chamber"), scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(id, scn.GetDSCard("deal").isFlipped());
        assertEquals("Pray I Don't Alter It Any Further", scn.GetDSCard("deal").getBlueprint().getTitle());
        return scn;
    }

    @Test
    public void ThisDealIsGettingWorseTextStatesAreCorrect() {
        var library = new SwccgCardBlueprintLibrary();
        String[][] texts = {
                {"226_12o", "Deploy a Cloud City battleground site and [Cloud City] I'm Sorry. For remainder of game, you may not deploy Admiral's Orders. During your control phase, your Lando may make a regular move. While this side up, once per turn, may [upload] Cloud City Occupation, Dark Deal, Vader's Bounty, or [Special Edition] Bespin. Flip this card if you control 3 Bespin locations and opponent controls fewer than 3 Bespin locations."},
                {"226_12o_BACK", "While this side up, Sense and Alter may not be played. Force drain bonuses at same site as your Lando or your Lobot may not be canceled. While Vader at a Bespin location, game text of Admiral's Orders is canceled and, if a character was just frozen, opponent loses 3 Force. If your alien/Imperial pair in battle, your total battle destiny is +2. If your Lando in battle, may target a character present with him; target is forfeit = 0. Flip this card if opponent controls more Bespin locations than you."},
                {"226_12o1", "Deploy a Cloud City battleground site and [Cloud City] I'm Sorry. For remainder of game, you may not deploy Admiral's Orders or [Death Star II] Executor. During your control phase, your Lando may make a regular move. Once during your turn, may [upload] Dark Deal, Vader's Bounty, or [Special Edition] Bespin. Flip this card if you control three Bespin locations and opponent controls fewer than three Bespin locations."},
                {"226_12o1_BACK", "While this side up, Sense and Alter may not be played. Force drain bonuses at same site as your Lando or your Lobot may not be canceled. While Vader at a Bespin location, game text of Admiral's Orders is canceled. While your alien/Imperial pair in battle, your total battle destiny is +2. Once per battle involving your Lando (twice if any Lobot also there), may add or subtract 1 from a just drawn destiny. Flip this card if opponent controls more Bespin locations than you."}};
        for (String[] row : texts) {
            var card = library.getSwccgoCardBlueprint(row[0]);
            boolean back = row[0].endsWith("_BACK");
            boolean first = row[0].startsWith("226_12o_") || row[0].equals("226_12o");
            assertEquals(row[1], card.getGameText());
            assertEquals(back ? "Pray I Don't Alter It Any Further" : "This Deal Is Getting Worse All The Time", card.getTitle());
            assertTrue(card.getCardTypes().contains(CardType.OBJECTIVE));
            assertEquals(back ? 7 : 0, card.getDestiny(), VirtualTableScenario.epsilon);
            assertTextState(card, back ? "226_12_BACK" : "226_12", first ? "Printed" : "PC-E1",
                    first ? LocalDate.of(2025, 12, 2) : LocalDate.of(2026, 3, 9), first ? LocalDate.of(2026, 3, 9) : LocalDate.of(2026, 9, 8));
        }
    }

    private void assertUploads(String id, boolean occupation, boolean bounty) {
        var scn = Start(id);
        var deal = scn.GetDSCard("deal");
        scn.MoveCardsToDSHand(scn.GetDSCard("occupation"), scn.GetDSCard("darkDeal"), scn.GetDSCard("bounty"), scn.GetDSCard("bespin"), scn.GetDSCard("comlink"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToBottomOfDSReserveDeck(scn.GetDSCard("occupation"), scn.GetDSCard("darkDeal"), scn.GetDSCard("bounty"), scn.GetDSCard("bespin"), scn.GetDSCard("comlink"));
        scn.DSUseCardAction(deal, UPLOAD);
        scn.PassAllResponses();
        assertEquals(id, occupation, mayChoose(scn, scn.DS, scn.GetDSCard("occupation")));
        assertEquals(id, bounty, mayChoose(scn, scn.DS, scn.GetDSCard("bounty")));
        assertTrue(id, mayChoose(scn, scn.DS, scn.GetDSCard("darkDeal")));
        assertTrue(id, mayChoose(scn, scn.DS, scn.GetDSCard("bespin")));
        assertFalse(id, mayChoose(scn, scn.DS, scn.GetDSCard("comlink")));
        scn.DSChooseCard(scn.GetDSCard("darkDeal"));
        scn.PassAllResponses();
        assertEquals(Zone.HAND, scn.GetDSCard("darkDeal").getZone());
        // Opponent's turn: the first text says "once per turn", the others "once during your turn"
        boolean inOpponentsTurn = false;
        scn.SkipToLSTurn(Phase.CONTROL);
        for (int i = 0; i < 6 && scn.GetCurrentPhase() == Phase.CONTROL; ++i) {
            inOpponentsTurn |= offered(scn, scn.DS, deal, UPLOAD);
            step(scn);
        }
        assertEquals(id, id.equals("226_12o"), inOpponentsTurn);
    }

    @Test
    public void ThisDealIsGettingWorseUploadChoicesDifferByText() {
        assertUploads("226_12o", true, true);
        assertUploads("226_12o1", false, true);
        assertUploads("226_12", false, false);
    }

    @Test
    public void PrayIDontAlterItUploadsWithTheSecondTextOnly() {
        // "While this side up" is on the 0 side: only PC-E1 has the upload for the remainder of the game
        for (String id : ALL) {
            var scn = StartFlipped(id);
            scn.MoveCardsToBottomOfDSReserveDeck(scn.GetDSCard("bounty"));
            assertEquals(id, id.equals("226_12o1"), scn.DSCardActionAvailable(scn.GetDSCard("deal"), UPLOAD));
        }
    }

    @Test
    public void ThisDealIsGettingWorseLandoMovesInTheControlPhaseWithTheOldTexts() {
        for (String id : ALL) {
            boolean old = !id.equals("226_12");
            var scn = Start(id);
            scn.MoveCardsToLocation(scn.GetDSCard("dining"), scn.GetDSCard("lando"));
            scn.SkipToPhase(Phase.CONTROL);
            scn.EnsureDSForcePile(3);
            assertEquals(id, old, scn.DSCardActionAvailable(scn.GetDSCard("deal"), MOVE_LANDO));
            scn.SkipToPhase(Phase.DEPLOY);
            assertEquals(id, !old, scn.DSCardActionAvailable(scn.GetDSCard("deal"), MOVE_LANDO));
        }
    }

    /** May Light Side play Alter against an Effect on table while the 7 side is up? */
    private boolean AlterPlayable(String id, boolean vaderAtBespin) {
        var scn = StartFlipped(id);
        if (!vaderAtBespin) {
            scn.MoveCardsToLocation(scn.GetDSCard("chamber"), scn.GetDSCard("storm2"));
            scn.MoveCardsToLocation(scn.GetDSCard("marketplace"), scn.GetDSCard("vader"));
        }
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("disturbance"));
        scn.MoveCardsToLSHand(scn.GetLSCard("alter"));
        scn.MoveCardsToLocation(scn.GetDSCard("marketplace"), scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.GetDSCard("deal").isFlipped());
        return scn.LSCardPlayAvailable(scn.GetLSCard("alter"));
    }

    @Test
    public void PrayIDontAlterItOldTextsForbidAlterWithoutVader() {
        assertFalse(AlterPlayable("226_12o", false));
        assertFalse(AlterPlayable("226_12o1", false));
        assertTrue(AlterPlayable("226_12", false));
        assertFalse(AlterPlayable("226_12", true));
    }

    /** Dark Side freezes Luke with Carbon-Freezing while Vader controls the Carbonite Chamber; returns opponent's Force loss (Carbon-Freezing itself makes them lose 8). */
    private int ForceLostWhenFreezing(String id) {
        var scn = StartFlipped(id);
        var chamber = scn.GetDSCard("chamber");
        var luke = scn.GetLSCard("luke");
        scn.AttachCardsTo(chamber, scn.GetDSCard("freezing"));
        scn.MoveCardsToLocation(chamber, luke);
        scn.CaptureCardWith(scn.GetDSCard("vader"), luke);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.PrepareDSDestiny(7);
        int lost = scn.GetLSLostPileCount();
        // Carbon-Freezing needs more than 10: destiny 7, +2 for controlling the site, +2 from Prepare The Chamber
        scn.MoveCardsToDSHand(scn.GetDSCard("prepare"));
        scn.DSUseCardAction(scn.GetDSCard("freezing"));
        if (scn.DSHasCardChoiceAvailable(luke))
            scn.DSChooseCard(luke);
        for (int i = 0; i < 60 && !scn.AwaitingLSControlPhaseActions(); ++i) {
            if (offered(scn, scn.DS, scn.GetDSCard("prepare"), null)) scn.DSPlayCard(scn.GetDSCard("prepare"));
            else step(scn);
        }
        assertTrue(luke.isFrozen());
        return scn.GetLSLostPileCount() - lost;
    }

    @Test
    public void PrayIDontAlterItFirstTextMakesOpponentLoseThreeForceWhenACharacterIsFrozen() {
        assertEquals(8 + 3, ForceLostWhenFreezing("226_12o"));
        assertEquals(8, ForceLostWhenFreezing("226_12o1"));
        assertEquals(8, ForceLostWhenFreezing("226_12"));
    }

    @Test
    public void PrayIDontAlterItFirstTextResetsForfeitOfEachCharacterPresentWithLando() {
        var scn = StartFlipped("226_12o");
        var deal = scn.GetDSCard("deal");
        var site = scn.GetDSCard("dining");
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetLSCard("trooper"));
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        for (String target : new String[]{"luke", "trooper"}) { // no limit per battle is printed
            assertTrue(scn.GetForfeit(scn.GetLSCard(target)) > 0);
            scn.DSUseCardAction(deal, FORFEIT);
            if (scn.DSHasCardChoiceAvailable(scn.GetLSCard(target)))
                scn.DSChooseCard(scn.GetLSCard(target));
            scn.PassAllResponses();
            assertEquals(0, scn.GetForfeit(scn.GetLSCard(target)));
            if (scn.AwaitingLSWeaponsSegmentActions())
                scn.LSPass();
        }
        assertFalse(scn.DSCardActionAvailable(deal, FORFEIT));
        for (String id : new String[]{"226_12o1", "226_12"}) {
            var other = StartFlipped(id);
            other.MoveCardsToLocation(other.GetDSCard("dining"), other.GetLSCard("luke"));
            other.DSStartBattleAndSkipToWeaponsSegment(other.GetDSCard("dining"));
            assertFalse(id, other.DSCardActionAvailable(other.GetDSCard("deal"), FORFEIT));
        }
    }

    /** Lando and the Stormtrooper battle Luke; is a change to Dark Side's own destiny draw offered to Dark Side? */
    private VirtualTableScenario OwnDestinyDraw(String id) {
        var scn = StartFlipped(id);
        var site = scn.GetDSCard("dining");
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("storm2"));
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareLSDestiny(0);
        scn.PrepareDSDestiny(3);
        for (int i = 0; i < 40; ++i) {
            var draw = scn.gameState().getTopDrawDestinyState();
            if (draw != null && scn.DS.equals(draw.getDrawDestinyEffect().getPlayerDrawingDestiny())
                    && offered(scn, scn.DS, scn.GetDSCard("deal"), "1 "))
                return scn;
            if (scn.IsReachedDamageSegment())
                return null;
            step(scn);
        }
        return null;
    }

    @Test
    public void PrayIDontAlterItSecondTextMayAddToYourOwnDestinyDraw() {
        var scn = OwnDestinyDraw("226_12o1");
        assertTrue(scn != null);
        scn.DSUseCardAction(scn.GetDSCard("deal"), "Add or subtract 1");
        scn.PassAllResponses();
        scn.DSChooseOption("Add 1");
        for (int i = 0; i < 40 && !scn.IsReachedDamageSegment(); ++i)
            step(scn);
        assertEquals(3 + 1 + 2, scn.GetDSTotalDestiny()); // and +2 for the alien/Imperial pair
        assertTrue(OwnDestinyDraw("226_12") == null);
        assertTrue(OwnDestinyDraw("226_12o") == null);
    }

    /** May Dark Side deploy this card in its deploy phase? */
    private boolean MayDeploy(String id, String card) {
        var scn = Start(id);
        scn.MoveLocationToTable(scn.GetDSCard("bespin"));
        scn.MoveCardsToDSHand(scn.GetDSCard(card));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(18);
        scn.SkipToPhase(Phase.DEPLOY);
        return scn.DSDeployAvailable(scn.GetDSCard(card));
    }

    @Test
    public void ThisDealIsGettingWorseFirstTextDoesNotForbidExecutor() {
        assertTrue(MayDeploy("226_12o", "executor"));
        assertFalse(MayDeploy("226_12o1", "executor"));
        assertFalse(MayDeploy("226_12", "executor"));
    }

    /** Dark Side drains at the Bespin system with a piloted Star Destroyer; returns opponent's Force loss. */
    private int DrainAtBespin(String id) {
        var scn = Start(id);
        var bespin = scn.GetDSCard("bespin");
        scn.MoveLocationToTable(bespin);
        scn.MoveCardsToLocation(bespin, scn.GetDSCard("destroyer"));
        scn.SkipToPhase(Phase.CONTROL);
        int lost = scn.GetLSLostPileCount();
        scn.DSForceDrainAt(bespin);
        for (int i = 0; i < 40 && !scn.AwaitingLSControlPhaseActions(); ++i)
            step(scn);
        return scn.GetLSLostPileCount() - lost;
    }

    @Test
    public void ThisDealIsGettingWorseOldTextsLetYouDrainAtBespinSystem() {
        assertTrue(DrainAtBespin("226_12o") > 0);
        assertTrue(DrainAtBespin("226_12o1") > 0);
        assertEquals(0, DrainAtBespin("226_12"));
    }

    // PlayedClauses
    @Test
    public void ThisDealIsGettingWorseEachTextHasItsOwnDeployLimits() {
        for (String id : ALL) {
            var scn = Start(id);
            boolean current = id.equals("226_12");
            scn.MoveLocationToTable(scn.GetDSCard("endor"));
            scn.MoveLocationToTable(scn.GetDSCard("bunker"));
            scn.MoveCardsToLocation(scn.GetDSCard("bunker"), scn.GetDSCard("storm"));
            for (String name : List.of("dsOrder", "shield", "maul", "phasma")) scn.MoveCardsToDSHand(scn.GetDSCard(name));
            scn.SkipToDSTurn(Phase.CONTROL);
            scn.EnsureDSForcePile(12);
            scn.SkipToPhase(Phase.DEPLOY);
            assertFalse(id, scn.DSDeployAvailable(scn.GetDSCard("dsOrder")));
            for (String name : List.of("shield", "maul", "phasma"))
                assertEquals(id + name, !current, scn.DSDeployAvailable(scn.GetDSCard(name)));
        }
    }

    @Test
    public void PrayIDontAlterItAnyFurtherStopsSenseAndAlterOnlyWhileThatSideIsUp() {
        for (String id : ALL)
            for (boolean flipped : List.of(true, false)) {
                var scn = flipped ? StartFlipped(id) : Start(id);
                boolean current = id.equals("226_12"); // Alter only, while Vader is at a Bespin location
                for (String name : List.of("sense", "alter"))
                    assertEquals(id + name, flipped && !(current && name.equals("sense")), scn.game().getModifiersQuerying().isPlayingCardProhibited(scn.gameState(), scn.GetLSCard(name), false));
                // Dark Side plays an Interrupt that Light Side would Sense
                scn.MoveCardsToLSHand(scn.GetLSCard("sense"));
                scn.MoveCardsToLocation(scn.GetDSCard("marketplace"), scn.GetLSCard("luke"));
                scn.MoveCardsToDSHand(scn.GetDSCard("prison"));
                scn.EnsureLSForcePile(3);
                scn.EnsureDSForcePile(3);
                scn.SkipToPhase(Phase.DEPLOY);
                assertTrue(scn.DSCardPlayAvailable(scn.GetDSCard("prison")));
                scn.DSPlayCard(scn.GetDSCard("prison"));
                boolean sensed = false;
                for (int i = 0; i < 10 && !sensed && !scn.AwaitingLSDeployPhaseActions(); i++) {
                    sensed = scn.GetDecidingPlayer().equals(scn.LS) && scn.GetADParamAsList(scn.LS, "actionId") != null
                            && scn.ActionAvailable(scn.LS, scn.GetLSCard("sense"), null);
                    if (!sensed) step(scn);
                }
                assertEquals(id + flipped, !flipped || current, sensed);
            }
    }

    @Test
    public void PrayIDontAlterItAnyFurtherCancelsAdmiralsOrdersWhileVaderAtBespin() {
        for (String id : ALL) {
            var scn = StartFlipped(id);
            var order = scn.GetLSCard("order");
            scn.MoveCardsToLSSideOfTable(order);
            scn.SkipToPhase(Phase.DEPLOY);
            assertTrue(id, order.isGameTextCanceled());
            scn.MoveCardsToLocation(scn.GetDSCard("marketplace"), scn.GetDSCard("vader"));
            scn.SkipToPhase(Phase.BATTLE);
            assertFalse(id, order.isGameTextCanceled());
        }
    }
}
