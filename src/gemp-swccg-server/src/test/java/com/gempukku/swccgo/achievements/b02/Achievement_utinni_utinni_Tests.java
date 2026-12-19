package com.gempukku.swccgo.achievements.b02;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/**
 * Utinni! Utinni! (utinni-utinni), People, 3 points, Generic.
 * Catalog wording: "Your Utinni! cancels a Force drain while you have 3 or more Jawas on table."
 * <p>
 * Aved Luun (Light) and Herat (Dark): "If you have 3 or more Jawas on table, may play Utinni! to cancel a Force drain
 * at a Tatooine site or to cancel Control." The Jawas wait at Tatooine: Jawa Camp; the drain is at Tatooine:
 * Marketplace.
 */
public class Achievement_utinni_utinni_Tests {
    private static final String ID = "utinni-utinni";

    private static VirtualTableScenario table() {
        return B02Table.open(
                new HashMap<>() {{
                    put("camp", "1_131");       // Tatooine: Jawa Camp (Light)
                    put("aved", "6_005");       // Aved Luun
                    put("jawa1", "1_012");
                    put("jawa2", "1_012");
                    put("utinni", "1_118");
                    put("rebel", "1_028");
                }},
                new HashMap<>() {{
                    put("herat", "6_107");
                    put("jawa1", "1_182");
                    put("jawa2", "1_182");
                    put("utinni", "1_276");
                    put("pack", "1_219");       // Jawa Pack
                    put("trooper", "1_194");
                }});
    }

    @Test
    public void UtinniUtinniCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Utinni! Utinni!", row.name());
        assertEquals("Your Utinni! cancels a Force drain while you have 3 or more Jawas on table.", row.description());
        assertEquals(3, row.points());
        assertEquals("Species", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void AvedLuunsUtinniCancelingADrainEarnsItForLightOnly() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        var camp = scn.GetLSCard("camp");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(camp);
        // Aved Luun and 2 Jawas: 3 Jawas on table.
        scn.MoveCardsToLocation(camp, scn.GetLSCard("aved"), scn.GetLSCard("jawa1"), scn.GetLSCard("jawa2"));
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("trooper"));
        scn.MoveCardsToLSHand(scn.GetLSCard("utinni"));
        scn.DSActivateForceCheat(2);
        scn.SkipToPhase(Phase.CONTROL);

        scn.DSForceDrainAt(marketplace);
        scn.LSExpectDecision("Force drain initiated");
        scn.LSPlayCard(scn.GetLSCard("utinni"), "Cancel Force drain");
        scn.PassAllResponses();
        assertFalse(scn.IsActiveForceDrain());

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void HeratsUtinniCancelingADrainEarnsItForDarkOnly() {
        var scn = table();
        var marketplace = scn.GetDSStartingLocation();
        var camp = scn.GetLSCard("camp");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(camp);
        // Herat and 2 Jawas: 3 Jawas on table.
        scn.MoveCardsToLocation(camp, scn.GetDSCard("herat"), scn.GetDSCard("jawa1"), scn.GetDSCard("jawa2"));
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("rebel"));
        scn.MoveCardsToDSHand(scn.GetDSCard("utinni"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(2);

        scn.LSForceDrainAt(marketplace);
        scn.DSExpectDecision("Force drain initiated");
        scn.DSPlayCard(scn.GetDSCard("utinni"), "Cancel Force drain");
        scn.PassAllResponses();
        assertFalse(scn.IsActiveForceDrain());

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void UtinniPlayedToCancelJawaPackEarnsNothing() {
        var scn = table();
        var camp = scn.GetLSCard("camp");
        var pack = scn.GetDSCard("pack");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(camp);
        scn.MoveCardsToLocation(camp, scn.GetLSCard("aved"), scn.GetLSCard("jawa1"), scn.GetLSCard("jawa2"));
        scn.MoveCardsToDSSideOfTable(pack);
        scn.MoveCardsToLSHand(scn.GetLSCard("utinni"));
        scn.SkipToLSTurn(Phase.CONTROL);

        // Aved Luun and 3 Jawas are in place, but Utinni! cancels Dark's Jawa Pack instead of a drain.
        scn.LSPlayCard(scn.GetLSCard("utinni"), "Cancel");
        scn.LSChooseCard(pack);
        scn.PassAllResponses();
        assertFalse(pack.getZone().isInPlay());

        awards.AssertNobodyEarned(ID);
    }
}
