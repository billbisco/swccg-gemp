package com.gempukku.swccgo.cards.set5.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;

public class Card_5_033_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("artoo", "5_33");
                    put("r2d2", "2_14");
                    put("hero", "5_25");
                    put("threepio", "1_5");
                    put("luke", "1_19");
                }},
                new HashMap<>(),
                20,
                20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void ArtooComeBackAtOnceStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("artoo").getBlueprint();

        assertEquals("Artoo, Come Back At Once!", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void ArtooComeBackAtOnceTakesHeroOfAThousandDevicesIntoHandAsUsedInterrupt() {
        var scn = GetScenario();
        var artoo = scn.GetLSCard("artoo");
        var r2d2 = scn.GetLSCard("r2d2");
        var hero = scn.GetLSCard("hero");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        scn.MoveCardsToLSHand(artoo);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(hero, luke, r2d2);
        scn.LSPlayCard(artoo, "Take card into hand");
        scn.PassAllResponses();
        assertEquals(1, scn.LSGetSelectableCount());
        scn.LSChooseCard(hero);
        scn.PassAllResponses();
        assertInHand(hero);
        assertInZone(Zone.USED_PILE, artoo);
    }

    @Test
    public void ArtooComeBackAtOnceRetrievesLostR2D2ForOneForceAsLostInterrupt() {
        var scn = GetScenario();
        var artoo = scn.GetLSCard("artoo");
        var r2d2 = scn.GetLSCard("r2d2");
        var threepio = scn.GetLSCard("threepio");

        scn.StartGame();
        scn.MoveCardsToLSHand(artoo);
        scn.MoveCardsToTopOfLSLostPile(r2d2, threepio);
        scn.SkipToLSTurn(Phase.CONTROL);
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(artoo, "Retrieve R2-D2");
        scn.PassAllResponses();
        assertEquals(1, scn.LSGetSelectableCount());
        scn.LSChooseCard(r2d2);
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, r2d2);
        assertInZone(Zone.LOST_PILE, artoo, threepio);
        assertEquals(force - 1, scn.GetLSForcePileCount());
    }

    @Test
    public void ArtooComeBackAtOnceMaySearchLostPileForR2D2WhoIsNotThere() {
        var scn = GetScenario();
        var artoo = scn.GetLSCard("artoo");
        var threepio = scn.GetLSCard("threepio");

        scn.StartGame();
        scn.MoveCardsToLSHand(artoo);
        scn.MoveCardsToTopOfLSLostPile(threepio);
        scn.SkipToLSTurn(Phase.CONTROL);
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(artoo, "Retrieve R2-D2");
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetLSForcePileCount());
        assertInZone(Zone.LOST_PILE, threepio);
    }

    @Test
    public void ArtooComeBackAtOnceTakesR2D2IntoHandForThreeForceAsLostInterrupt() {
        var scn = GetScenario();
        var artoo = scn.GetLSCard("artoo");
        var r2d2 = scn.GetLSCard("r2d2");
        var threepio = scn.GetLSCard("threepio");

        scn.StartGame();
        scn.MoveCardsToLSHand(artoo);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(r2d2, threepio);
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(artoo, "Take R2-D2");
        scn.PassAllResponses();
        scn.LSChooseCard(r2d2);
        scn.PassAllResponses();
        assertInHand(r2d2);
        assertInZone(Zone.LOST_PILE, artoo);
        assertEquals(force - 3, scn.GetLSForcePileCount());
    }
}
