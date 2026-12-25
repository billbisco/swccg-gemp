package com.gempukku.swccgo.cards.set215.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_215_002_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("loss", "215_2");
                    put("leia", "1_17");
                    put("trooper", "1_28");
                    put("path", "10_19");
                    put("control", "1_123");
                    put("trooper2", "1_28");
                }},
                new HashMap<>() {{
                    put("core", "1_283");
                    put("stormtrooper", "1_194");
                    put("corridor", "1_284");
                    put("vader", "1_168");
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
    public void APowerLossStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("loss").getBlueprint();

        assertEquals("A Power Loss", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_15, card.getExpansionSet());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EPIC_EVENT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_15);
            add(Icon.EPIC_EVENT);
            add(Icon.A_NEW_HOPE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void APowerLossDeploysOnCentralCore() {
        var scn = GetScenario();
        var loss = scn.GetLSCard("loss");
        var core = scn.GetDSCard("core");
        scn.StartGame();
        scn.MoveLocationToTable(core);
        scn.MoveCardsToLSHand(loss);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPlayCard(loss);
        scn.LSChooseCard(core);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(core, loss));
    }

    @Test
    public void APowerLossOpponentMayStackTwoCardsFromHandOncePerGame() {
        var scn = GetScenario();
        var loss = scn.GetLSCard("loss");
        var core = scn.GetDSCard("core");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var corridor = scn.GetDSCard("corridor");
        var vader = scn.GetDSCard("vader");
        scn.StartGame();
        scn.MoveLocationToTable(core);
        scn.AttachCardsTo(core, loss);
        scn.MoveCardsToDSHand(stormtrooper, corridor, vader);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(loss, "Stack cards from hand");
        scn.PassAllResponses();
        scn.DSChooseCard(stormtrooper);
        scn.PassAllResponses();
        scn.DSChooseCard(corridor);
        scn.PassAllResponses();
        assertFalse(scn.DSHasCardChoiceAvailable(vader));
        assertTrue(scn.IsStackedOn(loss, stormtrooper));
        assertTrue(scn.IsStackedOn(loss, corridor));
        scn.SkipToDSTurn(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(loss));
    }

    /** What Leia uses to move by landspeed from one Death Star site to the next. */
    private int LeiaMoveCost(boolean cardStacked) {
        var scn = GetScenario();
        var loss = scn.GetLSCard("loss");
        var leia = scn.GetLSCard("leia");
        var core = scn.GetDSCard("core");
        var corridor = scn.GetDSCard("corridor");
        var vader = scn.GetDSCard("vader");
        scn.StartGame();
        scn.MoveLocationToTable(core);
        scn.MoveLocationToTable(corridor);
        scn.AttachCardsTo(core, loss);
        if (cardStacked) scn.StackCardsFaceDownOn(loss, vader);
        scn.MoveCardsToLocation(corridor, leia);
        scn.SkipToLSTurn(Phase.MOVE);
        int force = scn.GetLSForcePileCount();
        scn.LSMoveCard(leia, core);
        scn.PassAllResponses();
        assertAtLocation(core, leia);
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void APowerLossLeiaMovesForFreeWhileNoCardsStacked() {
        assertEquals(0, LeiaMoveCost(false));
        assertEquals(1, LeiaMoveCost(true));
    }

    @Test
    public void APowerLossPlacesStackedCardInLostPileWhenForceDrainInitiatedHere() {
        var scn = GetScenario();
        var loss = scn.GetLSCard("loss");
        var trooper = scn.GetLSCard("trooper");
        var core = scn.GetDSCard("core");
        var vader = scn.GetDSCard("vader");
        scn.StartGame();
        scn.MoveLocationToTable(core);
        scn.AttachCardsTo(core, loss);
        scn.StackCardsFaceDownOn(loss, vader);
        scn.MoveCardsToLocation(core, trooper);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(core);
        scn.PassAllResponses();
        assertFalse(scn.IsStackedOn(loss, vader));
        assertInZone(Zone.LOST_PILE, vader);
    }

    @Test
    public void APowerLossShutsDownPowerWhenOccupyingCoreAndAnotherSiteWithNoCardsStacked() {
        var scn = GetScenario();
        var loss = scn.GetLSCard("loss");
        var trooper = scn.GetLSCard("trooper");
        var trooper2 = scn.GetLSCard("trooper2");
        var core = scn.GetDSCard("core");
        var corridor = scn.GetDSCard("corridor");
        var vader = scn.GetDSCard("vader");
        scn.StartGame();
        scn.MoveLocationToTable(core);
        scn.MoveLocationToTable(corridor);
        scn.AttachCardsTo(core, loss);
        scn.StackCardsFaceDownOn(loss, vader);
        scn.MoveCardsToLocation(core, trooper);
        scn.MoveCardsToLocation(corridor, trooper2);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.game().getModifiersQuerying().isDeathStarPowerShutDown());

        scn.MoveCardsToDSHand(vader);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.game().getModifiersQuerying().isDeathStarPowerShutDown());
    }

    @Test
    public void APowerLossCancelsPathOfLeastResistance() {
        var scn = GetScenario();
        var loss = scn.GetLSCard("loss");
        var path = scn.GetLSCard("path");
        var control = scn.GetLSCard("control");
        var trooper = scn.GetLSCard("trooper");
        var core = scn.GetDSCard("core");
        scn.StartGame();
        scn.MoveLocationToTable(core);
        scn.MoveLocationToTable(control);
        scn.AttachCardsTo(core, loss);
        scn.MoveCardsToLocation(control, trooper);
        scn.MoveCardsToLSHand(path);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(path);
        scn.LSChooseCard(trooper);
        scn.LSChooseCard(core);
        scn.PassAllResponses();
        assertAtLocation(control, trooper);
        assertInZone(Zone.TOP_OF_LOST_PILE, path);
    }
}
