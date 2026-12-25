package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

public class Card_2_104_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("han", "1_11");
                }},
                new HashMap<>() {{
                    put("rodian", "2_104");
                    put("fett", "5_91");
                    put("greedo", "2_89");
                    put("vader", "1_168");
                    put("black2", "1_299");
                    put("dantooine", "1_282");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void RodianStatsAreCorrect() {
        /**
         * Title: Rodian
         * Side: Dark
         * Type: Alien
         * Uniqueness: RESTRICTED_3
         * Destiny: 3
         * Deploy: 2
         * Power: 2
         * Ability: 1
         * Forfeit: 2
         * Icons: Alien, Pilot, A New Hope
         * Keywords: Assassin
         * Species: Rodian
         * Set: A New Hope
         * Lore: Thuku is a typical male Rodian. Sent to hunt down Greedo by Navik the Red, head of the Chattza tribe. Rodians enjoy 'the hunt,' so many are employed as assassins.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("rodian").getBlueprint();

        assertEquals("Rodian", card.getTitle());
        assertEquals(Uniqueness.RESTRICTED_3, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        assertEquals("Thuku is a typical male Rodian. Sent to hunt down Greedo by Navik the Red, head of the Chattza tribe. Rodians enjoy 'the hunt,' so many are employed as assassins.", card.getLore());
        assertEquals(Species.RODIAN, card.getSpecies());
        assertEquals(ExpansionSet.A_NEW_HOPE, card.getExpansionSet());
        assertEquals(Rarity.C2, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.PILOT);
            add(Icon.A_NEW_HOPE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ASSASSIN);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void RodianChangesPowerOfYourBountyHuntersAndGreedoAtSameSite() {
        //test1: no Rodian here; test2: bounty hunter; test3: Greedo; test4: others and himself
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("rodian"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("fett"), scn.GetDSCard("greedo"), scn.GetDSCard("vader"), scn.GetLSCard("han"));
        int han = scn.GetPower(scn.GetLSCard("han")), vader = scn.GetPower(scn.GetDSCard("vader"));
        assertEquals(4, scn.GetPower(scn.GetDSCard("fett")), scn.epsilon); //test1
        assertEquals(2, scn.GetPower(scn.GetDSCard("greedo")));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("rodian"));
        assertEquals(5, scn.GetPower(scn.GetDSCard("fett"))); //test2
        assertEquals(1, scn.GetPower(scn.GetDSCard("greedo"))); //test3
        assertEquals(han, scn.GetPower(scn.GetLSCard("han"))); //test4
        assertEquals(vader, scn.GetPower(scn.GetDSCard("vader")));
        assertEquals(2, scn.GetPower(scn.GetDSCard("rodian")));
    }

    @Test
    public void RodianAddsOneToPowerOfStarshipHePilots() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), scn.GetDSCard("black2"));
        scn.BoardAsPilot(scn.GetDSCard("black2"), scn.GetDSCard("rodian"));
        assertEquals(1 + 1, scn.GetPower(scn.GetDSCard("black2")));
    }
}
