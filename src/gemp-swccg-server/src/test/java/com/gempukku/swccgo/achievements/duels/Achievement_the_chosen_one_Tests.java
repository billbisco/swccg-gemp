package com.gempukku.swccgo.achievements.duels;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * The Chosen One (the-chosen-one), Duels and Lightsaber Combat, 5 points.
 * Catalog wording: "Your Darth Maul's Demise places Maul out of play."
 * <p>
 * Lightsaber totals are destiny only. Light draws 4 then 3 (7) against Dark's 3 then 2 (5), so Maul loses by 2
 * and stays on table. Demise then draws the third Light destiny. Qui-Gon is not out of play, so nothing is added.
 */
public class Achievement_the_chosen_one_Tests {
    private static final String ID = "the-chosen-one";

    @Test
    public void TheChosenOneCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("The Chosen One", row.name());
        assertEquals("Your Darth Maul's Demise places Maul out of play.", row.description());
        assertEquals(5, row.points());
        assertEquals("Duels and Lightsaber Combat", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void DemisePlacingMaulOutOfPlayEarnsItForLightSideOnly() {
        var scn = LightsaberHarness.openTable();
        var maul = scn.GetDSCard("maul");
        var obi = scn.GetLSCard("obi");
        var demise = scn.GetLSCard("demise");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        var objective = LightsaberHarness.darkReady(scn, maul, obi);
        scn.MoveCardsToLSHand(demise);
        // Drawn first is the last card stacked. Light combat 4 then 3, then Demise draws 7 (greater than 6).
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSDestiny(7), scn.GetLSDestiny(3), scn.GetLSDestiny(4));
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSDestiny(2), scn.GetDSDestiny(3));

        LightsaberHarness.darkStarts(scn, objective, maul, obi);
        LightsaberHarness.passDrawsToResult(scn);
        scn.LSUseCardAction(demise, "Attempt to place Maul out of play");
        scn.PassAllResponsesUntil("Take any card into hand from Lost Pile?");
        scn.LSChooseNo();
        scn.PassAllResponsesUntil("Choose Force to lose");
        scn.DSPayForceLossFromForcePile();
        scn.DSPayForceLossFromForcePile();
        scn.PassAllResponsesUntil("Choose Move action or Pass");
        assertEquals(Zone.OUT_OF_PLAY, maul.getZone());

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void ADemiseDestinyOfSixDoesNotEarnIt() {
        var scn = LightsaberHarness.openTable();
        var maul = scn.GetDSCard("maul");
        var obi = scn.GetLSCard("obi");
        var demise = scn.GetLSCard("demise");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        var objective = LightsaberHarness.darkReady(scn, maul, obi);
        scn.MoveCardsToLSHand(demise);
        // Same combat (7 against 5). Demise draws 6, which is not greater than 6.
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSDestiny(6), scn.GetLSDestiny(3), scn.GetLSDestiny(4));
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSDestiny(2), scn.GetDSDestiny(3));

        LightsaberHarness.darkStarts(scn, objective, maul, obi);
        LightsaberHarness.passDrawsToResult(scn);
        scn.LSUseCardAction(demise, "Attempt to place Maul out of play");
        scn.PassAllResponsesUntil("Choose Force to lose");
        scn.DSPayForceLossFromForcePile();
        scn.DSPayForceLossFromForcePile();
        scn.PassAllResponsesUntil("Choose Move action or Pass");
        assertEquals(Zone.AT_LOCATION, maul.getZone());

        awards.AssertNobodyEarned(ID);
    }
}
