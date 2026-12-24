package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.function.BooleanSupplier;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_7_227_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("xwing", "1_146");
                    put("xwing2", "1_146");
                    put("alter", "1_71");
                    put("marketplace", "12_85");
                }},
                new HashMap<>() {{
                    put("starfleet", "7_227");
                    put("tie", "1_304");
                    put("tie2", "1_304");
                    put("advanced", "1_303");
                    put("black3", "1_300");
                    put("devastator", "1_301");
                    put("dsalter", "1_234");
                    put("vader", "1_168");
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
    public void DreadedImperialStarfleetStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("starfleet").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void DreadedImperialStarfleetDeploysOnYourSideOfTable() {
        var scn = GetScenario();
        var starfleet = scn.GetDSCard("starfleet");
        scn.StartGame();
        scn.MoveCardsToDSHand(starfleet);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(starfleet);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, starfleet);
    }

    /** The Effect is on table, Dark Side has the cards in hand and an X-wing drains at Dantooine and another at Tibrin. */
    private void LSDrains(VirtualTableScenario scn, PhysicalCardImpl... hand) {
        var xwing = scn.GetLSCard("xwing");
        var xwing2 = scn.GetLSCard("xwing2");
        var starfleet = scn.GetDSCard("starfleet");
        scn.MoveCardsToDSSideOfTable(starfleet);
        scn.MoveCardsToDSHand(hand);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), xwing);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), xwing2);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(scn.GetDSStartingLocation());
    }

    @Test
    public void DreadedImperialStarfleetMayPlaceNonUniqueStarfighterFromHandToCancelForceDrain() {
        var scn = GetScenario();
        //test1: a unique starfighter or a capital starship may not be placed
        //test2: the Force drain is canceled and the TIE is on the Effect
        var starfleet = scn.GetDSCard("starfleet");
        var tie = scn.GetDSCard("tie");
        var black3 = scn.GetDSCard("black3");
        var devastator = scn.GetDSCard("devastator");
        var advanced = scn.GetDSCard("advanced");
        scn.StartGame();
        LSDrains(scn, tie, black3, devastator, advanced);
        PassResponsesUntil(scn, () -> scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(starfleet, "Cancel Force drain"));
        scn.DSUseCardAction(starfleet, "Cancel Force drain");
        assertTrue(scn.DSHasCardChoicesAvailable(tie, advanced));
        assertTrue(scn.DSHasCardChoicesNotAvailable(black3, devastator)); //test1
        scn.DSChooseCard(tie);
        scn.PassAllResponses();
        assertFalse(scn.IsActiveForceDrain()); //test2
        assertEquals(0, scn.GetDSLostPileCount());
        assertTrue(scn.IsStackedOn(starfleet, tie));
    }

    @Test
    public void DreadedImperialStarfleetMayLetForceDrainHappen() {
        var scn = GetScenario();
        var starfleet = scn.GetDSCard("starfleet");
        var tie = scn.GetDSCard("tie");
        scn.StartGame();
        LSDrains(scn, tie);
        PassResponsesUntil(scn, () -> scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(starfleet, "Cancel Force drain"));
        scn.DSPass();
        scn.PassAllResponsesUntil("Choose Force to lose");
        assertInHand(tie);
    }

    @Test
    public void DreadedImperialStarfleetCancelsOneForceDrainPerTurn() {
        var scn = GetScenario();
        var starfleet = scn.GetDSCard("starfleet");
        var tie = scn.GetDSCard("tie");
        var tie2 = scn.GetDSCard("tie2");
        scn.StartGame();
        LSDrains(scn, tie, tie2);
        PassResponsesUntil(scn, () -> scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(starfleet, "Cancel Force drain"));
        scn.DSUseCardAction(starfleet, "Cancel Force drain");
        scn.DSChooseCard(tie);
        scn.PassAllResponses();
        scn.DSPass();
        scn.LSForceDrainAt(scn.GetLSStartingLocation());
        PassResponsesUntil(scn, () -> {
            assertFalse(scn.DSDecisionAvailable("responses") && scn.DSCardActionAvailable(starfleet));
            return scn.DSDecisionAvailable("Choose Force to lose");
        });
    }

    @Test
    public void DreadedImperialStarfleetCannotCancelForceDrainWithoutNonUniqueStarfighterInHand() {
        var scn = GetScenario();
        var starfleet = scn.GetDSCard("starfleet");
        var black3 = scn.GetDSCard("black3");
        scn.StartGame();
        LSDrains(scn, black3);
        PassResponsesUntil(scn, () -> {
            assertFalse(scn.DSDecisionAvailable("responses") && scn.DSCardActionAvailable(starfleet));
            return scn.DSDecisionAvailable("Choose Force to lose");
        });
    }

    @Test
    public void DreadedImperialStarfleetLetsStarfightersDeployFromItAsIfFromHand() {
        var scn = GetScenario();
        //test1: at normal cost
        var starfleet = scn.GetDSCard("starfleet");
        var tie = scn.GetDSCard("tie");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(starfleet);
        scn.StackCardsOn(starfleet, tie);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(4);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        int cost = scn.GetDeployCost(tie);
        scn.DSDeployCard(tie);
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), tie);
        assertTrue(cost > 0);
        assertEquals(force - cost, scn.GetDSForcePileCount()); //test1
    }

    /** Light Side cancels the Effect, holding the TIEs, with Alter; Dark Side has no Force. */
    private void LSAltersStarfleet(VirtualTableScenario scn) {
        var alter = scn.GetLSCard("alter");
        var luke = scn.GetLSCard("luke");
        var marketplace = scn.GetLSCard("marketplace");
        var starfleet = scn.GetDSCard("starfleet");
        var tie = scn.GetDSCard("tie");
        var tie2 = scn.GetDSCard("tie2");
        scn.MoveCardsToDSSideOfTable(starfleet);
        scn.StackCardsOn(starfleet, tie, tie2);
        scn.MoveCardsToLSHand(alter);
        scn.MoveLocationToTable(marketplace);
        scn.MoveCardsToLocation(marketplace, luke);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.DrainDSForcePileTo(0);
        scn.EnsureLSForcePile(2);
        scn.LSPass();
        scn.DSPass();
        scn.PrepareLSDestiny(0);
        scn.LSPlayCard(alter);
        scn.LSChooseCard(starfleet);
        scn.LSChooseCard(luke);
    }

    @Test
    public void DreadedImperialStarfleetMayDeployItsStarfightersForFreeWhenOpponentCancelsIt() {
        var scn = GetScenario();
        var starfleet = scn.GetDSCard("starfleet");
        var tie = scn.GetDSCard("tie");
        var tie2 = scn.GetDSCard("tie2");
        scn.StartGame();
        LSAltersStarfleet(scn);
        PassResponsesUntil(scn, () -> scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(starfleet, "Deploy stacked starfighters"));
        scn.DSUseCardAction(starfleet, "Deploy stacked starfighters");
        scn.DSChooseCard(tie);
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), tie);
    }

    @Test
    public void DreadedImperialStarfleetDoesNotDeployItsStarfightersWhenYouCancelItYourself() {
        var scn = GetScenario();
        var marketplace = scn.GetLSCard("marketplace");
        var starfleet = scn.GetDSCard("starfleet");
        var tie = scn.GetDSCard("tie");
        var tie2 = scn.GetDSCard("tie2");
        var dsalter = scn.GetDSCard("dsalter");
        var vader = scn.GetDSCard("vader");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(starfleet);
        scn.StackCardsOn(starfleet, tie, tie2);
        scn.MoveCardsToDSHand(dsalter);
        scn.MoveLocationToTable(marketplace);
        scn.MoveCardsToLocation(marketplace, vader);
        scn.SkipToPhase(Phase.CONTROL);
        scn.PrepareDSDestiny(0);
        scn.DSPlayCard(dsalter);
        scn.DSChooseCard(starfleet);
        scn.DSChooseCard(vader);
        PassResponsesUntil(scn, () -> {
            assertFalse(scn.DSDecisionAvailable("responses") && scn.DSCardActionAvailable(starfleet));
            return !scn.GetCurrentDecision().getText().contains("esponses");
        });
        assertNotEquals(Zone.SIDE_OF_TABLE, starfleet.getZone());
    }

    /** Passes responses until the condition holds. */
    private void PassResponsesUntil(VirtualTableScenario scn, BooleanSupplier condition) {
        for (int i = 0; i < 40 && !condition.getAsBoolean(); i++) {
            assertTrue(scn.GetCurrentDecision().getText().contains("esponses"));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertTrue(condition.getAsBoolean());
    }
}
