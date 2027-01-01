package com.gempukku.swccgo.cards.set221.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Juri Juice (V) */
public class Card_221_024_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>(),
                new HashMap<>() {{
                    put("card", "221_24"); // Juri Juice
                    put("cantina", "221_33"); // Tatooine: Cantina
                    put("djas", "1_171"); // Djas Puhr
                    put("top1", "1_194"); // Stormtrooper
                    put("top2", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void JuriJuiceVStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Juri Juice", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.VIRTUAL_SET_21);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void JuriJuiceVDeploysCantinaFromReserveDeckAndIsImmuneToAlterAndBlueMilk() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToSideOfTable(scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("cantina"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSUseCardAction(scn.GetDSCard("card"), "Deploy Cantina");
        scn.PassAllResponses();
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetDSCard("cantina")));
        assertTrue(scn.GetDSCard("card").getBlueprint().isImmuneToCardTitle(Title.Alter));
        assertTrue(scn.GetDSCard("card").getBlueprint().isImmuneToCardTitle(Title.Blue_Milk));
    }

    @Test
    public void JuriJuiceVKeepsOwnCantinaFromBeingConverted() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("cantina"));
        assertFalse(scn.game().getModifiersQuerying().cannotBeConverted(scn.gameState(), scn.GetDSCard("cantina")));
        scn.MoveCardsToSideOfTable(scn.GetDSCard("card"));
        assertTrue(scn.game().getModifiersQuerying().cannotBeConverted(scn.gameState(), scn.GetDSCard("cantina")));
    }

    @Test
    public void JuriJuiceVTakesOneOfTopTwoCardsIntoHandWhenAlienJustDeployedToCantina() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToSideOfTable(scn.GetDSCard("card"));
        scn.MoveLocationToTable(scn.GetDSCard("cantina"));
        scn.MoveCardsToDSHand(scn.GetDSCard("djas"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSActivateForceCheat(4);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("top1"), scn.GetDSCard("top2"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("djas"));
        scn.DSChooseCard(scn.GetDSCard("cantina"));
        for (int i = 0; i < 20 && !(scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(scn.GetDSCard("card"), "Peek")); i++) scn.PlayerPass(scn.GetDecidingPlayer());
        scn.DSUseCardAction(scn.GetDSCard("card"), "Peek at top two cards");
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSCard("top2"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("top2"));
    }
}
