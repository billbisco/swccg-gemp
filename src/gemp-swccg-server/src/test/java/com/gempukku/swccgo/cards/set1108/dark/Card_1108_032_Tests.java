package com.gempukku.swccgo.cards.set1108.dark;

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

public class Card_1108_032_Tests {
    private static final String CLAUSE = "Draw top card and/or activate 1 Force";

    private static final StartingSetup TwelveShieldsOutsideDeck = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("shield1", "13_51");
                put("shield2", "13_52");
                put("shield3", "13_54");
                put("shield4", "13_61");
                put("shield5", "13_63");
                put("shield6", "13_66");
                put("shield7", "13_68");
                put("shield8", "13_72");
                put("shield9", "13_78");
                put("shield10", "13_81");
                put("shield11", "13_84");
                put("shield12", "13_86");
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) { }
    };

    protected VirtualTableScenario GetScenario() {
        return GetScenario("1_1");
    }

    private VirtualTableScenario GetScenario(String extraLightCard) {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("extra", extraLightCard);
                    put("thrown", "12_49");
                    put("thrownLater", "220_10"); // Thrown Back, another Virtual version
                    put("wedge", "2_23");
                    put("slip1", "2_47");
                    put("slip2", "2_47");
                }},
                new HashMap<>() {{
                    put("drop", "1108_32");
                    put("search1", "4_152");
                    put("search2", "9_137");
                    put("found1", "1_262");
                    put("found2", "1_178");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                TwelveShieldsOutsideDeck,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void DropStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("drop").getBlueprint();
        assertEquals("Drop!", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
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
    public void DropStartsTheGameOnTableWithTwelveDefensiveShieldsUnderIt() {
        var scn = GetScenario();
        var card = scn.GetDSCard("drop");
        scn.StartGame();
        assertInZone(Zone.SIDE_OF_TABLE, card);
        assertEquals(12, scn.GetStackedCards(card).size());
        assertEquals(Zone.STACKED_FACE_DOWN, scn.GetDSCard("shield1").getZone());
    }

    @Test
    public void DropPlaysACardFromUnderItOnlyFourTimesPerGame() {
        var scn = GetScenario();
        var card = scn.GetDSCard("drop");
        scn.StartGame();
        scn.SkipToDSTurn(Phase.CONTROL);
        for (String shield : new String[]{"shield3", "shield4", "shield9", "shield10"}) {
            scn.DSUseCardAction(card, "Play a card");
            scn.DSChooseCard(scn.GetDSCard(shield));
            scn.PassAllResponses();
            assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard(shield));
            scn.LSPass();
        }
        assertFalse(scn.DSCardActionAvailable(card, "Play a card"));
    }

    /** Dark takes a card into hand from Reserve Deck for the given time this turn. */
    private void darkUploads(VirtualTableScenario scn, int time) {
        scn.MoveCardsToBottomOfDSReserveDeck(scn.GetDSCard("found" + time));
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
        return scn.DecisionAvailable(playerId, "optional responses") && scn.ActionAvailable(playerId, scn.GetDSCard("drop"), CLAUSE);
    }

    private void passUntilClauseOrPhaseAction(VirtualTableScenario scn) {
        while (scn.GetCurrentDecision().getText().toLowerCase().contains("optional response")
                && !clauseOffered(scn, scn.DS) && !clauseOffered(scn, scn.LS)) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
    }

    private VirtualTableScenario darkControlPhase() {
        var scn = GetScenario();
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
    public void DropSecondUploadInATurnLetsOpponentDrawAndActivate() {
        var scn = afterDarksSecondUpload();
        int hand = scn.GetLSHandCount();
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetDSCard("drop"), CLAUSE);
        scn.LSChoose("Both");
        scn.PassAllResponses();
        assertEquals(hand + 1, scn.GetLSHandCount());
        assertEquals(force + 1, scn.GetLSForcePileCount());
    }

    @Test
    public void DropOpponentMayOnlyDraw() {
        var scn = afterDarksSecondUpload();
        int hand = scn.GetLSHandCount();
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetDSCard("drop"), CLAUSE);
        scn.LSChoose("Only draw top card");
        scn.PassAllResponses();
        assertEquals(hand + 1, scn.GetLSHandCount());
        assertEquals(force, scn.GetLSForcePileCount());
    }

    @Test
    public void DropOpponentMayOnlyActivate() {
        var scn = afterDarksSecondUpload();
        int hand = scn.GetLSHandCount();
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetDSCard("drop"), CLAUSE);
        scn.LSChoose("Only activate 1 Force");
        scn.PassAllResponses();
        assertEquals(hand, scn.GetLSHandCount());
        assertEquals(force + 1, scn.GetLSForcePileCount());
    }

    @Test
    public void DropOpponentMayDecline() {
        var scn = afterDarksSecondUpload();
        int hand = scn.GetLSHandCount();
        int force = scn.GetLSForcePileCount();
        assertTrue(clauseOffered(scn, scn.LS));
        scn.PassAllResponses();
        assertEquals(hand, scn.GetLSHandCount());
        assertEquals(force, scn.GetLSForcePileCount());
    }

    @Test
    public void DropLightsSecondUploadInATurnBenefitsDark() {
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
        scn.DSUseCardAction(scn.GetDSCard("drop"), CLAUSE);
        scn.DSChoose("Both");
        scn.PassAllResponses();
        assertEquals(hand + 1, scn.GetDSHandCount());
        assertEquals(force + 1, scn.GetDSForcePileCount());
    }

    @Test
    public void DropCountsUploadsAnewEachTurn() {
        var scn = darkControlPhase();
        darkUploads(scn, 1);
        scn.SkipToLSTurn();
        scn.SkipToDSTurn();
        scn.EnsureDSForcePile(2);
        scn.SkipToPhase(Phase.CONTROL);
        darkUploads(scn, 2);
        assertTrue(scn.AwaitingLSControlPhaseActions());
    }

    /** Dark uploads twice in a turn with the named Light card on table. */
    private VirtualTableScenario twoUploadsWith(String key) {
        var scn = darkControlPhase();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard(key));
        darkUploads(scn, 1);
        scn.LSPass();
        darkUploads(scn, 2);
        return scn;
    }

    @Test
    public void DropStillWorksWithTheOriginalThrownBackOnTable() {
        var scn = twoUploadsWith("thrown");
        assertTrue(clauseOffered(scn, scn.LS));
    }

    @Test
    public void DropGivesNothingWithTheSet8ThrownBackOnTable() {
        var scn = GetScenario("1108_21");
        scn.StartGame();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("extra"));
        scn.MoveCardsToDSHand(scn.GetDSCard("search1"), scn.GetDSCard("search2"));
        scn.SkipToDSTurn();
        scn.EnsureDSForcePile(4);
        scn.SkipToPhase(Phase.CONTROL);
        darkUploads(scn, 1);
        scn.LSPass();
        darkUploads(scn, 2);
        assertFalse(clauseOffered(scn, scn.LS));
    }

    @Test
    public void DropGivesNothingWithTheSet15AngerFearAggressionOnTable() {
        var scn = GetScenario("1115_1");
        scn.StartGame();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("extra"));
        scn.MoveCardsToDSHand(scn.GetDSCard("search1"), scn.GetDSCard("search2"));
        scn.SkipToDSTurn();
        scn.EnsureDSForcePile(4);
        scn.SkipToPhase(Phase.CONTROL);
        darkUploads(scn, 1);
        scn.LSPass();
        darkUploads(scn, 2);
        assertFalse(clauseOffered(scn, scn.LS));
    }

    @Test
    public void DropStillWorksWithAnotherVirtualThrownBackOnTable() {
        var scn = twoUploadsWith("thrownLater");
        assertTrue(clauseOffered(scn, scn.LS));
    }
}
