package com.gempukku.swccgo.cards.set213.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Kessel Run */
public class Card_213_046_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "213_46"); // Kessel Run
                    put("kessel", "1_126"); // Kessel
                    put("falcon", "1_143"); // Millennium Falcon
                    put("han", "1_11"); // Han Solo
                    put("luke", "1_19"); // Luke Skywalker
                    put("rebel", "1_28"); // Rebel Trooper
                    put("leia", "1_17"); // Leia Organa
                    put("chewie", "2_3"); // Chewbacca
                    put("xwing", "1_146"); // X-wing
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
    public void KesselRunStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Kessel Run", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(ExpansionSet.SET_13, card.getExpansionSet());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.VIRTUAL_SET_13);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_LOCATION);
        }});
    }

    @Test
    public void KesselRunStacksCoaxiumUntilTotalExceedsTwelveThenSmugglerRunsItOutToRetrieveFourForce() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var kessel = scn.GetLSCard("kessel");
        var falcon = scn.GetLSCard("falcon");
        var han = scn.GetLSCard("han");
        var luke = scn.GetLSCard("luke");
        var rebel = scn.GetLSCard("rebel");
        var leia = scn.GetLSCard("leia");
        var chewie = scn.GetLSCard("chewie");
        var xwing = scn.GetLSCard("xwing");

        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLSHand(card);
        scn.MoveCardsToLocation(kessel, falcon);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.PrepareLSDestiny(6);
        scn.PrepareLSDestiny(7);
        scn.LSDeployCard(card);
        scn.LSChooseCard(kessel);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(kessel, card));
        assertEquals(2, scn.GetStackedCards(card).size());
        var first = scn.GetStackedCards(card).get(0);
        scn.SkipToPhase(Phase.MOVE);
        assertFalse(scn.LSCardActionAvailable(card)); // no smuggler here
        scn.SkipToPhase(Phase.DRAW);
        scn.BoardAsPilot(falcon, han);
        scn.SkipToDSTurn(Phase.MOVE);
        scn.DSPass();
        scn.LSUseCardAction(card, "coaxium");
        scn.LSChooseCard(first);
        scn.PassAllResponses();
        assertEquals(1, scn.GetStackedCards(card).size());
        assertTrue(scn.GetLSUsedPile().contains(first));
        scn.SkipToLSTurn(Phase.MOVE);
        scn.MoveCardsToTopOfLSLostPile(luke, rebel, leia, chewie, xwing);
        int lost = scn.GetLSLostPileCount();
        scn.LSUseCardAction(card, "coaxium");
        scn.LSChooseCard(scn.GetStackedCards(card).get(0));
        scn.PassAllResponses();
        assertInZone(Zone.OUT_OF_PLAY, card);
        assertEquals(lost - 4, scn.GetLSLostPileCount());
    }

    @Test
    public void KesselRunReturnsToHandWhenReserveDeckRunsOutBeforeTotalExceedsTwelve() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var kessel = scn.GetLSCard("kessel");

        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLSHand(card);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.ActivateForceCheat(VirtualTableScenario.LS, scn.GetLSReserveDeckCount());
        scn.PrepareLSDestiny(6);
        scn.LSDeployCard(card);
        scn.LSChooseCard(kessel);
        scn.PassAllResponses();
        assertInHand(card);
        assertEquals(1, scn.GetLSReserveDeckCount());
    }
}
