package com.gempukku.swccgo.achievements.b11;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * We've Found Them (weve-found-them), People, 3 points, Generic.
 * Catalog wording: "You find a missing character: your own (with a search party, Found Someone You Have or Nice Of
 * You Guys To Drop By), or an opponent's that you then capture (Hunting Party, Corporal Oberk)."
 * <p>
 * All at Hoth: North Ridge (4th Marker) (3_62), where a Rebel Trooper (1_28, ability 1) has gone missing.
 * Light: Found Someone You Have (4_51, needs a character of ability > 4: Obi-Wan Kenobi 1_21; 3 Force), or Nice Of You
 * Guys To Drop By (3_46, missing character at the same site as Light's piloted vehicle: a Snowspeeder 3_69 with its
 * permanent pilot) - detected by a report-only hook in Card3_046. Dark: Corporal Oberk (8_99, control phase: destiny
 * > the missing character's ability captures it) or Hunting Party (7_252, search party with Bossk 4_92: destiny + 1
 * per bounty hunter > 5 finds and captures it).
 */
public class Achievement_weve_found_them_Tests {
    private static final String ID = "weve-found-them";

    @Test
    public void WeveFoundThemCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("We've Found Them", row.name());
        assertEquals("You find a missing character: your own (with a search party, Found Someone You Have or Nice Of You Guys To Drop By), or an opponent's that you then capture (Hunting Party, Corporal Oberk).", row.description());
        assertEquals(3, row.points());
        assertEquals("Captives & Creatures", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void FoundSomeoneYouHaveEarnsItForLightOnly() {
        var scn = scenario();
        scn.StartGame();
        var ridge = scn.GetLSCard("ridge");
        var trooper = scn.GetLSCard("trooper");
        var found = scn.GetLSCard("found");
        scn.MoveLocationToTable(ridge);
        scn.MoveCardsToLocation(ridge, trooper, scn.GetLSCard("obiwan"));
        scn.MakeCardGoMissing(trooper);
        scn.MoveCardsToLSHand(found);
        var awards = AchievementRecorder.attach(scn);

        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSActivateForceCheat(3);
        scn.LSPlayCard(found, "Find missing character");
        scn.LSChooseCard(trooper);
        scn.PassAllResponses();

        assertFalse(trooper.isMissing());
        assertTrue(trooper.getZone().isInPlay());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void NiceOfYouGuysToDropByEarnsItForLight() {
        var scn = scenario();
        scn.StartGame();
        var ridge = scn.GetLSCard("ridge");
        var trooper = scn.GetLSCard("trooper");
        var nice = scn.GetLSCard("nice");
        scn.MoveLocationToTable(ridge);
        scn.MoveCardsToLocation(ridge, trooper, scn.GetLSCard("snowspeeder"));
        scn.MakeCardGoMissing(trooper);
        scn.MoveCardsToLSHand(nice);
        var awards = AchievementRecorder.attach(scn);

        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPlayCard(nice, "Send missing character to Used Pile");
        scn.LSChooseCard(trooper);
        scn.PassAllResponses();

        assertTrue(scn.GetLSUsedPile().contains(trooper));
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void CorporalOberkCapturingAMissingCharacterEarnsItForDarkOnly() {
        var scn = scenario();
        scn.StartGame();
        var ridge = scn.GetLSCard("ridge");
        var trooper = scn.GetLSCard("trooper");
        var oberk = scn.GetDSCard("oberk");
        scn.MoveLocationToTable(ridge);
        scn.MoveCardsToLocation(ridge, trooper, oberk);
        scn.MakeCardGoMissing(trooper);
        var awards = AchievementRecorder.attach(scn);

        scn.SkipToPhase(Phase.CONTROL);
        // Destiny 2 > the Rebel Trooper's ability 1: captured.
        scn.PrepareDSDestiny(2);
        scn.DSUseCardAction(oberk, "Capture missing character");
        scn.DSChooseCard(trooper);
        scn.PassAllResponses();
        assertTrue(scn.DSCaptureDecisionAvailable());
        scn.DSChooseSeizeCaptive();
        scn.PassAllResponses();

        assertTrue(trooper.isCaptive());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void HuntingPartyFindingAndCapturingEarnsItForDark() {
        var scn = scenario();
        scn.StartGame();
        var ridge = scn.GetLSCard("ridge");
        var trooper = scn.GetLSCard("trooper");
        var bossk = scn.GetDSCard("bossk");
        var hunting = scn.GetDSCard("hunting");
        scn.MoveLocationToTable(ridge);
        scn.MoveCardsToLocation(ridge, trooper, bossk);
        scn.MakeCardGoMissing(trooper);
        scn.MoveCardsToDSHand(hunting);
        var awards = AchievementRecorder.attach(scn);

        scn.SkipToPhase(Phase.CONTROL);
        // Search party destiny 5 + 1 for Bossk (a bounty hunter) = 6 > 5: found, then captured.
        scn.PrepareDSDestiny(5);
        scn.DSPlayCard(hunting);
        scn.DSChooseCard(ridge);
        scn.PassAllResponses();
        // Bossk, the only Dark character there, forms the search party; the found trooper is captured.
        assertTrue(scn.DSCaptureDecisionAvailable());
        scn.DSChooseSeizeCaptive();
        scn.PassAllResponses();

        assertTrue(trooper.isCaptive());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void CorporalOberkFailingToCaptureEarnsNothing() {
        var scn = scenario();
        scn.StartGame();
        var ridge = scn.GetLSCard("ridge");
        var trooper = scn.GetLSCard("trooper");
        var oberk = scn.GetDSCard("oberk");
        scn.MoveLocationToTable(ridge);
        scn.MoveCardsToLocation(ridge, trooper, oberk);
        scn.MakeCardGoMissing(trooper);
        var awards = AchievementRecorder.attach(scn);

        scn.SkipToPhase(Phase.CONTROL);
        // Destiny 1 is not more than the Rebel Trooper's ability 1: no capture, and nothing found.
        scn.PrepareDSDestiny(1);
        scn.DSUseCardAction(oberk, "Capture missing character");
        scn.DSChooseCard(trooper);
        scn.PassAllResponses();

        assertTrue(trooper.isMissing());
        assertFalse(trooper.isCaptive());
        awards.AssertNobodyEarned(ID);
    }

    private static VirtualTableScenario scenario() {
        return B11Table.open(
                new HashMap<>() {{
                    put("ridge", "3_62");
                    put("trooper", "1_28");
                    put("obiwan", "1_21");
                    put("snowspeeder", "3_69");
                    put("found", "4_51");
                    put("nice", "3_46");
                }},
                new HashMap<>() {{
                    put("oberk", "8_99");
                    put("bossk", "4_92");
                    put("hunting", "7_252");
                }});
    }
}
