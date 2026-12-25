package com.gempukku.swccgo.cards.textstates;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.LoseForceEffect;
import com.gempukku.swccgo.logic.modifiers.ModifierType;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;

import java.util.List;
import java.util.function.BooleanSupplier;

import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertTrue;

/** What the "played" text-state tests share: finding cards in searches, and questions to the engine. */
public abstract class PlayedTextStateTestBase extends ModernTextStateTestBase {
    protected static final String TROOPER = "1_194";
    protected static final String REBEL_TROOPER = "1_28";
    protected static final String LUKE = "1_19";
    protected static final String VADER = "1_168";
    protected static final String HAN = "1_11";

    /** Cloud City: Chasm Walkway */
    protected static PhysicalCardImpl light(VirtualTableScenario scn) {
        return scn.GetLSStartingLocation();
    }

    /** Tatooine: Marketplace */
    protected static PhysicalCardImpl dark(VirtualTableScenario scn) {
        return scn.GetDSStartingLocation();
    }

    /** The cards that the test will search for may have been drawn or activated as Force: back they go. */
    protected static void inReserveDeck(VirtualTableScenario scn, PhysicalCardImpl... cards) {
        for (PhysicalCardImpl card : cards)
            if (List.of(Zone.FORCE_PILE, Zone.TOP_OF_FORCE_PILE, Zone.USED_PILE, Zone.TOP_OF_USED_PILE, Zone.HAND).contains(card.getZone()))
                scn.MoveCardsToTopOfOwnReserveDeck(card);
    }

    protected static boolean inUsedPile(PhysicalCardImpl card) {
        return card.getZone() == Zone.USED_PILE || card.getZone() == Zone.TOP_OF_USED_PILE;
    }

    /** Uses the action, then chooses this card from the pile that it searches. */
    protected static void search(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text, PhysicalCardImpl found) {
        inReserveDeck(scn, found);
        use(scn, player, card, text);
        choose(scn, player, found);
    }

    protected static void use(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        assertTrue("not offered: " + text + " but " + scn.GetAvailableActions(player), scn.ActionAvailable(player, card, text));
        if (player.equals(DS)) scn.DSUseCardAction(card, text);
        else scn.LSUseCardAction(card, text);
    }

    /** Takes default choices until the player may choose this card, and chooses it. */
    protected static void choose(VirtualTableScenario scn, String player, PhysicalCardImpl found) {
        for (int i = 0; i < 20 && !mayChoose(scn, player, found); i++)
            step(scn);
        assertTrue("may not choose " + found.getTitle() + ": " + scn.DescribeDecision(scn.GetDecidingPlayer()), mayChoose(scn, player, found));
        pick(scn, player, found);
    }

    private static void pick(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        if (player.equals(DS)) scn.DSChooseCards(card);
        else scn.LSChooseCards(card);
    }

    /** Takes default choices, and chooses the card if asked, until it is there. */
    protected static void chooseUntil(VirtualTableScenario scn, String player, BooleanSupplier end, PhysicalCardImpl... cards) {
        for (int i = 0; i < 40 && !end.getAsBoolean(); i++) {
            PhysicalCardImpl next = null;
            for (PhysicalCardImpl card : cards)
                if (next == null && mayChoose(scn, player, card)) next = card;
            if (next != null) pick(scn, player, next);
            else step(scn);
        }
        assertTrue("end not reached: " + scn.DescribeDecision(scn.GetDecidingPlayer()), end.getAsBoolean());
    }

    /** Uses the action and stops when the player sees the cards of the pile that it searches. */
    protected static void look(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        use(scn, player, card, text);
        for (int i = 0; i < 20 && (scn.GetAwaitingDecision(player) == null || !scn.GetAwaitingDecision(player).getDecisionParameters().containsKey("selectable")); i++)
            step(scn);
    }

    protected static ModifiersQuerying query(VirtualTableScenario scn) {
        return scn.game().getModifiersQuerying();
    }

    protected static float drainAmount(VirtualTableScenario scn, PhysicalCardImpl location, String player) {
        return query(scn).getForceDrainAmount(scn.gameState(), location, player);
    }

    protected static float immuneToAttritionLessThan(VirtualTableScenario scn, PhysicalCardImpl card) {
        return query(scn).getImmunityToAttritionLessThan(scn.gameState(), card);
    }

    protected static boolean totallyImmune(VirtualTableScenario scn, PhysicalCardImpl card) {
        return query(scn).hasAnyImmunityToAttrition(scn.gameState(), card);
    }

    protected static float deployCost(VirtualTableScenario scn, PhysicalCardImpl card, PhysicalCardImpl target) {
        return query(scn).getDeployCost(scn.gameState(), card, card, target, false, null, false, 0, null, false);
    }

    /** An effect of this card makes the player lose Force; returns how much was lost after default choices. */
    protected static int loses(VirtualTableScenario scn, String player, int amount, PhysicalCardImpl source) {
        boolean dark = player.equals(DS);
        int lost = dark ? scn.GetDSLostPileCount() : scn.GetLSLostPileCount();
        String turnPlayer = scn.GetCurrentPlayer();
        scn.ExecuteAdHocEffect(turnPlayer, source, new LoseForceEffect(new TopLevelGameTextAction(source, turnPlayer, source.getCardId()), player, amount));
        payAll(scn);
        return (dark ? scn.GetDSLostPileCount() : scn.GetLSLostPileCount()) - lost;
    }

    protected static void payAll(VirtualTableScenario scn) {
        for (int i = 0; i < 40 && (scn.AwaitingDSForceLossPayment() || scn.AwaitingLSForceLossPayment()
                || scn.GetCurrentDecision().getText().contains("esponse")); i++) {
            if (scn.AwaitingDSForceLossPayment()) scn.DSPayForceLossFromReserveDeck();
            else if (scn.AwaitingLSForceLossPayment()) scn.LSPayForceLossFromReserveDeck();
            else step(scn);
        }
    }

    protected static boolean mayNotMoveAway(VirtualTableScenario scn, PhysicalCardImpl card) {
        return !query(scn).getModifiersAffectingCard(scn.gameState(), ModifierType.MAY_NOT_MOVE_AWAY_FROM_LOCATION, card).isEmpty();
    }

    protected static void toTurn(VirtualTableScenario scn, String player, Phase phase) {
        if (player.equals(DS)) scn.SkipToDSTurn(phase);
        else scn.SkipToLSTurn(phase);
    }
}
