package com.gempukku.swccgo.cards.set4.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.TargetId;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

public class Card_4_118_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("yoda", "4_2");
                    put("first", "4_77");
                    put("fourth", "4_79");
                }},
                new HashMap<>() {{
                    put("card", "4_118");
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
    public void BrokenConcentrationStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Broken Concentration", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DAGOBAH, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.DAGOBAH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void BrokenConcentrationSubtractsAbilityMinusJediTestNumberFromTrainingDestiny() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToSideOfTable(scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"), scn.GetLSCard("yoda"));
        for (var test : new PhysicalCardImpl[]{scn.GetLSCard("first"), scn.GetLSCard("fourth")}) {
            scn.AttachCardsTo(scn.GetLSStartingLocation(), test);
            test.setTargetedCard(TargetId.JEDI_TEST_APPRENTICE, null, scn.GetLSCard("luke"), Filters.sameCardId(scn.GetLSCard("luke")));
        }
        assertEquals(10 - (4 - 1), scn.game().getModifiersQuerying().getTotalTrainingDestiny(scn.gameState(), scn.GetLSCard("first"), 10), scn.epsilon);
        assertEquals(10, scn.game().getModifiersQuerying().getTotalTrainingDestiny(scn.gameState(), scn.GetLSCard("fourth"), 10), scn.epsilon);
    }

    @Test
    public void BrokenConcentrationMovesTopCardOfOpponentsForcePileToReserveDeckOncePerTurnForTwoForce() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToSideOfTable(scn.GetDSCard("card"));
        scn.EnsureLSForcePile(2);
        scn.SkipToPhase(Phase.CONTROL);
        int force = scn.GetDSForcePileCount();
        int opponents = scn.GetLSForcePileCount();
        var top = scn.GetTopOfLSForcePile();
        scn.DSUseCardAction(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertEquals(force - 2, scn.GetDSForcePileCount());
        assertEquals(opponents - 1, scn.GetLSForcePileCount());
        assertEquals(top, scn.GetTopOfLSReserveDeck());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }
}
