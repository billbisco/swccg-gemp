package com.gempukku.swccgo.achievements.b06;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * New Acquisitions (new-acquisitions), People, 3 points, Dark Side.
 * Catalog wording: "Your EV-9D9 Force drains for 3 or more at the Droid Workshop, Droid Junkheap or Incinerator."
 * <p>
 * EV-9D9: "May Force drain at Droid Workshop, Droid Junkheap or Incinerator (+1 for each other droid present,
 * including captive droids)." Dark drains at Cloud City: Incinerator (1 Light Side icon) with a Stormtrooper for
 * presence, and at Jabba's Palace: Droid Workshop (no Light Side icon: EV-9D9 alone lets Dark drain there).
 */
public class Achievement_new_acquisitions_Tests {
    private static final String ID = "new-acquisitions";

    private static VirtualTableScenario table() {
        return B06Table.open(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("incinerator", "5_170");    // Cloud City: Incinerator (Dark)
                    put("workshop", "6_163");       // Jabba's Palace: Droid Workshop
                    put("ev9d9", "6_102");
                    put("eg6", "1_175");            // EG-6 (Eegee-Six)
                    put("mouse", "1_188");          // MSE-6 'Mouse' Droid
                    put("mouse2", "1_188");
                    put("trooper", "1_194");
                }});
    }

    private static void drain(VirtualTableScenario scn, com.gempukku.swccgo.game.PhysicalCardImpl site, int amount) {
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(site);
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(amount, scn.GetLSLostPileCount());
    }

    @Test
    public void NewAcquisitionsCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("New Acquisitions", row.name());
        assertEquals("Your EV-9D9 Force drains for 3 or more at the Droid Workshop, Droid Junkheap or Incinerator.", row.description());
        assertEquals(3, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void EV9D9DrainOfThreeAtTheIncineratorEarnsItForDarkOnly() {
        var scn = table();
        var incinerator = scn.GetDSCard("incinerator");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(incinerator);
        scn.MoveCardsToLocation(incinerator, scn.GetDSCard("ev9d9"), scn.GetDSCard("eg6"), scn.GetDSCard("mouse"), scn.GetDSCard("trooper"));

        // 1 Light Side icon + 1 for each of the 2 other droids present = 3.
        drain(scn, incinerator, 3);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void EV9D9DrainOfThreeAtTheDroidWorkshopEarnsIt() {
        var scn = table();
        var workshop = scn.GetDSCard("workshop");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(workshop);
        scn.MoveCardsToLocation(workshop, scn.GetDSCard("ev9d9"), scn.GetDSCard("eg6"), scn.GetDSCard("mouse"), scn.GetDSCard("mouse2"),
                scn.GetDSCard("trooper"));

        // No Light Side icon; 1 for each of the 3 other droids present = 3.
        drain(scn, workshop, 3);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void EV9D9DrainOfTwoAtTheIncineratorDoesNotEarnIt() {
        var scn = table();
        var incinerator = scn.GetDSCard("incinerator");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(incinerator);
        scn.MoveCardsToLocation(incinerator, scn.GetDSCard("ev9d9"), scn.GetDSCard("eg6"), scn.GetDSCard("trooper"));

        // 1 Light Side icon + 1 other droid = 2.
        drain(scn, incinerator, 2);

        awards.AssertNobodyEarned(ID);
    }
}
