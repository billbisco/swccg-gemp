package com.gempukku.swccgo.cards.set208.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.modifiers.DeployCostModifier;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Yarna d'al' Gargan (V) */
public class Card_208_016_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "208_16"); // Yarna d'al' Gargan
                    put("ishi", "6_19"); // Ishi Tib
                    put("ithorian", "2_3"); // Chewbacca
                    put("arleil", "106_1"); // Arleil Schous
                    put("jawacamp", "1_131"); // Tatooine: Jawa Camp
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("patrol", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void YarnaDalGarganVStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Yarna d'al' Gargan", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.JABBAS_PALACE);
            add(Icon.VIRTUAL_SET_8);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void YarnaDalGarganVMakesNonUniqueAliensInHandImmuneToMonnok() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("ishi"), scn.GetLSCard("arleil"));
        assertFalse(scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), scn.GetLSCard("ishi"), Title.Monnok));
        scn.MoveCardsToSideOfTable(scn.GetLSCard("card"));
        assertTrue(scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), scn.GetLSCard("ishi"), Title.Monnok));
        assertFalse(scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), scn.GetLSCard("arleil"), Title.Monnok));
    }

    @Test
    public void YarnaDalGarganVKeepsOpponentFromIncreasingDeployCostOfOwnAliens() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("ishi"), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("patrol"));
        int cost = scn.GetDeployCost(scn.GetLSCard("ishi"));
        int other = scn.GetDeployCost(scn.GetLSCard("luke"));
        scn.ApplyAdHocModifier(new DeployCostModifier(scn.GetDSCard("patrol"), Filters.or(scn.GetLSCard("ishi"), scn.GetLSCard("luke")), 2));
        assertEquals(cost + 2, scn.GetDeployCost(scn.GetLSCard("ishi")));
        scn.MoveCardsToSideOfTable(scn.GetLSCard("card"));
        assertEquals(cost, scn.GetDeployCost(scn.GetLSCard("ishi")));
        assertEquals(other + 2, scn.GetDeployCost(scn.GetLSCard("luke")));
    }

    @Test
    public void YarnaDalGarganVDeploysNamedCardFromReserveDeckOncePerTurn() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToSideOfTable(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(4);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("arleil"), scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSUseCardAction(scn.GetLSCard("card"), "Deploy card from Reserve Deck");
        scn.PassAllResponses();
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetLSCard("arleil")));
        scn.LSChooseCard(scn.GetLSCard("arleil"));
        scn.PassAllResponses();
        scn.LSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("arleil"));
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
    }
}
