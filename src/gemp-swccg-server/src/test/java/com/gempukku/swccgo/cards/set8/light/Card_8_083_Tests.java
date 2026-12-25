package com.gempukku.swccgo.cards.set8.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;

public class Card_8_083_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("bike", "8_83");
                    put("beezer", "8_4");
                    put("luke", "1_19");
                    put("perimeter", "3_56");
                }},
                new HashMap<>() {{
                    put("stormtrooper", "1_194");
                    put("north", "3_149");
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
    public void SpeederBikeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("bike").getBlueprint();

        assertEquals("Speeder Bike", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(Rarity.C, card.getRarity());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(1, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.COMBAT, card.getCardSubtype());
        assertEquals(5, card.getManeuver(), scn.epsilon);
        assertEquals(5, card.getLandspeed(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.VEHICLE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.VEHICLE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void SpeederBikeCarriesPilotOfPowerZeroAndPassengerAndMakesItselfAndScoutsAboardImmuneToAttritionLessThanFour() {
        var scn = GetScenario();
        var bike = scn.GetLSCard("bike");
        var beezer = scn.GetLSCard("beezer");
        var luke = scn.GetLSCard("luke");
        var mq = scn.game().getModifiersQuerying();

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), bike);
        //test1: unpiloted
        assertEquals(0, mq.getImmunityToAttritionLessThan(scn.gameState(), bike), scn.epsilon); //test1

        //test2: Luke pilots (he adds 3 to its power), Beezer (a scout) rides along
        scn.BoardAsPilot(bike, luke);
        scn.BoardAsPassenger(bike, beezer);
        assertEquals(0, scn.GetPower(luke)); //test2
        assertEquals(1 + 3, scn.GetPower(bike)); //test2
        assertEquals(4, mq.getImmunityToAttritionLessThan(scn.gameState(), bike), scn.epsilon); //test2
        assertEquals(4, mq.getImmunityToAttritionLessThan(scn.gameState(), beezer), scn.epsilon); //test2
        //Luke is not a scout: he has only his own immunity to attrition < 3
        assertEquals(3, mq.getImmunityToAttritionLessThan(scn.gameState(), luke), scn.epsilon); //test2
    }

    @Test
    public void SpeederBikeMovesAsReactToBattle() {
        var scn = GetScenario();
        var bike = scn.GetLSCard("bike");
        var beezer = scn.GetLSCard("beezer");
        var luke = scn.GetLSCard("luke");
        var perimeter = scn.GetLSCard("perimeter");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var north = scn.GetDSCard("north");

        scn.StartGame();
        scn.MoveLocationToTable(perimeter);
        scn.MoveLocationToTable(north);
        scn.MoveCardsToLocation(north, beezer, stormtrooper);
        scn.MoveCardsToLocation(perimeter, bike);
        scn.BoardAsPilot(bike, luke);
        scn.LSActivateForceCheat(2);
        scn.DSActivateForceCheat(1);
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(north);
        scn.LSUseCardAction(bike, "react");
        scn.LSChooseCard(north);
        scn.PassAllResponses();
        assertAtLocation(north, bike);
    }
}
