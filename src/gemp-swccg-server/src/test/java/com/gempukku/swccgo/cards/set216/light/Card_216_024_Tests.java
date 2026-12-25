package com.gempukku.swccgo.cards.set216.light;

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

/** Communing */
public class Card_216_024_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "216_24"); // Communing
                    put("kenobi", "216_36"); // Master Kenobi
                    put("obi", "1_21"); // Obi-Wan Kenobi
                    put("luke", "1_19"); // Luke Skywalker
                    put("rey", "204_9"); // Rey
                    put("used", "1_28"); // Rebel Trooper
                    put("x1", "1_146"); // X-wing
                    put("x2", "2_3"); // Chewbacca
                    put("x3", "1_11"); // Han Solo
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void CommuningStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Communing", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EPIC_EVENT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EPIC_EVENT);
            add(Icon.EPISODE_I);
            add(Icon.VIRTUAL_SET_16);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario GetCommuning(int jedi) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("card"));
        if (jedi > 0)
            scn.StackCardsOn(scn.GetLSCard("card"), scn.GetLSCard("kenobi"));
        if (jedi > 1)
            scn.StackCardsOn(scn.GetLSCard("card"), scn.GetLSCard("obi"));
        return scn;
    }

    @Test
    public void CommuningJediAboutToBeLostFromTableMayBeStackedHere() {
        var scn = GetCommuning(0);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("obi"), scn.GetDSCard("vader"));
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.DS, scn.GetDSStartingLocation());
        scn.PrepareLSDestiny(0);
        scn.PrepareDSDestiny(0);
        scn.SkipToDamageSegment(true);
        scn.LSChooseCard(scn.GetLSCard("obi"));
        while (!scn.LSAnyDecisionsAvailable() || !scn.LSCardActionAvailable(scn.GetLSCard("card"), "Stack"))
            scn.PlayerPass(scn.GetDecidingPlayer());
        scn.LSUseCardAction(scn.GetLSCard("card"), "Stack");
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(scn.GetLSCard("card"), scn.GetLSCard("obi")));
        assertTrue(scn.game().getModifiersQuerying().isCommuning(scn.gameState(), scn.GetLSCard("obi")));
    }

    private float GetGeneration(int jedi) {
        var scn = GetCommuning(jedi);
        return scn.game().getModifiersQuerying().getTotalForceGeneration(scn.gameState(), VirtualTableScenario.LS);
    }

    @Test
    public void CommuningAddsOneToTotalForceGenerationForEachJediCommuning() {
        assertEquals(GetGeneration(0) + 1, GetGeneration(1), 0.001);
        assertEquals(GetGeneration(0) + 2, GetGeneration(2), 0.001);
    }

    @Test
    public void CommuningOncePerTurnMayPeekAtTopCardsOfLostPileAndMoveOneToBottom() {
        var scn = GetCommuning(2);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("x1"), scn.GetLSCard("x2"), scn.GetLSCard("x3"));
        scn.LSUseCardAction(scn.GetLSCard("card"), "Peek at top 2 cards");
        scn.LSChooseCard(scn.GetLSCard("x3"));
        scn.PassAllResponses();
        assertEquals(2, scn.LSGetSelectableCount());
        scn.LSChooseCard(scn.GetLSCard("x3"));
        scn.PassAllResponses();
        assertEquals(scn.GetLSCard("x2"), scn.GetTopOfLSLostPile());
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
    }

    @Test
    public void CommuningMayNotDeployJediWithCommuningInGameText() {
        var scn = GetCommuning(0);
        scn.MoveCardsToLSHand(scn.GetLSCard("kenobi"), scn.GetLSCard("obi"));
        scn.SkipToLSTurn();
        scn.LSActivateForceCheat(12);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.LSDeployAvailable(scn.GetLSCard("kenobi")));
        assertTrue(scn.LSDeployAvailable(scn.GetLSCard("obi")));
    }

    private boolean MaySearchUsedPile(boolean communing) {
        var scn = GetScenario();
        scn.StartGame();
        if (communing)
            scn.MoveCardsToLSSideOfTable(scn.GetLSCard("card"));
        scn.MoveCardsToLSHand(scn.GetLSCard("rey"));
        scn.MoveCardsToTopOfLSUsedPile(scn.GetLSCard("used"));
        scn.SkipToLSTurn();
        scn.LSActivateForceCheat(12);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfLSUsedPile(scn.GetLSCard("used"));
        scn.LSDeployCard(scn.GetLSCard("rey"));
        scn.LSChooseCard(scn.GetDSStartingLocation());
        while (!scn.AwaitingDSDeployPhaseActions() && !(scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(scn.GetLSCard("rey"))))
            scn.PlayerPass(scn.GetDecidingPlayer());
        return scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(scn.GetLSCard("rey"));
    }

    @Test
    public void CommuningMayNotSearchYourUsedPile() {
        assertTrue(MaySearchUsedPile(false));
        assertFalse(MaySearchUsedPile(true));
    }

    @Test
    public void CommuningDeploysOnlyAtStartOfGame() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSDeployAvailable(scn.GetLSCard("card")));
    }
}
