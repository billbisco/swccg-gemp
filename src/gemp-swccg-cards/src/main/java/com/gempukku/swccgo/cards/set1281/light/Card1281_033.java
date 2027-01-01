package com.gempukku.swccgo.cards.set1281.light;

import com.gempukku.swccgo.logic.actions.CancelCardActionBuilder;
import com.gempukku.swccgo.logic.timing.Effect;
import com.gempukku.swccgo.cards.AbstractImmediateEffect;
import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.PlayCardZoneOption;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.actions.PlayCardAction;
import com.gempukku.swccgo.logic.effects.LoseForceEffect;
import com.gempukku.swccgo.logic.effects.LoseForceTargetingCardEffect;
import com.gempukku.swccgo.logic.effects.ReduceForceLossEffect;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.results.AboutToLoseForceNotFromBattleDamageResult;

import java.util.Collections;
import java.util.List;

/**
 * Set: Virtual Block 8.1
 * Type: Effect
 * Subtype: Immediate
 * Title: Redeemed Apprentice
 * Every publication is a version (Bill, 2026-11-11): the Virtual Cards Master List (2013-04-27, PC-E2) repeats the
 * release-sheet wording word for word (2281_33) and is the current text; the PC website card-list text
 * (PC-E1) is 2281_1033. Same play.
 */
public class Card1281_033 extends AbstractImmediateEffect {
    public Card1281_033() {
        super(Side.LIGHT, 4, PlayCardZoneOption.YOUR_SIDE_OF_TABLE, "Redeemed Apprentice", Uniqueness.UNIQUE, ExpansionSet.VIRTUAL_BLOCK_8_1, Rarity.V);
        setLore("'I know there is good in you. The Emperor hasn't driven it from you fully.'");
        setGameText("If you just forfeited a character (or opponent just drew destiny for Elis Helrot) deploy on table. Whenever you must lose Force from a [Virtual Block 4] objective targeting your non-Jedi character, reduce loss by 1. Elis Helrot and Nabrun Leids are canceled. (Immune to Control.)");
        addIcon(Icon.DEATH_STAR_II);
        addImmuneToCardTitle(Title.Control);
    }

    @Override
    protected List<PlayCardAction> getGameTextOptionalAfterActions(final String playerId, SwccgGame game, EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        String opponent = game.getOpponent(playerId);
        if (TriggerConditions.justForfeited(game, effectResult, playerId, Filters.character)
                || TriggerConditions.isDestinyJustDrawnFor(game, effectResult, opponent, Filters.Elis_Helrot)) {
            PlayCardAction action = getPlayCardAction(playerId, game, self, self, false, 0, null, null, null, null, null, false, 0, null, null);
            if (action != null) {
                action.setText("Deploy due to " + GameUtils.getFullName(self));
                return Collections.singletonList(action);
            }
        }
        return null;
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredBeforeTriggers(SwccgGame game, Effect effect, PhysicalCard self, int gameTextSourceCardId) {
        if (TriggerConditions.isPlayingCard(game, effect, Filters.or(Filters.Elis_Helrot, Filters.Nabrun_Leids))
                && GameConditions.canCancelCardBeingPlayed(game, self, effect)) {
            RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(self, gameTextSourceCardId);
            CancelCardActionBuilder.buildCancelCardBeingPlayedAction(action, effect);
            return Collections.singletonList(action);
        }
        return null;
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredAfterTriggers(SwccgGame game, EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        GameTextActionId gameTextActionId = GameTextActionId.LEGACY__REDEEMED_APPRENTICE__REDUCE_FORCE_LOSS;
        String playerId = self.getOwner();
        // Whenever you must lose Force from a [Virtual Block 4] objective targeting your non-Jedi character, reduce that loss by 1.
        if (TriggerConditions.isAboutToLoseForceFromCard(game, effectResult, playerId, Filters.and(Filters.Objective, Icon.LEGACY_BLOCK_4))
                && isLossTargetingYourNonJediCharacter(game, effectResult, playerId)
                && GameConditions.canReduceForceLoss(game)) {
            RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(self, gameTextSourceCardId, gameTextActionId);
            action.setText("Reduce Force loss by 1");
            action.appendEffect(new ReduceForceLossEffect(action, playerId, 1));
            return Collections.singletonList(action);
        }
        return null;
    }

    private static boolean isLossTargetingYourNonJediCharacter(SwccgGame game, EffectResult effectResult, String playerId) {
        if (!(effectResult instanceof AboutToLoseForceNotFromBattleDamageResult))
            return false;
        LoseForceEffect loseForceEffect = ((AboutToLoseForceNotFromBattleDamageResult) effectResult).getLoseForceEffect();
        if (!(loseForceEffect instanceof LoseForceTargetingCardEffect))
            return false;
        PhysicalCard targetedCard = ((LoseForceTargetingCardEffect) loseForceEffect).getTargetedCard();
        return targetedCard != null
                && playerId.equals(targetedCard.getOwner())
                && Filters.and(Filters.character, Filters.not(Filters.Jedi)).accepts(game, targetedCard);
    }
}
