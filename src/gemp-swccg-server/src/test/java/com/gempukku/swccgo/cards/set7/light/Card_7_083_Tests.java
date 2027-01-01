package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_7_083_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "7_83");
                    put("slip", "2_47");
                    put("luke", "1_19");
                    put("wedge", "2_23");
                    put("biggs", "1_3");
                    put("corvette", "1_140");
                    put("tatooine", "1_127");
                }},
                new HashMap<>() {{
                    put("tie", "1_304");
                    put("tie2", "1_303");
                    put("tie3", "1_304");
                    put("star", "1_302");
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
    public void AntillesManeuverStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Antilles Maneuver", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(Rarity.C, card.getRarity());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void AntillesManeuverTakesCorellianSlipIntoHandFromReserveDeck() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertEquals(1, scn.LSGetSelectableCount());
        scn.LSChooseCard(scn.GetLSCard("slip"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("slip"));
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetLSCard("card"));
    }

    /** Luke and the given pilot aboard a Corellian Corvette battle two starfighters and a Star Destroyer. */
    private VirtualTableScenario Battle(String pilot) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("corvette"), scn.GetDSCard("tie"), scn.GetDSCard("tie2"), scn.GetDSCard("star"));
        scn.BoardAsPilot(scn.GetLSCard("corvette"), scn.GetLSCard("luke"), scn.GetLSCard(pilot));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetLSCard("tatooine"));
        return scn;
    }

    @Test
    public void AntillesManeuverExcludesOpponentsStarfighterWhileLukeAndWedgeAreInBattle() {
        var scn = Battle("wedge");
        scn.LSPlayCard(scn.GetLSCard("card"), "Exclude");
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetDSCard("tie"), scn.GetDSCard("tie2")));
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetDSCard("star")));
        scn.LSChooseCard(scn.GetDSCard("tie2"));
        scn.PassAllResponses();
        assertFalse(scn.IsParticipatingInBattle(scn.GetDSCard("tie2")));
        assertTrue(scn.IsParticipatingInBattle(scn.GetDSCard("tie"), scn.GetDSCard("star")));
    }

    @Test
    public void AntillesManeuverMayNotExcludeStarfighterInCargoBay() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("corvette"), scn.GetDSCard("star"), scn.GetDSCard("tie"), scn.GetDSCard("tie3"));
        scn.BoardAsVehicle(scn.GetDSCard("star"), scn.GetDSCard("tie2"));
        scn.BoardAsPilot(scn.GetLSCard("corvette"), scn.GetLSCard("luke"), scn.GetLSCard("wedge"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetLSCard("tatooine"));
        scn.LSPlayCard(scn.GetLSCard("card"), "Exclude");
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetDSCard("tie"), scn.GetDSCard("tie3")));
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetDSCard("tie2")));
    }

    @Test
    public void AntillesManeuverRequiresBothLukeAndWedgeInBattle() {
        var scn = Battle("biggs");
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("card"), "Exclude"));
    }
}
