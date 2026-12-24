package com.gempukku.swccgo.cards.set110.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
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
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/** Court Of The Vile Gangster / I Shall Enjoy Watching You Die */
public class Card_110_006_Tests {
    /** The Objective, and the cards that it deploys at the start of the game. */
    private static final StartingSetup OBJECTIVE = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("objective", "110_6"); // Court Of The Vile Gangster
                put("chamber", "6_162"); // Jabba's Palace: Audience Chamber
                put("pit", "6_170"); // Tatooine: Great Pit Of Carkoon
                put("dungeon", "6_164"); // Jabba's Palace: Dungeon
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
            scn.DSExpectDecision("On which side");
            scn.DSChoose("Left");
            scn.DSExpectDecision("On which side");
            scn.DSChoose("Left");
        }
    };

    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("saurin", "2_20"); // Saurin
                    put("goo", "7_62"); // Goo Nee Tay
                    put("droid", "1_24"); // R2-X2 (Artoo-Extoo)
                }},
                new HashMap<>() {{
                    put("bay", "1_291"); // Tatooine: Docking Bay 94
                    put("slave", "5_177"); // Slave I
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                    put("camp", "1_292"); // Tatooine: Jawa Camp
                    put("boba", "5_91"); // Boba Fett
                    put("ponda", "1_190"); // Ponda Baba
                    put("dsDroid", "1_193"); // R4-M9 (Arfour-Emmnine)
                    put("scan", "1_266"); // Scanning Crew
                    put("trapDoor", "6_159"); // Trap Door
                    put("rancor", "6_139"); // Rancor
                    put("sarlacc", "7_214"); // Sarlacc
                    put("rancorPit", "6_166"); // Jabba's Palace: Rancor Pit
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, OBJECTIVE,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void CourtOfTheVileGangsterStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("objective").getBlueprint();

        assertEquals("Court Of The Vile Gangster", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertNull(card.getUniqueness());
        assertEquals(0, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.OBJECTIVE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.OBJECTIVE);
            add(Icon.PREMIUM);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Is the card offered in the pending Dark Side choice from a card pile, and may it be chosen? */
    private boolean DSMayChoose(VirtualTableScenario scn, PhysicalCardImpl card) {
        var shown = scn.DSGetADParamAsList("blueprintId");
        var selectable = scn.DSGetADParamAsList("selectable");
        for (int i = 0; i < shown.size(); ++i) {
            if (shown.get(i).equals(card.getBlueprintId(true)) && selectable.get(i).equals("true"))
                return true;
        }
        return false;
    }

    /** Dark's first control phase, the Audience Chamber holding captive Luke (ability 4). */
    private VirtualTableScenario GetFlippedScenario() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("rancorPit"));
        scn.MoveCardsToLocation(scn.GetDSCard("chamber"), scn.GetDSFiller(1), scn.GetLSCard("luke"));
        scn.CaptureCardWith(scn.GetDSFiller(1), scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.GetDSCard("objective").isFlipped());
        return scn;
    }

    @Test
    public void CourtOfTheVileGangsterDeploysItsSites() {
        var scn = GetScenario();
        scn.StartGame();
        assertInZone(Zone.LOCATIONS, scn.GetDSCard("chamber"), scn.GetDSCard("pit"), scn.GetDSCard("dungeon"));
        assertFalse(scn.GetDSCard("objective").isFlipped());
    }

    @Test
    public void CourtOfTheVileGangsterDeploysDockingBayOrIndependentStarshipOncePerDeployPhase() {
        var scn = GetScenario();
        var objective = scn.GetDSCard("objective");
        var bay = scn.GetDSCard("bay");
        scn.StartGame();
        scn.MoveCardsToBottomOfDSReserveDeck(bay, scn.GetDSCard("slave"), scn.GetDSCard("destroyer"), scn.GetDSCard("camp"));
        scn.DSActivateForceCheat(5);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSUseCardAction(objective, "Deploy card from Reserve Deck");
        assertTrue(DSMayChoose(scn, bay));
        assertFalse(DSMayChoose(scn, scn.GetDSCard("destroyer")));
        assertFalse(DSMayChoose(scn, scn.GetDSCard("camp")));
        scn.DSChooseCard(bay);
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, bay);
        scn.LSPass();
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSCardActionAvailable(objective));
    }

    @Test
    public void CourtOfTheVileGangsterImprovesBountyHuntersUntilItFlips() {
        for (boolean flipped : new boolean[]{false, true}) {
            var scn = flipped ? GetFlippedScenario() : GetScenario();
            if (!flipped)
                scn.StartGame();
            var boba = scn.GetDSCard("boba");
            scn.MoveCardsToDSSideOfTable(scn.GetLSCard("goo"));
            scn.MoveCardsToDSHand(boba);
            scn.DSActivateForceCheat(7);
            scn.SkipToPhase(Phase.DEPLOY);
            int force = scn.GetDSForcePileCount();
            scn.DSDeployCardAndPassResponses(boba, scn.GetDSCard("pit"));
            // Goo Nee Tay makes Dark's characters of ability > 2 deploy +2
            assertEquals(flipped ? 5 + 2 : 5, force - scn.GetDSForcePileCount());
            assertEquals(flipped ? 6 : 6 + 2, scn.GetForfeit(boba));
        }
    }

    @Test
    public void CourtOfTheVileGangsterStopsScanningCrewUntilItFlips() {
        for (boolean flipped : new boolean[]{false, true}) {
            var scn = flipped ? GetFlippedScenario() : GetScenario();
            if (!flipped)
                scn.StartGame();
            scn.MoveCardsToDSHand(scn.GetDSCard("scan"));
            scn.MoveCardsToLSHand(scn.GetLSFiller(1));
            scn.DSActivateForceCheat(1);
            scn.SkipToPhase(Phase.DEPLOY);
            assertTrue(scn.AwaitingDSDeployPhaseActions());
            assertEquals(flipped, scn.DSCardPlayAvailable(scn.GetDSCard("scan")));
        }
    }

    @Test
    public void CourtOfTheVileGangsterMakesPlayerLoseForceAtEndOfDeployPhaseWithoutCharacterAtTatooineBattlegroundSite() {
        //test1: a character at the Great Pit Of Carkoon, a battleground site
        //test2: a character at the Dungeon, which is no battleground
        //test3: only a droid at the Great Pit Of Carkoon
        for (int test = 1; test <= 3; ++test) {
            var scn = GetScenario();
            scn.StartGame();
            var dsCard = scn.GetDSCard(test == 3 ? "dsDroid" : "ponda");
            var lsCard = scn.GetLSCard(test == 3 ? "droid" : "saurin");
            scn.MoveCardsToLocation(scn.GetDSCard(test == 2 ? "dungeon" : "pit"), dsCard, lsCard);
            scn.SkipToPhase(Phase.DEPLOY);
            int dark = scn.GetDSLostPileCount();
            int light = scn.GetLSLostPileCount();
            scn.PassDeployActions();
            scn.PassAllResponses();
            assertEquals(test != 1, scn.AwaitingDSForceLossPayment());
            assertFalse(scn.AwaitingLSForceLossPayment());
            if (test != 1)
                scn.DSPayForceLossFromReserveDeck();
            scn.PassAllResponses();
            assertEquals(test == 1 ? dark : dark + 1, scn.GetDSLostPileCount());

            scn.SkipToLSTurn(Phase.DEPLOY);
            scn.PassDeployActions();
            scn.PassAllResponses();
            assertEquals(test != 1, scn.AwaitingLSForceLossPayment());
            assertFalse(scn.AwaitingDSForceLossPayment());
            if (test != 1)
                scn.LSPayForceLossFromReserveDeck();
            assertEquals(test == 1 ? light : light + 1, scn.GetLSLostPileCount());
        }
    }

    @Test
    public void CourtOfTheVileGangsterFlipsWithTwoCaptivesOrOneOfAbilityMoreThanTwo() {
        //test1: one captive of ability 1
        //test2: two captives of ability 1, at different Jabba's Palace sites
        //test3: one captive of ability 4 at a site that is not a Jabba's Palace site
        //test4: one captive of ability 4
        for (int test = 1; test <= 4; ++test) {
            var scn = GetScenario();
            scn.StartGame();
            var site = scn.GetDSCard(test == 3 ? "pit" : "chamber");
            var captive = test >= 3 ? scn.GetLSCard("luke") : scn.GetLSFiller(1);
            scn.MoveCardsToLocation(site, scn.GetDSFiller(1), captive);
            scn.CaptureCardWith(scn.GetDSFiller(1), captive);
            if (test == 2) {
                scn.MoveCardsToLocation(scn.GetDSCard("dungeon"), scn.GetDSFiller(2), scn.GetLSFiller(2));
                scn.CaptureCardWith(scn.GetDSFiller(2), scn.GetLSFiller(2));
            }
            scn.SkipToPhase(Phase.CONTROL);
            assertEquals(test == 2 || test == 4, scn.GetDSCard("objective").isFlipped());
        }
    }

    @Test
    public void IShallEnjoyWatchingYouDieDeploysSarlaccRancorOrRancorPitOncePerDeployPhase() {
        var scn = GetScenario();
        var objective = scn.GetDSCard("objective");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSCard("chamber"), scn.GetDSFiller(1), scn.GetLSCard("luke"));
        scn.CaptureCardWith(scn.GetDSFiller(1), scn.GetLSCard("luke"));
        scn.MoveCardsToBottomOfDSReserveDeck(scn.GetDSCard("rancorPit"), scn.GetDSCard("sarlacc"), scn.GetDSCard("rancor"), scn.GetDSCard("bay"));
        scn.DSActivateForceCheat(6);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(objective.isFlipped());
        scn.DSUseCardAction(objective, "Deploy card from Reserve Deck");
        assertTrue(DSMayChoose(scn, scn.GetDSCard("rancorPit")));
        assertTrue(DSMayChoose(scn, scn.GetDSCard("sarlacc")));
        assertFalse(DSMayChoose(scn, scn.GetDSCard("bay")));
        scn.DSChooseCard(scn.GetDSCard("sarlacc"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("pit"), scn.GetDSCard("sarlacc"));
        scn.LSPass();
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSCardActionAvailable(objective));
    }

    /** At the end of Dark's deploy phase Trap Door targets captive Luke. */
    private void TrapDoor(VirtualTableScenario scn) {
        scn.MoveCardsToDSHand(scn.GetDSCard("trapDoor"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.PassDeployActions();
        scn.DSPlayCard(scn.GetDSCard("trapDoor"));
        scn.DSChooseCard(scn.GetLSCard("luke"));
    }

    @Test
    public void IShallEnjoyWatchingYouDieRelocatesCaptiveTargetedByTrapDoorWithoutDestiny() {
        var scn = GetFlippedScenario();
        // destiny 0 + 2 would not be more than Luke's ability
        scn.PrepareDSDestiny(0);
        TrapDoor(scn);
        var top = scn.GetTopOfDSReserveDeck();
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("rancorPit"), scn.GetLSCard("luke"));
        assertFalse(scn.GetLSCard("luke").isCaptive());
        assertEquals(top, scn.GetTopOfDSReserveDeck());
    }

    @Test
    public void IShallEnjoyWatchingYouDieMakesOpponentLoseForfeitOfCharacterEatenByRancor() {
        var scn = GetFlippedScenario();
        var luke = scn.GetLSCard("luke");
        scn.MoveCardsToLocation(scn.GetDSCard("rancorPit"), scn.GetDSCard("rancor"));
        TrapDoor(scn);
        scn.PassAllResponses();
        scn.SkipToPhase(Phase.BATTLE);
        scn.PrepareDSDestiny(3);
        scn.DSUseCardAction(scn.GetDSCard("rancor"), "Initiate attack");
        scn.PassAllResponses();
        scn.PassWeaponsSegmentActions();
        scn.PassAllResponsesUntil("Do you want to draw 1 destiny?");
        scn.LSChooseNo();
        scn.PassResponses();
        scn.DSExpectDecision("just eaten by");
        scn.DSChooseAction("lose 7 Force");
        scn.PassAllResponsesUntil("Choose Force to lose");
        int lost = scn.GetLSLostPileCount();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(lost + 7, scn.GetLSLostPileCount());
        assertInZone(Zone.OUT_OF_PLAY, luke);
    }

    @Test
    public void IShallEnjoyWatchingYouDieFlipsBackWithoutCaptivesUnlessOpponentsCharacterIsWithRancor() {
        for (boolean withRancor : new boolean[]{false, true}) {
            var scn = GetFlippedScenario();
            scn.MoveCardsToLocation(scn.GetDSCard("rancorPit"), scn.GetDSCard("rancor"));
            if (withRancor)
                scn.MoveCardsToLocation(scn.GetDSCard("rancorPit"), scn.GetLSCard("saurin"));
            scn.SkipToPhase(Phase.DEPLOY);
            assertTrue(scn.GetDSCard("objective").isFlipped());
            scn.MoveCardsToLSHand(scn.GetLSCard("luke"));
            scn.SkipToPhase(Phase.BATTLE);
            assertEquals(withRancor, scn.GetDSCard("objective").isFlipped());
        }
    }
}
