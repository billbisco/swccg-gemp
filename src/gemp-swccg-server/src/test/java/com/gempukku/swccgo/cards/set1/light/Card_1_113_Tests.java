package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.cards.ResponseSteps;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Surprise Assault */
public class Card_1_113_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("card", "1_113"); // Surprise Assault
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                    put("trooper", "1_194"); // Stormtrooper
                    put("atst", "3_156"); // Blizzard Scout 1
                    put("pilot", "1_180"); // Imperial Pilot
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void SurpriseAssaultStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Surprise Assault", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(3, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
        }});
    }

    /** Vader (power 6) and a stormtrooper (power 1) drain at the Marketplace: two draws against a total power of 7. */
    private VirtualTableScenario Play(int first, int second) {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetDSCard("trooper"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureLSForcePile(2);
        scn.PrepareLSDestiny(second);
        scn.PrepareLSDestiny(first);
        assertEquals(6, scn.GetPower(scn.GetDSCard("vader")));
        scn.DSForceDrainAt(site);
        ResponseSteps.passUntilOffered(scn, scn.GetLSCard("card"));
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetLSForcePileCount());
        return scn;
    }

    @Test
    public void SurpriseAssaultOpponentLosesTheDifferenceIfYourDestinyIsHigher() {
        var scn = Play(5, 4);
        int life = scn.GetDSLifeForceRemaining();
        assertTrue(scn.AwaitingDSForceLossPayment());
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(life - 2, scn.GetDSLifeForceRemaining());
    }

    @Test
    public void SurpriseAssaultYouLoseTheDifferenceIfOpponentsPowerIsHigher() {
        var scn = Play(3, 1);
        int life = scn.GetLSLifeForceRemaining();
        assertTrue(scn.AwaitingLSForceLossPayment());
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(life - 3, scn.GetLSLifeForceRemaining());
    }

    @Test
    public void SurpriseAssaultNobodyLosesForceIfTheTotalsAreEqual() {
        var scn = Play(4, 3);
        assertTrue(scn.AwaitingLSControlPhaseActions());
    }
}
