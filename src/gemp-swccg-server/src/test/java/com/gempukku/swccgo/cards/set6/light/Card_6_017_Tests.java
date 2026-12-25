package com.gempukku.swccgo.cards.set6.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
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

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Gran */
public class Card_6_017_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "6_17"); // Gran
                    put("mosEisley", "1_133"); // Tatooine: Mos Eisley
                    put("rebel", "1_28"); // Rebel Trooper
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("trooper", "1_194"); // Stormtrooper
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
    public void GranStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Gran", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(Uniqueness.RESTRICTED_3, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.JABBAS_PALACE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        assertEquals(Species.GRAN, card.getSpecies());
    }

    @Test
    public void GranMayTakeRetrievedForceIntoHandWhenOpponentInitiatesBattleAtSameSite() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetDSCard("trooper");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, card, trooper);
        scn.MoveCardsToTopOfLSLostPile(luke);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(dsSite);
        scn.PassForceUseResponses();
        scn.LSUseCardAction(card, "Retrieve 1 Force");
        scn.PassAllResponses();
        scn.LSChooseOption("Hand");
        scn.PassAllResponses();
        assertInHand(luke);
    }

    @Test
    public void GranRetrievesOneForceWhenOpponentInitiatesBattleAtAdjacentSite() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var mosEisley = scn.GetLSCard("mosEisley");
        var rebel = scn.GetLSCard("rebel");
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetDSCard("trooper");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(mosEisley);
        scn.MoveCardsToLocation(mosEisley, card);
        scn.MoveCardsToLocation(dsSite, rebel, trooper);
        scn.MoveCardsToTopOfLSLostPile(luke);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(dsSite);
        scn.PassForceUseResponses();
        scn.LSUseCardAction(card, "Retrieve 1 Force");
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_USED_PILE, luke);
    }

    @Test
    public void GranDoesNotRetrieveWhenItsPlayerInitiatesBattle() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetDSCard("trooper");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, card, trooper);
        scn.MoveCardsToTopOfLSLostPile(luke);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(dsSite);
        scn.PassForceUseResponses();
        assertTrue(scn.AwaitingLSWeaponsSegmentActions()); // no response was offered
        assertInZone(Zone.TOP_OF_LOST_PILE, luke);
    }
}
