package com.gempukku.swccgo.achievements.b29;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Fast On The Draw (fast-on-the-draw), Plays, 3 points, Generic.
 * Catalog wording: "Your Quick Draw or Quick Reflexes deploys a blaster from your Lost Pile, or your Quick Reflexes takes Hidden Weapons into hand from your Lost Pile."
 * Light: Quick Draw (4_32) deploys a Blaster (1_152) from Light's Lost Pile on Luke Skywalker (1_19).
 * Dark: Quick Reflexes (6_146) takes Hidden Weapons (6_154) into hand, or deploys a Blaster Rifle (1_312) on Boba Fett
 * (5_91), from Dark's Lost Pile; Quick Reflexes & All Wrapped Up (15_200) takes Hidden Weapons into hand.
 * Near miss: the Blaster deploys on Luke from hand instead.
 */
public class Achievement_fast_on_the_draw_Tests {
    private static final String ID = "fast-on-the-draw";

    private static VirtualTableScenario light() {
        var scn = B29Harness.scenario(Map.of("luke", "1_19", "quickDraw", "4_32", "blaster", "1_152"), Map.of());
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        return scn;
    }

    private static VirtualTableScenario dark(String effect) {
        var scn = B29Harness.scenario(Map.of(),
                Map.of("boba", "5_91", "quickReflexes", effect, "rifle", "1_312", "hiddenWeapons", "6_154"));
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("boba"));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("quickReflexes"));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("rifle"), scn.GetDSCard("hiddenWeapons"));
        return scn;
    }

    @Test
    public void QuickDrawDeployingABlasterFromTheLostPileEarnsItForLightOnly() {
        var scn = light();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("quickDraw"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("blaster"));
        var awards = AchievementRecorder.attach(scn);

        scn.SkipToLSTurn(Phase.DRAW);
        scn.LSActivateForceCheat(2);
        // Quick Draw: use 2 Force, take the Blaster from the Lost Pile and deploy it for free on Luke.
        scn.LSUseCardAction(scn.GetLSCard("quickDraw"), "Deploy blaster");
        scn.PassAllResponses();
        scn.LSChooseCard(scn.GetLSCard("blaster"));
        scn.PassAllResponses();

        assertEquals(scn.GetLSCard("luke"), scn.GetLSCard("blaster").getAttachedTo());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void QuickReflexesTakingHiddenWeaponsIntoHandEarnsItForDarkOnly() {
        var scn = dark("6_146");
        var awards = AchievementRecorder.attach(scn);

        scn.SkipToDSTurn(Phase.DRAW);
        scn.DSActivateForceCheat(2);
        // Quick Reflexes: use 2 Force, search the Lost Pile, take Hidden Weapons into hand.
        scn.DSUseCardAction(scn.GetDSCard("quickReflexes"), "Search");
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSCard("hiddenWeapons"));
        scn.PassAllResponses();

        assertEquals(Zone.HAND, scn.GetDSCard("hiddenWeapons").getZone());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void QuickReflexesDeployingABlasterRifleEarnsItForDarkOnly() {
        var scn = dark("6_146");
        var awards = AchievementRecorder.attach(scn);

        scn.SkipToDSTurn(Phase.DRAW);
        scn.DSActivateForceCheat(2);
        // Quick Reflexes: use 2 Force, search the Lost Pile, deploy the Blaster Rifle for free on Boba Fett.
        scn.DSUseCardAction(scn.GetDSCard("quickReflexes"), "Search");
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSCard("rifle"));
        scn.PassAllResponses();

        assertEquals(scn.GetDSCard("boba"), scn.GetDSCard("rifle").getAttachedTo());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void QuickReflexesAndAllWrappedUpTakingHiddenWeaponsEarnsIt() {
        var scn = dark("15_200");
        var awards = AchievementRecorder.attach(scn);

        scn.SkipToDSTurn(Phase.DRAW);
        scn.DSActivateForceCheat(2);
        scn.DSUseCardAction(scn.GetDSCard("quickReflexes"), "Take Hidden Weapons");
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSCard("hiddenWeapons"));
        scn.PassAllResponses();

        assertEquals(Zone.HAND, scn.GetDSCard("hiddenWeapons").getZone());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void DeployingTheBlasterFromHandEarnsNothing() {
        var scn = light();
        scn.MoveCardsToLSHand(scn.GetLSCard("blaster"));
        var awards = AchievementRecorder.attach(scn);

        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSActivateForceCheat(2);
        scn.LSDeployCard(scn.GetLSCard("blaster"));
        scn.LSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();

        assertEquals(scn.GetLSCard("luke"), scn.GetLSCard("blaster").getAttachedTo());
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void FastOnTheDrawCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Fast On The Draw", row.name());
        assertEquals("Your Quick Draw or Quick Reflexes deploys a blaster from your Lost Pile, or your Quick Reflexes takes Hidden Weapons into hand from your Lost Pile.", row.description());
        assertEquals(3, row.points());
        assertEquals("Weapons & Devices", row.group());
        assertEquals("Generic", row.side());
    }
}
