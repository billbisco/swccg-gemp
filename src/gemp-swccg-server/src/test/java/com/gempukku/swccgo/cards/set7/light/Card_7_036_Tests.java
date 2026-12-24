package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_7_036_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("r3a2", "7_36");
                    put("corvette", "1_140");
                    put("xwing", "1_146");
                    put("awing", "9_62");
                    put("empty", "1_145");
                    put("tycho", "9_30");
                    put("medium", "1_140");
                }},
                new HashMap<>() {{
                    put("destroyer", "1_302");
                    put("tie", "1_304");
                    put("kessel", "1_288");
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
    public void R3A2StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("r3a2").getBlueprint();

        assertEquals("R3-A2 (Arthree-Aytoo)", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.ASTROMECH);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.DROID);
            add(Icon.NAV_COMPUTER);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Light Side battles at Dantooine and draws 3 for battle destiny; returns the attrition against Dark Side. */
    private int AttritionInBattle(VirtualTableScenario scn, PhysicalCardImpl aboard) {
        var r3a2 = scn.GetLSCard("r3a2");
        var corvette = scn.GetLSCard("corvette");
        var xwing = scn.GetLSCard("xwing");
        var awing = scn.GetLSCard("awing");
        var empty = scn.GetLSCard("empty");
        var tycho = scn.GetLSCard("tycho");
        var destroyer = scn.GetDSCard("destroyer");
        var tie = scn.GetDSCard("tie");
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(dsLocation, corvette, xwing, awing, empty, destroyer, tie);
        scn.BoardAsPilot(corvette, tycho);
        scn.BoardAsPassenger(aboard, r3a2);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(dsLocation);
        scn.PassAllResponses();
        scn.PrepareLSDestiny(3);
        scn.SkipToDamageSegment(true);
        return scn.GetUnpaidDSAttrition();
    }

    @Test
    public void R3A2AddsOneToAttritionForEachOfYourPilotedStarfightersWhileAboardYourCapitalStarship() {
        var scn = GetScenario();
        //two piloted starfighters; the unpiloted Red 3 and opponent's TIE do not count
        var corvette = scn.GetLSCard("corvette");

        scn.StartGame();
        assertEquals(3 + 2, AttritionInBattle(scn, corvette));
    }

    @Test
    public void R3A2DoesNotAddToAttritionElsewhere() {
        var scn = GetScenario();
        var medium = scn.GetLSCard("medium");
        var kessel = scn.GetDSCard("kessel");

        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, medium);
        assertEquals(3, AttritionInBattle(scn, medium));
    }
}
