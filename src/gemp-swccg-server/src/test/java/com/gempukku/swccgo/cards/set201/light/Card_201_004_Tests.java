package com.gempukku.swccgo.cards.set201.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.TargetingReason;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Obi-Wan Kenobi */
public class Card_201_004_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "201_4"); // Obi-Wan Kenobi
                    put("luke", "1_19"); // Luke Skywalker
                    put("trooper", "1_28"); // Rebel Trooper
                    put("x1", "1_146"); // X-wing
                    put("x2", "2_3"); // Chewbacca
                    put("x3", "1_11"); // Han Solo
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                    put("bolt", "1_205"); // Restraining Bolt
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ObiWanKenobiStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Obi-Wan Kenobi", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(5, card.getPower(), scn.epsilon);
        assertEquals(6, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getDeployCost(), scn.epsilon);
        assertEquals(9, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.VIRTUAL_SET_1);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GENERAL);
        }});
    }

    @Test
    public void ObiWanKenobiPowerPlusOneForEachDarkJediOrSkywalkerHereAndImmuneToAttritionLessThanFive() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"), scn.GetLSCard("trooper"));
        assertEquals(5, scn.GetPower(scn.GetLSCard("card")));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        assertEquals(5 + 2, scn.GetPower(scn.GetLSCard("card")));
        assertEquals(5, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSCard("card")), scn.epsilon);
    }

    @Test
    public void ObiWanKenobiYourHitCharactersHereMayNotBeTargetedToBeLost() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"), scn.GetLSCard("trooper"), scn.GetDSCard("vader"));
        assertTrue(Filters.canBeTargetedBy(scn.GetDSCard("vader"), TargetingReason.TO_BE_LOST).accepts(scn.game(), scn.GetLSCard("trooper")));
        scn.GetLSCard("trooper").setHit(true);
        assertFalse(Filters.canBeTargetedBy(scn.GetDSCard("vader"), TargetingReason.TO_BE_LOST).accepts(scn.game(), scn.GetLSCard("trooper")));
    }

    @Test
    public void ObiWanKenobiOncePerGameMayExchangeTwoCardsInHandWithCardInLostPile() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"));
        scn.MoveCardsToLSHand(scn.GetLSCard("x1"), scn.GetLSCard("x2"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("x3"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(scn.GetLSCard("card"), "Exchange");
        scn.LSChooseCard(scn.GetLSCard("x3"));
        scn.LSChooseCard(scn.GetLSCard("x1"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("x3"));
        assertEquals(2, scn.GetLSLostPileCount());
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
    }
}
