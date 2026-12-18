package com.gempukku.swccgo.achievements.b23;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Chewing On The Power Cables (chewing-on-the-power-cables), Ships and places, 3 points, Generic.
 * Catalog wording: "Your Mynock attaches to an opponent's starfighter."
 * <p>
 * Mynock (Dark 4_110, Light 4_4): "Parasite: Starfighter. Host's power and hyperspeed are cumulatively -2". A Mynock at
 * the Big One attacks a starfighter there and attaches to it. See {@link CreatureTable}.
 */
public class Achievement_chewing_on_the_power_cables_Tests {
    private static final String ID = "chewing-on-the-power-cables";

    @Test
    public void ChewingOnThePowerCablesCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Chewing On The Power Cables", row.name());
        assertEquals("Your Mynock attaches to an opponent's starfighter.", row.description());
        assertEquals(3, row.points());
        assertEquals("Ships and places", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void DarkMynockAttachesToTheXwingAndEarnsItForDarkOnly() {
        var scn = CreatureTable.table();
        var mynock = scn.GetDSCard("mynock");
        var xwing = scn.GetLSCard("xwing");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        // Starships reach the asteroid sector after the control phase (no asteroid destiny), then battle.
        scn.SkipToPhase(Phase.DEPLOY);
        CreatureTable.bigOne(scn, mynock, xwing);
        scn.BoardAsPilot(xwing, scn.GetLSCard("pilot"));
        scn.SkipToPhase(Phase.BATTLE);

        scn.DSUseCardAction(mynock, "Initiate attack");
        scn.PassAllResponses();
        scn.PassWeaponsSegmentActions();
        scn.PassAllResponsesUntil("Choose Battle action");
        assertEquals(xwing, mynock.getAttachedTo());

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
        assertEquals(1, awards.Count(scn.DS, ID));
    }

    @Test
    public void LightMynockAttachesToTheTieAndEarnsItForLightOnly() {
        var scn = CreatureTable.table();
        var mynock = scn.GetLSCard("mynock");
        var tie = scn.GetDSCard("tie");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.SkipToLSTurn(Phase.DEPLOY);
        CreatureTable.bigOne(scn, mynock, tie);
        scn.BoardAsPilot(tie, scn.GetDSCard("tiepilot"));
        scn.SkipToPhase(Phase.BATTLE);

        scn.LSUseCardAction(mynock, "Initiate attack");
        scn.PassAllResponses();
        scn.PassWeaponsSegmentActions();
        scn.PassAllResponsesUntil("Choose Battle action");
        assertEquals(tie, mynock.getAttachedTo());

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void MynockOnItsOwnersStarfighterEarnsNothing() {
        var scn = CreatureTable.table();
        var mynock = scn.GetDSCard("mynock");
        var tie = scn.GetDSCard("tie");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.SkipToPhase(Phase.DEPLOY);
        CreatureTable.bigOne(scn, mynock, tie);
        scn.BoardAsPilot(tie, scn.GetDSCard("tiepilot"));
        scn.SkipToPhase(Phase.BATTLE);

        // Dark's Mynock goes for Dark's own TIE Fighter.
        scn.DSUseCardAction(mynock, "Initiate attack");
        scn.PassAllResponses();
        scn.PassWeaponsSegmentActions();
        scn.PassAllResponsesUntil("Choose Battle action");
        assertEquals(tie, mynock.getAttachedTo());

        awards.AssertNobodyEarned(ID);
    }
}
