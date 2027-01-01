package com.gempukku.swccgo.cards.textstates;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Played tests of the Dagobah creatures whose printed text (state o) or Decipher errata text (state d) plays
 * differently from the current card (docs/legacy-versions.md, "Text states"): Bog-wing, Mynock and Vine Snake of both
 * sides of the Force.
 */
public class DagobahCreatureTextStatesGameplayTests {
    private static VirtualTableScenario scenario(Map<String, String> light, Map<String, String> dark) {
        return new VirtualTableScenario(new HashMap<>(light), new HashMap<>(dark), 20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, "anything_goes");
    }

    private static boolean isLight(String id) {
        return id.startsWith("4_3") || id.startsWith("4_4") || id.startsWith("4_7");
    }

    /** A scenario with the creature in its owner's deck; the locations are Light Side cards. */
    private static VirtualTableScenario creatureScenario(String id, Map<String, String> light) {
        var ls = new HashMap<>(light);
        var ds = new HashMap<String, String>();
        (isLight(id) ? ls : ds).put("creature", id);
        return scenario(ls, ds);
    }

    private static PhysicalCardImpl creature(VirtualTableScenario scn, String id) {
        return isLight(id) ? scn.GetLSCard("creature") : scn.GetDSCard("creature");
    }

    private static void skipToOwnersTurn(VirtualTableScenario scn, String id, Phase phase) {
        // Dark Side has the first turn
        if (isLight(id))
            scn.SkipToLSTurn(phase);
        else
            scn.SkipToPhase(phase);
    }

    private static boolean attackAvailable(VirtualTableScenario scn, String id) {
        return isLight(id) ? scn.LSCardActionAvailable(creature(scn, id), "attack") : scn.DSCardActionAvailable(creature(scn, id), "attack");
    }

    private static void attack(VirtualTableScenario scn, String id) {
        if (isLight(id))
            scn.LSUseCardAction(creature(scn, id), "attack");
        else
            scn.DSUseCardAction(creature(scn, id), "attack");
        scn.PassAllResponses();
        scn.PassWeaponsSegmentActions();
        // Bog-wing may ask for a site to carry the character to
        for (int i = 0; i < 10 && scn.GetCurrentDecision() != null && scn.GetCurrentDecision().getText().contains("esponse"); ++i)
            scn.PlayerPass(scn.GetDecidingPlayer());
    }

    // ---------------------------------------------------------------- Bog-wing

    private static boolean bogWingDeploysTo(String id, String siteId) {
        // Dagobah: Cave is a Dark Side card
        boolean darkSite = siteId.equals("4_158");
        var ls = new HashMap<String, String>();
        var ds = new HashMap<String, String>();
        (darkSite ? ds : ls).put("site", siteId);
        (isLight(id) ? ls : ds).put("creature", id);
        var scn = scenario(ls, ds);
        var creature = creature(scn, id);
        scn.StartGame();
        scn.MoveLocationToTable(darkSite ? scn.GetDSCard("site") : scn.GetLSCard("site"));
        scn.MoveCardsToHand(creature);
        scn.LSActivateForceCheat(3);
        scn.DSActivateForceCheat(3);
        skipToOwnersTurn(scn, id, Phase.DEPLOY);
        return isLight(id) ? scn.LSDeployAvailable(creature) : scn.DSDeployAvailable(creature);
    }

    @Test
    public void BogWingHabitatIsExteriorSitesOnThePublishedPlanets() {
        for (String bare : new String[]{"4_3", "4_108"}) {
            for (String state : new String[]{"", "o", "d"}) {
                String id = bare + state;
                // Dagobah: Jungle (exterior), Endor: Hidden Forest Trail, Yavin 4: Jungle, Dagobah: Cave (interior)
                assertTrue(id, bogWingDeploysTo(id, "4_86"));
                assertEquals(id, state.equals("o"), bogWingDeploysTo(id, "8_75"));
                assertEquals(id, state.equals("o"), bogWingDeploysTo(id, "1_137"));
                assertEquals(id, state.isEmpty(), bogWingDeploysTo(id, "4_158"));
            }
        }
    }

