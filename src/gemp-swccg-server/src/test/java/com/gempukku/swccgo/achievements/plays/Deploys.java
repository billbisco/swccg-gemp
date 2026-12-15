package com.gempukku.swccgo.achievements.plays;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Cards deployed for real in a deploy phase: Effects, Chewie's chain, Jedi, senators. */
final class Deploys {
    private Deploys() {
    }

    static VirtualTableScenario scenario() {
        return PlaysTable.open(
                new HashMap<>() {{
                    put("nabooCelebration", "14_034"); // Effect: Deploy on table
                    put("yarna", "6_059");             // Yarna d'al' Gargan, an Effect that is no celebration
                    put("chewie", "2_003");
                    put("leia", "1_017");
                    put("luke", "1_019");
                    put("thatsOne", "8_041");          // Deploy on Chewie
                    put("countMeIn", "8_037");         // Deploy on Leia if That's One on table
                    put("withYouToo", "9_035");        // Deploy on Luke if That's One and Count Me In are on table
                    put("depa", "12_004");             // Jedi Masters
                    put("mace", "12_013");
                    put("quigon", "12_016");
                    put("plo", "12_021");
                    put("yoda", "12_035");
                    put("kiadi", "12_010");            // Ki-Adi-Mundi, ability 6: a Jedi Knight
                    put("senate", "12_075");           // Coruscant: Galactic Senate
                    put("senatorLeia", "1240_72");     // politics 1
                    put("unusualFear", "13_5");        // An Unusual Amount Of Fear: shields under it
                    put("shield", "13_1");
                }},
                new HashMap<>() {{
                    put("tatooineOccupation", "7_244"); // Deploy on Tatooine system if you occupy two Tatooine battleground sites
                    put("tatooine", "1_289");
                    put("moseisley", "1_295");
                    put("cantina", "1_290");
                    put("presence", "1_227");          // Presence Of The Force, an Effect that is no occupation
                    put("orn", "12_113");              // Orn Free Taa, politics 2
                }});
    }

    /** Light deploys {@code card} in its deploy phase with {@code force} Force; {@code where} is null for no choice. */
    static void lightDeploys(VirtualTableScenario scn, PhysicalCardImpl card, PhysicalCardImpl where, int force) {
        scn.MoveCardsToLSHand(card);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSActivateForceCheat(force);
        scn.LSDeployCard(card);
        if (where != null)
            scn.LSChooseCard(where);
        scn.PassAllResponses();
        assertTrue(card.getZone().isInPlay());
    }

    /** Dark deploys {@code card} in its deploy phase with {@code force} Force; {@code where} is null for no choice. */
    static void darkDeploys(VirtualTableScenario scn, PhysicalCardImpl card, PhysicalCardImpl where, int force) {
        scn.MoveCardsToHand(card);
        scn.DSActivateForceCheat(force);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(card);
        if (where != null)
            scn.DSChooseCard(where);
        scn.PassAllResponses();
        assertTrue(card.getZone().isInPlay());
    }

    /** Dark's Stormtroopers occupy Mos Eisley and the Cantina; Dark deploys Tatooine Occupation on Tatooine (4 Force). */
    static void darkDeploysTatooineOccupation(VirtualTableScenario scn) {
        var tatooine = scn.GetDSCard("tatooine");
        scn.MoveLocationToTable(tatooine);
        scn.MoveLocationToTable(scn.GetDSCard("moseisley"));
        scn.MoveLocationToTable(scn.GetDSCard("cantina"));
        scn.MoveCardsToLocation(scn.GetDSCard("moseisley"), scn.GetDSFiller(1));
        scn.MoveCardsToLocation(scn.GetDSCard("cantina"), scn.GetDSFiller(2));
        darkDeploys(scn, scn.GetDSCard("tatooineOccupation"), tatooine, 4);
        assertEquals(tatooine, scn.GetDSCard("tatooineOccupation").getAttachedTo());
    }

