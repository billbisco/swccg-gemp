package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

public class Card_3_005_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("hobbie", "3_5");
                    put("biggs", "1_3");
                    put("rogue", "7_154");
                    put("other", "3_69");
                    put("corvette", "1_140");
                    put("tatooine", "1_127");
                }},
                new HashMap<>() {{
                    put("devastator", "1_302");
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
    public void DerekHobbieKlivianStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("hobbie").getBlueprint();

        assertEquals("Derek 'Hobbie' Klivian", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.HOTH, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.HOTH);
            add(Icon.REBEL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ROGUE_SQUADRON);
        }});
    }

    private float GetPower(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getPower(scn.gameState(), card);
    }

    @Test
    public void DerekHobbieKlivianIsPowerPlusTwoAtSameSiteAsBiggs() {
        var scn = GetScenario();
        var hobbie = scn.GetLSCard("hobbie");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), hobbie, scn.GetLSCard("biggs"));
        assertEquals(4, GetPower(scn, hobbie), scn.epsilon);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("biggs"));
        assertEquals(2, GetPower(scn, hobbie), scn.epsilon);
    }

    @Test
    public void DerekHobbieKlivianAddsTwoToPowerHePilotsOrThreeWithStarDestroyer() {
        for (boolean starDestroyer : new boolean[]{false, true}) {
            var scn = GetScenario();
            var system = scn.GetLSCard("tatooine");
            scn.StartGame();
            scn.MoveLocationToTable(system);
            scn.MoveCardsToLocation(system, scn.GetLSCard("corvette"));
            if (starDestroyer)
                scn.MoveCardsToLocation(system, scn.GetDSCard("devastator"));
            scn.BoardAsPilot(scn.GetLSCard("corvette"), scn.GetLSCard("hobbie"));
            assertEquals(starDestroyer ? 8 : 7, GetPower(scn, scn.GetLSCard("corvette")), scn.epsilon);
        }
    }

    @Test
    public void DerekHobbieKlivianAddsTwoToManeuverOnlyOfRogueFour() {
        for (String vehicle : new String[]{"rogue", "other"}) {
            var scn = GetScenario();
            var card = scn.GetLSCard(vehicle);
            scn.StartGame();
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), card);
            scn.BoardAsPilot(card, scn.GetLSCard("hobbie"));
            assertEquals(card.getBlueprint().getManeuver() + (vehicle.equals("rogue") ? 2 : 0), scn.game().getModifiersQuerying().getManeuver(scn.gameState(), card), scn.epsilon);
        }
    }
}
