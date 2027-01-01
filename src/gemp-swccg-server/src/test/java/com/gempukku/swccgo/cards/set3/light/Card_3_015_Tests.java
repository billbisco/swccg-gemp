package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_3_015_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("droid", "3_15");
                    put("corvette", "1_140");
                    put("ywing", "1_147");
                    put("tatooine", "1_127");
                }},
                new HashMap<>() {{
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void R5M2ArfiveEmmtooStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("droid").getBlueprint();

        assertEquals("R5-M2 (Arfive-Emmtoo)", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.HOTH, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.HOTH);
            add(Icon.DROID);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{ add(ModelType.ASTROMECH); }});
    }

    @Test
    public void R5M2ArfiveEmmtooAddsOneToPowerAndHyperspeedOfCapitalStarshipAndImmunityToAttritionLessThanThree() {
        var scn = GetScenario();
        var droid = scn.GetLSCard("droid");
        var corvette = scn.GetLSCard("corvette");
        var tatooine = scn.GetLSCard("tatooine");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, corvette);
        assertEquals(5, scn.GetPower(corvette));
        assertEquals(3, scn.GetHyperspeed(corvette));
        assertEquals(0, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), corvette), scn.epsilon);
        scn.BoardAsPassenger(corvette, droid);
        assertEquals(5 + 1, scn.GetPower(corvette));
        assertEquals(3 + 1, scn.GetHyperspeed(corvette));
        assertEquals(3, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), corvette), scn.epsilon);
    }

    @Test
    public void R5M2ArfiveEmmtooDoesNothingAboardStarfighter() {
        var scn = GetScenario();
        var droid = scn.GetLSCard("droid");
        var ywing = scn.GetLSCard("ywing");
        var tatooine = scn.GetLSCard("tatooine");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, ywing);
        scn.BoardAsPassenger(ywing, droid);
        assertEquals(2, scn.GetPower(ywing));
        assertEquals(4, scn.GetHyperspeed(ywing));
        assertEquals(0, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), ywing), scn.epsilon);
    }
}
