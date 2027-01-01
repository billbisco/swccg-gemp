package com.gempukku.swccgo.achievements.b04;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * I Have The Death Sentence On Twelve Systems (i-have-the-death-sentence-on-twelve-systems), People, 3 points, Dark Side.
 * Catalog wording: "You win a battle in which your Ponda Baba and your Dr. Evazan both take part."
 * <p>
 * Ponda Baba battles a Rebel Trooper at Tatooine: Marketplace. Nobody draws battle destiny, so power alone decides.
 */
public class Achievement_i_have_the_death_sentence_on_twelve_systems_Tests {
    private static final String ID = "i-have-the-death-sentence-on-twelve-systems";

    private static VirtualTableScenario table() {
        return B04Table.open(
                new HashMap<>() {{
                    put("rebel", "1_028");     // Rebel Trooper (Premiere), power 1
                }},
                new HashMap<>() {{
                    put("ponda", "1_190");     // Ponda Baba (Premiere), power 2, +3 battling at same site as Dr. Evazan
                    put("evazan", "1_172");     // Dr. Evazan (Premiere), power 1
                    put("aqualish", "6_094");     // Aqualish (Jabba's Palace), power 2: not Dr. Evazan
                }});
    }

    @Test
    public void IHaveTheDeathSentenceOnTwelveSystemsCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("I Have The Death Sentence On Twelve Systems", row.name());
        assertEquals("You win a battle in which your Ponda Baba and your Dr. Evazan both take part.", row.description());
        assertEquals(3, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void PondaBabaAndDrEvazanWinningEarnItForDarkOnly() {
        var scn = table();
        var site = B04Table.marketplace(scn);
        B04Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("ponda"), scn.GetDSCard("evazan"), scn.GetLSCard("rebel"));

        // Ponda Baba 2 + 3 (battling with Dr. Evazan) + Dr. Evazan 1 = 6 against 1: Light owes 5.
        B04Table.darkBattlesAndWins(scn, site, 5);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void PondaBabaAndAnAqualishWinningDoNotEarnIt() {
        var scn = table();
        var site = B04Table.marketplace(scn);
        B04Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("ponda"), scn.GetDSCard("aqualish"), scn.GetLSCard("rebel"));

        // Ponda Baba 2 + Aqualish 2 = 4 against 1, without Dr. Evazan: Light owes 3.
        B04Table.darkBattlesAndWins(scn, site, 3);

        awards.AssertNobodyEarned(ID);
    }
}
