package com.gempukku.swccgo.achievements.b05;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Scum And Villainy (scum-and-villainy), People, 5 points, Generic.
 * Catalog wording: "You have 2 or more characters of each of 5 different groups on table (a group is a species, such as Jawas or Rodians, or a profession, such as spies, gamblers, tax collectors or moisture farmers; each character counts for one group only)."
 * <p>
 * Nine characters wait at Dark's Tatooine: Marketplace; the 10th is deployed there from hand, which is when the board is checked. Rebel Trooper is an Alderaanian, Stormtrooper has no species.
 */
public class Achievement_scum_and_villainy_Tests {
    private static final String ID = "scum-and-villainy";

    private static VirtualTableScenario table() {
        return B05Table.open(
                new HashMap<>() {{
                    put("jawa1", "1_12"); // Jawa
                    put("jawa2", "1_12"); // Jawa
                    put("ithorian1", "6_20"); // Ithorian
                    put("ithorian2", "6_20"); // Ithorian
                    put("kitonak1", "6_23"); // Kitonak
                    put("kitonak2", "6_23"); // Kitonak
                    put("spy1", "7_5"); // Bothan Spy
                    put("spy2", "7_5"); // Bothan Spy
                    put("snivvian1", "6_41"); // Snivvian
                    put("snivvian2", "6_41"); // Snivvian
                    put("rebel", "1_28"); // Rebel Trooper (Alderaanian)
                }},
                new HashMap<>() {{
                    put("jawa1", "1_182"); // Jawa
                    put("jawa2", "1_182"); // Jawa
                    put("tusken1", "1_196"); // Tusken Raider
                    put("tusken2", "1_196"); // Tusken Raider
                    put("rodian1", "2_104"); // Rodian
                    put("rodian2", "2_104"); // Rodian
                    put("guard1", "6_105"); // Gamorrean Guard
                    put("guard2", "6_105"); // Gamorrean Guard
                    put("whiphid1", "6_134"); // Whiphid
                    put("whiphid2", "6_134"); // Whiphid
                    put("trooper", "1_194"); // Stormtrooper
                }});
    }

    @Test
    public void ScumAndVillainyCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Scum And Villainy", row.name());
        assertEquals("You have 2 or more characters of each of 5 different groups on table (a group is a species, such as Jawas or Rodians, or a profession, such as spies, gamblers, tax collectors or moisture farmers; each character counts for one group only).", row.description());
        assertEquals(5, row.points());
        assertEquals("Species", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void SecondSnivvianMakesFiveGroupsForLightOnly() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("jawa1"), scn.GetLSCard("jawa2"), scn.GetLSCard("ithorian1"), scn.GetLSCard("ithorian2"), scn.GetLSCard("kitonak1"), scn.GetLSCard("kitonak2"), scn.GetLSCard("spy1"), scn.GetLSCard("spy2"), scn.GetLSCard("snivvian1"));
        awards.AssertNobodyEarned(ID);

        // Jawas, Ithorians, Kitonaks, Bothans and Snivvians: 5 groups of 2.
        B05Table.lightDeploys(scn, scn.GetLSCard("snivvian2"), marketplace, 6);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        assertEquals(1, awards.Count(scn.LS, ID));
    }

    @Test
    public void SecondWhiphidMakesFiveGroupsForDarkOnly() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("jawa1"), scn.GetDSCard("jawa2"), scn.GetDSCard("tusken1"), scn.GetDSCard("tusken2"), scn.GetDSCard("rodian1"), scn.GetDSCard("rodian2"), scn.GetDSCard("guard1"), scn.GetDSCard("guard2"), scn.GetDSCard("whiphid1"));
        awards.AssertNobodyEarned(ID);

        // Jawas, Tusken Raiders, Rodians, Gamorreans and Whiphids: 5 groups of 2.
        B05Table.darkDeploys(scn, scn.GetDSCard("whiphid2"), marketplace, 6);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
        assertEquals(1, awards.Count(scn.DS, ID));
    }

    @Test
    public void FourGroupsAndARebelTrooperDoNotEarnIt() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("jawa1"), scn.GetLSCard("jawa2"), scn.GetLSCard("ithorian1"), scn.GetLSCard("ithorian2"), scn.GetLSCard("kitonak1"), scn.GetLSCard("kitonak2"), scn.GetLSCard("spy1"), scn.GetLSCard("spy2"), scn.GetLSCard("snivvian1"));
        awards.AssertNobodyEarned(ID);

        // Jawas, Ithorians, Kitonaks and Bothans (4 groups of 2), 1 Snivvian and 1 Rebel Trooper: 4 groups.
        B05Table.lightDeploys(scn, scn.GetLSCard("rebel"), marketplace, 6);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void FourGroupsAndAStormtrooperDoNotEarnIt() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("jawa1"), scn.GetDSCard("jawa2"), scn.GetDSCard("tusken1"), scn.GetDSCard("tusken2"), scn.GetDSCard("rodian1"), scn.GetDSCard("rodian2"), scn.GetDSCard("guard1"), scn.GetDSCard("guard2"), scn.GetDSCard("whiphid1"));
        awards.AssertNobodyEarned(ID);

        // Jawas, Tusken Raiders, Rodians and Gamorreans (4 groups of 2), 1 Whiphid and a Stormtrooper: 4 groups.
        B05Table.darkDeploys(scn, scn.GetDSCard("trooper"), marketplace, 6);

        awards.AssertNobodyEarned(ID);
    }
}
