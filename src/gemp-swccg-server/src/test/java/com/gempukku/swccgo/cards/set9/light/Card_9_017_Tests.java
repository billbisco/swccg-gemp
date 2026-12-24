package com.gempukku.swccgo.cards.set9.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_9_017_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("pilot", "9_17");
                    put("green1", "9_71");
                    put("gold5", "1_142");
                }},
                new HashMap<>() {{
                    put("destroyer", "1_302");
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
    public void GreenSquadronPilotStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("pilot").getBlueprint();

        assertEquals("Green Squadron Pilot", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.RESTRICTED_3, card.getUniqueness());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.DEATH_STAR_II);
            add(Icon.PILOT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GREEN_SQUADRON);
        }});
    }

    private void Board(VirtualTableScenario scn, PhysicalCardImpl starship) {
        var pilot = scn.GetLSCard("pilot");
        var destroyer = scn.GetDSCard("destroyer");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), starship, destroyer);
        scn.BoardAsPilot(starship, pilot);
    }

    @Test
    public void GreenSquadronPilotPilotingAWingAddsPowerAndForfeitAndDrawsBattleDestiny() {
        var scn = GetScenario();
        //test1: +2 power; forfeit +2
        //test2: one battle destiny with ability 2
        var pilot = scn.GetLSCard("pilot");
        var green1 = scn.GetLSCard("green1");

        Board(scn, green1);
        assertEquals(5, scn.GetPower(green1)); //test1
        assertEquals(5, scn.GetForfeit(pilot));
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetLSStartingLocation());
        assertEquals(1, scn.GetLSBattleDestinyCount()); //test2
    }

    @Test
    public void GreenSquadronPilotPilotingOtherStarfighterAddsOnlyPower() {
        var scn = GetScenario();
        var pilot = scn.GetLSCard("pilot");
        var gold5 = scn.GetLSCard("gold5");

        Board(scn, gold5);
        assertEquals(4, scn.GetPower(gold5));
        assertEquals(3, scn.GetForfeit(pilot));
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetLSStartingLocation());
        assertEquals(0, scn.GetLSBattleDestinyCount());
    }
}
