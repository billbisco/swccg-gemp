package com.gempukku.swccgo.cards.set222.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_222_027_Tests {
    private static final StartingSetup LS_START = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("objective", "222_27");
                put("hoth", "3_55"); // Hoth
                put("generators", "3_61"); // Hoth: Main Power Generators (1st Marker)
                put("ridge", "3_62"); // Hoth: North Ridge (4th Marker), which has to be on table first
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
            scn.LSChoose("Left");
        }
    };

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("command", "3_57"); // Hoth: Echo Command Center (War Room)
                    put("corridor", "3_58"); // Hoth: Echo Corridor
                    put("perimeter", "3_56"); // Hoth: Defensive Perimeter (3rd Marker)
                    put("trench", "3_63"); // Hoth: Snow Trench (2nd Marker)
                    put("yavin4", "1_135"); // Yavin 4
                    put("storm", "3_37"); // Ice Storm
                    put("organa", "7_35"); // Princess Organa
                    put("leia", "1_17"); // Leia Organa
                    put("obiwan", "1_21"); // Obi-Wan Kenobi
                    put("luke", "1_19"); // Luke Skywalker
                    put("rieekan", "3_10"); // General Carlist Rieekan
                    put("hobbie", "3_5"); // Derek 'Hobbie' Klivian (a pilot)
                    put("order", "9_1"); // Capital Support
                    put("sentry", "7_64"); // Hoth Sentry
                    put("garrison", "111_3"); // Echo Base Garrison
                    put("trooper1", "1_28");
                    put("trooper2", "1_28");
                    put("trooper3", "1_28");
                    put("speeder", "201_20"); // Dash In Rogue 12
                    put("cannon", "3_74"); // Dual Laser Cannon
                    put("xwing", "1_146"); // X-wing
                    put("pad", "1_74");
                    put("lost", "1_30");
                }},
                new HashMap<>() {{
                    put("alter", "1_234");
                    put("vader", "1_168");
                    put("st1", "1_194");
                    put("st2", "1_194");
                    put("motti", "1_164");
                    put("needa", "4_93");
                    put("sunsdown", "1_230");
                }},
                30, 30, LS_START, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private void Flip(VirtualTableScenario scn) {
        scn.MoveCardsToLocation(scn.GetLSCard("ridge"), scn.GetDSCard("st1"));
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.GetLSCard("objective").isFlipped());
    }

    private boolean LSMayDeploy(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card));
    }

    private boolean GameTextCanceled(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().isGameTextCanceled(scn.gameState(), card);
    }

    @Test
    public void TheEmpireKnowsWereHereStatsAreCorrect() {
        /**
         * Title: The Empire Knows We're Here / Prepare For Ground Assault
         * Side: Light
         * Type: Objective
         * Destiny: 0 / 7
         * Icons: Hoth, Virtual Set 22
         * Set: Virtual Set 22
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("objective").getBlueprint();
        assertEquals("The Empire Knows We're Here", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.SET_22, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.OBJECTIVE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.OBJECTIVE);
            add(Icon.HOTH);
            add(Icon.VIRTUAL_SET_22);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void TheEmpireKnowsWereHereDeploysHothSystemAndFirstMarker() {
        var scn = Start();
        assertInZone(Zone.LOCATIONS, scn.GetLSCard("hoth"), scn.GetLSCard("generators"));
        assertFalse(scn.GetLSCard("objective").isFlipped());
    }

    @Test
    public void TheEmpireKnowsWereHereLimitsHothEnergyShieldToFirstMarker() {
        //test1: 2nd and 3rd markers are not shielded, so opponent may deploy there
        //test2: 1st marker is still shielded
        var scn = Start();
        var st = scn.GetDSCard("st1");
        scn.MoveCardsToDSHand(st);
        scn.MoveLocationToTable(scn.GetLSCard("trench"));
        scn.MoveLocationToTable(scn.GetLSCard("perimeter"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(st);
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetLSCard("trench"), scn.GetLSCard("perimeter"))); //test1
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetLSCard("generators"))); //test2
    }

    @Test
    public void TheEmpireKnowsWereHereLimitsWhatYouMayDeployButNotOpponent() {
        //test1: Ice Storm, [Special Edition] Leia, systems and characters of ability > 4 may not deploy
        //test2: another Leia, ability 4, sites and starships may deploy
        //test3: opponent's ability 6 character is not limited
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("perimeter"));
        scn.MoveCardsToLocation(scn.GetLSCard("perimeter"), scn.GetLSCard("trooper1"));
        scn.MoveCardsToDSHand(scn.GetDSCard("vader"));
        scn.DSActivateForceCheat(10);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.DSDeployAvailable(scn.GetDSCard("vader"))); //test3
        scn.MoveCardsToLSHand(scn.GetLSCard("storm"), scn.GetLSCard("organa"), scn.GetLSCard("yavin4"), scn.GetLSCard("obiwan"),
                scn.GetLSCard("leia"), scn.GetLSCard("luke"), scn.GetLSCard("corridor"), scn.GetLSCard("xwing"));
        scn.SkipToLSTurn();
        scn.LSActivateForceCheat(10);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("storm"))); //test1
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("organa")));
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("yavin4")));
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("obiwan")));
        assertTrue(scn.LSDeployAvailable(scn.GetLSCard("leia"))); //test2
        assertTrue(scn.LSDeployAvailable(scn.GetLSCard("luke")));
        assertTrue(scn.LSDeployAvailable(scn.GetLSCard("corridor")));
        assertTrue(scn.LSDeployAvailable(scn.GetLSCard("xwing")));
    }

    @Test
    public void TheEmpireKnowsWereHereMakesEchoBaseGarrisonImmuneToAlter() {
        var scn = Start();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("garrison"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        scn.MoveCardsToDSHand(scn.GetDSCard("alter"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("alter")));
        scn.AttachCardsTo(scn.GetLSCard("generators"), scn.GetLSCard("sentry"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPlayCard(scn.GetDSCard("alter"));
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetLSCard("garrison")));
    }

    @Test
    public void TheEmpireKnowsWereHereDeploysCommandCenterOrMarkerSiteOncePerTurn() {
        //test1: only in your deploy phase
        //test2: Echo Command Center and marker sites are selectable, other Hoth sites are not
        //test3: only once per turn
        var scn = Start();
        var objective = scn.GetLSCard("objective");
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(objective, "Deploy a location")); //test1
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("command"), scn.GetLSCard("trench"), scn.GetLSCard("perimeter"),
                scn.GetLSCard("corridor"), scn.GetLSCard("yavin4"));
        scn.LSUseCardAction(objective, "Deploy a location");
        assertTrue(LSMayDeploy(scn, "command")); //test2
        assertTrue(LSMayDeploy(scn, "trench"));
        assertTrue(LSMayDeploy(scn, "perimeter"));
        assertFalse(LSMayDeploy(scn, "corridor"));
        assertFalse(LSMayDeploy(scn, "yavin4"));
        scn.LSChooseCard(scn.GetLSCard("trench"));
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, scn.GetLSCard("trench"));
        scn.DSPass();
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSCardActionAvailable(objective, "Deploy a location")); //test3
    }

    @Test
    public void TheEmpireKnowsWereHereAddsOneToYourForceDrainsAtHothSystemOnly() {
        //test1: +1 at Hoth system
        //test2: no bonus at another Hoth location
        var scn = Start();
                scn.MoveLocationToTable(scn.GetLSCard("trench"));
        scn.MoveCardsToLocation(scn.GetLSCard("hoth"), scn.GetLSCard("xwing"));
        scn.BoardAsPilot(scn.GetLSCard("xwing"), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(scn.GetLSCard("trench"), scn.GetLSCard("trooper1"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertEquals(2, LSDrain(scn, scn.GetLSCard("hoth"))); //test1
        scn.DSPass();
        assertEquals(1, LSDrain(scn, scn.GetLSCard("trench"))); //test2
    }

    @Test
    public void TheEmpireKnowsWereHereRetrievesWhileOccupyingTwoBattlegroundMarkerSites() {
        //test1: one battleground marker site and the 1st marker (no Dark icons) are not enough
        //test2: two battleground marker sites retrieve 1 Force
        //test3: only once during the phase
        var scn = Start();
        var objective = scn.GetLSCard("objective");
        scn.MoveLocationToTable(scn.GetLSCard("trench"));
        scn.MoveLocationToTable(scn.GetLSCard("perimeter"));
        scn.MoveCardsToLocation(scn.GetLSCard("trench"), scn.GetLSCard("trooper1"));
        scn.MoveCardsToLocation(scn.GetLSCard("generators"), scn.GetLSCard("trooper2"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("lost"), scn.GetLSCard("pad"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(objective, "Retrieve")); //test1
        scn.MoveCardsToLocation(scn.GetLSCard("perimeter"), scn.GetLSCard("trooper3"));
        scn.LSPass();
        scn.DSPass();
        scn.SkipToLSTurn(Phase.CONTROL);
        int lost = scn.GetLSLostPileCount();
        scn.LSUseCardAction(objective, "Retrieve"); //test2
        scn.PassAllResponses();
        assertEquals(lost - 1, scn.GetLSLostPileCount());
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(objective, "Retrieve")); //test3
        scn.SkipToPhase(Phase.DEPLOY);
        assertEquals(lost - 1, scn.GetLSLostPileCount());
    }

    @Test
    public void TheEmpireKnowsWereHereFlipsOnlyWhenOpponentOccupiesYourHothLocation() {
        //test1: opponent at an opponent's site: no flip; you at your own Hoth site: no flip
        //test2: opponent at your Hoth site: flips
        //test3: flips back as soon as opponent is gone
        var scn = Start();
        var objective = scn.GetLSCard("objective");
        scn.MoveLocationToTable(scn.GetLSCard("corridor"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("st1"));
        scn.MoveCardsToLocation(scn.GetLSCard("corridor"), scn.GetLSCard("trooper1"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(objective.isFlipped()); //test1
        scn.MoveCardsToLocation(scn.GetLSCard("corridor"), scn.GetDSCard("st2"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(objective.isFlipped()); //test2
        scn.MoveCardsToDSHand(scn.GetDSCard("st2"));
        scn.SkipToPhase(Phase.MOVE);
        assertFalse(objective.isFlipped()); //test3
    }

    @Test
    public void PrepareForGroundAssaultEndsFrontSideDrainBonusAndKeepsRemainderOfGameText() {
        //test1: no Force drain +1 at Hoth system
        //test2: ability > 4 still may not deploy
        //test3: still deploys a marker site from Reserve Deck
        var scn = Start();
        var objective = scn.GetLSCard("objective");
        Flip(scn);
        scn.MoveCardsToLocation(scn.GetLSCard("hoth"), scn.GetLSCard("xwing"));
        scn.BoardAsPilot(scn.GetLSCard("xwing"), scn.GetLSCard("hobbie"));
        scn.MoveCardsToLSHand(scn.GetLSCard("obiwan"), scn.GetLSCard("luke"));
        scn.SkipToLSTurn();
        scn.LSActivateForceCheat(10);
        scn.SkipToPhase(Phase.CONTROL);
        assertEquals(1, LSDrain(scn, scn.GetLSCard("hoth"))); //test1
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.LSDeployAvailable(scn.GetLSCard("luke")));
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("obiwan"))); //test2
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("command"), scn.GetLSCard("trench"), scn.GetLSCard("perimeter"),
                scn.GetLSCard("corridor"), scn.GetLSCard("yavin4"));
        scn.LSUseCardAction(objective, "Deploy a location");
        assertTrue(LSMayDeploy(scn, "command")); //test3
        assertTrue(LSMayDeploy(scn, "perimeter"));
    }

    @Test
    public void PrepareForGroundAssaultCancelsGameTextOfYourOtherUniqueCharacters() {
        //test1: your unique character that is no gunner, pilot or trooper loses its game text
        //test2: your unique pilot, your non-unique trooper and opponent's unique character keep theirs
        //test3: your Admiral's Order loses its game text
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetLSCard("generators"), scn.GetLSCard("rieekan"), scn.GetLSCard("hobbie"), scn.GetLSCard("trooper1"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("order"));
        assertFalse(GameTextCanceled(scn, scn.GetLSCard("rieekan")));
        Flip(scn);
        assertTrue(GameTextCanceled(scn, scn.GetLSCard("rieekan"))); //test1
        assertFalse(GameTextCanceled(scn, scn.GetLSCard("hobbie"))); //test2
        assertFalse(GameTextCanceled(scn, scn.GetLSCard("trooper1")));
        assertFalse(GameTextCanceled(scn, scn.GetDSCard("vader")));
        assertTrue(GameTextCanceled(scn, scn.GetLSCard("order"))); //test3
    }

    @Test
    public void PrepareForGroundAssaultCancelsHothSentryAndSunsdown() {
        var scn = Start();
        scn.AttachCardsTo(scn.GetLSCard("generators"), scn.GetLSCard("sentry"));
        scn.AttachCardsTo(scn.GetLSCard("hoth"), scn.GetDSCard("sunsdown"));
        scn.SkipToPhase(Phase.CONTROL);
        assertInZone(Zone.ATTACHED, scn.GetLSCard("sentry"), scn.GetDSCard("sunsdown"));
        scn.MoveLocationToTable(scn.GetLSCard("corridor"));
        scn.MoveCardsToLocation(scn.GetLSCard("corridor"), scn.GetDSCard("st1"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.GetLSCard("objective").isFlipped());
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("sentry"), scn.GetDSCard("sunsdown"));
    }

    private int AttritionSatisfiedByForfeitingHitStormtrooper(boolean flipped) {
        var scn = Start();
        if (flipped) Flip(scn);
        scn.MoveLocationToTable(scn.GetLSCard("trench"));
        var site = flipped ? scn.GetLSCard("trench") : scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("speeder"), scn.GetDSCard("vader"), scn.GetDSCard("motti"), scn.GetDSCard("needa"), scn.GetDSCard("st2"));
        scn.AttachCardsTo(scn.GetLSCard("speeder"), scn.GetLSCard("cannon"));
        scn.BoardAsPilot(scn.GetLSCard("speeder"), scn.GetLSCard("luke"));
        scn.SkipToLSTurn();
        scn.LSActivateForceCheat(5);
        scn.SkipToPhase(Phase.BATTLE);
        assertEquals(flipped, scn.GetLSCard("objective").isFlipped());
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareLSDestiny(7);
        scn.LSUseCardAction(scn.GetLSCard("cannon"));
        scn.LSChooseCard(scn.GetDSCard("st2"));
        scn.PassAllResponses();
        assertTrue(scn.GetDSCard("st2").isHit());
        scn.PassWeaponsSegmentActions();
        scn.PrepareLSDestiny(6);
        scn.SkipToDamageSegment(true);
        for (int i = 0; i < 20 && !scn.AwaitingDSAttritionPayment(); i++) Step(scn);
        int before = scn.GetUnpaidDSAttrition();
        scn.DSPayAttritionFromCardInPlay(scn.GetDSCard("st2"));
        scn.PassAllResponses();
        return before - scn.GetUnpaidDSAttrition();
    }

    @Test
    public void PrepareForGroundAssaultCardsHitByYourVehicleWeaponMayNotSatisfyAttrition() {
        assertEquals(0, AttritionSatisfiedByForfeitingHitStormtrooper(true));
        assertEquals(2, AttritionSatisfiedByForfeitingHitStormtrooper(false));
    }

    @Test
    public void PrepareForGroundAssaultPeeksAtUsedPileAfterYouInitiateBattle() {
        //test1: X = 2 Hoth battlegrounds you occupy (the 1st marker is no battleground), so only the top 2 cards may be chosen
        //test2: the chosen card goes to hand and the others stay in Used Pile
        var scn = Start();
        Flip(scn);
        scn.MoveLocationToTable(scn.GetLSCard("trench"));
        scn.MoveLocationToTable(scn.GetLSCard("perimeter"));
        scn.MoveCardsToLocation(scn.GetLSCard("trench"), scn.GetLSCard("speeder"), scn.GetDSCard("st2"));
        scn.MoveCardsToLocation(scn.GetLSCard("perimeter"), scn.GetLSCard("trooper1"));
        scn.MoveCardsToLocation(scn.GetLSCard("generators"), scn.GetLSCard("trooper2"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(scn.GetLSCard("trench"));
        scn.PassResponses("Force - Optional");
        scn.MoveCardsToTopOfLSUsedPile(scn.GetLSCard("storm"), scn.GetLSCard("leia"), scn.GetLSCard("lost"));
        scn.LSUseCardAction(scn.GetLSCard("objective"), "Peek at top 2 cards");
        scn.PassAllResponses();
        assertEquals(2, scn.LSGetCardChoiceCount()); //test1
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetLSCard("lost"), scn.GetLSCard("leia")));
        scn.LSChooseCard(scn.GetLSCard("leia"));
        assertInHand(scn.GetLSCard("leia")); //test2
        assertInZone(Zone.USED_PILE, scn.GetLSCard("storm"), scn.GetLSCard("lost"));
        assertFalse(Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("objective"), "Peek"));
    }

    private int LSDrain(VirtualTableScenario scn, PhysicalCardImpl location) {
        scn.LSForceDrainAt(location);
        scn.PassResponses("FORCE_DRAIN_INITIATED");
        int amount = scn.GetForceDrainTotal();
        scn.PassAllResponses();
        while (scn.AwaitingDSForceLossPayment()) {
            scn.DSPayForceLossFromReserveDeck();
            scn.PassAllResponses();
        }
        return amount;
    }

    private void Step(VirtualTableScenario scn) {
        String decider = scn.GetDecidingPlayer();
        String prompt = scn.GetAwaitingDecision(decider).getText();
        boolean dark = decider.equals(VirtualTableScenario.DS);
        if (prompt.contains("battle destiny?")) scn.PlayerChooseYes(decider);
        else if (prompt.contains("Required responses")) scn.PlayerDecided(decider, "0");
        else if (prompt.startsWith("Choose Force to lose or a card from battle") && dark) scn.DSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose or a card from battle")) scn.LSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose") && dark) scn.DSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose")) scn.LSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose a card from battle to forfeit") && !prompt.contains("if desired"))
            scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else scn.PlayerPass(decider);
    }

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }
}
