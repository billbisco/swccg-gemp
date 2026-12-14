package com.gempukku.swccgo.achievements.force;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.achievements.FormatLadder;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Your Powers Are Weak, Old Man (your-powers-are-weak-old-man), Force group, 1 point.
 * Catalog wording: "You complete a Force drain of 3 or more."
 * <p>
 * The drain is a real Force drain action at a real site. The site's Light Side Force icons set the amount,
 * so each test names the site and its icons.
 */
public class Achievement_your_powers_are_weak_old_man_Tests {
    private static final String ID = "your-powers-are-weak-old-man";
    private static final String MIRROR = "curse-my-metal-body";
    private static final String NEXT_STEP = "dont-underestimate-the-force";

    /**
     * Coruscant: Jedi Council Chamber has 3 Light Side icons and no drain text.
     * Lars' Moisture Farm has 2 Light Side icons and no drain text.
     * Obi-Wan's Hut has 2 Light Side icons, and its Dark Side text adds 1 to a Dark drain there.
     * Darth Vader (Dark) drains.
     */
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("chamber", "12_076");
                    put("farm", "1_132");
                    put("hut", "1_134");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                }},
                20,
                20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                FormatLadder.CLOUD_CITY
        );
    }

    @Test
    public void YourPowersAreWeakOldManCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Your Powers Are Weak, Old Man", row.name());
        assertEquals("You complete a Force drain of 3 or more.", row.description());
        assertEquals(1, row.points());
        assertEquals("Force", row.group());
    }

    @Test
    public void DrainOfThreeEarnsItForTheDrainerAndTheMirrorForTheOpponent() {
        var scn = GetScenario();
        var chamber = scn.GetLSCard("chamber");

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLocation(chamber, scn.GetDSCard("vader"));

        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(chamber);
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(3, scn.GetLSLostPileCount());

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
        awards.AssertEarned(scn.LS, MIRROR);
        awards.AssertNotEarned(scn.DS, MIRROR);
        awards.AssertNobodyEarned(NEXT_STEP);
    }

    @Test
    public void DrainOfTwoEarnsNothing() {
        var scn = GetScenario();
        var hut = scn.GetLSCard("farm");

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(hut);
        scn.MoveCardsToLocation(hut, scn.GetDSCard("vader"));

        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(hut);
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(2, scn.GetLSLostPileCount());

        awards.AssertNobodyEarned(ID);
        awards.AssertNobodyEarned(MIRROR);
    }

    /** Two icons plus the site's own "Force drain +1 here" is a drain of 3: the total after modifiers counts. */
    @Test
    public void DrainRaisedToThreeByGameTextEarnsIt() {
        var scn = GetScenario();
        var hut = scn.GetLSCard("hut");

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(hut);
        scn.MoveCardsToLocation(hut, scn.GetDSCard("vader"));

        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(hut);
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(3, scn.GetLSLostPileCount());

        awards.AssertEarned(scn.DS, ID);
        awards.AssertEarned(scn.LS, MIRROR);
    }
}
