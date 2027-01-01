package com.gempukku.swccgo.achievements.b26;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Primitive Hunters (primitive-hunters), People, 3 points, Dark Side.
 * Catalog wording: "Your Amanin, alone, makes a creature lost and you retrieve Force for it."
 * <p>
 * Amanin (6_93, power 3): "When attacking or being attacked by a creature, power +3 and may add one destiny. If
 * Amanin is alone and causes a non-selective creature to be lost, creature is placed out of play and you may retrieve
 * Force equal to its deploy cost." In Dark's battle phase Dark attacks Light's Worrt (6_48, deploy cost 2) at Dark's
 * Tatooine: Marketplace through the site's "Initiate attack on creature"; Amanin adds one destiny (a 5) and the Worrt
 * is defeated. Three cards wait in Dark's Lost Pile.
 */
public class Achievement_primitive_hunters_Tests {
    private static final String ID = "primitive-hunters";

    private static VirtualTableScenario table() {
        return B26Table.open(Map.of("worrt", "6_48"), Map.of("amanin", "6_93", "trooper", "1_194"));
    }

    @Test
    public void PrimitiveHuntersCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Primitive Hunters", row.name());
        assertEquals("Your Amanin, alone, makes a creature lost and you retrieve Force for it.", row.description());
        assertEquals(3, row.points());
        assertEquals("Captives & Creatures", row.group());
        assertEquals("Dark Side", row.side());
    }

    /** Amanin (and {@code withTrooper}, the Stormtrooper) attack the Worrt; Amanin adds a destiny of 5; the Worrt is defeated and lost. */
    private static void attackTheWorrt(VirtualTableScenario scn, boolean withTrooper) {
        var marketplace = scn.GetDSStartingLocation();
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSFiller(1), scn.GetDSFiller(2), scn.GetDSFiller(3));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.MoveCardsToLocation(marketplace, scn.GetDSCard("amanin"), scn.GetLSCard("worrt"));
        if (withTrooper)
            scn.MoveCardsToLocation(marketplace, scn.GetDSCard("trooper"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.PrepareDSDestiny(5);
        scn.DSUseCardAction(marketplace, "Initiate attack on creature");
        scn.PassAllResponses();
        scn.DSExpectDecision("Choose weapons segment action");
        scn.DSUseCardAction(scn.GetDSCard("amanin"), "Add one destiny");
        scn.PassAllResponses();
        scn.LSPass();
        scn.DSPass();
        scn.DSExpectDecision("Do you want to draw 1 destiny?");
        scn.DSChooseYes();
        scn.PassAllResponses();
    }

    @Test
    public void AmaninAloneDefeatingTheWorrtAndRetrievingEarnsItForDarkOnly() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        attackTheWorrt(scn, false);

        scn.DSExpectDecision("Choose card to place out of play");
        scn.DSChooseCard(scn.GetLSCard("worrt"));
        scn.PassAllResponses();
        scn.DSExpectDecision("Retrieve");
        scn.DSChooseYes();
        scn.PassAllResponses();
        assertEquals(Zone.OUT_OF_PLAY, scn.GetLSCard("worrt").getZone());
        // The Worrt's deploy cost of 2 is retrieved: 3 - 2 = 1 card left in Dark's Lost Pile.
        assertEquals(1, scn.GetDSLostPileCount());

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
        assertEquals(1, awards.Count(scn.DS, ID));
    }

    @Test
    public void DecliningTheRetrievalEarnsNothing() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        attackTheWorrt(scn, false);

        scn.DSExpectDecision("Choose card to place out of play");
        scn.DSChooseCard(scn.GetLSCard("worrt"));
        scn.PassAllResponses();
        scn.DSExpectDecision("Retrieve");
        scn.DSChooseNo();
        scn.PassAllResponses();
        assertEquals(Zone.OUT_OF_PLAY, scn.GetLSCard("worrt").getZone());
        assertEquals(3, scn.GetDSLostPileCount());

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void AmaninWithAStormtrooperIsNotAloneAndEarnsNothing() {
        var scn = table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        attackTheWorrt(scn, true);

        // Not alone: the Worrt simply goes to Light's Lost Pile; nothing is retrieved.
        assertEquals(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("worrt").getZone());
        assertEquals(3, scn.GetDSLostPileCount());

        awards.AssertNobodyEarned(ID);
    }
}
