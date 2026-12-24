package com.gempukku.swccgo.cards.set211.dark;

import java.util.ArrayList;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_211_004_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
            new HashMap<>() {{
                put("corvette", "1_140");
                put("han", "1_11");
            }},
            new HashMap<>() {{
                put("poldin", "211_4");
                put("tie", "209_52");
            }},
            10,
            10,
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
    public void LtPoldinLehuseDestinyAgainstCapitalResolvesWhenDestinyDrawFails() {
        //test1: the action resolves with no Reserve Deck to draw from
        //test2: the battle continues
        var scn = GetScenario();

        var poldin = scn.GetDSCard("poldin");
        var tie = scn.GetDSCard("tie");
        var corvette = scn.GetLSCard("corvette");
        var han = scn.GetLSCard("han");
        var system = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(system, tie, corvette);
        scn.BoardAsPilot(tie, poldin);
        scn.BoardAsPilot(corvette, han);

        scn.DSStartBattleAndSkipToWeaponsSegment(system);
        while (scn.GetDSReserveDeckCount() > 0)
            scn.MoveCardsToTopOfDSUsedPile(scn.GetTopOfDSReserveDeck());

        assertTrue(scn.DSCardActionAvailable(poldin, "Draw destiny against opponent's capital"));
        scn.DSUseCardAction(poldin, "Draw destiny against opponent's capital");
        scn.DSChooseCard(system);
        scn.DSChooseCard(corvette);
        scn.PassAllResponses();

        assertTrue(scn.IsActiveBattle()); //test1 //test2
        assertTrue(scn.AwaitingLSWeaponsSegmentActions()); //test2
    }

    private void TargetCorvetteWithDestiny(VirtualTableScenario scn, int destiny) {
        var poldin = scn.GetDSCard("poldin");
        var tie = scn.GetDSCard("tie");
        var corvette = scn.GetLSCard("corvette");
        var system = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(system, tie, corvette);
        scn.BoardAsPilot(tie, poldin);
        scn.BoardAsPilot(corvette, scn.GetLSCard("han"));

        scn.DSStartBattleAndSkipToWeaponsSegment(system);
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(poldin, "Draw destiny against opponent's capital");
        scn.DSChooseCard(system);
        scn.DSChooseCard(corvette);
        scn.PassAllResponses();
    }

    @Test
    public void LtPoldinLehuseMakesPilotForfeitZeroForRemainderOfBattleOnly() {
        //test1: forfeit = 0 during the battle
        //test2: printed forfeit after the battle, still in the same turn
        var scn = GetScenario();
        var han = scn.GetLSCard("han");
        TargetCorvetteWithDestiny(scn, 3);

        assertTrue(scn.IsActiveBattle());
        assertEquals(0, scn.GetForfeit(han)); //test1

        scn.SkipToDamageSegment();
        scn.DSPayRemainingBattleDamageFromReserveDeck();
        scn.PassDamageSegmentActions();
        scn.PassAllResponses();

        assertFalse(scn.IsActiveBattle());
        assertEquals(Phase.BATTLE, scn.GetCurrentPhase());
        assertEquals(6, scn.GetForfeit(han)); //test2
    }

    @Test
    public void LtPoldinLehuseDoesNothingIfDestinyIsTwo() {
        var scn = GetScenario();
        TargetCorvetteWithDestiny(scn, 2);
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertEquals(6, scn.GetForfeit(scn.GetLSCard("han")));
    }

    @Test
    public void LtPoldinLehuseStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("poldin").getBlueprint();

        assertEquals("Lt. Poldin Lehuse", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.FIRST_ORDER);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.PILOT);
            add(Icon.EPISODE_VII);
            add(Icon.FIRST_ORDER);
            add(Icon.VIRTUAL_SET_11);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }
}
