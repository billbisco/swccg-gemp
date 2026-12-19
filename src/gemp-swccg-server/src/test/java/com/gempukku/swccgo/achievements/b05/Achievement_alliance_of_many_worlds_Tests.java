package com.gempukku.swccgo.achievements.b05;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Alliance Of Many Worlds (alliance-of-many-worlds), People, 3 points, Generic.
 * Catalog wording: "You win a battle in which your characters come from 4 or more different groups (species or
 * professions; each character counts for one group only)."
 * <p>
 * Battles at Dark's Tatooine: Marketplace with no battle destiny, so power alone decides.
 */
public class Achievement_alliance_of_many_worlds_Tests {
    private static final String ID = "alliance-of-many-worlds";

    private static VirtualTableScenario table() {
        return B05Table.open(
                new HashMap<>() {{
                    put("jawa1", "1_12");       // Jawa, power 1
                    put("jawa2", "1_12");       // Jawa, power 1
                    put("ithorian", "6_20");    // Ithorian, power 1
                    put("kitonak", "6_23");     // Kitonak, power 1 (+1 at a Tatooine site)
                    put("spy", "7_5");          // Bothan Spy, power 1
                    put("rebel", "1_28");       // Rebel Trooper, power 1
                }},
                new HashMap<>() {{
                    put("jawa", "1_182");       // Jawa, power 1
                    put("tusken", "1_196");     // Tusken Raider, power 1
                    put("rodian", "2_104");     // Rodian, power 2
                    put("guard", "6_105");      // Gamorrean Guard, power 4
                    put("guard2", "6_105");     // Gamorrean Guard, power 4
                    put("trooper", "1_194");    // Stormtrooper, power 1
                }});
    }

    @Test
    public void AllianceOfManyWorldsCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Alliance Of Many Worlds", row.name());
        assertEquals("You win a battle in which your characters come from 4 or more different groups (species or professions; each character counts for one group only).", row.description());
        assertEquals(3, row.points());
        assertEquals("Species", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void JawaIthorianKitonakAndBothanWinningEarnItForLightOnly() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("jawa1"), scn.GetLSCard("ithorian"), scn.GetLSCard("kitonak"),
                scn.GetLSCard("spy"), scn.GetDSCard("trooper"));
        // 1 + 1 + 2 + 1 = 5 against 1: Dark owes 4.
        B05Table.lightBattlesAndWins(scn, marketplace, 4);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        assertEquals(1, awards.Count(scn.LS, ID));
    }

    @Test
    public void JawaTuskenRodianAndGamorreanWinningEarnItForDarkOnly() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("jawa"), scn.GetDSCard("tusken"), scn.GetDSCard("rodian"),
                scn.GetDSCard("guard"), scn.GetLSCard("rebel"));
        // 1 + 1 + 2 + 4 = 8 against 1: Light owes 7.
        B05Table.darkBattlesAndWins(scn, marketplace, 7);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void TwoJawasIthorianAndKitonakWinningAreOnlyThreeGroups() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("jawa1"), scn.GetLSCard("jawa2"), scn.GetLSCard("ithorian"),
                scn.GetLSCard("kitonak"), scn.GetDSCard("trooper"));
        // 4 characters, 3 groups (Jawas, Ithorian, Kitonak). 1 + 1 + 1 + 2 = 5 against 1: Dark owes 4.
        B05Table.lightBattlesAndWins(scn, marketplace, 4);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void FourGroupsLosingTheBattleDoNotEarnIt() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("jawa1"), scn.GetLSCard("ithorian"), scn.GetLSCard("kitonak"),
                scn.GetLSCard("spy"), scn.GetDSCard("guard"), scn.GetDSCard("guard2"));
        // Light's 4 groups: 1 + 1 + 2 + 1 = 5 against 2 Gamorrean Guards, 4 + 4 = 8: Dark wins, Light owes 3.
        B05Table.darkBattlesAndWins(scn, marketplace, 3);

        awards.AssertNobodyEarned(ID);
    }
}
