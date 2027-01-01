package com.gempukku.swccgo.achievements.b24;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.GameUtils;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * You Hear Me, Baby? Hold Together! (you-hear-me-baby-hold-together), Ships and places, 3 points, Light Side.
 * Catalog wording: "Your card cancels an opponent's Lateral Damage, or it is lost because your starship is immune to
 * it."
 * <p>
 * Lateral Damage (1_222, Dark Utinni Effect): "Deploy on any system. Target an opponent's starship. Target's power and
 * forfeit = 0. When target reaches Utinni Effect, target draws one destiny. Utinni Effect canceled if destiny &gt; 2."
 * Dark deploys it on Kessel (1_288) targeting the Millennium Falcon (1_143) at Tatooine (1_289), or on Tatooine itself.
 * Light's answers: Han's Toolkit (4_10, on the Falcon piloted by Han Solo, 1_11: "While aboard a vehicle or starship, you may use 1 Force to cancel any
 * Interrupt or Effect of any kind which targets that vehicle or starship.") and Fire Extinguisher (2_25: "Deploy on
 * your astromech droid. ... Any starship it is aboard is immune to Lateral Damage") on R2-D2 (2_14) aboard.
 */
public class Achievement_you_hear_me_baby_hold_together_Tests {
    private static final String ID = "you-hear-me-baby-hold-together";

    @Test
    public void YouHearMeBabyHoldTogetherCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("You Hear Me, Baby? Hold Together!", row.name());
        assertEquals("Your card cancels an opponent's Lateral Damage, or it is lost because your starship is immune to it.", row.description());
        assertEquals(3, row.points());
        assertEquals("Capital Ships & Space", row.group());
        assertEquals("Light Side", row.side());
    }

    private static VirtualTableScenario table() {
        var scn = B24Table.open(
                new HashMap<>() {{
                    put("falcon", "1_143");
                    put("toolkit", "4_10");
                    put("han", "1_11");
                    put("r2", "2_14");
                    put("extinguisher", "2_25");
                }},
                new HashMap<>() {{
                    put("tatooine", "1_289");
                    put("kessel", "1_288");
                    put("lateral", "1_222");
                }});
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveLocationToTable(scn.GetDSCard("kessel"));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetLSCard("falcon"));
        return scn;
    }

    /** Dark's first deploy phase: Lateral Damage deploys on {@code system}, targeting the Millennium Falcon. */
    private static void darkDeploysLateralDamage(VirtualTableScenario scn, String system) {
        var lateral = scn.GetDSCard("lateral");
        scn.MoveCardsToDSHand(lateral);
        scn.DSActivateForceCheat(2);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPlayCard(lateral);
        scn.DSChooseCard(scn.GetDSCard(system));
        scn.DSChooseCard(scn.GetLSCard("falcon"));
        scn.PassAllResponses();
    }

    private static void assertLateralDamageLeft(VirtualTableScenario scn) {
        assertEquals(Zone.LOST_PILE, GameUtils.getZoneFromZoneTop(scn.GetDSCard("lateral").getZone()));
    }

    @Test
    public void HansToolkitCancelingLateralDamageEarnsItForLightOnly() {
        var scn = table();
        scn.AttachCardsTo(scn.GetLSCard("falcon"), scn.GetLSCard("toolkit"));
        scn.BoardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard("han"));
        var awards = AchievementRecorder.attach(scn);
        darkDeploysLateralDamage(scn, "kessel");
        assertEquals(0, scn.GetPower(scn.GetLSCard("falcon")), scn.epsilon);

        // Light's turn: the toolkit uses 1 Force to cancel the Effect targeting the Falcon.
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSActivateForceCheat(1);
        scn.LSUseCardAction(scn.GetLSCard("toolkit"), "Cancel Effect of any kind");
        scn.LSExpectDecision("Target card to cancel");
        scn.LSChooseCard(scn.GetDSCard("lateral"));
        scn.PassAllResponses();

        assertLateralDamageLeft(scn);
        awards.AssertEarned(scn.LS, ID);
        assertEquals("Han's Toolkit", awards.Detail(scn.LS, ID));
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void HansToolkitCancelingLateralDamageAsItIsPlayedEarnsItForLightOnly() {
        var scn = table();
        scn.AttachCardsTo(scn.GetLSCard("falcon"), scn.GetLSCard("toolkit"));
        scn.BoardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard("han"));
        var awards = AchievementRecorder.attach(scn);
        var lateral = scn.GetDSCard("lateral");
        scn.MoveCardsToDSHand(lateral);
        scn.DSActivateForceCheat(2);
        scn.LSActivateForceCheat(1);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPlayCard(lateral);
        scn.DSChooseCard(scn.GetDSCard("kessel"));
        scn.DSChooseCard(scn.GetLSCard("falcon"));
        scn.LSExpectDecision("Deploying");

        // Light answers the deployment: the toolkit uses 1 Force to cancel the Effect targeting the Falcon.
        scn.LSUseCardAction(scn.GetLSCard("toolkit"), "Cancel");
        scn.PassAllResponses();

        assertLateralDamageLeft(scn);
        awards.AssertEarned(scn.LS, ID);
        assertEquals("Han's Toolkit", awards.Detail(scn.LS, ID));
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void FireExtinguisherMakingTheFalconImmuneEarnsItForLightOnly() {
        var scn = table();
        var r2 = scn.GetLSCard("r2");
        scn.BoardAsPassenger(scn.GetLSCard("falcon"), r2);
        var awards = AchievementRecorder.attach(scn);
        darkDeploysLateralDamage(scn, "kessel");

        // Light deploys Fire Extinguisher on R2-D2 aboard: the Falcon becomes immune and the Utinni Effect is lost.
        var extinguisher = scn.GetLSCard("extinguisher");
        scn.MoveCardsToLSHand(extinguisher);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSActivateForceCheat(3);
        scn.LSDeployCard(extinguisher);
        scn.LSChooseCard(r2);
        scn.PassAllResponses();

        assertTrue(scn.IsAttachedTo(r2, extinguisher));
        assertLateralDamageLeft(scn);
        awards.AssertEarned(scn.LS, ID);
        assertEquals("Millennium Falcon", awards.Detail(scn.LS, ID));
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void LateralDamageCanceledByItsOwnDestinyEarnsNothing() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);

        // Deployed at Tatooine, where the Falcon is: the target reaches it at once and draws destiny 3 (> 2).
        scn.PrepareLSDestiny(3);
        darkDeploysLateralDamage(scn, "tatooine");

        assertLateralDamageLeft(scn);
        awards.AssertNobodyEarned(ID);
    }
}
