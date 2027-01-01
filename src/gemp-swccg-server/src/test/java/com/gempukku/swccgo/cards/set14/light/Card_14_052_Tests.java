package com.gempukku.swccgo.cards.set14.light;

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

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/** We Have A Plan / They Will Be Lost And Confused */
public class Card_14_052_Tests {
    /** The Objective, and the cards that it deploys at the start of the game. */
    private static final StartingSetup OBJECTIVE = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("objective", "14_52"); // We Have A Plan
                put("throneRoom", "12_83"); // Naboo: Theed Palace Throne Room
                put("hallway", "14_51"); // Naboo: Theed Palace Hallway
                put("courtyard", "12_81"); // Naboo: Theed Palace Courtyard
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
            scn.LSExpectDecision("On which side");
            scn.LSChoose("Left");
        }
    };

    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("amidala", "12_22"); // Queen Amidala, Ruler Of Naboo
                    put("panaka", "12_2"); // Captain Panaka
                    put("luke", "1_19"); // Luke Skywalker
                    put("quigon", "11_10"); // Qui-Gon Jinn
                    put("obi", "1_21"); // Obi-Wan Kenobi
                    put("saurin", "2_20"); // Saurin
                    put("bravo", "14_58"); // Bravo Fighter
                    put("cruiser", "12_93"); // Republic Cruiser
                    put("xwing", "1_146"); // X-wing
                    put("droid", "1_24"); // R2-X2 (Artoo-Extoo)
                    put("naboo", "12_78"); // Naboo
                }},
                new HashMap<>() {{
                    put("destiny", "9_134"); // Your Destiny
                    put("battleship", "12_184"); // Trade Federation Battleship
                    put("vader", "1_168"); // Darth Vader
                    put("saber", "1_314"); // Dark Jedi Lightsaber
                    put("fett", "109_8"); // Boba Fett In Slave I
                    put("order", "9_96"); // We're In Attack Position Now
                    put("pilot", "12_111"); // Neimoidian Pilot
                }},
                20, 20,
                OBJECTIVE, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void WeHaveAPlanStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("objective").getBlueprint();

        assertEquals("We Have A Plan", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertNull(card.getUniqueness());
        assertEquals(0, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.OBJECTIVE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.OBJECTIVE);
            add(Icon.THEED_PALACE);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Queen Amidala controls the Throne Room; Dark's first control phase. */
    private VirtualTableScenario GetFlippedScenario() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSCard("throneRoom"), scn.GetLSCard("amidala"));
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.GetLSCard("objective").isFlipped());
        return scn;
    }

    @Test
    public void WeHaveAPlanDeploysItsSites() {
        var scn = GetScenario();
        scn.StartGame();
        assertInZone(Zone.LOCATIONS, scn.GetLSCard("throneRoom"), scn.GetLSCard("hallway"), scn.GetLSCard("courtyard"));
        assertFalse(scn.GetLSCard("objective").isFlipped());
    }

    @Test
    public void WeHaveAPlanRestrictsCardsWithAbilityOnBothSides() {
        for (boolean flipped : new boolean[]{false, true}) {
            var scn = flipped ? GetFlippedScenario() : GetScenario();
            if (!flipped)
                scn.StartGame();
            scn.MoveLocationToTable(scn.GetLSCard("naboo"));
            scn.MoveCardsToLSHand(scn.GetLSCard("panaka"), scn.GetLSCard("quigon"), scn.GetLSCard("saurin"), scn.GetLSCard("bravo"),
                    scn.GetLSCard("droid"), scn.GetLSCard("luke"), scn.GetLSCard("obi"), scn.GetLSCard("xwing"), scn.GetLSFiller(1));
            scn.SkipToLSTurn();
            scn.LSActivateForceCheat(6);
            scn.SkipToPhase(Phase.CONTROL);
            if (flipped) {
                // Amidala controls the Throne Room
                scn.LSUseCardAction(scn.GetLSCard("objective"), "lose 2 Force");
                scn.PassAllResponses();
                scn.DSPayRemainingForceLossFromReserveDeck();
            }
            scn.SkipToPhase(Phase.DEPLOY);
            assertEquals(flipped, scn.GetLSCard("objective").isFlipped());
            assertTrue(scn.LSDeployAvailable(scn.GetLSCard("panaka"))); // Republic character
            assertTrue(scn.LSDeployAvailable(scn.GetLSCard("quigon"))); // [Episode I] Jedi
            assertTrue(scn.LSDeployAvailable(scn.GetLSCard("saurin"))); // alien
            assertTrue(scn.LSDeployAvailable(scn.GetLSCard("bravo"))); // [Republic] starship
            assertTrue(scn.LSDeployAvailable(scn.GetLSCard("droid"))); // no ability
            assertFalse(scn.LSDeployAvailable(scn.GetLSCard("luke")));
            assertFalse(scn.LSDeployAvailable(scn.GetLSCard("obi"))); // Jedi without [Episode I]
            assertFalse(scn.LSDeployAvailable(scn.GetLSCard("xwing")));
            assertFalse(scn.LSDeployAvailable(scn.GetLSFiller(1)));

            // characters may not deploy to interior Naboo sites while the front is up
            scn.LSDeployCard(scn.GetLSCard("panaka"));
            assertTrue(scn.LSHasCardChoiceAvailable(scn.GetLSCard("courtyard")));
            assertEquals(flipped, scn.LSHasCardChoiceAvailable(scn.GetLSCard("throneRoom")));
            assertEquals(flipped, scn.LSHasCardChoiceAvailable(scn.GetLSCard("hallway")));
        }
    }

    @Test
    public void WeHaveAPlanSuspendsYourDestiny() {
        var scn = GetScenario();
        scn.StartGame();
        scn.AttachCardsTo(scn.GetDSStartingLocation(), scn.GetDSCard("destiny"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.GetDSCard("destiny").isSuspended());
    }

    /** Dark plays Agents Of Black Sun / Vengeance Of The Dark Prince, with Prince Xizor. */
    private VirtualTableScenario GetBlackSunScenario() {
        return new VirtualTableScenario(new HashMap<>(), new HashMap<>(), 20, 20, OBJECTIVE, new StartingSetup() {
            @Override
            public HashMap<String, String> Cards() {
                return new HashMap<>() {{
                    put("vengeance", "10_29"); // Agents Of Black Sun
                    put("city", "7_277"); // Coruscant: Imperial City
                    put("xizor", "10_45"); // Prince Xizor
                    put("coruscant", "7_275"); // Coruscant
                }};
            }

            @Override
            public void Setup(VirtualTableScenario scn) {
            }
        }, StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts, StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void WeHaveAPlanLosesNoForceToVengeanceOfTheDarkPrince() {
        var scn = GetBlackSunScenario();
        var vengeance = scn.GetDSCard("vengeance");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSCard("courtyard"), scn.GetDSCard("xizor"));
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(vengeance.isFlipped());
        int lost = scn.GetLSLostPileCount();
        scn.DSUseCardAction(vengeance, "lose 1 Force");
        scn.PassAllResponses();
        assertFalse(scn.AwaitingLSForceLossPayment());
        assertEquals(lost, scn.GetLSLostPileCount());
    }

    @Test
    public void WeHaveAPlanActivatesOneForceOncePerTurnUntilItFlips() {
        var scn = GetScenario();
        var objective = scn.GetLSCard("objective");
        scn.StartGame();
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPass();
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(objective, "Activate 1 Force");
        scn.PassAllResponses();
        assertEquals(force + 1, scn.GetLSForcePileCount());
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(objective));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.LSCardActionAvailable(objective, "Activate 1 Force"));

        var back = GetFlippedScenario();
        back.DSPass();
        assertFalse(back.LSCardActionAvailable(back.GetLSCard("objective")));
    }

    @Test
    public void WeHaveAPlanFlipsOnlyWhenYouControlThroneRoomWithAmidala() {
        //test1: Panaka controls it
        //test2: Amidala is there with an opponent's character
        //test3: Amidala controls it
        for (int test = 1; test <= 3; ++test) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveCardsToLocation(scn.GetLSCard("throneRoom"), scn.GetLSCard(test == 1 ? "panaka" : "amidala"));
            if (test == 2)
                scn.MoveCardsToLocation(scn.GetLSCard("throneRoom"), scn.GetDSFiller(1));
            scn.SkipToPhase(Phase.CONTROL);
            assertEquals(test == 3, scn.GetLSCard("objective").isFlipped());
        }
    }

    @Test
    public void TheyWillBeLostAndConfusedLimitsForceDrainLossToTwo() {
        for (boolean flipped : new boolean[]{false, true}) {
            var scn = GetScenario();
            scn.StartGame();
            if (flipped)
                scn.MoveCardsToLocation(scn.GetLSCard("throneRoom"), scn.GetLSCard("amidala"));
            // Vader with a lightsaber at a site with two Light Side icons drains for 3
            scn.MoveCardsToLocation(scn.GetLSCard("courtyard"), scn.GetDSCard("vader"));
            scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("saber"));
            scn.SkipToPhase(Phase.CONTROL);
            assertEquals(flipped, scn.GetLSCard("objective").isFlipped());
            int lost = scn.GetLSLostPileCount();
            scn.DSForceDrainAt(scn.GetLSCard("courtyard"));
            scn.LSPass();
            scn.DSUseCardAction(scn.GetDSCard("saber"));
            scn.PassAllResponses();
            scn.LSPayRemainingForceLossFromReserveDeck();
            scn.PassAllResponses();
            assertEquals(lost + (flipped ? 2 : 3), scn.GetLSLostPileCount());
        }
    }

    @Test
    public void TheyWillBeLostAndConfusedImprovesRepublicStarshipsAndCancelsTradeFederationImmunity() {
        for (boolean flipped : new boolean[]{false, true}) {
            var scn = flipped ? GetFlippedScenario() : GetScenario();
            if (!flipped)
                scn.StartGame();
            var naboo = scn.GetLSCard("naboo");
            var battleship = scn.GetDSCard("battleship");
            var q = scn.game().getModifiersQuerying();
            scn.MoveLocationToTable(naboo);
            scn.MoveCardsToLocation(naboo, scn.GetLSCard("cruiser"), scn.GetLSCard("xwing"), battleship, scn.GetDSCard("fett"));
            assertEquals(flipped ? 3 + 2 : 3, scn.GetPower(scn.GetLSCard("cruiser")));
            assertEquals(3, scn.GetPower(scn.GetLSCard("xwing")));

            // We're In Attack Position Now makes capital starships with a pilot character immune to attrition < 4
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("order"));
            scn.BoardAsPilot(battleship, scn.GetDSCard("pilot"));
            assertEquals(flipped ? 0 : 4, q.getImmunityToAttritionLessThan(scn.gameState(), battleship), scn.epsilon);
            // Boba Fett In Slave I is no [Trade Federation] starship
            assertEquals(5, q.getImmunityToAttritionLessThan(scn.gameState(), scn.GetDSCard("fett")), scn.epsilon);
        }
    }

    /** Dark draws the given battle destiny at the Courtyard. */
    private VirtualTableScenario GetDestinyScenario(int destiny, int force) {
        var scn = GetFlippedScenario();
        var site = scn.GetLSCard("courtyard");
        scn.MoveCardsToLocation(site, scn.GetDSFillerRange(1, 4).toArray(new PhysicalCardImpl[0]));
        scn.MoveCardsToLocation(site, scn.GetLSFiller(1));
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSActivateForceCheat(1);
        scn.DrainLSForcePileTo(force);
        scn.PrepareDSDestiny(destiny);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        scn.PassWeaponsSegmentActions();
        while (!scn.DSDecisionAvailable("battle destiny?"))
            scn.PassResponses();
        scn.DSChooseYes();
        return scn;
    }

    private boolean isCancelOffered(VirtualTableScenario scn) {
        while (!scn.IsAttritionCalculated() && scn.GetCurrentDecision() != null) {
            if (TK(212, scn.LSDecisionAvailable("Just drew") && scn.LSCardActionAvailable(scn.GetLSCard("objective"), "Cancel battle destiny")))
                return true;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }

    @Test
    public void TheyWillBeLostAndConfusedMayCancelOpponentsBattleDestinyGreaterThanThreeForOneForce() {
        assertFalse(isCancelOffered(GetDestinyScenario(3, 1)));
        assertFalse(isCancelOffered(GetDestinyScenario(4, 0)));
        var scn = GetDestinyScenario(4, 1);
        assertTrue(isCancelOffered(scn));
        scn.LSUseCardAction(scn.GetLSCard("objective"), "Cancel battle destiny");
        scn.PassAllResponses();
        assertEquals(0, scn.GetDSTotalDestiny());
        assertEquals(0, scn.GetLSForcePileCount());
    }

    /** Light's control phase with Amidala and Panaka each controlling a site. */
    private VirtualTableScenario GetControlScenario() {
        var scn = GetFlippedScenario();
        scn.MoveCardsToLocation(scn.GetLSCard("courtyard"), scn.GetLSCard("panaka"));
        // controlled, but by neither of them
        scn.MoveCardsToLocation(scn.GetLSCard("hallway"), scn.GetLSCard("saurin"));
        scn.SkipToLSTurn(Phase.CONTROL);
        return scn;
    }

    @Test
    public void TheyWillBeLostAndConfusedMakesOpponentLoseTwoForceForEachBattlegroundSiteControlledWithAmidalaOrPanaka() {
        var scn = GetControlScenario();
        var objective = scn.GetLSCard("objective");
        int lost = scn.GetDSLostPileCount();
        scn.LSUseCardAction(objective, "lose 4 Force");
        scn.PassAllResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(lost + 4, scn.GetDSLostPileCount());
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(objective));
        scn.SkipToPhase(Phase.DEPLOY);
        assertEquals(lost + 4, scn.GetDSLostPileCount());
    }

    @Test
    public void TheyWillBeLostAndConfusedForceLossHappensAtEndOfControlPhaseIfNotUsed() {
        var scn = GetControlScenario();
        int lost = scn.GetDSLostPileCount();
        scn.PassControlActions();
        scn.PassAllResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        assertEquals(lost + 4, scn.GetDSLostPileCount());
    }

    @Test
    public void TheyWillBeLostAndConfusedFlipsBackOnlyWhenOpponentControlsThroneRoom() {
        var scn = GetFlippedScenario();
        scn.MoveCardsToLSHand(scn.GetLSCard("amidala"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.GetLSCard("objective").isFlipped());
        scn.MoveCardsToLocation(scn.GetLSCard("throneRoom"), scn.GetDSFiller(1));
        scn.SkipToPhase(Phase.BATTLE);
        assertFalse(scn.GetLSCard("objective").isFlipped());
    }

    private static boolean TK(int n, boolean b) { System.out.println("\nTK 14_52 " + n + " " + b); return b; }
}
