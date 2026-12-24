package com.gempukku.swccgo.cards.set1110.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_1110_011_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("han", "1_11");
                    put("madine", "8_14");
                    put("scout", "3_16");
                    put("mothma", "8_22");
                    put("trooper", "1_28");
                    put("threepio", "11_13");
                    put("assignments", "9_39");
                    put("xwing", "2_71");
                    put("luke", "1_19");
                    put("one", "1_17");
                    put("two", "1_22");
                    put("warroom", "9_58");
                    put("system", "1_127");
                }},
                new HashMap<>() {{
                    put("shocking", "1110_11");
                }},
                30, 30,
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
    public void ShockingRevelationStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("shocking").getBlueprint();

        assertEquals("Shocking Revelation", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.INTERRUPT);        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_10, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    /** Passes optional responses until the card has one to offer the player. */
    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        for (int i = 0; i < 30 && scn.GetCurrentDecision().getText().toLowerCase().contains("optional response"); i++) {
            if (scn.GetDecidingPlayer().equals(player) && scn.ActionAvailable(player, card, null))
                return true;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }

    private VirtualTableScenario DeployPhaseWithHand(String... hand) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("warroom"));
        scn.MoveCardsToLocation(scn.GetLSCard("warroom"), scn.GetLSCard("madine"), scn.GetLSCard("mothma"), scn.GetLSCard("threepio"));
        scn.MoveLocationToTable(scn.GetLSCard("system"));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("assignments"));
        scn.MoveCardsToDSHand(scn.GetDSCard("shocking"));
        scn.SkipToLSTurn(Phase.CONTROL);
        while (scn.GetLSHandCount() > 0)
            scn.MoveCardsToBottomOfLSReserveDeck((PhysicalCardImpl) scn.GetLSHand().getFirst());
        for (String card : hand)
            scn.MoveCardsToLSHand(scn.GetLSCard(card));
        scn.SkipToPhase(Phase.DEPLOY);
        return scn;
    }

    private VirtualTableScenario OpponentTakesScout(String... hand) {
        var scn = DeployPhaseWithHand(hand);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("scout"));
        scn.LSUseCardAction(scn.GetLSCard("madine"));
        scn.PassAllResponses();
        scn.LSChooseCard(scn.GetLSCard("scout"));
        assertTrue(Offered(scn, scn.DS, scn.GetDSCard("shocking")));
        return scn;
    }

    @Test
    public void ShockingRevelationMakesOpponentPlaceTwoOtherCardsAfterTakingCharacter() {
        var scn = OpponentTakesScout("han", "one", "two");
        scn.DSPlayCard(scn.GetDSCard("shocking"));
        scn.PassAllResponses();
        assertEquals(1, scn.LSGetChoiceMin());
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetLSCard("scout")));
        scn.LSChooseCard(scn.GetLSCard("one"));
        scn.PassAllResponses();
        assertEquals(1, scn.LSGetChoiceMin());
        scn.LSChooseCard(scn.GetLSCard("two"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("scout"), scn.GetLSCard("han"));
        assertInZone(Zone.USED_PILE, scn.GetLSCard("one"), scn.GetLSCard("two"));
        assertInZone(Zone.USED_PILE, scn.GetDSCard("shocking"));
    }

    @Test
    public void ShockingRevelationPlacesOnlyOneCardWhenOpponentHasNoSecond() {
        var scn = OpponentTakesScout("one");
        scn.DSPlayCard(scn.GetDSCard("shocking"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("scout"));
        assertInZone(Zone.USED_PILE, scn.GetLSCard("one"));
    }

    @Test
    public void ShockingRevelationAppliesWhenOpponentDeploysCharacterFromReserveDeck() {
        var scn = DeployPhaseWithHand("one", "two");
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("trooper"));
        scn.LSUseCardAction(scn.GetLSCard("mothma"));
        scn.PassAllResponses();
        scn.LSChooseCard(scn.GetLSCard("trooper"));
        scn.LSChooseCard(scn.GetLSStartingLocation());
        assertTrue(Offered(scn, scn.DS, scn.GetDSCard("shocking")));
    }

    @Test
    public void ShockingRevelationAppliesWhenOpponentDrawsUsingCharactersGameText() {
        var scn = DeployPhaseWithHand("han", "one", "two");
        scn.LSUseCardAction(scn.GetLSCard("threepio"));
        scn.LSChooseCard(scn.GetLSCard("han"));
        assertTrue(Offered(scn, scn.DS, scn.GetDSCard("shocking")));
    }

    @Test
    public void ShockingRevelationIgnoresNormalDrawFromForcePile() {
        var scn = DeployPhaseWithHand("one", "two");
        scn.MoveCardsToTopOfLSForcePile(scn.GetLSCard("scout"));
        scn.SkipToPhase(Phase.DRAW);
        scn.LSUseCardAction(scn.GetLSCard("scout"));
        assertFalse(Offered(scn, scn.DS, scn.GetDSCard("shocking")));
        assertInHand(scn.GetLSCard("scout"));
    }

    @Test
    public void ShockingRevelationIgnoresEffectWithMatchingInGameText() {
        var scn = DeployPhaseWithHand("xwing", "one", "two");
        scn.LSActivateForceCheat(8);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("luke"));
        scn.LSUseCardAction(scn.GetLSCard("assignments"));
        System.out.println("DBGf "+scn.DescribeDecision(scn.GetDecidingPlayer()));
        scn.LSChooseCard(scn.GetLSCard("xwing"));
        scn.PassAllResponses();
        System.out.println("DBGf "+scn.DescribeDecision(scn.GetDecidingPlayer()));
        scn.LSChooseCard(scn.GetLSCard("luke"));
        for (int i = 0; i < 6; i++) { System.out.println("DBGf "+scn.DescribeDecision(scn.GetDecidingPlayer())+scn.GetAvailableActions(scn.GetDecidingPlayer())); scn.PassAllResponses(); }
    }
}
