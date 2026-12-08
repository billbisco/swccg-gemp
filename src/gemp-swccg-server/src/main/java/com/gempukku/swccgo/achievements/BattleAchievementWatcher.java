package com.gempukku.swccgo.achievements;

import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.BattleState;
import com.gempukku.swccgo.game.state.LightsaberCombatState;
import com.gempukku.swccgo.logic.timing.AchievementListener;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.results.BattleEndedResult;
import com.gempukku.swccgo.logic.timing.results.BattleInitiatedResult;
import com.gempukku.swccgo.logic.timing.results.BlownAwayCalculateForceLossStepResult;
import com.gempukku.swccgo.logic.timing.results.DuelResultDeterminedResult;
import com.gempukku.swccgo.logic.timing.results.HitResult;
import com.gempukku.swccgo.logic.timing.results.LightsaberCombatEndedResult;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Turns engine results the game already emits into achievement earns.
 * Called while the battle or combat state is still on the game. swccg-guild/work#1578.
 */
public final class BattleAchievementWatcher implements AchievementListener {
    private final com.gempukku.swccgo.game.SwccgGameMediator _mediator;

    public BattleAchievementWatcher(com.gempukku.swccgo.game.SwccgGameMediator mediator) {
        _mediator = mediator;
    }

    @Override
    public void onEffectResult(SwccgGame game, EffectResult result) {
        String format = formatCode(game);
        if (result instanceof BattleEndedResult ended)
            onBattleEnded(game, format, ended);
        else if (result instanceof BattleInitiatedResult)
            onBattleStarted(game, format, result.getPerformingPlayerId());
        else if (result instanceof HitResult hit)
            onHit(game, format, hit);
        else if (result instanceof LightsaberCombatEndedResult)
            onLightsaber(game, format);
        else if (result instanceof DuelResultDeterminedResult duel)
            onDuel(format, duel);
        else if (result instanceof BlownAwayCalculateForceLossStepResult blown)
            onBlownAway(game, format, blown);
    }

    private void onBattleEnded(SwccgGame game, String format, BattleEndedResult ended) {
        if (!FormatLadder.allows(format, FormatLadder.CLOUD_CITY))
            return;
        BattleState state = ended.getBattleState();
        if (state == null || state.isCanceled())
            return;
        String dark = game.getDarkPlayer();
        String light = game.getLightPlayer();
        give(BattleDamageAwards.from(dark, light, state.getBattleDamageTotal(game, dark), state.getBattleDamageTotal(game, light)));
        give(BattleDestinyAwards.from(dark, light,
                state.getNumBattleDestinyDrawn(dark), state.getBattleDestinyDrawsValues(dark),
                state.getNumBattleDestinyDrawn(light), state.getBattleDestinyDrawsValues(light)));
        give(AttritionAbilityAwards.inForce(dark, participating(state, dark)));
        give(AttritionAbilityAwards.inForce(light, participating(state, light)));
    }

    private void onBattleStarted(SwccgGame game, String format, String player) {
        if (!FormatLadder.allows(format, FormatLadder.CLOUD_CITY) || player == null)
            return;
        give(BattlesStartedAwards.from(player, game.getModifiersQuerying().getNumBattlesInitiatedThisTurn(player)));
    }

    private void onHit(SwccgGame game, String format, HitResult hit) {
        if (!FormatLadder.allows(format, FormatLadder.CLOUD_CITY))
            return;
        PhysicalCard target = hit.getCardHit();
        PhysicalCard by = hit.getHitByCard();
        if (target == null || by == null || !Filters.character.accepts(game, target))
            return;
        if (hit.getHitByPermanentWeapon() == null && !Filters.weapon.accepts(game, by))
            return;
        give(WeaponHitAwards.from(by.getOwner(), target.getOwner()));
    }

    private void onLightsaber(SwccgGame game, String format) {
        if (!FormatLadder.allows(format, FormatLadder.REFLECTIONS_GOLD))
            return;
        LightsaberCombatState state = game.getGameState().getLightsaberCombatState();
        if (state == null || state.getWinner() == null || state.getLoser() == null)
            return;
        give(LightsaberAwards.from(state.getWinner(), state.getLoser(),
                state.getFinalLightsaberCombatTotal(state.getWinner()),
                state.getFinalLightsaberCombatTotal(state.getLoser())));
    }

    private void onDuel(String format, DuelResultDeterminedResult duel) {
        if (!FormatLadder.allows(format, FormatLadder.REFLECTIONS_GOLD))
            return;
        PhysicalCard winner = duel.getWinningCharacter();
        PhysicalCard loser = duel.getLosingCharacter();
        give(SpecialBattleAwards.fromDuel(
                winner == null ? null : winner.getTitle(),
                winner == null ? null : winner.getOwner(),
                loser == null ? null : loser.getOwner(),
                true));
    }

    private static List<AttritionAbilityAwards.ParticipatingCard> participating(BattleState state, String player) {
        Collection<PhysicalCard> cards = state.getCardsParticipatingWhenResultDetermined(player);
        if (cards == null || cards.isEmpty())
            cards = state.getCardsParticipating(player);
        List<AttritionAbilityAwards.ParticipatingCard> rows = new ArrayList<>();
        if (cards == null)
            return rows;
        for (PhysicalCard card : cards) {
            if (card == null || card.getBlueprint() == null)
                continue;
            boolean unique = card.getBlueprint().getUniqueness() == Uniqueness.UNIQUE;
            rows.add(new AttritionAbilityAwards.ParticipatingCard(card.getTitle(), unique));
        }
        return rows;
    }

    private void onBlownAway(SwccgGame game, String format, BlownAwayCalculateForceLossStepResult blown) {
        PhysicalCard card = blown.getBlownAwayCard();
        if (card == null)
            return;
        boolean deathStar = Filters.Death_Star_system.accepts(game, card);
        boolean deathStarII = Filters.Death_Star_II_system.accepts(game, card);
        if (deathStar && !FormatLadder.allows(format, FormatLadder.CLOUD_CITY))
            deathStar = false;
        if (deathStarII && !FormatLadder.allows(format, FormatLadder.DEATH_STAR_II))
            deathStarII = false;
        if (!deathStar && !deathStarII)
            return;
        String sourceTitle = blown.getSourceCard() == null ? null : blown.getSourceCard().getTitle();
        give(DeathStarAwards.from(blown.getPerformingPlayerId(), card.getOwner(), deathStar, deathStarII, sourceTitle));
    }

    private void give(List<EarnedAchievement> awards) {
        for (EarnedAchievement award : awards)
            _mediator.earnAchievement(award.playerId(), award.achievementId(), award.detail());
    }

    private static String formatCode(SwccgGame game) {
        if (game.getFormat() == null)
            return null;
        return game.getFormat().getBaseCode();
    }
}
