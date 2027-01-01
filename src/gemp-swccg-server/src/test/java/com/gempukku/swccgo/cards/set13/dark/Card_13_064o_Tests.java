package com.gempukku.swccgo.cards.set13.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_13_064o_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("quigon", "11_10");
                    put("card1", "1_3");
                    put("card2", "1_4");
                    put("sense", "1_109");
                    put("momaw", "1_20");
                }},
                new HashMap<>() {{
                    put("rage", "13_64o");
                    put("maul", "11_54");
                    put("hatred", "13_65");
                    put("dsCard", "1_174");
                }},
                20,
                20,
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
    public void DarkRagePrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("rage").getBlueprint();

        assertEquals("Dark Rage", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REFLECTIONS_III);
            add(Icon.INTERRUPT);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private void StackCombatCard(VirtualTableScenario scn, PhysicalCardImpl on, PhysicalCardImpl card) {
        scn.RemoveCardZone(card);
        scn.gameState().stackCard(card, on, true, false, false);
        card.setCombatCard(true);
    }

    private VirtualTableScenario OpponentHasTwoCombatCards(boolean maulHasOne) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToHand(scn.GetDSCard("rage"), scn.GetLSCard("sense"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("quigon"), scn.GetLSCard("momaw"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("maul"));
        StackCombatCard(scn, scn.GetLSCard("quigon"), scn.GetLSCard("card1"));
        StackCombatCard(scn, scn.GetLSCard("momaw"), scn.GetLSCard("card2"));
        if (maulHasOne) {
            StackCombatCard(scn, scn.GetDSCard("maul"), scn.GetDSCard("dsCard"));
        }
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSExpectDecision("ontrol");
        return scn;
    }

    @Test
    public void DarkRagePrintedPlacesARandomOpponentsCombatCardInUsedPile() {
        //test1: one of the two, without choosing whose; test2: immune to Sense
        var scn = OpponentHasTwoCombatCards(false);
        var quigon = scn.GetLSCard("quigon");
        var sense = scn.GetLSCard("sense");
        var momaw = scn.GetLSCard("momaw");
        var rage = scn.GetDSCard("rage");
        int used = scn.GetLSUsedPileCount();
        scn.DSPlayCard(rage, "combat card in Used Pile");
        assertFalse(scn.LSCardPlayAvailable(sense)); //test2
        scn.PassAllResponses();
        assertEquals(1, scn.GetStackedCards(quigon).size() + scn.GetStackedCards(momaw).size()); //test1
        assertEquals(used + 1, scn.GetLSUsedPileCount()); //test1
        assertInZone(Zone.LOST_PILE, rage);
    }

    @Test
    public void DarkRagePrintedDoesNotRemoveCombatCardIfMaulHasOne() {
        var scn = OpponentHasTwoCombatCards(true);
        var rage = scn.GetDSCard("rage");
        assertFalse(scn.DSCardPlayAvailable(rage, "combat card in Used Pile"));
        assertTrue(scn.DSCardPlayAvailable(rage, "Deep Hatred"));
    }

    @Test
    public void DarkRagePrintedTakesDeepHatredIntoHand() {
        var scn = GetScenario();
        var rage = scn.GetDSCard("rage");
        var maul = scn.GetDSCard("maul");
        var hatred = scn.GetDSCard("hatred");

        scn.StartGame();
        scn.MoveCardsToDSHand(rage);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(hatred, maul);
        scn.DSPlayCard(rage, "Deep Hatred");
        scn.PassAllResponses();
        assertEquals(1, scn.DSGetSelectableCount());
        scn.DSChooseCard(hatred);
        scn.PassAllResponses();
        assertInHand(hatred);
    }
}
