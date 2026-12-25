package com.gempukku.swccgo.cards.set7.dark;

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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Lobel */
public class Card_7_186_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("leia", "1_17"); // Leia Organa
                    put("nabrun", "1_97"); // Nabrun Leids
                }},
                new HashMap<>() {{
                    put("card", "7_186"); // Lobel
                    put("vader", "1_168"); // Darth Vader
                    put("cantina", "1_290"); // Tatooine: Cantina
                    put("helrot", "1_243"); // Elis Helrot
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void LobelStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Lobel", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void LobelSubtractsTwoFromForfeitOfOpponentsPilotsAtSameSite() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"), scn.GetDSCard("vader"), scn.GetLSCard("luke"), scn.GetLSCard("leia"));
        assertEquals(5, scn.GetForfeit(scn.GetLSCard("luke")));
        assertEquals(6, scn.GetForfeit(scn.GetLSCard("leia")));
        assertEquals(8, scn.GetForfeit(scn.GetDSCard("vader")));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        assertEquals(7, scn.GetForfeit(scn.GetLSCard("luke")));
    }

    private VirtualTableScenario GetSites(boolean lobel) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("cantina"));
        assertTrue(scn.IsAdjacentTo(scn.GetDSStartingLocation(), scn.GetDSCard("cantina")));
        if (lobel) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        scn.MoveCardsToLSHand(scn.GetLSCard("nabrun"));
        scn.MoveCardsToDSHand(scn.GetDSCard("helrot"));
        return scn;
    }

    @Test
    public void LobelStopsNabrunLeidsMovingCharactersFromAdjacentSite() {
        for (boolean lobel : new boolean[]{true, false}) {
            var scn = GetSites(lobel);
            scn.MoveCardsToLocation(scn.GetDSCard("cantina"), scn.GetLSCard("luke"));
            scn.SkipToLSTurn(Phase.CONTROL);
            assertEquals(!lobel, scn.LSCardPlayAvailable(scn.GetLSCard("nabrun")));
        }
    }

    @Test
    public void LobelStopsNabrunLeidsMovingCharactersToSameOrAdjacentSite() {
        for (boolean lobel : new boolean[]{true, false}) {
            var scn = GetSites(lobel);
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
            scn.SkipToLSTurn(Phase.CONTROL);
            assertEquals(!lobel, scn.LSCardPlayAvailable(scn.GetLSCard("nabrun")));
        }
    }

    @Test
    public void LobelStopsYourOwnElisHelrotToo() {
        for (boolean lobel : new boolean[]{true, false}) {
            var scn = GetSites(lobel);
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
            scn.SkipToPhase(Phase.CONTROL);
            assertEquals(!lobel, scn.DSCardPlayAvailable(scn.GetDSCard("helrot")));
        }
    }
}
