package com.gempukku.swccgo.achievements.people;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Things done with or to a captive, through the cards' own actions. The captive is put in place with
 * {@code CaptureCardWith}, escorted by a Dark Stormtrooper (power 1, ability 1) at Dark's Marketplace.
 * <ul>
 *   <li>Captive Fury (5_036) LOST: "During your battle phase, any of your escorted captives at same site may initiate and
 *   participate in one battle." Leia Organa (power 3) battles her escort.</li>
 *   <li>Human Shield (5_145). USED: "If an opponent's weapon is about to 'hit' an Imperial present with a captive being
 *   escorted, the captive is 'hit' instead." LOST: "During the damage segment of a battle at a site, you may forfeit
 *   any captives present." Luke (power 3) with a Blaster (1_152: destiny &gt; defense value hits) battles the escort.</li>
 *   <li>Strangle (6_076): "Target an escort alone and its captive. Draw destiny. Escort lost if destiny + captive's
 *   power &gt; escort's ability + power." The captive is then released.</li>
 *   <li>Carbon-Freezing (5_114) on Bespin: Carbonite Chamber (adds 2 while Dark controls it), with Carbonite Chamber
 *   Console (5_107, adds 3) and two Ugnaughts (5_105, each adds 1): destiny &gt; 10 freezes the captive and Light loses
 *   8 Force. Han Solo is the captive.</li>
 * </ul>
 */
final class CaptiveHarness {
    private CaptiveHarness() {
    }

