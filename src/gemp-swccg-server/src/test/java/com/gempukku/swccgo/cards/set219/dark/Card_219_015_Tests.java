package com.gempukku.swccgo.cards.set219.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

public class Card_219_015_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("morgan", "219_15");
                    put("thrawn", "10_40"); // Grand Admiral Thrawn
                    put("tie1", "1_304");
                    put("destroyer", "1_302");
                    put("tatooine", "1_289"); // Tatooine (parsec 7)
                    put("dantooine", "1_282"); // Dantooine
                    put("plains", "3_148"); // Hoth: Ice Plains (not a battleground)
                    put("vader", "1_168");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void MagistrateMorganElsbethStatsAreCorrect() {
        /**
         * Title: Magistrate Morgan Elsbeth
         * Side: Dark
         * Type: Imperial
         * Uniqueness: UNIQUE
         * Destiny: 2
         * Deploy: 4
         * Power: 4
         * Ability: 4
         * Forfeit: 6
         * Icons: Imperial, Warrior, Virtual Set 19
         * Keywords: Female, Leader
         * Set: Virtual Set 19
         * Lore: Female leader.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("morgan").getBlueprint();

        assertEquals("Magistrate Morgan Elsbeth", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(4, card.getAbility(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        assertEquals("Female leader.", card.getLore());
        assertEquals(ExpansionSet.SET_19, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_19);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
            add(Keyword.LEADER);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
        scn.MoveLocationToTable(scn.GetDSCard("plains"));
        return scn;
    }

    private float Drain(VirtualTableScenario scn, PhysicalCardImpl site) {
        return scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), site, VirtualTableScenario.DS);
    }

    @Test
    public void MagistrateMorganElsbethAddsOneToForceDrainAtBattlegroundSiteWhileYouControlMoreSystems() {
        //test1: more systems; test2: no systems; test3: as many as opponent; test4: not a battleground; test5: another site
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("morgan"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("vader"));
        float base = Drain(scn, site); //test2
        float elsewhere = Drain(scn, scn.GetLSStartingLocation());
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("tie1"));
        assertEquals(base + 1, Drain(scn, site), scn.epsilon); //test1
        assertEquals(elsewhere, Drain(scn, scn.GetLSStartingLocation()), scn.epsilon); //test5
        scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), scn.GetLSCard("xwing"));
        assertEquals(base, Drain(scn, site), scn.epsilon); //test3
        scn = Start();
        site = scn.GetDSCard("plains");
        scn.MoveCardsToLocation(site, scn.GetDSCard("morgan"));
        base = Drain(scn, site);
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("tie1"));
        assertEquals(base, Drain(scn, site), scn.epsilon); //test4
    }

    private void CheckBonus(String system, int bonus) {
        var scn = Start();
        var morgan = scn.GetDSCard("morgan");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), morgan);
        int defense = scn.GetDefense(morgan);
        assertEquals(4, scn.GetPower(morgan));
        if (system == null) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("thrawn"));
        else {
            scn.MoveCardsToLocation(scn.GetDSCard(system), scn.GetDSCard("destroyer"));
            assertEquals(4, scn.GetPower(morgan));
            scn.BoardAsPilot(scn.GetDSCard("destroyer"), scn.GetDSCard("thrawn"));
        }
        assertEquals(4 + bonus, scn.GetPower(morgan));
        assertEquals(defense + bonus, scn.GetDefense(morgan));
    }

    @Test
    public void MagistrateMorganElsbethIsStrongerWhileThrawnAtDistantSystem() {
        CheckBonus("tatooine", 2);
        CheckBonus("dantooine", 0);
        CheckBonus(null, 0);
    }

    @Test
    public void MagistrateMorganElsbethImmuneToAttritionLessThanThree() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("morgan"));
        assertEquals(3, ImmunityOf(scn, scn.GetDSCard("morgan")), scn.epsilon);
    }

    private float ImmunityOf(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }
}
