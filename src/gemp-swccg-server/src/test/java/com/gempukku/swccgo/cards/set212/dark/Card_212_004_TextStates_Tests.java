package com.gempukku.swccgo.cards.set212.dark;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.timing.Effect;
import org.junit.Test;

import java.time.LocalDate;
import java.util.HashMap;

import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.info;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.stepUntil;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.zone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertFalse;

/** Slip Sliding Away (V): the May 2020, October 2020 and April 2022 texts. */
public class Card_212_004_TextStates_Tests {
    @Test
    public void SlipSlidingAwayOlderTexts() {
        info("212_4o", "Printed", LocalDate.of(2020, 5, 12),
                "If you have deployed a site with exactly two [Dark Side] (and no other locations), deploy a battleground site. Then, unless you have deployed a site with \"Palace\" in title, may deploy up to three Effects that are always immune to Alter. Place Interrupt in Lost Pile.");
        info("212_4o1", "PC-E1", LocalDate.of(2020, 10, 15),
                "If you have deployed a site with exactly two [Dark Side] (and no other locations), deploy a battleground site. Then, unless you have deployed Imperial Square or a site with \"Palace\" in title, deploy up to three Effects that are always immune to Alter. Place Interrupt in Lost Pile.");
        info("212_4o2", "PC-E2", LocalDate.of(2022, 4, 21),
                "If you have deployed a site (except Imperial Square) with exactly two [Dark Side] (and no other locations), deploy a related (or mobile) battleground site and up to three Effects that deploy for free and are always immune to Alter. Place Interrupt in Lost Pile.");
    }

    private static VirtualTableScenario start(String id, String startingSite) {
        var scn = new VirtualTableScenario(new HashMap<>(), new HashMap<>() {{
            put("slip", id);
            put("chamber", "5_166"); // Cloud City: Carbonite Chamber
            put("cantina", "1_290"); // Tatooine: Cantina
            put("audience", "6_162"); // Jabba's Palace: Audience Chamber
            put("crush", "109_9"); // Crush The Rebellion (always immune to Alter, free)
            put("grabber", "200_112"); // Something Special Planned For Them
            put("arrest", "12_135"); // Imperial Arrest Order & Secret Plans
            put("collection", "219_20"); // Thrawn's Art Collection (always immune to Alter, deploys for 4 Force)
            put("presence", "1_227"); // Presence Of The Force (not immune to Alter)
        }}, 30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DSStartingLocation(startingSite),
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, "anything_goes");
        scn.StartGame();
        return scn;
    }

    private static boolean mayChoose(VirtualTableScenario scn, String card) {
        var decision = scn.DSGetDecision();
        return decision != null && decision.getDecisionParameters().containsKey("cardId") && scn.DSHasCardChoiceAvailable(scn.GetDSCard(card));
    }

    /** Plays the Interrupt and deploys the site; stops when an Effect can be chosen or the game goes on. */
    private static void playAndDeploy(VirtualTableScenario scn, String site) {
        scn.DSExpectDecision("starting interrupt");
        scn.DSChooseCard(scn.GetDSCard("slip"));
        stepUntil(scn, () -> mayChoose(scn, site));
        scn.DSChooseCard(scn.GetDSCard(site));
        stepUntil(scn, () -> mayChoose(scn, "crush") || scn.GetCurrentPhase() == Phase.ACTIVATE);
        assertEquals(Zone.LOCATIONS, scn.GetDSCard(site).getZone());
    }

    @Test
    public void SlipSlidingAwayOriginalDeploysAnyBattlegroundSiteAndEffectsThatCostForce() {
        for (String id : new String[]{"212_4o", "212_4o1"}) {
            var scn = start(id, "1_295"); // Tatooine: Mos Eisley
            playAndDeploy(scn, "chamber");
            assertTrue(id, mayChoose(scn, "crush"));
            assertTrue(id, mayChoose(scn, "collection"));
            assertFalse(id, mayChoose(scn, "presence"));
            // "may deploy up to three" against "deploy up to three"
            assertEquals(id, id.equals("212_4o") ? 0 : 1, scn.DSGetChoiceMin());
            scn.DSChooseCard(scn.GetDSCard("collection"));
            stepUntil(scn, () -> scn.GetCurrentPhase() == Phase.ACTIVATE);
            assertEquals(Zone.SIDE_OF_TABLE, scn.GetDSCard("collection").getZone());
            assertEquals(Zone.LOST_PILE, zone(scn.GetDSCard("slip")));
        }
    }

    @Test
    public void SlipSlidingAwayDeploysNoEffectsAfterAPalaceSite() {
        for (String id : new String[]{"212_4o", "212_4o1"}) {
            var scn = start(id, "1_295");
            playAndDeploy(scn, "audience"); // the battleground site just deployed counts
            assertEquals(id, Phase.ACTIVATE, scn.GetCurrentPhase());
            assertEquals(Zone.LOST_PILE, zone(scn.GetDSCard("slip")));
        }
    }

    @Test
    public void SlipSlidingAwayFromImperialSquareByText() {
        var original = start("212_4o", "7_278"); // Coruscant: Imperial Square
        playAndDeploy(original, "chamber");
        assertTrue(mayChoose(original, "crush"));

        var october2020 = start("212_4o1", "7_278");
        playAndDeploy(october2020, "chamber");
        assertEquals(Phase.ACTIVATE, october2020.GetCurrentPhase());

        // April 2022: may not be played at all
        assertFalse(start("212_4o2", "7_278").DSDecisionAvailable("starting interrupt"));
    }

    @Test
    public void SlipSlidingAwayApril2022DeploysARelatedOrMobileSiteAndFreeEffects() {
        var scn = start("212_4o2", "1_295");
        scn.DSExpectDecision("starting interrupt");
        scn.DSChooseCard(scn.GetDSCard("slip"));
        stepUntil(scn, () -> mayChoose(scn, "cantina"));
        assertTrue(mayChoose(scn, "chamber")); // mobile
        scn.DSChooseCard(scn.GetDSCard("cantina"));
        stepUntil(scn, () -> mayChoose(scn, "crush"));
        assertFalse(mayChoose(scn, "collection"));
        assertFalse(mayChoose(scn, "presence"));
    }
}
