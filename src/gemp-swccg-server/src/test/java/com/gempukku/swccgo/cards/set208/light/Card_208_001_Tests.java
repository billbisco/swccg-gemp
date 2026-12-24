package com.gempukku.swccgo.cards.set208.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

public class Card_208_001_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "208_1");
                    put("ematt", "207_7"); // Major Caluan Ematt (no leader)
                    put("leia", "207_5"); // General Leia Organa (leader)
                    put("trooper", "1_28"); // Rebel Trooper
                    put("tie", "204_34"); // Stolen First Order TIE Fighter
                    put("xwing", "1_146"); // X-wing
                    put("jakku", "204_31"); // Jakku: Tuanul Village
                    put("tatooine", "1_127"); // Tatooine
                }},
                new HashMap<>() {{
                    put("storm", "1_194"); // Stormtrooper
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void AdmiralUOStaturaStatsAreCorrect() {
        /**
         * Title: Admiral U.O. Statura
         * Side: Light
         * Type: Resistance
         * Uniqueness: UNIQUE
         * Destiny: 3
         * Deploy: 3
         * Power: 2
         * Ability: 2
         * Forfeit: 5
         * Icons: Resistance, Episode VII, Virtual Set 8
         * Keywords: Admiral, Leader
         * Set: Virtual Set 8
         * Lore: Leader.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Admiral U.O. Statura", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals("Leader.", card.getLore());
        assertEquals(ExpansionSet.SET_8, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.RESISTANCE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.RESISTANCE);
            add(Icon.EPISODE_VII);
            add(Icon.VIRTUAL_SET_8);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ADMIRAL);
            add(Keyword.LEADER);
        }});
    }

    @Test
    public void AdmiralUOStaturaAddsOneToDefenseValueAndForfeitOfResistanceCharactersAtSameLocation() {
        //test1: a Resistance character and Statura; test2: not a Rebel; test3: not at another location
        var scn = Start();
        var here = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(here, scn.GetLSCard("ematt"), scn.GetLSCard("trooper"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("leia"));
        int defense = scn.GetDefense(scn.GetLSCard("ematt"));
        int leiaDefense = scn.GetDefense(scn.GetLSCard("leia"));
        assertEquals(5, scn.GetForfeit(scn.GetLSCard("ematt")));
        scn.MoveCardsToLocation(here, scn.GetLSCard("card"));
        assertEquals(defense + 1, scn.GetDefense(scn.GetLSCard("ematt"))); //test1
        assertEquals(5 + 1, scn.GetForfeit(scn.GetLSCard("ematt")));
        assertEquals(2 + 1, scn.GetDefense(scn.GetLSCard("card")));
        assertEquals(5 + 1, scn.GetForfeit(scn.GetLSCard("card")));
        assertEquals(1, scn.GetDefense(scn.GetLSCard("trooper"))); //test2
        assertEquals(2, scn.GetForfeit(scn.GetLSCard("trooper")));
        assertEquals(leiaDefense, scn.GetDefense(scn.GetLSCard("leia"))); //test3
        assertEquals(8, scn.GetForfeit(scn.GetLSCard("leia")));
    }

    @Test
    public void AdmiralUOStaturaAddsOneToDefenseValueAndForfeitOfResistanceStarshipsAtSameLocation() {
        //test1: a [Resistance] starship; test2: not another starship
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("tie"), scn.GetLSCard("xwing"));
        int defense = scn.GetDefense(scn.GetLSCard("tie"));
        int other = scn.GetDefense(scn.GetLSCard("xwing"));
        scn.BoardAsPassenger(scn.GetLSCard("tie"), scn.GetLSCard("card"));
        assertEquals(defense + 1, scn.GetDefense(scn.GetLSCard("tie"))); //test1
        assertEquals(4 + 1, scn.GetForfeit(scn.GetLSCard("tie")));
        assertEquals(other, scn.GetDefense(scn.GetLSCard("xwing"))); //test2
        assertEquals(4, scn.GetForfeit(scn.GetLSCard("xwing")));
    }

    private int BattleDestinies(String companion, boolean episodeVII) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("jakku"));
        var site = episodeVII ? scn.GetLSCard("jakku") : scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("card"), scn.GetLSCard(companion), scn.GetDSCard("storm"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        return scn.GetLSBattleDestinyCount();
    }

    @Test
    public void AdmiralUOStaturaAddsOneBattleDestinyOnlyWithResistanceLeaderAtEpisodeVIILocation() {
        //test1: with a Resistance leader; test2: not with a Resistance character who is no leader; test3: not at another location
        assertEquals(1 + 1, BattleDestinies("leia", true)); //test1
        assertEquals(1, BattleDestinies("ematt", true)); //test2
        assertEquals(1, BattleDestinies("leia", false)); //test3
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }
}
