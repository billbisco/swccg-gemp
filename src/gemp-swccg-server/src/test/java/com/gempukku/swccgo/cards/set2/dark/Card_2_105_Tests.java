package com.gempukku.swccgo.cards.set2.dark;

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

/** Tech Mo'r */
public class Card_2_105_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>(),
                new HashMap<>() {{
                    put("card", "2_105"); // Tech Mo'r
                    put("lirin", "2_94"); // Lirin Car'n
                    put("box", "1_262"); // Ommni Box
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void TechMorStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Tech Mo'r", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getForfeit(), scn.epsilon);
        assertEquals(Species.BITH, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.A_NEW_HOPE);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.MUSICIAN);
        }});
    }
    /** Tech Mo'r is at Marketplace when Dark Side plays Ommni Box, with one other musician there or none. */
    private VirtualTableScenario GetShuffled(boolean withMusician) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        scn.MoveCardsToLocation(withMusician ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation(), scn.GetDSCard("lirin"));
        scn.MoveCardsToDSHand(scn.GetDSCard("box"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSPlayCard(scn.GetDSCard("box"));
        scn.DSChooseCard(scn.GetTopOfLSReserveDeck());
        scn.PassCardPlayResponses();
        scn.LSPass();
        return scn;
    }

    @Test
    public void TechMorPeeksAtOneCardForEachOtherMusicianAtSameSite() {
        var scn = GetShuffled(true);
        scn.DSUseCardAction(scn.GetDSCard("card"), "Peek");
        scn.PassAllResponses();
        assertEquals(1, scn.DSGetCardChoiceCount());
    }

    @Test
    public void TechMorDoesNothingWithoutOtherMusiciansAtSameSite() {
        var scn = GetShuffled(false);
        assertFalse(scn.ActionAvailable(scn.DS, scn.GetDSCard("card"), "Peek"));
    }
}
