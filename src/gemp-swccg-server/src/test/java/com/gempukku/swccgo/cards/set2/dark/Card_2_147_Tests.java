package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

public class Card_2_147_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                    put("xwing2", "1_146");
                }},
                new HashMap<>() {{
                    put("kiffex", "2_147");
                    put("tie", "1_304");
                    put("tie2", "1_304");
                    put("tie3", "1_304");
                    put("sisters", "1_195");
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
    public void KiffexStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("kiffex").getBlueprint();

        assertEquals("Kiffex", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.A_NEW_HOPE, card.getExpansionSet());
        assertEquals(Rarity.R1, card.getRarity());
        assertEquals(CardSubtype.SYSTEM, card.getCardSubtype());
        assertEquals("If you occupy with exactly 2 starships, your total power here is +2.", card.getLocationLightSideGameText());
        assertEquals("If you occupy with exactly 2 starships, your total power here is +2 and Tonnika Sisters anywhere are doubled.", card.getLocationDarkSideGameText());
        assertEquals(2, card.getIconCount(Icon.DARK_FORCE));
        assertEquals(2, card.getIconCount(Icon.LIGHT_FORCE));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.A_NEW_HOPE);
            add(Icon.DARK_FORCE);
            add(Icon.LIGHT_FORCE);
            add(Icon.PLANET);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void KiffexAddsTwoToTotalPowerOfEachPlayerOccupyingWithExactlyTwoStarshipsAndDoublesTonnikaSisters() {
        var scn = GetScenario();
        var kiffex = scn.GetDSCard("kiffex");
        var tie = scn.GetDSCard("tie");
        var tie2 = scn.GetDSCard("tie2");
        var tie3 = scn.GetDSCard("tie3");
        var sisters = scn.GetDSCard("sisters");
        var xwing = scn.GetLSCard("xwing");
        var xwing2 = scn.GetLSCard("xwing2");
        var mq = scn.game().getModifiersQuerying();

        scn.StartGame();
        scn.MoveLocationToTable(kiffex);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), sisters);
        //test1: one starship each
        scn.MoveCardsToLocation(kiffex, tie, xwing);
        assertEquals(1, mq.getTotalPowerAtLocation(scn.gameState(), kiffex, VirtualTableScenario.DS, false, false), scn.epsilon); //test1
        assertEquals(3, mq.getTotalPowerAtLocation(scn.gameState(), kiffex, VirtualTableScenario.LS, false, false), scn.epsilon); //test1
        assertEquals(2, scn.GetPower(sisters)); //test1

        //test2: exactly two each
        scn.MoveCardsToLocation(kiffex, tie2, xwing2);
        assertEquals(2 + 2, mq.getTotalPowerAtLocation(scn.gameState(), kiffex, VirtualTableScenario.DS, false, false), scn.epsilon); //test2
        assertEquals(6 + 2, mq.getTotalPowerAtLocation(scn.gameState(), kiffex, VirtualTableScenario.LS, false, false), scn.epsilon); //test2
        assertEquals(4, scn.GetPower(sisters)); //test2

        //test3: three
        scn.MoveCardsToLocation(kiffex, tie3);
        assertEquals(3, mq.getTotalPowerAtLocation(scn.gameState(), kiffex, VirtualTableScenario.DS, false, false), scn.epsilon); //test3
        assertEquals(2, scn.GetPower(sisters)); //test3
    }
}
