package com.gempukku.swccgo.achievements.b34;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Somehow Palpatine Returned (somehow-palpatine-returned), Characters group, 3 points, Generic.
 * Catalog wording: "Your unique character, starship or vehicle leaves play and is deployed again in a later turn."
 * <p>
 * Light: Leesub Sirln (unique) is deployed to the Chasm Walkway, lost to attrition in Vader's battle in Dark's turn,
 * and a second Leesub Sirln is deployed in Light's next turn. Dark: Commander Praji (unique) is deployed to the
 * Marketplace, lost to attrition in Luke's battle in Light's turn, and a second Praji is deployed in Dark's next
 * turn. Near misses: a non-unique Rebel Trooper lost and deployed again; a different unique character (Han Solo)
 * deployed after Leesub was lost; Leesub lost and not deployed again (checked inside the first test). See {@link B34Table}.
 */
public class Achievement_somehow_palpatine_returned_Tests {
    private static final String ID = "somehow-palpatine-returned";

    @Test
    public void SomehowPalpatineReturnedCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Somehow Palpatine Returned", row.name());
        assertEquals("Your unique character, starship or vehicle leaves play and is deployed again in a later turn.", row.description());
        assertEquals(3, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void LeesubLostThenDeployedAgainInALaterTurnEarnsItForLightOnly() {
        var scn = B34Table.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        var leesub = scn.GetLSCard("leesub");
        B34Table.lightDeploysToChasmWalkwayNextTurn(scn, leesub);

        // Dark's next turn: Leesub is lost to attrition. Nothing yet.
        B34Table.vaderBattlesAtChasmWalkway(scn, leesub);
        awards.AssertNobodyEarned(ID);

        // Light's next turn: the second Leesub Sirln is deployed.
        B34Table.lightDeploysToChasmWalkwayNextTurn(scn, scn.GetLSCard("leesub2"));

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        assertEquals(1, awards.Count(scn.LS, ID));
    }

    @Test
    public void PrajiLostThenDeployedAgainInALaterTurnEarnsItForDarkOnly() {
        var scn = B34Table.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        var praji = scn.GetDSCard("praji");
        B34Table.darkDeploysToMarketplaceNextTurn(scn, praji);

        // Light's turn: Praji is lost to attrition. Nothing yet.
        B34Table.lukeBattlesAtMarketplace(scn, praji);
        awards.AssertNobodyEarned(ID);

        // Dark's next turn: the second Commander Praji is deployed.
        B34Table.darkDeploysToMarketplaceNextTurn(scn, scn.GetDSCard("praji2"));

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void NonUniqueRebelTrooperLostThenDeployedAgainDoesNotEarnIt() {
        var scn = B34Table.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        var rebel = scn.GetLSCard("rebel");
        B34Table.lightDeploysToChasmWalkwayNextTurn(scn, rebel);
        B34Table.vaderBattlesAtChasmWalkway(scn, rebel);

        B34Table.lightDeploysToChasmWalkwayNextTurn(scn, scn.GetLSCard("rebel2"));

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void DifferentUniqueCharacterDeployedAfterLeesubWasLostDoesNotEarnIt() {
        var scn = B34Table.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        var leesub = scn.GetLSCard("leesub");
        B34Table.lightDeploysToChasmWalkwayNextTurn(scn, leesub);
        B34Table.vaderBattlesAtChasmWalkway(scn, leesub);

        B34Table.lightDeploysToChasmWalkwayNextTurn(scn, scn.GetLSCard("han"));

        awards.AssertNobodyEarned(ID);
    }
}
