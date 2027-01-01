package com.gempukku.swccgo.cards.set203.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/** Bright Hope */
public class Card_203_020_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "203_20"); // Bright Hope
                    put("corvette", "1_140"); // Corellian Corvette
                    put("xwing", "1_146"); // X-wing
                    put("tatooine", "1_127"); // Tatooine
                }},
                new HashMap<>() {{
                    put("devastator", "1_301"); // Devastator
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void BrightHopeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Bright Hope", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(4, card.getArmor(), scn.epsilon);
        assertEquals(4, card.getHyperspeed(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.CAPITAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.NAV_COMPUTER);
            add(Icon.PILOT);
            add(Icon.SCOMP_LINK);
            add(Icon.STARSHIP);
            add(Icon.VIRTUAL_SET_3);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.MEDIUM_TRANSPORT);
            add(Keyword.SHIP_DOCKING_CAPABILITY);
        }});
    }

    private VirtualTableScenario GetBattle(String companion) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("card"), scn.GetLSCard(companion), scn.GetDSCard("devastator"));
        scn.BoardAsPilot(scn.GetDSCard("devastator"), scn.GetDSCard("vader"));
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.DS, scn.GetLSCard("tatooine"));
        scn.PrepareDSDestiny(5);
        scn.PrepareLSDestiny(3);
        scn.PassWeaponsSegmentActions();
        scn.SkipBattleDestinyDraws(true);
        return scn;
    }

    @Test
    public void BrightHopeMayDrawDestinyToSubtractFromOpponentsAttritionAndTotalPowerWithAnotherRebelCapitalStarship() {
        var scn = GetBattle("corvette");
        while (!(scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(scn.GetLSCard("card"))))
            scn.PlayerPass(scn.GetDecidingPlayer());
        int power = scn.GetDSTotalPower();
        float attrition = scn.game().getGameState().getBattleState().getAttritionTotal(scn.game(), VirtualTableScenario.LS);
        scn.PrepareLSDestiny(3);
        scn.LSUseCardAction(scn.GetLSCard("card"), "Reduce opponent's attrition and total power");
        while (scn.GetDSTotalPower() == power)
            scn.PlayerPass(scn.GetDecidingPlayer());
        assertEquals(power - 3, scn.GetDSTotalPower());
        assertEquals(attrition - 3, scn.game().getGameState().getBattleState().getAttritionTotal(scn.game(), VirtualTableScenario.LS), scn.epsilon);
    }

    @Test
    public void BrightHopeMayAddTwoPilotsAndSixPassengers() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("card"));
        assertEquals(2, scn.GetLSCard("card").getBlueprint().getPilotCapacity());
        assertEquals(6, scn.GetPassengerCapacity(scn.GetLSCard("card")));
        assertEquals(2, scn.GetLSAbilityAtLocation(scn.GetLSCard("tatooine")));
    }
}
