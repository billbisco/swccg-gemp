package com.gempukku.swccgo.cards.set210.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/** Ezra Bridger */
public class Card_210_014_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "210_14"); // Ezra Bridger
                    put("obiwan", "1_21"); // Obi-Wan Kenobi
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void EzraBridgerStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Ezra Bridger", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(4, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_10);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.PADAWAN);
            add(Keyword.SPY);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.EZRA);
        }});
    }

    @Test
    public void EzraBridgerPowerIsOneMoreForEachJediAndDarkJediOnTable() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"), scn.GetLSCard("luke"));
        assertEquals(2, scn.GetPower(scn.GetLSCard("card")));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("obiwan"), scn.GetDSCard("vader"));
        assertEquals(4, scn.GetPower(scn.GetLSCard("card")));
    }

    /** Dark Side's turn has just started with Ezra at Dark Side's site; Dark Side chooses. */
    private VirtualTableScenario GetChoice() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DRAW);
        scn.LSPass();
        scn.DSPass();
        scn.PassAllResponsesUntil("Choose effect");
        return scn;
    }

    @Test
    public void EzraBridgerOpponentMayReduceTheirForceGeneration() {
        var scn = GetChoice();
        float generation = scn.game().getModifiersQuerying().getTotalForceGeneration(scn.gameState(), scn.DS);
        int icons = scn.GetDSIconsOnLocation(scn.GetDSStartingLocation());
        scn.DSDecided(0);
        scn.PassAllResponses();
        assertEquals(generation - icons, scn.game().getModifiersQuerying().getTotalForceGeneration(scn.gameState(), scn.DS), VirtualTableScenario.epsilon);
    }

    @Test
    public void EzraBridgerOrLetsPlayerActivateForce() {
        var scn = GetChoice();
        int icons = scn.GetDSIconsOnLocation(scn.GetDSStartingLocation());
        int force = scn.GetLSForcePileCount();
        scn.DSDecided(1);
        scn.LSDecided(icons);
        scn.PassAllResponses();
        assertEquals(force + icons, scn.GetLSForcePileCount());
    }
}
