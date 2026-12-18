package com.gempukku.swccgo.achievements.b10;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Shared table for Into The Sandcrawler and Sucked Up: each side has a Sandcrawler (Light 1_150, Dark 1_309) driven by
 * a Jawa, with a Magnetic Suction Tube (Light 2_26, Dark 2_114) attached, at Tatooine: Marketplace. The tube's text:
 * "Once during each of your control phases, may target one character present. Draw destiny. If destiny > character's
 * ability, 'suck up' character (relocate to related interior Sandcrawler site or owner's Used Pile)." No Sandcrawler
 * site is on table, so a sucked-up character goes to its owner's Used Pile.
 */
final class SuctionTube {
    private SuctionTube() {
    }

    static VirtualTableScenario table() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("crawler", "1_150");
                    put("tube", "2_26");
                    put("jawa", "1_12");
                    put("rebel", "1_28");     // Rebel Trooper, ability 1
                }},
                new HashMap<>() {{
                    put("crawler", "1_309");
                    put("tube", "2_114");
                    put("jawa", "1_182");
                    put("trooper", "1_194");  // Stormtrooper, ability 1
                }}, 20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    /** Puts {@code side}'s driven Sandcrawler with its tube at the Marketplace, next to {@code victim}. */
    static void arrange(VirtualTableScenario scn, boolean dark, PhysicalCardImpl victim) {
        var site = scn.GetDSStartingLocation();
        var crawler = dark ? scn.GetDSCard("crawler") : scn.GetLSCard("crawler");
        scn.MoveCardsToLocation(site, crawler, victim);
        scn.BoardAsPilot(crawler, dark ? scn.GetDSCard("jawa") : scn.GetLSCard("jawa"));
        scn.AttachCardsTo(crawler, dark ? scn.GetDSCard("tube") : scn.GetLSCard("tube"));
    }

    /** Dark uses its tube on {@code victim} in its first control phase, with {@code destiny} on top of its Reserve Deck. */
    static void darkSucks(VirtualTableScenario scn, PhysicalCardImpl victim, int destiny) {
        scn.SkipToPhase(Phase.CONTROL);
        scn.PrepareDSDestiny(destiny);
        // The victim is the only character present that the tube can target, so the game targets it at once.
        scn.DSUseCardAction(scn.GetDSCard("tube"));
        assertEquals(scn.LS, scn.GetDecidingPlayer());
        scn.PassAllResponses();
    }

    /** Light uses its tube on {@code victim} in its first control phase, with {@code destiny} on top of its Reserve Deck. */
    static void lightSucks(VirtualTableScenario scn, PhysicalCardImpl victim, int destiny) {
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.PrepareLSDestiny(destiny);
        // The victim is the only character present that the tube can target, so the game targets it at once.
        scn.LSUseCardAction(scn.GetLSCard("tube"));
        assertEquals(scn.DS, scn.GetDecidingPlayer());
        scn.PassAllResponses();
    }
}
