package com.gempukku.swccgo.cards.set200.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_200_081_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("veers", "200_81");
                    put("walker", "3_157"); // Blizzard Walker (AT-AT, immune to attrition < 4)
                    put("scout", "8_172"); // Tempest Scout 1 (AT-ST)
                    put("blizzard8", "215_23"); // Blizzard 8 (permanent pilot, immune to attrition < 4)
                    put("stormtrooper", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void GeneralVeersStatsAreCorrect() {
        /**
         * Title: General Veers
         * Side: Dark
         * Type: Imperial
         * Uniqueness: UNIQUE
         * Destiny: 1
         * Deploy: 3
         * Power: 3
         * Ability: 3
         * Forfeit: 5
         * Icons: Imperial, Hoth, Pilot, Warrior, Virtual Set 0
         * Keywords: General, Leader
         * Set: Virtual Set 0
         * Lore: General Maximilian Veers is the model of an Imperial Army officer. Cunning, loyal and a ruthlessly efficient leader. In charge of the ground assault troops in Vader's forces.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("veers").getBlueprint();

        assertEquals("General Veers", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals("General Maximilian Veers is the model of an Imperial Army officer. Cunning, loyal and a ruthlessly efficient leader. In charge of the ground assault troops in Vader's forces.", card.getLore());
        assertEquals(ExpansionSet.SET_0, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.HOTH);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_0);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.VEERS);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GENERAL);
            add(Keyword.LEADER);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario Aboard(String vehicle, boolean pilot) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard(vehicle));
        if (pilot) scn.BoardAsPilot(scn.GetDSCard(vehicle), scn.GetDSCard("veers"));
        else scn.BoardAsPassenger(scn.GetDSCard(vehicle), scn.GetDSCard("veers"));
        return scn;
    }

    @Test
    public void GeneralVeersAddsThreeToPowerOfAnythingHePilots() {
        for (String vehicle : new String[]{"walker", "scout"}) {
            var scn = Aboard(vehicle, true);
            assertEquals(scn.GetDSCard(vehicle).getBlueprint().getPower() + 3, scn.GetPower(scn.GetDSCard(vehicle)), scn.epsilon);
        }
    }

    private int BattleDestinies(String vehicle, boolean pilot) {
        var scn = Aboard(vehicle, pilot);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("trooper"));
        scn.DSActivateForceCheat(2);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        return scn.GetDSBattleDestinyCount();
    }

    @Test
    public void GeneralVeersDrawsTwoBattleDestinyOnlyWhilePilotingATAT() {
        //test1: piloting an AT-AT; test2: piloting an AT-ST; test3: passenger of an AT-AT
        assertEquals(2, BattleDestinies("walker", true)); //test1
        assertEquals(0, BattleDestinies("scout", true)); //test2
        assertEquals(0, BattleDestinies("walker", false)); //test3
    }

    @Test
    public void GeneralVeersMakesImmunityOfCombatVehicleHePilotsTwoHigherWhileYouHaveNoOtherCharactersThere() {
        //test1: alone; test2: with an opponent's character; test3: with your other character; test4: as a passenger
        var scn = Aboard("walker", true);
        assertEquals(6, ImmunityLessThan(scn, scn.GetDSCard("walker")), scn.epsilon); //test1
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("trooper"));
        assertEquals(6, ImmunityLessThan(scn, scn.GetDSCard("walker")), scn.epsilon); //test2
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("stormtrooper"));
        assertEquals(4, ImmunityLessThan(scn, scn.GetDSCard("walker")), scn.epsilon); //test3
        scn = Aboard("blizzard8", false);
        assertEquals(4, ImmunityLessThan(scn, scn.GetDSCard("blizzard8")), scn.epsilon); //test4
    }

    @Test
    public void GeneralVeersDoesNotRaiseImmunityWithYourOtherCharacterAboard() {
        var scn = Aboard("walker", true);
        scn.BoardAsPassenger(scn.GetDSCard("walker"), scn.GetDSCard("stormtrooper"));
        assertEquals(4, ImmunityLessThan(scn, scn.GetDSCard("walker")), scn.epsilon);
    }

    @Test
    public void GeneralVeersGivesNoImmunityToVehicleThatHasNone() {
        var scn = Aboard("scout", true);
        assertEquals(0, ImmunityLessThan(scn, scn.GetDSCard("scout")), scn.epsilon);
    }

    private float ImmunityLessThan(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }
}
