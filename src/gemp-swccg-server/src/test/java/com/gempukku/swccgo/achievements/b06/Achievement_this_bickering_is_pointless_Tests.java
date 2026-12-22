package com.gempukku.swccgo.achievements.b06;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.common.Phase;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * This Bickering Is Pointless (this-bickering-is-pointless), Interrupts & Effects, 1 point, Dark Side.
 * Catalog wording: "You play Dark Collaboration."
 * <p>
 * Changed by Bill 22 Dec 2026 (was Tarkin, Motti and Tagge at one site). Any card titled Dark Collaboration counts:
 * Dark Collaboration (1_239) and Dark Collaboration &amp; Charming To The Last (15_230). Dark battles with Grand Moff
 * Tarkin and Admiral Motti against Luke and plays it to add two battle destiny.
 */
public class Achievement_this_bickering_is_pointless_Tests {
    private static final String ID = "this-bickering-is-pointless";

    private static VirtualTableScenario table() {
        return B06Table.open(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("tarkin", "1_179");         // Grand Moff Tarkin
                    put("motti", "1_164");          // Admiral Motti
                    put("collaboration", "1_239");  // Dark Collaboration
                    put("combo", "15_230");         // Dark Collaboration & Charming To The Last
                }});
    }

    /** Dark battles at its site with Tarkin and Motti against Luke, with {@code card} in hand. */
    private static VirtualTableScenario darkBattles(String card) {
        var scn = table();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("tarkin"), scn.GetDSCard("motti"), scn.GetLSCard("luke"));
        scn.MoveCardsToDSHand(scn.GetDSCard(card));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSActivateForceCheat(4);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void ThisBickeringIsPointlessCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("This Bickering Is Pointless", row.name());
        assertEquals("You play Dark Collaboration.", row.description());
        assertEquals(1, row.points());
        assertEquals("Interrupts & Effects", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void PlayingDarkCollaborationEarnsItForDarkOnly() {
        var scn = darkBattles("collaboration");
        var awards = AchievementRecorder.attach(scn);
        int before = scn.GetDSBattleDestinyCount();

        scn.DSPlayCard(scn.GetDSCard("collaboration"));
        scn.PassAllResponses();

        assertEquals(before + 2, scn.GetDSBattleDestinyCount());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void PlayingTheComboCardAlsoEarnsIt() {
        var scn = darkBattles("combo");
        var awards = AchievementRecorder.attach(scn);

        scn.DSPlayCard(scn.GetDSCard("combo"));
        scn.DSChooseCard(scn.GetDSCard("tarkin"));
        scn.DSChooseCard(scn.GetDSCard("motti"));
        scn.PassAllResponses();

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void TarkinAndMottiBattlingWithoutItEarnNothing() {
        var scn = darkBattles("collaboration");
        var awards = AchievementRecorder.attach(scn);

        scn.SkipToDamageSegment(false);

        awards.AssertNobodyEarned(ID);
    }
}
