package com.gempukku.swccgo.cards.set215.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_215_012_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("jannah", "215_12");
                    put("finn", "204_6"); // Finn (destiny 1)
                    put("snap", "208_11"); // Temmin "Snap" Wexley (Resistance, destiny 2)
                    put("tekka", "204_7"); // Lor San Tekka (Resistance, destiny 3)
                    put("biggs", "1_3"); // Biggs Darklighter (destiny 2, not Resistance)
                    put("dunes", "1_130"); // Tatooine: Dune Sea
                }},
                new HashMap<>() {{
                    put("st1", "1_194");
                    put("st2", "1_194");
                    put("st3", "1_194");
                    put("st4", "1_194");
                    put("vader", "1_168"); // (ability 6)
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void JannahStatsAreCorrect() {
        /**
         * Title: Jannah
         * Side: Light
         * Type: Resistance
         * Uniqueness: UNIQUE
         * Destiny: 2
         * Deploy: 3
         * Power: 3
         * Ability: 3
         * Forfeit: 5
         * Icons: Resistance, Warrior, Episode Vii, Virtual Set 15
         * Keywords: Female, Stormtrooper
         * Persona: Jannah
         * Set: Virtual Set 15
         * Lore: Female stormtrooper.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("jannah").getBlueprint();

        assertEquals("Jannah", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals("Female stormtrooper.", card.getLore());
        assertTrue(card.hasPersona(Persona.JANNAH));
        assertEquals(ExpansionSet.SET_15, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.RESISTANCE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.RESISTANCE);
            add(Icon.WARRIOR);
            add(Icon.EPISODE_VII);
            add(Icon.VIRTUAL_SET_15);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
            add(Keyword.STORMTROOPER);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void JannahMakesOtherResistanceCharactersOfDestinyTwoAndFinnPowerPlusOneAtSameAndAdjacentSites() {
        //test1: same site; test2: adjacent site; test3: not farther away; test4: others and she herself unchanged
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("dunes"));
        assertTrue(scn.IsAdjacentTo(scn.GetDSStartingLocation(), scn.GetLSCard("dunes")));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("finn"), scn.GetLSCard("snap"), scn.GetLSCard("tekka"), scn.GetLSCard("biggs"));
        int finn = scn.GetPower(scn.GetLSCard("finn")), snap = scn.GetPower(scn.GetLSCard("snap")), tekka = scn.GetPower(scn.GetLSCard("tekka")), biggs = scn.GetPower(scn.GetLSCard("biggs"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("jannah"));
        assertEquals(finn + 1, scn.GetPower(scn.GetLSCard("finn"))); //test1
        assertEquals(snap + 1, scn.GetPower(scn.GetLSCard("snap")));
        assertEquals(tekka, scn.GetPower(scn.GetLSCard("tekka"))); //test4
        assertEquals(biggs, scn.GetPower(scn.GetLSCard("biggs")));
        assertEquals(3, scn.GetPower(scn.GetLSCard("jannah")));
        scn.MoveCardsToLocation(scn.GetLSCard("dunes"), scn.GetLSCard("jannah"));
        assertEquals(finn + 1, scn.GetPower(scn.GetLSCard("finn"))); //test2
        assertEquals(snap + 1, scn.GetPower(scn.GetLSCard("snap")));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("jannah"));
        assertEquals(finn, scn.GetPower(scn.GetLSCard("finn"))); //test3
        assertEquals(snap, scn.GetPower(scn.GetLSCard("snap")));
    }

    private VirtualTableScenario Battle(String... dark) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("jannah"), scn.GetLSCard("tekka"));
        for (String name : dark) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard(name));
        scn.EnsureDSForcePile(3);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.DSPass();
        return scn;
    }

    @Test
    public void JannahMayExcludeCharacterOfAbilityLessThanFourIfOpponentHasMoreThanFourCharactersHere() {
        //test1: five characters; only one of ability < 4; test2: excluded; test3: once per battle
        var scn = Battle("st1", "st2", "st3", "st4", "vader");
        scn.LSUseCardAction(scn.GetLSCard("jannah"), "Exclude");
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetDSCard("st1"), scn.GetDSCard("st4"))); //test1
        assertTrue(scn.LSHasCardChoicesNotAvailable(scn.GetDSCard("vader"), scn.GetLSCard("tekka")));
        scn.LSChooseCard(scn.GetDSCard("st1"));
        scn.PassAllResponses();
        assertFalse(scn.IsParticipatingInBattle(scn.GetDSCard("st1"))); //test2
        assertTrue(scn.IsParticipatingInBattle(scn.GetDSCard("st2")));
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("jannah"), "Exclude")); //test3
    }

    @Test
    public void JannahExcludesNobodyIfOpponentHasFourCharacters() {
        var scn = Battle("st1", "st2", "st3", "st4");
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("jannah"), "Exclude"));
    }
}
