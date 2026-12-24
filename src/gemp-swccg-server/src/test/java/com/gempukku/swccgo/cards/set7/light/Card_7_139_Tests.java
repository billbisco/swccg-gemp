package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.CaptureCharacterOnTableEffect;
import com.gempukku.swccgo.logic.effects.LoseCardFromTableEffect;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/** Rescue The Princess / Sometimes I Amaze Even Myself */
public class Card_7_139_Tests {
    /** The Objective, and the cards that it deploys at the start of the game. */
    private static final StartingSetup OBJECTIVE = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("objective", "7_139"); // Rescue The Princess
                put("corridor", "7_118"); // Death Star: Detention Block Corridor
                put("leia", "1_17"); // Leia Organa
                put("bay", "1_124"); // Death Star: Docking Bay 327
                put("yavinBay", "1_136"); // Yavin 4: Docking Bay
                put("warRoom", "1_139"); // Yavin 4: Massassi War Room
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
            while (scn.LSDecisionAvailable("On which side"))
                scn.LSChoose("Left");
        }
    };

    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("momaw", "1_20"); // Momaw Nadon
                    put("luke", "1_19"); // Luke Skywalker
                    put("rescue", "2_52"); // I'm Here To Rescue You
                    put("plans", "1_46"); // Death Star Plans
                    put("revolution", "1_62"); // Revolution
                    put("eight", "6_1"); // 8D8
                    put("nabrun", "1_97"); // Nabrun Leids
                    put("controlRoom", "1_123"); // Death Star: Detention Block Control Room
                    put("droid", "1_24"); // R2-X2 (Artoo-Extoo)
                    put("alderaan", "1_121"); // Alderaan
                    put("farm", "7_120"); // Farm
                    put("operative", "7_1"); // Alderaan Operative
                    put("cantina", "1_128"); // Tatooine: Cantina
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                    put("praji", "1_167"); // Commander Praji
                    put("boba", "5_91"); // Boba Fett
                    put("sense", "1_267"); // Sense
                }},
                20, 20,
                OBJECTIVE, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void RescueThePrincessStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("objective").getBlueprint();

        assertEquals("Rescue The Princess", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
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

    /** Your spy at the Detention Block Corridor releases Leia with I'm Here To Rescue You on your turn, in the control phase. */
    private void Rescue(VirtualTableScenario scn) {
        scn.MoveCardsToLocation(scn.GetLSCard("corridor"), scn.GetLSCard("momaw"));
        scn.MoveCardsToLSHand(scn.GetLSCard("rescue"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.PrepareLSDestiny(7);
        scn.LSPlayCard(scn.GetLSCard("rescue"));
        scn.LSChooseCard(scn.GetLSCard("momaw"));
        scn.LSChooseCard(scn.GetLSCard("leia"));
        scn.PassAllResponses();
        if (scn.LSReleaseDecisionAvailable())
            scn.LSChooseRally();
        scn.PassAllResponses();
        assertFalse(scn.GetLSCard("leia").isCaptive());
    }

    /** Leia is rescued and moves from Yavin 4: Docking Bay to the War Room; ends in your move phase. */
    private VirtualTableScenario GetFlippedScenario() {
        var scn = GetScenario();
        scn.StartGame();
        Rescue(scn);
        scn.MoveCardsToLocation(scn.GetLSCard("yavinBay"), scn.GetLSCard("leia"));
        scn.EnsureLSForcePile(4);
        scn.SkipToPhase(Phase.MOVE);
        assertFalse(scn.GetLSCard("objective").isFlipped());
        scn.LSMoveCard(scn.GetLSCard("leia"), scn.GetLSCard("warRoom"));
        scn.PassAllResponses();
        assertTrue(scn.GetLSCard("objective").isFlipped());
        return scn;
    }

    @Test
    public void RescueThePrincessDeploysItsLocationsWithLeiaImprisonedInDetentionBlockCorridor() {
        var scn = GetScenario();
        scn.StartGame();
        var leia = scn.GetLSCard("leia");

        assertInZone(Zone.LOCATIONS, scn.GetLSCard("corridor"), scn.GetLSCard("bay"), scn.GetLSCard("yavinBay"), scn.GetLSCard("warRoom"));
        assertTrue(leia.isCaptive());
        assertTrue(leia.isImprisoned());
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("corridor"), leia));
        assertFalse(scn.GetLSCard("objective").isFlipped());
    }

    @Test
    public void RescueThePrincessFlipsWhenYouMoveLeiaToYavin4WarRoom() {
        var scn = GetFlippedScenario();
        assertAtLocation(scn.GetLSCard("warRoom"), scn.GetLSCard("leia"));
    }

    @Test
    public void RescueThePrincessRestrictsSpiesAndNamedCardsFromDeployingToDeathStar() {
        for (boolean flipped : new boolean[]{false, true}) {
            var scn = flipped ? GetFlippedScenario() : GetScenario();
            if (!flipped)
                scn.StartGame();
            scn.MoveLocationToTable(scn.GetLSCard("cantina"));
            scn.MoveCardsToLocation(scn.GetLSCard("cantina"), scn.GetLSCard("droid"));
            scn.MoveCardsToLSHand(scn.GetLSCard("momaw"), scn.GetLSCard("eight"), scn.GetLSCard("revolution"), scn.GetLSCard("plans"),
                    scn.GetLSCard("controlRoom"), scn.GetLSCard("luke"));
            scn.SkipToDSTurn();
            scn.SkipToLSTurn();
            scn.EnsureLSForcePile(12);
            scn.SkipToPhase(Phase.DEPLOY);

            assertEquals(flipped, scn.LSDeployAvailable(scn.GetLSCard("plans")));
            assertEquals(flipped, scn.LSDeployAvailable(scn.GetLSCard("controlRoom")));
            for (String name : new String[]{"momaw", "eight", "revolution", "luke"}) {
                scn.LSDeployCard(scn.GetLSCard(name));
                // Luke is neither a spy nor named
                assertEquals(flipped || name.equals("luke"), scn.LSHasCardChoiceAvailable(scn.GetLSCard("bay")));
                assertTrue(scn.LSHasCardChoiceAvailable(scn.GetLSCard("cantina")));
                scn.LSPass();
            }
        }
    }

    @Test
    public void RescueThePrincessStopsYouFromPlayingNabrunLeidsOnlyUntilItFlips() {
        for (boolean flipped : new boolean[]{false, true}) {
            var scn = flipped ? GetFlippedScenario() : GetScenario();
            if (!flipped)
                scn.StartGame();
            scn.MoveCardsToLocation(scn.GetLSCard("bay"), scn.GetLSCard("luke"));
            scn.MoveCardsToLSHand(scn.GetLSCard("nabrun"));
            scn.SkipToDSTurn();
            scn.SkipToLSTurn(Phase.DEPLOY);
            assertTrue(scn.AwaitingLSDeployPhaseActions());
            assertEquals(flipped, scn.LSCardPlayAvailable(scn.GetLSCard("nabrun")));
        }
    }

    @Test
    public void RescueThePrincessMakesCardsThatReleaseCaptivesImmuneToSense() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSCard("corridor"), scn.GetLSCard("momaw"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        scn.MoveCardsToLSHand(scn.GetLSCard("rescue"));
        scn.MoveCardsToDSHand(scn.GetDSCard("sense"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(scn.GetLSCard("rescue"));
        scn.LSChooseCard(scn.GetLSCard("momaw"));
        scn.LSChooseCard(scn.GetLSCard("leia"));
        scn.DSExpectDecision("Playing");
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("sense")));
    }

    @Test
    public void RescueThePrincessIsPlacedOutOfPlayIfLeiaIsLostAndYouMayNotDeployDeathStarPlans() {
        var scn = GetScenario();
        scn.StartGame();
        Rescue(scn);
        var leia = scn.GetLSCard("leia");
        scn.MoveCardsToLocation(scn.GetLSCard("bay"), leia, scn.GetDSCard("vader"));
        scn.MoveCardsToLSHand(scn.GetLSCard("plans"));
        scn.MoveLocationToTable(scn.GetLSCard("cantina"));
        scn.MoveCardsToLocation(scn.GetLSCard("cantina"), scn.GetLSCard("droid"));
        scn.EnsureLSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSInitiateBattle(scn.GetLSCard("bay"));
        scn.SkipToDamageSegment(false);
        scn.PassDamageSegmentActions();
        scn.LSPayBattleDamageFromCardInPlay(leia);
        scn.PassAllResponses();

        assertInZone(Zone.OUT_OF_PLAY, scn.GetLSCard("objective"));
        scn.SkipToDSTurn();
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSDeployAvailable(scn.GetLSCard("plans")));
    }

    @Test
    public void SometimesIAmazeEvenMyselfMakesOpponentUseOneForceToInitiateForceDrain() {
        var scn = GetFlippedScenario();
        var site = scn.GetDSStartingLocation();
        var bay = scn.GetLSCard("bay");
        scn.MoveCardsToLocation(site, scn.GetDSFiller(1));
        scn.MoveCardsToLocation(bay, scn.GetDSFiller(2));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DrainDSForcePileTo(1);
        scn.DSForceDrainAt(site);
        scn.PassAllResponses();
        assertEquals(0, scn.GetDSForcePileCount());
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();

        // no Force left for the second one
        scn.LSPass();
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSForceDrainAvailable(bay));
    }

    private float GetImmunity(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }

    /** A battle at the War Room on Dark's turn; Light draws 3 with Leia, Dark draws 0. */
    private VirtualTableScenario GetBattleScenario(boolean leiaInBattle) {
        var scn = GetFlippedScenario();
        var site = leiaInBattle ? scn.GetLSCard("warRoom") : scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("vader"), scn.GetDSCard("praji"), scn.GetDSCard("boba"), scn.GetDSFiller(1));
        scn.SkipToDSTurn(Phase.BATTLE);
        assertEquals(5, GetImmunity(scn, scn.GetDSCard("vader")), scn.epsilon);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void SometimesIAmazeEvenMyselfAddsBattleDestinyOnlyWithLeiaInBattle() {
        assertEquals(2, GetBattleScenario(true).GetLSBattleDestinyCount());
        assertEquals(1, GetBattleScenario(false).GetLSBattleDestinyCount());
    }

    @Test
    public void SometimesIAmazeEvenMyselfCancelsImmunityOfImperialsAndDarkJediDuringBattle() {
        var scn = GetBattleScenario(false);
        assertEquals(0, GetImmunity(scn, scn.GetDSCard("vader")), scn.epsilon);
        // an alien keeps his
        assertEquals(3, GetImmunity(scn, scn.GetDSCard("boba")), scn.epsilon);
    }

    @Test
    public void SometimesIAmazeEvenMyselfAddsTwoToAttritionAndPlacesOpponentsUniqueCardsLostInBattleOutOfPlay() {
        var scn = GetBattleScenario(false);
        var praji = scn.GetDSCard("praji");
        var trooper = scn.GetDSFiller(1);
        var luke = scn.GetLSCard("luke");
        scn.PrepareLSDestiny(6);
        scn.PrepareDSDestiny(0);
        scn.SkipToDamageSegment(true);
        assertEquals(6 + 2, scn.GetUnpaidDSAttrition());
        scn.PassDamageSegmentActions();
        scn.DSChooseCard(praji);
        scn.PassAllResponses();
        scn.LSChooseCard(luke);
        scn.PassAllResponses();
        scn.DSChooseCard(trooper);
        scn.PassAllResponses();

        assertInZone(Zone.OUT_OF_PLAY, praji);
        assertInZone(Zone.LOST_PILE, trooper);
        assertInZone(Zone.LOST_PILE, luke);
    }

    /** Something captures Leia, or makes her lost, during Dark's control phase. */
    private VirtualTableScenario GetLeiaLeavesScenario(boolean captured) {
        var scn = GetFlippedScenario();
        var leia = scn.GetLSCard("leia");
        var vader = scn.GetDSCard("vader");
        scn.MoveCardsToLocation(scn.GetLSCard("warRoom"), vader);
        scn.SkipToDSTurn(Phase.CONTROL);
        var action = new TopLevelGameTextAction(vader, scn.DS, vader.getCardId());
        action.appendEffect(captured ? new CaptureCharacterOnTableEffect(action, leia) : new LoseCardFromTableEffect(action, leia));
        scn.carryOutEffectInPhaseActionByPlayer(scn.DS, action);
        scn.PassAllResponses();
        if (captured) {
            scn.DSChooseSeizeCaptive();
            if (TK(228, scn.DSDecisionAvailable("Choose")))
                scn.DSChooseCard(vader);
            scn.PassAllResponses();
            assertTrue(leia.isCaptive());
        }
        return scn;
    }

    @Test
    public void SometimesIAmazeEvenMyselfFlipsBackWhenLeiaIsCaptured() {
        var objective = GetLeiaLeavesScenario(true).GetLSCard("objective");
        assertInZone(Zone.SIDE_OF_TABLE, objective);
        assertFalse(objective.isFlipped());
    }

    @Test
    public void SometimesIAmazeEvenMyselfIsPlacedOutOfPlayWhenLeiaIsLost() {
        assertInZone(Zone.OUT_OF_PLAY, GetLeiaLeavesScenario(false).GetLSCard("objective"));
    }

    @Test
    public void SometimesIAmazeEvenMyselfDoesNotAddBattleDestinyForOperativeAtSubjugatedPlanet() {
        var scn = GetFlippedScenario();
        var farm = scn.GetLSCard("farm");
        scn.MoveLocationToTable(scn.GetLSCard("alderaan"));
        scn.MoveLocationToTable(farm, scn.gameState().getLocationPlacement(scn.game(), farm, "Alderaan", null).getFirst());
        scn.gameState().setSubjugatedPlanet("Alderaan");
        scn.MoveCardsToLocation(farm, scn.GetLSCard("operative"), scn.GetLSCard("luke"), scn.GetDSFiller(1));
        scn.SkipToDSTurn();
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(farm);
        scn.PassAllResponses();
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("objective")));
    }

    private static boolean TK(int n, boolean b) { System.out.println("\nTK 7_139 " + n + " " + b); return b; }
}
