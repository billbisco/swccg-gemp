package com.gempukku.swccgo.cards.set1106.dark;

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
import com.gempukku.swccgo.game.PhysicalCardImpl;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1106_038_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("ability", "5_20");
                    put("hut", "1_134");
                    put("bothan", "7_5");
                    put("bothan2", "7_5");
                }},
                new HashMap<>() {{
                    put("decree", "1106_38");
                    put("trooper", "1_194");
                    put("trooper2", "1_194");
                    put("wastes", "1_293");
                    put("ds2", "7_270");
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
    public void ImperialDecreeStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("decree").getBlueprint();

        assertEquals("Imperial Decree", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.EFFECT);        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_6, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void ImperialDecreeDeploysOnTable() {
        var scn = GetScenario();
        var decree = scn.GetDSCard("decree");

        scn.StartGame();
        scn.MoveCardsToDSHand(decree);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertTrue(scn.DSDeployAvailable(decree));
        scn.DSDeployCard(decree);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, decree);
    }

    /** Obi-Wan's Hut gives Light Side two icons and Dark Side none; both starting sites give one each. */
    private void startOfYourTurn(VirtualTableScenario scn) {
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("decree"));
        scn.MoveLocationToTable(scn.GetLSCard("hut"));
        scn.SkipToLSTurn(Phase.DRAW);
        scn.PassDrawActions();
    }

    @Test
    public void ImperialDecreeMayLoseOneForceToActivateUsingLightSideIcons() {
        var scn = GetScenario();
        var decree = scn.GetDSCard("decree");
        startOfYourTurn(scn);
        assertTrue(offered(scn, scn.DS, decree, "Light Side icons"));
        scn.DSUseCardAction(decree, "Light Side icons");
        scn.PassAllResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(1, scn.GetDSLostPileCount());
        scn.DSChooseAction("Activate Force");
        assertEquals(5, scn.DSGetChoiceMax());
    }

    @Test
    public void ImperialDecreeDecliningKeepsYourOwnIconsAndForce() {
        var scn = GetScenario();
        startOfYourTurn(scn);
        assertTrue(offered(scn, scn.DS, scn.GetDSCard("decree"), "Light Side icons"));
        scn.PassAllResponses();
        assertEquals(0, scn.GetDSLostPileCount());
        scn.DSChooseAction("Activate Force");
        assertEquals(3, scn.DSGetChoiceMax());
    }

    @Test
    public void ImperialDecreeIsNotOfferedAtTheStartOfOpponentsTurn() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("decree"));
        scn.SkipToDSTurn(Phase.DRAW);
        scn.PassDrawActions();
        assertFalse(offered(scn, scn.DS, scn.GetDSCard("decree"), "Light Side icons"));
    }

    /** Opponent's Effect makes you lose 2 Force at the end of your deploy phase; you occupy this many battlegrounds. */
    private void aboutToLoseTwoForceToOpponentsEffect(VirtualTableScenario scn, int battlegrounds) {
        var wastes = scn.GetDSCard("wastes");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("decree"));
        scn.MoveLocationToTable(wastes);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("bothan"), scn.GetLSCard("bothan2"));
        if (battlegrounds > 0) {
            scn.MoveCardsToLocation(wastes, scn.GetDSCard("trooper"));
        }
        if (battlegrounds > 1) {
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("trooper2"));
        }
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("ability"));
        scn.DSPass();
        scn.LSPass();
    }

    @Test
    public void ImperialDecreeReducesForceLossFromOpponentsCard() {
        var scn = GetScenario();
        aboutToLoseTwoForceToOpponentsEffect(scn, 1);
        assertTrue(offered(scn, scn.DS, scn.GetDSCard("decree"), "Reduce Force loss by 1"));
        scn.DSUseCardAction(scn.GetDSCard("decree"));
        scn.PassAllResponses();
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.AwaitingDSForceLossPayment());
        assertEquals(1, scn.GetDSLostPileCount());
    }

    @Test
    public void ImperialDecreeReducesForceLossToAMinimumOfOne() {
        var scn = GetScenario();
        aboutToLoseTwoForceToOpponentsEffect(scn, 2);
        assertTrue(offered(scn, scn.DS, scn.GetDSCard("decree"), "Reduce Force loss by 2"));
        scn.DSUseCardAction(scn.GetDSCard("decree"));
        scn.PassAllResponses();
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(1, scn.GetDSLostPileCount());
    }

    @Test
    public void ImperialDecreeDoesNotReduceWithoutAnOccupiedBattleground() {
        var scn = GetScenario();
        aboutToLoseTwoForceToOpponentsEffect(scn, 0);
        assertFalse(offered(scn, scn.DS, scn.GetDSCard("decree"), "Reduce"));
        assertTrue(scn.AwaitingDSForceLossPayment());
    }

    @Test
    public void ImperialDecreeDoesNotReduceForceDrainLoss() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("decree"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("trooper"));
        scn.MoveLocationToTable(scn.GetDSCard("ds2"));
        scn.MoveCardsToLocation(scn.GetDSCard("ds2"), scn.GetLSCard("bothan"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(scn.GetDSCard("ds2"));
        assertFalse(offered(scn, scn.DS, scn.GetDSCard("decree"), "Reduce"));
        assertTrue(scn.AwaitingDSForceLossPayment());
    }

    @Test
    public void ImperialDecreeDoesNotReduceBattleDamage() {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("decree"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("trooper"), scn.GetLSCard("bothan"), scn.GetLSCard("bothan2"), scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureLSForcePile(1);
        scn.LSInitiateBattle(site);
        scn.SkipToDamageSegment(false);
        scn.LSPass();
        assertFalse(offered(scn, scn.DS, scn.GetDSCard("decree"), "Reduce"));
        assertTrue(scn.GetUnpaidDSBattleDamage() > 1);
    }

    /** Passes optional responses until this response is offered to this player; false if there are none left. */
    private boolean offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        for (int i = 0; i < 80; i++) {
            var decision = scn.GetCurrentDecision();
            if (decision == null || !decision.getText().contains("ptional response")) {
                return false;
            }
            if (player.equals(scn.GetDecidingPlayer()) && scn.ActionAvailable(player, card, text)) {
                return true;
            }
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }
}
