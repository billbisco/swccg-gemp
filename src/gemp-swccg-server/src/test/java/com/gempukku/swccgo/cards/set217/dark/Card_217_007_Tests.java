package com.gempukku.swccgo.cards.set217.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_217_007_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("guard", "217_7");
                    put("guard2", "217_7");
                    put("vader", "1_168");
                    put("dod", "12_110"); // Lott Dod, a senator with politics
                    put("senate", "12_167"); // Coruscant: Galactic Senate
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void CoruscantGuardStatsAreCorrect() {
        /**
         * Title: Coruscant Guard
         * Side: Dark
         * Type: Republic
         * Destiny: 3
         * Deploy: 2
         * Power: 2
         * Ability: 1
         * Forfeit: 4
         * Uniqueness: UNRESTRICTED
         * Icons: Republic, Coruscant, Episode I, Warrior, Virtual Set 17
         * Keywords: Coruscant Guard
         * Set: Virtual Set 17
         * Lore: Coruscant Guards are an elite force whose assignments include the protection of important political figures, as well as the policing of Coruscant's higher profile city districts.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("guard").getBlueprint();

        assertEquals("Coruscant Guard", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals("Coruscant Guards are an elite force whose assignments include the protection of important political figures, as well as the policing of Coruscant's higher profile city districts.", card.getLore());
        assertEquals(ExpansionSet.SET_17, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>(List.of(CardType.REPUBLIC)));
        scn.BlueprintIconCheck(card, new ArrayList<>(List.of(Icon.REPUBLIC, Icon.CORUSCANT, Icon.EPISODE_I, Icon.WARRIOR, Icon.VIRTUAL_SET_17)));
        scn.BlueprintKeywordCheck(card, new ArrayList<>(List.of(Keyword.CORUSCANT_GUARD)));
    }

    private VirtualTableScenario Table(boolean guard, boolean senate) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("senate"));
        var here = senate ? scn.GetDSCard("senate") : scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(here, scn.GetDSCard("vader"), scn.GetDSCard("dod"), scn.GetLSCard("luke"));
        if (guard) scn.MoveCardsToLocation(here, scn.GetDSCard("guard"), scn.GetDSCard("guard2"));
        return scn;
    }

    @Test
    public void CoruscantGuardPresentAtGalacticSenateMakesCharactersWithoutPoliticsForfeitZero() {
        //test1: own and opponent's; test2: not one with politics; test3: not Coruscant Guards
        var scn = Table(true, true);
        assertEquals(0, scn.GetForfeit(scn.GetDSCard("vader"))); //test1
        assertEquals(0, scn.GetForfeit(scn.GetLSCard("luke")));
        assertEquals(5, scn.GetForfeit(scn.GetDSCard("dod"))); //test2
        assertEquals(4, scn.GetForfeit(scn.GetDSCard("guard"))); //test3
        assertEquals(4, scn.GetForfeit(scn.GetDSCard("guard2")));
    }

    @Test
    public void CoruscantGuardChangesNoForfeitElsewhere() {
        //test1: the guard at another site; test2: characters at another site; test3: no guard
        var scn = Table(true, false);
        assertEquals(8, scn.GetForfeit(scn.GetDSCard("vader"))); //test1
        assertEquals(7, scn.GetForfeit(scn.GetLSCard("luke")));
        scn.MoveCardsToLocation(scn.GetDSCard("senate"), scn.GetDSCard("guard"));
        assertEquals(8, scn.GetForfeit(scn.GetDSCard("vader"))); //test2
        var without = Table(false, true);
        assertEquals(8, without.GetForfeit(without.GetDSCard("vader"))); //test3
    }

    private int[] Limits(boolean guard, boolean senate) {
        var scn = Table(guard, senate);
        var here = senate ? scn.GetDSCard("senate") : scn.GetDSStartingLocation();
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(here);
        return new int[]{scn.GetDSBattleDestinyLimit(), scn.GetLSBattleDestinyLimit()};
    }

    @Test
    public void CoruscantGuardPresentAtGalacticSenateLimitsBothPlayersToOneBattleDestinyHere() {
        //test1: each player; test2: not elsewhere or without the guard
        assertEquals(1, Limits(true, true)[0]); //test1
        assertEquals(1, Limits(true, true)[1]);
        for (int[] limits : List.of(Limits(true, false), Limits(false, true))) {
            assertTrue(limits[0] > 1); //test2
            assertTrue(limits[1] > 1);
        }
    }
}
