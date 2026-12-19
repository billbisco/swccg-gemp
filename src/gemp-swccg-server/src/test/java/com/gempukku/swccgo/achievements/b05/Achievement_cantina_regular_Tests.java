package com.gempukku.swccgo.achievements.b05;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

/**
 * Cantina Regular (cantina-regular), People, 3 points, Dark Side.
 * Catalog wording: "Your Rachalt Hyst makes an Interrupt an opponent drew for destiny lost."
 * <p>
 * Rachalt Hyst (Tatooine): "During a battle involving Rachalt, whenever opponent draws an Interrupt for destiny may
 * use 2 Force to cause that Interrupt to be lost." Dark (Rachalt and a Stormtrooper, ability 3: no battle destiny)
 * battles Luke Skywalker (ability 4: one battle destiny) at Dark's Tatooine: Marketplace.
 */
public class Achievement_cantina_regular_Tests {
    private static final String ID = "cantina-regular";

    private static VirtualTableScenario table() {
        return B05Table.open(
                new HashMap<>() {{
                    put("luke", "1_19");        // Luke Skywalker, ability 4
                    put("nabrun", "1_97");      // Nabrun Leids (an Interrupt)
                    put("rebel", "1_28");       // Rebel Trooper (a character)
                }},
                new HashMap<>() {{
                    put("rachalt", "11_61");    // Rachalt Hyst
                    put("trooper", "1_194");    // Stormtrooper
                }});
    }

    @Test
    public void CantinaRegularCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Cantina Regular", row.name());
        assertEquals("Your Rachalt Hyst makes an Interrupt an opponent drew for destiny lost.", row.description());
        assertEquals(3, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Dark Side", row.side());
    }

    /** Dark battles at the Marketplace; Light draws {@code destiny} (put on top of its Reserve Deck) for battle destiny. */
    private static void lightDrawsForBattleDestiny(VirtualTableScenario scn, PhysicalCardImpl destiny) {
        var marketplace = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("luke"), scn.GetDSCard("rachalt"), scn.GetDSCard("trooper"));
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.MoveCardsToTopOfLSReserveDeck(destiny);
        scn.DSInitiateBattle(marketplace);
        scn.SkipToPowerSegment();
        // Dark (ability 3) draws no battle destiny; Light (Luke, ability 4) draws one.
        scn.PassResponses("BATTLE_DESTINY_DRAWS_COMPLETE_FOR_PLAYER");
        scn.LSChooseYes();
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
    }

    @Test
    public void RachaltMakingLightsInterruptDestinyLostEarnsItForDarkOnly() {
        var scn = table();
        var nabrun = scn.GetLSCard("nabrun");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        lightDrawsForBattleDestiny(scn, nabrun);
        scn.DSExpectDecision("Just drew");
        int forceBefore = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("rachalt"));
        scn.PassAllResponses();

        // 2 Force used; Nabrun Leids is lost.
        assertEquals(forceBefore - 2, scn.GetDSForcePileCount());
        assertSame(Zone.TOP_OF_LOST_PILE, nabrun.getZone());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
        assertEquals(1, awards.Count(scn.DS, ID));
    }

    @Test
    public void ACharacterDrawnForDestinyCannotBeMadeLostAndEarnsNothing() {
        var scn = table();
        var rebel = scn.GetLSCard("rebel");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);

        lightDrawsForBattleDestiny(scn, rebel);
        scn.DSExpectDecision("DESTINY_DRAWN");
        // Rebel Trooper is no Interrupt: Rachalt has nothing to do.
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("rachalt")));
        scn.PassAllResponses();

        assertTrue(rebel.getZone() != Zone.LOST_PILE && rebel.getZone() != Zone.TOP_OF_LOST_PILE);
        awards.AssertNobodyEarned(ID);
    }
}
