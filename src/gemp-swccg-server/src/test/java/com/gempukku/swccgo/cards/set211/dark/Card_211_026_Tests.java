package com.gempukku.swccgo.cards.set211.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/** A Stunning Move */
public class Card_211_026_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("hallway", "211_22");
                    put("magna", "211_60");
                    put("grievous", "203_27");
                    put("sidious", "14_78");
                    put("firstorder", "204_40");
                    put("trooper", "1_194");
                    put("b2", "204_36");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StunningMove,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void AStunningMoveStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("A Stunning Move", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertNull(card.getUniqueness());
        assertEquals(ExpansionSet.SET_11, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.OBJECTIVE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.OBJECTIVE);
            add(Icon.VIRTUAL_SET_11);
            add(Icon.THEED_PALACE);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private static final StartingSetup StunningMove = new StartingSetup() {
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("card", "211_26");
                put("republica", "211_17"); // Coruscant: 500 Republica
                put("prisoner", "211_11"); // Insidious Prisoner
                put("platform", "211_18"); // Coruscant: Private Platform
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
    public void AStunningMoveDeploysRepublicaWithInsidiousPrisonerAndPrivatePlatform() {
        var scn = GetScenario();
        scn.StartGame();
        assertInZone(Zone.LOCATIONS, scn.GetDSCard("republica"), scn.GetDSCard("platform"));
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("republica"), scn.GetDSCard("prisoner")));
        assertFalse(scn.GetDSCard("card").isFlipped());
    }

    @Test
    public void AStunningMoveForbidsSidiousFirstOrderAndImperials() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("sidious"), scn.GetDSCard("firstorder"), scn.GetDSCard("trooper"), scn.GetDSCard("magna"));
        scn.EnsureDSForcePile(10);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSDeployAvailable(scn.GetDSCard("sidious")));
        assertFalse(scn.DSDeployAvailable(scn.GetDSCard("firstorder")));
        assertFalse(scn.DSDeployAvailable(scn.GetDSCard("trooper")));
        assertTrue(scn.DSDeployAvailable(scn.GetDSCard("magna")));
    }

    @Test
    public void AStunningMoveGrievousIsImmuneToAttritionTwoMore() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSCard("platform"), scn.GetDSCard("grievous"));
        assertEquals(4 + 2, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.game().getGameState(), scn.GetDSCard("grievous")), scn.epsilon);
    }

    @Test
    public void AStunningMoveDeploysInvisibleHandSiteOrNonUniqueSeparatistDroidOncePerTurn() {
        //test1: a site, a B2 Battle Droid and an IG MagnaGuard, not General Grievous; test2: once per turn; test3: again next turn
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToBottomOfOwnReserveDeck(scn.GetDSCard("hallway"), scn.GetDSCard("magna"), scn.GetDSCard("b2"), scn.GetDSCard("grievous"));
        scn.EnsureDSForcePile(8);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetDSCard("hallway"), scn.GetDSCard("magna"), scn.GetDSCard("b2"), scn.GetDSCard("grievous"));
        scn.DSUseCardAction(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertEquals(3, scn.DSGetSelectableCount()); //test1
        scn.DSChooseCard(scn.GetDSCard("hallway"));
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, scn.GetDSCard("hallway"));
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card"))); //test2
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertTrue(scn.DSCardActionAvailable(scn.GetDSCard("card"))); //test3
    }

    @Test
    public void AStunningMoveFlipsWhenInsidiousPrisonerAtInvisibleHandSiteAndStillDeploysOncePerTurn() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("hallway"));
        scn.AttachCardsTo(scn.GetDSCard("hallway"), scn.GetDSCard("prisoner"));
        scn.EnsureDSForcePile(8);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.GetDSCard("card").isFlipped());
        assertTrue(scn.DSCardActionAvailable(scn.GetDSCard("card"), "Deploy card from Reserve Deck"));
    }
}
