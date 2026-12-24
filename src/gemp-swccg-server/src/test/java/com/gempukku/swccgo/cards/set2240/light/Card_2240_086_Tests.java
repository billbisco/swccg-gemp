package com.gempukku.swccgo.cards.set2240.light;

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

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Original Imperial Atrocity (V) (Dec 2009 sheet), a version of 1240_86. */
public class Card_2240_086_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("atrocity", "2240_86");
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

    /** With the Effect on the owner's side of table, a card makes the owner lose {amount} Force; returns the cards lost. */
    private int forceLost(boolean opponentsControlPhase, boolean fromOwnCard, int amount) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("atrocity"));
        if (opponentsControlPhase) scn.SkipToDSTurn(Phase.CONTROL); else scn.SkipToLSTurn(Phase.CONTROL);
        String actingPlayer = opponentsControlPhase ? scn.DS : scn.LS;
        PhysicalCardImpl source = fromOwnCard ? scn.GetLSStartingLocation() : scn.GetDSStartingLocation();
        int before = scn.GetLSLostPileCount();
        var action = new TopLevelGameTextAction(source, actingPlayer, source.getCardId());
        action.appendEffect(new LoseForceEffect(action, scn.LS, amount));
        scn.carryOutEffectInPhaseActionByPlayer(actingPlayer, action);
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        return scn.GetLSLostPileCount() - before;
    }

    @Test
    public void ImperialAtrocityReducesForceLossFromOpponentsCardDuringOpponentsControlPhaseByOne() {
        assertEquals(2, forceLost(true, false, 3));
    }

    @Test
    public void ImperialAtrocityDoesNotReduceForceLossBelowOne() {
        assertEquals(1, forceLost(true, false, 1));
    }

    @Test
    public void ImperialAtrocityDoesNotReduceForceLossFromYourOwnCard() {
        assertEquals(3, forceLost(true, true, 3));
    }

    @Test
    public void ImperialAtrocityDoesNotReduceForceLossDuringYourOwnControlPhase() {
        assertEquals(3, forceLost(false, false, 3));
    }

    private VirtualTableScenario GetDeployScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("atrocity", "2240_86");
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
    public void ImperialAtrocityDeploysWhenAboutToLoseForceDuringOpponentsControlPhaseToReduceLossByTwo() {
        var scn = GetDeployScenario();
        var atrocity = scn.GetLSCard("atrocity");
        var source = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLSHand(atrocity);
        scn.SkipToDSTurn(Phase.CONTROL);
        int lost = scn.GetLSLostPileCount();
        var action = new TopLevelGameTextAction(source, scn.DS, source.getCardId());
        action.appendEffect(new LoseForceEffect(action, scn.LS, 3));
        scn.carryOutEffectInPhaseActionByPlayer(scn.DS, action);
        scn.PassResponses("FORCE_LOSS_INITIATED");
        assertTrue(scn.LSCardPlayAvailable(atrocity));
        scn.LSPlayCard(atrocity);
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();

        assertInZone(Zone.SIDE_OF_TABLE, atrocity);
        assertEquals(lost + 1, scn.GetLSLostPileCount());
    }

    @Test
    public void ImperialAtrocityMayNotDeployDuringYourOwnControlPhase() {
        var scn = GetDeployScenario();
        var atrocity = scn.GetLSCard("atrocity");
        var source = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLSHand(atrocity);
        scn.SkipToLSTurn(Phase.CONTROL);
        var action = new TopLevelGameTextAction(source, scn.LS, source.getCardId());
        action.appendEffect(new LoseForceEffect(action, scn.LS, 3));
        scn.carryOutEffectInPhaseActionByPlayer(scn.LS, action);
        scn.PassResponses("FORCE_LOSS_INITIATED");
        scn.DSPass();
        scn.LSExpectDecision("ABOUT_TO_LOSE_FORCE");
        assertFalse(scn.LSCardPlayAvailable(atrocity));
    }

    @Test
    public void ImperialAtrocityStatsIconsAndKeywordsAreCorrect() {
        var scn = GetDeployScenario();
        var card = scn.GetLSCard("atrocity").getBlueprint();

        assertEquals("Imperial Atrocity", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.IMMEDIATE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.SPECIAL_EDITION);
            add(Icon.LEGACY_BLOCK_4);
        }});
    }

    protected VirtualTableScenario GetVersionScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("senate", "12_75");
                    put("atrocity", "2240_86");
                    put("current", "1240_86");
                    put("original", "7_65");
                }},
                new HashMap<>() {{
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
    public void ImperialAtrocityIsTheSameCardWithTheOldText() {
        var scn = GetVersionScenario();
        LegacyVersionAsserts.assertVersionOf(scn.GetLSCard("current").getBlueprint(), scn.GetLSCard("atrocity").getBlueprint(),
                "If you are about to lose Force during opponent's control phase, deploy on table to reduce loss by 2. Whenever you lose Force during opponent's control phase (except from a Force drain at a battleground or your card) that loss is cumulatively -1 (to a minimum of 1).",
                "1240_86", "", LocalDate.of(2009, 12, 7), LocalDate.of(2013, 6, 14));
    }

    private PhysicalCardImpl otherCopyAfterTableChange(String key) {
        var scn = GetVersionScenario();
        var effect = scn.GetLSCard(key);
        var original = scn.GetLSCard("original");
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(effect, original);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveLocationToTable(scn.GetLSCard("senate"));
        scn.SkipToPhase(Phase.BATTLE);
        return original;
    }

    @Test
    public void ImperialAtrocityOriginalImperialAtrocityDoesNotCancelTheNonVirtualBlock4Card() {
        //test1: no "Non-[Virtual Block 4] ImperialAtrocity is canceled." on the original text
        assertInZone(Zone.SIDE_OF_TABLE, otherCopyAfterTableChange("atrocity")); //test1
    }

    @Test
    public void ImperialAtrocityCurrentImperialAtrocityCancelsTheNonVirtualBlock4Card() {
        assertInZone(Zone.LOST_PILE, otherCopyAfterTableChange("current"));
    }
}
