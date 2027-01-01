package com.gempukku.swccgo.cards.set13.light;

import com.gempukku.swccgo.cards.ResponseSteps;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Leia, Rebel Princess */
public class Card_13_029_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("lost", "1_152"); // Blaster
                    put("cantina", "1_128"); // Tatooine: Cantina
                    put("card", "13_29"); // Leia, Rebel Princess
                }},
                new HashMap<>() {{
                    put("boba", "5_91"); // Boba Fett
                    put("vader", "1_168"); // Darth Vader
                    put("trooper", "1_194"); // Stormtrooper
                    put("jabba", "6_109"); // Jabba The Hutt
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void LeiaRebelPrincessStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Leia, Rebel Princess", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getPower(), VirtualTableScenario.epsilon);
        assertEquals(4, card.getAbility(), VirtualTableScenario.epsilon);
        assertEquals(4, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(7, card.getForfeit(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.REFLECTIONS_III);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
        }});
    }

    /** Dark Side drains at the Marketplace while Leia is at the Cantina, a related site. */
    private VirtualTableScenario Drain() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("cantina"));
        scn.MoveCardsToLocation(scn.GetLSCard("cantina"), scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("lost"));
        scn.SkipToPhase(Phase.CONTROL);
        return scn;
    }

    @Test
    public void LeiaRebelPrincessCancelsAForceDrainTwicePerGame() {
        var scn = Drain();
        var leia = scn.GetLSCard("card");
        for (int i = 1; i <= 3; ++i) {
            if (scn.GetLSLostPileCount() == 0)
                scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("lost"));
            int life = scn.GetLSLifeForceRemaining();
            scn.DSForceDrainAt(scn.GetDSStartingLocation());
            if (i == 3) {
                assertFalse(ResponseSteps.isOfferedInResponses(scn, leia));
                assertTrue(scn.AwaitingLSForceLossPayment());
                break;
            }
            ResponseSteps.passUntilOffered(scn, leia);
            scn.LSUseCardAction(leia);
            scn.PassAllResponses();
            assertEquals(scn.GetLSCard("lost"), scn.GetTopOfLSReserveDeck());
            assertEquals(life + 1, scn.GetLSLifeForceRemaining());
            scn.SkipToLSTurn();
            scn.SkipToDSTurn(Phase.CONTROL);
        }
    }

    @Test
    public void LeiaRebelPrincessMakesOpponentsTotalAbilityZeroUnlessANonAlienIsHere() {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("boba"));
        assertEquals(3, scn.GetDSAbilityAtLocation(site));
        scn.MoveCardsToLocation(site, scn.GetLSCard("card"));
        assertEquals(0, scn.GetDSAbilityAtLocation(site));
        scn.MoveCardsToLocation(site, scn.GetDSCard("trooper"));
        assertEquals(4, scn.GetDSAbilityAtLocation(site));
    }

    @Test
    public void LeiaRebelPrincessIsImmuneToAttritionLessThanFiveWithLukeHanOrJabba() {
        for (String other : new String[]{"luke", "jabba", "vader"}) {
            var scn = GetScenario();
            scn.StartGame();
            var site = scn.GetDSStartingLocation();
            scn.MoveCardsToLocation(site, scn.GetLSCard("card"), other.equals("luke") ? scn.GetLSCard(other) : scn.GetDSCard(other));
            assertEquals(other, other.equals("vader") ? 0 : 5,
                    scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSCard("card")), VirtualTableScenario.epsilon);
        }
    }
}
