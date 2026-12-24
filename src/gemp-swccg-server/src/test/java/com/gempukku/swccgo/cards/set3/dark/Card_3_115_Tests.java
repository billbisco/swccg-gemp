package com.gempukku.swccgo.cards.set3.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_3_115_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("generators", "3_61");
                }},
                new HashMap<>() {{
                    put("target", "3_115");
                    put("perimeter", "3_144");
                    put("corridor", "3_146");
                    put("bay", "3_147");
                    put("plains", "3_148");
                    put("ridge", "3_149");
                    put("cave", "3_150");
                    put("walker", "3_155");
                    put("cannon", "3_158");
                    put("veers", "3_87");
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
    public void TargetTheMainGeneratorStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("target").getBlueprint();

        assertEquals("Target The Main Generator", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.HOTH, card.getExpansionSet());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EPIC_EVENT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.HOTH);
            add(Icon.EPIC_EVENT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Blizzard 2 with General Veers (X = 3) is at the Defensive Perimeter; Dark Side controls the given number of Hoth sites. Are the Main Power Generators 'blown away'? */
    private boolean BlowsAwayGenerators(VirtualTableScenario scn, int sites, boolean emptyReserveDeck, int destiny) {
        var generators = scn.GetLSCard("generators");
        var target = scn.GetDSCard("target");
        var perimeter = scn.GetDSCard("perimeter");
        var corridor = scn.GetDSCard("corridor");
        var bay = scn.GetDSCard("bay");
        var plains = scn.GetDSCard("plains");
        var ridge = scn.GetDSCard("ridge");
        var cave = scn.GetDSCard("cave");
        var walker = scn.GetDSCard("walker");
        var cannon = scn.GetDSCard("cannon");
        var veers = scn.GetDSCard("veers");
        scn.StartGame();
        scn.MoveLocationToTable(generators);
        PhysicalCardImpl[] hothSites = {perimeter, corridor, bay, plains, ridge, cave};
        for (PhysicalCardImpl site : hothSites) scn.MoveLocationToTable(site);
        scn.MoveCardsToLocation(perimeter, walker);
        scn.BoardAsPilot(walker, veers);
        scn.AttachCardsTo(walker, cannon);
        for (int i = 1; i < sites; ++i) scn.MoveCardsToLocation(hothSites[i], scn.GetDSFiller(i));
        scn.MoveCardsToDSHand(target);
        scn.SkipToPhase(Phase.CONTROL);
        if (emptyReserveDeck) scn.DSActivateForceCheat(scn.GetDSReserveDeckCount());
        else scn.PrepareDSDestiny(destiny);
        scn.DSPlayCard(target, "Attempt to 'blow away' Main Power Generators");
        scn.DSChooseCard(cannon);
        scn.DSChooseCard(veers);
        scn.PassAllResponses();
        if (scn.AwaitingLSForceLossPayment()) scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        return generators.isBlownAway();
    }

    @Test
    public void TargetTheMainGeneratorSucceedsIfTotalIsMoreThanEight() {
        var scn = GetScenario();
        //test1: 4 + 1 (weapon destiny at the Defensive Perimeter) + 3 + 1
        assertTrue(BlowsAwayGenerators(scn, 1, false, 4)); //test1
    }

    @Test
    public void TargetTheMainGeneratorFailsIfTotalIsEightAndIsUsed() {
        var scn = GetScenario();
        var target = scn.GetDSCard("target");
        //test1: 3 + 1 + 3 + 1
        assertFalse(BlowsAwayGenerators(scn, 1, false, 3)); //test1
        assertTrue(scn.GetDSUsedPile().contains(target));
    }

    @Test
    public void TargetTheMainGeneratorFailsIfDestinyDrawFails() {
        var scn = GetScenario();
        //test1: 3 + 6 would be enough, but there is no card to draw
        assertFalse(BlowsAwayGenerators(scn, 6, true, 0)); //test1
    }
}
