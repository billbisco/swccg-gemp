package com.gempukku.swccgo.cards.set222.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.BlowAwayEffect;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/** The Shield Will Be Down In Moments */
public class Card_222_030_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("sensors", "13_17");
                }},
                new HashMap<>() {{
                    put("oldRidge", "3_149");
                    put("occupation", "7_237");
                    put("sunsdown", "1_230");
                    put("maul", "11_54");
                    put("vader", "1_168");
                    put("walker", "3_155");
                    put("cannon", "3_158");
                    put("landing", "11_77");
                    put("snow", "3_91");
                    put("cave", "3_145");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                ShieldWillBeDown,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void TheShieldWillBeDownInMomentsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("The Shield Will Be Down In Moments", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertNull(card.getUniqueness());
        assertEquals(ExpansionSet.SET_22, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.OBJECTIVE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.OBJECTIVE);
            add(Icon.SPECIAL_EDITION);
            add(Icon.HOTH);
            add(Icon.VIRTUAL_SET_22);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private static final StartingSetup ShieldWillBeDown = new StartingSetup() {
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("card", "222_30");
                put("plains", "3_148"); // Hoth: Ice Plains (5th Marker)
                put("ridge", "217_12"); // Hoth: North Ridge (4th Marker), Set 17
                put("generators", "222_9"); // Hoth: Main Power Generators (1st Marker)
                put("attack", "209_42"); // Prepare For A Surface Attack, Set 9
            }};
        }

        public void Setup(VirtualTableScenario scn) { DeployObjectiveCards(scn); }
    };

    /** Takes the first choice offered until every card that the Objective deploys is on the table. */
    private static void DeployObjectiveCards(VirtualTableScenario scn) {
        for (int i = 0; i < 20 && scn.DSAnyDecisionsAvailable(); i++) {
            var parameters = scn.GetAwaitingDecisionParams(VirtualTableScenario.DS);
            if (scn.GetCurrentDecision().getText().contains("Activate action"))
                return;
            if (scn.GetCurrentDecision().getText().contains("On which side"))
                scn.DSChoose("Left");
            else if (parameters.containsKey("cardId") && !parameters.containsKey("selectable"))
                scn.DSDecided(parameters.get("cardId")[0]);
            else if (parameters.containsKey("selectable") && scn.DSGetSelectableCount() > 0)
                scn.DSDecided(parameters.get("cardId")[java.util.Arrays.asList(parameters.get("selectable")).indexOf("true")]);
            else
                return;
        }
    }

    @Test
    public void TheShieldWillBeDownInMomentsDeploysMarkerSitesAndPrepareForASurfaceAttack() {
        var scn = GetScenario();
        scn.StartGame();
        assertInZone(Zone.LOCATIONS, scn.GetDSCard("plains"), scn.GetDSCard("ridge"), scn.GetDSCard("generators"));
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("attack"));
        assertFalse(scn.GetDSCard("oldRidge").getZone().isInPlay());
    }

    @Test
    public void TheShieldWillBeDownInMomentsForbidsOccupationSunsdownAndDarkJediExceptVader() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("occupation"), scn.GetDSCard("sunsdown"), scn.GetDSCard("maul"), scn.GetDSCard("vader"));
        scn.EnsureDSForcePile(10);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSDeployAvailable(scn.GetDSCard("occupation")));
        assertFalse(scn.DSDeployAvailable(scn.GetDSCard("sunsdown")));
        assertFalse(scn.DSDeployAvailable(scn.GetDSCard("maul")));
        assertTrue(scn.DSDeployAvailable(scn.GetDSCard("vader")));
    }

    @Test
    public void TheShieldWillBeDownInMomentsAtAtCannonsMayNotFireDuringYourControlPhaseOnly() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSCard("plains"), scn.GetDSCard("walker"));
        scn.AttachCardsTo(scn.GetDSCard("walker"), scn.GetDSCard("cannon"));
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.game().getModifiersQuerying().mayNotBeFired(scn.game().getGameState(), scn.GetDSCard("cannon")));
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.game().getModifiersQuerying().mayNotBeFired(scn.game().getGameState(), scn.GetDSCard("cannon")));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.game().getModifiersQuerying().mayNotBeFired(scn.game().getGameState(), scn.GetDSCard("cannon")));
    }

    @Test
    public void TheShieldWillBeDownInMomentsCancelsEchoBaseSensors() {
        var scn = GetScenario();
        scn.StartGame();
        scn.AttachCardsTo(scn.GetDSCard("generators"), scn.GetLSCard("sensors"));
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.GetLSLostPile().contains(scn.GetLSCard("sensors")));
    }

    @Test
    public void TheShieldWillBeDownInMomentsDeploysHothLocationFromReserveDeckOncePerTurn() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToBottomOfOwnReserveDeck(scn.GetDSCard("cave"), scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetDSCard("cave"), scn.GetDSCard("vader"));
        scn.DSUseCardAction(scn.GetDSCard("card"));
        for (int i = 0; i < 6 && !scn.GetDSCard("cave").getZone().isInPlay(); i++) {
            if (scn.GetCurrentDecision().getText().contains("On which side"))
                scn.DSChoose("Left");
            else if (scn.DSHasCardChoiceAvailable(scn.GetDSCard("cave")))
                scn.DSChooseCard(scn.GetDSCard("cave"));
            else
                scn.PassAllResponses();
        }
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, scn.GetDSCard("cave"));
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }

    @Test
    public void TheShieldWillBeDownInMomentsOpponentLosesNoMoreThanOneForceToYouMayStartYourLanding() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("landing"));
        assertEquals(1, scn.game().getModifiersQuerying().getForceToLoseFromCardLimit(scn.game().getGameState(), scn.LS, scn.GetDSCard("landing")), scn.epsilon);
        assertTrue(scn.game().getModifiersQuerying().getForceToLoseFromCardLimit(scn.game().getGameState(), scn.DS, scn.GetDSCard("landing")) > 1);
    }

    @Test
    public void TheShieldWillBeDownInMomentsFlipsWhenMainPowerGeneratorsBlownAway() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSCard("plains"), scn.GetDSCard("snow"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.GetDSCard("card").isFlipped());
        scn.DSExecuteAdHocEffect(scn.GetDSCard("generators"), new BlowAwayEffect(new TopLevelGameTextAction(scn.GetDSCard("generators"), scn.DS, scn.GetDSCard("generators").getCardId()), scn.GetDSCard("generators")));
        scn.PassAllResponses();
        if (scn.AwaitingLSForceLossPayment())
            scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertTrue(scn.GetDSCard("generators").isBlownAway());
        assertTrue(scn.GetDSCard("card").isFlipped());
    }
}
