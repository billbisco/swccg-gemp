package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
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
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_7_254_Tests {
    /** The printing under test; other printings that play the same run these tests too. */
    protected String CardId() {
        return "7_254";
    }

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("corvette", "1_140");
                    put("tantive", "2_73");
                    put("goldLeader", "103_1");
                }},
                new HashMap<>() {{
                    put("inRange", CardId());
                    put("devastator", "1_301");
                    put("beam", "2_115");
                    put("tatooine", "1_289");
                }},
                20,
                20,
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
    public void InRangeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("inRange").getBlueprint();

        assertEquals("In Range", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void InRangeUsesTractorBeamForFreeDuringWeaponsSegmentAndCaptures() {
        var scn = GetScenario();
        var corvette = scn.GetLSCard("corvette");
        var inRange = scn.GetDSCard("inRange");
        var devastator = scn.GetDSCard("devastator");
        var beam = scn.GetDSCard("beam");
        var tatooine = scn.GetDSCard("tatooine");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, devastator, corvette);
        scn.AttachCardsTo(devastator, beam);
        scn.MoveCardsToDSHand(inRange);
        scn.DSStartBattleAndSkipToWeaponsSegment(tatooine);
        int force = scn.GetDSForcePileCount();
        scn.PrepareDSDestiny(5);
        scn.DSPlayCard(inRange);
        scn.DSChooseCard(beam);
        scn.DSChooseCard(corvette);
        scn.PassAllResponses();
        assertTrue(corvette.isStolen());
        assertEquals(force, scn.GetDSForcePileCount());
    }

    @Test
    public void InRangeDoesNotAddToDestinyAgainstNonUniqueStarshipAndReducesPowerIfNotCaptured() {
        var scn = GetScenario();
        var corvette = scn.GetLSCard("corvette");
        var inRange = scn.GetDSCard("inRange");
        var devastator = scn.GetDSCard("devastator");
        var beam = scn.GetDSCard("beam");
        var tatooine = scn.GetDSCard("tatooine");

        scn.StartGame();
        //test1: 4 is not more than the Corvette's defense value of 4
        //test2: power -3 until the end of the battle only
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, devastator, corvette);
        scn.AttachCardsTo(devastator, beam);
        scn.MoveCardsToDSHand(inRange);
        scn.DSStartBattleAndSkipToWeaponsSegment(tatooine);
        scn.PrepareDSDestiny(4);
        scn.DSPlayCard(inRange);
        scn.DSChooseCard(beam);
        scn.DSChooseCard(corvette);
        scn.PassAllResponses();
        assertFalse(corvette.isStolen()); //test1
        assertEquals(2, scn.GetPower(corvette)); //test2
        scn.SkipToDamageSegment(false);
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.SkipToPhase(Phase.MOVE);
        assertEquals(5, scn.GetPower(corvette)); //test2
    }

    @Test
    public void InRangeAddsTwoToDestinyAgainstUniqueStarship() {
        var scn = GetScenario();
        var tantive = scn.GetLSCard("tantive");
        var inRange = scn.GetDSCard("inRange");
        var devastator = scn.GetDSCard("devastator");
        var beam = scn.GetDSCard("beam");
        var tatooine = scn.GetDSCard("tatooine");

        scn.StartGame();
        //test1: 3 + 2 is more than Tantive IV's defense value of 4
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, devastator, tantive);
        scn.AttachCardsTo(devastator, beam);
        scn.MoveCardsToDSHand(inRange);
        scn.DSStartBattleAndSkipToWeaponsSegment(tatooine);
        scn.PrepareDSDestiny(3);
        scn.DSPlayCard(inRange);
        scn.DSChooseCard(beam);
        scn.DSChooseCard(tantive);
        scn.PassAllResponses();
        assertTrue(tantive.isStolen()); //test1
    }

    @Test
    public void InRangeReducesManeuverAndPowerOfStarshipNotCaptured() {
        var scn = GetScenario();
        var goldLeader = scn.GetLSCard("goldLeader");
        var inRange = scn.GetDSCard("inRange");
        var devastator = scn.GetDSCard("devastator");
        var beam = scn.GetDSCard("beam");
        var tatooine = scn.GetDSCard("tatooine");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, devastator, goldLeader);
        scn.AttachCardsTo(devastator, beam);
        scn.MoveCardsToDSHand(inRange);
        int power = scn.GetPower(goldLeader);
        int maneuver = scn.GetManeuver(goldLeader);
        scn.DSStartBattleAndSkipToWeaponsSegment(tatooine);
        scn.PrepareDSDestiny(0);
        scn.DSPlayCard(inRange);
        scn.DSChooseCard(beam);
        scn.DSChooseCard(goldLeader);
        scn.PassAllResponses();
        assertFalse(goldLeader.isStolen());
        assertEquals(Math.max(0, power - 3), scn.GetPower(goldLeader));
        assertEquals(maneuver - 3, scn.GetManeuver(goldLeader));
    }
}
