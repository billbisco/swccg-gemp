package com.gempukku.swccgo.cards.set1100.dark;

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

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1100_009_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("shuffle", "1_115");
                    put("shuffle2", "1_115");
                    put("shuffle3", "1_115");
                    put("sense", "1_109");
                    put("sense2", "1_109");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("shield", "1100_9");
                    put("dssense", "1_267");
                    put("shuffleD", "1_262");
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
    public void AllegationsOfCorruptionStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("shield").getBlueprint();

        assertEquals("Allegations Of Corruption", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEFENSIVE_SHIELD);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEFENSIVE_SHIELD);
            add(Icon.GRABBER);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SHIELDS, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void AllegationsOfCorruptionPlaysOnTable() {
        var scn = GetScenario();
        var shield = scn.GetDSCard("shield");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(shield);
        assertInZone(Zone.SIDE_OF_TABLE, shield);
    }

    private VirtualTableScenario OpponentPlaysBithShuffle() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("shield"));
        scn.MoveCardsToLSHand(scn.GetLSCard("shuffle"), scn.GetLSCard("shuffle2"), scn.GetLSCard("shuffle3"));
        scn.MoveCardsToDSHand(scn.GetDSCard("shuffleD"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(8);
        scn.DSActivateForceCheat(3);
        scn.LSPlayCard(scn.GetLSCard("shuffle"));
        scn.LSChooseCard(scn.GetTopOfLSReserveDeck());
        return scn;
    }

    private void Grab(VirtualTableScenario scn) {
        for (int i = 0; i < 4 && !scn.DSCardActionAvailable(scn.GetDSCard("shield"), "Grab"); i++)
            scn.PlayerPass(scn.GetDecidingPlayer());
        scn.DSUseCardAction(scn.GetDSCard("shield"), "Grab");
        scn.PassAllResponses();
    }

    @Test
    public void AllegationsOfCorruptionStacksJustPlayedInterruptForOneForce() {
        var scn = OpponentPlaysBithShuffle();
        int force = scn.GetDSForcePileCount();
        Grab(scn);
        assertTrue(scn.IsStackedOn(scn.GetDSCard("shield"), scn.GetLSCard("shuffle")));
        assertEquals(force - 1, scn.GetDSForcePileCount());
    }

    @Test
    public void AllegationsOfCorruptionMayBeDeclined() {
        var scn = OpponentPlaysBithShuffle();
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, scn.GetLSCard("shuffle"));
        int force = scn.GetLSForcePileCount();
        scn.DSPass();
        scn.LSPlayCard(scn.GetLSCard("shuffle2"));
        scn.LSChooseCard(scn.GetTopOfLSReserveDeck());
        scn.PassAllResponses();
        assertEquals(force, scn.GetLSForcePileCount());
        assertInZone(Zone.USED_PILE, scn.GetLSCard("shuffle2"));
    }

    @Test
    public void AllegationsOfCorruptionCannotStackWithoutForce() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("shield"));
        scn.MoveCardsToLSHand(scn.GetLSCard("shuffle"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.DrainDSForcePileTo(0);
        scn.LSPlayCard(scn.GetLSCard("shuffle"));
        scn.LSChooseCard(scn.GetTopOfLSReserveDeck());
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("shield")));
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, scn.GetLSCard("shuffle"));
    }

    @Test
    public void AllegationsOfCorruptionMakesEachNewInterruptOfSameNameStackAndCostOneMorePerInterruptInStack() {
        var scn = OpponentPlaysBithShuffle();
        Grab(scn);
        scn.DSPass();

        // The second in the stack costs 2 Force
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(scn.GetLSCard("shuffle2"));
        scn.LSChooseCard(scn.GetTopOfLSReserveDeck());
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(scn.GetDSCard("shield"), scn.GetLSCard("shuffle2")));
        assertEquals(force - 2, scn.GetLSForcePileCount());
        scn.DSPass();

        force = scn.GetLSForcePileCount();
        scn.LSPlayCard(scn.GetLSCard("shuffle3"));
        scn.LSChooseCard(scn.GetTopOfLSReserveDeck());
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(scn.GetDSCard("shield"), scn.GetLSCard("shuffle3")));
        assertEquals(force - 3, scn.GetLSForcePileCount());
    }

    @Test
    public void AllegationsOfCorruptionStopsSameInterruptWhenPlayerCannotPay() {
        var scn = OpponentPlaysBithShuffle();
        Grab(scn);
        scn.DSPass();
        assertTrue(scn.LSCardPlayAvailable(scn.GetLSCard("shuffle2")));
        scn.DrainLSForcePileTo(1);
        scn.LSPass();
        scn.DSPass();
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("shuffle2")));
    }

    @Test
    public void AllegationsOfCorruptionGrabsOnlyOncePerGameAndIgnoresOtherNames() {
        var scn = OpponentPlaysBithShuffle();
        Grab(scn);
        int force = scn.GetDSForcePileCount();
        scn.DSPlayCard(scn.GetDSCard("shuffleD"));
        scn.DSChooseCard(scn.GetTopOfDSReserveDeck());
        assertFalse(scn.DSAnyActionsAvailable() && scn.DSCardActionAvailable(scn.GetDSCard("shield")));
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, scn.GetDSCard("shuffleD"));
        assertEquals(force, scn.GetDSForcePileCount());
    }

    @Test
    public void AllegationsOfCorruptionAlsoAffectsYourOwnInterruptOfSameName() {
        var scn = OpponentPlaysBithShuffle();
        scn.PassAllResponses();
        scn.StackCardsOn(scn.GetDSCard("shield"), scn.GetLSCard("sense"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("vader"));
        scn.MoveCardsToDSHand(scn.GetDSCard("dssense"));
        scn.DSPass();
        int force = scn.GetDSForcePileCount();
        scn.LSPlayCard(scn.GetLSCard("shuffle2"));
        scn.LSChooseCard(scn.GetTopOfLSReserveDeck());
        scn.PrepareDSDestiny(1);
        scn.DSPlayCard(scn.GetDSCard("dssense"));
        scn.DSChooseCard(scn.GetDSCard("vader"));
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(scn.GetDSCard("shield"), scn.GetDSCard("dssense")));
        assertEquals(force - 2, scn.GetDSForcePileCount());
    }
}
