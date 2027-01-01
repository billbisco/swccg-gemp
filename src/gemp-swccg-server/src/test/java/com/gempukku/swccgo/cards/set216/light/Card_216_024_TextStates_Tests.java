package com.gempukku.swccgo.cards.set216.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.filters.Filters;
import org.junit.Test;

import java.time.LocalDate;
import java.util.List;

import static com.gempukku.swccgo.cards.textstates.ModernTextStateSupport.*;
import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Older Players Committee text of 216_24 against the current card. */
public class Card_216_024_TextStates_Tests {
    @Test
    public void CommuningPrintedTextStateInfoAndStats() {
        var scn = unstarted(cards("card", "216_24o"), cards());
        var card = scn.GetLSCard("card").getBlueprint();
        assertTextState(card, "216_24", "Printed", LocalDate.of(2021, 9, 3),
                "Deploy on table (only at start of game). You may not deploy Jedi with 'communing' in game text. One With The Force: If a Jedi is about to be lost (or placed out of play) from table, may stack that card here. The Living Force: Jedi stacked here are 'communing' and are considered out of play. Your total Force generation is +1 for each Jedi 'communing.' The Cosmic Force: Once per turn, may peek at the top X cards of your Force Pile or Lost Pile, where X = the number of Jedi 'communing'; may move one of those cards to the bottom of that pile.");
        assertEquals(0, card.getDestiny(), 0.01);
        scn.BlueprintIconCheck(card, List.of(Icon.EPIC_EVENT, Icon.EPISODE_I, Icon.VIRTUAL_SET_16));
    }

    @Test
    public void CommuningPrintedLetsYouSearchYourUsedPile() {
        for (String id : new String[]{"216_24o", "216_24"}) {
            // Levitation: search your Used Pile for a droid, device or Stone Pile
            var scn = started(cards("communing", id, "levitation", "4_54", "droid", "3_12", "avar", "224_18", "kenobi", "216_36"), cards());
            scn.MoveCardsToSideOfTable(scn.GetLSCard("communing"));
            scn.StackCardsOn(scn.GetLSCard("communing"), scn.GetLSCard("kenobi"));
            scn.MoveCardsToHand(scn.GetLSCard("levitation"));
            stepTo(scn, LS, Phase.ACTIVATE);
            stepTo(scn, LS, Phase.CONTROL);
            scn.MoveCardsToTopOfLSUsedPile(scn.GetLSCard("droid"));
            stepTo(scn, LS, Phase.DEPLOY);
            assertEquals(id.equals("216_24o"), scn.LSCardPlayAvailable(scn.GetLSCard("levitation")));
            // The rest is the same: Force generation for each Jedi 'communing'
            assertTrue(scn.game().getModifiersQuerying().isCommuning(scn.gameState(), Filters.ObiWan));
        }
    }
}
