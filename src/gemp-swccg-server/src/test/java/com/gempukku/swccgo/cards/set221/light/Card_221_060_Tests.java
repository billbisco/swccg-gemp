package com.gempukku.swccgo.cards.set221.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Galactic Republic Navy */
public class Card_221_060_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "221_60"); // Galactic Republic Navy
                    put("endurance", "221_58"); // Endurance
                    put("pilot", "221_55"); // Clone Pilot
                    put("corvette", "1_140"); // Corellian Corvette
                    put("kessel", "1_126"); // Kessel
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>(),
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void GalacticRepublicNavyStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Galactic Republic Navy", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.EPISODE_I);
            add(Icon.VIRTUAL_SET_21);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void GalacticRepublicNavyImprovesUniqueCloneArmyCapitalStarships() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("kessel"));
        scn.MoveCardsToLSHand(scn.GetLSCard("endurance"), scn.GetLSCard("corvette"));
        int other = scn.GetDeployCost(scn.GetLSCard("corvette"));
        assertEquals(6, scn.GetDeployCost(scn.GetLSCard("endurance")));
        scn.MoveCardsToSideOfTable(scn.GetLSCard("card"));
        assertEquals(5, scn.GetDeployCost(scn.GetLSCard("endurance")));
        assertEquals(other, scn.GetDeployCost(scn.GetLSCard("corvette")));
        scn.MoveCardsToLocation(scn.GetLSCard("kessel"), scn.GetLSCard("endurance"));
        assertEquals(4, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSCard("endurance")), VirtualTableScenario.epsilon);
    }

    @Test
    public void GalacticRepublicNavyRevealsCloneArmyStarshipToDeployItWithEpisodeOnePilotFromReserveDeck() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToSideOfTable(scn.GetLSCard("card"));
        scn.MoveLocationToTable(scn.GetLSCard("kessel"));
        scn.MoveCardsToLSHand(scn.GetLSCard("endurance"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(9);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("pilot"), scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSUseCardAction(scn.GetLSCard("card"), "Reveal starship or pilot");
        scn.LSChooseCard(scn.GetLSCard("endurance"));
        scn.PassAllResponses();
        assertEquals(1, scn.LSGetSelectableCount());
        scn.LSChooseCard(scn.GetLSCard("pilot"));
        scn.PassAllResponses();
        scn.LSChoose("Pilot");
        scn.PassAllResponses();
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("kessel"), scn.GetLSCard("endurance"));
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("endurance"), scn.GetLSCard("pilot")));
    }
}
