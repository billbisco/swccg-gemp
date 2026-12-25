package com.gempukku.swccgo.cards.set4.dark;

import com.gempukku.swccgo.filters.Filters;

import com.gempukku.swccgo.common.JediTestStatus;

import com.gempukku.swccgo.common.TargetId;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Failure At The Cave */
public class Card_4_120_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("test", "4_77"); // Great Warrior
                    put("test2", "4_79"); // Size Matters Not
                    put("yoda", "4_2"); // Yoda
                    put("luke", "1_19"); // Luke Skywalker
                    put("leia", "1_17"); // Leia Organa
                }},
                new HashMap<>() {{
                    put("card", "4_120"); // Failure At The Cave
                    put("cave", "4_158"); // Dagobah: Cave
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void FailureAtTheCaveStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Failure At The Cave", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.UTINNI, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.DAGOBAH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.UTINNI_EFFECT_THAT_RETRIEVES_FORCE);
        }});
    }

    /** Luke is the apprentice in Great Warrior at the Cave, and Dark Side has deployed Failure At The Cave targeting him. */
    private VirtualTableScenario GetEffectDeployed() {
        var scn = GetScenario();
        scn.StartGame();
        var cave = scn.GetDSCard("cave");
        scn.MoveLocationToTable(cave);
        scn.MoveCardsToLocation(cave, scn.GetLSCard("yoda"));
        scn.LSActivateForceCheat(8);
        scn.MoveCardsToLSHand(scn.GetLSCard("test"), scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        DeployJediTest(scn, scn.GetLSCard("test"), scn.GetLSCard("luke"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("card"));
        if (scn.DSHasCardChoiceAvailable(cave)) scn.DSChooseCard(cave);
        if (scn.DSHasCardChoiceAvailable(scn.GetLSCard("luke"))) scn.DSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(cave, scn.GetDSCard("card")));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSFiller(1), scn.GetDSFiller(2), scn.GetDSFiller(3));
        return scn;
    }

    private void DeployJediTest(VirtualTableScenario scn, PhysicalCardImpl jediTest, PhysicalCardImpl apprentice) {
        scn.LSDeployCard(jediTest);
        scn.LSChooseCard(scn.GetDSCard("cave"));
        scn.LSChooseCard(scn.GetLSCard("yoda"));
        scn.LSChooseCard(apprentice);
        scn.PassAllResponses();
        if (scn.LSHasCardChoiceAvailable(apprentice)) scn.LSChooseCard(apprentice);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("cave"), jediTest));
    }

    /** Light Side draws the given destiny during Dark Side's battle phase. */
    private VirtualTableScenario GetDestinyDrawn(int destiny) {
        var scn = GetEffectDeployed();
        scn.SkipToPhase(Phase.BATTLE);
        scn.PrepareLSDestiny(destiny);
        scn.DSPass();
        scn.LSUseCardAction(scn.GetDSCard("card"), "Draw destiny");
        scn.PassAllResponses();
        return scn;
    }
    @Test
    public void FailureAtTheCaveSuspendsJediTestGameText() {
        var scn = GetEffectDeployed();
        assertTrue(scn.game().getModifiersQuerying().isGameTextCanceled(scn.gameState(), scn.GetLSCard("test")));
    }
    @Test
    public void FailureAtTheCaveRetrievesTwoForceWhenDestinyIsLessThanFour() {
        var scn = GetDestinyDrawn(3);
        assertEquals(3 - 2, scn.GetDSLostPileCount());
        assertAtLocation(scn.GetDSCard("cave"), scn.GetLSCard("luke"));
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("cave"), scn.GetDSCard("card")));
    }
    @Test
    public void FailureAtTheCaveAlsoLosesTargetWhenDestinyIsZero() {
        var scn = GetDestinyDrawn(0);
        assertEquals(3 - 2, scn.GetDSLostPileCount());
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("luke"));
    }
    @Test
    public void FailureAtTheCaveIsCanceledWhenDestinyIsFour() {
        var scn = GetDestinyDrawn(4);
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("card"));
        assertEquals(3 + 1, scn.GetDSLostPileCount());
    }
    @Test
    public void FailureAtTheCaveMakesOpponentDrawDestinyAtEndOfEachBattlePhase() {
        var scn = GetEffectDeployed();
        scn.SkipToPhase(Phase.BATTLE);
        scn.PrepareLSDestiny(1);
        scn.SkipToPhase(Phase.MOVE);
        assertEquals(3 - 2, scn.GetDSLostPileCount());
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSFiller(4), scn.GetDSFiller(5), scn.GetDSFiller(6));
        scn.SkipToLSTurn(Phase.BATTLE);
        int lost = scn.GetDSLostPileCount();
        scn.PrepareLSDestiny(1);
        scn.SkipToPhase(Phase.MOVE);
        assertEquals(lost - 2, scn.GetDSLostPileCount());
    }
    @Test
    public void FailureAtTheCaveDoesNothingWhileTargetIsNotPresent() {
        var scn = GetEffectDeployed();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetDSCard("card")));
        scn.SkipToPhase(Phase.MOVE);
        assertEquals(3, scn.GetDSLostPileCount());
    }
    @Test
    public void FailureAtTheCaveMayNotDeployWithoutApprenticeOnDagobah() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("cave"));
        scn.MoveCardsToLocation(scn.GetDSCard("cave"), scn.GetLSCard("luke"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSDeployAvailable(scn.GetDSCard("card")));
    }

    @Test
    public void FailureAtTheCaveSuspendsGameTextOfJediTestWithAnotherApprentice() {
        var scn = GetEffectDeployed();
        var test2 = scn.GetLSCard("test2");
        var leia = scn.GetLSCard("leia");
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), leia);
        scn.AttachCardsTo(leia, test2);
        test2.setTargetedCard(TargetId.JEDI_TEST_APPRENTICE, null, leia, Filters.sameCardId(leia));
        test2.setJediTestStatus(JediTestStatus.COMPLETED);
        scn.SkipToPhase(Phase.BATTLE);
        assertTrue(scn.game().getModifiersQuerying().isGameTextCanceled(scn.gameState(), scn.GetLSCard("test")));
        assertTrue(scn.game().getModifiersQuerying().isGameTextCanceled(scn.gameState(), test2));
    }
}
