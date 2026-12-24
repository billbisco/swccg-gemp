package com.gempukku.swccgo.cards.set9.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_9_072_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("green", "9_72");
                    put("tycho", "9_30");
                    put("wedge", "2_23");
                }},
                new HashMap<>() {{
                    put("slave", "200_130");
                    put("virago", "10_54");
                    put("endor", "8_157");
                    put("deathstar", "9_142");
                    put("shaft", "9_144");
                    put("kessel", "1_288");
                    put("tatooine", "1_289");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void GreenSquadron3StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("green").getBlueprint();

        assertEquals("Green Squadron 3", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(5, card.getManeuver(), scn.epsilon);
        assertEquals(4, card.getHyperspeed(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.A_WING);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.STARSHIP);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GREEN_SQUADRON);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.GREEN_SQUADRON_3);
        }});
    }

    @Test
    public void GreenSquadron3HasRoomForOnePilot() {
        var scn = GetScenario();
        //test1: a pilot may deploy aboard
        //test2: a second one may not
        var green = scn.GetLSCard("green");
        var tycho = scn.GetLSCard("tycho");
        var wedge = scn.GetLSCard("wedge");
        var tatooine = scn.GetDSCard("tatooine");

        scn.StartGame();
        scn.MoveCardsToLSHand(tycho, wedge);
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, green);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(10);
        scn.LSDeployCard(tycho);
        scn.LSChooseCard(green);
        scn.PassAllResponses();
        assertTrue(scn.IsAboardAsPilot(green, tycho)); //test1
        scn.DSPass();
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        scn.LSDeployCard(wedge);
        assertFalse(scn.LSHasCardChoiceAvailable(green)); //test2
    }

    @Test
    public void GreenSquadron3PowerIsOneLessWhileOpponentHasStarfighterPresentWithHigherManeuver() {
        var scn = GetScenario();
        //test1: equal maneuver changes nothing
        //test2: a faster starfighter elsewhere changes nothing
        //test3: a faster starfighter present: power -1
        var green = scn.GetLSCard("green");
        var wedge = scn.GetLSCard("wedge");
        var slave = scn.GetDSCard("slave");
        var virago = scn.GetDSCard("virago");
        var kessel = scn.GetDSCard("kessel");
        var tatooine = scn.GetDSCard("tatooine");

        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, green);
        scn.BoardAsPilot(green, wedge);
        int power = scn.GetPower(green);
        scn.MoveCardsToLocation(tatooine, virago);
        assertEquals(5, scn.GetManeuver(green));
        assertEquals(5, scn.GetManeuver(virago));
        assertEquals(power, scn.GetPower(green)); //test1
        scn.MoveCardsToLocation(kessel, slave);
        assertEquals(power, scn.GetPower(green)); //test2
        scn.MoveCardsToLocation(tatooine, slave);
        assertEquals(6, scn.GetManeuver(slave));
        assertEquals(power - 1, scn.GetPower(green)); //test3
    }

    @Test
    public void GreenSquadron3HasManeuverPlusTwoAtDeathStarIISector() {
        var scn = GetScenario();
        //test1: not at the Death Star II system
        //test2: at a sector
        var green = scn.GetLSCard("green");
        var wedge = scn.GetLSCard("wedge");
        var endor = scn.GetDSCard("endor");
        var deathstar = scn.GetDSCard("deathstar");
        var shaft = scn.GetDSCard("shaft");

        scn.StartGame();
        scn.MoveLocationToTable(endor);
        scn.MoveLocationToTable(deathstar);
        scn.MoveLocationToTable(shaft);
        scn.MoveCardsToLocation(deathstar, green);
        scn.BoardAsPilot(green, wedge);
        assertEquals(5, scn.GetManeuver(green)); //test1
        scn.MoveCardsToLocation(shaft, green);
        assertEquals(7, scn.GetManeuver(green)); //test2
    }

    private float ImmuneToAttritionLessThan(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }

    @Test
    public void GreenSquadron3IsImmuneToAttritionLessThanFourWhenTychoPiloting() {
        var scn = GetScenario();
        //test1: not with another pilot
        //test2: with Tycho
        var green = scn.GetLSCard("green");
        var tycho = scn.GetLSCard("tycho");
        var wedge = scn.GetLSCard("wedge");
        var tatooine = scn.GetDSCard("tatooine");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, green);
        scn.BoardAsPilot(green, wedge);
        assertEquals(0, ImmuneToAttritionLessThan(scn, green), scn.epsilon); //test1
        scn.MoveCardsToLSHand(wedge);
        scn.BoardAsPilot(green, tycho);
        assertEquals(4, ImmuneToAttritionLessThan(scn, green), scn.epsilon); //test2
    }
}
