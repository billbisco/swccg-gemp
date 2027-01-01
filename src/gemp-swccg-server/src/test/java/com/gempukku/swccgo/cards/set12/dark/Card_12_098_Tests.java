package com.gempukku.swccgo.cards.set12.dark;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Baskol Yeesrim */
public class Card_12_098_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("palp", "12_28"); // Senator Palpatine
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("senate", "12_167"); // Coruscant: Galactic Senate
                    put("aks", "12_97"); // Aks Moe
                    put("naboo", "12_169"); // Naboo (Dark)
                    put("swamp", "12_171"); // Naboo: Swamp
                    put("tie", "1_304"); // TIE Fighter
                    put("pilot", "1_180"); // Imperial Pilot
                    put("t", "1_194"); // Stormtrooper
                    put("card", "12_98"); // Baskol Yeesrim
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void BaskolYeesrimStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Baskol Yeesrim", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getPower(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getAbility(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(5, card.getForfeit(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
            add(Icon.REPUBLIC);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SENATOR);
        }});
    }

    /** Baskol Yeesrim (politics 2) at the Galactic Senate; the Naboo system and the Naboo swamp are controlled. */
    private VirtualTableScenario GetSenate(boolean majority) {
        var scn = GetScenario();
        scn.StartGame();
        for (String place : new String[]{"senate", "naboo", "swamp"})
            scn.MoveLocationToTable(scn.GetDSCard(place));
        scn.MoveCardsToLocation(scn.GetDSCard("senate"), scn.GetDSCard("card"));
        if (!majority)
            scn.MoveCardsToLocation(scn.GetDSCard("senate"), scn.GetLSCard("palp"));
        scn.MoveCardsToLocation(scn.GetDSCard("naboo"), scn.GetDSCard("tie"));
        scn.BoardAsPilot(scn.GetDSCard("tie"), scn.GetDSCard("pilot"));
        scn.MoveCardsToLocation(scn.GetDSCard("swamp"), scn.GetDSCard("t"));
        scn.SkipToPhase(Phase.CONTROL);
        return scn;
    }

    @Test
    public void BaskolYeesrimHasABlockadeAgenda() {
        var scn = GetSenate(true);
        assertTrue(Filters.blockade_agenda.accepts(scn.game(), scn.GetDSCard("card")));
    }

    @Test
    public void BaskolYeesrimOpponentLosesOneForceForEachNabooLocationYouControl() {
        var scn = GetSenate(true);
        int life = scn.GetLSLifeForceRemaining();
        scn.DSUseCardAction(scn.GetDSCard("card"));
        scn.PassAllResponses();
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(life - 2, scn.GetLSLifeForceRemaining());
        assertFalse(scn.AwaitingLSForceLossPayment());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }

    @Test
    public void BaskolYeesrimNeedsASenateMajority() {
        var scn = GetSenate(false);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }
}
