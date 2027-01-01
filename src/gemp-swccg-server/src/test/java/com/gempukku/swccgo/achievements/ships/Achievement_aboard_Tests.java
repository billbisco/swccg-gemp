package com.gempukku.swccgo.achievements.ships;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

/**
 * Aboard (aboard), Ships and places, 1 point, Generic.
 * Catalog wording: "You deploy a droid to a starship or vehicle."
 * Light deploys R2-X2 aboard a Corellian Corvette; Dark deploys R1-G4 aboard Devastator. Both ships are at Tatooine.
 * Vehicles count too (Bill, 21 Dec 2026): Light deploys R2-X2 aboard a SoroSuub V-35 Landspeeder (1_151, "May add 1
 * driver and 3 passengers") at Light's site. Near miss: the same droid deployed to a site.
 */
public class Achievement_aboard_Tests {
    private static final String ID = "aboard";

    private VirtualTableScenario ready() {
        var scn = new VirtualTableScenario(
                new HashMap<>(Map.of("corvette", "1_140", "r2x2", "1_024", "speeder", "1_151")),
                new HashMap<>(Map.of("tatooine", "1_289", "devastator", "1_301", "r1g4", "1_192")),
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
        scn.StartGame();
        var tatooine = scn.GetDSCard("tatooine");
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, scn.GetLSCard("corvette"), scn.GetDSCard("devastator"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("speeder"));
        scn.MoveCardsToLSHand(scn.GetLSCard("r2x2"));
        scn.MoveCardsToDSHand(scn.GetDSCard("r1g4"));
        return scn;
    }

    @Test
    public void AboardCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Aboard", row.name());
        assertEquals("You deploy a droid to a starship or vehicle.", row.description());
        assertEquals(1, row.points());
        assertEquals("Professions & Droids", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void LightDeployingR2X2AboardTheCorvetteEarnsItForLightOnly() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);
        var r2x2 = scn.GetLSCard("r2x2");
        var corvette = scn.GetLSCard("corvette");
        scn.SkipToLSTurn(Phase.DEPLOY);

        scn.LSDeployCard(r2x2);
        scn.LSChooseCard(corvette);
        scn.PassAllResponses();

        assertEquals(corvette, r2x2.getAttachedTo());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void LightDeployingR2X2AboardALandspeederEarnsItForLightOnly() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);
        var r2x2 = scn.GetLSCard("r2x2");
        var speeder = scn.GetLSCard("speeder");
        scn.SkipToLSTurn(Phase.DEPLOY);

        scn.LSDeployCard(r2x2);
        scn.LSChooseCard(speeder);
        scn.PassAllResponses();

        assertEquals(speeder, r2x2.getAttachedTo());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void DarkDeployingR1G4AboardDevastatorEarnsItForDarkOnly() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);
        var r1g4 = scn.GetDSCard("r1g4");
        var devastator = scn.GetDSCard("devastator");
        scn.SkipToDSTurn(Phase.DEPLOY);

        scn.DSDeployCard(r1g4);
        scn.DSChooseCard(devastator);
        scn.PassAllResponses();

        assertEquals(devastator, r1g4.getAttachedTo());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void DeployingTheDroidToASiteEarnsNothing() {
        var scn = ready();
        var awards = AchievementRecorder.attach(scn);
        var r2x2 = scn.GetLSCard("r2x2");
        var site = scn.GetLSStartingLocation();
        scn.SkipToLSTurn(Phase.DEPLOY);

        scn.LSDeployCard(r2x2);
        scn.LSChooseCard(site);
        scn.PassAllResponses();

        assertNull(r2x2.getAttachedTo());
        assertEquals(site, r2x2.getAtLocation());
        awards.AssertNobodyEarned(ID);
    }
}
