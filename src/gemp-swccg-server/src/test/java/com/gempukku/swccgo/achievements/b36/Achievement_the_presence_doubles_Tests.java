package com.gempukku.swccgo.achievements.b36;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * The Presence Doubles (the-presence-doubles), Battle, 3 points, Generic.
 * Catalog wording: "You use Jedi Presence or Dark Jedi Presence to double the power of your other characters."
 * <p>
 * Light plays Jedi Presence (1_92) with Obi-Wan and a Rebel Trooper in battle against Vader.
 * Dark plays Dark Jedi Presence (1_240) with Vader and a Stormtrooper in battle against Luke.
 * Near miss: the same battle with no Presence Interrupt.
 */
public class Achievement_the_presence_doubles_Tests {
    private static final String ID = "the-presence-doubles";

    private static VirtualTableScenario table() {
        return B36Table.open(
                new HashMap<>() {{
                    put("presence", "1_92");
                    put("obiwan", "1_21");
                    put("trooper", "1_28");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("presence", "1_240");
                    put("vader", "1_168");
                    put("trooper", "1_194");
                }});
    }

    @Test
    public void ThePresenceDoublesCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("The Presence Doubles", row.name());
        assertEquals("You use Jedi Presence or Dark Jedi Presence to double the power of your other characters.", row.description());
        assertEquals(3, row.points());
        assertEquals("Battle", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void JediPresenceEarnsItForLightOnly() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetLSCard("obiwan"), scn.GetLSCard("trooper"), scn.GetDSCard("vader"));
        scn.MoveCardsToLSHand(scn.GetLSCard("presence"));
        scn.EnsureLSForcePile(3);
        scn.StartBattleAndSkipToWeaponsSegment(scn.LS, site);
        scn.LSPlayCard(scn.GetLSCard("presence"));
        scn.LSChooseCard(scn.GetLSCard("obiwan"));
        scn.PassAllResponses();
        assertEquals(2, scn.GetPower(scn.GetLSCard("trooper")));

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void DarkJediPresenceEarnsItForDarkOnly() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetDSCard("trooper"), scn.GetLSCard("luke"));
        scn.MoveCardsToDSHand(scn.GetDSCard("presence"));
        scn.EnsureDSForcePile(4);
        scn.StartBattleAndSkipToWeaponsSegment(scn.DS, site);
        scn.DSPlayCard(scn.GetDSCard("presence"));
        scn.DSChooseCard(scn.GetDSCard("vader"));
        scn.PassAllResponses();
        assertEquals(2, scn.GetPower(scn.GetDSCard("trooper")));

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void ABattleWithoutPresenceEarnsNothing() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetLSCard("obiwan"), scn.GetLSCard("trooper"), scn.GetDSCard("vader"));
        scn.StartBattleAndSkipToWeaponsSegment(scn.LS, site);

        awards.AssertNobodyEarned(ID);
    }
}
