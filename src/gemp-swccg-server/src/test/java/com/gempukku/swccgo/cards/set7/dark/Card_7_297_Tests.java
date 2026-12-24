package com.gempukku.swccgo.cards.set7.dark;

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

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/** Hunt Down And Destroy The Jedi / Their Fire Has Gone Out Of The Universe */
public class Card_7_297_Tests {
    /** The Objective, and the cards that it deploys at the start of the game. */
    private static final StartingSetup OBJECTIVE = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("objective", "7_297"); // Hunt Down And Destroy The Jedi
                put("holotheatre", "4_161"); // Executor: Holotheatre
                put("visage", "4_135"); // Visage Of The Emperor
                put("chamber", "4_163"); // Executor: Meditation Chamber
                put("epicDuel", "5_129"); // Epic Duel
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
        }
    };

    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("obi", "1_21"); // Obi-Wan Kenobi
                    put("sense", "1_109"); // Sense
                    put("alter", "1_71"); // Alter
                    put("attack", "7_84"); // Balanced Attack
                    put("effect", "9_39"); // Squadron Assignments
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                    put("vaderSaber", "1_324"); // Vader's Lightsaber
                    put("scan", "1_266"); // Scanning Crew
                    put("circle", "1_271"); // The Circle Is Now Complete
                    put("sense", "1_267"); // Sense
                    put("alter", "1_234"); // Alter
                    put("command", "9_137"); // Imperial Command
                    put("effect", "8_117"); // Aratech Corporation
                    put("camp", "1_292"); // Tatooine: Jawa Camp
                    put("comm", "4_159"); // Executor: Comm Station
                    put("control", "4_160"); // Executor: Control Station
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, OBJECTIVE,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void HuntDownAndDestroyTheJediStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("objective").getBlueprint();

        assertEquals("Hunt Down And Destroy The Jedi", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertNull(card.getUniqueness());
        assertEquals(0, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.OBJECTIVE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.OBJECTIVE);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Starts the game and answers the two optional deployments. */
    private VirtualTableScenario GetStartedScenario(boolean chamber, boolean epicDuel) {
        var scn = GetScenario();
        scn.StartGame();
        scn.DSExpectDecision("Choose Meditation Chamber to deploy");
        if (chamber)
            scn.DSChooseCard(scn.GetDSCard("chamber"));
        else
            scn.DSPass();
        if (scn.DSDecisionAvailable("On which side"))
            scn.DSChoose("Left");
        scn.DSExpectDecision("Choose Epic Duel to deploy");
        if (epicDuel)
            scn.DSChooseCard(scn.GetDSCard("epicDuel"));
        else
            scn.DSPass();
        scn.PassAllResponses();
        assertTrue(scn.AwaitingDSActivatePhaseActions());
        // the opening hands were drawn after these choices
        for (var card : new ArrayList<>(scn.GetDSHand()))
            scn.MoveCardsToBottomOfDSReserveDeck((PhysicalCardImpl) card);
        for (var card : new ArrayList<>(scn.GetLSHand()))
            scn.MoveCardsToBottomOfLSReserveDeck((PhysicalCardImpl) card);
        return scn;
    }

    /** Vader at a battleground site on Dark's first turn, in the control phase. */
    private VirtualTableScenario GetFlippedScenario() {
        var scn = GetStartedScenario(true, false);
        scn.MoveLocationToTable(scn.GetDSCard("camp"));
        scn.MoveCardsToLocation(scn.GetDSCard("camp"), scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.GetDSCard("objective").isFlipped());
        return scn;
    }

    /** Visage Of The Emperor makes players lose Force at the end of the turn; pays for it and goes on to Light's turn. */
    private void GoToLSTurn(VirtualTableScenario scn, Phase phase) {
        scn.SkipToPhase(Phase.DRAW);
        scn.PassDrawActions();
        scn.PassAllResponses();
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        if (scn.AwaitingDSForceLossPayment())
            scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(scn.LS, scn.GetCurrentPlayer());
        scn.SkipToPhase(phase);
    }

    @Test
    public void HuntDownAndDestroyTheJediDeploysHolotheatreAndVisageAndOptionallyChamberAndEpicDuel() {
        for (boolean chamber : new boolean[]{false, true}) {
            for (boolean epicDuel : new boolean[]{false, true}) {
                var scn = GetStartedScenario(chamber, epicDuel);
                assertInZone(Zone.LOCATIONS, scn.GetDSCard("holotheatre"));
                assertTrue(scn.IsAttachedTo(scn.GetDSCard("holotheatre"), scn.GetDSCard("visage")));
                assertEquals(chamber, scn.GetDSCard("chamber").getZone().isInPlay());
                assertEquals(epicDuel, scn.GetDSCard("epicDuel").getZone().isInPlay());
                assertFalse(scn.GetDSCard("objective").isFlipped());
            }
        }
    }

    @Test
    public void HuntDownAndDestroyTheJediTakesVaderIntoHandForFourForceInYourMovePhase() {
        var scn = GetStartedScenario(false, false);
        var vader = scn.GetDSCard("vader");
        var saber = scn.GetDSCard("vaderSaber");
        var objective = scn.GetDSCard("objective");
        scn.MoveCardsToLocation(scn.GetDSCard("holotheatre"), vader);
        scn.AttachCardsTo(vader, saber);
        scn.EnsureDSForcePile(8);
        scn.SkipToPhase(Phase.BATTLE);
        assertFalse(scn.DSCardActionAvailable(objective));
        scn.SkipToPhase(Phase.MOVE);
        int force = scn.GetDSForcePileCount();

        scn.DSUseCardAction(objective, "Take Vader into hand");
        if (scn.DSHasCardChoiceAvailable(vader))
            scn.DSChooseCard(vader);
        scn.PassAllResponses();
        assertInHand(vader);
        assertInZone(Zone.USED_PILE, saber);
        assertEquals(force - 4, scn.GetDSForcePileCount());
    }

    @Test
    public void HuntDownAndDestroyTheJediTakesVaderOnlyFromLocationYouControlAndWithFourForce() {
        var contested = GetStartedScenario(false, false);
        contested.MoveCardsToLocation(contested.GetDSCard("holotheatre"), contested.GetDSCard("vader"), contested.GetLSFiller(1));
        contested.SkipToPhase(Phase.CONTROL);
        contested.EnsureDSForcePile(8);
        contested.SkipToPhase(Phase.MOVE);
        assertTrue(contested.AwaitingDSMovePhaseActions());
        assertFalse(contested.DSCardActionAvailable(contested.GetDSCard("objective")));

        var poor = GetStartedScenario(false, false);
        poor.MoveCardsToLocation(poor.GetDSCard("holotheatre"), poor.GetDSCard("vader"));
        poor.SkipToPhase(Phase.CONTROL);
        poor.EnsureDSForcePile(3);
        poor.DrainDSForcePileTo(3);
        poor.SkipToPhase(Phase.MOVE);
        assertTrue(poor.AwaitingDSMovePhaseActions());
        assertFalse(poor.DSCardActionAvailable(poor.GetDSCard("objective")));
    }

    /** Does Light's Alter (highest ability 6, Obi-Wan) cancel Dark's Effect with this destiny? */
    private boolean LSAlterSucceeds(int destiny) {
        var scn = GetStartedScenario(true, false);
        var effect = scn.GetDSCard("effect");
        scn.MoveCardsToLocation(scn.GetDSCard("chamber"), scn.GetLSCard("obi"));
        scn.MoveCardsToDSSideOfTable(effect);
        scn.MoveCardsToLSHand(scn.GetLSCard("alter"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPass();
        scn.PrepareLSDestiny(destiny);
        scn.LSPlayCard(scn.GetLSCard("alter"));
        scn.LSChooseCard(effect);
        if (scn.LSDecisionAvailable("highest-ability"))
            scn.LSChooseCard(scn.GetLSCard("obi"));
        scn.PassAllResponses();
        return !effect.getZone().isInPlay();
    }

    /** Does Dark's Sense (highest ability 6, Vader) cancel Light's Interrupt with this destiny? */
    private boolean DSSenseSucceeds(int destiny) {
        var scn = GetStartedScenario(true, false);
        scn.MoveCardsToLocation(scn.GetDSCard("chamber"), scn.GetDSCard("vader"));
        scn.MoveCardsToLSHand(scn.GetLSCard("attack"));
        scn.MoveCardsToDSHand(scn.GetDSCard("sense"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPass();
        scn.PrepareDSDestiny(destiny);
        scn.LSPlayCard(scn.GetLSCard("attack"), "hand");
        scn.DSPlayCard(scn.GetDSCard("sense"));
        if (scn.DSDecisionAvailable("highest-ability"))
            scn.DSChooseCard(scn.GetDSCard("vader"));
        scn.PassAllResponses();
        return scn.GetLSCard("attack").getZone() == Zone.TOP_OF_LOST_PILE;
    }

    @Test
    public void HuntDownAndDestroyTheJediAddsFourToBothPlayersSenseAndAlterDestiny() {
        // the destiny must be less than 6
        assertTrue(LSAlterSucceeds(1));
        assertFalse(LSAlterSucceeds(2));
        assertTrue(DSSenseSucceeds(1));
        assertFalse(DSSenseSucceeds(2));
    }

    @Test
    public void HuntDownAndDestroyTheJediFlipsOnlyWithVaderAndNoLukeOrJediAtBattlegroundSite() {
        //test1: Vader at a battleground site
        //test2: Vader at a site that is not a battleground
        //test3: as test1, Luke at another battleground site
        //test4: as test1, a Light Side Jedi at another battleground site
        //test5: as test1, a Light Side Jedi at a site that is not a battleground
        for (int test = 1; test <= 5; ++test) {
            var scn = GetStartedScenario(true, false);
            scn.MoveLocationToTable(scn.GetDSCard("comm"));
            scn.MoveLocationToTable(scn.GetDSCard("camp"));
            scn.MoveCardsToLocation(test == 2 ? scn.GetDSCard("comm") : scn.GetDSCard("camp"), scn.GetDSCard("vader"));
            if (test == 3)
                scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
            if (test == 4)
                scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("obi"));
            if (test == 5)
                scn.MoveCardsToLocation(scn.GetDSCard("comm"), scn.GetLSCard("obi"));
            scn.SkipToPhase(Phase.CONTROL);

            assertEquals(test == 1 || test == 5, scn.GetDSCard("objective").isFlipped());
        }
    }

    @Test
    public void HuntDownAndDestroyTheJediIsPlacedOutOfPlayIfYouPlayScanningCrew() {
        for (boolean flipped : new boolean[]{false, true}) {
            var scn = flipped ? GetFlippedScenario() : GetStartedScenario(false, false);
            scn.MoveCardsToDSHand(scn.GetDSCard("scan"));
            scn.MoveCardsToLSHand(scn.GetLSFiller(1));
            scn.EnsureDSForcePile(2);
            scn.SkipToPhase(Phase.CONTROL);
            scn.SkipToPhase(Phase.DEPLOY);
            assertEquals(flipped, scn.GetDSCard("objective").isFlipped());
            scn.DSPlayCard(scn.GetDSCard("scan"));
            scn.PassAllResponses();
            assertInZone(Zone.OUT_OF_PLAY, scn.GetDSCard("objective"));
        }
    }

    private VirtualTableScenario GetDuelScenario(boolean epic, boolean flipped) {
        var scn = GetStartedScenario(false, epic);
        var site = scn.GetDSCard("camp");
        scn.MoveLocationToTable(site);
        // where Obi-Wan is not at a battleground site, the Objective is flipped by Vader being at one
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"));
        if (!flipped)
            scn.MoveCardsToLocation(site, scn.GetLSCard("obi"));
        scn.MoveCardsToDSHand(scn.GetDSCard("circle"));
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.CONTROL);
        assertEquals(flipped, scn.GetDSCard("objective").isFlipped());
        return scn;
    }

    @Test
    public void HuntDownAndDestroyTheJediIsPlacedOutOfPlayIfYouInitiateNonEpicDuel() {
        var scn = GetDuelScenario(false, false);
        scn.DSPlayCard(scn.GetDSCard("circle"));
        scn.DSChooseCard(scn.GetLSCard("obi"));
        scn.DSChooseCard(scn.GetDSCard("vader"));
        scn.PassAllResponses();
        assertInZone(Zone.OUT_OF_PLAY, scn.GetDSCard("objective"));
    }

    @Test
    public void HuntDownAndDestroyTheJediStaysOnTableIfYouInitiateEpicDuel() {
        var scn = GetDuelScenario(true, false);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("sense"), scn.GetDSCard("alter"));
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSFiller(1), scn.GetLSFiller(2));
        scn.DSPlayCard(scn.GetDSCard("circle"), "epic duel");
        scn.DSChooseCard(scn.GetDSCard("vader"));
        scn.DSChooseCard(scn.GetLSCard("obi"));
        scn.PassAllResponsesUntil("Choose Force to lose");
        // the duel was fought
        assertInZone(Zone.OUT_OF_PLAY, scn.GetLSCard("obi"));
        assertTrue(scn.GetDSCard("objective").getZone().isInPlay());
    }

    @Test
    public void HuntDownAndDestroyTheJediIsPlacedOutOfPlayIfYouForceDrainAtExecutorSite() {
        for (boolean executor : new boolean[]{false, true}) {
            for (boolean flipped : new boolean[]{false, true}) {
                var scn = GetStartedScenario(false, false);
                // Light Side icons are needed to drain; Main Corridor's rule text gives none, so drain where there is one
                scn.MoveLocationToTable(scn.GetDSCard("camp"));
                scn.MoveCardsToLocation(scn.GetDSCard("camp"), flipped ? scn.GetDSCard("vader") : scn.GetDSFiller(1));
                scn.MoveCardsToLocation(scn.GetDSCard("holotheatre"), scn.GetDSFiller(2));
                scn.SkipToPhase(Phase.CONTROL);
                assertEquals(flipped, scn.GetDSCard("objective").isFlipped());
                scn.DSForceDrainAt(executor ? scn.GetDSCard("holotheatre") : scn.GetDSCard("camp"));
                scn.PassAllResponses();
                assertEquals(executor, scn.GetDSCard("objective").getZone() == Zone.OUT_OF_PLAY);
            }
        }
    }

    @Test
    public void TheirFireHasGoneOutOfTheUniverseStopsBattlesAndDrainsWhereOpponentHasJediOrSkywalker() {
        var scn = GetStartedScenario(true, false);
        var camp = scn.GetDSCard("camp");
        var jediSite = scn.GetDSCard("comm");
        var rebelSite = scn.GetDSCard("control");
        scn.MoveLocationToTable(camp);
        scn.MoveLocationToTable(jediSite);
        scn.MoveLocationToTable(rebelSite);
        scn.MoveCardsToLocation(camp, scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(jediSite, scn.GetLSCard("obi"));
        scn.MoveCardsToLocation(rebelSite, scn.GetLSFiller(1));
        scn.SkipToPhase(Phase.CONTROL);
        GoToLSTurn(scn, Phase.CONTROL);
        assertTrue(scn.GetDSCard("objective").isFlipped());
        // Obi-Wan's site against a Rebel Trooper's site, both with Dark Side icons
        assertFalse(scn.LSForceDrainAvailable(jediSite));
        assertTrue(scn.LSForceDrainAvailable(rebelSite));

        scn.MoveCardsToLocation(jediSite, scn.GetDSFiller(1));
        scn.MoveCardsToLocation(rebelSite, scn.GetDSFiller(2));
        scn.EnsureLSForcePile(4);
        scn.SkipToPhase(Phase.BATTLE);
        assertFalse(scn.LSCanInitiateBattle(jediSite));
        assertTrue(scn.LSCanInitiateBattle(rebelSite));
    }

    @Test
    public void TheirFireHasGoneOutOfTheUniverseDoesNotStopYourOwnBattlesThere() {
        var scn = GetStartedScenario(true, false);
        scn.MoveLocationToTable(scn.GetDSCard("camp"));
        scn.MoveCardsToLocation(scn.GetDSCard("camp"), scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(scn.GetDSCard("holotheatre"), scn.GetLSCard("obi"), scn.GetDSFiller(1));
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        assertTrue(scn.GetDSCard("objective").isFlipped());
        assertTrue(scn.DSCanInitiateBattle(scn.GetDSCard("holotheatre")));
    }

    @Test
    public void TheirFireHasGoneOutOfTheUniverseMakesYouLoseNoForceFromVisage() {
        //test1: front side up, both players lose 1 Force at the end of the turn
        //test2: this side up, only the opponent does
        for (boolean flipped : new boolean[]{false, true}) {
            var scn = flipped ? GetFlippedScenario() : GetStartedScenario(false, false);
            scn.SkipToPhase(Phase.DRAW);
            int dark = scn.GetDSLostPileCount();
            int light = scn.GetLSLostPileCount();
            scn.PassDrawActions();
            scn.PassAllResponses();
            scn.LSPayForceLossFromReserveDeck();
            scn.PassAllResponses();
            if (!flipped)
                scn.DSPayForceLossFromReserveDeck();
            scn.PassAllResponses();
            assertEquals(flipped ? dark : dark + 1, scn.GetDSLostPileCount());
            assertEquals(light + 1, scn.GetLSLostPileCount());
            assertEquals(scn.LS, scn.GetCurrentPlayer());
        }
    }

    /** Light's battle destiny, printed 5, with Vader where given. */
    private int GetLSBattleDestinyWithVaderAt(String site) {
        var scn = GetFlippedScenario();
        var battle = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(scn.GetDSCard(site), scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(battle, scn.GetDSFillerRange(1, 4).toArray(new PhysicalCardImpl[0]));
        scn.MoveCardsToLocation(battle, scn.GetLSFillerRange(1, 4));
        scn.SkipToPhase(Phase.BATTLE);
        assertTrue(scn.GetDSCard("objective").isFlipped());
        scn.DSInitiateBattle(battle);
        scn.PrepareLSDestiny(5);
        scn.PrepareDSDestiny(5);
        scn.SkipToEndOfPowerSegment(true);
        assertEquals(5, scn.GetDSTotalDestiny());
        return scn.GetLSTotalDestiny();
    }

    @Test
    public void TheirFireHasGoneOutOfTheUniverseSubtractsTwoFromOpponentsBattleDestinyWhileVaderAtMeditationChamber() {
        assertEquals(5 - 2, GetLSBattleDestinyWithVaderAt("chamber"));
        assertEquals(5, GetLSBattleDestinyWithVaderAt("holotheatre"));
    }

    @Test
    public void TheirFireHasGoneOutOfTheUniverseStopsOnlyOpponentsSenseAndAlter() {
        var scn = GetFlippedScenario();
        scn.MoveLocationToTable(scn.GetDSCard("comm"));
        scn.MoveCardsToLocation(scn.GetDSCard("comm"), scn.GetLSCard("obi"));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("effect"));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("effect"));
        scn.MoveCardsToLSHand(scn.GetLSCard("alter"), scn.GetLSCard("sense"));
        scn.MoveCardsToDSHand(scn.GetDSCard("alter"), scn.GetDSCard("command"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.DSCardPlayAvailable(scn.GetDSCard("alter")));
        scn.DSPass();
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("alter")));
        scn.LSPass();

        scn.SkipToPhase(Phase.BATTLE);
        scn.DSPlayCard(scn.GetDSCard("command"), "hand");
        scn.LSExpectDecision("Playing");
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("sense")));
    }

    @Test
    public void TheirFireHasGoneOutOfTheUniverseFlipsBackForLukeOrJediAtBattlegroundSiteOrWithoutVader() {
        //test1: Luke at a battleground site
        //test2: a Light Side Jedi at a battleground site
        //test3: a Light Side Jedi at a site that is not a battleground
        //test4: Vader not on table
        //test5: Vader on table, but not at a battleground site
        for (int test = 1; test <= 5; ++test) {
            var scn = GetFlippedScenario();
            scn.MoveLocationToTable(scn.GetDSCard("comm"));
            if (test == 1)
                scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
            if (test == 2)
                scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("obi"));
            if (test == 3)
                scn.MoveCardsToLocation(scn.GetDSCard("comm"), scn.GetLSCard("obi"));
            if (test == 4)
                scn.MoveCardsToDSHand(scn.GetDSCard("vader"));
            if (test == 5)
                scn.MoveCardsToLocation(scn.GetDSCard("holotheatre"), scn.GetDSCard("vader"));
            scn.SkipToPhase(Phase.DEPLOY);
            assertEquals(test == 3 || test == 5, scn.GetDSCard("objective").isFlipped());
        }
    }
}
