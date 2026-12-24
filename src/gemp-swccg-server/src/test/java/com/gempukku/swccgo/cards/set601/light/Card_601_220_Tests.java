package com.gempukku.swccgo.cards.set601.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_601_220_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "601_220");
                    put("rogue1", "3_66"); // Rogue 1 (maneuver 4, power 3)
                    put("snowspeeder", "104_3"); // Rebel Snowspeeder (another T-47)
                    put("cannon", "1104_5"); // Dual Laser Cannon ("T-47" in game text)
                    put("landspeeder", "1_149"); // Luke's X-34 Landspeeder
                    put("stew", "1_72"); // Beru Stew
                    put("wedge", "15_16");
                }},
                new HashMap<>() {{
                    put("storm", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void CommanderLukeSkywalkerStatsAreCorrect() {
        /**
         * Title: Commander Luke Skywalker
         * Side: Light
         * Type: Rebel
         * Uniqueness: UNIQUE
         * Destiny: 1
         * Deploy: 4
         * Power: 4
         * Ability: 4
         * Forfeit: 7
         * Icons: Rebel, Hoth, Pilot, Warrior, Legacy Block 2
         * Keywords: Commander, Leader, Rogue Squadron
         * Persona: Luke
         * Set: Virtual Block 2
         * Lore: Hero of Yavin. Promoted to Commander in his third year of military training with the Alliance. Squadron flight leader at Echo Base during the Battle of Hoth.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("luke").getBlueprint();

        assertEquals("Commander Luke Skywalker", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(4, card.getAbility(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        assertEquals("Hero of Yavin. Promoted to Commander in his third year of military training with the Alliance. Squadron flight leader at Echo Base during the Battle of Hoth.", card.getLore());
        assertTrue(card.hasPersona(Persona.LUKE));
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.HOTH);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.LEGACY_BLOCK_2);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.COMMANDER);
            add(Keyword.LEADER);
            add(Keyword.ROGUE_SQUADRON);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario Piloting(String vehicle) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard(vehicle));
        scn.BoardAsPilot(scn.GetLSCard(vehicle), scn.GetLSCard("luke"));
        return scn;
    }

    private int PowerWithLuke(String vehicle) {
        var scn = Piloting(vehicle);
        return scn.GetPower(scn.GetLSCard(vehicle));
    }

    @Test
    public void CommanderLukeSkywalkerAddsThreeToPowerOfAnythingHePilots() {
        assertEquals(3 + 3, PowerWithLuke("rogue1"));
        assertEquals(2 + 3, PowerWithLuke("snowspeeder"));
    }

    @Test
    public void CommanderLukeSkywalkerAddsTwoToManeuverOfRogueOneWhilePilotingIt() {
        var scn = Piloting("rogue1");
        assertEquals(4 + 2, scn.GetManeuver(scn.GetLSCard("rogue1")));
        scn = Piloting("snowspeeder");
        assertEquals(scn.GetLSCard("snowspeeder").getBlueprint().getManeuver(), scn.GetManeuver(scn.GetLSCard("snowspeeder")), scn.epsilon);
    }

    private int BattleDestinies(String vehicle) {
        var scn = vehicle == null ? Start() : Piloting(vehicle);
        if (vehicle == null) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("storm"));
        scn.EnsureDSForcePile(3);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        return scn.GetLSBattleDestinyCount();
    }

    @Test
    public void CommanderLukeSkywalkerDrawsTwoBattleDestinyIfUnableToOtherwiseWhilePilotingRogueOne() {
        assertEquals(2, BattleDestinies("rogue1"));
        assertEquals(1, BattleDestinies("snowspeeder")); // his ability 4 allows one
        assertEquals(1, BattleDestinies(null));
    }

    private VirtualTableScenario ControlPhase(int force) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        scn.DrainLSForcePileTo(force);
        scn.LSForceDrainAt(scn.GetDSStartingLocation()); // the actions are offered anew after the Force drain
        for (int i = 0; i < 20 && !scn.AwaitingDSControlPhaseActions(); i++) Step(scn);
        scn.DSPass();
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertEquals(force, scn.GetLSForcePileCount());
        return scn;
    }

    @Test
    public void CommanderLukeSkywalkerUsesOneForceToTakeSpeederOrCardWithT47InGameTextIntoHand() {
        //test1: speeders and cards with T-47 in game text; test2: 1 Force; test3: once per control phase; test4: control phase only
        var scn = ControlPhase(2);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("rogue1"), scn.GetLSCard("snowspeeder"), scn.GetLSCard("cannon"), scn.GetLSCard("landspeeder"), scn.GetLSCard("stew"), scn.GetLSCard("wedge"));
        scn.LSUseCardAction(scn.GetLSCard("luke"), "Take card into hand");
        scn.PassAllResponses();
        assertEquals(1, scn.GetLSForcePileCount()); //test2
        for (String name : List.of("rogue1", "snowspeeder", "cannon", "landspeeder")) assertTrue(LSMayChoose(scn, name)); //test1
        for (String name : List.of("stew", "wedge")) assertTrue(LSOnlySees(scn, name));
        scn.LSChooseCard(scn.GetLSCard("cannon"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("cannon"));
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("luke"), "Take card into hand")); //test3
        scn = ControlPhase(2);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("luke"), "Take card into hand")); //test4
    }

    @Test
    public void CommanderLukeSkywalkerNeedsOneForceToTakeCard() {
        var scn = ControlPhase(0);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("luke"), "Take card into hand"));
    }

    @Test
    public void CommanderLukeSkywalkerImmuneToAttritionLessThanThree() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        assertEquals(3, AttritionImmunity(scn, scn.GetLSCard("luke")), 0.001);
    }

    private boolean LSOnlySees(VirtualTableScenario scn, String card) {
        return !mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card))
                && scn.GetADParamAsList(VirtualTableScenario.LS, "blueprintId").contains(scn.GetLSCard(card).getBlueprintId(true));
    }

    private float AttritionImmunity(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }

    private boolean LSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card));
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
        else scn.PlayerPass(decider);
    }
}
