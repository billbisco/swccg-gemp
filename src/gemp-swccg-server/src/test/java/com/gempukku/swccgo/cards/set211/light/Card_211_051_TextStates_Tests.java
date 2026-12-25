package com.gempukku.swccgo.cards.set211.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.time.LocalDate;
import java.util.List;

import static com.gempukku.swccgo.cards.textstates.ModernTextStateSupport.*;
import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Older Players Committee text of 211_51 against the current card. */
public class Card_211_051_TextStates_Tests {
    @Test
    public void ForceProjectionPlaytestTextStateInfoAndStats() {
        var scn = unstarted(cards("card", "211_51o1"), cards());
        var card = scn.GetLSCard("card").getBlueprint();
        assertTextState(card, "211_51", "Playtest", LocalDate.of(2019, 8, 1),
                "USED: If [Episode VII] Luke at a site, target another site. Your characters there are defense value = 5 this turn. LOST: Once per game, if opponent just drew battle destiny (and Luke is out of play), draw destiny and subtract that amount from opponent's total battle destiny.");
        assertEquals(5, card.getDestiny(), 0.01);
        scn.BlueprintIconCheck(card, List.of(Icon.INTERRUPT, Icon.EPISODE_VII, Icon.VIRTUAL_SET_11));
    }

    private static VirtualTableScenario targeted(String projection) {
        var scn = started(cards("projection", projection, "jediLuke", "210_20", "trooper", "1_28", "han", "1_11"), cards());
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("jediLuke"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("trooper"));
        scn.MoveCardsToHand(scn.GetLSCard("projection"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(scn.GetLSCard("projection"));
        scn.LSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertEquals(5, scn.GetDefense(scn.GetLSCard("trooper")));
        return scn;
    }

    @Test
    public void ForceProjectionPlaytestCoversTheSiteForTheTurn() {
        //test1: a character that arrives later has defense value 5; test2: one that leaves does not keep it; test3: only this turn
        var scn = targeted("211_51o1");
        int trooper = scn.GetLSCard("trooper").getBlueprint().getAbility().intValue();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("han"));
        assertEquals(5, scn.GetDefense(scn.GetLSCard("han"))); //test1
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("trooper"));
        assertEquals(trooper, scn.GetDefense(scn.GetLSCard("trooper"))); //test2
        scn.SkipToDSTurn();
        assertNotEquals(5, scn.GetDefense(scn.GetLSCard("han"))); //test3
        // The current text affects the characters it targeted
        scn = targeted("211_51");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("han"));
        assertNotEquals(5, scn.GetDefense(scn.GetLSCard("han")));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("trooper"));
        assertEquals(5, scn.GetDefense(scn.GetLSCard("trooper")));
    }

    @Test
    public void ForceProjectionPlaytestMayTargetASiteWithoutYourCharacters() {
        for (String id : new String[]{"211_51o1", "211_51"}) {
            var scn = started(cards("projection", id, "jediLuke", "210_20"), cards());
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("jediLuke"));
            scn.MoveCardsToHand(scn.GetLSCard("projection"));
            scn.SkipToLSTurn(Phase.CONTROL);
            assertEquals(id.endsWith("o1"), scn.LSCardPlayAvailable(scn.GetLSCard("projection")));
        }
    }
}
