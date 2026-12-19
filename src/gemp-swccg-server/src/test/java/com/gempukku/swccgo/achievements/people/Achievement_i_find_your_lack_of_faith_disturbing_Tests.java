package com.gempukku.swccgo.achievements.people;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import java.util.HashMap;
import org.junit.Test;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;

/**
 * I Find Your Lack Of Faith Disturbing (i-find-your-lack-of-faith-disturbing), People, 5 points, Generic.
 * Catalog wording: "Your Darth Vader, Dark Lord Of The Sith chokes an opponent's character."
 * <p>
 * Darth Vader, Dark Lord Of The Sith (7_175): "When in a battle, may target one opponent's character present. Draw
 * destiny. Target 'choked' (lost) if destiny &gt; ability." The target is a Rebel Trooper (ability 1). Only Dark has this
 * Vader, so only Dark can earn it.
 */
public class Achievement_i_find_your_lack_of_faith_disturbing_Tests {
    private static final String ID = "i-find-your-lack-of-faith-disturbing";

    @Test
    public void IFindYourLackOfFaithDisturbingCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("I Find Your Lack Of Faith Disturbing", row.name());
        assertEquals("Your Darth Vader, Dark Lord Of The Sith chokes an opponent's character.", row.description());
        assertEquals(5, row.points());
        assertEquals("Jedi & Sith", row.group());
        assertEquals("Generic", row.side());
    }

    private static VirtualTableScenario table() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper", "1_028");
                }},
                new HashMap<>() {{
                    put("vader", "7_175");
                }},
                10,
                10,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    /** Dark battles at its Marketplace and uses Vader's choke on the trooper with {@code destiny} on top. */
    private static void vaderChokes(VirtualTableScenario scn, int destiny) {
        var site = scn.GetDSStartingLocation();
        var trooper = scn.GetLSCard("trooper");
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), trooper);
        scn.SkipToPhase(Phase.BATTLE);
        scn.EnsureDSForcePile(5);
        scn.DSInitiateBattle(site);
        scn.DSExpectDecision("Choose weapons segment action");
        assertEquals(1, scn.GetAbility(trooper));
        scn.PrepareDSDestiny(destiny);

        scn.DSUseCardAction(scn.GetDSCard("vader"), "Choke");
        scn.DSChooseCard(trooper);
        // Light passes; destiny is drawn and compared with the trooper's ability.
        scn.PassAllResponses();
    }

    @Test
    public void VaderChokesTheTrooperAndEarnsItForDarkOnly() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // Destiny 2 > ability 1: choked.
        vaderChokes(scn, 2);
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("trooper"));

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void FailedChokeEarnsNothing() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // Destiny 1 is not > ability 1: the trooper survives.
        vaderChokes(scn, 1);
        assertEquals(Zone.AT_LOCATION, scn.GetLSCard("trooper").getZone());

        awards.AssertNobodyEarned(ID);
    }
}
