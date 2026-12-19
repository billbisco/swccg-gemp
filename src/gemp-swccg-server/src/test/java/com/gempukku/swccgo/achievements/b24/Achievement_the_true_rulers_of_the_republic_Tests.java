package com.gempukku.swccgo.achievements.b24;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * The True Rulers Of The Republic (the-true-rulers-of-the-republic), Plays, 3 points, Generic.
 * Catalog wording: "You have 5 or more senators at Galactic Senate at once."
 * <p>
 * Played with real cards in {@link SenateTable}: senators already at Galactic Senate, and one more deployed there
 * from hand.
 */
public class Achievement_the_true_rulers_of_the_republic_Tests {
    private static final String ID = "the-true-rulers-of-the-republic";

    @Test
    public void TheTrueRulersOfTheRepublicCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("The True Rulers Of The Republic", row.name());
        assertEquals("You have 5 or more senators at Galactic Senate at once.", row.description());
        assertEquals(3, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void LightDeployingItsFifthSenatorThereEarnsItForLightOnly() {
        var scn = SenateTable.table();
        var awards = AchievementRecorder.attach(scn);
        for (int i = 0; i < 4; i++)
            scn.MoveCardsToLocation(SenateTable.senate(scn), scn.GetLSCard(SenateTable.LIGHT_SENATORS[i]));

        SenateTable.lightDeploysToTheSenate(scn, scn.GetLSCard("palpatine"));

        awards.AssertEarned(scn.LS, ID);
        assertEquals("5", awards.Detail(scn.LS, ID));
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void DarkDeployingItsFifthSenatorThereEarnsItForDarkOnly() {
        var scn = SenateTable.table();
        var awards = AchievementRecorder.attach(scn);
        for (int i = 0; i < 4; i++)
            scn.MoveCardsToLocation(SenateTable.senate(scn), scn.GetDSCard(SenateTable.DARK_SENATORS[i]));

        SenateTable.darkDeploysToTheSenate(scn, scn.GetDSCard("ornFreeTaa"));

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void AFourthSenatorEarnsNothing() {
        var scn = SenateTable.table();
        var awards = AchievementRecorder.attach(scn);
        for (int i = 0; i < 3; i++)
            scn.MoveCardsToLocation(SenateTable.senate(scn), scn.GetDSCard(SenateTable.DARK_SENATORS[i]));
        // Light's senators at the Senate do not add to Dark's count.
        for (int i = 0; i < 4; i++)
            scn.MoveCardsToLocation(SenateTable.senate(scn), scn.GetLSCard(SenateTable.LIGHT_SENATORS[i]));

        SenateTable.darkDeploysToTheSenate(scn, scn.GetDSCard("ornFreeTaa"));

        awards.AssertNobodyEarned(ID);
    }
}
