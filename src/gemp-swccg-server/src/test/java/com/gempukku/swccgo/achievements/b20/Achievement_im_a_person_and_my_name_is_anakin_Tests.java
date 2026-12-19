package com.gempukku.swccgo.achievements.b20;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import java.util.HashMap;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * I'm A Person, And My Name Is Anakin (im-a-person-and-my-name-is-anakin), Force, 3 points, Light Side.
 * Catalog wording: "Your I Did It! places Boonta Eve Podrace out of play to retrieve 4 Force."
 * <p>
 * I Did It! (11_25, Light Epic Event): "Deploy on table if you've won a Podrace. Once per game, may place Boonta Eve
 * Podrace out of play to retrieve 4 Force." Light's I Did It! and Boonta Eve Podrace (11_24) are on table (the Podrace
 * already won); Light uses I Did It! in its control phase.
 */
public class Achievement_im_a_person_and_my_name_is_anakin_Tests {
    private static final String ID = "im-a-person-and-my-name-is-anakin";

    @Test
    public void ImAPersonAndMyNameIsAnakinCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("I'm A Person, And My Name Is Anakin", row.name());
        assertEquals("Your I Did It! places Boonta Eve Podrace out of play to retrieve 4 Force.", row.description());
        assertEquals(3, row.points());
        assertEquals("Podracing & Sabacc", row.group());
        assertEquals("Light Side", row.side());
    }

    private static VirtualTableScenario table() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("iDidIt", "11_25");
                    put("podrace", "11_24");
                }},
                new HashMap<>(),
                30, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    /** Both Epic Events on Light's side of the table and {@code lost} filler cards in Light's Lost Pile; Light's control phase. */
    private static AchievementRecorder ready(VirtualTableScenario scn, int lost) {
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // Placed in Light's own turn: at the end of Light's opponent's turn I Did It! would make Dark lose 2 Force.
        scn.SkipToLSTurn(Phase.ACTIVATE);
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("iDidIt"), scn.GetLSCard("podrace"));
        for (int i = 1; i <= lost; i++)
            scn.MoveCardsToTopOfLSLostPile(scn.GetLSFiller(20 + i));
        scn.SkipToPhase(Phase.CONTROL);
        return awards;
    }

    private static void placePodraceOutOfPlay(VirtualTableScenario scn) {
        scn.LSUseCardAction(scn.GetLSCard("iDidIt"), "Place Boonta Eve Podrace out of play");
        scn.LSChooseCard(scn.GetLSCard("podrace"));
        scn.PassAllResponsesUntil("Choose Control action");
        assertEquals(Zone.OUT_OF_PLAY, scn.GetLSCard("podrace").getZone());
    }

    @Test
    public void PlacingBoontaEvePodraceOutOfPlayToRetrieveFourEarnsItForLightOnly() {
        var scn = table();
        var awards = ready(scn, 6);

        placePodraceOutOfPlay(scn);

        // 4 of the 6 cards come back.
        assertEquals(2, scn.GetLSLostPileCount());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        assertEquals(1, awards.Count(scn.LS, ID));
    }

    @Test
    public void PlacingThePodraceOutOfPlayWithAnEmptyLostPileRetrievesNothingAndDoesNotEarnIt() {
        var scn = table();
        var awards = ready(scn, 0);

        placePodraceOutOfPlay(scn);

        assertEquals(0, scn.GetLSLostPileCount());
        awards.AssertNobodyEarned(ID);
    }
}
