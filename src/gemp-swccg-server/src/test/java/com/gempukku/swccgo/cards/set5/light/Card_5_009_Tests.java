package com.gempukku.swccgo.cards.set5.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Treva Horme */
public class Card_5_009_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("interrupt", "4_62"); // This Is More Like It
                    put("luke", "1_19"); // Luke Skywalker
                    put("card", "5_9"); // Treva Horme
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
    public void TrevaHormeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Treva Horme", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        assertEquals(Species.LUTRILLIAN, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.CLOUD_CITY);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
        }});
    }
    private VirtualTableScenario Sell(int opponentsForce) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.ACTIVATE);
        scn.MoveCardsToLSHand(scn.GetLSCard("interrupt"), scn.GetLSCard("luke"));
        scn.DrainDSForcePileTo(0);
        if (opponentsForce > 0) scn.EnsureDSForcePile(opponentsForce);
        scn.SkipToPhase(Phase.CONTROL);
        scn.LSUseCardAction(scn.GetLSCard("card"));
        scn.PassAllResponses();
        return scn;
    }
    @Test
    public void TrevaHormeSellsInterruptAndOpponentMayChooseItsDestinyForX() {
        var scn = Sell(5);
        int own = scn.GetLSForcePileCount();
        scn.DSChoose("3");
        scn.PassAllResponses();
        assertEquals(2, scn.GetDSForcePileCount());
        assertEquals(own + 3, scn.GetLSForcePileCount());
        assertTrue(scn.GetDSUsedPile().contains(scn.GetLSCard("interrupt")));
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
    }
    @Test
    public void TrevaHormeSellsInterruptAndOpponentMayChooseEntireForcePileForX() {
        var scn = Sell(5);
        int own = scn.GetLSForcePileCount();
        scn.DSChoose("5");
        scn.PassAllResponses();
        assertEquals(0, scn.GetDSForcePileCount());
        assertEquals(own + 5, scn.GetLSForcePileCount());
    }
    @Test
    public void TrevaHormeTakesEntireForcePileIfLessThanDestiny() {
        var scn = Sell(2);
        assertEquals(0, scn.GetDSForcePileCount());
        assertTrue(scn.GetDSUsedPile().contains(scn.GetLSCard("interrupt")));
    }
}
