package com.gempukku.swccgo.achievements.b26;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

/**
 * Good At Finding Missing Items (good-at-finding-missing-items), People, 1 point, Generic.
 * Catalog wording: "Your Baragwin, Ugnaught or Yoxgit gets a weapon or device back from your Lost Pile."
 * <ul>
 *   <li>Baragwin (6_6, Light): "Once per turn, if the top card of your Lost Pile is a weapon, device or transport
 *   vehicle, may use 1 Force to retrieve it. During your control phase, may exchange one card in hand for one weapon
 *   or device in your Lost Pile."</li>
 *   <li>Yoxgit (6_47, Light): "During your control phase, may use 3 Force to search your Lost Pile and take one
 *   weapon or device into hand."</li>
 *   <li>Ugnaught (5_105, Dark): "During your control phase, may lose 1 Force from hand to search your Lost Pile and
 *   take one weapon or device into hand."</li>
 * </ul>
 * Light's Mos Eisley Blaster (6_89) is a weapon and its Skiff (6_88) a transport vehicle; Dark's Stormtrooper Utility
 * Belt (1_207) is a device. Light's characters wait at its Cloud City: Chasm Walkway, Dark's at its Tatooine:
 * Marketplace.
 */
public class Achievement_good_at_finding_missing_items_Tests {
    private static final String ID = "good-at-finding-missing-items";

    private static VirtualTableScenario table() {
        return B26Table.open(
                Map.of("baragwin", "6_6", "yoxgit", "6_47", "blaster", "6_89", "skiff", "6_88"),
                Map.of("ugnaught", "5_105", "belt", "1_207"));
    }

    @Test
    public void GoodAtFindingMissingItemsCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Good At Finding Missing Items", row.name());
        assertEquals("Your Baragwin, Ugnaught or Yoxgit gets a weapon or device back from your Lost Pile.", row.description());
        assertEquals(1, row.points());
        assertEquals("Species", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void YoxgitTakingTheBlasterIntoHandEarnsItForLightOnly() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("yoxgit"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("blaster"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(3);

        scn.LSUseCardAction(scn.GetLSCard("yoxgit"), "Take card into hand from Lost Pile");
        scn.PassAllResponses();
        scn.LSExpectDecision("Choose card to take into hand");
        scn.LSChooseCard(scn.GetLSCard("blaster"));
        scn.PassAllResponses();
        assertEquals(Zone.HAND, scn.GetLSCard("blaster").getZone());

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        assertEquals(1, awards.Count(scn.LS, ID));
    }

    @Test
    public void UgnaughtTakingTheUtilityBeltIntoHandEarnsItForDarkOnly() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("ugnaught"));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("belt"));
        scn.MoveCardsToDSHand(scn.GetDSFiller(1));
        scn.SkipToPhase(Phase.CONTROL);

        scn.DSUseCardAction(scn.GetDSCard("ugnaught"), "Take card into hand from Lost Pile");
        scn.PassAllResponses();
        // The cost: 1 Force lost from hand.
        scn.DSExpectDecision("Choose Force to lose");
        scn.DSChooseCard(scn.GetDSFiller(1));
        scn.PassAllResponses();
        scn.DSExpectDecision("Choose card to take into hand");
        scn.DSChooseCard(scn.GetDSCard("belt"));
        scn.PassAllResponses();
        assertEquals(Zone.HAND, scn.GetDSCard("belt").getZone());

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void BaragwinRetrievingTheBlasterOnTopOfTheLostPileEarnsIt() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("baragwin"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("blaster"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(2);

        scn.LSUseCardAction(scn.GetLSCard("baragwin"), "Retrieve top card of Lost Pile");
        scn.PassAllResponses();
        assertEquals(0, scn.GetLSLostPileCount());

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void BaragwinExchangingACardInHandForTheBlasterEarnsIt() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("baragwin"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("blaster"));
        scn.MoveCardsToLSHand(scn.GetLSFiller(1));
        scn.SkipToLSTurn(Phase.CONTROL);

        scn.LSUseCardAction(scn.GetLSCard("baragwin"), "Exchange card in hand for card in Lost Pile");
        scn.LSExpectDecision("Choose card from Lost Pile");
        // Light's only card in hand goes to the Lost Pile in its place.
        scn.LSChooseCard(scn.GetLSCard("blaster"));
        scn.PassAllResponses();
        assertEquals(Zone.HAND, scn.GetLSCard("blaster").getZone());
        assertNotEquals(Zone.HAND, scn.GetLSFiller(1).getZone());

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void BaragwinRetrievingATransportVehicleEarnsNothing() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("baragwin"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("skiff"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(2);

        // Baragwin may retrieve a transport vehicle too, but the row counts only weapons and devices.
        scn.LSUseCardAction(scn.GetLSCard("baragwin"), "Retrieve top card of Lost Pile");
        scn.PassAllResponses();
        assertEquals(0, scn.GetLSLostPileCount());

        awards.AssertNobodyEarned(ID);
    }
}
