package com.gempukku.swccgo.cards.set12.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_12_136_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("han", "1_11");
                    put("chewie", "2_3");
                }},
                new HashMap<>() {{
                    put("tricks", "12_136");
                    put("stormtrooper", "1_194");
                    put("trooper2", "1_194");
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
    public void MindTricksDontWorkOnMeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("tricks").getBlueprint();

        assertEquals("Mind Tricks Don't Work On Me", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private void LoseBattle(VirtualTableScenario scn, String initiator) {
        var luke = scn.GetLSCard("luke");
        var han = scn.GetLSCard("han");
        var chewie = scn.GetLSCard("chewie");
        var tricks = scn.GetDSCard("tricks");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(tricks);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), stormtrooper, luke, han, chewie);
        scn.StartBattleAndSkipToWeaponsSegment(initiator, scn.GetDSStartingLocation());
        scn.SkipToDamageSegment(false);
    }

    @Test
    public void MindTricksDontWorkOnMeDeploysOnTableForThreeForceAndIsImmuneToAlter() {
        var scn = GetScenario();
        var tricks = scn.GetDSCard("tricks");

        scn.StartGame();
        scn.MoveCardsToDSHand(tricks);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(tricks);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, tricks);
        assertEquals(force - 3, scn.GetDSForcePileCount());
        assertTrue(tricks.getBlueprint().isImmuneToCardTitle(Title.Alter));
    }

    @Test
    public void MindTricksDontWorkOnMeCancelsRemainingBattleDamageWhenYouHaveNoCardsLeftToForfeit() {
        var scn = GetScenario();
        //test1: not while a card may still be forfeited
        //test2: the damage is gone and the Effect is out of play
        var tricks = scn.GetDSCard("tricks");
        var stormtrooper = scn.GetDSCard("stormtrooper");

        LoseBattle(scn, scn.LS);
        int life = scn.GetDSLifeForceRemaining();
        scn.DSExpectDecision("Choose Force to lose or a card from battle to forfeit"); //test1
        scn.DSChooseCard(stormtrooper);
        scn.PassResponses("FORFEITED");
        scn.DSUseCardAction(tricks, "Cancel all remaining battle damage");
        scn.PassAllResponses();
        assertInZone(Zone.OUT_OF_PLAY, tricks); //test2
        assertEquals(life, scn.GetDSLifeForceRemaining());
        assertFalse(scn.IsActiveBattle());
    }

    @Test
    public void MindTricksDontWorkOnMeCannotBeUsedInBattleYouInitiated() {
        var scn = GetScenario();
        var tricks = scn.GetDSCard("tricks");
        var stormtrooper = scn.GetDSCard("stormtrooper");

        LoseBattle(scn, scn.DS);
        scn.DSPayBattleDamageFromCardInPlay(stormtrooper);
        assertTrue(scn.AwaitingDSBattleDamagePayment());
        assertTrue(scn.GetUnpaidDSBattleDamage() > 0);
        assertInZone(Zone.SIDE_OF_TABLE, tricks);
    }
}
