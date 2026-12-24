package com.gempukku.swccgo.cards.set1230.dark;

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

public class Card_1230_045_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("bothan", "7_5");
                    put("han", "1_11");
                }},
                new HashMap<>() {{
                    put("tyranny", "1230_45");
                    put("vader", "1_168");
                    put("order", "8_123");
                    put("saber", "1_324");
                    put("trooper", "1_194");
                    put("fett", "5_91");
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
    public void ImperialTyrannyStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("tyranny").getBlueprint();
        assertEquals("Imperial Tyranny", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{ add(CardType.INTERRUPT); }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.INTERRUPT);
            add(Icon.LEGACY_BLOCK_3);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_3, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void ImperialTyrannyStaysInHandUntilPlayed() {
        var scn = GetScenario();
        var card = scn.GetDSCard("tyranny");
        scn.StartGame();
        scn.MoveCardsToDSHand(card);
        scn.SkipToDSTurn();
        assertEquals(Zone.HAND, card.getZone());
        assertEquals(4, scn.GetDestiny(card), scn.epsilon);
    }

    @Test
    public void ImperialTyrannyUsedDeploysEmpiresNewOrder() {
        var scn = GetScenario();
        var tyranny = scn.GetDSCard("tyranny");
        var order = scn.GetDSCard("order");
        scn.StartGame();
        scn.MoveCardsToDSHand(tyranny);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(order);
        scn.DSPlayCard(tyranny, "New Order");
        scn.PassAllResponses();
        scn.DSChooseCard(order);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, order);
        assertTrue(scn.GetDSUsedPile().contains(tyranny));
    }

    /** This Dark Side character wins a battle against Han and a Bothan Spy at Marketplace. */
    private boolean outOfPlayOffered(VirtualTableScenario scn, String winnerKey) {
        var site = scn.GetDSStartingLocation();
        var tyranny = scn.GetDSCard("tyranny");
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard(winnerKey), scn.GetLSCard("bothan"));
        scn.MoveCardsToDSHand(tyranny);
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.EnsureDSForcePile(1);
        scn.DSInitiateBattle(site);
        scn.SkipToDamageSegment(false);
        while (scn.GetUnpaidLSBattleDamage() > 0) {
            if (scn.AwaitingLSBattleDamagePayment()) {
                scn.LSPayBattleDamageFromReserveDeck();
            } else {
                scn.PlayerPass(scn.GetDecidingPlayer());
            }
        }
        for (int i = 0; i < 20 && scn.GetCurrentDecision() != null; i++) {
            String text = scn.GetCurrentDecision().getText();
            if (scn.DSDecisionAvailable("ptional response") && scn.DSCardPlayAvailable(tyranny, "out of play")) {
                return true;
            }
            if (!text.contains("ptional response") && !text.contains("damage segment")) {
                break;
            }
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }

    @Test
    public void ImperialTyrannyUsedPlacesAnAlienOutOfPlayWhenVaderJustWonABattleThere() {
        var scn = GetScenario();
        var tyranny = scn.GetDSCard("tyranny");
        var bothan = scn.GetLSCard("bothan");
        assertTrue(outOfPlayOffered(scn, "vader"));
        scn.DSPlayCard(tyranny, "out of play");
        scn.DSChooseCard(bothan);
        scn.PassAllResponses();
        assertInZone(Zone.OUT_OF_PLAY, bothan);
        assertTrue(scn.GetDSUsedPile().contains(tyranny));
    }

    @Test
    public void ImperialTyrannyNeedsVaderToWinTheBattle() {
        var scn = GetScenario();
        assertFalse(outOfPlayOffered(scn, "fett"));
    }

    private boolean lostOffered(VirtualTableScenario scn, boolean armed) {
        var site = scn.GetDSStartingLocation();
        var tyranny = scn.GetDSCard("tyranny");
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetLSCard("han"));
        if (armed) {
            scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("saber"));
        }
        scn.MoveCardsToDSHand(tyranny);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureLSForcePile(1);
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSFiller(1), scn.GetDSCard("trooper"));
        scn.LSUseCardAction(site, "Initiate battle");
        return offered(scn, scn.DS, tyranny, "Lost Pile");
    }

    @Test
    public void ImperialTyrannyLostPlacesTopCardOfYourLostPileOnReserveDeckWithACharacterWeaponThere() {
        var scn = GetScenario();
        var tyranny = scn.GetDSCard("tyranny");
        assertTrue(lostOffered(scn, true));
        var top = scn.GetTopOfDSLostPile();
        scn.DSPlayCard(tyranny, "Lost Pile");
        scn.PassAllResponses();
        assertEquals(top, scn.GetTopOfDSReserveDeck());
        assertInZone(Zone.TOP_OF_LOST_PILE, tyranny);
    }

    @Test
    public void ImperialTyrannyLostNeedsACharacterWeaponThere() {
        var scn = GetScenario();
        assertFalse(lostOffered(scn, false));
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
