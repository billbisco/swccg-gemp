package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

public class Card_2_120_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("guard", "1_26");
                    put("barrier", "1_105");
                    put("sense", "1_109");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("scan", "2_120");
                    put("crew", "1_266");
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
    public void HyperwaveScanStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("scan").getBlueprint();

        assertEquals("Hyperwave Scan", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.A_NEW_HOPE, card.getExpansionSet());
        assertEquals(Rarity.U1, card.getRarity());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.A_NEW_HOPE);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Dark Side plays Scanning Crew against a hand of the given size, which holds Rebel Guard and Rebel Barrier. */
    private VirtualTableScenario PlayScanningCrew(boolean withScan, int handSize) {
        var scn = GetScenario();
        scn.StartGame();
        if (withScan)
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("scan"));
        scn.MoveCardsToLSHand(scn.GetLSCard("guard"), scn.GetLSCard("barrier"), scn.GetLSCard("luke"));
        //the filler cards are Rebel Troopers
        scn.MoveCardsToLSHand(scn.GetLSFillerRange(handSize - 3));
        scn.MoveCardsToDSHand(scn.GetDSCard("crew"));
        scn.DSActivateForceCheat(2);
        scn.SkipToPhase(Phase.CONTROL);
        assertEquals(handSize, scn.GetLSHandCount());
        scn.DSPlayCard(scn.GetDSCard("crew"));
        scn.PassAllResponses();
        scn.DSDismissRevealedCards();
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void HyperwaveScanMakesOpponentLoseCardsWithRebelInTitleFromAHandOfThirteen() {
        var scn = PlayScanningCrew(true, 13);
        while (scn.LSDecisionAvailable("Lost Pile")) {
            scn.LSDecided(scn.LSGetADParamAsList("cardId").getFirst());
            scn.PassAllResponses();
        }
        assertEquals(12, scn.GetLSLostPileCount());
        assertEquals(1, scn.GetLSHandCount());
        assertInHand(scn.GetLSCard("luke"));
    }

    @Test
    public void HyperwaveScanDoesNothingToAHandOfTwelve() {
        var scn = PlayScanningCrew(true, 12);
        assertEquals(0, scn.GetLSLostPileCount());
        assertInHand(scn.GetLSCard("barrier"));
    }

    @Test
    public void HyperwaveScanMakesScanningCrewImmuneToSense() {
        var scn = GetScenario();
        var guard = scn.GetLSCard("guard");
        var sense = scn.GetLSCard("sense");
        var luke = scn.GetLSCard("luke");
        var scan = scn.GetDSCard("scan");
        var crew = scn.GetDSCard("crew");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, luke);
        scn.MoveCardsToDSHand(crew);
        scn.MoveCardsToLSHand(sense, guard);
        scn.MoveCardsToDSSideOfTable(scan);
        scn.DSActivateForceCheat(2);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(crew);
        assertFalse(scn.LSCardPlayAvailable(sense));
    }
}
