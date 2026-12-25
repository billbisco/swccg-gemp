package com.gempukku.swccgo.cards.set4.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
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
import static org.junit.Assert.assertTrue;

public class Card_4_123_Tests {
    /** The printing under test; other printings that play the same run these tests too. */
    protected String CardId() {
        return "4_123";
    }

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("trooper", "1_28");
                    put("droid", "1_12");
                }},
                new HashMap<>() {{
                    put("ready", CardId());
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

    protected Uniqueness CardUniqueness() {
        return Uniqueness.UNIQUE;
    }

    @Test
    public void HeIsNotReadyStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("ready").getBlueprint();

        assertEquals("He Is Not Ready", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardUniqueness(), card.getUniqueness());
        assertEquals(ExpansionSet.DAGOBAH, card.getExpansionSet());
        assertEquals(Rarity.C, card.getRarity());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
    }

    private void deployOnPilotAndSkipToLSMove(VirtualTableScenario scn) {
        var ready = scn.GetDSCard("ready");
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetLSCard("trooper");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, luke, trooper);
        scn.MoveCardsToDSHand(ready);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSPlayCard(ready, "opponent's pilot");
        assertTrue(scn.DSHasCardChoiceNotAvailable(trooper));
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(luke, ready));
        scn.SkipToLSTurn(Phase.MOVE);
    }

    @Test
    public void HeIsNotReadyMakesOpponentLoseOneForceIfPilotDoesNotMove() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");

        deployOnPilotAndSkipToLSMove(scn);
        scn.PassMoveActions();
        scn.LSChoose("Lose 1 Force");
        scn.PassAllResponses();
        int lost = scn.GetLSLostPileCount();
        scn.LSPayForceLossFromReserveDeck();
        assertEquals(lost + 1, scn.GetLSLostPileCount());
        assertAtLocation(scn.GetLSStartingLocation(), luke);
    }

    @Test
    public void HeIsNotReadyMayMakeOpponentLoseThatPilotInstead() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");

        deployOnPilotAndSkipToLSMove(scn);
        scn.PassMoveActions();
        scn.LSChoose("Skywalker");
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, luke);
    }
}
