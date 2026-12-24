package com.gempukku.swccgo.cards.set10.dark;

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

public class Card_10_036_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("spy", "7_5");
                    put("spy2", "7_5");
                    put("luke", "1_19");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("smooch", "10_36");
                    put("vader", "1_168");
                    put("cavern", "6_165");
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
    public void DefensiveFireAndHuttSmoochStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("smooch").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.REFLECTIONS_II, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REFLECTIONS_II);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void DefensiveFireAndHuttSmoochPlacesRandomCardFromOpponentsHandInUsedPileUnseen() {
        var scn = GetScenario();
        //test1: one card, face down on top of opponent's Used Pile
        //test2: played as a Used Interrupt
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetLSCard("trooper");
        var smooch = scn.GetDSCard("smooch");
        scn.StartGame();
        scn.MoveCardsToDSHand(smooch);
        scn.MoveCardsToLSHand(luke, trooper);
        int used = scn.GetLSUsedPileCount();
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayUsedInterrupt(smooch);
        scn.PassAllResponses();
        assertEquals(1, scn.GetLSHandCount()); //test1
        assertEquals(used + 1, scn.GetLSUsedPileCount());
        assertInZone(Zone.USED_PILE, smooch); //test2
    }

    @Test
    public void DefensiveFireAndHuttSmoochCannotTakeFromEmptyHand() {
        var scn = GetScenario();
        var smooch = scn.GetDSCard("smooch");
        scn.StartGame();
        scn.MoveCardsToDSHand(smooch);
        scn.SkipToPhase(Phase.CONTROL);
        assertEquals(0, scn.GetLSHandCount());
        assertFalse(scn.DSCardPlayAvailable(smooch));
    }

    @Test
    public void DefensiveFireAndHuttSmoochCapturesOpponentsUndercoverSpy() {
        var scn = GetScenario();
        //test1: only the spy that is undercover may be chosen
        //test2: seized by the Imperial present, no longer undercover
        //test3: played as a Lost Interrupt
        var spy = scn.GetLSCard("spy");
        var spy2 = scn.GetLSCard("spy2");
        var smooch = scn.GetDSCard("smooch");
        var vader = scn.GetDSCard("vader");
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToDSHand(smooch);
        scn.MoveCardsToLocation(site, vader, spy, spy2);
        scn.MakeCardGoUndercover(spy);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayLostInterrupt(smooch);
        assertTrue(scn.DSHasCardChoiceNotAvailable(spy2)); //test1
        scn.DSChooseCard(spy);
        scn.PassAllResponsesUntil("for capturing");
        scn.DSChooseSeizeCaptive();
        scn.PassAllResponses();
        assertTrue(spy.isCaptive()); //test2
        assertTrue(scn.IsAttachedTo(vader, spy));
        assertFalse(spy.isUndercover());
        assertInZone(Zone.LOST_PILE, smooch); //test3
    }

    @Test
    public void DefensiveFireAndHuttSmoochCannotCaptureSpyThatIsNotUndercover() {
        var scn = GetScenario();
        var spy = scn.GetLSCard("spy");
        var smooch = scn.GetDSCard("smooch");
        var vader = scn.GetDSCard("vader");
        scn.StartGame();
        scn.MoveCardsToDSHand(smooch);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), vader, spy);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(smooch));
    }

    /** Light Side deploys the card with 12 Force available to the site, where the other cards already are. */
    private void LSDeploysTo(VirtualTableScenario scn, PhysicalCardImpl card, PhysicalCardImpl site, PhysicalCardImpl... present) {
        var smooch = scn.GetDSCard("smooch");
        scn.MoveCardsToDSHand(smooch);
        scn.MoveCardsToLSHand(card);
        scn.MoveCardsToLocation(site, present);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(12);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(card);
        scn.LSChooseCard(site);
    }

    @Test
    public void DefensiveFireAndHuttSmoochReturnsSpyJustDeployedWithoutPresenceOrForceIconsToHand() {
        var scn = GetScenario();
        //test1: the Force used to deploy it remains used
        //test2: it may not deploy again this turn
        //test3: it may deploy next turn
        var spy = scn.GetLSCard("spy");
        var smooch = scn.GetDSCard("smooch");
        var cavern = scn.GetDSCard("cavern");
        scn.StartGame();
        scn.MoveLocationToTable(cavern);
        LSDeploysTo(scn, spy, cavern);
        PassResponsesUntil(scn, () -> scn.DSAnyDecisionsAvailable() && scn.DSCardPlayAvailable(smooch));
        int force = scn.GetLSForcePileCount();
        scn.DSPlayCard(smooch);
        scn.DSChooseCard(spy);
        scn.PassAllResponses();
        assertInHand(spy);
        assertInZone(Zone.LOST_PILE, smooch);
        assertEquals(12 - 2, force);
        assertEquals(force, scn.GetLSForcePileCount()); //test1
        scn.DSPass();
        assertFalse(scn.LSDeployAvailable(spy)); //test2
        scn.SkipToDSTurn();
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.LSDeployAvailable(spy)); //test3
    }

    @Test
    public void DefensiveFireAndHuttSmoochCannotReturnSpyDeployedWhereOpponentHasPresence() {
        var scn = GetScenario();
        var spy = scn.GetLSCard("spy");
        var luke = scn.GetLSCard("luke");
        var smooch = scn.GetDSCard("smooch");
        var cavern = scn.GetDSCard("cavern");
        scn.StartGame();
        scn.MoveLocationToTable(cavern);
        LSDeploysTo(scn, spy, cavern, luke);
        PassResponsesUntil(scn, () -> {
            assertFalse(scn.DSDecisionAvailable("responses") && scn.DSCardPlayAvailable(smooch));
            return scn.DSDecisionAvailable("Choose Deploy action");
        });
        assertAtLocation(cavern, spy);
    }

    @Test
    public void DefensiveFireAndHuttSmoochCannotReturnSpyDeployedWhereOpponentHasForceIcons() {
        var scn = GetScenario();
        var spy = scn.GetLSCard("spy");
        var smooch = scn.GetDSCard("smooch");
        scn.StartGame();
        LSDeploysTo(scn, spy, scn.GetDSStartingLocation());
        PassResponsesUntil(scn, () -> {
            assertFalse(scn.DSDecisionAvailable("responses") && scn.DSCardPlayAvailable(smooch));
            return scn.DSDecisionAvailable("Choose Deploy action");
        });
        assertAtLocation(scn.GetDSStartingLocation(), spy);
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
