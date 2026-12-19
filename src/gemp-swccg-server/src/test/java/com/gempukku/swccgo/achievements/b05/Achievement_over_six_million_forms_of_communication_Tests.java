package com.gempukku.swccgo.achievements.b05;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Over Six Million Forms Of Communication (over-six-million-forms-of-communication), People, 3 points, Generic.
 * Catalog wording: "You have 2 or more characters of each of 3 different groups on table (a group is a species, such as Jawas or Rodians, or a profession, such as spies, gamblers, tax collectors or moisture farmers; each character counts for one group only)."
 * <p>
 * The first characters wait at Dark's Tatooine: Marketplace; the last one is deployed there from hand, which is when the board is checked. Corellian (2_6) is a Corellian and a smuggler, Ralltiir Freighter Captain a smuggler with no species, Rebel Trooper an Alderaanian, Stormtrooper has no species. Makurth is a species of its own (its keyword, bodyguard, is not a profession group).
 */
public class Achievement_over_six_million_forms_of_communication_Tests {
    private static final String ID = "over-six-million-forms-of-communication";

    private static VirtualTableScenario table() {
        return B05Table.open(
                new HashMap<>() {{
                    put("jawa1", "1_12"); // Jawa
                    put("jawa2", "1_12"); // Jawa
                    put("corellian1", "2_6"); // Corellian: Corellian and smuggler
                    put("corellian2", "2_6"); // Corellian: Corellian and smuggler
                    put("captain1", "7_38"); // Ralltiir Freighter Captain: smuggler
                    put("captain2", "7_38"); // Ralltiir Freighter Captain: smuggler
                    put("rebel", "1_28"); // Rebel Trooper (Alderaanian)
                }},
                new HashMap<>() {{
                    put("jawa1", "1_182"); // Jawa
                    put("jawa2", "1_182"); // Jawa
                    put("tusken1", "1_196"); // Tusken Raider
                    put("tusken2", "1_196"); // Tusken Raider
                    put("rodian1", "2_104"); // Rodian
                    put("rodian2", "2_104"); // Rodian
                    put("trooper", "1_194"); // Stormtrooper
                    put("makurth1", "7_189"); // Makurth (Special Edition): Makurth species, bodyguard (not a profession group)
                    put("makurth2", "7_189"); // Makurth
                }});
    }

    @Test
    public void OverSixMillionFormsOfCommunicationCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Over Six Million Forms Of Communication", row.name());
        assertEquals("You have 2 or more characters of each of 3 different groups on table (a group is a species, such as Jawas or Rodians, or a profession, such as spies, gamblers, tax collectors or moisture farmers; each character counts for one group only).", row.description());
        assertEquals(3, row.points());
        assertEquals("Species", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void SecondFreighterCaptainMakesJawasCorelliansAndSmugglersForLightOnly() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("jawa1"), scn.GetLSCard("jawa2"), scn.GetLSCard("corellian1"), scn.GetLSCard("corellian2"), scn.GetLSCard("captain1"));
        awards.AssertNobodyEarned(ID);

        // Jawas (2), Corellians (2) and smugglers (the 2 captains): 3 groups of 2.
        B05Table.lightDeploys(scn, scn.GetLSCard("captain2"), marketplace, 6);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        assertEquals(1, awards.Count(scn.LS, ID));
    }

    @Test
    public void SecondRodianMakesJawasTuskensAndRodiansForDarkOnly() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("jawa1"), scn.GetDSCard("jawa2"), scn.GetDSCard("tusken1"), scn.GetDSCard("tusken2"), scn.GetDSCard("rodian1"));
        awards.AssertNobodyEarned(ID);

        // Jawas (2), Tusken Raiders (2) and Rodians (2): 3 groups of 2.
        B05Table.darkDeploys(scn, scn.GetDSCard("rodian2"), marketplace, 6);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
        assertEquals(1, awards.Count(scn.DS, ID));
    }

    @Test
    public void CorelliansCountForOneGroupOnlySoTwoGroupsDoNotEarnIt() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("jawa1"), scn.GetLSCard("jawa2"), scn.GetLSCard("corellian1"), scn.GetLSCard("corellian2"), scn.GetLSCard("captain1"));
        awards.AssertNobodyEarned(ID);

        // Six characters: 2 Jawas, 2 Corellians, 1 captain and a Rebel Trooper. The 2 Corellians are also smugglers (3 smugglers with the captain), but each character counts once: Corellians or smugglers, not both. 2 groups.
        B05Table.lightDeploys(scn, scn.GetLSCard("rebel"), marketplace, 6);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void TwoGroupsAndAStormtrooperDoNotEarnIt() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("jawa1"), scn.GetDSCard("jawa2"), scn.GetDSCard("tusken1"), scn.GetDSCard("tusken2"), scn.GetDSCard("rodian1"));
        awards.AssertNobodyEarned(ID);

        // Jawas (2), Tusken Raiders (2), 1 Rodian and a Stormtrooper (no species): 2 groups.
        B05Table.darkDeploys(scn, scn.GetDSCard("trooper"), marketplace, 6);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void SecondMakurthMakesJawasTuskensAndMakurthsForDarkOnly() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("jawa1"), scn.GetDSCard("jawa2"), scn.GetDSCard("tusken1"), scn.GetDSCard("tusken2"), scn.GetDSCard("makurth1"));
        awards.AssertNobodyEarned(ID);

        // Jawas (2), Tusken Raiders (2) and Makurths (2): 3 groups of 2.
        B05Table.darkDeploys(scn, scn.GetDSCard("makurth2"), marketplace, 6);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
        assertEquals(1, awards.Count(scn.DS, ID));
    }

    @Test
    public void OneMakurthAndAStormtrooperDoNotMakeAThirdGroup() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("jawa1"), scn.GetDSCard("jawa2"), scn.GetDSCard("tusken1"), scn.GetDSCard("tusken2"), scn.GetDSCard("makurth1"));

        // Jawas (2), Tusken Raiders (2), 1 Makurth and a Stormtrooper (no species): 2 groups.
        B05Table.darkDeploys(scn, scn.GetDSCard("trooper"), marketplace, 6);

        awards.AssertNobodyEarned(ID);
    }
}
