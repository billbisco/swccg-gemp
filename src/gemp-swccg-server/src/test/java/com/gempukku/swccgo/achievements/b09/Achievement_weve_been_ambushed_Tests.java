package com.gempukku.swccgo.achievements.b09;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/**
 * We've Been Ambushed (weve-been-ambushed), Force, 3 points, Generic.
 * Catalog wording: "You play Counter Surprise Assault or Surprise Counter Assault to cancel an opponent's Force drain."
 * <p>
 * Counter Surprise Assault (Dark) cancels a drain at a mobile site (Cloud City: Chasm Walkway is mobile); Surprise
 * Counter Assault (Light) cancels a drain at an exterior Endor site. Each uses 4 Force.
 */
public class Achievement_weve_been_ambushed_Tests {
    private static final String ID = "weve-been-ambushed";

    private static VirtualTableScenario table() {
        return B09Table.open(
                new HashMap<>() {{
                    put("rebel", "1_28");       // Rebel Trooper
                    put("sca", "8_60");         // Surprise Counter Assault
                    put("cantina", "1_128");    // Tatooine: Cantina
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");    // Stormtrooper
                    put("csa", "7_249");        // Counter Surprise Assault
                    put("dense", "8_162");      // Endor: Dense Forest, exterior
                    put("sy", "7_208");         // Sy Snootles
                    put("techmor", "2_105");
                    put("lynme", "7_188");
                    put("ommniBox", "1_262");   // Ommni Box
                }});
    }

    @Test
    public void WeveBeenAmbushedCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("We've Been Ambushed", row.name());
        assertEquals("You play Counter Surprise Assault or Surprise Counter Assault to cancel an opponent's Force drain.", row.description());
        assertEquals(3, row.points());
        assertEquals("Force", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void CounterSurpriseAssaultCancelingADrainAtAMobileSiteEarnsItForDarkOnly() {
        var scn = table();
        var walkway = scn.GetLSStartingLocation();
        var csa = scn.GetDSCard("csa");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(walkway, scn.GetLSCard("rebel"));
        scn.MoveCardsToDSHand(csa);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(2);
        scn.DSActivateForceCheat(4);

        scn.LSForceDrainAt(walkway);
        scn.DSExpectDecision("Force drain initiated");
        scn.DSPlayCard(csa, "Cancel Force drain");
        scn.PassAllResponses();
        // The drain is canceled; Dark may now deploy non-unique troopers from Reserve Deck, and takes none.
        scn.DSExpectDecision("Choose non-unique troopers to deploy from Reserve Deck");
        scn.DSDecided("");
        // Dark's Reserve Deck is reshuffled; then the Rebel Trooper may 'escape' to Used Pile, and Light keeps it on table.
        scn.PassAllResponses();
        scn.LSChooseNo();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveForceDrain());

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void SurpriseCounterAssaultCancelingADrainAtAnEndorSiteEarnsItForLightOnly() {
        var scn = table();
        var dense = scn.GetDSCard("dense");
        var sca = scn.GetLSCard("sca");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(dense);
        scn.MoveCardsToLocation(dense, scn.GetDSCard("trooper"));
        scn.MoveCardsToLSHand(sca);
        scn.DSActivateForceCheat(2);
        scn.LSActivateForceCheat(4);
        scn.SkipToPhase(Phase.CONTROL);

        scn.DSForceDrainAt(dense);
        scn.LSExpectDecision("Force drain initiated");
        scn.LSPlayCard(sca, "Cancel Force drain");
        scn.PassAllResponses();
        // The drain is canceled; Light may now deploy non-unique Ewoks from Reserve Deck, and takes none.
        scn.LSExpectDecision("Choose non-unique Ewoks to deploy from Reserve Deck");
        scn.LSDecided("");
        // Light's Reserve Deck is reshuffled; then the Stormtrooper may 'escape' to Used Pile, and Dark keeps it on table.
        scn.PassAllResponses();
        scn.DSChooseNo();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveForceDrain());

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void ADrainCanceledByOmmniBoxInsteadDoesNotEarnIt() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        var cantina = scn.GetLSCard("cantina");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(cantina);
        // Sy Snootles, Tech Mo'r and Lyn Me let Ommni Box cancel a drain at a site related to the Marketplace.
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("sy"), scn.GetDSCard("techmor"), scn.GetDSCard("lynme"));
        scn.MoveCardsToLocation(cantina, scn.GetLSCard("rebel"));
        scn.MoveCardsToDSHand(scn.GetDSCard("ommniBox"), scn.GetDSCard("csa"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(2);
        scn.DSActivateForceCheat(4);

        scn.LSForceDrainAt(cantina);
        scn.DSExpectDecision("Force drain initiated");
        scn.DSPlayCard(scn.GetDSCard("ommniBox"), "Cancel Force drain");
        scn.PassAllResponses();
        assertFalse(scn.IsActiveForceDrain());

        awards.AssertNobodyEarned(ID);
    }
}
