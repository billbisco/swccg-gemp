package com.gempukku.swccgo.achievements.b25;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Fond Of Making Things Explode (fond-of-making-things-explode), People, 3 points, Dark Side.
 * Catalog wording: "Your Ree-Yees adds 3 to a battle destiny of 3."
 * <p>
 * Ree-Yees (Jabba's Palace): "Thrice per battle at same site, if you just drew a battle destiny of 3, may use 3 Force
 * to add 3 to that destiny." Dark (Ree-Yees, ability 3, and Grotto Werribee, ability 4) battles a Rebel Trooper at
 * Dark's Tatooine: Marketplace and draws one battle destiny.
 */
public class Achievement_fond_of_making_things_explode_Tests {
    private static final String ID = "fond-of-making-things-explode";

    private static VirtualTableScenario table() {
        return B25Table.open(
                new HashMap<>() {{
                    put("rebel", "1_28");       // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("reeyees", "6_121");    // Ree-Yees
                    put("grotto", "12_107");    // Grotto Werribee, ability 4
                }});
    }

    @Test
    public void FondOfMakingThingsExplodeCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Fond Of Making Things Explode", row.name());
        assertEquals("Your Ree-Yees adds 3 to a battle destiny of 3.", row.description());
        assertEquals(3, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Dark Side", row.side());
    }

    /** Dark battles at the Marketplace and draws its battle destiny ({@code destiny} on top). */
    private static void darkDrawsBattleDestiny(VirtualTableScenario scn, int destiny) {
        var marketplace = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("rebel"), scn.GetDSCard("reeyees"), scn.GetDSCard("grotto"));
        scn.DSActivateForceCheat(5);
        scn.SkipToPhase(Phase.BATTLE);
        scn.PrepareDSDestiny(destiny);
        scn.DSInitiateBattle(marketplace);
        scn.PassAllResponses();
        scn.PassWeaponsSegmentActions();
        scn.PassAllResponses();
        scn.DSChooseYes();
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
    }

    @Test
    public void ReeYeesAddingThreeToAThreeEarnsItForDarkOnly() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        darkDrawsBattleDestiny(scn, 3);
        // "Just drew ... for battle destiny": Light passes first, then Dark uses Ree-Yees (3 Force).
        scn.LSPass();
        scn.DSExpectDecision("for battle destiny");
        scn.DSUseCardAction(scn.GetDSCard("reeyees"), "Add 3 to battle destiny");
        scn.PassAllResponses();

        // 3 + 3 = 6.
        assertEquals(6, scn.GetDSTotalDestiny());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
        assertEquals(1, awards.Count(scn.DS, ID));
    }

    @Test
    public void ABattleDestinyOfTwoOffersNoActionAndDoesNotEarnIt() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        // A 2: Ree-Yees has nothing to add to, so Dark is not even asked; the draw completes.
        darkDrawsBattleDestiny(scn, 2);
        scn.PassAllResponses();

        assertEquals(2, scn.GetDSTotalDestiny());
        awards.AssertNobodyEarned(ID);
    }
}
