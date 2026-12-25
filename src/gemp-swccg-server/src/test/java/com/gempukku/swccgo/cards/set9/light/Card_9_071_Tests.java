package com.gempukku.swccgo.cards.set9.light;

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

public class Card_9_071_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("green", "9_71");
                    put("leader", "9_16");
                    put("pilot", "1_13");
                }},
                new HashMap<>() {{
                    put("custom", "1_306");
                    put("vader", "1_168");
                    put("mauler", "1_173");
                    put("black2", "1_299");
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
    public void GreenSquadron1StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("green").getBlueprint();

        assertEquals("Green Squadron 1", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(5, card.getManeuver(), scn.epsilon);
        assertEquals(4, card.getHyperspeed(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.STARSHIP);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GREEN_SQUADRON);
        }});
    }

    @Test
    public void GreenSquadron1LosesOnePowerWhenOpponentsStarfighterWithHigherManeuverPresent() {
        var scn = GetScenario();
        var green = scn.GetLSCard("green");
        var pilot = scn.GetLSCard("pilot");
        var custom = scn.GetDSCard("custom");
        var vader = scn.GetDSCard("vader");
        var mauler = scn.GetDSCard("mauler");
        var black2 = scn.GetDSCard("black2");
        var system = scn.GetDSStartingLocation();
        var elsewhere = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(system, green, black2);
        scn.BoardAsPilot(green, pilot);
        scn.BoardAsPilot(black2, mauler);
        assertEquals(5, scn.GetManeuver(black2));
        assertEquals(5, scn.GetPower(green));

        scn.MoveCardsToLocation(elsewhere, custom);
        scn.BoardAsPilot(custom, vader);
        assertEquals(6, scn.GetManeuver(custom));
        assertEquals(5, scn.GetPower(green));

        scn.MoveCardsToLocation(system, custom);
        assertEquals(4, scn.GetPower(green));
    }

    private float ImmunityWithPilot(String name) {
        var scn = GetScenario();
        var green = scn.GetLSCard("green");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), green);
        scn.BoardAsPilot(green, scn.GetLSCard(name));
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), green);
    }

    @Test
    public void GreenSquadron1IsImmuneToAttritionLessThanFourWhenGreenLeaderPiloting() {
        assertEquals(4, ImmunityWithPilot("leader"), 0);
        assertEquals(0, ImmunityWithPilot("pilot"), 0);
    }
}