    /** Chewie with That's One, Leia and Luke at Light's site. */
    static void chainSetUp(VirtualTableScenario scn) {
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("chewie"), scn.GetLSCard("leia"), scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetLSCard("chewie"), scn.GetLSCard("thatsOne"));
    }

    /** Count Me In already on Leia; Light deploys I'm With You Too on Luke (7 Force): all three on table. */
    static void completeTheChain(VirtualTableScenario scn) {
        chainSetUp(scn);
        scn.AttachCardsTo(scn.GetLSCard("leia"), scn.GetLSCard("countMeIn"));
        lightDeploys(scn, scn.GetLSCard("withYouToo"), scn.GetLSCard("luke"), 7);
        assertEquals(scn.GetLSCard("luke"), scn.GetLSCard("withYouToo").getAttachedTo());
    }

    /** Light deploys Count Me In on Leia (5 Force): That's One and Count Me In, no I'm With You Too. */
    static void twoOfTheChain(VirtualTableScenario scn) {
        chainSetUp(scn);
        lightDeploys(scn, scn.GetLSCard("countMeIn"), scn.GetLSCard("leia"), 5);
        assertEquals(scn.GetLSCard("leia"), scn.GetLSCard("countMeIn").getAttachedTo());
    }

    /**
     * Light's Starting Effect An Unusual Amount Of Fear holds a Defensive Shield ("Three times per game, may play a
     * Defensive Shield from here, as if from hand"). Light plays it in its deploy phase.
     */
    static void lightPlaysAShield(VirtualTableScenario scn) {
        var fear = scn.GetLSCard("unusualFear");
        var shield = scn.GetLSCard("shield");
        scn.MoveCardsToLSSideOfTable(fear);
        scn.StackCardsOn(fear, shield);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSUseCardAction(fear, "Defensive Shield");
        scn.LSChooseCard(shield);
        scn.PassAllResponses();
        assertTrue(shield.getZone().isInPlay());
    }

    /** Five Jedi Masters (Depa Billaba, Mace Windu, Master Qui-Gon, Plo Koon, Yoda) at Light's site. */
    private static void fiveJediMasters(VirtualTableScenario scn) {
        var site = scn.GetLSStartingLocation();
        for (String master : new String[]{"depa", "mace", "quigon", "plo", "yoda"})
            scn.MoveCardsToLocation(site, scn.GetLSCard(master));
    }

    /** Light deploys Ki-Adi-Mundi (ability 6, a Jedi Knight) as the sixth Jedi (8 Force at most: +3 away from the Jedi Council Chamber). */
    static void sixthJedi(VirtualTableScenario scn) {
        fiveJediMasters(scn);
        lightDeploys(scn, scn.GetLSCard("kiadi"), scn.GetLSStartingLocation(), 8);
    }

    /** Light deploys a Rebel Trooper next to the five Jedi Masters: still five Jedi. */
    static void fiveJediAndATrooper(VirtualTableScenario scn) {
        fiveJediMasters(scn);
        lightDeploys(scn, scn.GetLSFiller(1), scn.GetLSStartingLocation(), 1);
    }

    /** Dark's Orn Free Taa (politics 2) is at the Galactic Senate; Light deploys Senator Leia Organa there. */
    static void senatorLeiaOutvoted(VirtualTableScenario scn) {
        var senate = scn.GetLSCard("senate");
        scn.MoveLocationToTable(senate);
        scn.MoveCardsToLocation(senate, scn.GetDSCard("orn"));
        lightDeploys(scn, scn.GetLSCard("senatorLeia"), senate, 3);
        assertEquals(senate, scn.GetLSCard("senatorLeia").getAtLocation());
    }

    /** Light deploys Senator Leia Organa (politics 1) to the Galactic Senate (3 Force). */
    static void senatorLeiaToTheSenate(VirtualTableScenario scn) {
        var senate = scn.GetLSCard("senate");
        scn.MoveLocationToTable(senate);
        lightDeploys(scn, scn.GetLSCard("senatorLeia"), senate, 3);
        assertEquals(senate, scn.GetLSCard("senatorLeia").getAtLocation());
    }
}
