package com.gempukku.swccgo.cards.set2210.light;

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
import com.gempukku.swccgo.logic.GameUtils;

import org.junit.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Original version of 1210_161 (Anything Goes only). */
public class Card_2210_161_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("returnjedi", "2210_161");
                    put("obi", "1_21");
                    put("cape", "1210_133");
                    put("saber", "1_157");
                    put("strength", "13_24");
                    put("luke", "1_19");
                    put("filler", "1_52");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                    put("rifle", "1_312");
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
    public void ReturnOfAJediStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("returnjedi").getBlueprint();

        assertEquals("Return Of A Jedi", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.LEGACY_BLOCK_1);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_1, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void ReturnOfAJediDeploysObiWanFromReserveDeck() {
        var scn = GetScenario();
        var returnjedi = scn.GetLSCard("returnjedi");
        var obi = scn.GetLSCard("obi");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLSHand(returnjedi);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(8);
        scn.MoveCardsToTopOfLSReserveDeck(obi);

        assertTrue(scn.LSCardPlayAvailable(returnjedi, "Deploy from Reserve Deck"));
        scn.LSPlayCard(returnjedi, "Deploy from Reserve Deck");
        settleDeployFromReserve(scn, returnjedi, obi, site);

        assertAtLocation(site, obi);
        assertInZone(Zone.LOST_PILE, returnjedi);
    }

    @Test
    public void ReturnOfAJediRetrievesObiWanFromLostPile() {
        var scn = GetScenario();
        var returnjedi = scn.GetLSCard("returnjedi");
        var obi = scn.GetLSCard("obi");

        scn.StartGame();
        scn.MoveCardsToLSHand(returnjedi);
        scn.MoveCardsToTopOfLSLostPile(obi);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(1);

        assertTrue(scn.LSCardPlayAvailable(returnjedi, "Retrieve from Lost Pile"));
        scn.LSPlayCard(returnjedi, "Retrieve from Lost Pile");
        scn.PassAllResponses();
        scn.LSChooseCard(obi);
        scn.PassAllResponses();

        assertTrue(obi.getZone() == Zone.USED_PILE || obi.getZone() == Zone.TOP_OF_USED_PILE
                || obi.getZone() == Zone.HAND);
        assertInZone(Zone.LOST_PILE, returnjedi);
    }

    private void settleDeployFromReserve(VirtualTableScenario scn,
                                         com.gempukku.swccgo.game.PhysicalCardImpl interrupt,
                                         com.gempukku.swccgo.game.PhysicalCardImpl card,
                                         com.gempukku.swccgo.game.PhysicalCardImpl site) {
        for (int i = 0; i < 24; i++) {
            if (card.getAtLocation() == site && (interrupt.getZone() == Zone.LOST_PILE
                    || interrupt.getZone() == Zone.TOP_OF_LOST_PILE)) {
                return;
            }
            if (chooseIfSelectable(scn, false, card) || chooseIfSelectable(scn, false, site)) {
                continue;
            }
            if (payForce(scn, false) || payForce(scn, true)) {
                continue;
            }
            if (resolveDecision(scn, false) || resolveDecision(scn, true)) {
                continue;
            }
            scn.PassAllResponses();
        }
    }

    private boolean chooseIfSelectable(VirtualTableScenario scn, boolean dark,
                                       com.gempukku.swccgo.game.PhysicalCardImpl card) {
        if (!(dark ? scn.DSHasCardChoiceAvailable(card) : scn.LSHasCardChoiceAvailable(card))) {
            return false;
        }
        if (dark) {
            scn.DSChooseCard(card);
        } else {
            scn.LSChooseCard(card);
        }
        return true;
    }

    private boolean payForce(VirtualTableScenario scn, boolean dark) {
        var decision = dark ? scn.DSGetDecision() : scn.LSGetDecision();
        if (decision == null || decision.getText() == null) {
            return false;
        }
        String text = decision.getText().toLowerCase();
        if (!text.contains("force") || text.contains("retriev") || text.contains("forfeit")) {
            return false;
        }
        var force = dark ? scn.GetTopOfDSForcePile() : scn.GetTopOfLSForcePile();
        if (force != null && (dark ? scn.DSHasCardChoiceAvailable(force) : scn.LSHasCardChoiceAvailable(force))) {
            if (dark) {
                scn.DSChooseCard(force);
            } else {
                scn.LSChooseCard(force);
            }
            return true;
        }
        if (text.contains("optional")) {
            scn.PassForceUseResponses();
            return true;
        }
        String[] minParam = dark ? scn.DSGetADParam("min") : scn.LSGetADParam("min");
        if (minParam != null && minParam.length > 0) {
            int min = Integer.parseInt(minParam[0]);
            if (dark) {
                scn.DSDecided(min);
            } else {
                scn.LSDecided(min);
            }
            return true;
        }
        return false;
    }

    private boolean resolveDecision(VirtualTableScenario scn, boolean dark) {
        var decision = dark ? scn.DSGetDecision() : scn.LSGetDecision();
        if (decision == null) {
            return false;
        }
        String text = decision.getText() == null ? "" : decision.getText().toLowerCase();
        if (text.contains("optional") || text.contains("or pass")) {
            if (dark) {
                scn.DSPass();
            } else {
                scn.LSPass();
            }
            return true;
        }
        return false;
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
    public void ReturnOfAJediOffersObiWanForOneForce() {
        var scn = SearchFor(false);
        assertEquals(1, scn.LSGetSelectableCount());
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetLSCard("obi")));
    }

    @Test
    public void ReturnOfAJediOffersHisCapeAndLightsaberWithObiWanOnTable() {
        var scn = SearchFor(true);
        assertEquals(2, scn.LSGetSelectableCount());
        scn.LSChooseCard(scn.GetLSCard("saber"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("obi"), scn.GetLSCard("saber")));
    }

    private VirtualTableScenario SearchFor(boolean obiWanOnTable) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("returnjedi"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        scn.LSActivateForceCheat(9);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("filler"), scn.GetLSCard("obi"), scn.GetLSCard("cape"), scn.GetLSCard("saber"));
        if (obiWanOnTable)
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("obi"));
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(scn.GetLSCard("returnjedi"), "Deploy from Reserve Deck");
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetLSForcePileCount());
        return scn;
    }

    private VirtualTableScenario WeaponDestinyDrawn(String target, boolean innerStrength) {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard(target), scn.GetDSCard("trooper"));
        scn.AttachCardsTo(scn.GetDSCard("trooper"), scn.GetDSCard("rifle"));
        if (innerStrength)
            scn.MoveCardsToLSSideOfTable(scn.GetLSCard("strength"));
        scn.MoveCardsToLSHand(scn.GetLSCard("returnjedi"));
        scn.DSActivateForceCheat(3);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.EnsureLSForcePile(1);
        scn.PrepareDSDestiny(7);
        scn.DSUseCardAction(scn.GetDSCard("rifle"), "Fire");
        scn.DSChooseCard(scn.GetLSCard(target));
        return scn;
    }

    @Test
    public void ReturnOfAJediCancelsWeaponDestinyTargetingObiWan() {
        var scn = WeaponDestinyDrawn("obi", false);
        assertTrue(Offered(scn, scn.LS, scn.GetLSCard("returnjedi")));
        scn.LSPlayCard(scn.GetLSCard("returnjedi"), "Cancel destiny");
        scn.PassAllResponses();
        assertFalse(scn.GetLSCard("obi").isHit());
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("returnjedi"));
    }

    @Test
    public void ReturnOfAJediDoesNotCancelWeaponDestinyTargetingAnother() {
        var scn = WeaponDestinyDrawn("luke", false);
        assertFalse(Offered(scn, scn.LS, scn.GetLSCard("returnjedi")));
        assertTrue(scn.GetLSCard("luke").isHit());
    }

    @Test
    public void ReturnOfAJediDoesNotCancelDestinyWhileInnerStrengthOnTable() {
        var scn = WeaponDestinyDrawn("obi", true);
        assertFalse(Offered(scn, scn.LS, scn.GetLSCard("returnjedi")));
        assertTrue(scn.GetLSCard("obi").isHit());
    }

    protected VirtualTableScenario GetVersionScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("version", "2210_161");
                    put("current", "1210_161");
                }},
                new HashMap<>() {{
                }},
                10, 10,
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
    public void ReturnOfAJediVersionHasItsTextAndVersionInfo() {
        var scn = GetVersionScenario();
        var card = scn.GetLSCard("version").getBlueprint();
        var current = scn.GetLSCard("current").getBlueprint();

        assertEquals(current.getTitle(), card.getTitle());
        assertEquals(current.getUniqueness(), card.getUniqueness());
        assertEquals(current.getSide(), card.getSide());
        assertEquals(current.hasVirtualSuffix(), card.hasVirtualSuffix());
        assertEquals(current.getCardTypes(), card.getCardTypes());
        for (Icon icon : Icon.values())
            assertEquals(icon.name(), current.getIconCount(icon), card.getIconCount(icon));
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_1, card.getExpansionSet());
        assertTrue(card.isLegacy());
        assertEquals("Use 1 Force to deploy (or retrieve) Obi-Wan's Cape, Obi-Wan's Lightsaber, or Obi-Wan from Reserve Deck; reshuffle. OR Unless Inner Strength on table, use 1 Force to cancel a just drawn weapon destiny targeting Obi-Wan (or a just drawn duel or lightsaber combat destiny if Obi-Wan is participating).",
                card.getGameText());
        assertEquals(current.getGameText(), card.getGameText()); // the Master List (2013-04-27, the current text) repeats it (batch R8)
        var version = card.getLegacyVersion();
        assertEquals("1210_161", version.currentPrintingId());
        assertEquals("", version.label());
        assertEquals(LocalDate.of(2009, 12, 7), version.printedOn());
        assertEquals(LocalDate.of(2012, 7, 21), version.supersededOn());
        assertEquals(GameUtils.getFullName(current), GameUtils.getFullName(card));
    }
}
