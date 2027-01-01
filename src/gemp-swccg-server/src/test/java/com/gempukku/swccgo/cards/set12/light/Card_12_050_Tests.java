package com.gempukku.swccgo.cards.set12.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_12_050_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("leaving", "12_50");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("tarkin", "1_179");
                    put("alter", "1_234");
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
    public void WereLeavingStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("leaving").getBlueprint();

        assertEquals("We're Leaving", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CORUSCANT);
            add(Icon.EFFECT);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void WereLeavingDeploysOnTableForThreeForce() {
        var scn = GetScenario();
        var leaving = scn.GetLSCard("leaving");

        scn.StartGame();
        scn.MoveCardsToLSHand(leaving);
        scn.EnsureLSForcePile(5);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(leaving);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, leaving);
        assertEquals(force - 3, scn.GetLSForcePileCount());
    }

    /** Dark Side battles a lone Rebel Trooper, who is forfeited; battle damage remains. */
    private void BattleAndForfeitTrooper(VirtualTableScenario scn) {
        var leaving = scn.GetLSCard("leaving");
        var trooper = scn.GetLSCard("trooper");
        var vader = scn.GetDSCard("vader");
        var tarkin = scn.GetDSCard("tarkin");
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLSSideOfTable(leaving);
        scn.MoveCardsToLocation(dsLocation, vader, tarkin, trooper);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(dsLocation);
        scn.SkipToDamageSegment(false);
        assertTrue(scn.AwaitingLSBattleDamagePayment());
        scn.LSChooseCard(trooper);
        scn.PassResponses("FORFEITED_TO_LOST_PILE_FROM_TABLE");
        assertTrue(scn.GetUnpaidLSBattleDamage() > 0);
    }

    @Test
    public void WereLeavingMayCancelRemainingBattleDamageWhenNoCardsAreLeftToForfeit() {
        var scn = GetScenario();
        //test1: out of play, and nothing more to pay
        var leaving = scn.GetLSCard("leaving");

        scn.StartGame();
        BattleAndForfeitTrooper(scn);
        int lost = scn.GetLSLostPileCount();
        scn.LSUseCardAction(leaving);
        scn.PassAllResponses();
        assertInZone(Zone.OUT_OF_PLAY, leaving); //test1
        assertEquals(lost, scn.GetLSLostPileCount());
        assertFalse(scn.AwaitingLSBattleDamagePayment());
    }

    @Test
    public void WereLeavingMayDeclineToCancelBattleDamage() {
        var scn = GetScenario();
        var leaving = scn.GetLSCard("leaving");

        scn.StartGame();
        BattleAndForfeitTrooper(scn);
        scn.LSPass();
        assertTrue(scn.AwaitingLSBattleDamagePayment());
        assertInZone(Zone.SIDE_OF_TABLE, leaving);
    }

    @Test
    public void WereLeavingMayNotCancelBattleDamageInBattleYouInitiated() {
        var scn = GetScenario();
        var leaving = scn.GetLSCard("leaving");
        var trooper = scn.GetLSCard("trooper");
        var vader = scn.GetDSCard("vader");
        var tarkin = scn.GetDSCard("tarkin");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLSSideOfTable(leaving);
        scn.MoveCardsToLocation(dsLocation, vader, tarkin, trooper);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(dsLocation);
        scn.SkipToDamageSegment(false);
        scn.LSChooseCard(trooper);
        scn.PassAllResponses();
        assertTrue(scn.AwaitingLSBattleDamagePayment());
    }

    @Test
    public void WereLeavingIsImmuneToAlter() {
        var scn = GetScenario();
        var leaving = scn.GetLSCard("leaving");
        var vader = scn.GetDSCard("vader");
        var alter = scn.GetDSCard("alter");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLSSideOfTable(leaving);
        scn.MoveCardsToDSHand(alter);
        scn.MoveCardsToLocation(dsLocation, vader);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(alter));
    }
}
