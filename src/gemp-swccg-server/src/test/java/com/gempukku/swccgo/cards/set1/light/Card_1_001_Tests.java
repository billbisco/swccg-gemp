package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

public class Card_1_001_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("tooex", "1_1");
                    put("station", "1_37");
                    put("camp", "1_131");
                    put("tatooine", "1_127");
                    put("night", "1_56");
                    put("page", "8_10");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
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
    public void TwoX3KPRTooexStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("tooex").getBlueprint();

        assertEquals("2X-3KPR (Tooex)", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(0, card.getPower(), scn.epsilon);
        assertEquals(0, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DROID);
            add(Icon.DROID);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.SECURITY);
        }});
    }

    @Test
    public void TooexMakesYourRebelsAndAliensPowerPlusTwoUnderNighttimeConditions() {
        //test1: nighttime with the station
        //test2: nighttime without the station
        //test3: daytime
        for (int i = 1; i <= 3; ++i) {
            var scn = GetScenario();
            var site = scn.GetLSCard("camp");
            scn.StartGame();
            scn.MoveLocationToTable(site);
            scn.MoveCardsToLocation(site, scn.GetLSCard("tooex"), scn.GetLSCard("page"), scn.GetDSCard("vader"));
            scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
            if (i < 3)
                scn.AttachCardsTo(scn.GetLSCard("tatooine"), scn.GetLSCard("night"));
            if (i != 2)
                scn.AttachCardsTo(site, scn.GetLSCard("station"));
            assertEquals(i < 3, scn.IsNighttimeAt(site));
            var query = scn.game().getModifiersQuerying();
            // Endor Scout Trooper has power 2, -1 while not on Endor
            assertEquals(i < 3 ? 3 : 1, query.getPower(scn.gameState(), scn.GetLSCard("page")), scn.epsilon);
            assertEquals(i == 1 ? 3 : 0, query.getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSCard("page")), scn.epsilon);
            assertEquals(0, query.getPower(scn.gameState(), scn.GetLSCard("tooex")), scn.epsilon);
            assertEquals(6, query.getPower(scn.gameState(), scn.GetDSCard("vader")), scn.epsilon);
        }
    }
}
