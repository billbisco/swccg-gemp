package com.gempukku.swccgo.achievements.b02;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * The Queen's Decoy (the-queens-decoy), People, 3 points, Light Side.
 * Catalog wording: "Your Sabé places herself out of play to deploy Amidala to her site."
 * <p>
 * Sabé: "When at a site, during your deploy phase may place Sabe out of play to deploy Amidala to that site (for free)
 * from your Reserve Deck (reshuffle) or Lost Pile."
 */
public class Achievement_the_queens_decoy_Tests {
    private static final String ID = "the-queens-decoy";

    private static VirtualTableScenario table() {
        return B02Table.open(
                new HashMap<>() {{
                    put("throne", "12_083");    // Naboo: Theed Palace Throne Room (Light)
                    put("amidala", "14_025");   // Queen Amidala
                    put("sabe", "12_025");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                }});
    }

    @Test
    public void TheQueensDecoyCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("The Queen's Decoy", row.name());
        assertEquals("Your Sabé places herself out of play to deploy Amidala to her site.", row.description());
        assertEquals(3, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void SabeTradingHerselfForAmidalaFromReserveDeckEarnsItForLightOnly() {
        var scn = table();
        var throne = scn.GetLSCard("throne");
        var sabe = scn.GetLSCard("sabe");
        var amidala = scn.GetLSCard("amidala");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(throne);
        scn.MoveCardsToLocation(throne, sabe);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfLSReserveDeck(amidala);

        scn.LSUseCardAction(sabe, "Deploy Amidala from Reserve Deck");
        scn.PassAllResponses();
        scn.LSChooseCard(amidala);
        scn.PassAllResponses();
        assertTrue(amidala.getZone().isInPlay());
        assertTrue(scn.CardsAtLocation(throne, amidala));
        assertEquals(Zone.OUT_OF_PLAY, sabe.getZone());

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void AmidalaDeployedFromHandBesideSabeDoesNotEarnIt() {
        var scn = table();
        var throne = scn.GetLSCard("throne");
        var amidala = scn.GetLSCard("amidala");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(throne);
        scn.MoveCardsToLocation(throne, scn.GetLSCard("sabe"));

        // Amidala joins Sabé the ordinary way: Sabé stays on table.
        B02Table.lightDeploys(scn, amidala, throne, 8);
        assertTrue(scn.GetLSCard("sabe").getZone().isInPlay());

        awards.AssertNobodyEarned(ID);
    }
}
