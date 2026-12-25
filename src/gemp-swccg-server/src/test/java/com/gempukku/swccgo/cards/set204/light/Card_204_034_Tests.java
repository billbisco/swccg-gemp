package com.gempukku.swccgo.cards.set204.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/** Stolen First Order TIE Fighter */
public class Card_204_034_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "204_34"); // Stolen First Order TIE Fighter
                    put("poe", "204_8"); // Poe Dameron
                    put("finn", "204_6"); // Finn
                    put("spy", "227_21"); // Luthen Rael
                    put("kessel", "1_126"); // Kessel
                }},
                new HashMap<>() {{
                    put("corulag", "1_288"); // Kessel
                    put("tie", "1_304"); // TIE Fighter
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void StolenFirstOrderTieFighterStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Stolen First Order TIE Fighter", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(4, card.getManeuver(), scn.epsilon);
        assertEquals(3, card.getHyperspeed(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals(1, card.getPilotCapacity());
        assertEquals(1, card.getPassengerCapacity());
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.EPISODE_VII);
            add(Icon.NAV_COMPUTER);
            add(Icon.RESISTANCE);
            add(Icon.VIRTUAL_SET_4);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.TIE_SF);
        }});
    }

    @Test
    public void StolenFirstOrderTieFighterDeploysFreeToOpponentsSystem() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("corulag"));
        assertEquals(2, scn.GetDeployCost(scn.GetLSCard("card")));
        assertEquals(0, scn.game().getModifiersQuerying().getDeployCost(scn.gameState(), scn.GetLSCard("card"), scn.GetLSCard("card"), scn.GetDSCard("corulag"), false, null, false, 0, null, false), VirtualTableScenario.epsilon);
    }

    @Test
    public void StolenFirstOrderTieFighterManeuverIsTwoMoreWhilePoePiloting() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("kessel"));
        scn.MoveCardsToLocation(scn.GetLSCard("kessel"), scn.GetLSCard("card"));
        scn.BoardAsPilot(scn.GetLSCard("card"), scn.GetLSCard("spy"));
        assertEquals(4, scn.GetDefense(scn.GetLSCard("card")));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("spy"));
        scn.BoardAsPilot(scn.GetLSCard("card"), scn.GetLSCard("poe"));
        assertEquals(6, scn.GetDefense(scn.GetLSCard("card")));
    }

    @Test
    public void StolenFirstOrderTieFighterAppliesAbilityOfFinnAsPassengerTowardBattleDestiny() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("kessel"));
        scn.MoveCardsToLocation(scn.GetLSCard("kessel"), scn.GetLSCard("card"), scn.GetDSCard("tie"));
        scn.BoardAsPilot(scn.GetLSCard("card"), scn.GetLSCard("poe"));
        scn.BoardAsPassenger(scn.GetLSCard("card"), scn.GetLSCard("finn"));
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetLSCard("kessel"));
        assertEquals(2, scn.GetLSBattleDestinyCount()); // one for ability 2 + 3 and one that Poe adds
    }
}
