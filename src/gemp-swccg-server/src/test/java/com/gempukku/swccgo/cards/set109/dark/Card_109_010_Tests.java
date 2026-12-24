package com.gempukku.swccgo.cards.set109.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_109_010_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("red2", "2_70");
                    put("wedge", "2_23");
                    put("xwing", "1_146");
                    put("corvette", "1_140");
                }},
                new HashMap<>() {{
                    put("punishing", "109_10");
                    put("kessel", "1_288");
                    put("devastator", "1_301");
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
    public void DengarInPunishingOneStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("punishing").getBlueprint();

        assertEquals("Dengar In Punishing One", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.ENHANCED_CLOUD_CITY, card.getExpansionSet());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(5, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(5, card.getManeuver(), scn.epsilon);
        assertEquals(3, card.getHyperspeed(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.CORELLIAN_JM_5000);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.PREMIUM);
            add(Icon.STARSHIP);
            add(Icon.INDEPENDENT);
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.PUNISHING_ONE);
        }});
    }

    @Test
    public void DengarInPunishingOneHasPermanentPilotWithAbilityOfTwoWhoAddsTwoToPower() {
        var scn = GetScenario();
        var punishing = scn.GetDSCard("punishing");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(dsLocation, punishing);
        assertEquals(2, scn.GetDSAbilityAtLocation(dsLocation));
        assertEquals(4, scn.GetPower(punishing));
    }

    @Test
    public void DengarInPunishingOneAddsOneToTotalBattleDestinyForEachOpponentsStarshipPresent() {
        var scn = GetScenario();
        //two starships of opponent's: 3 + 2
        var xwing = scn.GetLSCard("xwing");
        var corvette = scn.GetLSCard("corvette");
        var punishing = scn.GetDSCard("punishing");
        var devastator = scn.GetDSCard("devastator");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(dsLocation, punishing, devastator, xwing, corvette);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(dsLocation);
        scn.PassAllResponses();
        scn.PrepareDSDestiny(3);
        scn.SkipToEndOfPowerSegment(true);
        assertEquals(3 + 2, scn.GetDSTotalDestiny());
    }

    @Test
    public void DengarInPunishingOneCancelsImmunityToAttritionOfOpponentsStarshipsHereOnly() {
        var scn = GetScenario();
        //test1: at another system it keeps its immunity
        //test2: not here
        var red2 = scn.GetLSCard("red2");
        var wedge = scn.GetLSCard("wedge");
        var punishing = scn.GetDSCard("punishing");
        var kessel = scn.GetDSCard("kessel");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(dsLocation, punishing);
        scn.MoveCardsToLocation(kessel, red2);
        scn.BoardAsPilot(red2, wedge);
        assertTrue(scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), red2) > 0); //test1
        scn.MoveCardsToLocation(dsLocation, red2);
        assertEquals(0, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), red2), scn.epsilon); //test2
    }
}
