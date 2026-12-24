package com.gempukku.swccgo.cards.set222.light;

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

public class Card_222_021_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("poe", "222_21");
                    put("corvette", "1_140"); // Corellian Corvette
                    put("trooper", "1_28");
                    put("tibrin", "6_87"); // Tibrin
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("st1", "1_194");
                    put("st2", "1_194");
                    put("tie", "1_304"); // TIE/ln
                    put("tie2", "1_304"); // TIE/ln
                    put("tie3", "1_304"); // TIE/ln
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void GeneralPoeDameronStatsAreCorrect() {
        /**
         * Title: General Poe Dameron
         * Side: Light
         * Type: Resistance
         * Uniqueness: UNIQUE
         * Destiny: 1
         * Deploy: 4
         * Power: 3
         * Ability: 3
         * Forfeit: 6
         * Icons: Resistance, Episode Vii, Pilot, Warrior, Virtual Set 22
         * Keywords: General
         * Persona: Poe
         * Set: Virtual Set 22
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("poe").getBlueprint();

        assertEquals("General Poe Dameron", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        assertTrue(card.hasPersona(Persona.POE));
        assertEquals(ExpansionSet.SET_22, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.RESISTANCE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.RESISTANCE);
            add(Icon.EPISODE_VII);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_22);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GENERAL);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void GeneralPoeDameronAddsThreeToPowerOfAnythingHePilots() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("tibrin"));
        scn.MoveCardsToLocation(scn.GetLSCard("tibrin"), scn.GetLSCard("corvette"));
        int power = scn.GetPower(scn.GetLSCard("corvette"));
        scn.BoardAsPilot(scn.GetLSCard("corvette"), scn.GetLSCard("poe"));
        assertEquals(power + 3, scn.GetPower(scn.GetLSCard("corvette")));
    }

    private VirtualTableScenario Battle(String[] light, String... dark) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("poe"));
        for (String name : light) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard(name));
        for (String name : dark) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard(name));
        scn.EnsureDSForcePile(3);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.DSPass();
        return scn;
    }

    @Test
    public void GeneralPoeDameronDrawsOneBattleDestinyIfUnableToOtherwise() {
        assertEquals(1, Battle(new String[0], "vader").GetLSBattleDestinyCount());
    }

    @Test
    public void GeneralPoeDameronMayAddDestinyToAttritionIfOpponentHasMoreCharactersAndPilotedStarshipsHere() {
        //test1: 2 against 1; test2: one destiny; test3: once per battle; test4: not with equal numbers
        var scn = Battle(new String[0], "vader", "st1");
        scn.LSUseCardAction(scn.GetLSCard("poe"), "destiny to attrition"); //test1
        scn.PassAllResponses();
        assertEquals(1, scn.game().getModifiersQuerying().getNumDestinyDrawsToAttritionOnly(scn.gameState(), VirtualTableScenario.LS, false, false)); //test2
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("poe"), "destiny to attrition")); //test3
        scn = Battle(new String[]{"trooper"}, "vader", "st1");
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("poe"), "destiny to attrition")); //test4
    }

    private boolean OfferedInSpace(int enemies) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("tibrin"));
        scn.MoveCardsToLocation(scn.GetLSCard("tibrin"), scn.GetLSCard("corvette"), scn.GetDSCard("tie"));
        scn.BoardAsPilot(scn.GetLSCard("corvette"), scn.GetLSCard("poe"));
        if (enemies > 1) scn.MoveCardsToLocation(scn.GetLSCard("tibrin"), scn.GetDSCard("tie2"));
        if (enemies > 2) scn.MoveCardsToLocation(scn.GetLSCard("tibrin"), scn.GetDSCard("tie3"));
        scn.EnsureDSForcePile(3);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetLSCard("tibrin"));
        scn.DSPass();
        return scn.LSCardActionAvailable(scn.GetLSCard("poe"), "destiny to attrition");
    }

    @Test
    public void GeneralPoeDameronCountsPilotedStarshipsAndCharactersTogether() {
        //Poe and his starship make two: three piloted starships are more, two are not
        assertTrue(OfferedInSpace(3));
        assertFalse(OfferedInSpace(2));
    }

    @Test
    public void GeneralPoeDameronIsImmuneToAttritionLessThanThree() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("poe"));
        assertEquals(3, AttritionImmunity(scn, scn.GetLSCard("poe")), scn.epsilon);
    }

    private float AttritionImmunity(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }
}
