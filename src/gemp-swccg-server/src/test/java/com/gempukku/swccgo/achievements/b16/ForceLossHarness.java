package com.gempukku.swccgo.achievements.b16;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Shared setup for the Admiral's Order Force-loss rows (Nothing Gets Off The System, Torpedoes Away, Outflanked).
 * <ul>
 * <li>Tatooine (1_289) holds Light's X-wing (1_146) and Dark's TIE Fighter (1_304). Light's General Dodonna (1_10) is
 * alone at Tatooine: Mos Eisley (1_133) and Dark's General Veers (3_87) alone at Tatooine: Marketplace, so each side's
 * general controls a battleground site related to a system that side occupies (Capital Support / We're In Attack
 * Position Now: 1 Force each control phase).</li>
 * <li>Kashyyyk (2_64): Light's X-wing with Proton Torpedoes (1_158) and an A-wing (9_62) with an A-wing Cannon (9_86)
 * against Dark's TIE Fighter (defense value 3) armed with an SFS L-s7.2 TIE Cannon (9_181).</li>
 * <li>Naboo (12_78): Dark's Droid Starfighter (12_181) with Droid Starfighter Laser Cannons (14_127) against Light's
 * X-wing (defense value 4).</li>
 * </ul>
 */
final class ForceLossHarness {
    private ForceLossHarness() {
    }

    static VirtualTableScenario ready() {
        var scn = OrdersHarness.scenario(
                Map.ofEntries(Map.entry("capitalSupport", "9_1"), Map.entry("left", "14_2"), Map.entry("dodonna", "1_10"),
                        Map.entry("mosEisley", "1_133"), Map.entry("xwing", "1_146"), Map.entry("kashyyyk", "2_64"),
                        Map.entry("torpedoXwing", "1_146"), Map.entry("torpedoes", "1_158"), Map.entry("awing", "9_62"),
                        Map.entry("awingCannon", "9_86"), Map.entry("naboo", "12_78"), Map.entry("nabooXwing", "1_146")),
                Map.ofEntries(Map.entry("attackPosition", "9_96"), Map.entry("shield", "14_67"), Map.entry("veers", "3_87"),
                        Map.entry("tatooine", "1_289"), Map.entry("tie", "1_304"), Map.entry("kashyyykTie", "1_304"),
                        Map.entry("tieCannon", "9_181"), Map.entry("droid", "12_181"), Map.entry("laserCannons", "14_127")));
        scn.StartGame();
        var tatooine = scn.GetDSCard("tatooine");
        var kashyyyk = scn.GetLSCard("kashyyyk");
        var naboo = scn.GetLSCard("naboo");
        scn.MoveLocationToTable(tatooine);
        scn.MoveLocationToTable(scn.GetLSCard("mosEisley"));
        scn.MoveLocationToTable(kashyyyk);
        scn.MoveLocationToTable(naboo);
        scn.MoveCardsToLocation(tatooine, scn.GetLSCard("xwing"), scn.GetDSCard("tie"));
        scn.MoveCardsToLocation(scn.GetLSCard("mosEisley"), scn.GetLSCard("dodonna"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("veers"));
        scn.MoveCardsToLocation(kashyyyk, scn.GetLSCard("torpedoXwing"), scn.GetLSCard("awing"), scn.GetDSCard("kashyyykTie"));
        scn.AttachCardsTo(scn.GetLSCard("torpedoXwing"), scn.GetLSCard("torpedoes"));
        scn.AttachCardsTo(scn.GetLSCard("awing"), scn.GetLSCard("awingCannon"));
        scn.AttachCardsTo(scn.GetDSCard("kashyyykTie"), scn.GetDSCard("tieCannon"));
        scn.MoveCardsToLocation(naboo, scn.GetDSCard("droid"), scn.GetLSCard("nabooXwing"));
        scn.AttachCardsTo(scn.GetDSCard("droid"), scn.GetDSCard("laserCannons"));
        return scn;
    }

    /** Light uses Capital Support in its control phase: Dark loses 1 Force (one general-controlled site). */
    static void lightCapitalSupport(VirtualTableScenario scn) {
        // Put on table at the start of this turn, so no earlier end-of-control-phase trigger fires.
        scn.SkipToLSTurn(Phase.ACTIVATE);
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("capitalSupport"));
        scn.SkipToPhase(Phase.CONTROL);
        int before = scn.GetDSLostPileCount();
        scn.LSUseCardAction(scn.GetLSCard("capitalSupport"));
        scn.PassAllResponsesUntil("Choose Force to lose");
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(1, scn.GetDSLostPileCount() - before);
    }

