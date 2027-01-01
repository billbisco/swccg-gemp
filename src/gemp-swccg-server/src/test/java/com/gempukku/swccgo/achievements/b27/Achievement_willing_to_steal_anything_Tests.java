package com.gempukku.swccgo.achievements.b27;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Willing To Steal Anything (willing-to-steal-anything), People, 3 points, Dark Side.
 * Catalog wording: "Your Reegesk takes a vehicle, droid, weapon or device from an opponent's Lost Pile or Crash Site
 * Memorial into your hand."
 * <p>
 * Reegesk (2_102, A New Hope): "Once during each of your control phases, may lose 1 Force to take one vehicle, droid,
 * weapon or device from opponent's Lost Pile or Crash Site Memorial into hand to use as your own." Hook: Reegesk reports
 * the card fact reegesk-take. Light's Blaster Rifle (1_153) is in its Lost Pile; Light's Ronto (7_155) is stacked on
 * its Crash Site Memorial (1_45). The near miss: Dark's control phase passes without Reegesk's action.
 */
public class Achievement_willing_to_steal_anything_Tests {
    private static final String ID = "willing-to-steal-anything";

    private static VirtualTableScenario table() {
        var scn = B27Table.open(
                new HashMap<>() {{
                    put("rifle", "1_153");
                    put("csm", "1_45");
                    put("ronto", "7_155");
                }},
                new HashMap<>() {{
                    put("reegesk", "2_102");
                }});
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("reegesk"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("rifle"));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("csm"));
        scn.StackCardsOn(scn.GetLSCard("csm"), scn.GetLSCard("ronto"));
        scn.SkipToPhase(Phase.CONTROL);
        return scn;
    }

    @Test
    public void WillingToStealAnythingCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Willing To Steal Anything", row.name());
        assertEquals("Your Reegesk takes a vehicle, droid, weapon or device from an opponent's Lost Pile or Crash Site Memorial into your hand.", row.description());
        assertEquals(3, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Dark Side", row.side());
    }

    @Test
    public void ReegeskTakingABlasterRifleFromTheLostPileEarnsItForDarkOnly() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);

        scn.DSUseCardAction(scn.GetDSCard("reegesk"), "Take card from Lost Pile");
        scn.PassAllResponsesUntil("Choose Force to lose");
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.DSChooseCard(scn.GetLSCard("rifle"));
        scn.PassAllResponses();
        assertEquals(Zone.HAND, scn.GetLSCard("rifle").getZone());

        awards.AssertEarned(scn.DS, ID);
        assertEquals("Blaster Rifle", awards.Detail(scn.DS, ID));
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void ReegeskTakingTheRontoFromCrashSiteMemorialEarnsItForDark() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);

        scn.DSUseCardAction(scn.GetDSCard("reegesk"), "Take card from Crash Site Memorial");
        scn.PassAllResponsesUntil("Choose Force to lose");
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(Zone.HAND, scn.GetLSCard("ronto").getZone());

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void AControlPhaseWithoutReegesksActionEarnsNothing() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);

        scn.SkipToPhase(Phase.DEPLOY);
        assertEquals(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("rifle").getZone());

        awards.AssertNobodyEarned(ID);
    }
}
