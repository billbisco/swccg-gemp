package com.gempukku.swccgo.cards.set1230.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1230_064_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("attark", "1230_64");
                    put("devaronian", "6_10");
                    put("rep", "6_17");
                    put("occupier", "1_28");
                    put("repSpecies", "6_17");
                    put("luke", "1_19");
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                objectiveOutsideDeck("112_1"),
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void AttarkStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("attark").getBlueprint();
        assertEquals("Attark", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{

        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{

        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.JABBAS_PALACE);
            add(Icon.LEGACY_BLOCK_3);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_3, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    /** The Objective starts outside the deck, so that the game starts as usual; placeObjective puts it on table. */
    private static StartingSetup objectiveOutsideDeck(String id) {
        return new StartingSetup() {
            @Override
            public HashMap<String, String> Cards() {
                return new HashMap<>() {{
                    put("objective", id);
                }};
            }

            @Override
            public void Setup(VirtualTableScenario scn) {
            }
        };
    }

    private void placeObjective(VirtualTableScenario scn, PhysicalCardImpl objective) {
        objective.setObjectiveDeploymentComplete(true);
        scn.MoveCardsToSideOfTable(objective);
    }

    private void controlPhase(VirtualTableScenario scn, boolean noLoveForTheEmpire) {
        scn.StartGame();
        var objective = scn.GetLSCard("objective");
        placeObjective(scn, objective);
        scn.gameState().setRep(scn.LS, scn.GetLSCard("rep"));
                scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("devaronian"), scn.GetLSCard("repSpecies"), scn.GetLSCard("luke"), scn.GetLSCard("rebel"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("attark"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("occupier"));
        if (noLoveForTheEmpire) {
            scn.gameState().flipCard(scn.game(), objective, true);
        }
        scn.SkipToLSTurn(Phase.CONTROL);
        assertEquals(noLoveForTheEmpire, objective.isFlipped());
    }

    @Test
    public void AttarkRetrievesANonUniqueAlienOfADifferentSpeciesThanYourRep() {
        var scn = GetScenario();
        var attark = scn.GetLSCard("attark");
        var devaronian = scn.GetLSCard("devaronian");
        controlPhase(scn, true);
        scn.LSUseCardAction(attark, "Retrieve");
        scn.PassAllResponses();
        if (scn.LSDecisionAvailable("hoose card")) {
            assertFalse(selectable(scn, scn.LS, scn.GetLSCard("repSpecies")));
            assertFalse(selectable(scn, scn.LS, scn.GetLSCard("luke")));
            assertFalse(selectable(scn, scn.LS, scn.GetLSCard("rebel")));
            scn.LSChooseCard(devaronian);
            scn.PassAllResponses();
        }
        assertTrue(scn.GetLSUsedPile().contains(devaronian));
        assertEquals(3, scn.GetLSLostPileCount());
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(attark, "Retrieve"));
    }

    @Test
    public void AttarkNeedsNoLoveForTheEmpireOnTable() {
        var scn = GetScenario();
        controlPhase(scn, false);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("attark"), "Retrieve"));
    }

    @Test
    public void AttarkDoesNotRetrieveDuringOpponentsControlPhase() {
        var scn = GetScenario();
        controlPhase(scn, true);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("attark"), "Retrieve"));
    }

    /** The card search shows the whole Reserve Deck; is this card one that may be chosen? */
    private boolean selectable(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        String[] shown = scn.GetADParam(player, "blueprintId");
        String[] selectable = scn.GetADParam(player, "selectable");
        for (int i = 0; i < shown.length; i++) {
            if (shown[i].equals(card.getBlueprintId(true)) && Boolean.parseBoolean(selectable[i])) {
                return true;
            }
        }
        return false;
    }
}
