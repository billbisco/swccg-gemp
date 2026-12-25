package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Look Sir, Droids */
public class Card_1_259_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("r2", "2_14");
                    put("threepio", "1_5");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("card", "1_259");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void LookSirDroidsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Look Sir, Droids", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(Rarity.R1, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void LookSirDroidsMovesDroidsFromOpponentsUsedPileToLostPile() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.MoveCardsToTopOfLSUsedPile(scn.GetLSCard("luke"), scn.GetLSCard("r2"), scn.GetLSCard("threepio"));
        scn.SkipToPhase(Phase.CONTROL);
        int force = scn.GetDSForcePileCount();
        scn.DSPlayCard(scn.GetDSCard("card"), "Used Pile");
        scn.PassAllResponses();
        scn.DSDismissRevealedCards();
        scn.LSDismissRevealedCards();
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetLSCard("r2"));
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetLSCard("threepio"));
        scn.PassAllResponses();
        scn.DSDismissRevealedCards();
        scn.LSDismissRevealedCards();
        scn.PassAllResponses();
        for (int i = 0; i < 6 && scn.GetCurrentDecision().getText().contains("Choose card to put on"); i++) {
            scn.PlayerDecided(scn.GetDecidingPlayer(), scn.GetAwaitingDecisionParams(scn.GetDecidingPlayer()).get("cardId")[0]);
            scn.PassAllResponses();
        }
        assertEquals(force - 1, scn.GetDSForcePileCount());
        assertTrue(scn.GetLSLostPile().contains(scn.GetLSCard("r2")));
        assertTrue(scn.GetLSLostPile().contains(scn.GetLSCard("threepio")));
        assertTrue(scn.GetLSUsedPile().contains(scn.GetLSCard("luke")));
        assertTrue(scn.GetDSLostPile().contains(scn.GetDSCard("card")));
    }

    @Test
    public void LookSirDroidsDestroysDroidForForceEqualToDeployCost() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("r2"), scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.CONTROL);
        int force = scn.GetDSForcePileCount();
        scn.DSPlayCard(scn.GetDSCard("card"), "Destroy");
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetLSCard("luke")));
        scn.DSChooseCard(scn.GetLSCard("r2"));
        scn.PassAllResponses();
        assertEquals(force - scn.GetLSCard("r2").getBlueprint().getDeployCost(), scn.GetDSForcePileCount(), scn.epsilon);
        assertTrue(scn.GetLSLostPile().contains(scn.GetLSCard("r2")));
        assertTrue(scn.GetDSLostPile().contains(scn.GetDSCard("card")));
    }
}
