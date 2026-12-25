package com.gempukku.swccgo.cards.set4.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/** Executor: Holotheatre */
public class Card_4_161_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("card", "4_161"); // Executor: Holotheatre
                    put("vader", "1_168"); // Darth Vader
                    put("emperor", "9_109"); // Emperor Palpatine
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ExecutorHolotheatreStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Executor: Holotheatre", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(0, scn.GetLSIconsOnLocation(scn.GetDSCard("card")));
        assertEquals(1, scn.GetDSIconsOnLocation(scn.GetDSCard("card")));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERIOR_SITE);
            add(Icon.MOBILE);
            add(Icon.STARSHIP_SITE);
            add(Icon.SCOMP_LINK);
            add(Icon.DARK_FORCE);
            add(Icon.DAGOBAH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Dark Side's Force generation at the location with the given cards at Marketplace. */
    private float GetForceGeneration(VirtualTableScenario scn, PhysicalCardImpl... cards) {
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), cards);
        return scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), scn.GetDSCard("card"), scn.DS);
    }

    @Test
    public void ExecutorHolotheatreGeneratesOneForceWithoutVaderOrEmperorOnTable() {
        var scn = GetScenario();
        scn.StartGame();
        assertEquals(1, GetForceGeneration(scn), scn.epsilon);
    }

    @Test
    public void ExecutorHolotheatreAddsOneToForceGenerationWithVaderOnTable() {
        var scn = GetScenario();
        scn.StartGame();
        assertEquals(1 + 1, GetForceGeneration(scn, scn.GetDSCard("vader")), scn.epsilon);
    }

    @Test
    public void ExecutorHolotheatreAddsOneToForceGenerationWithEmperorOnTable() {
        var scn = GetScenario();
        scn.StartGame();
        assertEquals(1 + 1, GetForceGeneration(scn, scn.GetDSCard("emperor")), scn.epsilon);
    }

    @Test
    public void ExecutorHolotheatreAddsTwoToForceGenerationWithVaderAndEmperorOnTable() {
        var scn = GetScenario();
        scn.StartGame();
        assertEquals(1 + 2, GetForceGeneration(scn, scn.GetDSCard("vader"), scn.GetDSCard("emperor")), scn.epsilon);
    }

    @Test
    public void ExecutorHolotheatreAddsOneToLightSidesForceDrainHere() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSCard("card"), scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(scn.GetDSCard("card"));
        scn.PassForceDrainStartResponses();
        assertEquals(1 + 1, scn.GetForceDrainTotal());
    }
}
