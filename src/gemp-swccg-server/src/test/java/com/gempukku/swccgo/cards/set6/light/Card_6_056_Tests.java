package com.gempukku.swccgo.cards.set6.light;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Projection Of A Skywalker */
public class Card_6_056_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("holosite", "2_63"); // Dejarik Hologameboard
                    put("card", "6_56"); // Projection Of A Skywalker
                }},
                new HashMap<>() {{
                    put("shot", "4_131"); // Shot In The Dark
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ProjectionOfASkywalkerStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Projection Of A Skywalker", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(5, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.JABBAS_PALACE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.HOLOGRAM);
        }});
    }

    /** Deployed on the Marketplace, a planet site: Dark Side's drain of 1 there becomes 0. */
    @Test
    public void ProjectionOfASkywalkerReducesOpponentsForceDrainAtAPlanetSite() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        var site = scn.GetDSStartingLocation();
        var querying = scn.game().getModifiersQuerying();
        float dark = querying.getForceDrainAmount(scn.gameState(), site, scn.DS), light = querying.getForceDrainAmount(scn.gameState(), site, scn.LS);
        scn.LSUseCardAction(scn.GetLSCard("card"), "planet site");
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSStartingLocation()));
        scn.LSChooseCard(site);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(site, scn.GetLSCard("card")));
        assertEquals(dark - 1, querying.getForceDrainAmount(scn.gameState(), site, scn.DS), VirtualTableScenario.epsilon);
        assertEquals(light, querying.getForceDrainAmount(scn.gameState(), site, scn.LS), VirtualTableScenario.epsilon);
    }

    @Test
    public void ProjectionOfASkywalkerOnYourSideOfTableAddsOneToYourForceDrainsAtHolositesOnly() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        var site = scn.GetDSStartingLocation();
        var querying = scn.game().getModifiersQuerying();
        float dark = querying.getForceDrainAmount(scn.gameState(), site, scn.DS), light = querying.getForceDrainAmount(scn.gameState(), site, scn.LS);
        scn.MoveLocationToTable(scn.GetLSCard("holosite"));
        float board = querying.getForceDrainAmount(scn.gameState(), scn.GetLSCard("holosite"), scn.LS);
        scn.LSUseCardAction(scn.GetLSCard("card"), "side of table");
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("card"));
        assertEquals(board + 1, querying.getForceDrainAmount(scn.gameState(), scn.GetLSCard("holosite"), scn.LS), VirtualTableScenario.epsilon);
        assertEquals(dark, querying.getForceDrainAmount(scn.gameState(), site, scn.DS), VirtualTableScenario.epsilon);
        assertEquals(light, querying.getForceDrainAmount(scn.gameState(), site, scn.LS), VirtualTableScenario.epsilon);
    }

    /** Shot In The Dark costs 1 Force more while this is on Light Side's side of the table, not while it is on a site. */
    @Test
    public void ProjectionOfASkywalkerOnYourSideOfTableMakesShotInTheDarkCostOneMoreForce() {
        for (boolean onTable : new boolean[] {true, false}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("shot"));
            scn.MoveCardsToLSHand(scn.GetLSCard("card"));
            scn.SkipToLSTurn(Phase.DEPLOY);
            scn.LSUseCardAction(scn.GetLSCard("card"), onTable ? "side of table" : "planet site");
            if (!onTable)
                scn.LSChooseCard(scn.GetDSStartingLocation());
            scn.PassAllResponses();
            scn.SkipToDSTurn(Phase.CONTROL);
            scn.MoveCardsToTopOfOwnReserveDeck(scn.GetDSCard("vader"));
            int lost = scn.GetDSLostPileCount();
            scn.DSUseCardAction(scn.GetDSCard("shot"), "Draw top card");
            scn.PassAllResponses();
            scn.DSChooseCard(scn.GetTopOfDSForcePile());
            scn.PassAllResponses();
            if (onTable) {
                assertTrue(scn.AwaitingDSForceLossPayment());
                scn.DSChooseCard(scn.GetTopOfDSForcePile());
                scn.PassAllResponses();
            }
            assertInHand(scn.GetDSCard("vader"));
            assertEquals(lost + (onTable ? 2 : 1), scn.GetDSLostPileCount());
        }
    }
}
