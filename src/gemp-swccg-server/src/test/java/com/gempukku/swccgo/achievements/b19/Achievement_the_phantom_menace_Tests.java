package com.gempukku.swccgo.achievements.b19;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * The Phantom Menace (the-phantom-menace), Plays group, 3 points, Generic.
 * Catalog wording: "You have 8 or more Effects on table at once."
 * <p>
 * Dark has Blaster Racks (1_211, unrestricted Effect: "Deploy on your side of table") on table and deploys one more;
 * Light the same with Scanner Techs (2_37). The count is taken when an Effect is deployed. The opponent's Effects do
 * not count toward a player's total.
 */
public class Achievement_the_phantom_menace_Tests {
    private static final String ID = "the-phantom-menace";

    private static VirtualTableScenario table() {
        return B19Table.open(
                new HashMap<>() {{
                    for (int i = 1; i <= 8; i++)
                        put("techs" + i, "2_37");
                }},
                new HashMap<>() {{
                    for (int i = 1; i <= 8; i++)
                        put("rack" + i, "1_211");
                }});
    }

    @Test
    public void ThePhantomMenaceCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("The Phantom Menace", row.name());
        assertEquals("You have 8 or more Effects on table at once.", row.description());
        assertEquals(3, row.points());
        assertEquals("Interrupts & Effects", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void DeployingAnEighthEffectEarnsItForDarkOnly() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        darkRacksOnTable(scn, 7);

        darkDeploysRack(scn, "rack8");

        awards.AssertEarned(scn.DS, ID);
        assertEquals("8", awards.Detail(scn.DS, ID));
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void DeployingAnEighthEffectEarnsItForLightOnly() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        for (int i = 1; i <= 7; i++)
            scn.MoveCardsToLSSideOfTable(scn.GetLSCard("techs" + i));
        var techs = scn.GetLSCard("techs8");
        scn.SkipToLSTurn(Phase.ACTIVATE);
        scn.MoveCardsToLSHand(techs);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSActivateForceCheat(3);

        scn.LSDeployCard(techs);
        scn.PassAllResponses();

        assertTrue(techs.getZone().isInPlay());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void SevenEffectsDoNotEarnIt() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        darkRacksOnTable(scn, 6);
        // Light's Effects on table are not Dark's.
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("techs1"), scn.GetLSCard("techs2"));

        darkDeploysRack(scn, "rack8");

        awards.AssertNobodyEarned(ID);
    }

    /** Blaster Racks 1 to {@code count} on Dark's side of the table; rack8 in hand; Dark's deploy phase. */
    private static void darkRacksOnTable(VirtualTableScenario scn, int count) {
        for (int i = 1; i <= count; i++)
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("rack" + i));
        scn.MoveCardsToDSHand(scn.GetDSCard("rack8"));
        scn.DSActivateForceCheat(3);
        scn.SkipToPhase(Phase.DEPLOY);
    }

    private static void darkDeploysRack(VirtualTableScenario scn, String name) {
        var rack = scn.GetDSCard(name);
        scn.DSDeployCard(rack);
        scn.PassAllResponses();
        assertTrue(rack.getZone().isInPlay());
    }
}
