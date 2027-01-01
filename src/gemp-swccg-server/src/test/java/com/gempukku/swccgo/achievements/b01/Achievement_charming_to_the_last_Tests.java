package com.gempukku.swccgo.achievements.b01;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Charming To The Last (charming-to-the-last), People, 3 points, Generic.
 * Catalog wording: "Your Jess or Rystall 'charms' an opponent's character."
 * <p>
 * Jess (Light): "Once during each of your turns, may use 1 Force to 'charm' one male alien of ability &lt; 3 present;
 * male is forfeit = 0 for remainder of turn." Rystall (Dark) charms "one male of ability &lt; 3 present". Jess may
 * also charm her own side's male alien, which does not count.
 */
public class Achievement_charming_to_the_last_Tests {
    private static final String ID = "charming-to-the-last";

    private static VirtualTableScenario table() {
        return B01Table.open(
                new HashMap<>() {{
                    put("jess", "6_021");
                    put("kitonak", "6_023");    // Light's own male alien, ability 1
                    put("rebel", "1_028");      // Rebel Trooper, male, ability 1
                }},
                new HashMap<>() {{
                    put("rystall", "7_200");
                    put("wuher", "1_198");      // male alien, ability 1
                }});
    }

    @Test
    public void CharmingToTheLastCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Charming To The Last", row.name());
        assertEquals("Your Jess or Rystall 'charms' an opponent's character.", row.description());
        assertEquals(3, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Generic", row.side());
    }

    /** In Light's control phase, Jess uses 1 Force to charm {@code male}. */
    private static void jessCharms(VirtualTableScenario scn, com.gempukku.swccgo.game.PhysicalCardImpl male) {
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(1);
        scn.LSUseCardAction(scn.GetLSCard("jess"), "'Charm' a male");
        scn.LSChooseCard(male);
        scn.PassAllResponses();
        assertEquals(0, scn.GetForfeit(male), 0.001);
    }

    @Test
    public void JessCharmingWuherEarnsItForLightOnly() {
        var scn = table();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetLSCard("jess"), scn.GetDSCard("wuher"));

        jessCharms(scn, scn.GetDSCard("wuher"));

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void JessCharmingHerOwnKitonakEarnsNothing() {
        var scn = table();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetLSCard("jess"), scn.GetLSCard("kitonak"));

        jessCharms(scn, scn.GetLSCard("kitonak"));

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void RystallCharmingARebelTrooperEarnsItForDarkOnly() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        var rebel = scn.GetLSCard("rebel");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("rystall"), rebel);

        scn.DSActivateForceCheat(1);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(scn.GetDSCard("rystall"), "'Charm' a male");
        scn.DSChooseCard(rebel);
        scn.PassAllResponses();
        assertEquals(0, scn.GetForfeit(rebel), 0.001);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }
}
