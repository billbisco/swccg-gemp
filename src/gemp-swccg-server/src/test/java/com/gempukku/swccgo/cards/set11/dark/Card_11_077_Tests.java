package com.gempukku.swccgo.cards.set11.dark;

import com.gempukku.swccgo.common.CardSubtype;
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

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_11_077_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("landing", "11_77");
                    put("marker5", "3_148");
                    put("marker3", "3_144");
                    put("marker4", "3_149");
                    put("blizzardOne", "3_154");
                    put("blizzardTwo", "3_155");
                    put("driver", "3_83");
                    put("trooper", "1_194");
                    put("garrison", "104_7");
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
    public void YouMayStartYourLandingStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("landing").getBlueprint();

        assertEquals("You May Start Your Landing", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.TATOOINE, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.TATOOINE);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void YouMayStartYourLandingDeploysOnlyIfFifthMarkerOnTable() {
        var scn = GetScenario();
        var landing = scn.GetDSCard("landing");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("marker4"));
        scn.MoveCardsToDSHand(landing);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSDeployAvailable(landing));
        scn.SkipToLSTurn();
        scn.MoveLocationToTable(scn.GetDSCard("marker5"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertTrue(scn.DSDeployAvailable(landing));
        scn.DSDeployCard(landing);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, landing);
    }

    /** The Effect on table, in Dark Side's control phase, with walkers at the 4th and 5th Markers. */
    private VirtualTableScenario GetWalkerScenario() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("marker5"));
        scn.MoveLocationToTable(scn.GetDSCard("marker4"));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("landing"));
        return scn;
    }

    @Test
    public void YouMayStartYourLandingMakesOpponentLoseOneForceForEachMarkerSiteOccupiedWithAnAtAt() {
        var scn = GetWalkerScenario();
        scn.MoveCardsToLocation(scn.GetDSCard("marker5"), scn.GetDSCard("blizzardOne"));
        scn.BoardAsPilot(scn.GetDSCard("blizzardOne"), scn.GetDSCard("driver"));
        scn.MoveCardsToLocation(scn.GetDSCard("marker4"), scn.GetDSCard("blizzardTwo"));
        scn.SkipToPhase(Phase.CONTROL);
        int lost = scn.GetLSLostPileCount();
        scn.DSUseCardAction(scn.GetDSCard("landing"), "lose 2 Force");
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        assertEquals(lost + 2, scn.GetLSLostPileCount());
        scn.LSPass();
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("landing"), "lose"));
    }

    @Test
    public void YouMayStartYourLandingDoesNotCountUnpilotedAtAtOrSiteOccupiedWithoutAtAt() {
        var scn = GetWalkerScenario();
        scn.MoveCardsToLocation(scn.GetDSCard("marker5"), scn.GetDSCard("blizzardOne"));
        scn.MoveCardsToLocation(scn.GetDSCard("marker4"), scn.GetDSCard("trooper"));
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("landing"), "lose"));
    }

    @Test
    public void YouMayStartYourLandingForceLossHappensAtEndOfControlPhaseIfNotUsedBefore() {
        var scn = GetWalkerScenario();
        scn.MoveCardsToLocation(scn.GetDSCard("marker4"), scn.GetDSCard("blizzardTwo"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.PassControlActions();
        scn.PassAllResponses();
        assertTrue(scn.AwaitingLSForceLossPayment());
        int lost = scn.GetLSLostPileCount();
        scn.LSPayRemainingForceLossFromReserveDeck();
        assertEquals(lost + 1, scn.GetLSLostPileCount());
    }

    @Test
    public void YouMayStartYourLandingTakesBothWalkerGarrisonAndThirdMarkerIntoHandOncePerGame() {
        var scn = GetWalkerScenario();
        var landing = scn.GetDSCard("landing");
        var garrison = scn.GetDSCard("garrison");
        var marker3 = scn.GetDSCard("marker3");
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(garrison, marker3);
        scn.DSUseCardAction(landing, "Take cards into hand");
        scn.DSChooseCards(garrison, marker3);
        scn.PassAllResponses();
        assertInHand(garrison, marker3);
        scn.LSPass();
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardActionAvailable(landing, "Take cards into hand"));
        scn.SkipToLSTurn();
        scn.SkipToDSTurn(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(landing, "Take cards into hand"));
    }
}
