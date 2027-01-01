package com.gempukku.swccgo.cards.set601.dark;

import com.gempukku.swccgo.common.CardType;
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

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** DS-61-5 (Legacy Block 7.1, 1271_3 / 601_182); latest text. */
public class Card_601_182_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                    put("xwing2", "1_146");
                }},
                new HashMap<>() {{
                    put("ds615", "601_182");
                    put("black5", "200_128");
                    put("black3", "1_300");
                    put("ds613", "1_174");
                    put("vader", "1_168");
                }},
                20,
                20,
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
    public void DS615StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("ds615").getBlueprint();
        
        assertEquals("DS-61-5", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.PILOT);
            add(Icon.DEATH_STAR_II);
            add(Icon.IMPERIAL);
            add(Icon.LEGACY_BLOCK_7);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BLACK_SQUADRON);
        }});
    }

    @Test
    public void DS615ShowsTheLatestText() {
        assertEquals("[Pilot] 2, 3: Black 5. While piloting Black 5, it is maneuver +1 and he draws one battle destiny if not able to otherwise. If at opponent's system, instead of Force draining here, may take any one card into hand from Force Pile; reshuffle.", GetScenario().GetDSCard("ds615").getBlueprint().getGameText());
    }

    private VirtualTableScenario PilotingAt(String ship, boolean opponentsSystem) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(opponentsSystem ? scn.GetLSStartingLocation() : scn.GetDSStartingLocation(), scn.GetDSCard(ship));
        scn.BoardAsPilot(scn.GetDSCard(ship), scn.GetDSCard("ds615"));
        return scn;
    }

    @Test
    public void DS615Adds3ToPowerAnd1ToManeuverOfBlack5And2ToPowerOfAnythingElse() {
        //test1: Black 5: power 2 + 3, maneuver 4 + 1, matching pilot
        //test2: Black 3: power 1 + 2, maneuver 3
        var scn = PilotingAt("black5", true);
        var black5 = scn.GetDSCard("black5");
        assertEquals(5, scn.GetPower(black5)); //test1
        assertEquals(5, scn.GetManeuver(black5)); //test1
        assertTrue(scn.IsMatchingPilot(black5, scn.GetDSCard("ds615"))); //test1

        scn = PilotingAt("black3", true);
        assertEquals(3, scn.GetPower(scn.GetDSCard("black3"))); //test2
        assertEquals(3, scn.GetManeuver(scn.GetDSCard("black3"))); //test2
    }

    private int BattleDestinyPiloting(String ship) {
        var scn = PilotingAt(ship, true);
        var system = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(system, scn.GetLSCard("xwing"), scn.GetLSCard("xwing2"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(system);
        scn.PrepareDSDestiny(4);
        scn.SkipToDamageSegment(true);
        return scn.GetDSTotalDestiny();
    }

    @Test
    public void DS615DrawsOneBattleDestinyOnlyWhilePilotingBlack5() {
        assertEquals(4, BattleDestinyPiloting("black5"));
        assertEquals(0, BattleDestinyPiloting("black3"));
    }

    @Test
    public void DS615MayTakeAnyCardFromForcePileInsteadOfForceDrainingAtOpponentsSystem() {
        //test1: any card of Force Pile goes to hand
        //test2: no Force drain there afterwards
        //test3: not at your own system
        var scn = PilotingAt("black5", true);
        var ds615 = scn.GetDSCard("ds615");
        var vader = scn.GetDSCard("vader");
        var system = scn.GetLSStartingLocation();
        scn.MoveCardsToTopOfDSForcePile(vader, scn.GetDSFiller(1));
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.DSForceDrainAvailable(system)); //test2
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(ds615, "Take card into hand from Force Pile");
        scn.PassAllResponses();
        assertEquals(force, scn.DSGetSelectableCount()); //test1
        scn.DSChooseCard(vader);
        scn.PassAllResponses();
        assertInHand(vader); //test1
        assertEquals(force - 1, scn.GetDSForcePileCount()); //test1
        scn.LSPass();
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSForceDrainAvailable(system)); //test2
        assertFalse(scn.DSCardActionAvailable(ds615)); //test2

        scn = PilotingAt("black5", false);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("ds615"))); //test3
    }
}
