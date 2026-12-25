package com.gempukku.swccgo.cards.set221.light;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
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
 * I Can't Believe He's Gone (V): 221_5o (as released, June 2023), 221_5o1 (the pre-release image of 5 March 2023) and
 * the current 221_5.
 */
public class Card_221_005_TextStates_Tests {
    private static final String ACTIVATE = "Activate 1 Force";
    private static final String ADD = "Add 1 to destiny";
    private static final String REVIVE = "'Revive' a forfeited Rebel";

    private VirtualTableScenario Start(String id) {
        var scn = new VirtualTableScenario(
                new HashMap<>() {{
                    put("gone", id);
                    put("luke", "1_19"); // Luke Skywalker (Rebel, ability 4)
                    put("blaster", "1_152"); // Blaster
                    put("jess", "6_21"); // Jess (alien)
                    put("trooper", "3_17"); // Rogue Gunner (Rebel)
                    put("oldLoss", "1_27"); // Rebel Pilot, in Lost Pile since before
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                    put("storm", "1_194"); // Stormtrooper
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, "anything_goes");
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("gone"));
        return scn;
    }

    private static void assertCard(VirtualTableScenario scn, String text) {
        var card = scn.GetLSCard("gone").getBlueprint();
        assertEquals("I Can't Believe He's Gone", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(text, card.getGameText());
    }

    @Test
    public void ICantBelieveHesGoneTextStatesAreCorrect() {
        var first = Start("221_5o");
        assertCard(first, "If Obi-Wan 'communing,' deploy on table. Once per battle, may activate 1 Force or add 1 to a just drawn battle destiny. Once per game, if a battle at a Tatooine site just ended, may 'revive' (return to that site from Lost Pile) a Rebel forfeited from that site this turn. [Immune to Alter.]");
        assertTextState(first.GetLSCard("gone").getBlueprint(), "221_5", "Printed", LocalDate.of(2023, 5, 31), LocalDate.of(2023, 12, 21));
        var playtest = Start("221_5o1");
        assertCard(playtest, "If Obi-Wan 'communing,' deploy on table. Once per battle, may activate 1 Force or add 1 to a just drawn destiny. Once per game, if a battle at a Tatooine site just ended, may 'revive' (return to that site from Lost Pile) a Rebel forfeited from that site this turn. [Immune to Alter.]");
        assertTextState(playtest.GetLSCard("gone").getBlueprint(), "221_5", "Playtest", LocalDate.of(2023, 3, 5), LocalDate.of(2023, 5, 31));
    }

    private boolean MayActivateInBattleOf(String id, String character) {
        var scn = Start(id);
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard(character), scn.GetDSCard("storm"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        return offeredUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("gone"), ACTIVATE, () -> !scn.IsActiveBattle() || scn.IsReachedPowerSegment());
    }

    @Test
    public void ICantBelieveHesGoneOldTextsNeedNoRebelInTheBattle() {
        assertTrue(MayActivateInBattleOf("221_5o", "jess"));
        assertTrue(MayActivateInBattleOf("221_5o1", "jess"));
        assertFalse(MayActivateInBattleOf("221_5", "jess"));
        assertTrue(MayActivateInBattleOf("221_5", "trooper"));
    }

    /** Luke fires his blaster in battle: is 1 to add to destiny offered at the weapon destiny draw? */
    private boolean MayAddToWeaponDestiny(String id) {
        var scn = Start(id);
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("storm"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("blaster"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureLSForcePile(5);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        scn.LSUseCardAction(scn.GetLSCard("blaster"), "Fire");
        scn.LSChooseCard(scn.GetDSCard("storm"));
        final boolean[] drawn = {false};
        for (int i = 0; i < 20 && !scn.AwaitingDSWeaponsSegmentActions(); ++i) {
            drawn[0] |= scn.gameState().getTopDrawDestinyState() != null;
            if (offered(scn, VirtualTableScenario.LS, scn.GetLSCard("gone"), ADD))
                return true;
            step(scn);
        }
        assertTrue(drawn[0]);
        return false;
    }

    @Test
    public void ICantBelieveHesGonePlaytestTextAddsToAnyDestinyDrawnInBattle() {
        assertTrue(MayAddToWeaponDestiny("221_5o1"));
        assertFalse(MayAddToWeaponDestiny("221_5o"));
        assertFalse(MayAddToWeaponDestiny("221_5"));
    }

    @Test
    public void ICantBelieveHesGoneFirstTextAddsOneToBattleDestinyInsteadOfActivating() {
        var scn = Start("221_5o");
        var gone = scn.GetLSCard("gone");
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("storm"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareLSDestiny(3);
        assertTrue(offeredUntil(scn, VirtualTableScenario.LS, gone, ADD, () -> !scn.IsActiveBattle()));
        scn.LSUseCardAction(gone, ADD);
        assertFalse(offeredUntil(scn, VirtualTableScenario.LS, gone, ACTIVATE, () -> !scn.IsActiveBattle() || scn.IsReachedDamageSegment()));
        assertEquals(4, scn.GetLSTotalDestiny());
    }

    /** Vader battles this character at the site and Light Side forfeits it; plays on until the battle is over. */
    private boolean ReviveOfferedAfterForfeiting(VirtualTableScenario scn, PhysicalCardImpl site, PhysicalCardImpl character) {
        scn.MoveCardsToLocation(site, character, scn.GetDSCard("vader"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("oldLoss"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.EnsureDSForcePile(3);
        scn.DSInitiateBattle(site);
        for (int i = 0; i < 60 && !scn.AwaitingLSBattleDamagePayment(); ++i)
            step(scn);
        scn.LSChooseCard(character);
        return offeredUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("gone"), REVIVE,
                () -> scn.AwaitingDSBattlePhaseActions() || scn.AwaitingLSBattlePhaseActions() || scn.GetCurrentPhase() != Phase.BATTLE);
    }

    @Test
    public void ICantBelieveHesGoneFirstTextRevivesARebelForfeitedAtThatTatooineSiteOncePerGame() {
        var scn = Start("221_5o");
        var site = scn.GetDSStartingLocation(); // Tatooine: Marketplace
        var trooper = scn.GetLSCard("trooper");
        assertTrue(ReviveOfferedAfterForfeiting(scn, site, trooper));
        assertTrue(scn.gameState().getLostPile(scn.LS).contains(trooper));
        scn.LSUseCardAction(scn.GetLSCard("gone"), REVIVE);
        for (int i = 0; i < 10 && trooper.getZone() != Zone.AT_LOCATION; ++i) {
            assertFalse(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("oldLoss")));
            if (mayChoose(scn, VirtualTableScenario.LS, trooper)) scn.LSChooseCard(trooper);
            else step(scn);
        }
        assertAtLocation(site, trooper);
        assertTrue(scn.gameState().getLostPile(scn.LS).contains(scn.GetLSCard("oldLoss")));

        // Once per game
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(ReviveOfferedAfterForfeiting(scn, site, trooper));
    }

    @Test
    public void ICantBelieveHesGoneFirstTextDoesNotReviveElsewhereOrAnotherCharacter() {
        var elsewhere = Start("221_5o");
        assertFalse(ReviveOfferedAfterForfeiting(elsewhere, elsewhere.GetLSStartingLocation(), elsewhere.GetLSCard("trooper")));
        var alien = Start("221_5o");
        assertFalse(ReviveOfferedAfterForfeiting(alien, alien.GetDSStartingLocation(), alien.GetLSCard("jess")));
        var current = Start("221_5");
        assertFalse(ReviveOfferedAfterForfeiting(current, current.GetDSStartingLocation(), current.GetLSCard("trooper")));
    }
}
