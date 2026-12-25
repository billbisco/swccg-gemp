package com.gempukku.swccgo.cards.set4.dark;

import com.gempukku.swccgo.common.CardSubtype;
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
import java.util.List;

import static org.junit.Assert.assertEquals;

/** ''Executor'': Holotheatre */
public class Card_4_161o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("card", "4_161o"); // Executor: Holotheatre
                    put("vader", "1_168"); // Darth Vader
                    put("emperor", "15_160"); // Emperor
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ExecutorHolotheatrePrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Executor: Holotheatre", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.INTERIOR_SITE);
            add(Icon.MOBILE);
            add(Icon.STARSHIP_SITE);
            add(Icon.SCOMP_LINK);
            add(Icon.DAGOBAH);
        }});
        assertEquals(List.of(1, 0), List.of(card.getIconCount(Icon.DARK_FORCE), card.getIconCount(Icon.LIGHT_FORCE)));
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private float GetDarkForceGeneration(boolean holotheatre, String... characters) {
        var scn = GetScenario();
        scn.StartGame();
        if (holotheatre) scn.MoveLocationToTable(scn.GetDSCard("card"));
        for (String character : characters) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard(character));
        scn.SkipToPhase(Phase.CONTROL);
        return scn.game().getModifiersQuerying().getTotalForceGeneration(scn.gameState(), scn.DS);
    }

    private float GetForceGeneratedHere(String... characters) {
        return GetDarkForceGeneration(true, characters) - GetDarkForceGeneration(false, characters);
    }

    @Test
    public void ExecutorHolotheatrePrintedAddsOneToYourForceGenerationHereForVaderOrEmperorAndTwoForBoth() {
        assertEquals(1, GetForceGeneratedHere(), 0.001);
        assertEquals(1 + 1, GetForceGeneratedHere("vader"), 0.001);
        assertEquals(1 + 1, GetForceGeneratedHere("emperor"), 0.001);
        assertEquals(1 + 2, GetForceGeneratedHere("vader", "emperor"), 0.001);
    }

    @Test
    public void ExecutorHolotheatrePrintedAddsOneToLightSideForceDrain() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSCard("card"), scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(scn.GetDSCard("card"));
        scn.PassAllResponsesUntil("Choose Force to lose");
        assertEquals(1 + 1, scn.GetForceDrainTotal());
    }
}
