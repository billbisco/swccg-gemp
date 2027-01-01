package com.gempukku.swccgo.cards.set1108.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1108_033_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("fozec", "1108_33");
                    put("isb", "1263_6");
                    put("trooper", "1_194");
                    put("cantina", "1_290");
                    put("tie", "1_300");
                    put("system", "1_282");
                    put("f1", "1_227");
                    put("f2", "1_227");
                    put("f3", "1_227");
                }},
                20,
                20,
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
    public void FozecStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("fozec").getBlueprint();

        assertEquals("Fozec", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SPY);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{

        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.PILOT);
            add(Icon.JABBAS_PALACE);        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_8, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void FozecAddsTwoToPowerOfWhatHePilots() {
        var scn = GetScenario();
        var tie = scn.GetDSCard("tie");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("system"));
        scn.MoveCardsToLocation(scn.GetDSCard("system"), tie);
        scn.BoardAsPilot(tie, scn.GetDSCard("fozec"));
        assertEquals(3, scn.GetPower(tie));
    }

    private void DrainAtCantina(boolean undercover, boolean related, int total) {
        var scn = GetScenario();
        var cantina = scn.GetDSCard("cantina");
        var fozec = scn.GetDSCard("fozec");
        scn.StartGame();
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(cantina, scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(related ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation(), fozec);
        if (undercover)
            scn.MakeCardGoUndercover(fozec);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(cantina);
        scn.PassForceDrainStartResponses();
        assertEquals(total, scn.GetForceDrainTotal());
    }

    @Test
    public void FozecUndercoverReducesOpponentsDrainAtRelatedLocation() {
        DrainAtCantina(true, true, 1);
    }

    @Test
    public void FozecNotUndercoverDoesNotReduceOpponentsDrain() {
        DrainAtCantina(false, true, 2);
    }

    @Test
    public void FozecUndercoverDoesNotReduceDrainAtUnrelatedLocation() {
        DrainAtCantina(true, false, 2);
    }

    @Test
    public void FozecUndercoverDoesNotReduceYourOwnDrain() {
        var scn = GetScenario();
        var cantina = scn.GetDSCard("cantina");
        scn.StartGame();
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(cantina, scn.GetDSCard("trooper"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("fozec"));
        scn.MakeCardGoUndercover(scn.GetDSCard("fozec"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSForceDrainAt(cantina);
        scn.PassForceDrainStartResponses();
        assertEquals(2, scn.GetForceDrainTotal());
    }

    private VirtualTableScenario BattleWith(String partner) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("fozec"), scn.GetDSCard(partner));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("f1"), scn.GetDSCard("f2"), scn.GetDSCard("f3"));
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        return scn;
    }

    private VirtualTableScenario OpponentDraws(int destiny) {
        var scn = BattleWith("isb");
        scn.PrepareLSDestiny(destiny);
        scn.DSUseCardAction(scn.GetDSCard("fozec"), "draw destiny");
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void FozecMayRetrieveTwoForceWhenOpponentDrawsMoreThanTwo() {
        var scn = OpponentDraws(3);
        scn.DSExpectDecision("retrieve 2 Force");
        scn.DSChooseYes();
        scn.PassAllResponses();
        assertEquals(1, scn.GetDSLostPileCount());
        scn.LSPass();
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("fozec")));
    }

    @Test
    public void FozecMayDeclineToRetrieve() {
        var scn = OpponentDraws(3);
        scn.DSExpectDecision("retrieve 2 Force");
        scn.DSChooseNo();
        scn.PassAllResponses();
        assertEquals(3, scn.GetDSLostPileCount());
    }

    @Test
    public void FozecRetrievesNothingWhenOpponentDrawsTwo() {
        var scn = OpponentDraws(2);
        assertFalse(scn.DSDecisionAvailable("retrieve"));
        assertEquals(3, scn.GetDSLostPileCount());
    }

    @Test
    public void FozecNeedsAnIsbAgentInTheBattle() {
        var scn = BattleWith("trooper");
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("fozec")));
    }
}
