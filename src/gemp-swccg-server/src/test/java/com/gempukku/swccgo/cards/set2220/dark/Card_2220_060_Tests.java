package com.gempukku.swccgo.cards.set2220.dark;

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
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

/** Original version of 1220_60 (Anything Goes only). */
public class Card_2220_060_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("han", "1_11");
                    put("rebel", "1_28");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("chamber", "5_166");
                    put("freezing", "5_114");
                    put("blaster", "1_317");
                    put("trooper", "1_194");
                    put("corridor", "1_290");
                    put("hes", "2220_60");
                    put("boba", "5_91");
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
    public void HesAllYoursBountyHunterStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("hes").getBlueprint();

        assertEquals("He's All Yours, Bounty Hunter", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.INTERRUPT);         add(Icon.LEGACY_BLOCK_2);        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_2, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void HesAllYoursBountyHunterGrantsTwoAdditionalMovesToEscortingBountyHunter() {
        var scn = GetScenario();
        var hes = scn.GetDSCard("hes");
        var boba = scn.GetDSCard("boba");
        var luke = scn.GetLSCard("luke");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, boba, luke);
        scn.CaptureCardWith(boba, luke);
        scn.MoveCardsToDSHand(hes);
        scn.SkipToDSTurn(Phase.MOVE);
        assertTrue(scn.DSCardPlayAvailable(hes, "Grant two additional moves"));
        scn.DSPlayCard(hes, "Grant two additional moves");
        scn.DSChooseCard(scn.GetDSCard("boba"));
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, hes);
        assertTrue(scn.game().getModifiersQuerying().hasUnusedGrantedAdditionalMoves(scn.gameState(), boba));
    }

    /** Boba Fett escorts the given captive at Marketplace, He's All Yours was played as a Used Interrupt, two Force remain. */
    private void bountyHunterMayMoveWith(VirtualTableScenario scn, String captive) {
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("corridor"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("boba"), scn.GetLSCard(captive));
        scn.CaptureCardWith(scn.GetDSCard("boba"), scn.GetLSCard(captive));
        scn.MoveCardsToDSHand(scn.GetDSCard("hes"));
        scn.SkipToDSTurn(Phase.MOVE);
        scn.EnsureDSForcePile(4);
        scn.DrainDSForcePileTo(4);
        scn.DSPlayCard(scn.GetDSCard("hes"), "Grant two additional moves");
        scn.DSChooseCard(scn.GetDSCard("boba"));
        scn.PassAllResponses();
        scn.LSPass();
    }

    private void moveBoba(VirtualTableScenario scn, PhysicalCardImpl to) {
        scn.DSMoveCard(scn.GetDSCard("boba"), to);
        scn.PassAllResponses();
        scn.LSPass();
        assertAtLocation(to, scn.GetDSCard("boba"));
    }

    @Test
    public void HesAllYoursBountyHunterEscortMakesTwoAdditionalMovesForOneForceEach() {
        var scn = GetScenario();
        var corridor = scn.GetDSCard("corridor");
        var market = scn.GetDSStartingLocation();
        bountyHunterMayMoveWith(scn, "luke");
        moveBoba(scn, corridor);
        assertEquals(3, scn.GetDSForcePileCount());
        moveBoba(scn, market);
        assertEquals(2, scn.GetDSForcePileCount());
        moveBoba(scn, corridor);
        assertEquals(1, scn.GetDSForcePileCount());
        assertFalse(scn.DSMoveAvailable(scn.GetDSCard("boba")));
    }

    @Test
    public void HesAllYoursBountyHunterOnlyTheTwoAdditionalMovesAreFreeWhenEscortingHan() {
        var scn = GetScenario();
        var corridor = scn.GetDSCard("corridor");
        var market = scn.GetDSStartingLocation();
        bountyHunterMayMoveWith(scn, "han");
        moveBoba(scn, corridor);
        assertEquals(3, scn.GetDSForcePileCount());
        moveBoba(scn, market);
        moveBoba(scn, corridor);
        assertEquals(3, scn.GetDSForcePileCount());
        assertFalse(scn.DSMoveAvailable(scn.GetDSCard("boba")));
    }

    @Test
    public void HesAllYoursBountyHunterNeedsABountyHunterWithACaptive() {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("boba"), scn.GetDSCard("trooper"), scn.GetLSCard("luke"));
        scn.CaptureCardWith(scn.GetDSCard("trooper"), scn.GetLSCard("luke"));
        scn.MoveCardsToDSHand(scn.GetDSCard("hes"));
        scn.SkipToDSTurn(Phase.MOVE);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("hes")));
    }

    private static void passUntilHesAllYoursIsPlayable(VirtualTableScenario scn) {
        for (int i = 0; i < 40 && !(scn.DSAnyDecisionsAvailable() && scn.DSCardPlayAvailable(scn.GetDSCard("hes"))); i++) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        scn.DSPlayCard(scn.GetDSCard("hes"), "Add 2 to destiny");
        scn.PassAllResponses();
    }

    @Test
    public void HesAllYoursBountyHunterAddsTwoToCarbonFreezingDestiny() {
        var scn = GetScenario();
        var chamber = scn.GetDSCard("chamber");
        var luke = scn.GetLSCard("luke");
        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLocation(chamber, scn.GetDSCard("trooper"), luke);
        scn.CaptureCardWith(scn.GetDSCard("trooper"), luke);
        scn.AttachCardsTo(chamber, scn.GetDSCard("freezing"));
        scn.MoveCardsToDSHand(scn.GetDSCard("hes"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.PrepareDSDestiny(4);
        scn.DSUseCardAction(scn.GetDSCard("freezing"), "Perform Carbon-Freezing");
        scn.DSChooseCard(luke);
        passUntilHesAllYoursIsPlayable(scn);
        // 4 + 2: the captive is not lost
        assertTrue(luke.isCaptive());
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("hes"));
    }

    /** The given Dark Side character fires a blaster at a Rebel Trooper with a weapon destiny of 1. */
    private void fireBlaster(VirtualTableScenario scn, String shooter, int destiny) {
        var site = scn.GetDSStartingLocation();
        var blaster = scn.GetDSCard("blaster");
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("boba"), scn.GetDSCard("trooper"), scn.GetLSCard("rebel"));
        scn.AttachCardsTo(scn.GetDSCard(shooter), blaster);
        scn.MoveCardsToDSHand(scn.GetDSCard("hes"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.EnsureDSForcePile(2);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(blaster);
        scn.DSChooseCard(scn.GetLSCard("rebel"));
    }

    @Test
    public void HesAllYoursBountyHunterAddsTwoToABountyHuntersCharacterWeaponDestiny() {
        var scn = GetScenario();
        fireBlaster(scn, "boba", 1);
        passUntilHesAllYoursIsPlayable(scn);
        // defense value 1: a destiny of 1 alone misses
        assertTrue(scn.GetLSCard("rebel").isHit());
    }

    @Test
    public void HesAllYoursBountyHunterDoesNotAddToAnotherCharactersWeaponDestiny() {
        var scn = GetScenario();
        fireBlaster(scn, "trooper", 1);
        for (int i = 0; i < 40 && !scn.AwaitingLSWeaponsSegmentActions(); i++) {
            assertFalse(scn.DSAnyDecisionsAvailable() && scn.DSCardPlayAvailable(scn.GetDSCard("hes")));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertFalse(scn.GetLSCard("rebel").isHit());
    }

    protected VirtualTableScenario GetVersionScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("version", "2220_60");
                    put("current", "1220_60");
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
    public void HesAllYoursBountyHunterVersionHasItsTextAndVersionInfo() {
        var scn = GetVersionScenario();
        var card = scn.GetDSCard("version").getBlueprint();
        var current = scn.GetDSCard("current").getBlueprint();

        assertEquals(current.getTitle(), card.getTitle());
        assertEquals(current.getUniqueness(), card.getUniqueness());
        assertEquals(current.getSide(), card.getSide());
        assertEquals(current.hasVirtualSuffix(), card.hasVirtualSuffix());
        assertEquals(current.getCardTypes(), card.getCardTypes());
        for (Icon icon : Icon.values())
            assertEquals(icon.name(), current.getIconCount(icon), card.getIconCount(icon));
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_2, card.getExpansionSet());
        assertTrue(card.isLegacy());
        assertEquals("USED: For reminder of turn, your bounty hunter escorting a captive may make two additional moves (for free if escorting Han). LOST: Your just drawn Carbon-Freezing (or bounty hunter's character weapon) destiny draw is +2.",
                card.getGameText());
        assertNotEquals(current.getGameText(), card.getGameText());
        var version = card.getLegacyVersion();
        assertEquals("1220_60", version.currentPrintingId());
        assertEquals("", version.label());
        assertEquals(LocalDate.of(2009, 12, 7), version.printedOn());
        assertEquals(LocalDate.of(2013, 4, 27), version.supersededOn());
        assertEquals(GameUtils.getFullName(current), GameUtils.getFullName(card));
    }
}
