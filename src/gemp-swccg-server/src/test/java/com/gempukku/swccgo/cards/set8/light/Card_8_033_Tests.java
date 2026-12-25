package com.gempukku.swccgo.cards.set8.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/** Wuta */
public class Card_8_033_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "8_33"); // Wuta
                    put("forest", "8_72"); // Endor: Dense Forest
                    put("hut", "8_71"); // Endor: Chief Chirpa's Hut
                    put("clearing", "8_74"); // Endor: Great Forest
                    put("cantina", "1_128"); // Tatooine: Cantina
                    put("yoda", "4_2"); // Yoda
                }},
                new HashMap<>() {{
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void WutaStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Wuta", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(0, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getForfeit(), scn.epsilon);
        assertEquals(Species.EWOK, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SCOUT);
        }});
    }

    @Test
    public void WutaDeploysOnlyOnEndor() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("forest"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("card"));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetDSStartingLocation()));
        scn.LSChooseCard(scn.GetLSCard("forest"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("forest"), scn.GetLSCard("card"));
    }

    @Test
    public void WutaAddsOneToPowerAndForfeitForEachLightSideIconAtSameEndorSite() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("forest"));
        scn.MoveCardsToLocation(scn.GetLSCard("forest"), scn.GetLSCard("card"));
        assertEquals(0 + 2, scn.GetPower(scn.GetLSCard("card")));
        assertEquals(1 + 2, scn.GetForfeit(scn.GetLSCard("card")));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"));
        assertEquals(0, scn.GetPower(scn.GetLSCard("card")));
        assertEquals(1, scn.GetForfeit(scn.GetLSCard("card")));
    }

    @Test
    public void WutaDeploysEndorSiteFromReserveDeckForTwoForceOncePerDeployPhase() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("forest"));
        scn.MoveCardsToLocation(scn.GetLSCard("forest"), scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(5);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetLSCard("clearing"), scn.GetLSCard("cantina"));
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("card"), "Deploy");
        scn.PassAllResponses();
        assertEquals(2, scn.LSGetSelectableCount());
        scn.LSChooseCard(scn.GetLSCard("clearing"));
        scn.LSChoose("Right");
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, scn.GetLSCard("clearing"));
        assertEquals(force - 2, scn.GetLSForcePileCount());
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card"), "Deploy"));
    }

    @Test
    public void WutaMayNotDeployEndorSiteWhileAtInteriorSite() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("hut"));
        scn.MoveCardsToLocation(scn.GetLSCard("hut"), scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(5);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card"), "Deploy"));
    }
}
