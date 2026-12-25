package com.gempukku.swccgo.cards.set10.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

public class Card_10_020_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("skate", "10_20");
                    put("han", "1_11");
                    put("wedge", "2_23");
                    put("mirax", "10_12");
                    put("run", "1_52");
                    put("kessel", "1_126");
                    put("dantooine", "1_122");
                    put("lost1", "1_28");
                    put("lost2", "1_28");
                    put("lost3", "1_28");
                    put("lost4", "1_28");
                    put("lost5", "1_28");
                    put("lost6", "1_28");
                    put("lost7", "1_28");
                    put("lost8", "1_28");
                }},
                new HashMap<>()
        );
    }

    @Test
    public void PulsarSkateStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("skate").getBlueprint();

        assertEquals("Pulsar Skate", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(4, card.getManeuver(), scn.epsilon);
        assertEquals(5, card.getHyperspeed(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.NAV_COMPUTER);
            add(Icon.INDEPENDENT);
            add(Icon.SCOMP_LINK);
            add(Icon.REFLECTIONS_II);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
assertEquals(2, card.getPilotCapacity());
assertEquals(6, card.getPassengerCapacity());
    }

    @Test
    public void PulsarSkateAddsSmugglersAbilityToXOnKesselRun() {
        var scn = GetScenario();
        var skate = scn.GetLSCard("skate");
        var han = scn.GetLSCard("han");
        var run = scn.GetLSCard("run");
        var kessel = scn.GetLSCard("kessel");
        var dantooine = scn.GetLSCard("dantooine");
        var lost1 = scn.GetLSCard("lost1");
        var lost2 = scn.GetLSCard("lost2");
        var lost3 = scn.GetLSCard("lost3");
        var lost4 = scn.GetLSCard("lost4");
        var lost5 = scn.GetLSCard("lost5");
        var lost6 = scn.GetLSCard("lost6");
        var lost7 = scn.GetLSCard("lost7");
        var lost8 = scn.GetLSCard("lost8");

        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToLocation(dantooine, skate);
        scn.BoardAsPilot(skate, han);
        scn.MoveCardsToLSHand(run);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(run);
        scn.LSChooseCard(kessel);
        scn.LSChooseCard(han);
        scn.PassAllResponses();
        scn.DSPass();

        scn.LSUseCardAction(skate);
        scn.PassAllResponses();

        scn.MoveCardsToTopOfOwnLostPile(lost1, lost2, lost3, lost4, lost5, lost6, lost7, lost8);
        scn.PrepareDSDestiny(3);
        scn.MoveCardsToLocation(kessel, skate);
        scn.SkipToPhase(Phase.MOVE);
        scn.PassAllResponses();
        scn.MoveCardsToLocation(dantooine, skate);
        scn.SkipToPhase(Phase.DRAW);
        scn.PassAllResponses();

        assertInZone(Zone.TOP_OF_LOST_PILE, run);
        assertEquals(8 - (3 + 3) + 1, scn.GetLSLostPileCount());
    }

    @Test
    public void PulsarSkateLeavesKesselRunAloneWhenAbilityIsNotAdded() {
        var scn = GetScenario();
        var skate = scn.GetLSCard("skate");
        var han = scn.GetLSCard("han");
        var run = scn.GetLSCard("run");
        var kessel = scn.GetLSCard("kessel");
        var dantooine = scn.GetLSCard("dantooine");
        var lost1 = scn.GetLSCard("lost1");
        var lost2 = scn.GetLSCard("lost2");
        var lost3 = scn.GetLSCard("lost3");
        var lost4 = scn.GetLSCard("lost4");
        var lost5 = scn.GetLSCard("lost5");
        var lost6 = scn.GetLSCard("lost6");
        var lost7 = scn.GetLSCard("lost7");
        var lost8 = scn.GetLSCard("lost8");

        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToLocation(dantooine, skate);
        scn.BoardAsPilot(skate, han);
        scn.MoveCardsToLSHand(run);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(run);
        scn.LSChooseCard(kessel);
        scn.LSChooseCard(han);
        scn.PassAllResponses();
        scn.DSPass();
        scn.LSPass();
        scn.MoveCardsToTopOfOwnLostPile(lost1, lost2, lost3, lost4, lost5, lost6, lost7, lost8);
        scn.PrepareDSDestiny(3);
        scn.MoveCardsToLocation(kessel, skate);
        scn.SkipToPhase(Phase.MOVE);
        scn.PassAllResponses();
        scn.MoveCardsToLocation(dantooine, skate);
        scn.SkipToPhase(Phase.DRAW);
        scn.PassAllResponses();

        assertEquals(8 - 3 + 1, scn.GetLSLostPileCount());
    }

    @Test
    public void PulsarSkateImmunityToAttritionNeedsBoosterMiraxOrWedgePiloting() {
        var scn = GetScenario();
        var skate = scn.GetLSCard("skate");
        var han = scn.GetLSCard("han");
        var wedge = scn.GetLSCard("wedge");
        var mirax = scn.GetLSCard("mirax");
        var dantooine = scn.GetLSCard("dantooine");

        scn.StartGame();
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToLocation(dantooine, skate);
        scn.BoardAsPilot(skate, han);
        assertFalse(scn.IsImmuneToAttrition(skate));
        scn.BoardAsPassenger(skate, mirax);
        assertFalse(scn.IsImmuneToAttrition(skate));
        scn.BoardAsPilot(skate, wedge);
        assertEquals(5, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), skate), scn.epsilon);
    }
}