    static VirtualTableScenario table() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("leia", "1_017");
                    put("princess", "6_032");
                    put("han", "1_011");
                    put("luke", "1_019");
                    put("blaster", "1_152");
                    put("fury", "5_036");
                    put("strangle", "6_076");
                    put("strangleCombo", "15_154"); // You Will Take Me To Jabba Now & Strangle: its LOST half is Strangle
                }},
                new HashMap<>() {{
                    put("stormtrooper", "1_194");
                    put("kitik", "1_183");
                    put("shield", "5_145");
                    put("chamber", "5_166");
                    put("freezing", "5_114");
                    put("console", "5_107");
                    put("ugnaught1", "5_105");
                    put("ugnaught2", "5_105");
                }},
                20,
                20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    /** {@code escortKey} (Dark) escorts {@code captiveKey} (Light) at Dark's Marketplace. */
    static void escorted(VirtualTableScenario scn, String escortKey, String captiveKey) {
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard(escortKey));
        scn.CaptureCardWith(scn.GetDSCard(escortKey), scn.GetLSCard(captiveKey));
        assertTrue(scn.GetLSCard(captiveKey).isCaptive());
    }

    /** Light plays Captive Fury: Leia (3) battles her Stormtrooper escort (1). Dark pays the 2 battle damage. */
    static void captiveFury(VirtualTableScenario scn) {
        var site = scn.GetDSStartingLocation();
        escorted(scn, "stormtrooper", "leia");
        scn.MoveCardsToLSHand(scn.GetLSCard("fury"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureLSForcePile(4);

        scn.LSPlayCard(scn.GetLSCard("fury"), "LOST");
        scn.LSChooseCard(site);
        scn.LSChooseCard(scn.GetLSCard("leia"));
        scn.PassAllResponses();
        assertTrue(scn.IsParticipatingInBattle(scn.GetLSCard("leia")));
        scn.SkipToDamageSegment(false);
        assertEquals(2, scn.GetUnpaidDSBattleDamage());
        scn.DSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
    }

    /** Light battles the escort with Luke (3 against 1) without Captive Fury; Dark pays the 2 battle damage. */
    static void lukeBattlesTheEscort(VirtualTableScenario scn) {
        var site = scn.GetDSStartingLocation();
        escorted(scn, "stormtrooper", "leia");
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureLSForcePile(4);

        scn.LSInitiateBattle(site);
        scn.SkipToDamageSegment(false);
        assertEquals(2, scn.GetUnpaidDSBattleDamage());
        scn.DSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
    }

    /** Light battles the escort with Luke; in the damage segment Dark plays Human Shield (LOST) and forfeits Leia. */
    static void humanShieldForfeitsLeia(VirtualTableScenario scn) {
        var site = scn.GetDSStartingLocation();
        escorted(scn, "stormtrooper", "leia");
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"));
        scn.MoveCardsToDSHand(scn.GetDSCard("shield"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureLSForcePile(4);

        scn.LSInitiateBattle(site);
        scn.SkipToDamageSegment(false);
        scn.DSPlayCard(scn.GetDSCard("shield"), "LOST");
        scn.DSChooseCard(scn.GetLSCard("leia"));
        scn.PassAllResponses();
        assertEquals("Lost Pile", scn.GetLSCard("leia").getZone().getHumanReadable());
    }

    /**
     * Light battles the escort with Luke and fires his Blaster at the Stormtrooper (destiny 5 &gt; defense value 1).
     * Dark answers the "about to be hit" with Human Shield (USED): Leia is hit instead.
     */
    static void humanShieldTurnsTheHitOntoLeia(VirtualTableScenario scn) {
        lukeFiresAtTheEscort(scn);
        scn.DSPlayCard(scn.GetDSCard("shield"), "USED");
        scn.DSChooseCard(scn.GetLSCard("leia"));
        scn.PassAllResponsesUntil("Choose weapons segment action");
        // A captive that is hit is lost; the Stormtrooper is not hit.
        assertEquals("Lost Pile", scn.GetLSCard("leia").getZone().getHumanReadable());
        assertFalse(scn.GetDSCard("stormtrooper").isHit());
    }

    /** As above, but Dark keeps Human Shield in hand: the Stormtrooper is hit. */
    static void blasterHitsTheEscort(VirtualTableScenario scn) {
        lukeFiresAtTheEscort(scn);
        scn.PassAllResponsesUntil("Choose weapons segment action");
        assertTrue(scn.GetDSCard("stormtrooper").isHit());
    }

    private static void lukeFiresAtTheEscort(VirtualTableScenario scn) {
        var site = scn.GetDSStartingLocation();
        escorted(scn, "stormtrooper", "leia");
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("blaster"));
        scn.MoveCardsToDSHand(scn.GetDSCard("shield"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureLSForcePile(4);

        scn.LSInitiateBattle(site);
        scn.PassAllResponses();
        scn.PrepareLSDestiny(5);
        scn.LSUseCardAction(scn.GetLSCard("blaster"), "Fire Blaster");
        scn.LSChooseCard(scn.GetDSCard("stormtrooper"));
        scn.PassResponses("Use 1 Force");
        scn.PassResponses("Fire ");
        scn.PassDestinyDrawResponses();
        // Destiny 5 > the Stormtrooper's defense value 1: it is about to be hit, and Dark may respond.
        scn.DSExpectDecision("About to 'hit'");
    }

    /** Strangle kills the Stormtrooper escort (destiny + captive's power 3 &gt; 1 + 1); Light rallies the released captive. */
    static void strangleAndRally(VirtualTableScenario scn, String captiveKey, int destiny) {
        strangleAndRally(scn, "strangle", captiveKey, destiny);
    }

    /** {@link #strangleAndRally(VirtualTableScenario, String, int)} played with {@code strangleKey} (Strangle or its combo card). */
    static void strangleAndRally(VirtualTableScenario scn, String strangleKey, String captiveKey, int destiny) {
        strangle(scn, strangleKey, "stormtrooper", captiveKey, destiny);
        scn.LSChooseOption("Rally");
        scn.PassAllResponses();
        assertEquals("Lost Pile", scn.GetDSCard("stormtrooper").getZone().getHumanReadable());
        assertFalse(scn.GetLSCard(captiveKey).isCaptive());
    }

    /** Strangle against Kitik Keed'kak (ability 1 + power 8 = 9): the escort survives and keeps the captive. */
    static void strangleThatMisses(VirtualTableScenario scn, String captiveKey, int destiny) {
        strangle(scn, "strangle", "kitik", captiveKey, destiny);
        assertTrue(scn.GetLSCard(captiveKey).isCaptive());
    }

    private static void strangle(VirtualTableScenario scn, String strangleKey, String escortKey, String captiveKey, int destiny) {
        escorted(scn, escortKey, captiveKey);
        scn.MoveCardsToLSHand(scn.GetLSCard(strangleKey));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.PrepareLSDestiny(destiny);

        scn.LSPlayCard(scn.GetLSCard(strangleKey));
        scn.LSChooseCard(scn.GetDSCard(escortKey));
        scn.LSChooseCard(scn.GetLSCard(captiveKey));
        // Dark passes; destiny is drawn and compared.
        scn.PassAllResponses();
    }

    /** Dark's control phase: Carbon-Freezing on Han Solo at the Carbonite Chamber with {@code destiny} on top. */
    static void carbonFreezeHan(VirtualTableScenario scn, int destiny) {
        var chamber = scn.GetDSCard("chamber");
        var han = scn.GetLSCard("han");
        scn.MoveLocationToTable(chamber);
        scn.AttachCardsTo(chamber, scn.GetDSCard("freezing"), scn.GetDSCard("console"));
        scn.MoveCardsToLocation(chamber, scn.GetDSCard("stormtrooper"), scn.GetDSCard("ugnaught1"), scn.GetDSCard("ugnaught2"));
        scn.CaptureCardWith(scn.GetDSCard("stormtrooper"), han);
        scn.SkipToPhase(Phase.CONTROL);
        scn.PrepareDSDestiny(destiny);

        scn.DSUseCardAction(scn.GetDSCard("freezing"), "Perform Carbon-Freezing");
        scn.DSChooseCard(han);
        scn.PassAllResponses();
    }
}
