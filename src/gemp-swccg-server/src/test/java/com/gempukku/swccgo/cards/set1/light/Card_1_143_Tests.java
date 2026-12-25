package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static org.junit.Assert.assertEquals;

/** Millennium Falcon */
public class Card_1_143_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "1_143"); // Millennium Falcon
                    put("han", "1_11"); // Han Solo
                    put("chewie", "2_3"); // Chewbacca
                    put("lando", "5_5"); // Lando Calrissian
                    put("pilot", "1_27"); // Rebel Pilot
                    put("yavin", "1_135"); // Yavin 4
                }},
                new HashMap<>() {{
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void MillenniumFalconStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Millennium Falcon", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(4, card.getManeuver(), scn.epsilon);
        assertEquals(6, card.getHyperspeed(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SHIP_DOCKING_CAPABILITY);
        }});
        assertEquals(2, card.getPilotCapacity());
        assertEquals(2, card.getPassengerCapacity());
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
        add(Persona.FALCON);
        }});
    }

    @Test
    public void MillenniumFalconIsImmuneToAttritionLessThanFiveOnlyIfHanChewieOrLandoPiloting() {
        var scn = GetScenario();
        for (String name : List.of("han", "chewie", "lando", "pilot")) {
            scn = GetScenario();
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetLSCard("yavin"));
            scn.MoveCardsToLocation(scn.GetLSCard("yavin"), scn.GetLSCard("card"));
            scn.BoardAsPilot(scn.GetLSCard("card"), scn.GetLSCard(name));
            assertEquals(name.equals("pilot") ? 0 : 5, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSCard("card")), scn.epsilon);
        }
    }

    @Test
    public void MillenniumFalconIsNotImmuneToAttritionIfHanIsAboardAsPassenger() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("yavin"));
        scn.MoveCardsToLocation(scn.GetLSCard("yavin"), scn.GetLSCard("card"));
        scn.BoardAsPilot(scn.GetLSCard("card"), scn.GetLSCard("pilot"));
        scn.BoardAsPassenger(scn.GetLSCard("card"), scn.GetLSCard("han"));
        assertEquals(0, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSCard("card")), scn.epsilon);
    }
}
