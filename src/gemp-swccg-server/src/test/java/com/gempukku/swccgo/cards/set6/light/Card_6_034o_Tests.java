package com.gempukku.swccgo.cards.set6.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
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
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Rayc Ryjerd */
public class Card_6_034o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "6_34o"); // Rayc Ryjerd
                    put("falcon", "1_143"); // Millennium Falcon
                    put("speeder", "3_69"); // Snowspeeder
                    put("pilot", "1_27"); // Rebel Pilot
                }},
                new HashMap<>() {{
                    put("roll", "1_270"); // Tallon Roll
                    put("tie", "1_304"); // TIE Fighter
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void RaycRyjerdStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Rayc Ryjerd", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.JABBAS_PALACE);
            add(Icon.PILOT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SMUGGLER);
        }});
        assertTrue(card.hasPersona(Persona.RAYC));
    }

    @Test
    public void RaycRyjerdAddsTwoToPowerOfStarshipHePilots() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var falcon = scn.GetLSCard("falcon");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, falcon);
        scn.BoardAsPilot(falcon, card);
        assertEquals(3 + 2, scn.GetPower(falcon));
    }

    @Test
    public void RaycRyjerdAddsNoPowerToVehicle() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var speeder = scn.GetLSCard("speeder");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, speeder);
        scn.BoardAsPilot(speeder, card);
        assertEquals(3, scn.GetPower(speeder));
    }

    @Test
    public void RaycRyjerdStarfighterHePilotsIsImmuneToTallonRoll() {
        var scn = GetScenario();


        assertFalse(TallonRollIsPlayable(scn, "card"));
    }

    @Test
    public void RaycRyjerdStarfighterOfAnotherPilotIsNotImmuneToTallonRoll() {
        var scn = GetScenario();


        assertTrue(TallonRollIsPlayable(scn, "pilot"));
    }

    @Test
    public void RaycRyjerdStarfighterHePilotsIsNotLostToAsteroidSectorDrawnForAsteroidDestiny() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var dsSite = scn.GetDSStartingLocation();

        var falconPiloted = scn.GetLSCard("falcon");
        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, falconPiloted);
        assertFalse(scn.game().getModifiersQuerying().notImmediatelyLostIfAsteroidSectorDrawnForAsteroidDestiny(scn.gameState(), falconPiloted));
        scn.BoardAsPilot(falconPiloted, card);
        assertTrue(scn.game().getModifiersQuerying().notImmediatelyLostIfAsteroidSectorDrawnForAsteroidDestiny(scn.gameState(), falconPiloted));
    }

    private boolean TallonRollIsPlayable(VirtualTableScenario scn, String pilotName) {
        var falcon = scn.GetLSCard("falcon");
        var roll = scn.GetDSCard("roll");
        var dsSite = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, falcon, scn.GetDSCard("tie"));
        scn.BoardAsPilot(falcon, scn.GetLSCard(pilotName));
        scn.MoveCardsToDSHand(roll);
        scn.SkipToPhase(Phase.CONTROL);
        return scn.DSCardPlayAvailable(roll);
    }
}
