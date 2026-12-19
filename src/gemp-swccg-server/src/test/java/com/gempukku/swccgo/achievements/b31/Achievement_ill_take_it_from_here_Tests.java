package com.gempukku.swccgo.achievements.b31;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.GameUtils;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * I'll Take It From Here (ill-take-it-from-here), Ships and places, 3 points, Generic.
 * Catalog wording: "Your Eject! Eject! or Come With Me removes a starfighter's permanent pilots."
 * <p>
 * Both cards: "Use 1 Force to target a starfighter having one or more permanent pilots. Draw destiny. If destiny &gt; 2,
 * deploy on starfighter to remove all permanent pilots (otherwise, Effect is lost)." Light's Eject! Eject! targets Dark's
 * TIE Fighter at Kashyyyk; Dark's Come With Me targets Light's X-wing. Near miss: a destiny of 2, so the Effect is lost.
 */
public class Achievement_ill_take_it_from_here_Tests {
    private static final String ID = "ill-take-it-from-here";

    private static VirtualTableScenario table() {
        return B31Table.open(
                new HashMap<>() {{
                    put("kashyyyk", "2_64");     // Kashyyyk (Light)
                    put("eject", "2_32");        // Eject! Eject!
                    put("xwing", "1_146");       // X-wing (permanent pilot)
                }},
                new HashMap<>() {{
                    put("comewithme", "2_118");  // Come With Me
                    put("tie", "1_304");         // TIE Fighter (permanent pilot)
                }});
    }

    /** Light deploys Eject! Eject! on Dark's TIE Fighter at Kashyyyk; Light's destiny is {@code destiny}. */
    private static void lightEjects(VirtualTableScenario scn, int destiny) {
        var kashyyyk = scn.GetLSCard("kashyyyk");
        var eject = scn.GetLSCard("eject");
        scn.MoveLocationToTable(kashyyyk);
        scn.MoveCardsToLocation(kashyyyk, scn.GetDSCard("tie"), scn.GetLSCard("xwing"));
        scn.MoveCardsToLSHand(eject);
        scn.LSActivateForceCheat(2);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.PrepareLSDestiny(destiny);
        scn.LSDeployCard(eject);
        scn.LSChooseCard(scn.GetDSCard("tie"));
        scn.PassAllResponses();
    }

    @Test
    public void IllTakeItFromHereCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("I'll Take It From Here", row.name());
        assertEquals("Your Eject! Eject! or Come With Me removes a starfighter's permanent pilots.", row.description());
        assertEquals(3, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void EjectEjectRemovingTheTieFightersPilotEarnsItForLightOnly() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // Destiny 3 > 2: Eject! Eject! stays on the TIE Fighter and removes its permanent pilot.
        lightEjects(scn, 3);

        assertEquals(scn.GetDSCard("tie"), scn.GetLSCard("eject").getAttachedTo());
        awards.AssertEarned(scn.LS, ID);
        assertEquals("TIE Fighter", awards.Detail(scn.LS, ID));
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void EjectEjectDrawingTwoEarnsNothing() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // Destiny 2, not > 2: the Effect is lost.
        lightEjects(scn, 2);

        assertEquals(Zone.LOST_PILE, GameUtils.getZoneFromZoneTop(scn.GetLSCard("eject").getZone()));
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void ComeWithMeRemovingTheXwingsPilotEarnsItForDarkOnly() {
        var scn = table();
        var kashyyyk = scn.GetLSCard("kashyyyk");
        var comeWithMe = scn.GetDSCard("comewithme");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(kashyyyk);
        scn.MoveCardsToLocation(kashyyyk, scn.GetDSCard("tie"), scn.GetLSCard("xwing"));
        scn.MoveCardsToDSHand(comeWithMe);
        scn.DSActivateForceCheat(2);
        scn.SkipToPhase(Phase.DEPLOY);
        // Destiny 4 > 2.
        scn.PrepareDSDestiny(4);
        scn.DSDeployCard(comeWithMe);
        scn.DSChooseCard(scn.GetLSCard("xwing"));
        scn.PassAllResponses();

        assertEquals(scn.GetLSCard("xwing"), comeWithMe.getAttachedTo());
        awards.AssertEarned(scn.DS, ID);
        assertEquals("X-wing", awards.Detail(scn.DS, ID));
        awards.AssertNotEarned(scn.LS, ID);
    }
}
