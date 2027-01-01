package com.gempukku.swccgo.cards.set10.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_10_007_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("advice", "10_7");
                    put("luke", "1_19");
                    put("siesta", "1_51");
                    put("clash", "5_38");
                    put("saber", "1_155");
                    put("alter", "1_71");
                }},
                new HashMap<>() {{
                    put("dsalter", "1_234");
                    put("dssense", "1_267");
                    put("vader", "1_168");
                    put("pack", "1_219");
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
    public void DoOrDoNotAndWiseAdviceStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("advice").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.REFLECTIONS_II, card.getExpansionSet());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REFLECTIONS_II);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** Dark Side plays Alter on Jawa Siesta with Vader (ability 6) and draws this destiny. */
    private void DSAltersSiesta(VirtualTableScenario scn, int destiny) {
        var advice = scn.GetLSCard("advice");
        var siesta = scn.GetLSCard("siesta");
        var dsalter = scn.GetDSCard("dsalter");
        var vader = scn.GetDSCard("vader");
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLSSideOfTable(advice, siesta);
        scn.MoveCardsToLocation(site, vader);
        scn.MoveCardsToDSHand(dsalter);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(dsalter);
        assertFalse(scn.DSHasCardChoiceAvailable(advice));
        scn.DSChooseCard(siesta);
        scn.PrepareDSDestiny(destiny);
        scn.DSChooseCard(vader);
        scn.PassAllResponsesUntil("");
    }

    @Test
    public void DoOrDoNotAndWiseAdviceMakesSuccessfulAlterCostItsPlayerTwoForceAndPlacesYourCanceledCardInUsedPile() {
        var scn = GetScenario();
        //test1: this Effect itself may not be targeted
        //test2: Alter is a Lost Interrupt
        var siesta = scn.GetLSCard("siesta");
        var dsalter = scn.GetDSCard("dsalter");

        scn.StartGame();
        int lost = scn.GetDSLostPileCount();
        DSAltersSiesta(scn, 1); //test1
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, siesta);
        assertInZone(Zone.LOST_PILE, dsalter); //test2
        assertEquals(lost + 2 + 1, scn.GetDSLostPileCount());
    }

    @Test
    public void DoOrDoNotAndWiseAdviceDoesNotCostForceWhenAlterDestinyFails() {
        var scn = GetScenario();
        var siesta = scn.GetLSCard("siesta");

        scn.StartGame();
        int lost = scn.GetDSLostPileCount();
        DSAltersSiesta(scn, 6);
        scn.LSExpectDecision("Choose Control action");
        assertInZone(Zone.SIDE_OF_TABLE, siesta);
        assertEquals(lost + 1, scn.GetDSLostPileCount());
    }

    @Test
    public void DoOrDoNotAndWiseAdviceMakesYourOwnSuccessfulAlterCostYouTwoForce() {
        var scn = GetScenario();
        //test1: the opponent's canceled card goes to the Lost Pile
        var advice = scn.GetLSCard("advice");
        var luke = scn.GetLSCard("luke");
        var alter = scn.GetLSCard("alter");
        var pack = scn.GetDSCard("pack");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLSSideOfTable(advice);
        scn.MoveCardsToDSSideOfTable(pack);
        scn.MoveCardsToLocation(site, luke);
        scn.MoveCardsToLSHand(alter);
        scn.SkipToLSTurn(Phase.CONTROL);
        int lost = scn.GetLSLostPileCount();
        scn.LSPlayCard(alter);
        scn.LSChooseCard(pack);
        scn.PrepareLSDestiny(1);
        scn.LSChooseCard(luke);
        scn.PassAllResponsesUntil("Force to lose");
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, pack, alter); //test1
        assertEquals(lost + 2 + 1, scn.GetLSLostPileCount());
    }

    @Test
    public void DoOrDoNotAndWiseAdviceMakesSuccessfulSenseCostItsPlayerTwoForceAndPlacesYourCanceledInterruptInUsedPile() {
        var scn = GetScenario();
        var advice = scn.GetLSCard("advice");
        var luke = scn.GetLSCard("luke");
        var clash = scn.GetLSCard("clash");
        var saber = scn.GetLSCard("saber");
        var dssense = scn.GetDSCard("dssense");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLSSideOfTable(advice);
        scn.MoveCardsToLocation(site, vader);
        scn.MoveCardsToLSHand(clash);
        scn.MoveCardsToDSHand(dssense);
        scn.MoveCardsToLocation(site, luke);
        scn.AttachCardsTo(luke, saber);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        scn.LSPlayCard(clash);
        scn.LSChooseCard(vader);
        scn.PassForceUseResponses();
        int lost = scn.GetDSLostPileCount();
        scn.DSPlayCard(dssense);
        scn.PrepareDSDestiny(1);
        scn.DSChooseCard(vader);
        scn.PassAllResponsesUntil("Force to lose");
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, clash);
        assertInZone(Zone.LOST_PILE, dssense);
        assertEquals(lost + 2 + 1, scn.GetDSLostPileCount());
    }
}
