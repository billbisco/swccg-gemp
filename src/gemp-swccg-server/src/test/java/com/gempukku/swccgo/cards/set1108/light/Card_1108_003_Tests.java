package com.gempukku.swccgo.cards.set1108.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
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
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1108_003_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("bg", "1108_3");
                    put("grimtaash", "2_49");
                    put("slug", "1_53");
                }},
                new HashMap<>() {{
                    put("sense", "1_267");
                    put("vader", "1_168");
                    put("molator", "1_225");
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
    public void BgJ38StatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("bg").getBlueprint();
        assertEquals("BG-J38", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{

        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{

        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DROID);
            add(Icon.JABBAS_PALACE);        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_8, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void BgJ38YourDejariksAreDestinyPlusTwo() {
        var scn = GetScenario();
        var slug = scn.GetLSCard("slug");
        var grimtaash = scn.GetLSCard("grimtaash");
        var opponents = scn.GetDSCard("molator");
        scn.StartGame();
        assertEquals(3, scn.GetDestiny(slug));
        int opponentsPrinted = scn.GetDestiny(opponents);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("bg"));
        scn.SkipToLSTurn();
        assertEquals(5, scn.GetDestiny(slug));
        assertEquals(4, scn.GetDestiny(grimtaash));
        assertEquals(opponentsPrinted, scn.GetDestiny(opponents));
    }

    /** Opponent has 13 cards in hand and Vader on table; you play Grimtaash and opponent may answer with Sense. */
    private boolean opponentMaySenseGrimtaash(VirtualTableScenario scn, boolean withBg) {
        var grimtaash = scn.GetLSCard("grimtaash");
        var sense = scn.GetDSCard("sense");
        scn.StartGame();
        if (withBg) {
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("bg"));
        }
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        scn.MoveCardsToDSHand(sense);
        scn.MoveCardsToLSHand(grimtaash);
        while (scn.GetDSHandCount() < 13) {
            scn.MoveCardsToDSHand(scn.GetTopOfDSReserveDeck());
        }
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(1);
        scn.LSPlayCard(grimtaash);
        return offered(scn, scn.DS, sense, "");
    }

    @Test
    public void BgJ38GrimtaashIsImmuneToSense() {
        var scn = GetScenario();
        assertFalse(opponentMaySenseGrimtaash(scn, true));
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetLSCard("grimtaash"));
    }

    @Test
    public void BgJ38GrimtaashMayBeCanceledBySenseWithoutHim() {
        var scn = GetScenario();
        assertTrue(opponentMaySenseGrimtaash(scn, false));
    }

    @Test
    public void BgJ38TakesGrimtaashIntoHandFromReserveDeckOncePerTurn() {
        var scn = GetScenario();
        var bg = scn.GetLSCard("bg");
        var grimtaash = scn.GetLSCard("grimtaash");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), bg);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSPass();
        scn.MoveCardsToTopOfLSReserveDeck(grimtaash);
        scn.LSUseCardAction(bg, "Grimtaash");
        scn.PassAllResponses();
        scn.LSChooseCard(grimtaash);
        scn.PassAllResponses();
        assertInHand(grimtaash);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(bg, "Grimtaash"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.LSCardActionAvailable(bg, "Grimtaash"));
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
