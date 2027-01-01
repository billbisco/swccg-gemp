package com.gempukku.swccgo.cards.set2.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/** Nalan Cheel */
public class Card_2_013_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "2_13"); // Nalan Cheel
                    put("figrin", "1_9"); // Figrin D'an
                    put("doikk", "2_7"); // Doikk Na'ts
                    put("shuffle", "1_115"); // The Bith Shuffle
                }},
                new HashMap<>() {{
                    put("trooper", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void NalanCheelStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Nalan Cheel", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(Species.BITH, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.A_NEW_HOPE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.MUSICIAN);
        }});
    }
    /** Nalan is at Marketplace with the given number of other musicians when Light Side plays The Bith Shuffle. */
    private VirtualTableScenario GetShuffled(boolean withMusicians) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"));
        if (withMusicians) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("figrin"), scn.GetLSCard("doikk"));
        else scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("figrin"), scn.GetLSCard("doikk"));
        scn.MoveCardsToLSHand(scn.GetLSCard("shuffle"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(scn.GetLSCard("shuffle"));
        scn.LSChooseCard(scn.GetTopOfDSReserveDeck());
        scn.PassCardPlayResponses();
        scn.DSPass();
        return scn;
    }

    @Test
    public void NalanCheelPeeksAtOneCardForEachOtherMusicianAtSameSiteAndMayReshuffle() {
        var scn = GetShuffled(true);
        scn.LSUseCardAction(scn.GetLSCard("card"), "Peek");
        scn.PassAllResponses();
        assertEquals(2, scn.LSGetCardChoiceCount());
        scn.LSDismissRevealedCards();
        scn.PassAllResponses();
        scn.LSExpectDecision("Do you want to re-shuffle this card pile?");
    }

    @Test
    public void NalanCheelDoesNothingWithoutOtherMusiciansAtSameSite() {
        var scn = GetShuffled(false);
        assertFalse(scn.ActionAvailable(scn.LS, scn.GetLSCard("card"), "Peek"));
    }
}
