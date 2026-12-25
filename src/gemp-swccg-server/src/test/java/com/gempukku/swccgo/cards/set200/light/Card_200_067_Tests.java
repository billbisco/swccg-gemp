package com.gempukku.swccgo.cards.set200.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Persona;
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

public class Card_200_067_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("wedge", "200_67");
                    put("yavin", "1_135");
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("stinger", "10_49");
                    put("fighter", "1_304");
                    put("fighter2", "1_304");
                    put("comewith", "2_118");
                    put("roll", "1_270");
                }},
                20,
                20,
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
    public void WedgeInRedSquadron1StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("wedge").getBlueprint();

        assertEquals("Wedge In Red Squadron 1", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(6, card.getPower(), scn.epsilon);
        assertEquals(5, card.getManeuver(), scn.epsilon);
        assertEquals(5, card.getHyperspeed(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_0);
            add(Icon.STARSHIP);
            add(Icon.NAV_COMPUTER);
            add(Icon.PILOT);
            add(Icon.SCOMP_LINK);
            add(Icon.DEATH_STAR_II);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.RED_SQUADRON);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.X_WING);
        }});
        assertTrue(card.hasPersona(Persona.RED_2));
    }

    @Test
    public void WedgeInRedSquadron1PermanentPilotIsWedgeWithAbilityOfThree() {
        var scn = GetScenario();
        var wedge = scn.GetLSCard("wedge");
        var yavin = scn.GetLSCard("yavin");

        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveCardsToLocation(yavin, wedge);
        assertEquals(3, scn.GetLSAbilityAtLocation(yavin));
        assertTrue(Filters.hasPermanentAboard(Filters.persona(Persona.WEDGE)).accepts(scn.game(), wedge));
        assertEquals(4, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), wedge), scn.epsilon);
    }

    @Test
    public void WedgeInRedSquadron1AddsDestinyToPowerOrAttritionAgainstIndependentStarship() {
        var scn = GetScenario();
        var wedge = scn.GetLSCard("wedge");
        var yavin = scn.GetLSCard("yavin");
        var stinger = scn.GetDSCard("stinger");

        //test1: to total power; test2: to attrition; test3: against another starship
        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveCardsToLocation(yavin, wedge, stinger);
        scn.LSStartBattleAndSkipToWeaponsSegment(yavin);
        int power = scn.GetLSTotalPower();
        assertTrue(scn.LSCardActionAvailable(wedge, "Add one destiny to attrition")); //test2
        scn.PrepareLSDestiny(5);
        scn.LSUseCardAction(wedge, "Add one destiny to total power");
        scn.SkipToDamageSegment(false);
        scn.PassAllResponses();
        assertEquals(power + 5 - scn.GetPower(stinger), scn.GetUnpaidDSBattleDamage()); //test1
    }

    @Test
    public void WedgeInRedSquadron1DoesNotAddDestinyAgainstOtherStarship() {
        var scn = GetScenario();
        var wedge = scn.GetLSCard("wedge");
        var yavin = scn.GetLSCard("yavin");
        var fighter = scn.GetDSCard("fighter");

        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveCardsToLocation(yavin, wedge, fighter);
        scn.LSStartBattleAndSkipToWeaponsSegment(yavin);
        assertFalse(scn.LSCardActionAvailable(wedge));
    }

    @Test
    public void WedgeInRedSquadron1ImmuneToComeWithMeAndTallonRoll() {
        var scn = GetScenario();
        var wedge = scn.GetLSCard("wedge");
        var yavin = scn.GetLSCard("yavin");
        var xwing = scn.GetLSCard("xwing");
        var fighter = scn.GetDSCard("fighter");
        var comewith = scn.GetDSCard("comewith");
        var roll = scn.GetDSCard("roll");

        //test1: X-wing may be targeted; test2: not Wedge
        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveCardsToLocation(yavin, wedge, xwing, fighter);
        scn.MoveCardsToDSHand(comewith, roll);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(comewith);
        assertTrue(scn.DSHasCardChoiceAvailable(xwing)); //test1
        assertTrue(scn.DSHasCardChoiceNotAvailable(wedge)); //test2
        scn.DSChooseCard(xwing);
        scn.PassAllResponses();
        scn.SkipToPhase(Phase.MOVE);
        scn.DSPlayCard(roll);
        assertTrue(scn.DSHasCardChoiceNotAvailable(wedge)); //test2
    }
}
