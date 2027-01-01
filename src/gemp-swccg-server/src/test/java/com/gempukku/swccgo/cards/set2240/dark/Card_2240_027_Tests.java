package com.gempukku.swccgo.cards.set2240.dark;

import com.gempukku.swccgo.cards.LegacyVersionAsserts;
import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.LoseForceEffect;

import org.junit.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Original Imperial Propaganda (V) (Dec 2009 sheet), a version of 1240_27. */
public class Card_2240_027_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("propaganda", "2240_27");
                    put("cantina", "1_290"); // two [Dark Side] icons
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

    /** With the Effect on the owner's side of table, a card makes the owner lose {amount} Force; returns the cards lost. */
    private int forceLost(boolean opponentsControlPhase, boolean fromOwnCard, int amount) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("propaganda"));
        if (opponentsControlPhase) scn.SkipToLSTurn(Phase.CONTROL); else scn.SkipToDSTurn(Phase.CONTROL);
        String actingPlayer = opponentsControlPhase ? scn.LS : scn.DS;
        PhysicalCardImpl source = fromOwnCard ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation();
        int before = scn.GetDSLostPileCount();
        var action = new TopLevelGameTextAction(source, actingPlayer, source.getCardId());
        action.appendEffect(new LoseForceEffect(action, scn.DS, amount));
        scn.carryOutEffectInPhaseActionByPlayer(actingPlayer, action);
        scn.PassAllResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        return scn.GetDSLostPileCount() - before;
    }

    @Test
    public void ImperialPropagandaStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("propaganda").getBlueprint();

        assertEquals("Imperial Propaganda", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.IMMEDIATE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.SPECIAL_EDITION);
            add(Icon.LEGACY_BLOCK_4);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** Opponent Force drains at a battleground in their control phase; propaganda is in hand or on your side of table. */
    private VirtualTableScenario DrainedAtABattleground(boolean onTable) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("cantina"));
        scn.MoveCardsToLocation(scn.GetDSCard("cantina"), scn.GetLSCard("luke"));
        if (onTable)
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("propaganda"));
        else
            scn.MoveCardsToDSHand(scn.GetDSCard("propaganda"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(scn.GetDSCard("cantina"));
        scn.PassForceDrainStartResponses();
        assertEquals(2, scn.GetForceDrainTotal());
        return scn;
    }

    @Test
    public void ImperialPropagandaDeploysOnTableToReduceTheLossByTwo() {
        var scn = DrainedAtABattleground(false);
        int lost = scn.GetDSLostPileCount();
        scn.DSPlayCard(scn.GetDSCard("propaganda"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("propaganda"));
        assertTrue(scn.AwaitingLSControlPhaseActions() || scn.AwaitingDSControlPhaseActions());
        assertEquals(lost, scn.GetDSLostPileCount());
    }

    @Test
    public void ImperialPropagandaMayStayInHand() {
        var scn = DrainedAtABattleground(false);
        scn.PassAllResponses();
        assertEquals(2, scn.GetForceDrainRemaining());
        assertInHand(scn.GetDSCard("propaganda"));
    }

    @Test
    public void ImperialPropagandaOnTableDoesNotReduceAForceDrainAtABattleground() {
        var scn = DrainedAtABattleground(true);
        scn.PassAllResponses();
        assertEquals(2, scn.GetForceDrainRemaining());
    }

    @Test
    public void ImperialPropagandaReducesForceLossFromOpponentsCardDuringOpponentsControlPhaseByOne() {
        assertEquals(2, forceLost(true, false, 3));
    }

    @Test
    public void ImperialPropagandaDoesNotReduceForceLossBelowOne() {
        assertEquals(1, forceLost(true, false, 1));
    }

    @Test
    public void ImperialPropagandaDoesNotReduceForceLossFromYourOwnCard() {
        assertEquals(3, forceLost(true, true, 3));
    }

    @Test
    public void ImperialPropagandaDoesNotReduceForceLossDuringYourOwnControlPhase() {
        assertEquals(3, forceLost(false, false, 3));
    }

    protected VirtualTableScenario GetVersionScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("senate", "12_75");
                }},
                new HashMap<>() {{
                    put("propaganda", "2240_27");
                    put("current", "1240_27");
                    put("original", "7_230");
                }},
                10, 10,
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
    public void ImperialPropagandaIsTheSameCardWithTheOldText() {
        var scn = GetVersionScenario();
        LegacyVersionAsserts.assertVersionOf(scn.GetDSCard("current").getBlueprint(), scn.GetDSCard("propaganda").getBlueprint(),
                "If you are about to lose Force during opponent's control phase, deploy on table to reduce loss by 2. Whenever you lose force during opponent's control phase (except from a Force drain at a battleground or your card), that loss is cumulatively -1 (to a minimum of 1).",
                "1240_27", "", LocalDate.of(2009, 12, 7), LocalDate.of(2013, 6, 14));
    }

    private PhysicalCardImpl otherCopyAfterTableChange(String key) {
        var scn = GetVersionScenario();
        var effect = scn.GetDSCard(key);
        var original = scn.GetDSCard("original");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(effect, original);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveLocationToTable(scn.GetLSCard("senate"));
        scn.SkipToPhase(Phase.BATTLE);
        return original;
    }

    @Test
    public void ImperialPropagandaOriginalDoesNotCancelTheNonVirtualBlock4Card() {
        //test1: no "Non-[Virtual Block 4] ImperialPropaganda is canceled." on the original text
        assertInZone(Zone.SIDE_OF_TABLE, otherCopyAfterTableChange("propaganda")); //test1
    }

    @Test
    public void ImperialPropagandaCurrentCancelsTheNonVirtualBlock4Card() {
        assertInZone(Zone.LOST_PILE, otherCopyAfterTableChange("current"));
    }
}
