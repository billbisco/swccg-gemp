package com.gempukku.swccgo.cards.set1108.light;

import com.gempukku.swccgo.cards.DeckSearchChoices;
import com.gempukku.swccgo.cards.DeckSearchChoices;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1108_001_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rep", "6_20");
                    put("ithorian", "6_20");
                    put("jawa", "1_12");
                    put("elom", "6_12");
                    put("han", "1_11");
                    put("attark", "1108_1");
                }},
                new HashMap<>() {{
                }},
                20, 20,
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
            add(Icon.JABBAS_PALACE);        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_8, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    private PhysicalCardImpl objective;

    /** Your control phase; the objective's given side is up, your Rep is an Ithorian and five of your cards are lost. */
    private VirtualTableScenario readyToRetrieve(boolean flipped) {
        var scn = GetScenario();
        scn.StartGame();
        objective = (PhysicalCardImpl) scn.gameState().createPhysicalCard(scn.LS, VirtualTableScenario._cardLibrary, "112_1");
        scn.gameState().addCardToZone(objective, Zone.HAND, scn.LS, true, false, false);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("attark"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("rep"));
        scn.MoveCardsToLSSideOfTable(objective);
        objective.setObjectiveDeploymentComplete(true);
        scn.gameState().setRep(scn.LS, scn.GetLSCard("rep"));
        scn.gameState().flipCard(scn.game(), objective, flipped);
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("ithorian"), scn.GetLSCard("jawa"), scn.GetLSCard("elom"), scn.GetLSCard("han"));
        scn.SkipToLSTurn(Phase.CONTROL);
        return scn;
    }

    @Test
    public void AttarkRetrievesANonUniqueAlienOfAnotherSpeciesThanYourRepOncePerControlPhase() {
        var scn = readyToRetrieve(true);
        var attark = scn.GetLSCard("attark");
        assertEquals(Title.No_Love_For_The_Empire, objective.getBlueprint().getTitle());
        scn.LSUseCardAction(attark, "Retrieve a non-unique alien");
        scn.PassAllResponsesUntil("Choose card");
        assertTrue(DeckSearchChoices.mayChoose(scn, scn.LS, scn.GetLSCard("jawa")));
        assertTrue(DeckSearchChoices.mayChoose(scn, scn.LS, scn.GetLSCard("elom")));
        assertFalse(DeckSearchChoices.mayChoose(scn, scn.LS, scn.GetLSCard("ithorian")));
        assertFalse(DeckSearchChoices.mayChoose(scn, scn.LS, scn.GetLSCard("han")));
        scn.LSChooseCard(scn.GetLSCard("elom"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetLSCard("elom"));
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(attark));
    }

    @Test
    public void AttarkDoesNothingWhileTheObjectiveIsNotFlipped() {
        var scn = readyToRetrieve(false);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("attark")));
    }

    @Test
    public void AttarkRetrievesOnlyInYourControlPhase() {
        var scn = readyToRetrieve(true);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("attark")));
    }
}
