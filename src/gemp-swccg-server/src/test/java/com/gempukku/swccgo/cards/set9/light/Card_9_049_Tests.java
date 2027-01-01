package com.gempukku.swccgo.cards.set9.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

public class Card_9_049_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "9_49");
                    put("warRoom", "1_139");
                    put("leader", "1_29");
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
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
    public void CriticalErrorRevealedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Critical Error Revealed", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(Rarity.C, card.getRarity());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.DEATH_STAR_II);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.HOLOGRAM);
        }});
    }

    private VirtualTableScenario Ready(String who) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("warRoom"));
        scn.MoveCardsToLocation(scn.GetLSCard("warRoom"), scn.GetLSCard(who));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        return scn;
    }

    @Test
    public void CriticalErrorRevealedPeeksAtTopCardOfOpponentsReserveDeckAndMayPlaceItOnBottom() {
        for (boolean bottom : new boolean[]{true, false}) {
            var scn = Ready("leader");
            scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("vader"));
            scn.LSPlayCard(scn.GetLSCard("card"));
            scn.PassAllResponses();
            scn.LSDismissRevealedCards();
            scn.PassAllResponses();
            if (bottom)
                scn.LSChooseYes();
            else
                scn.LSChooseNo();
            scn.PassAllResponses();
            var deck = scn.GetDSReserveDeck();
            assertEquals(scn.GetDSCard("vader"), deck.get(bottom ? deck.size() - 1 : 0));
        }
    }

    @Test
    public void CriticalErrorRevealedRequiresYourLeaderAtWarRoom() {
        var scn = Ready("rebel");
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("card")));
    }
}
