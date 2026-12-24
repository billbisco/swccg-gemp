package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_7_196_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("corvette", "1_140");
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("droid", "7_196");
                    put("vsd", "2_155");
                    put("tie1", "1_304");
                    put("tie2", "1_304");
                    put("tie3", "1_304");
                    put("tatooine", "1_289");
                    put("vader", "1_168");
                    put("ozzel", "1_180");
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
    public void R2A5ArtooAyfiveStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("droid").getBlueprint();

        assertEquals("R2-A5 (Artoo-Ayfive)", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.NAV_COMPUTER);
            add(Icon.DROID);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{ add(ModelType.ASTROMECH); }});
    }

    /** Attrition against Light Side with a Dark Side battle destiny of 3; R2-A5 is aboard the Star Destroyer (or elsewhere). */
    private int Attrition(VirtualTableScenario scn, boolean aboard, PhysicalCardImpl... ties) {
        var corvette = scn.GetLSCard("corvette");
        var xwing = scn.GetLSCard("xwing");
        var droid = scn.GetDSCard("droid");
        var vsd = scn.GetDSCard("vsd");
        var tatooine = scn.GetDSCard("tatooine");
        var vader = scn.GetDSCard("vader");
        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, vsd, corvette, xwing);
        scn.MoveCardsToLocation(tatooine, ties);
        scn.BoardAsPilot(vsd, vader);
        if (aboard) scn.BoardAsPassenger(vsd, droid);
        else scn.MoveCardsToLocation(scn.GetDSStartingLocation(), droid);
        scn.DSStartBattleAndSkipToWeaponsSegment(tatooine);
        scn.PrepareDSDestiny(2);
        scn.PrepareLSDestiny(1);
        scn.SkipToPowerSegment();
        scn.PassAllResponsesUntil("battle destiny?");
        scn.DSChooseYes();
        scn.PassDestinyDrawResponses();
        scn.PassAllResponses();
        return scn.GetUnpaidLSAttrition();
    }

    @Test
    public void R2A5ArtooAyfiveAddsOneToAttritionAgainstOpponentForEachPilotedTIEPresentInBattle() {
        var scn = GetScenario();
        //test1: none
        //test2: two (2 + 1 by Vader + 2)
        //test3: not when he is not aboard
        assertEquals(3, Attrition(scn, true)); //test1
        var other = GetScenario();
        assertEquals(3 + 2, Attrition(other, true, other.GetDSCard("tie1"), other.GetDSCard("tie2"))); //test2
        other = GetScenario();
        assertEquals(3, Attrition(other, false, other.GetDSCard("tie1"), other.GetDSCard("tie2"))); //test3
    }
}
