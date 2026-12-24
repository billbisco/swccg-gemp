package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_7_032_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("melas", "7_32");
                    put("boshek", "1_4");
                    put("figrin", "1_9");
                    put("luke", "1_19");
                    put("nightfall", "1_56");
                    put("xwing", "1_145");
                }},
                new HashMap<>() {{
                    put("myo", "1_189");
                    put("kessel", "1_288");
                    put("tatooine", "1_289");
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
    public void MelasStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("melas").getBlueprint();

        assertEquals("Melas", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(4, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals(Species.SARKAN, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.ALIEN);
            add(Icon.PILOT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SMUGGLER);
        }});
    }

    @Test
    public void MelasAddsTwoToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        var melas = scn.GetLSCard("melas");
        var xwing = scn.GetLSCard("xwing");
        var kessel = scn.GetDSCard("kessel");

        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, xwing);
        scn.BoardAsPilot(xwing, melas);
        assertEquals(xwing.getBlueprint().getPower() + 2, scn.GetPower(xwing), scn.epsilon);
    }

    @Test
    public void MelasHasPowerPlusTwoUnderNighttimeConditions() {
        var scn = GetScenario();
        var melas = scn.GetLSCard("melas");
        var nightfall = scn.GetLSCard("nightfall");
        var tatooine = scn.GetDSCard("tatooine");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(dsLocation, melas);
        assertEquals(2, scn.GetPower(melas));
        scn.MoveLocationToTable(tatooine);
        scn.AttachCardsTo(tatooine, nightfall);
        assertTrue(scn.IsNighttimeAt(dsLocation));
        assertEquals(4, scn.GetPower(melas));
    }

    @Test
    public void MelasIsImmuneToAttritionLessThanNumberOfYourAliensPresent() {
        var scn = GetScenario();
        //test1: himself: 1
        //test2: with your other aliens: 3; your Rebel and opponent's alien do not count
        //test3: aliens elsewhere do not count
        var melas = scn.GetLSCard("melas");
        var boshek = scn.GetLSCard("boshek");
        var figrin = scn.GetLSCard("figrin");
        var luke = scn.GetLSCard("luke");
        var myo = scn.GetDSCard("myo");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        var lsLocation = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(dsLocation, melas, luke, myo);
        assertEquals(1, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), melas), scn.epsilon); //test1
        scn.MoveCardsToLocation(dsLocation, boshek, figrin);
        assertEquals(3, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), melas), scn.epsilon); //test2
        scn.MoveCardsToLocation(lsLocation, boshek);
        assertEquals(2, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), melas), scn.epsilon); //test3
    }
}
