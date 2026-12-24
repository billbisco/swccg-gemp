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

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_1230_052_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("chewie", "2_3");
                    put("han", "1_11");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("wookiee", "1230_52");
                    put("plaza", "7_270");
                    put("vader", "1_168");
                    put("blaster", "1_317");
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
    public void WoundedWookieeStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("wookiee").getBlueprint();
        assertEquals("Wounded Wookiee", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{ add(CardType.INTERRUPT); }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.INTERRUPT);
            add(Icon.LEGACY_BLOCK_3);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_3, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void WoundedWookieeStaysInHandUntilPlayed() {
        var scn = GetScenario();
        var card = scn.GetDSCard("wookiee");
        scn.StartGame();
        scn.MoveCardsToDSHand(card);
        scn.SkipToDSTurn();
        assertEquals(Zone.HAND, card.getZone());
        assertEquals(2, scn.GetDestiny(card), scn.epsilon);
    }

    /** A blaster fired by Vader hits this Light Side character, then you play the Interrupt. */
    private int powerAddedAfterHit(VirtualTableScenario scn, String targetKey) {
        var site = scn.GetDSStartingLocation();
        var vader = scn.GetDSCard("vader");
        var interrupt = scn.GetDSCard("wookiee");
        var target = scn.GetLSCard(targetKey);
        scn.StartGame();
        scn.MoveCardsToLocation(site, vader, target);
        scn.AttachCardsTo(vader, scn.GetDSCard("blaster"));
        scn.MoveCardsToDSHand(interrupt);
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.EnsureDSForcePile(3);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        scn.PrepareDSDestiny(2);
        scn.PrepareDSDestiny(3);
        scn.PrepareDSDestiny(7);
        int power = scn.GetDSTotalPower();
        scn.DSUseCardAction(scn.GetDSCard("blaster"), "Fire");
        scn.DSChooseCard(target);
        assertTrue(offered(scn, scn.DS, interrupt, "total power"));
        scn.DSPlayCard(interrupt, "total power");
        scn.PassAllResponses();
        assertTrue(target.isHit());
        assertTrue(scn.GetDSUsedPile().contains(interrupt));
        return scn.GetDSTotalPower() - power;
    }

    @Test
    public void WoundedWookieeAddsOneDestinyToTotalPowerAndTakesTheCardIntoHand() {
        var scn = GetScenario();
        assertEquals(3, powerAddedAfterHit(scn, "han"));
        assertInHand(scn.GetDSDestiny(3));
    }

    @Test
    public void WoundedWookieeAddsTwoDestinyWhenAWookieeWasHit() {
        var scn = GetScenario();
        assertEquals(5, powerAddedAfterHit(scn, "chewie"));
        assertInHand(scn.GetDSDestiny(3), scn.GetDSDestiny(2));
    }

    /** Light Side drains at Marketplace; you lose the Force and may play the Interrupt. */
    private void lostTwoForceToForceDrain(VirtualTableScenario scn) {
        var plaza = scn.GetDSCard("plaza");
        scn.StartGame();
        scn.MoveLocationToTable(plaza);
        scn.MoveCardsToLocation(plaza, scn.GetLSCard("trooper"));
        scn.MoveCardsToDSHand(scn.GetDSCard("wookiee"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(plaza);
        scn.PassAllResponses();
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        scn.DSPayForceLossFromReserveDeck();
    }

    @Test
    public void WoundedWookieeDrawsUpToAsManyCardsAsLostToAForceDrain() {
        var scn = GetScenario();
        var interrupt = scn.GetDSCard("wookiee");
        lostTwoForceToForceDrain(scn);
        assertTrue(offered(scn, scn.DS, interrupt, "Draw up to 2"));
        int hand = scn.GetDSHandCount();
        scn.DSPlayCard(interrupt, "Draw up to 2");
        scn.PassAllResponses();
        assertEquals(2, scn.DSGetChoiceMax());
        scn.DSDecided(2);
        scn.PassAllResponses();
        assertEquals(hand - 1 + 2, scn.GetDSHandCount());
    }

    @Test
    public void WoundedWookieeMayDrawFewerCards() {
        var scn = GetScenario();
        var interrupt = scn.GetDSCard("wookiee");
        lostTwoForceToForceDrain(scn);
        assertTrue(offered(scn, scn.DS, interrupt, "Draw up to 2"));
        int hand = scn.GetDSHandCount();
        scn.DSPlayCard(interrupt, "Draw up to 2");
        scn.PassAllResponses();
        scn.DSDecided(1);
        scn.PassAllResponses();
        assertEquals(hand - 1 + 1, scn.GetDSHandCount());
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
