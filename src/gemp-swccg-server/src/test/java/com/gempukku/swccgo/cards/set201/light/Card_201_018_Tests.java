package com.gempukku.swccgo.cards.set201.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_201_018_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("green", "201_18");
                    put("xwing", "1_146");
                    put("fighter", "12_90");
                }},
                new HashMap<>() {{
                    put("custom", "1_306");
                    put("vader", "1_168");
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void GreenLeaderInGreenSquadron1StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("green").getBlueprint();

        assertEquals("Green Leader In Green Squadron 1", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_1, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getPower(), scn.epsilon);
        assertEquals(5, card.getManeuver(), scn.epsilon);
        assertEquals(4, card.getHyperspeed(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_1);
            add(Icon.STARSHIP);
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GREEN_SQUADRON);
        }});
    }

    private VirtualTableScenario Battle(String companion) {
        var scn = GetScenario();
        var green = scn.GetLSCard("green");
        var custom = scn.GetDSCard("custom");
        var vader = scn.GetDSCard("vader");
        var system = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(system, green, custom, scn.GetLSCard(companion));
        scn.BoardAsPilot(custom, vader);
        scn.LSStartBattleAndSkipToWeaponsSegment(system);
        return scn;
    }

    @Test
    public void GreenLeaderInGreenSquadron1AddsBattleDestinyWithRebelSnubFighter() {
        assertEquals(1, Battle("xwing").GetLSBattleDestinyCount());
        assertEquals(0, Battle("fighter").GetLSBattleDestinyCount());
    }

    @Test
    public void GreenLeaderInGreenSquadron1CancelsImmunityToAttritionOfStarshipAndIsHit() {
        var scn = Battle("xwing");
        var green = scn.GetLSCard("green");
        var custom = scn.GetDSCard("custom");
        assertEquals(4, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), custom), scn.epsilon);
        scn.LSUseCardAction(green, "Cancel immunity to attrition");
        scn.LSChooseCard(custom);
        scn.PassAllResponses();
        assertEquals(0, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), custom), scn.epsilon);
        assertTrue(green.isHit());
    }
}
