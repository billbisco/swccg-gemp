package com.gempukku.swccgo.cards.set8.dark;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/** AT-ST Pilot */
public class Card_8_091_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("atst", "8_166"); // Endor: Landing Platform (Docking Bay)
                    put("atat", "3_155"); // Blizzard 2
                    put("scout", "3_156"); // Blizzard Scout 1
                    put("p2", "8_91"); // AT-ST Pilot
                    put("card", "8_91"); // AT-ST Pilot
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ATSTPilotStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("AT-ST Pilot", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.RESTRICTED_3, card.getUniqueness());
        assertEquals(3, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(1, card.getPower(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getAbility(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getForfeit(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.IMPERIAL);
            add(Icon.PILOT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
        }});
    }

    /** Tempest Scout / Blizzard Scout: his vehicle against Luke. */
    private VirtualTableScenario GetBattle(boolean piloting) {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("scout"), scn.GetLSCard("luke"));
        if (piloting)
            scn.BoardAsPilot(scn.GetDSCard("scout"), scn.GetDSCard("card"));
        else
            scn.MoveCardsToLocation(site, scn.GetDSCard("card"));
        return scn;
    }

    @Test
    public void ATSTPilotAddsTwoToPowerAndDrawsABattleDestinyPilotingAnAtSt() {
        var scn = GetBattle(true);
        assertEquals(3 + 2, scn.GetPower(scn.GetDSCard("scout")));
        assertEquals(3, scn.GetForfeit(scn.GetDSCard("card")));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertEquals(1, scn.GetDSBattleDestinyCount());
        assertEquals(4, scn.GetForfeit(scn.GetDSCard("card")));
        scn.PassWeaponsSegmentActions();
        scn.PrepareDSDestiny(3);
        scn.SkipToDamageSegment(true);
        assertEquals(3 + 1, scn.GetUnpaidLSAttrition());
        var walking = GetBattle(false);
        walking.SkipToPhase(Phase.BATTLE);
        walking.DSInitiateBattle(walking.GetDSStartingLocation());
        walking.PassAllResponses();
        assertEquals(0, walking.GetDSBattleDestinyCount());
        assertEquals(3, walking.GetForfeit(walking.GetDSCard("card")));
    }
}
