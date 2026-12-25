package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/** Thedit */
public class Card_7_045_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("jawa", "1_12"); // Jawa
                    put("jawa2", "1_12"); // Jawa
                    put("jawa3", "1_12"); // Jawa
                    put("luke", "1_19"); // Luke Skywalker
                    put("obi", "1_21"); // Obi-Wan Kenobi
                    put("card", "7_45"); // Thedit
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                    put("trooper", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void TheditStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Thedit", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(1, card.getPower(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getAbility(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getForfeit(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
        }});
    }

    private VirtualTableScenario GetBattle(int jawas) {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("card"), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        for (int i = 0; i < jawas; ++i)
            scn.MoveCardsToLocation(site, scn.GetLSCard(new String[]{"jawa", "jawa2"}[i]));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void TheditAddsOneBattleDestinyWithTwoOtherJawas() {
        assertEquals(2, GetBattle(2).GetLSBattleDestinyCount());
        assertEquals(1, GetBattle(1).GetLSBattleDestinyCount());
    }

    /** Vader draws 4 (Vader's own text adds 1); a higher total for Light Side takes 3 from the attrition. */
    @Test
    public void TheditReducesAttritionByThreeIfYourBattleDestinyIsHigher() {
        for (int destiny : new int[]{7, 1}) {
            var scn = GetBattle(0);
            scn.PassWeaponsSegmentActions();
            scn.PrepareDSDestiny(4);
            scn.PrepareLSDestiny(destiny);
            scn.SkipToEndOfPowerSegment(true);
            int dark = Math.round(scn.GetDSTotalDestiny());
            scn.PassAllResponses();
            assertEquals(destiny == 7 ? dark - 3 : dark, scn.GetUnpaidLSAttrition());
        }
    }
}