    /** Bog-wing grabs a Rebel Trooper at the first of three adjacent sites. Returns whether he may be carried only one site away. */
    private static boolean mayBeCarriedOneSiteAway(String id) {
        var scn = creatureScenario(id, Map.of("jungle", "4_86", "swamp", "4_87", "clearing", "4_85", "rebel", "1_28"));
        var rebel = scn.GetLSCard("rebel");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("jungle"));
        scn.MoveLocationToTable(scn.GetLSCard("swamp"));
        scn.MoveLocationToTable(scn.GetLSCard("clearing"));
        // Bog-wing is at an end of the row of three sites
        PhysicalCardImpl end = null, middle = null, far = null;
        for (String name : new String[]{"jungle", "swamp", "clearing"}) {
            PhysicalCardImpl site = scn.GetLSCard(name);
            int adjacent = 0;
            for (String other : new String[]{"jungle", "swamp", "clearing"})
                if (!other.equals(name) && scn.IsAdjacentTo(site, scn.GetLSCard(other)))
                    ++adjacent;
            if (adjacent == 2) middle = site;
            else if (end == null) end = site;
            else far = site;
        }
        skipToOwnersTurn(scn, id, Phase.CONTROL);
        scn.MoveCardsToLocation(end, creature(scn, id), rebel);
        scn.SkipToPhase(Phase.BATTLE);
        attack(scn, id);
        boolean oneSiteAway = scn.DSAnyDecisionsAvailable() && scn.DSDecisionAvailable("Choose site to relocate");
        if (oneSiteAway) {
            assertTrue(id, scn.DSHasCardChoicesAvailable(middle, far));
            scn.DSChooseCard(middle);
            scn.PassAllResponses();
            assertTrue(id, scn.CardsAtLocation(middle, rebel, creature(scn, id)));
        }
        else {
            // Two sites away is the only possibility, so it is done without a choice
            assertTrue(id, scn.CardsAtLocation(far, rebel, creature(scn, id)));
        }
        assertEquals(id, null, creature(scn, id).getAttachedTo());
        return oneSiteAway;
    }

    @Test
    public void BogWingCarriesTheCharacterAsFarAsPossible() {
        for (String bare : new String[]{"4_3", "4_108"}) {
            assertTrue(mayBeCarriedOneSiteAway(bare));
            assertFalse(mayBeCarriedOneSiteAway(bare + "o"));
            assertFalse(mayBeCarriedOneSiteAway(bare + "d"));
        }
    }

    // ---------------------------------------------------------------- Mynock

    /**
     * A Mynock is on a TIE Fighter (power 1, no hyperspeed) during its owner's control phase, so both are < 1 and it
     * detaches. Returns whether it may attach again in the battle phase of that turn.
     */
    private static boolean mynockMayAttachAgain(String id) {
        var ls = new HashMap<>(Map.of("system", "1_127"));
        var ds = new HashMap<>(Map.of("tie", "1_304"));
        (isLight(id) ? ls : ds).put("creature", id);
        var scn = scenario(ls, ds);
        var tie = scn.GetDSCard("tie");
        var mynock = creature(scn, id);
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("system"));
        scn.MoveCardsToLocation(scn.GetLSCard("system"), tie);
        skipToOwnersTurn(scn, id, Phase.CONTROL);
        scn.AttachCardsTo(tie, mynock);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(id, scn.IsAttachedTo(tie, mynock));
        assertTrue(id, scn.CardsAtLocation(scn.GetLSCard("system"), mynock));
        scn.SkipToPhase(Phase.BATTLE);
        return attackAvailable(scn, id);
    }

    @Test
    public void MynockThatDetachedMayAttachAgainDuringTheSameTurn() {
        for (String bare : new String[]{"4_4", "4_110"}) {
            assertFalse(mynockMayAttachAgain(bare));
            assertTrue(mynockMayAttachAgain(bare + "o"));
            assertTrue(mynockMayAttachAgain(bare + "d"));
        }
    }

    // ---------------------------------------------------------------- Vine Snake

    /** Vine Snake is at a site with R2-D2 only. */
    private static VirtualTableScenario snakeWithDroid(String id) {
        var scn = creatureScenario(id, Map.of("r2", "2_14", "jungle", "4_86"));
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("jungle"));
        skipToOwnersTurn(scn, id, Phase.CONTROL);
        scn.MoveCardsToLocation(scn.GetLSCard("jungle"), creature(scn, id), scn.GetLSCard("r2"));
        scn.SkipToPhase(Phase.BATTLE);
        return scn;
    }

    @Test
    public void VineSnakeAttachesToADroidAndEatsIt() {
        for (String bare : new String[]{"4_7", "4_113"}) {
            assertFalse(bare, attackAvailable(snakeWithDroid(bare), bare));
            for (String id : new String[]{bare + "o", bare + "d"}) {
                var scn = snakeWithDroid(id);
                var r2 = scn.GetLSCard("r2");
                assertTrue(id, attackAvailable(scn, id));
                attack(scn, id);
                assertTrue(id, scn.IsAttachedTo(r2, creature(scn, id)));
                assertEquals(id, 1, scn.GetPower(r2));

                // R2-D2 has no ability: destiny 1 adds 1 to X, and power 0 means that it is eaten
                scn.SkipToPhase(Phase.MOVE);
                if (isLight(id)) {
                    scn.PrepareLSDestiny(1);
                    scn.LSUseCardAction(creature(scn, id), "Draw destiny");
                }
                else {
                    scn.PrepareDSDestiny(1);
                    scn.DSUseCardAction(creature(scn, id), "Draw destiny");
                }
                scn.PassAllResponses();
                assertEquals(id, Zone.TOP_OF_LOST_PILE, r2.getZone());
            }
        }
    }
}
