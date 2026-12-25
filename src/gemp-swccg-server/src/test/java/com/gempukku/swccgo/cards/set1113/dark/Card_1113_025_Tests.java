package com.gempukku.swccgo.cards.set1113.dark;

import static org.junit.Assert.assertFalse;
import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_1113_025_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("odds", "11_31");
                    put("ground", "5_50");
                }},
                new HashMap<>() {{
                    put("watch", "1113_25");
                    put("trooper", "1_194");
                    put("kessel", "1113_15");
                    put("carida", "8_156");
                    put("lando", "1106_42");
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
    public void WatchYourBackStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("watch").getBlueprint();

        assertEquals("Watch Your Back!", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.INTERRUPT);
}});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_13, card.getExpansionSet());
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

    @Test
    public void WatchYourBackDeploysOnlyVirtualSet13SiteFromReserveDeck() {
        var scn = GetScenario();
        scn.StartGame();
        var watch = scn.GetDSCard("watch");
        scn.MoveCardsToDSHand(watch);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("carida"), scn.GetDSCard("kessel"));
        scn.DSPlayCard(watch, "site from Reserve Deck");
        scn.PassAllResponses();
        assertEquals(1, scn.DSGetSelectableCount());
        scn.DSChooseCard(scn.GetDSCard("kessel"));
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, scn.GetDSCard("kessel"));
        assertInZone(Zone.USED_PILE, watch);
    }

    private VirtualTableScenario DarkDraws(int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("trooper"), scn.GetDSCard("lando"));
        scn.MoveCardsToDSHand(scn.GetDSCard("watch"));
        scn.MoveCardsToLSHand(scn.GetLSCard("odds"), scn.GetLSCard("ground"));
        scn.EnsureDSForcePile(4);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.EnsureLSForcePile(4);
        scn.PrepareDSDestiny(6);
        scn.PrepareDSDestiny(destiny);
        scn.SkipToPowerSegment();
        scn.DSChooseYes();
        return scn;
    }

    @Test
    public void WatchYourBackRedrawsBattleDestinyOpponentJustModified() {
        var scn = DarkDraws(3);
        assertTrue(Offered(scn, scn.LS, scn.GetLSCard("odds")));
        scn.LSPlayCard(scn.GetLSCard("odds"));
        assertTrue(Offered(scn, scn.DS, scn.GetDSCard("watch")));
        scn.DSPlayCard(scn.GetDSCard("watch"));
        scn.PassAllResponses();
        assertEquals(6, scn.GetDSTotalDestiny());
    }

    @Test
    public void WatchYourBackDoesNotRedrawDestinyOnlyYouModified() {
        var scn = DarkDraws(3);
        assertTrue(Offered(scn, scn.DS, scn.GetDSCard("lando")));
        scn.DSUseCardAction(scn.GetDSCard("lando"), "Add 1");
        assertFalse(Offered(scn, scn.DS, scn.GetDSCard("watch")));
        assertEquals(4, scn.GetDSTotalDestiny());
    }

    @Test
    public void WatchYourBackMakesDestinyOpponentJustCanceledEqualBattlegroundsYouOccupy() {
        var scn = DarkDraws(3);
        assertTrue(Offered(scn, scn.LS, scn.GetLSCard("ground")));
        scn.LSPlayCard(scn.GetLSCard("ground"));
        assertTrue(Offered(scn, scn.DS, scn.GetDSCard("watch")));
        scn.DSPlayCard(scn.GetDSCard("watch"));
        scn.PassAllResponses();
        assertEquals(1, scn.GetDSTotalDestiny());
    }

    @Test
    public void WatchYourBackKeepsOnlyTheRedrawnDestinyFromBeingModified() {
        var scn = DarkDraws(3);
        var query = scn.game().getModifiersQuerying();
        assertTrue(Offered(scn, scn.LS, scn.GetLSCard("odds")));
        scn.LSPlayCard(scn.GetLSCard("odds"));
        assertTrue(Offered(scn, scn.DS, scn.GetDSCard("watch")));
        scn.DSPlayCard(scn.GetDSCard("watch"));
        // The redrawn 6: Lando's "add 1" does nothing
        assertTrue(Offered(scn, scn.DS, scn.GetDSCard("lando")));
        scn.DSUseCardAction(scn.GetDSCard("lando"), "Add 1");
        scn.PassAllResponses();
        assertEquals(6, scn.GetDSTotalDestiny());
        assertTrue(scn.IsActiveBattle());
        // The destiny is drawn: later battle destinies of this battle may be modified
        assertFalse(query.mayNotModifyBattleDestinyDraws(scn.gameState(), scn.DS, scn.LS));
    }
}
