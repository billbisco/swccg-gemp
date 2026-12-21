package com.gempukku.swccgo.achievements.modules;

import com.gempukku.swccgo.achievements.BattleAchievementWatcher;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.ModifierType;
import com.gempukku.swccgo.logic.timing.AchievementListener;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.results.AboutToUseCombatCardInsteadOfDestinyDrawResult;
import com.gempukku.swccgo.logic.timing.results.BlownAwayCalculateForceLossStepResult;
import com.gempukku.swccgo.logic.timing.results.DuelInitiatedResult;
import com.gempukku.swccgo.logic.timing.results.DuelResultDeterminedResult;
import com.gempukku.swccgo.logic.timing.results.LightsaberCombatInitiatedResult;
import com.gempukku.swccgo.logic.timing.results.LightsaberCombatResultDeterminedResult;
import com.gempukku.swccgo.logic.timing.results.LostCardFromTableResult;
import com.gempukku.swccgo.logic.timing.results.LostForceResult;
import com.gempukku.swccgo.logic.timing.results.RetrieveForceResult;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Batch 20 (swccg-guild/work#1697): Epic Events and signature Effects, first half (rows 1 to 12 of section 8 of
 * achievement-tests/proposals/strategy-and-card-types.md). Rows are in catalog-b20.json. Every row is earned at most
 * once per player per game.
 */
public final class Batch20Module implements AchievementListener {
    static final String FOCUS = "your-focus-determines-your-reality";
    static final String FEAR_ALLY = "fear-is-my-ally";
    static final String ANAKIN = "im-a-person-and-my-name-is-anakin";
    static final String CREDIT = "can-you-spare-a-credit";
    static final String SPARSELY = "tatooine-is-sparsely-populated";
    static final String ALDERAAN = "youre-far-too-trusting";
    static final String DANTOOINE = "dantooine-is-not-too-remote";
    static final String DEMONSTRATION = "an-effective-demonstration";
    static final String FIREPOWER = "now-witness-the-firepower";
    static final String TERROR = "cried-out-in-terror";
    static final String OPERATIONAL = "its-operational";
    static final String TRAP = "its-a-trap";
    static final String OBI_WAN = "help-me-obi-wan-kenobi";
    static final String ONLY_HOPE = "youre-my-only-hope";
    static final String EVACUATION = "begin-the-evacuation";
    static final String SPICE_MINES = "sent-to-the-spice-mines";
    static final String SMASHED = "smashed-into-who-knows-what";

    private static final String INNER_STRENGTH = "Inner Strength";
    private static final String DEEP_HATRED = "Deep Hatred";
    private static final String COMMENCE = "Commence Primary Ignition";
    private static final String TTO = "That Thing's Operational";
    private static final String SPICE_MINES_TITLE = "Spice Mines Of Kessel";

    private final BattleAchievementWatcher.Earn _earn;
    /** player + '\0' + achievement id: each row is earned once per player per game. */
    private final Set<String> _given = new HashSet<>();
    /** Players who used a combat card in the current duel or lightsaber combat, with the row it can earn. */
    private final Map<String, String> _combatCardUsers = new HashMap<>();
    /** Planet systems blown away this game, per player who blew them away. */
    private final Map<String, Set<Integer>> _planetsBlownAway = new HashMap<>();

    public Batch20Module(BattleAchievementWatcher.Earn earn) {
        _earn = earn;
    }

    @Override
    public void onEffectResult(SwccgGame game, EffectResult result) {
        if (result instanceof RetrieveForceResult retrieved)
            onRetrieved(retrieved);
        else if (result instanceof LostForceResult lost)
            onLostForce(lost);
        else if (result instanceof LostCardFromTableResult lost)
            onLostFromTable(lost);
        else if (result instanceof BlownAwayCalculateForceLossStepResult blown)
            onBlownAway(game, blown);
        else if (result instanceof AboutToUseCombatCardInsteadOfDestinyDrawResult combatCard)
            onCombatCard(combatCard);
        else if (result instanceof LightsaberCombatInitiatedResult || result instanceof DuelInitiatedResult)
            _combatCardUsers.clear();
        else if (result instanceof LightsaberCombatResultDeterminedResult combat)
            onCombatWon(combat.getWinner());
        else if (result instanceof DuelResultDeterminedResult duel)
            onCombatWon(duel.getWinner());
    }

