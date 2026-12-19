package com.gempukku.swccgo.achievements.reach;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Tourist (tourist), Reach group, 3 points.
 * Catalog wording: "One of your characters is at 4 or more different systems in one turn."
 * <p>
 * Light starts at Yavin 4: Docking Bay. Dark starts at Death Star: Docking Bay 327, where that side's transit is free.
 * Each transits to Tatooine: Docking Bay 94. Nabrun Leids or Elis Helrot then relocates that character to Bespin and
 * Hoth. That is 4 systems in one turn. Stopping at Bespin is 3.
 */
public class Achievement_tourist_Tests {
    private static final String ID = "tourist";

    @Test
    public void TouristCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Tourist", row.name());
        assertEquals("One of your characters is at 4 or more different systems in one turn.", row.description());
        assertEquals(3, row.points());
        assertEquals("Locations", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void FourSystemsInOneTurnEarnsItForLightSideOnly() {
        VirtualTableScenario scn = light();
        PhysicalCardImpl traveler = scn.GetLSFiller(1);

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        lay(scn);
        scn.MoveCardsToLocation(scn.GetLSCard("yavin"), traveler);
        scn.SkipToLSTurn(Phase.MOVE);
        scn.MoveCardsToLSHand(scn.GetLSCard("nabrun1"), scn.GetLSCard("nabrun2"));

        lightTransit(scn, traveler);
        scn.DSPass();
        lightHop(scn, scn.GetLSCard("tat"), scn.GetLSStartingLocation(), traveler, scn.GetLSCard("nabrun1"));
        scn.DSPass();
        lightHop(scn, scn.GetLSStartingLocation(), scn.GetLSCard("hoth"), traveler, scn.GetLSCard("nabrun2"));

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void FourSystemsInOneTurnEarnsItForDarkSideOnly() {
        VirtualTableScenario scn = dark();
        PhysicalCardImpl traveler = scn.GetDSFiller(1);

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(scn.GetDSCard("deathstar"));
        scn.MoveLocationToTable(scn.GetLSCard("tat"));
        scn.MoveLocationToTable(scn.GetLSCard("hoth"));
        scn.MoveCardsToLocation(scn.GetDSCard("deathstar"), traveler);
        scn.SkipToDSTurn(Phase.MOVE);
        scn.MoveCardsToDSHand(scn.GetDSCard("elis1"), scn.GetDSCard("elis2"));

        darkTransit(scn, traveler);
        scn.LSPass();
        darkHop(scn, scn.GetLSCard("tat"), scn.GetLSStartingLocation(), traveler, scn.GetDSCard("elis1"));
        scn.LSPass();
        darkHop(scn, scn.GetLSStartingLocation(), scn.GetLSCard("hoth"), traveler, scn.GetDSCard("elis2"));

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void ThreeSystemsInOneTurnEarnsNothing() {
        VirtualTableScenario scn = light();
        PhysicalCardImpl traveler = scn.GetLSFiller(1);

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        lay(scn);
        scn.MoveCardsToLocation(scn.GetLSCard("yavin"), traveler);
        scn.SkipToLSTurn(Phase.MOVE);
        scn.MoveCardsToLSHand(scn.GetLSCard("nabrun1"));

        lightTransit(scn, traveler);
        scn.DSPass();
        lightHop(scn, scn.GetLSCard("tat"), scn.GetLSStartingLocation(), traveler, scn.GetLSCard("nabrun1"));

        awards.AssertNobodyEarned(ID);
    }

    private static void lay(VirtualTableScenario scn) {
        scn.MoveLocationToTable(scn.GetLSCard("yavin"));
        scn.MoveLocationToTable(scn.GetLSCard("tat"));
        scn.MoveLocationToTable(scn.GetLSCard("hoth"));
    }

    /** Yavin 4 to Tatooine is free for Light. The opponent then has the next move action. */
    private static void lightTransit(VirtualTableScenario scn, PhysicalCardImpl traveler) {
        scn.LSUseCardAction(scn.GetLSCard("yavin"), "transit");
        scn.LSChooseCard(scn.GetLSCard("tat"));
        scn.LSChooseCard(traveler);
        scn.DSPass();
        scn.LSPass();
        scn.DSPass();
        scn.LSPass();
        scn.DSPass();
        scn.LSPass();
    }

    /** Death Star: Docking Bay 327 is free for Dark. The opponent then has the next move action. */
    private static void darkTransit(VirtualTableScenario scn, PhysicalCardImpl traveler) {
        scn.DSUseCardAction(scn.GetDSCard("deathstar"), "transit");
        scn.DSChooseCard(scn.GetLSCard("tat"));
        scn.DSChooseCard(traveler);
        scn.LSPass();
        scn.DSPass();
        scn.LSPass();
        scn.DSPass();
        scn.LSPass();
        scn.DSPass();
    }

    /** Nabrun Leids relocates {@code who} from {@code from} to {@code to}. Destiny 0 makes the transport free. */
    private static void lightHop(VirtualTableScenario scn, PhysicalCardImpl from, PhysicalCardImpl to, PhysicalCardImpl who, PhysicalCardImpl nabrun) {
        scn.PrepareLSDestiny(0);
        scn.LSPlayCard(nabrun);
        scn.LSChooseCard(from);
        scn.LSChooseCard(to);
        scn.LSChooseCard(who);
        scn.PassDestinyDrawResponses();
        scn.LSChooseYes();
        scn.PassAllResponses();
    }

    /** Elis Helrot relocates {@code who} from {@code from} to {@code to}. Destiny 0 makes the transport free. */
    private static void darkHop(VirtualTableScenario scn, PhysicalCardImpl from, PhysicalCardImpl to, PhysicalCardImpl who, PhysicalCardImpl elis) {
        scn.PrepareDSDestiny(0);
        scn.DSPlayCard(elis);
        scn.DSChooseCard(from);
        scn.DSChooseCard(to);
        scn.DSChooseCard(who);
        scn.PassDestinyDrawResponses();
        scn.DSChooseYes();
        scn.PassAllResponses();
    }

    private static VirtualTableScenario light() {
        return table(new HashMap<>() {{
            put("yavin", "1_136");
            put("tat", "1_129");
            put("hoth", "3_59");
            put("nabrun1", "1_097");
            put("nabrun2", "1_097");
        }}, new HashMap<>());
    }

    private static VirtualTableScenario dark() {
        return table(new HashMap<>() {{
            put("tat", "1_129");
            put("hoth", "3_59");
        }}, new HashMap<>() {{
            put("deathstar", "1_285");
            put("elis1", "1_243");
            put("elis2", "1_243");
        }});
    }

    private static VirtualTableScenario table(HashMap<String, String> lightCards, HashMap<String, String> darkCards) {
        return new VirtualTableScenario(
                lightCards,
                darkCards,
                5,
                5,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }
}
