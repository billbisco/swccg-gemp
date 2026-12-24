package com.gempukku.swccgo.cards.set224.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.function.BooleanSupplier;

import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_224_023_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rogue2", "224_23");
                    put("zev", "3_27"); // Zev Senesca
                    put("luke", "1_19");
                    put("dash", "10_6"); // Dash Rendar
                    put("trench", "3_63"); // Hoth: Snow Trench (2nd Marker)
                    put("ridge", "3_62"); // Hoth: North Ridge (4th Marker)
                    put("eisley", "1_133"); // Tatooine: Mos Eisley
                    put("camp", "1_131"); // Tatooine: Jawa Camp
                    put("cannon", "3_74");
                    put("trooper", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("storm", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void ZevInRogueTwoStatsAreCorrect() {
        /**
         * Title: Zev In Rogue 2
         * Side: Light
         * Type: Vehicle
         * Destiny: 2
         * Deploy: 6
         * Power: 6
         * Maneuver: 6
         * Landspeed: 4
         * Forfeit: 6
         * Uniqueness: UNIQUE
         * Icons: Vehicle, Pilot, Hoth, Virtual Set 24
         * Keywords: Enclosed, Snowspeeder, Rogue Squadron
         * Set: Virtual Set 24
         * Lore: Enclosed. First snowspeeder to be successfully adapted to Hoth's environment. Piloted by Zev Senesca. Led team in search of Captain Solo and Commander Skywalker.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("rogue2").getBlueprint();

        assertEquals("Zev In Rogue 2", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(6, card.getDeployCost(), scn.epsilon);
        assertEquals(6, card.getPower(), scn.epsilon);
        assertEquals(6, card.getManeuver(), scn.epsilon);
        assertEquals(4, card.getLandspeed(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.COMBAT, card.getCardSubtype());
        assertEquals("Enclosed. First snowspeeder to be successfully adapted to Hoth's environment. Piloted by Zev Senesca. Led team in search of Captain Solo and Commander Skywalker.", card.getLore());
        scn.BlueprintModelTypeCheck(card, new ArrayList<>(List.of(ModelType.T_47)));
        assertEquals(ExpansionSet.SET_24, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>(List.of(CardType.VEHICLE)));
        scn.BlueprintIconCheck(card, new ArrayList<>(List.of(Icon.VEHICLE, Icon.PILOT, Icon.HOTH, Icon.VIRTUAL_SET_24)));
        scn.BlueprintKeywordCheck(card, new ArrayList<>(List.of(Keyword.ENCLOSED, Keyword.SNOWSPEEDER, Keyword.ROGUE_SQUADRON)));
    }

    private int ForceUsedToDeployTo(String site) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard(site));
        scn.MoveCardsToLSHand(scn.GetLSCard("rogue2"));
        LSReady(scn, 10);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard("rogue2"));
        StepUntil(scn, () -> mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(site)));
        scn.LSChooseCard(scn.GetLSCard(site));
        StepUntil(scn, () -> scn.GetLSCard("rogue2").getZone() == Zone.AT_LOCATION);
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void ZevInRogueTwoDeploysMinusTwoToHoth() {
        assertEquals(6 - 2, ForceUsedToDeployTo("trench"));
        assertEquals(6, ForceUsedToDeployTo("eisley"));
    }

    private VirtualTableScenario AtMosEisley() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("eisley"));
        scn.MoveCardsToLocation(scn.GetLSCard("eisley"), scn.GetLSCard("rogue2"));
        return scn;
    }

    @Test
    public void ZevInRogueTwoMayAddOnePilot() {
        //test1: one more pilot; test2: not a second one
        var scn = AtMosEisley();
        scn.MoveCardsToLSHand(scn.GetLSCard("luke"), scn.GetLSCard("dash"));
        LSReady(scn, 10);
        scn.LSDeployCard(scn.GetLSCard("luke"));
        StepUntil(scn, () -> mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("eisley")));
        assertTrue(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("rogue2")));
        scn.LSChooseCard(scn.GetLSCard("rogue2"));
        StepUntil(scn, () -> scn.IsAboardAsPilot(scn.GetLSCard("rogue2"), scn.GetLSCard("luke"))); //test1
        StepUntil(scn, scn::AwaitingLSDeployPhaseActions);
        scn.LSDeployCard(scn.GetLSCard("dash"));
        StepUntil(scn, () -> mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("eisley")));
        assertFalse(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("rogue2"))); //test2
    }

    @Test
    public void ZevInRogueTwoHasZevAsPermanentPilotOfAbilityTwo() {
        //test1: ability 2; test2: no other Zev may be deployed
        var scn = AtMosEisley();
        assertEquals(2, scn.GetLSAbilityAtLocation(scn.GetLSCard("eisley"))); //test1
        assertEquals(6, scn.GetPower(scn.GetLSCard("rogue2")));
        scn.MoveCardsToLSHand(scn.GetLSCard("zev"), scn.GetLSCard("luke"));
        LSReady(scn, 10);
        assertTrue(scn.LSCardPlayAvailable(scn.GetLSCard("luke")));
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("zev"))); //test2
    }

    @Test
    public void ZevInRogueTwoDrawsOneBattleDestinyIfUnableToOtherwise() {
        var scn = AtMosEisley();
        scn.MoveCardsToLocation(scn.GetLSCard("eisley"), scn.GetDSCard("storm"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetLSCard("eisley"));
        assertEquals(1, scn.GetLSBattleDestinyCount());
        var able = AtMosEisley();
        able.MoveCardsToLocation(able.GetLSCard("eisley"), able.GetDSCard("storm"), able.GetLSCard("luke"));
        able.SkipToPhase(Phase.BATTLE);
        able.DSInitiateBattle(able.GetLSCard("eisley"));
        assertEquals(1, able.GetLSBattleDestinyCount());
    }

    private boolean ReactsTo(String from, String to) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard(from));
        scn.MoveLocationToTable(scn.GetLSCard(to));
        assertTrue(scn.IsAdjacentTo(scn.GetLSCard(from), scn.GetLSCard(to)));
        scn.MoveCardsToLocation(scn.GetLSCard(from), scn.GetLSCard("rogue2"));
        scn.MoveCardsToLocation(scn.GetLSCard(to), scn.GetLSCard("trooper"), scn.GetDSCard("storm"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.LSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetLSCard(to));
        return OfferedUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("rogue2"), "react", scn::IsReachedPowerSegment);
    }

    @Test
    public void ZevInRogueTwoMovesAsReactOnlyToHothSites() {
        assertTrue(ReactsTo("trench", "ridge"));
        assertFalse(ReactsTo("eisley", "camp"));
    }

    @Test
    public void ZevInRogueTwoLetsVehicleWeaponsDeployFreeAboard() {
        var scn = AtMosEisley();
        scn.MoveCardsToLSHand(scn.GetLSCard("cannon"));
        LSReady(scn, 4);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard("cannon"));
        if (mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("rogue2"))) scn.LSChooseCard(scn.GetLSCard("rogue2"));
        StepUntil(scn, () -> scn.IsAttachedTo(scn.GetLSCard("rogue2"), scn.GetLSCard("cannon")));
        assertEquals(force, scn.GetLSForcePileCount());
    }

    private boolean OfferedUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text, BooleanSupplier end) {
        for (int i = 0; i < 100 && !end.getAsBoolean(); i++) {
            if (Offered(scn, player, card, text)) return true;
            Step(scn);
        }
        assertTrue(end.getAsBoolean());
        return false;
    }

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }

    private void LSReady(VirtualTableScenario scn, int force) {
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(force);
        scn.SkipToPhase(Phase.DEPLOY);
    }

    private void StepUntil(VirtualTableScenario scn, BooleanSupplier reached) {
        for (int i = 0; i < 300 && !reached.getAsBoolean(); i++) Step(scn);
        assertTrue(reached.getAsBoolean());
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
        else if (prompt.startsWith("Choose card to put on Lost Pile")) scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (scn.GetAwaitingDecisionParams(decider).containsKey("results")) scn.PlayerDecided(decider, "0");
        else if (scn.GetAwaitingDecisionParams(decider).containsKey("cardId") && scn.GetAwaitingDecisionParams(decider).containsKey("min")
                && !scn.GetADParam(decider, "min")[0].equals("0")) {
            var selectable = scn.GetAwaitingDecisionParams(decider).get("selectable");
            int first = selectable == null ? 0 : List.of(selectable).indexOf("true");
            scn.PlayerDecided(decider, scn.GetADParam(decider, "cardId")[first]);
        } else scn.PlayerPass(decider);
    }
}
