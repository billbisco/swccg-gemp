package com.gempukku.swccgo.achievements.b23;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * He's No Longer On Our Scopes (hes-no-longer-on-our-scopes), Ships and places, 3 points, Light Side.
 * Catalog wording: "Your starfighter attaches to an opponent's capital starship with Landing Claw."
 * <p>
 * Landing Claw (4_11, on one of your starfighters): "During any control phase, may target one opponent's capital
 * starship present. Starfighter attaches to target (automatically moves with target and is 'concealed')." Light's
 * X-wing (1_146) with a Rebel Pilot and a Landing Claw shares Tibrin with Dark's Imperial-Class Star Destroyer (1_302).
 * See {@link SpaceTable}.
 */
public class Achievement_hes_no_longer_on_our_scopes_Tests {
    private static final String ID = "hes-no-longer-on-our-scopes";

    @Test
    public void HesNoLongerOnOurScopesCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("He's No Longer On Our Scopes", row.name());
        assertEquals("Your starfighter attaches to an opponent's capital starship with Landing Claw.", row.description());
        assertEquals(3, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void XwingClawsOntoTheStarDestroyerAndEarnsItForLightOnly() {
        var scn = SpaceTable.table();
        var system = scn.GetLSStartingLocation();
        var xwing = scn.GetLSCard("xwing");
        var claw = scn.GetLSCard("claw");
        var isd = scn.GetDSCard("isd");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(system, xwing, isd);
        scn.BoardAsPilot(xwing, scn.GetLSCard("pilot"));
        scn.AttachCardsTo(xwing, claw);
        scn.SkipToLSTurn(Phase.CONTROL);

        scn.LSUseCardAction(claw, "Attach to opponent's starship");
        scn.LSChooseCard(isd);
        scn.PassAllResponses();
        assertEquals(isd, xwing.getAttachedTo());
        assertTrue(xwing.isConcealed());

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        assertEquals(1, awards.Count(scn.LS, ID));
    }

    @Test
    public void NoOpponentsCapitalStarshipMeansNoClawAndNothingEarned() {
        var scn = SpaceTable.table();
        var system = scn.GetLSStartingLocation();
        var xwing = scn.GetLSCard("xwing");
        var claw = scn.GetLSCard("claw");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // Light's own Corellian Corvette is the only capital starship present.
        scn.MoveCardsToLocation(system, xwing, scn.GetLSCard("corvette"));
        scn.BoardAsPilot(xwing, scn.GetLSCard("pilot"));
        scn.AttachCardsTo(xwing, claw);
        scn.SkipToLSTurn(Phase.CONTROL);

        assertFalse(scn.LSCardActionAvailable(claw, "Attach to opponent's starship"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(xwing.isConcealed());

        awards.AssertNobodyEarned(ID);
    }
}
