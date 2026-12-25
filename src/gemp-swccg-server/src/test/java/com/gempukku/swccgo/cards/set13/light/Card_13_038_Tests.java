package com.gempukku.swccgo.cards.set13.light;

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
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Planetary Defenses */
public class Card_13_038_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "13_38"); // Planetary Defenses
                    put("fear", "13_5"); // An Unusual Amount Of Fear
                    put("cantina", "1_128"); // Tatooine: Cantina
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("bombs", "4_179"); // Proton Bombs
                    put("bomber", "4_173"); // TIE Bomber
                    put("tatooine", "1_289"); // Tatooine
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void PlanetaryDefensesStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Planetary Defenses", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEFENSIVE_SHIELD);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEFENSIVE_SHIELD);
            add(Icon.REFLECTIONS_III);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void PlanetaryDefensesPlaysOnlyOnInteriorSite() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("cantina"));
        scn.MoveCardsToSideOfTable(scn.GetLSCard("fear"));
        scn.StackCardsFaceDownOn(scn.GetLSCard("fear"), scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(scn.GetLSCard("fear"), "Defensive Shield");
        scn.LSChooseCard(scn.GetLSCard("card"));
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetLSCard("cantina"), scn.GetLSStartingLocation()));
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetDSStartingLocation()));
        scn.LSChooseCard(scn.GetLSCard("cantina"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("cantina"), scn.GetLSCard("card")));
    }

    /** The TIE Bomber with Proton Bombs is at Tatooine while Dark Side drains there; returns whether the bombs may target Cantina. */
    private boolean MayBombCantina(boolean shielded) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveLocationToTable(scn.GetLSCard("cantina"));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("bomber"));
        scn.AttachCardsTo(scn.GetDSCard("bomber"), scn.GetDSCard("bombs"));
        if (shielded) scn.AttachCardsTo(scn.GetLSCard("cantina"), scn.GetLSCard("card"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(3);
        scn.DSForceDrainAt(scn.GetDSCard("tatooine"));
        scn.LSPass();
        return scn.ActionAvailable(scn.DS, scn.GetDSCard("bombs"), "");
    }

    @Test
    public void PlanetaryDefensesProtectsLocationFromProtonBombs() {
        assertTrue(MayBombCantina(false));
        assertFalse(MayBombCantina(true));
    }
}
