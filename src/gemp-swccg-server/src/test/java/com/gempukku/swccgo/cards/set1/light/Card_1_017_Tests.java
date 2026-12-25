package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/** Leia Organa */
public class Card_1_017_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "1_17"); // Leia Organa
                    put("rebel", "1_28"); // Rebel Trooper
                    put("lin", "1_18"); // LIN-V8K (Elleyein-Veeatekay)
                    put("momaw", "1_20"); // Momaw Nadon
                }},
                new HashMap<>() {{
                    put("corridor", "1_284"); // Death Star: Detention Block Corridor
                    put("trooper", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void LeiaOrganaStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Leia Organa", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
            add(Keyword.LEADER);
            add(Keyword.SENATOR);
            add(Keyword.SPY);
        }});
        assertEquals(Species.ALDERAANIAN, card.getSpecies());
    }

    @Test
    public void LeiaOrganaAddsOneToPowerOfEachRebelPresentWithHerAtDeathStarSite() {
        var scn = GetScenario();
        //test1: Rebel at a Death Star site; test2: not herself; test3: not aliens or opponent's cards; test4: not at other sites
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("corridor"));
        scn.MoveCardsToLocation(scn.GetDSCard("corridor"), scn.GetLSCard("card"), scn.GetLSCard("rebel"), scn.GetLSCard("momaw"), scn.GetDSCard("trooper"));
        assertEquals(1 + 1, scn.GetPower(scn.GetLSCard("rebel"))); //test1
        assertEquals(3, scn.GetPower(scn.GetLSCard("card"))); //test2
        assertEquals(1, scn.GetPower(scn.GetLSCard("momaw"))); //test3
        assertEquals(1, scn.GetPower(scn.GetDSCard("trooper"))); //test3
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"), scn.GetLSCard("rebel"));
        assertEquals(1, scn.GetPower(scn.GetLSCard("rebel"))); //test4
    }

    @Test
    public void LeiaOrganaIsImmuneToAttritionLessThanTwo() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"));
        assertEquals(2, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSCard("card")), scn.epsilon);
    }
}
