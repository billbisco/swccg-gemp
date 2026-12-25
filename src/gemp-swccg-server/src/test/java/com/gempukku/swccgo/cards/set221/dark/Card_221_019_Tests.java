package com.gempukku.swccgo.cards.set221.dark;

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

public class Card_221_019_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("ship", "221_19");
                    put("a", "10_53");
                    put("b", "10_45");
                    put("x", "1_194");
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
    public void FirstLightStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("ship").getBlueprint();

        assertEquals("First Light", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_21, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(5, card.getPower(), scn.epsilon);
        assertEquals(9, card.getArmor(), scn.epsilon);
        assertEquals(3, card.getHyperspeed(), scn.epsilon);
        assertEquals(5, card.getDeployCost(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.CAPITAL, card.getCardSubtype());
        assertEquals(3, card.getPilotCapacity());
        assertEquals(6, card.getPassengerCapacity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_21);
            add(Icon.STARSHIP);
            add(Icon.SCOMP_LINK);
            add(Icon.INDEPENDENT);
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SHIP_DOCKING_CAPABILITY);
        }});
    }

    private int GetTotalWithDestinyThree(boolean crewAboard) {
        var scn = GetScenario();
        var ship = scn.GetDSCard("ship");
        var tatooine = scn.GetDSCard("tatooine");
        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, ship, scn.GetLSCard("xwing"));
        scn.BoardAsPassenger(ship, scn.GetDSCard("x"));
        if (crewAboard)
            scn.BoardAsPilot(ship, scn.GetDSCard("a"), scn.GetDSCard("b"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.InitiateBattle(scn.DS, tatooine);
        return (int) scn.game().getModifiersQuerying().getTotalBattleDestiny(scn.gameState(), scn.DS, 3);
    }

    @Test
    public void FirstLightAddsOneToYourTotalBattleDestinyForEachGangsterAboard() {
        assertEquals(3, GetTotalWithDestinyThree(false));
        assertEquals(5, GetTotalWithDestinyThree(true));
    }

    @Test
    public void FirstLightDoesNotAddToTotalBattleDestinyElsewhere() {
        var scn = GetScenario();
        var rebel = scn.GetLSCard("rebel");
        var ship = scn.GetDSCard("ship");
        var a = scn.GetDSCard("a");
        var x = scn.GetDSCard("x");
        var tatooine = scn.GetDSCard("tatooine");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, ship);
        scn.BoardAsPilot(ship, a);
        scn.MoveCardsToLocation(dsSite, x, rebel);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(dsSite);
        assertEquals(3, scn.game().getModifiersQuerying().getTotalBattleDestiny(scn.gameState(), scn.DS, 3), scn.epsilon);
    }

    @Test
    public void FirstLightDeploysAndMovesLikeAStarfighter() {
        var scn = GetScenario();
        var ship = scn.GetDSCard("ship");
        var tatooine = scn.GetDSCard("tatooine");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, ship);
        assertEquals(5, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), ship), scn.epsilon);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.MOVE);
        scn.DSUseCardAction(ship, "Land");
        scn.DSChooseCard(dsSite);
        scn.PassAllResponses();
        assertAtLocation(dsSite, ship);
    }
}
