package com.gempukku.swccgo.achievements.b06;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;

/**
 * Commando Training (commando-training), People, 3 points, Light Side.
 * Catalog wording: "You have Commando Training on table and 4 or more non-unique Rebels armed with non-unique blasters."
 * <p>
 * Commando Training is on Light's side of the table. Four Rebel Troopers (non-unique) wait at Cloud City: Chasm
 * Walkway, three of them armed with a Blaster (non-unique); the fourth Blaster is deployed on the fourth Rebel
 * Trooper ("Use 1 Force to deploy on your warrior").
 */
public class Achievement_commando_training_Tests {
    private static final String ID = "commando-training";

    private static VirtualTableScenario table() {
        return B06Table.open(
                new HashMap<>() {{
                    put("training", "8_36");    // Commando Training
                    for (int i = 1; i <= 4; i++) {
                        put("rebel" + i, "1_28");      // Rebel Trooper
                        put("blaster" + i, "1_152");   // Blaster
                    }
                    put("bruckman", "8_28");    // Sergeant Bruckman: a unique Rebel
                }},
                new HashMap<>() {{
                }});
    }

    /** Light deploys the fourth Blaster on {@code bearer}. */
    private static void armFourth(VirtualTableScenario scn, com.gempukku.swccgo.game.PhysicalCardImpl bearer) {
        var blaster = scn.GetLSCard("blaster4");
        scn.MoveCardsToLSHand(blaster);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSActivateForceCheat(1);
        scn.LSDeployCard(blaster);
        scn.LSChooseCard(bearer);
        scn.PassAllResponses();
        assertSame(bearer, blaster.getAttachedTo());
    }

    private static void armThree(VirtualTableScenario scn, com.gempukku.swccgo.game.PhysicalCardImpl fourth) {
        var walkway = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(walkway, scn.GetLSCard("rebel1"), scn.GetLSCard("rebel2"), scn.GetLSCard("rebel3"), fourth);
        scn.AttachCardsTo(scn.GetLSCard("rebel1"), scn.GetLSCard("blaster1"));
        scn.AttachCardsTo(scn.GetLSCard("rebel2"), scn.GetLSCard("blaster2"));
        scn.AttachCardsTo(scn.GetLSCard("rebel3"), scn.GetLSCard("blaster3"));
    }

    @Test
    public void CommandoTrainingCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Commando Training", row.name());
        assertEquals("You have Commando Training on table and 4 or more non-unique Rebels armed with non-unique blasters.", row.description());
        assertEquals(3, row.points());
        assertEquals("Professions & Droids", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void FourthArmedRebelTrooperWithCommandoTrainingEarnsItForLightOnly() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("training"));
        armThree(scn, scn.GetLSCard("rebel4"));

        armFourth(scn, scn.GetLSCard("rebel4"));
        // Commando Training: each armed non-unique Rebel is forfeit +2 (Rebel Trooper forfeit 2 + 2 = 4).
        assertEquals(4, scn.GetForfeit(scn.GetLSCard("rebel4")), 0.001);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void FourArmedRebelTroopersWithoutCommandoTrainingDoNotEarnIt() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        armThree(scn, scn.GetLSCard("rebel4"));

        armFourth(scn, scn.GetLSCard("rebel4"));

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void ThreeArmedRebelTroopersAndAnArmedSergeantBruckmanDoNotEarnIt() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("training"));
        armThree(scn, scn.GetLSCard("bruckman"));

        // Sergeant Bruckman is unique: Commando Training does not count him.
        armFourth(scn, scn.GetLSCard("bruckman"));

        awards.AssertNobodyEarned(ID);
    }
}
