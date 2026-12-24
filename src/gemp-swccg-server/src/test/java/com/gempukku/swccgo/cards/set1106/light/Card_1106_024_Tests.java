package com.gempukku.swccgo.cards.set1106.light;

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

public class Card_1106_024_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("display", "1106_24");
                    put("bothan", "7_5");
                    put("stunning", "2_45");
                    put("xwing", "1_146");
                    put("tatooine", "1_127");
                    put("han", "1_11");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("jquille", "6_110");
                    put("trooper", "1_194");
                    put("leader", "2_140");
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
    public void WeaponsDisplayStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("display").getBlueprint();

        assertEquals("Weapons Display", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEFENSIVE_SHIELD);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEFENSIVE_SHIELD);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_6, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void WeaponsDisplayPlaysOnTable() {
        var scn = GetScenario();
        var display = scn.GetLSCard("display");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(display);
        assertInZone(Zone.SIDE_OF_TABLE, display);
    }

    @Test
    public void WeaponsDisplayOpponentLosesTwoForceForExcludingYourCharacter() {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        var jquille = scn.GetDSCard("jquille");
        var bothan = scn.GetLSCard("bothan");
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("display"));
        scn.MoveCardsToLocation(site, jquille, bothan, scn.GetLSCard("han"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.EnsureDSForcePile(1);
        scn.DSUseCardAction(site, "Initiate battle");
        assertTrue(offered(scn, scn.DS, jquille, ""));
        scn.DSUseCardAction(jquille);
        if (scn.DSHasCardChoiceAvailable(bothan)) {
            scn.DSChooseCard(bothan);
        }
        scn.PassAllResponses();
        assertTrue(scn.AwaitingDSForceLossPayment());
        scn.DSPayRemainingForceLossFromReserveDeck();
        assertEquals(2, scn.GetDSLostPileCount());
        assertFalse(scn.IsParticipatingInBattle(bothan));
    }

    @Test
    public void WeaponsDisplayExcludingSeveralCharactersAtOnceCostsTwoForce() {
        var scn = GetScenario();
        var site = scn.GetLSStartingLocation();
        var leader = scn.GetDSCard("leader");
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("display"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("jquille"), scn.GetDSCard("trooper"), scn.GetLSCard("bothan"), scn.GetLSCard("han"));
        scn.MoveCardsToDSHand(leader);
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.EnsureDSForcePile(3);
        scn.DSUseCardAction(site, "Initiate battle");
        assertTrue(offered(scn, scn.DS, leader, ""));
        scn.DSPlayCard(leader);
        scn.PassAllResponses();
        assertTrue(scn.AwaitingDSForceLossPayment());
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.AwaitingDSForceLossPayment());
        // two Force and the Interrupt itself
        assertEquals(3, scn.GetDSLostPileCount());
    }

    @Test
    public void WeaponsDisplayDoesNotPunishYourOwnExclusions() {
        var scn = GetScenario();
        var site = scn.GetLSStartingLocation();
        var stunning = scn.GetLSCard("stunning");
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("display"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("jquille"), scn.GetDSCard("trooper"), scn.GetLSCard("bothan"), scn.GetLSCard("han"));
        scn.MoveCardsToLSHand(stunning);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureLSForcePile(3);
        scn.LSUseCardAction(site, "Initiate battle");
        assertTrue(offered(scn, scn.LS, stunning, ""));
        scn.LSPlayCard(stunning);
        scn.PassAllResponses();
        assertFalse(scn.IsParticipatingInBattle(scn.GetLSCard("han")));
        assertFalse(scn.AwaitingDSForceLossPayment());
        assertFalse(scn.AwaitingLSForceLossPayment());
    }

    /** Opponent's turn ends; you control Chasm Walkway and maybe Tatooine, with one card in your Lost Pile. */
    private boolean retrievalOfferedAtEndOfOpponentsTurn(VirtualTableScenario scn, boolean controlSystem, boolean deployAbility, boolean battle) {
        var system = scn.GetLSCard("tatooine");
        var trooper = scn.GetDSCard("trooper");
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("display"));
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("bothan"));
        if (controlSystem) {
            scn.MoveCardsToLocation(system, scn.GetLSCard("xwing"));
        }
        if (battle) {
            scn.MoveCardsToLocation(marketplace, scn.GetDSCard("vader"), scn.GetLSCard("han"));
        }
        scn.MoveCardsToDSHand(trooper);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.EnsureDSForcePile(3);
        if (deployAbility) {
            scn.DSDeployCard(trooper);
            scn.DSChooseCard(marketplace);
            scn.PassAllResponses();
        }
        if (battle) {
            scn.SkipToPhase(Phase.BATTLE);
            scn.DSInitiateBattle(marketplace);
            scn.SkipToDamageSegment(false);
            while (scn.AwaitingLSBattleDamagePayment()) {
                scn.LSPayBattleDamageFromReserveDeck();
            }
            scn.PassAllResponses();
            scn.PassDamageSegmentActions();
            scn.PassAllResponses();
        }
        scn.SkipToPhase(Phase.DRAW);
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSFiller(1));
        scn.PassDrawActions();
        return offered(scn, scn.LS, scn.GetLSCard("display"), "Retrieve 1 Force");
    }

    @Test
    public void WeaponsDisplayMayRetrieveOneForceAtTheEndOfOpponentsTurn() {
        var scn = GetScenario();
        assertTrue(retrievalOfferedAtEndOfOpponentsTurn(scn, true, true, false));
        int lost = scn.GetLSLostPileCount();
        scn.LSUseCardAction(scn.GetLSCard("display"));
        scn.PassAllResponses();
        assertEquals(lost - 1, scn.GetLSLostPileCount());
    }

    @Test
    public void WeaponsDisplayYouMayDeclineToRetrieve() {
        var scn = GetScenario();
        assertTrue(retrievalOfferedAtEndOfOpponentsTurn(scn, true, true, false));
        int lost = scn.GetLSLostPileCount();
        scn.PassAllResponses();
        assertEquals(lost, scn.GetLSLostPileCount());
    }

    @Test
    public void WeaponsDisplayDoesNotRetrieveUnlessYouControlASiteAndASystem() {
        var scn = GetScenario();
        assertFalse(retrievalOfferedAtEndOfOpponentsTurn(scn, false, true, false));
    }

    @Test
    public void WeaponsDisplayDoesNotRetrieveIfOpponentDeployedNoCardWithAbility() {
        var scn = GetScenario();
        assertFalse(retrievalOfferedAtEndOfOpponentsTurn(scn, true, false, false));
    }

    @Test
    public void WeaponsDisplayDoesNotRetrieveIfOpponentInitiatedABattle() {
        var scn = GetScenario();
        assertFalse(retrievalOfferedAtEndOfOpponentsTurn(scn, true, true, true));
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
