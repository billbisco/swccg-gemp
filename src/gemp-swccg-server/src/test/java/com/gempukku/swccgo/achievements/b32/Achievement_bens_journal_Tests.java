package com.gempukku.swccgo.achievements.b32;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/**
 * Ben's Journal (bens-journal), Battle, 3 points, Light Side.
 * Catalog wording: "Your Obi-Wan's Journal cancels a weapon destiny."
 * <p>
 * Obi-Wan's Journal (10_15): "Deploy on Luke or Obi-Wan. Your characters present here armed with a unique (•) lightsaber
 * Weapon card ... once per battle may cancel a weapon destiny just drawn." Luke Skywalker (1_19) carries it and Luke's
 * Lightsaber (9_90) at Light's Cloud City: Chasm Walkway. Dark battles there with a Stormtrooper (1_194) whose Blaster
 * Rifle (1_312: "Draw destiny. Target hit if destiny +1 &gt; defense value") fires at Luke.
 */
public class Achievement_bens_journal_Tests {
    private static final String ID = "bens-journal";

    @Test
    public void BensJournalCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Ben's Journal", row.name());
        assertEquals("Your Obi-Wan's Journal cancels a weapon destiny.", row.description());
        assertEquals(3, row.points());
        assertEquals("Weapons & Devices", row.group());
        assertEquals("Light Side", row.side());
    }

    /** The Stormtrooper fires its Blaster Rifle at Luke; the weapon destiny (7) has just been drawn. */
    private static VirtualTableScenario stormtrooperFiresAtLuke() {
        var scn = B32Table.open(Map.of("luke", "1_19", "saber", "9_90", "journal", "10_15"), Map.of("storm", "1_194", "rifle", "1_312"));
        scn.StartGame();
        var luke = scn.GetLSCard("luke");
        var storm = scn.GetDSCard("storm");
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), luke, storm);
        scn.AttachCardsTo(luke, scn.GetLSCard("saber"), scn.GetLSCard("journal"));
        scn.AttachCardsTo(storm, scn.GetDSCard("rifle"));

        scn.SkipToPhase(Phase.BATTLE);
        scn.DSActivateForceCheat(3);
        scn.DSInitiateBattle(scn.GetLSStartingLocation());
        scn.DSExpectDecision("weapons segment");
        scn.PrepareDSDestiny(7);
        scn.DSUseCardAction(scn.GetDSCard("rifle"), "Fire");
        scn.DSChooseCard(luke);
        scn.PassResponses("Use 2 Force");
        scn.PassResponses("Fire Blaster Rifle");
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
        scn.LSExpectDecision("for weapon destiny");
        return scn;
    }

    @Test
    public void TheJournalCancelingTheRifleDestinyEarnsItForLightOnly() {
        var scn = stormtrooperFiresAtLuke();
        var awards = AchievementRecorder.attach(scn);

        scn.LSUseCardAction(scn.GetLSCard("journal"), "Cancel weapon destiny");
        scn.LSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();

        assertFalse(scn.GetLSCard("luke").isHit());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void LettingTheRifleDestinyStandEarnsNothing() {
        var scn = stormtrooperFiresAtLuke();
        var awards = AchievementRecorder.attach(scn);

        scn.PassAllResponses();

        awards.AssertNobodyEarned(ID);
    }
}
