package com.gempukku.swccgo.achievements.b01;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Galactic Dance (galactic-dance), People, 3 points, Generic.
 * Catalog wording: "Your Max Rebo's The Bith Shuffle or your Sy Snootles' Ommni Box cancels a Force drain."
 * <p>
 * Max Rebo (Light): "If at same site as another of your musicians, you may play Bith Shuffle to cancel a Force drain at
 * an adjacent site." Sy Snootles (Dark): "Once each turn when you have at least 3 musicians on table, may play Ommni
 * Box to cancel opponent's Force drain at a related site." Tatooine: Cantina is next to Tatooine: Marketplace.
 * The Virtual Max Rebo (1291_46, Bill agreed it counts, 18 Dec 2026): "While at a battleground site: you may play Bith
 * Shuffle or Ommni Box to cancel a Force drain at a related location"; he needs no other musician.
 */
public class Achievement_galactic_dance_Tests {
    private static final String ID = "galactic-dance";

    private static VirtualTableScenario table() {
        return B01Table.open(
                new HashMap<>() {{
                    put("cantina", "1_128");    // Tatooine: Cantina (Light)
                    put("max", "6_028");
                    put("maxV", "1291_46");     // Max Rebo (Virtual)
                    put("kitonak", "6_023");
                    put("bithShuffle", "1_115");
                    put("rebel", "1_028");
                }},
                new HashMap<>() {{
                    put("sy", "7_208");
                    put("techmor", "2_105");
                    put("lynme", "7_188");
                    put("ommniBox", "1_262");
                    put("trooper", "1_194");
                }});
    }

    @Test
    public void GalacticDanceCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Galactic Dance", row.name());
        assertEquals("Your Max Rebo's The Bith Shuffle or your Sy Snootles' Ommni Box cancels a Force drain.", row.description());
        assertEquals(3, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void MaxRebosBithShuffleCancelingADrainEarnsItForLightOnly() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        var cantina = scn.GetLSCard("cantina");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(cantina);
        assertTrue(scn.IsAdjacentTo(marketplace, cantina));
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("trooper"));
        scn.MoveCardsToLocation(cantina, scn.GetLSCard("max"), scn.GetLSCard("kitonak"));
        scn.MoveCardsToLSHand(scn.GetLSCard("bithShuffle"));
        scn.DSActivateForceCheat(2);
        scn.SkipToPhase(Phase.CONTROL);

        // Dark drains at the Marketplace, next to Max Rebo and the Kitonak.
        scn.DSForceDrainAt(marketplace);
        scn.LSExpectDecision("Force drain initiated");
        scn.LSPlayCard(scn.GetLSCard("bithShuffle"), "Cancel Force drain");
        scn.PassAllResponses();
        assertFalse(scn.IsActiveForceDrain());

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void VirtualMaxRebosBithShuffleCancelingADrainEarnsItForLightOnly() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        var cantina = scn.GetLSCard("cantina");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(cantina);
        // The Virtual Max Rebo alone at the Cantina (a battleground site); the Marketplace is a related location.
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("trooper"));
        scn.MoveCardsToLocation(cantina, scn.GetLSCard("maxV"));
        scn.MoveCardsToLSHand(scn.GetLSCard("bithShuffle"));
        scn.DSActivateForceCheat(2);
        scn.SkipToPhase(Phase.CONTROL);

        scn.DSForceDrainAt(marketplace);
        scn.LSExpectDecision("Force drain initiated");
        scn.LSPlayCard(scn.GetLSCard("bithShuffle"), "Cancel Force drain");
        scn.PassAllResponses();
        assertFalse(scn.IsActiveForceDrain());

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void SySnootlesOmmniBoxCancelingADrainEarnsItForDarkOnly() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        var cantina = scn.GetLSCard("cantina");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(cantina);
        // Sy Snootles, Tech Mo'r and Lyn Me: 3 musicians on table. The Cantina is related to the Marketplace.
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("sy"), scn.GetDSCard("techmor"), scn.GetDSCard("lynme"));
        scn.MoveCardsToLocation(cantina, scn.GetLSCard("rebel"));
        scn.MoveCardsToDSHand(scn.GetDSCard("ommniBox"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(2);

        scn.LSForceDrainAt(cantina);
        scn.DSExpectDecision("Force drain initiated");
        scn.DSPlayCard(scn.GetDSCard("ommniBox"), "Cancel Force drain");
        scn.PassAllResponses();
        assertFalse(scn.IsActiveForceDrain());

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void BithShufflePlayedOnlyToShuffleEarnsNothing() {
        var scn = table();
        var cantina = scn.GetLSCard("cantina");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(cantina, scn.GetLSCard("max"), scn.GetLSCard("kitonak"));
        scn.MoveCardsToLSHand(scn.GetLSCard("bithShuffle"));
        scn.SkipToLSTurn(Phase.CONTROL);

        // Max Rebo is in place, but The Bith Shuffle only shuffles Light's Reserve Deck.
        scn.LSPlayCard(scn.GetLSCard("bithShuffle"), "Shuffle card pile");
        scn.LSChooseCard(scn.GetTopOfLSReserveDeck());
        scn.PassAllResponses();

        awards.AssertNobodyEarned(ID);
    }
}