    @Override
    public void onFact(SwccgGame game, String playerId, String factId) {
        if (playerId == null || factId == null || !factId.startsWith("used-opponents-force|"))
            return;
        give(game.getOpponent(playerId), SPARSELY, null);
        // The cards that let this player use the opponent's Force right now: If The Trace Was Correct or Beggar (the
        // Beggar & Revolution combo card counts as Beggar).
        for (Modifier modifier : game.getModifiersQuerying().getModifiers(game.getGameState(), ModifierType.MAY_USE_OPPONENTS_FORCE)) {
            PhysicalCard source = modifier.isForPlayer(playerId) ? modifier.getSource(game.getGameState()) : null;
            String title = source == null ? null : source.getTitle();
            if (title != null && (title.equals("Beggar") || title.equals("Beggar & Revolution") || title.equals("If The Trace Was Correct"))) {
                give(playerId, CREDIT, title);
                return;
            }
        }
    }

    private void onRetrieved(RetrieveForceResult retrieved) {
        PhysicalCard source = retrieved.getSourceCard();
        String player = retrieved.getPerformingPlayerId();
        if (source == null || source.getTitle() == null || player == null || !player.equals(source.getOwner()))
            return;
        // One result per card retrieved; the amount is the cards retrieved so far by this retrieval.
        int amount = retrieved.getAmountOfForceRetrieved();
        switch (source.getTitle()) {
            case "I Did It!" -> give(player, ANAKIN, String.valueOf(amount));
            case "Death Star Plans" -> give(player, OBI_WAN, null);
            case "Our Most Desperate Hour" -> {
                if (amount >= 6)
                    give(player, ONLY_HOPE, String.valueOf(amount));
            }
            case "The First Transport Is Away!" -> {
                if (amount >= 6)
                    give(player, EVACUATION, String.valueOf(amount));
            }
            case SPICE_MINES_TITLE -> give(player, SPICE_MINES, null);
            default -> {
            }
        }
    }

    private void onLostForce(LostForceResult lost) {
        PhysicalCard source = lost.getSourceCard();
        String victim = lost.getPerformingPlayerId();
        if (source == null || victim == null || !TTO.equals(source.getTitle()) || victim.equals(source.getOwner()))
            return;
        // The amount lost so far in this one Force loss.
        if (lost.getAmountOfForceLost() >= 3) { // Bill 21 Dec 2026: 3 (was 4)
            give(source.getOwner(), OPERATIONAL, String.valueOf(lost.getAmountOfForceLost()));
            give(victim, TRAP, String.valueOf(lost.getAmountOfForceLost()));
        }
    }

    /** Spice Mines Of Kessel loses its captive when the captive and trooper reach it. */
    private void onLostFromTable(LostCardFromTableResult lost) {
        PhysicalCard source = lost.getSourceCard();
        PhysicalCard card = lost.getCard();
        if (source == null || card == null || card.getOwner() == null || !SPICE_MINES_TITLE.equals(source.getTitle()) || card.getOwner().equals(source.getOwner()))
            return;
        give(card.getOwner(), SMASHED, card.getTitle());
    }

    private void onBlownAway(SwccgGame game, BlownAwayCalculateForceLossStepResult blown) {
        PhysicalCard card = blown.getBlownAwayCard();
        String performer = blown.getPerformingPlayerId();
        if (card == null || performer == null || !Filters.planet_system.accepts(game, card))
            return;
        String opponent = game.getOpponent(performer);
        String sourceTitle = blown.getSourceCard() == null ? null : blown.getSourceCard().getTitle();
        if ("Alderaan".equals(card.getTitle()) && COMMENCE.equals(sourceTitle))
            give(performer, ALDERAAN, null);
        if ("Dantooine".equals(card.getTitle())) {
            if (COMMENCE.equals(sourceTitle))
                give(performer, DANTOOINE, null);
            give(opponent, DEMONSTRATION, null);
        }
        Set<Integer> planets = _planetsBlownAway.computeIfAbsent(performer, key -> new HashSet<>());
        planets.add(card.getCardId());
        if (planets.size() >= 2) {
            give(performer, FIREPOWER, String.valueOf(planets.size()));
            give(opponent, TERROR, String.valueOf(planets.size()));
        }
    }

    private void onCombatCard(AboutToUseCombatCardInsteadOfDestinyDrawResult combatCard) {
        PhysicalCard source = combatCard.getSourceCard();
        String player = combatCard.getPerformingPlayerId();
        if (source == null || player == null)
            return;
        if (INNER_STRENGTH.equals(source.getTitle()))
            _combatCardUsers.put(player, FOCUS);
        else if (DEEP_HATRED.equals(source.getTitle()))
            _combatCardUsers.put(player, FEAR_ALLY);
    }

    private void onCombatWon(String winner) {
        String row = winner == null ? null : _combatCardUsers.get(winner);
        _combatCardUsers.clear();
        if (row != null)
            give(winner, row, null);
    }

    private void give(String player, String achievementId, String detail) {
        if (player != null && _given.add(player + "\0" + achievementId))
            _earn.earn(player, achievementId, detail);
    }
}
