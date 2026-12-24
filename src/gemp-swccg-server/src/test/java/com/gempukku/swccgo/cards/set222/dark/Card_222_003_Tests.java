package com.gempukku.swccgo.cards.set222.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_222_003_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("perimeter", "3_56"); // Hoth: Defensive Perimeter (3rd Marker)
                    put("ridge", "3_62"); // Hoth: North Ridge (4th Marker)
                    put("trench", "3_63"); // Hoth: Snow Trench (2nd Marker)
                    put("luke", "1_19"); // Luke Skywalker (defense value 4)
                    put("speeder", "104_3"); // Rebel Snowspeeder (maneuver 3)
                    put("han", "1_11");
                    put("trooper", "1_28");
                    put("spy", "3_11"); // Jeroen Webb (spy)
                    put("sabotage", "2_56"); // Sabotage
                    put("generators", "3_61"); // Hoth: Main Power Generators (1st Marker)
                }},
                new HashMap<>() {{
                    put("cannon", "222_3");
                    put("walker", "104_5"); // Imperial Walker (AT-AT)
                    put("blizzard4", "13_56"); // Blizzard 4 (AT-AT, [Maintenance])
                    put("scout", "200_140"); // Blizzard Scout 1 (not an AT-AT)
                    put("target", "222_13"); // Target The Main Generator
                    put("plaincannon", "3_158"); // AT-AT Cannon
                    put("st1", "1_194");
                    put("st2", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void ATATCannonStatsAreCorrect() {
        /**
         * Title: AT-AT Cannon
         * Side: Dark
         * Type: Weapon
         * Subtype: VEHICLE
         * Uniqueness: UNRESTRICTED
         * Destiny: 3
         * Icons: Weapon, Hoth, Virtual Set 22
         * Keywords: At At Cannon
         * Set: Virtual Set 22
         * Lore: Laser cannons mounted on the head of an Imperial walker provide devastating, coordinated firepower. Effective against a wide variety of targets.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("cannon").getBlueprint();

        assertEquals("AT-AT Cannon", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.VEHICLE, card.getCardSubtype());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals("Laser cannons mounted on the head of an Imperial walker provide devastating, coordinated firepower. Effective against a wide variety of targets.", card.getLore());
        assertEquals(ExpansionSet.SET_22, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
            add(Icon.HOTH);
            add(Icon.VIRTUAL_SET_22);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.AT_AT_CANNON);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario OnHoth() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("perimeter"));
        scn.MoveLocationToTable(scn.GetLSCard("ridge"));
        scn.MoveLocationToTable(scn.GetLSCard("trench"));
        return scn;
    }

    @Test
    public void ATATCannonDeploysOnYourAtAtWithoutMaintenanceIcon() {
        var scn = OnHoth();
        scn.MoveCardsToLocation(scn.GetLSCard("ridge"), scn.GetDSCard("walker"), scn.GetDSCard("blizzard4"), scn.GetDSCard("scout"));
        scn.MoveCardsToDSHand(scn.GetDSCard("cannon"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("cannon"));
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetDSCard("walker")));
        assertTrue(scn.DSHasCardChoicesNotAvailable(scn.GetDSCard("blizzard4"), scn.GetDSCard("scout")));
        scn.DSChooseCard(scn.GetDSCard("walker"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("walker"), scn.GetDSCard("cannon")));
    }

    private VirtualTableScenario Battle(int force) {
        var scn = OnHoth();
        scn.MoveCardsToLocation(scn.GetLSCard("ridge"), scn.GetDSCard("walker"), scn.GetLSCard("luke"), scn.GetLSCard("speeder"));
        scn.MoveCardsToLocation(scn.GetLSCard("perimeter"), scn.GetLSCard("han"));
        scn.MoveCardsToLocation(scn.GetLSCard("trench"), scn.GetLSCard("trooper"));
        scn.AttachCardsTo(scn.GetDSCard("walker"), scn.GetDSCard("cannon"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(4);
        scn.DrainDSForcePileTo(force + 1); //1 Force to initiate the battle
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetLSCard("ridge"));
        scn.PassBattleStartResponses();
        assertEquals(force, scn.GetDSForcePileCount());
        return scn;
    }

    @Test
    public void ATATCannonTargetsCharacterOrVehicleAtSameOrAdjacentSiteUsingTwoForce() {
        //test1: same site; test2: adjacent site; test3: not two sites away; test4: 2 Force
        var scn = Battle(3);
        scn.DSUseCardAction(scn.GetDSCard("cannon"));
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetLSCard("luke"), scn.GetLSCard("speeder"))); //test1
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetLSCard("trooper"))); //test3
        scn.PrepareDSDestiny(1);
        scn.DSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        assertEquals(1, scn.GetDSForcePileCount()); //test4
        scn = Battle(2);
        assertTrue(scn.DSCardActionAvailable(scn.GetDSCard("cannon")));
        scn = Battle(1);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("cannon")));
    }

    private boolean Hits(String target, int destiny) {
        var scn = Battle(3);
        scn.DSUseCardAction(scn.GetDSCard("cannon"));
        scn.PrepareDSDestiny(destiny);
        scn.DSChooseCard(scn.GetLSCard(target));
        scn.PassAllResponses();
        return scn.GetLSCard(target).isHit();
    }

    @Test
    public void ATATCannonHitsCharacterIfDestinyPlusOneExceedsDefenseValue() {
        assertTrue(Hits("luke", 4));
        assertFalse(Hits("luke", 3));
    }

    @Test
    public void ATATCannonAddsOneMoreWhenTargetingVehicle() {
        assertTrue(Hits("speeder", 2));
        assertFalse(Hits("speeder", 1));
    }

    @Test
    public void ATATCannonIsImmuneToSabotage() {
        var scn = OnHoth();
        scn.MoveCardsToLocation(scn.GetLSCard("ridge"), scn.GetDSCard("walker"), scn.GetLSCard("spy"));
        scn.MakeCardGoUndercover(scn.GetLSCard("spy"));
        scn.AttachCardsTo(scn.GetDSCard("walker"), scn.GetDSCard("cannon"));
        scn.MoveCardsToLSHand(scn.GetLSCard("sabotage"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(scn.GetLSCard("sabotage"));
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetDSCard("walker")));
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetDSCard("cannon")));
    }

    private boolean GeneratorsBlownAway(String weapon, int destiny) {
        //controls the 2nd, 3rd and 4th markers: 6
        var scn = OnHoth();
        scn.MoveLocationToTable(scn.GetLSCard("generators"));
        scn.AttachCardsTo(scn.GetLSCard("trench"), scn.GetDSCard("target"));
        scn.MoveCardsToLocation(scn.GetLSCard("trench"), scn.GetDSCard("walker"));
        scn.MoveCardsToLocation(scn.GetLSCard("perimeter"), scn.GetDSCard("st1"));
        scn.MoveCardsToLocation(scn.GetLSCard("ridge"), scn.GetDSCard("st2"));
        scn.AttachCardsTo(scn.GetDSCard("walker"), scn.GetDSCard(weapon));
        scn.SkipToPhase(Phase.CONTROL);
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("target"), "blow away");
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(scn.GetDSCard("target"), "blow away");
        scn.DSChooseCard(scn.GetDSCard(weapon));
        for (int i = 0; i < 40 && !scn.AwaitingDSDeployPhaseActions(); i++) Step(scn);
        return scn.GetLSCard("generators").isBlownAway();
    }

    @Test
    public void ATATCannonAddsOneToTotalWhenFiredByTargetTheMainGenerator() {
        //more than 8 is needed: 2 + 6 + 1
        assertTrue(GeneratorsBlownAway("cannon", 2));
        assertFalse(GeneratorsBlownAway("cannon", 1));
        assertFalse(GeneratorsBlownAway("plaincannon", 2));
    }

    private void Step(VirtualTableScenario scn) {
        String decider = scn.GetDecidingPlayer();
        String prompt = scn.GetAwaitingDecision(decider).getText();
        boolean dark = decider.equals(VirtualTableScenario.DS);
        if (prompt.contains("battle destiny?")) scn.PlayerChooseYes(decider);
        else if (prompt.startsWith("Choose Activate action") && dark) scn.DSActivateMaxForceAndPass();
        else if (prompt.startsWith("Choose Activate action")) scn.LSActivateMaxForceAndPass();
        else if (prompt.contains("Required responses")) scn.PlayerDecided(decider, "0");
        else if (prompt.startsWith("Choose Force to lose or a card from battle") && dark) scn.DSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose or a card from battle")) scn.LSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose") && dark) scn.DSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose")) scn.LSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose a card from battle to forfeit") && !prompt.contains("if desired"))
            scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (prompt.startsWith("Choose card to p")) scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (scn.GetAwaitingDecisionParams(decider).containsKey("results")) scn.PlayerDecided(decider, "0");
        else scn.PlayerPass(decider);
    }

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }

    private void PassUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        for (int i = 0; i < 40 && !Offered(scn, player, card, text); i++) {
            Step(scn);
        }
        assertTrue(Offered(scn, player, card, text));
    }
}
