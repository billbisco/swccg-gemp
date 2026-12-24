package com.gempukku.swccgo.cards.set1108.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.modifiers.querying.Cards;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1108_021_Tests {
    private static final String CLAUSE = "Draw top card and/or activate 1 Force";

    private static final StartingSetup TwelveShieldsOutsideDeck = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("shield1", "13_1");
                put("shield2", "13_3");
                put("shield3", "13_4");
                put("shield4", "13_6");
                put("shield5", "13_8");
                put("shield6", "13_15");
                put("shield7", "13_16");
                put("shield8", "13_22");
                put("shield9", "13_30");
                put("shield10", "13_35");
                put("shield11", "13_37");
                put("shield12", "13_38");
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) { }
    };

    protected VirtualTableScenario GetScenario() {
        return GetScenario(false);
    }

    private VirtualTableScenario GetScenario(boolean withKnowledgeAndDefense) {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("thrown", "1108_21");
                    put("yoda", "4_2");
                    put("dagobah", "4_89");
                    put("wedge", "2_23");
                    put("slip1", "2_47");
                    put("slip2", "2_47");
                }},
                new HashMap<>() {{
                    put("search1", "4_152");
                    put("search2", "4_152");
                    put("found1", "1_262");
                    put("found2", "1_262");
                    if (withKnowledgeAndDefense) {
                        put("defense", "1115_52");
                    }
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                TwelveShieldsOutsideDeck,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void ThrownBackStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("thrown").getBlueprint();
        assertEquals("Thrown Back", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.STARTING, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
            add(Icon.EFFECT);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_8, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void ThrownBackStartsTheGameOnTableWithTwelveDefensiveShieldsUnderIt() {
        var scn = GetScenario();
        var card = scn.GetLSCard("thrown");
        scn.StartGame();
        assertInZone(Zone.SIDE_OF_TABLE, card);
        assertEquals(12, scn.GetStackedCards(card).size());
        assertEquals(Zone.STACKED_FACE_DOWN, scn.GetLSCard("shield1").getZone());
    }

    @Test
    public void ThrownBackPlaysACardFromUnderItOnlyFourTimesPerGame() {
        var scn = GetScenario();
        var card = scn.GetLSCard("thrown");
        scn.StartGame();
        scn.SkipToLSTurn(Phase.CONTROL);
        for (String shield : new String[]{"shield3", "shield5", "shield6", "shield11"}) {
            scn.LSUseCardAction(card, "Play a card");
            scn.LSChooseCard(scn.GetLSCard(shield));
            scn.PassAllResponses();
            assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard(shield));
            scn.DSPass();
        }
        assertFalse(scn.LSCardActionAvailable(card, "Play a card"));
    }

    /** Dark takes a card into hand from Reserve Deck for the given time this turn. */
    private void darkUploads(VirtualTableScenario scn, int time) {
        scn.MoveCardsToBottomOfDSReserveDeck(scn.GetDSCard("found" + time));
        System.out.println("DBGU " + time + " " + scn.GetDSForcePileCount() + scn.GetDSCard("search" + time).getZone() + scn.GetDecidingPlayer() + scn.GetDSReserveDeckCount() + scn.GetDSAvailableActions());
        scn.DSPlayCard(scn.GetDSCard("search" + time));
        scn.PassAllResponsesUntil("Choose card");
        scn.DSChooseCard(scn.GetDSCard("found" + time));
        passUntilClauseOrPhaseAction(scn);
    }

    private void lightUploads(VirtualTableScenario scn, int time) {
        scn.MoveCardsToBottomOfLSReserveDeck(scn.GetLSCard("slip" + time));
        scn.LSUseCardAction(scn.GetLSCard("wedge"));
        scn.PassAllResponsesUntil("Choose card");
        scn.LSChooseCard(scn.GetLSCard("slip" + time));
        passUntilClauseOrPhaseAction(scn);
    }

    private boolean clauseOffered(VirtualTableScenario scn, String playerId) {
        return scn.DecisionAvailable(playerId, "optional responses") && scn.ActionAvailable(playerId, scn.GetLSCard("thrown"), CLAUSE);
    }

    private void passUntilClauseOrPhaseAction(VirtualTableScenario scn) {
        while (scn.GetCurrentDecision().getText().toLowerCase().contains("optional response")
                && !clauseOffered(scn, scn.DS) && !clauseOffered(scn, scn.LS)) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
    }

    private VirtualTableScenario darkControlPhase() {
        return darkControlPhase(GetScenario());
    }

    private VirtualTableScenario darkControlPhase(VirtualTableScenario scn) {
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("search1"), scn.GetDSCard("search2"));
        scn.SkipToDSTurn();
        scn.EnsureDSForcePile(4);
        scn.SkipToPhase(Phase.CONTROL);
        return scn;
    }

    private VirtualTableScenario afterDarksSecondUpload() {
        var scn = darkControlPhase();
        darkUploads(scn, 1);
        //test: the first in a turn gives nothing
        assertTrue(scn.AwaitingLSControlPhaseActions());
        scn.LSPass();
        darkUploads(scn, 2);
        return scn;
    }

    @Test
    public void ThrownBackSecondUploadInATurnLetsOpponentDrawAndActivate() {
        var scn = afterDarksSecondUpload();
        int hand = scn.GetLSHandCount();
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("thrown"), CLAUSE);
        scn.LSChoose("Draw top card and activate 1 Force");
        scn.PassAllResponses();
        assertEquals(hand + 1, scn.GetLSHandCount());
        assertEquals(force + 1, scn.GetLSForcePileCount());
    }

    @Test
    public void ThrownBackOpponentMayOnlyDraw() {
        var scn = afterDarksSecondUpload();
        int hand = scn.GetLSHandCount();
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("thrown"), CLAUSE);
        scn.LSChoose("Draw top card");
        scn.PassAllResponses();
        assertEquals(hand + 1, scn.GetLSHandCount());
        assertEquals(force, scn.GetLSForcePileCount());
    }

    @Test
    public void ThrownBackOpponentMayOnlyActivate() {
        var scn = afterDarksSecondUpload();
        int hand = scn.GetLSHandCount();
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("thrown"), CLAUSE);
        scn.LSChoose("Activate 1 Force");
        scn.PassAllResponses();
        assertEquals(hand, scn.GetLSHandCount());
        assertEquals(force + 1, scn.GetLSForcePileCount());
    }

    @Test
    public void ThrownBackOpponentMayDecline() {
        var scn = afterDarksSecondUpload();
        int hand = scn.GetLSHandCount();
        int force = scn.GetLSForcePileCount();
        assertTrue(clauseOffered(scn, scn.LS));
        scn.PassAllResponses();
        assertEquals(hand, scn.GetLSHandCount());
        assertEquals(force, scn.GetLSForcePileCount());
    }

    @Test
    public void ThrownBackLightsSecondUploadInATurnBenefitsDark() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("wedge"));
        scn.SkipToLSTurn();
        scn.EnsureLSForcePile(2);
        scn.SkipToPhase(Phase.CONTROL);
        lightUploads(scn, 1);
        assertTrue(scn.AwaitingDSControlPhaseActions());
        scn.DSPass();
        lightUploads(scn, 2);
        int hand = scn.GetDSHandCount();
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetLSCard("thrown"), CLAUSE);
        scn.DSChoose("Draw top card and activate 1 Force");
        scn.PassAllResponses();
        assertEquals(hand + 1, scn.GetDSHandCount());
        assertEquals(force + 1, scn.GetDSForcePileCount());
    }

    @Test
    public void ThrownBackCountsUploadsAnewEachTurn() {
        var scn = darkControlPhase();
        darkUploads(scn, 1);
        scn.SkipToLSTurn();
        scn.SkipToDSTurn();
        scn.EnsureDSForcePile(2);
        scn.SkipToPhase(Phase.CONTROL);
        darkUploads(scn, 2);
        assertTrue(scn.AwaitingLSControlPhaseActions());
    }

    @Test
    public void ThrownBackGivesNothingWhileYodaIsOnDagobah() {
        var scn = darkControlPhase();
        scn.MoveLocationToTable(scn.GetLSCard("dagobah"));
        scn.MoveCardsToLocation(scn.GetLSCard("dagobah"), scn.GetLSCard("yoda"));
        darkUploads(scn, 1);
        scn.LSPass();
        darkUploads(scn, 2);
        assertTrue(scn.AwaitingLSControlPhaseActions());
    }

    @Test
    public void ThrownBackStillWorksWhileYodaIsElsewhere() {
        var scn = darkControlPhase();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("yoda"));
        darkUploads(scn, 1);
        scn.LSPass();
        darkUploads(scn, 2);
        assertTrue(clauseOffered(scn, scn.LS));
    }

    @Test
    public void ThrownBackGivesNothingWithKnowledgeAndDefenseVirtualOnTable() {
        var scn = darkControlPhase(GetScenario(true));
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("defense"));
        darkUploads(scn, 1);
        scn.LSPass();
        darkUploads(scn, 2);
        assertTrue(scn.AwaitingLSControlPhaseActions());
    }
}
