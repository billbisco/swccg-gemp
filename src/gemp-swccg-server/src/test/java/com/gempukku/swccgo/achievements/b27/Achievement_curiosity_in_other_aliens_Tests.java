package com.gempukku.swccgo.achievements.b27;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Curiosity In Other Aliens (curiosity-in-other-aliens), People, 3 points, Light Side.
 * Catalog wording: "You have Melas present at a location with 3 or more of your other aliens."
 * <p>
 * Melas (7_32, Special Edition): "Immune to attrition &lt; X, where X = number of your aliens present (including
 * himself)." Three Shistavanen Wolfmen (1_30, aliens) wait at Light's Cloud City: Chasm Walkway; Melas is deployed
 * there from hand, or the third alien moves in to join him. The near miss has two Wolfmen and Luke Skywalker (1_19,
 * not an alien).
 */
public class Achievement_curiosity_in_other_aliens_Tests {
    private static final String ID = "curiosity-in-other-aliens";

    private static VirtualTableScenario table() {
        var scn = B27Table.open(
                new HashMap<>() {{
                    put("melas", "7_32");
                    put("wolf1", "1_30");
                    put("wolf2", "1_30");
                    put("wolf3", "1_30");
                    put("luke", "1_19");
                }},
                new HashMap<>());
        scn.StartGame();
        return scn;
    }

    private static void lightDeploysMelas(VirtualTableScenario scn) {
        var site = scn.GetLSStartingLocation();
        var melas = scn.GetLSCard("melas");
        scn.MoveCardsToLSHand(melas);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSActivateForceCheat(6);
        scn.LSDeployCard(melas);
        scn.LSChooseCard(site);
        scn.PassAllResponses();
        assertEquals(site, melas.getAtLocation());
    }

    @Test
    public void CuriosityInOtherAliensCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Curiosity In Other Aliens", row.name());
        assertEquals("You have Melas present at a location with 3 or more of your other aliens.", row.description());
        assertEquals(3, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void MelasDeployedToThreeOtherAliensEarnsItForLightOnly() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("wolf1"), scn.GetLSCard("wolf2"), scn.GetLSCard("wolf3"));

        lightDeploysMelas(scn);

        awards.AssertEarned(scn.LS, ID);
        assertEquals("3", awards.Detail(scn.LS, ID));
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void TwoAliensAndAHumanWithMelasEarnNothing() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("wolf1"), scn.GetLSCard("wolf2"), scn.GetLSCard("luke"));

        lightDeploysMelas(scn);

        awards.AssertNobodyEarned(ID);
    }
}
