package com.gempukku.swccgo.cards.set208.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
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

/** Red Squadron 6 */
public class Card_208_028_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "208_28"); // Red Squadron 6
                    put("ello", "208_5"); // Ello Asty
                    put("nett", "204_12"); // Theron Nett
                    put("luke", "1_19"); // Luke Skywalker
                    put("tatooine", "1_127"); // Tatooine
                    put("corvette", "1_140"); // Corellian Corvette
                }},
                new HashMap<>() {{
                    put("devastator", "1_301"); // Devastator
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void RedSquadron6StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Red Squadron 6", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(4, card.getManeuver(), scn.epsilon);
        assertEquals(5, card.getHyperspeed(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EPISODE_VII);
            add(Icon.NAV_COMPUTER);
            add(Icon.RESISTANCE);
            add(Icon.SCOMP_LINK);
            add(Icon.STARSHIP);
            add(Icon.VIRTUAL_SET_8);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.RED_SQUADRON);
        }});
    }

    private int GetAttritionAgainstDS(String pilot) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("card"), scn.GetLSCard("corvette"), scn.GetDSCard("devastator"));
        scn.BoardAsPilot(scn.GetLSCard("card"), scn.GetLSCard(pilot));
        scn.BoardAsPilot(scn.GetLSCard("corvette"), scn.GetLSCard("luke"));
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.DS, scn.GetLSCard("tatooine"));
        scn.PrepareLSDestiny(3);
        scn.SkipToEndOfPowerSegment(true);
        return (int) scn.game().getGameState().getBattleState().getAttritionTotal(scn.game(), VirtualTableScenario.DS);
    }

    @Test
    public void RedSquadron6AddsOneToAttritionAgainstOpponentWhileElloAstyPiloting() {
        assertEquals(3, GetAttritionAgainstDS("nett"));
        assertEquals(3 + 1, GetAttritionAgainstDS("ello"));
    }
}
