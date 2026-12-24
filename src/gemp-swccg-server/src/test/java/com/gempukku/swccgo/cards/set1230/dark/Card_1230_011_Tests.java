package com.gempukku.swccgo.cards.set1230.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1230_011_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("countMeIn", "1109_5");
                    put("leia", "1_17");
                }},
                new HashMap<>() {{
                    put("renz", "1230_11");
                    put("cantina", "1_295");
                    put("wallen", "8_115");
                    put("tarl", "8_114");
                    put("trooper", "1_194");
                }},
                10,
                10,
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
    public void LieutenantRenzStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("renz").getBlueprint();

        assertEquals("Lieutenant Renz", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{

        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.WARRIOR);
            add(Icon.ENDOR);
            add(Icon.LEGACY_BLOCK_3);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_3, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    /** Renz is at Tatooine: Mos Eisley (one Light Side icon, two Dark Side icons). */
    private void renzAtMosEisley(VirtualTableScenario scn, String... stormtroopers) {
        var eisley = scn.GetDSCard("cantina");
        scn.StartGame();
        scn.MoveLocationToTable(eisley);
        scn.MoveCardsToLocation(eisley, scn.GetDSCard("renz"));
        for (String key : stormtroopers) {
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard(key));
        }
    }

    @Test
    public void LieutenantRenzForceDrainIsPlusTheNumberOfUniqueStormtroopersAtBattlegroundSites() {
        var scn = GetScenario();
        var renz = scn.GetDSCard("renz");
        renzAtMosEisley(scn, "wallen", "tarl", "trooper");
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSUseCardAction(renz, "Force drain");
        scn.PassForceDrainStartResponses();
        assertEquals(3, scn.GetForceDrainTotal());
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(3, scn.GetLSLostPileCount());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(renz, "Force drain"));
        assertFalse(scn.DSForceDrainAvailable(scn.GetDSCard("cantina")));
    }

    @Test
    public void LieutenantRenzMayInitiateHisForceDrainOnlyOncePerGame() {
        var scn = GetScenario();
        var renz = scn.GetDSCard("renz");
        renzAtMosEisley(scn);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSUseCardAction(renz, "Force drain");
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        scn.SkipToLSTurn();
        scn.SkipToDSTurn(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(renz, "Force drain"));
        assertTrue(scn.DSForceDrainAvailable(scn.GetDSCard("cantina")));
    }

    private boolean cancelOffered(VirtualTableScenario scn, boolean renzDrain) {
        var eisley = scn.GetDSCard("cantina");
        renzAtMosEisley(scn);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("leia"));
        scn.AttachCardsTo(scn.GetLSCard("leia"), scn.GetLSCard("countMeIn"));
        scn.SkipToDSTurn(Phase.CONTROL);
        if (renzDrain) {
            scn.DSUseCardAction(scn.GetDSCard("renz"), "Force drain");
        } else {
            scn.DSForceDrainAt(eisley);
        }
        return offered(scn, scn.LS, scn.GetLSCard("countMeIn"), "cancel Force drain");
    }

    @Test
    public void LieutenantRenzForceDrainCannotBeCanceled() {
        var scn = GetScenario();
        assertFalse(cancelOffered(scn, true));
    }

    @Test
    public void LieutenantRenzOrdinaryForceDrainThereCanBeCanceled() {
        var scn = GetScenario();
        assertTrue(cancelOffered(scn, false));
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
