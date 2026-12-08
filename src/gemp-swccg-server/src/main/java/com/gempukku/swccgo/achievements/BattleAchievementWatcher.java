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
import com.gempukku.swccgo.logic.timing.results.DestinyDrawnResult;
import com.gempukku.swccgo.logic.timing.results.DuelResultDeterminedResult;
import com.gempukku.swccgo.logic.timing.results.FiredWeaponResult;
import com.gempukku.swccgo.logic.timing.results.ForfeitedCardToLostPileFromTableResult;
import com.gempukku.swccgo.logic.timing.results.ForfeitedCardToUsedPileFromTableResult;
import com.gempukku.swccgo.logic.timing.results.HitResult;
import com.gempukku.swccgo.logic.timing.results.LightsaberCombatEndedResult;
import com.gempukku.swccgo.logic.timing.results.LostCardFromTableResult;
import com.gempukku.swccgo.logic.timing.results.PlacedCardOutOfPlayFromTableResult;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Turns engine results the game already emits into achievement earns.
 * Called while the battle or combat state is still on the game. swccg-guild/work#1578.
 */
public final class BattleAchievementWatcher implements AchievementListener {
    private final com.gempukku.swccgo.game.SwccgGameMediator _mediator;
    /** Card id of a character hit this battle, and the player whose weapon hit them. */
    private final Map<Integer, String> _hitBy = new HashMap<Integer, String>();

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
        else if (result instanceof FiredWeaponResult fired)
            onFired(game, format, fired);
        else if (result instanceof LostCardFromTableResult lost)
            onLeftTable(game, format, lost.getCard(), lost.getPerformingPlayerId());
        else if (result instanceof ForfeitedCardToLostPileFromTableResult forfeited)
            onLeftTable(game, format, forfeited.getCard(), forfeited.getPerformingPlayerId());
        else if (result instanceof ForfeitedCardToUsedPileFromTableResult forfeited)
            onLeftTable(game, format, forfeited.getCard(), forfeited.getPerformingPlayerId());
        else if (result instanceof DestinyDrawnResult drawn)
            onSubstitute(format, drawn);
        else if (result instanceof PlacedCardOutOfPlayFromTableResult placed)
            onPlacedOutOfPlay(format, placed);
        else if (result instanceof LightsaberCombatEndedResult)
            onLightsaber(game, format);
        else if (result instanceof DuelResultDeterminedResult duel)
            onDuel(format, duel);
        else if (result instanceof BlownAwayCalculateForceLossStepResult blown)
            onBlownAway(game, format, blown);
    }

    @Override
    public void onFact(SwccgGame game, String playerId, String factId) {
        if (!"hidden-weapons".equals(factId) || !FormatLadder.allows(formatCode(game), FormatLadder.ENHANCED_JABBAS_PALACE))
            return;
        give(RecordedFactAwards.hiddenWeapons(playerId));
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
        String winner = state.isWinner(dark) ? dark : (state.isWinner(light) ? light : null);
        String loser = state.isLoser(dark) ? dark : (state.isLoser(light) ? light : null);
        if (winner != null) {
            Float ability = state.getAbilityWhenResultDetermined(winner);
            if (ability != null && ability == 0f)
                give(RecordedFactAwards.abilityZero(winner, loser));
        }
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
        _hitBy.put(target.getCardId(), by.getOwner());
        if (hit.getCauseCard() != null)
            give(SpecialBattleAwards.fromHit(hit.getCauseCard().getTitle(), hit.getCauseCard().getOwner(), by.getOwner(), target.getOwner()));
    }

    private void onFired(SwccgGame game, String format, FiredWeaponResult fired) {
        if (!FormatLadder.allows(format, FormatLadder.CLOUD_CITY) || fired.getCauseCard() == null || fired.getTargetsNotHit() == null)
            return;
        String title = fired.getCauseCard().getTitle();
        String owner = fired.getCauseCard().getOwner();
        for (PhysicalCard missed : fired.getTargetsNotHit()) {
            if (missed != null && Filters.character.accepts(game, missed))
                give(SpecialBattleAwards.fromMiss(title, owner, missed.getOwner()));
        }
    }

    private void onLeftTable(SwccgGame game, String format, PhysicalCard card, String performingPlayer) {
        if (!FormatLadder.allows(format, FormatLadder.CLOUD_CITY) || card == null || !Filters.character.accepts(game, card))
            return;
        String hitter = _hitBy.remove(card.getCardId());
        if (card.wasPreviouslyHit() || card.isHit())
            give(RecordedFactAwards.operate(hitter != null ? hitter : performingPlayer));
        BattleState battle = game.getGameState().getBattleState();
        if (battle != null && battle.wasForfeitedToAttrition(card))
            give(RecordedFactAwards.attrition(card.getOwner(), game.getOpponent(card.getOwner())));
    }

    private void onSubstitute(String format, DestinyDrawnResult drawn) {
        if (!FormatLadder.allows(format, FormatLadder.CLOUD_CITY) || drawn.isCanceled() || !drawn.wasSubstituteInsteadOfDraw())
            return;
        give(RecordedFactAwards.substitution(drawn.getPerformingPlayerId()));
    }

    private void onPlacedOutOfPlay(String format, PlacedCardOutOfPlayFromTableResult placed) {
        if (!FormatLadder.allows(format, FormatLadder.REFLECTIONS_GOLD))
            return;
        String cause = placed.getCauseCard() == null ? null : placed.getCauseCard().getTitle();
        String placedTitle = placed.getCard() == null ? null : placed.getCard().getTitle();
        give(RecordedFactAwards.chosenOne(placed.getPerformingPlayerId(), cause, placedTitle));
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
