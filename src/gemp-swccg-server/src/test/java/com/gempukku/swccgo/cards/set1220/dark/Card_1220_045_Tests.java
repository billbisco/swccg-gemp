package com.gempukku.swccgo.cards.set1220.dark;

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

public class Card_1220_045_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("han", "1_11");
                    put("bacta", "3_32");
                }},
                new HashMap<>() {{
                    put("delivery", "1220_45");
                    put("console", "5_107");
                    put("chamber", "5_166");
                    put("tower", "5_172");
                    put("vader", "1_168");
                    put("decree", "8_123");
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
    public void SpecialDeliveryStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("delivery").getBlueprint();

        assertEquals("Special Delivery", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.EFFECT);
            add(Icon.LEGACY_BLOCK_2);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_2, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void SpecialDeliveryDeploysOnTable() {
        var scn = GetScenario();
        var delivery = scn.GetDSCard("delivery");

        scn.StartGame();
        scn.MoveCardsToDSHand(delivery);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertTrue(scn.DSCardPlayAvailable(delivery));
        scn.DSPlayCard(delivery);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, delivery);
    }

    private void deployPhaseWithConsole(VirtualTableScenario scn, boolean withConsole) {
        var chamber = scn.GetDSCard("chamber");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("delivery"));
        scn.MoveLocationToTable(chamber);
        if (withConsole) {
            scn.AttachCardsTo(chamber, scn.GetDSCard("console"));
        }
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("decree"));
    }

    @Test
    public void SpecialDeliveryDeploysAnEffectFromReserveDeckForOneForceWithTheConsoleOnTable() {
        var scn = GetScenario();
        var delivery = scn.GetDSCard("delivery");
        var decree = scn.GetDSCard("decree");
        deployPhaseWithConsole(scn, true);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(delivery, "Deploy an Effect");
        scn.PassAllResponses();
        scn.DSChooseCard(decree);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, decree);
        assertEquals(force - 1, scn.GetDSForcePileCount());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(delivery, "Deploy an Effect"));
    }

    @Test
    public void SpecialDeliveryDeploysNoEffectWithoutTheConsole() {
        var scn = GetScenario();
        deployPhaseWithConsole(scn, false);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("delivery"), "Deploy an Effect"));
    }

    /** Han is forfeited from a battle and Light Side starts to place him in Bacta Tank. */
    private boolean captureOffered(VirtualTableScenario scn, boolean withPrison) {
        var site = scn.GetDSStartingLocation();
        var han = scn.GetLSCard("han");
        var bacta = scn.GetLSCard("bacta");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("delivery"));
        scn.MoveCardsToLSSideOfTable(bacta);
        if (withPrison) {
            scn.MoveLocationToTable(scn.GetDSCard("tower"));
        }
        scn.MoveCardsToLocation(site, han, scn.GetDSCard("vader"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.EnsureDSForcePile(1);
        scn.DSInitiateBattle(site);
        scn.SkipToDamageSegment(false);
        scn.DrainDSForcePileTo(0);
        scn.DSPass();
        scn.LSChooseCard(han);
        scn.PlayerPass(scn.DS);
        assertTrue(offered(scn, scn.LS, null, "Stack "));
        scn.LSChooseAction("Stack ");
        return offered(scn, scn.DS, scn.GetDSCard("delivery"), "Capture");
    }

    @Test
    public void SpecialDeliveryMayImprisonACharacterAboutToLeaveTheLostPileByLosingOneForce() {
        var scn = GetScenario();
        var han = scn.GetLSCard("han");
        assertTrue(captureOffered(scn, true));
        scn.DSUseCardAction(scn.GetDSCard("delivery"), "Capture");
        scn.PassAllResponses();
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        scn.DSChoose("mprison");
        scn.PassAllResponses();
        assertTrue(han.isCaptive());
        assertTrue(han.isImprisoned());
        assertEquals(1, scn.GetDSLostPileCount());
        assertEquals(0, scn.GetStackedCards(scn.GetLSCard("bacta")).size());
    }

    @Test
    public void SpecialDeliveryMayLetTheCharacterEscape() {
        var scn = GetScenario();
        var han = scn.GetLSCard("han");
        assertTrue(captureOffered(scn, true));
        scn.DSUseCardAction(scn.GetDSCard("delivery"), "Capture");
        scn.PassAllResponses();
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        scn.DSChoose("scape");
        scn.PassAllResponses();
        assertTrue(scn.GetLSUsedPile().contains(han));
    }

    @Test
    public void SpecialDeliveryMayBeDeclined() {
        var scn = GetScenario();
        var han = scn.GetLSCard("han");
        assertTrue(captureOffered(scn, true));
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(scn.GetLSCard("bacta"), han));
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
