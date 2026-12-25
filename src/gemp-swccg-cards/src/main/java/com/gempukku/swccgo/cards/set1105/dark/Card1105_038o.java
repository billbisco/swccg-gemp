package com.gempukku.swccgo.cards.set1105.dark;

import com.gempukku.swccgo.logic.modifiers.MayNotPlayModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.effects.usage.OncePerTurnEffect;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.choose.TakeCardIntoHandFromReserveDeckEffect;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/**
 * Title: Flagship (V)
 * Text state: o (Original Virtual Set 5 slip (30 May 2003); docs/legacy-versions.md "Text states")
 * <p>
 * Also takes Tactical Recall and Field Promotion.
 */
public class Card1105_038o extends Card1105_038 {
    public Card1105_038o() {
        super();
        setGameText("Deploy on your Star Destroyer. This ship may draw one battle destiny if unable to otherwise (two if Executor). Once per turn, may [upload] one admiral, Tactical Recall, Field Promotion, or one card with Executor in its game text. Counter Assault may not be played. During your move phase, Landing Claw is canceled here.");
        setTextState(new TextState("1105_38", "Printed",
                "Original Virtual Set 5 slip (30 May 2003)",
                LocalDate.of(2003, 5, 30), LocalDate.of(2006, 12, 4)));
    }

    /** "Counter Assault may not be played", where the current text cancels it. */
    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, PhysicalCard self) {
        List<Modifier> modifiers = super.getGameTextWhileActiveInPlayModifiers(game, self);
        modifiers.add(new MayNotPlayModifier(self, Filters.Counter_Assault));
        return modifiers;
    }

    @Override
    protected List<TopLevelGameTextAction> getGameTextTopLevelActions(final String playerId, SwccgGame game, final PhysicalCard self, int gameTextSourceCardId) {
        GameTextActionId gameTextActionId = GameTextActionId.OVS__FLAGSHIP__UPLOAD_ADMIRAL_OR_EXECUTOR;
        if (GameConditions.isOncePerTurn(game, self, playerId, gameTextSourceCardId, gameTextActionId)
                && GameConditions.canTakeCardsIntoHandFromReserveDeck(game, playerId, self, gameTextActionId)) {
            final TopLevelGameTextAction action = new TopLevelGameTextAction(self, playerId, gameTextSourceCardId, gameTextActionId);
            action.setText("Take admiral or Executor-text card into hand");
            action.appendUsage(
                    new OncePerTurnEffect(action));
            action.appendEffect(
                    new TakeCardIntoHandFromReserveDeckEffect(action, playerId, Filters.or(Filters.admiral, Filters.title("Tactical Re-Call"), Filters.Field_Promotion, Filters.gameTextContains("Executor")), true));
            return Collections.singletonList(action);
        }
        return null;
    }
}
