package com.gempukku.swccgo.cards.set14.dark;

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

/** Invasion / In Complete Control */
public class Card_14_113_Tests {
    /** The Objective, and the cards that it deploys at the start of the game. */
    private static final StartingSetup OBJECTIVE = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("objective", "14_113"); // Invasion
                put("naboo", "12_169"); // Naboo
                put("flagship", "14_114"); // Blockade Flagship
                put("swamp", "12_171"); // Naboo: Swamp
                put("racks", "14_96"); // Droid Racks
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
        }
    };

    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("disorder", "5_20"); // Civil Disorder
                    put("xwing", "1_146"); // X-wing
                    put("obi", "1_21"); // Obi-Wan Kenobi
                    put("saber", "1_155"); // Jedi Lightsaber
                    put("interrupt", "7_84"); // Balanced Attack
                }},
                new HashMap<>() {{
                    put("throneRoom", "12_174"); // Naboo: Theed Palace Throne Room
                    put("courtyard", "12_172"); // Naboo: Theed Palace Courtyard
                    put("camp", "1_292"); // Tatooine: Jawa Camp
                    put("gunray", "12_112"); // Nute Gunray
                    put("rune", "12_117"); // Rune Haako
                    put("infantry", "14_80"); // Infantry Battle Droid
                    put("officer", "14_73"); // Battle Droid Officer
                    put("destroyer", "12_104"); // Destroyer Droid
                    put("infantry2", "14_80"); // Infantry Battle Droid
                    put("fighter", "12_181"); // Droid Starfighter
                    put("battleship", "12_184"); // Trade Federation Battleship
                    put("vader", "1_168"); // Darth Vader
                    put("ponda", "1_190"); // Ponda Baba
                    put("tie", "1_304"); // TIE Fighter
                    put("r4", "1_193"); // R4-M9 (Arfour-Emmnine)
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, OBJECTIVE,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void InvasionStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("objective").getBlueprint();

        assertEquals("Invasion", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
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

    /** Nute Gunray controls the Throne Room and Blockade Flagship the Naboo system; Dark's first control phase. */
    private VirtualTableScenario GetFlippedScenario() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("throneRoom"));
        scn.MoveCardsToLocation(scn.GetDSCard("throneRoom"), scn.GetDSCard("gunray"));
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.GetDSCard("objective").isFlipped());
        return scn;
    }

    private VirtualTableScenario GetScenarioWithSide(boolean flipped) {
        if (flipped)
            return GetFlippedScenario();
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void InvasionDeploysItsCards() {
        var scn = GetScenario();
        scn.StartGame();
        assertInZone(Zone.LOCATIONS, scn.GetDSCard("naboo"), scn.GetDSCard("swamp"));
        assertAtLocation(scn.GetDSCard("naboo"), scn.GetDSCard("flagship"));
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("racks"));
        assertFalse(scn.GetDSCard("objective").isFlipped());
    }

    @Test
    public void InvasionRestrictsCardsWithAbilityToTradeFederationOnBothSides() {
        for (boolean flipped : new boolean[]{false, true}) {
            var scn = GetScenarioWithSide(flipped);
            scn.MoveCardsToDSHand(scn.GetDSCard("battleship"), scn.GetDSCard("rune"), scn.GetDSCard("infantry"), scn.GetDSCard("r4"),
                    scn.GetDSCard("vader"), scn.GetDSCard("ponda"), scn.GetDSCard("tie"), scn.GetDSFiller(1));
            scn.DSActivateForceCheat(8);
            scn.SkipToPhase(Phase.DEPLOY);
            assertTrue(scn.DSDeployAvailable(scn.GetDSCard("battleship")));
            assertTrue(scn.DSDeployAvailable(scn.GetDSCard("rune"))); // Trade Federation in lore
            assertTrue(scn.DSDeployAvailable(scn.GetDSCard("infantry"))); // no ability
            assertTrue(scn.DSDeployAvailable(scn.GetDSCard("r4"))); // no ability
            assertFalse(scn.DSDeployAvailable(scn.GetDSCard("vader")));
            assertFalse(scn.DSDeployAvailable(scn.GetDSCard("ponda")));
            assertFalse(scn.DSDeployAvailable(scn.GetDSCard("tie")));
            assertFalse(scn.DSDeployAvailable(scn.GetDSFiller(1)));
        }
    }

    @Test
    public void InvasionCancelsCivilDisorder() {
        for (boolean flipped : new boolean[]{false, true}) {
            var scn = GetScenarioWithSide(flipped);
            var disorder = scn.GetLSCard("disorder");
            scn.MoveCardsToLSHand(disorder);
            scn.SkipToLSTurn(Phase.DEPLOY);
            scn.LSDeployCard(disorder);
            scn.PassAllResponses();
            assertInZone(Zone.TOP_OF_LOST_PILE, disorder);
        }
    }

    @Test
    public void InvasionDeploysNabooSiteFromReserveDeckOncePerDeployPhase() {
        var scn = GetScenario();
        var objective = scn.GetDSCard("objective");
        var courtyard = scn.GetDSCard("courtyard");
        scn.StartGame();
        scn.MoveCardsToBottomOfDSReserveDeck(courtyard, scn.GetDSCard("throneRoom"), scn.GetDSCard("camp"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSUseCardAction(objective, "Deploy Naboo site");
        assertTrue(DSMayChoose(scn, courtyard));
        assertFalse(DSMayChoose(scn, scn.GetDSCard("camp")));
        scn.DSChooseCard(courtyard);
        scn.DSExpectDecision("On which side");
        scn.DSChoose("Left");
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, courtyard);
        scn.LSPass();
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSCardActionAvailable(objective));
    }

    @Test
    public void InvasionCancelsOpponentsForceIconsAtNabooSystemUntilItFlips() {
        for (boolean flipped : new boolean[]{false, true}) {
            var scn = GetScenarioWithSide(flipped);
            assertEquals(flipped ? 2 : 0, scn.GetIconCount(scn.GetDSCard("naboo"), Icon.LIGHT_FORCE));
            assertEquals(2, scn.GetIconCount(scn.GetDSCard("naboo"), Icon.DARK_FORCE));
            assertEquals(1, scn.GetIconCount(scn.GetDSCard("swamp"), Icon.LIGHT_FORCE));
        }
    }

    @Test
    public void InvasionFlipsOnlyWithNeimoidianControllingThroneRoomAndControlOfNabooSystem() {
        //test1: a character that is no Neimoidian at the Throne Room
        //test2: a Neimoidian there together with an opponent's character
        //test3: the opponent is at the Naboo system too
        //test4: both conditions met
        for (int test = 1; test <= 4; ++test) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetDSCard("throneRoom"));
            scn.MoveCardsToLocation(scn.GetDSCard("throneRoom"), scn.GetDSCard(test == 1 ? "ponda" : "gunray"));
            if (test == 2)
                scn.MoveCardsToLocation(scn.GetDSCard("throneRoom"), scn.GetLSFiller(1));
            if (test == 3)
                scn.MoveCardsToLocation(scn.GetDSCard("naboo"), scn.GetLSCard("xwing"));
            scn.SkipToPhase(Phase.CONTROL);
            assertEquals(test == 4, scn.GetDSCard("objective").isFlipped());
        }
    }

    @Test
    public void InCompleteControlLimitsForceDrainLossToTwo() {
        for (boolean flipped : new boolean[]{false, true}) {
            var scn = GetScenarioWithSide(flipped);
            var site = scn.GetDSCard("courtyard");
            scn.MoveLocationToTable(site);
            scn.MoveCardsToLocation(site, scn.GetLSCard("obi"));
            scn.AttachCardsTo(scn.GetLSCard("obi"), scn.GetLSCard("saber"));
            scn.SkipToLSTurn(Phase.CONTROL);
            int lost = scn.GetDSLostPileCount();
            // two Dark Side icons and the lightsaber's bonus
            scn.LSForceDrainAt(site);
            while (!scn.LSAnyDecisionsAvailable())
                scn.DSPass();
            scn.LSUseCardAction(scn.GetLSCard("saber"));
            scn.PassAllResponses();
            scn.DSPayRemainingForceLossFromReserveDeck();
            scn.PassAllResponses();
            assertEquals(lost + (flipped ? 2 : 3), scn.GetDSLostPileCount());
        }
    }

    @Test
    public void InCompleteControlMakesBattleDroidsDeployForOneLess() {
        // Infantry Battle Droid prints deploy 3, Destroyer Droid 3
        for (boolean flipped : new boolean[]{false, true}) {
            var scn = GetScenarioWithSide(flipped);
            scn.MoveCardsToDSHand(scn.GetDSCard("infantry"), scn.GetDSCard("destroyer"));
            scn.DSActivateForceCheat(6);
            scn.SkipToPhase(Phase.DEPLOY);
            int force = scn.GetDSForcePileCount();
            scn.DSDeployCardAndPassResponses(scn.GetDSCard("infantry"), scn.GetDSCard("swamp"));
            assertEquals(force - (flipped ? 3 - 1 : 3), scn.GetDSForcePileCount());
            scn.LSPass();
            force = scn.GetDSForcePileCount();
            scn.DSDeployCardAndPassResponses(scn.GetDSCard("destroyer"), scn.GetDSCard("swamp"));
            assertEquals(force - 3, scn.GetDSForcePileCount());
        }
    }

    private int GetBattleDestinyDraws(boolean flipped, String... names) {
        var scn = GetScenarioWithSide(flipped);
        var swamp = scn.GetDSCard("swamp");
        for (String name : names)
            scn.MoveCardsToLocation(swamp, scn.GetDSCard(name));
        scn.MoveCardsToLocation(swamp, scn.GetLSFiller(1));
        scn.SkipToPhase(Phase.BATTLE);
        scn.EnsureDSForcePile(2);
        scn.DSInitiateBattle(swamp);
        scn.PassAllResponses();
        return scn.GetDSBattleDestinyCount();
    }

    @Test
    public void InCompleteControlDrawsTwoBattleDestinyWithTwoPresenceDroidsOfDifferentTitlesOrOneAndNeimoidian() {
        assertEquals(0, GetBattleDestinyDraws(false, "infantry", "officer"));
        assertEquals(2, GetBattleDestinyDraws(true, "infantry", "officer"));
        assertEquals(0, GetBattleDestinyDraws(true, "infantry", "infantry2"));
        assertEquals(2, GetBattleDestinyDraws(true, "infantry", "rune"));
        assertEquals(0, GetBattleDestinyDraws(true, "infantry", "r4"));
    }

    @Test
    public void InCompleteControlMakesDroidStarfightersImmuneToAttritionLessThanThree() {
        for (boolean flipped : new boolean[]{false, true}) {
            var scn = GetScenarioWithSide(flipped);
            var q = scn.game().getModifiersQuerying();
            scn.MoveCardsToLocation(scn.GetDSCard("naboo"), scn.GetDSCard("fighter"), scn.GetDSCard("tie"));
            assertEquals(flipped ? 3 : 0, q.getImmunityToAttritionLessThan(scn.gameState(), scn.GetDSCard("fighter")), scn.epsilon);
            assertEquals(0, q.getImmunityToAttritionLessThan(scn.gameState(), scn.GetDSCard("tie")), scn.epsilon);
        }
    }

    /** Light draws the given card for battle destiny at the Swamp; true if the Objective may place it out of play. */
    private boolean isPlaceOffered(VirtualTableScenario scn, PhysicalCardImpl drawn) {
        var swamp = scn.GetDSCard("swamp");
        scn.MoveCardsToLocation(swamp, scn.GetLSCard("obi"), scn.GetDSCard("infantry"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.EnsureDSForcePile(2);
        scn.MoveCardsToTopOfLSReserveDeck(drawn);
        scn.DSInitiateBattle(swamp);
        scn.PassAllResponses();
        scn.PassWeaponsSegmentActions();
        while (!scn.LSDecisionAvailable("battle destiny?"))
            scn.PassResponses();
        scn.LSChooseYes();
        while (!scn.IsAttritionCalculated() && scn.GetCurrentDecision() != null) {
            if (TK(206, scn.DSDecisionAvailable("Just drew") && scn.DSCardActionAvailable(scn.GetDSCard("objective"), "Place battle destiny card out of play")))
                return true;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }

    @Test
    public void InCompleteControlPlacesInterruptDrawnForBattleDestinyOutOfPlay() {
        var other = GetFlippedScenario();
        assertFalse(isPlaceOffered(other, other.GetLSFiller(1)));

        var scn = GetFlippedScenario();
        var interrupt = scn.GetLSCard("interrupt");
        assertTrue(isPlaceOffered(scn, interrupt));
        scn.DSUseCardAction(scn.GetDSCard("objective"), "Place battle destiny card out of play");
        scn.PassAllResponses();
        assertInZone(Zone.OUT_OF_PLAY, interrupt);
    }

    @Test
    public void InCompleteControlFlipsBackWhenOpponentControlsNabooSystemOrThroneRoom() {
        //test1: the opponent controls the Throne Room
        //test2: the opponent controls the Naboo system
        //test3: neither player is at either
        for (int test = 1; test <= 3; ++test) {
            var scn = GetFlippedScenario();
            scn.MoveCardsToDSHand(scn.GetDSCard("gunray"), scn.GetDSCard("flagship"));
            if (test == 1)
                scn.MoveCardsToLocation(scn.GetDSCard("throneRoom"), scn.GetLSFiller(1));
            if (test == 2)
                scn.MoveCardsToLocation(scn.GetDSCard("naboo"), scn.GetLSCard("xwing"));
            scn.SkipToPhase(Phase.DEPLOY);
            assertEquals(test == 3, scn.GetDSCard("objective").isFlipped());
        }
    }

    private static boolean TK(int n, boolean b) { System.out.println("\nTK 14_113 " + n + " " + b); return b; }
}