    /** Dark uses We're In Attack Position Now in its control phase: Light loses 1 Force (one general-controlled site). */
    static void darkAttackPosition(VirtualTableScenario scn) {
        // Put on table at the start of this turn, so no earlier end-of-control-phase trigger fires.
        scn.SkipToDSTurn(Phase.ACTIVATE);
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("attackPosition"));
        scn.SkipToPhase(Phase.CONTROL);
        int before = scn.GetLSLostPileCount();
        scn.DSUseCardAction(scn.GetDSCard("attackPosition"));
        scn.PassAllResponsesUntil("Choose Force to lose");
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(1, scn.GetLSLostPileCount() - before);
    }

    /**
     * Light battles at Kashyyyk with Let's Go Left on table and fires {@code weapon} at Dark's TIE (defense value 3) with
     * weapon destiny 4: hit. Let's Go Left then makes Dark lose {@code forceLost} Force, paid from Reserve Deck.
     */
    static void lightHitsWithLetsGoLeft(VirtualTableScenario scn, String weapon, int forceLost) {
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("left"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(4);
        scn.LSInitiateBattle(scn.GetLSCard("kashyyyk"));
        scn.PassBattleStartResponses();
        scn.PrepareLSDestiny(4);
        scn.LSUseCardAction(scn.GetLSCard(weapon));
        scn.LSChooseCard(scn.GetDSCard("kashyyykTie"));
        scn.PassAllResponsesUntil("Choose Force to lose");
        int before = scn.GetDSLostPileCount();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponsesUntil("Choose weapons segment action");
        assertTrue(scn.GetDSCard("kashyyykTie").isHit());
        assertEquals(forceLost, scn.GetDSLostPileCount() - before);
    }

    /**
     * Dark battles at Naboo with Nothing Can Get Through Our Shield on table and fires the Droid Starfighter Laser
     * Cannons at Light's X-wing (defense value 4) with destiny 5: hit. The order makes Light lose 2 Force.
     */
    static void darkHitsWithTheShield(VirtualTableScenario scn) {
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("shield"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSActivateForceCheat(4);
        scn.DSInitiateBattle(scn.GetLSCard("naboo"));
        scn.PassBattleStartResponses();
        scn.PrepareDSDestiny(5);
        scn.DSUseCardAction(scn.GetDSCard("laserCannons"));
        scn.DSChooseCard(scn.GetLSCard("nabooXwing"));
        scn.PassAllResponsesUntil("Choose Force to lose");
        int before = scn.GetLSLostPileCount();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponsesUntil("Choose weapons segment action");
        assertTrue(scn.GetLSCard("nabooXwing").isHit());
        assertEquals(2, scn.GetLSLostPileCount() - before);
    }

    /**
     * Light's own Let's Go Left on table; Dark battles at Kashyyyk and its TIE Cannon hits Light's X-wing (defense value
     * 4) with destiny 5: Light's own order makes Light lose 1 Force.
     */
    static void darkHitsIntoLightsOwnOrder(VirtualTableScenario scn) {
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("left"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSActivateForceCheat(4);
        scn.DSInitiateBattle(scn.GetLSCard("kashyyyk"));
        scn.PassBattleStartResponses();
        scn.PrepareDSDestiny(5);
        scn.DSUseCardAction(scn.GetDSCard("tieCannon"));
        scn.DSChooseCard(scn.GetLSCard("torpedoXwing"));
        scn.PassAllResponsesUntil("Choose Force to lose");
        int before = scn.GetLSLostPileCount();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponsesUntil("Choose weapons segment action");
        assertTrue(scn.GetLSCard("torpedoXwing").isHit());
        assertEquals(1, scn.GetLSLostPileCount() - before);
    }
}
