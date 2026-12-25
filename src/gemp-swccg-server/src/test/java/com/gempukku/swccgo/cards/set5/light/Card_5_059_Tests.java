package com.gempukku.swccgo.cards.set5.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

public class Card_5_059_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "5_59");
                    put("leesub", "1_16");
                }},
                new HashMap<>() {{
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
    public void OffTheEdgeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Off The Edge", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.CLOUD_CITY);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Off The Edge targets Leesub Sirln (destiny 4) at a Cloud City site; the destiny drawn is given. */
    private VirtualTableScenario Play(int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("leesub"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSFiller(1), scn.GetLSFiller(2), scn.GetLSFiller(3));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.PrepareLSDestiny(destiny);
        scn.LSPlayCard(scn.GetLSCard("card"));
        if (scn.LSHasCardChoiceAvailable(scn.GetLSCard("leesub")))
            scn.LSChooseCard(scn.GetLSCard("leesub"));
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void OffTheEdgeRetrievesDifferenceWhenDestinyIsGreater() {
        var scn = Play(6);
        assertEquals(3 - 2 + 1, scn.GetLSLostPileCount());
        assertAtLocation(scn.GetLSStartingLocation(), scn.GetLSCard("leesub"));
    }

    @Test
    public void OffTheEdgeLosesDifferenceWhenDestinyIsLess() {
        var scn = Play(1);
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(3 + 3 + 1, scn.GetLSLostPileCount());
        assertAtLocation(scn.GetLSStartingLocation(), scn.GetLSCard("leesub"));
    }

    @Test
    public void OffTheEdgeLosesCharacterWhenDestinyIsEqual() {
        var scn = Play(4);
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("leesub"));
        assertEquals(3 + 1 + 1, scn.GetLSLostPileCount());
    }

    @Test
    public void OffTheEdgeRequiresCharacterAtCloudCitySite() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("leesub"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("card")));
    }
}
