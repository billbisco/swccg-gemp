package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

public class Card_3_014_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("r3po", "3_14");
                }},
                new HashMap<>() {{
                    put("labria", "1_184");
                    put("probe", "3_90");
                    put("trooper", "1_194");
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
    public void R3POStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("r3po").getBlueprint();

        assertEquals("R-3PO (Ar-Threepio)", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.HOTH, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintModelTypeCheck(card, new ArrayList<>(List.of(ModelType.PROTOCOL)));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.HOTH);
            add(Icon.DROID);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** Force Dark Side loses in Light Side's control phase to R-3PO with these spies present. */
    private int ForceLost(boolean useAction, boolean undercover, String... present) {
        var scn = GetScenario();
        var r3po = scn.GetLSCard("r3po");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, r3po);
        for (var name : present) {
            scn.MoveCardsToLocation(site, scn.GetDSCard(name));
            if (undercover)
                scn.MakeCardGoUndercover(scn.GetDSCard(name));
        }
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(r3po)); //your control phase only
        scn.SkipToLSTurn(Phase.CONTROL);
        int lost = scn.GetDSLostPileCount();
        if (useAction)
            scn.LSUseCardAction(r3po);
        else {
            scn.LSPass();
            scn.DSPass();
        }
        scn.PassAllResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        scn.SkipToPhase(Phase.DRAW);
        return scn.GetDSLostPileCount() - lost;
    }

    @Test
    public void R3POOpponentLosesForceForEachOfItsSpiesPresent() {
        var scn = GetScenario();
        //test1: one spy: 1
        //test2: a droid spy: 2; both: 3
        //test3: an Undercover spy: 2
        //test4: an Undercover droid spy: 4
        assertEquals(1, ForceLost(true, false, "labria", "trooper")); //test1
        assertEquals(2, ForceLost(true, false, "probe")); //test2
        assertEquals(3, ForceLost(true, false, "labria", "probe")); //test2
        assertEquals(2, ForceLost(true, true, "labria")); //test3
        assertEquals(4, ForceLost(true, true, "probe")); //test4
    }

    @Test
    public void R3POOpponentMustLoseTheForceEvenIfTheActionIsNotUsed() {
        var scn = GetScenario();
        assertEquals(1, ForceLost(false, false, "labria"));
    }
}
