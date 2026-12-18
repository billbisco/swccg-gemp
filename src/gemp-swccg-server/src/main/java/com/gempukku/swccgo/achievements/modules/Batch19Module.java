package com.gempukku.swccgo.achievements.modules;

import com.gempukku.swccgo.achievements.BattleAchievementWatcher;
import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.timing.AchievementListener;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.results.ConvertLocationResult;
import com.gempukku.swccgo.logic.timing.results.HypoQuestionAnsweredResult;
import com.gempukku.swccgo.logic.timing.results.LookedAtCardsInCardPileResult;
import com.gempukku.swccgo.logic.timing.results.LostForceResult;
import com.gempukku.swccgo.logic.timing.results.MovedResult;
import com.gempukku.swccgo.logic.timing.results.PlayCardResult;
import com.gempukku.swccgo.logic.timing.results.PutCardToHandFromOffTableResult;
import com.gempukku.swccgo.logic.timing.results.ReturnedCardToHandFromOffTableResult;
import com.gempukku.swccgo.logic.timing.results.ReturnedCardToHandFromTableResult;

import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Batch 19 (swccg-guild/work#1696): hand and pile play, Effects, Defensive Shields and deck variety, and locations,
 * from achievement-tests/proposals/strategy-and-card-types.md sections 4, 7 and 14. Rows are in catalog-b19.json.
 * Every row is earned at most once per player per game.
 */
public final class Batch19Module implements AchievementListener {
    static final String PATIENCE = "patience-you-must-have";
    static final String YOUR_HIGHNESS = "and-now-your-highness";
    static final String INTERROGATED = "interrogated";
    static final String ALWAYS_IN_MOTION = "always-in-motion-is-the-future";
    static final String BEWARE = "beware-of-the-dark-side";
    static final String DO_OR_DO_NOT = "do-or-do-not-there-is-no-try";
    static final String FUN_BEGINS = "heres-where-the-fun-begins";
    static final String WOOKIEE = "its-not-wise-to-upset-a-wookiee";
    static final String PIECE_OF_JUNK = "what-a-piece-of-junk";
    static final String PHANTOM_MENACE = "the-phantom-menace";
    static final String ANGLE_SHIELD = "angle-the-deflector-shield";
    static final String FULL_SHIELDS = "full-deflector-shields";
    static final String QUICK_REFLEXES = "such-quick-reflexes";
    static final String AS_PLANNED = "exactly-as-planned";
    static final String THREE_UTINNIS = "three-utinnis";
    static final String CRUDE = "crude-but-adequate";
    static final String HOLD_THE_PLANET = "hold-the-planet";

    private static final String HYPO = "Hypo";
    /** Always In Motion Is The Future: the three peeking devices. */
    private static final Set<String> PEEK_DEVICES = Set.of("Electrobinoculars", "Maul's Electrobinoculars", "Droid Sensorscope");
    private static final String THIS_PLACE = "This Place Can Be A Little Rough";

    private final BattleAchievementWatcher.Earn _earn;
    /** player + '\0' + achievement id: each row is earned once per player per game. */
    private final Set<String> _given = new HashSet<>();
    /** Electrobinoculars, Maul's Electrobinoculars and Droid Sensorscope uses this game, per player. */
    private final Map<String, Integer> _peeks = new HashMap<>();
    /** Card types played or deployed this game, per player. */
    private final Map<String, Set<CardCategory>> _types = new HashMap<>();
    /** Immediate Effects deployed this game, per player. */
    private final Map<String, Integer> _immediates = new HashMap<>();
    /** Utinni Effects played this game, per owner. */
    private final Map<String, Integer> _utinnis = new HashMap<>();

    public Batch19Module(BattleAchievementWatcher.Earn earn) {
        _earn = earn;
    }

    @Override
    public void onEffectResult(SwccgGame game, EffectResult result) {
        if (result instanceof PutCardToHandFromOffTableResult
                || result instanceof ReturnedCardToHandFromTableResult
                || result instanceof ReturnedCardToHandFromOffTableResult)
            checkHands(game);
        else if (result instanceof PlayCardResult played)
            onPlayed(game, played);
        else if (result instanceof HypoQuestionAnsweredResult answered)
            onHypo(game, answered.getPerformingPlayerId());
        else if (result instanceof LostForceResult lost)
            onLostForce(game, lost);
        else if (result instanceof ConvertLocationResult converted)
            onConverted(converted);
        else if (result instanceof LookedAtCardsInCardPileResult looked)
            onLooked(looked);
        else if (result instanceof MovedResult moved)
            onMoved(game, moved);
    }

    @Override
    public void onCardFact(SwccgGame game, String playerId, String factId, PhysicalCard card) {
        if (factId == null || playerId == null)
            return;
        switch (factId) {
            case "interrupt-played" -> addType(playerId, CardCategory.INTERRUPT);
            case "took-into-hand-from-own-pile" -> give(playerId, DO_OR_DO_NOT, card == null ? null : card.getTitle());
            case "interrupt-played-from-lost-pile" -> {
                if (hasOnTable(game, playerId, THIS_PLACE))
                    give(playerId, FUN_BEGINS, card == null ? null : card.getTitle());
            }
            // A card's action made a player re-circulate; the end-of-turn re-circulation has no source card.
            case "recirculated-by-card" -> give(playerId, BEWARE, card == null ? null : card.getTitle());
            case "savrip-forfeit" -> give(playerId, WOOKIEE, card == null ? null : card.getTitle());
            default -> {
            }
        }
    }

    /** Electrobinoculars, Maul's Electrobinoculars or Droid Sensorscope peeked at a card pile for its owner. */
    private void onLooked(LookedAtCardsInCardPileResult looked) {
        PhysicalCard source = looked.getSource();
        String player = looked.getPerformingPlayerId();
        if (source == null || player == null || !player.equals(source.getOwner()) || !PEEK_DEVICES.contains(source.getTitle()))
            return;
        int uses = _peeks.merge(player, 1, Integer::sum);
        if (uses >= 3)
            give(player, ALWAYS_IN_MOTION, String.valueOf(uses));
    }

    /** Patience You Must Have: a card just came into a hand; two hand sizes, no table scan. */
    private void checkHands(SwccgGame game) {
        GameState state = game.getGameState();
        for (String player : new String[]{game.getDarkPlayer(), game.getLightPlayer()}) {
            if (player == null)
                continue;
            int size = state.getHand(player).size();
            if (size >= 16)
                give(player, PATIENCE, String.valueOf(size));
        }
    }

    private void onPlayed(SwccgGame game, PlayCardResult played) {
        PhysicalCard card = played.getPlayedCard();
        if (card == null || card.getOwner() == null || card.getBlueprint() == null)
            return;
        String player = card.getOwner();
        CardCategory category = card.getBlueprint().getCardCategory();
        if (category != null)
            addType(player, category);
        if (category == CardCategory.EFFECT) {
            int effects = countOnTable(game, player, CardCategory.EFFECT);
            if (effects >= 8)
                give(player, PHANTOM_MENACE, String.valueOf(effects));
            if (played.isDeployed() && card.getBlueprint().getCardSubtype() == CardSubtype.UTINNI)
                onUtinniPlayed(player, card);
            if (played.isDeployed() && card.getBlueprint().getCardSubtype() == CardSubtype.IMMEDIATE) {
                int immediates = _immediates.merge(player, 1, Integer::sum);
                if (immediates >= 3)
                    give(player, QUICK_REFLEXES, String.valueOf(immediates));
            }
        }
        else if (category == CardCategory.DEFENSIVE_SHIELD) {
            int shields = countOnTable(game, player, CardCategory.DEFENSIVE_SHIELD);
            if (shields >= 6)
                give(player, ANGLE_SHIELD, String.valueOf(shields));
            if (shields >= 10)
                give(player, FULL_SHIELDS, String.valueOf(shields));
        }
        else if (category != CardCategory.LOCATION && category != CardCategory.INTERRUPT) {
            checkHoldThePlanet(game, player);
        }
    }

    private void addType(String player, CardCategory category) {
        Set<CardCategory> types = _types.computeIfAbsent(player, key -> EnumSet.noneOf(CardCategory.class));
        if (types.add(category) && types.size() >= 7)
            give(player, PIECE_OF_JUNK, String.valueOf(types.size()));
    }

    /** Hypo: the player who answered (or refused) is the victim; the Hypo's owner is the opponent. */
    private void onHypo(SwccgGame game, String victim) {
        if (victim == null)
            return;
        String interrogator = game.getOpponent(victim);
        give(interrogator, YOUR_HIGHNESS, null);
        give(victim, INTERROGATED, null);
    }

    /** Refusing to answer Hypo's question: the opponent loses 1 Force to Hypo. */
    private void onLostForce(SwccgGame game, LostForceResult lost) {
        PhysicalCard source = lost.getSourceCard();
        String victim = lost.getPerformingPlayerId();
        if (source == null || victim == null || !HYPO.equals(source.getTitle()) || victim.equals(source.getOwner()))
            return;
        onHypo(game, victim);
    }

    /**
     * Exactly As Planned / Three Utinnis (Bill, 18 Dec 2026: "completed" means resolved): an Utinni Effect played to
     * table. Every play counts toward the per-game count, so a copy played again counts again.
     */
    private void onUtinniPlayed(String owner, PhysicalCard utinni) {
        give(owner, AS_PLANNED, utinni.getTitle());
        int played = _utinnis.merge(owner, 1, Integer::sum);
        if (played >= 3)
            give(owner, THREE_UTINNIS, String.valueOf(played));
    }

    private void onConverted(ConvertLocationResult converted) {
        PhysicalCard oldLocation = converted.getOldLocation();
        PhysicalCard newLocation = converted.getNewLocation();
        if (oldLocation == null || newLocation == null || newLocation.getOwner() == null
                || newLocation.getOwner().equals(oldLocation.getOwner()))
            return;
        give(newLocation.getOwner(), CRUDE, newLocation.getTitle());
    }

    private void onMoved(SwccgGame game, MovedResult moved) {
        if (moved.getMovedCards() == null)
            return;
        String checked = null;
        for (PhysicalCard card : moved.getMovedCards()) {
            if (card == null || card.getOwner() == null || card.getOwner().equals(checked))
                continue;
            checked = card.getOwner();
            checkHoldThePlanet(game, checked);
        }
    }

    /**
     * Hold The Planet: the player's occupied locations grouped by system (a site's or sector's system, or the system
     * itself). Only run when one of the player's cards was just deployed or moved.
     */
    private void checkHoldThePlanet(SwccgGame game, String player) {
        if (_given.contains(player + "\0" + HOLD_THE_PLANET))
            return;
        Map<String, Integer> bySystem = new HashMap<>();
        for (PhysicalCard location : game.getGameState().getTopLocations()) {
            String system = location.getPartOfSystem();
            if (system == null && Filters.system.accepts(game, location))
                system = location.getTitle();
            if (system == null || !Filters.occupies(player).accepts(game, location))
                continue;
            int count = bySystem.merge(system, 1, Integer::sum);
            if (count >= 5) {
                give(player, HOLD_THE_PLANET, system);
                return;
            }
        }
    }

    /** The player's cards of one category in play (Effects or Defensive Shields), counted when one was just played. */
    private static int countOnTable(SwccgGame game, String player, CardCategory category) {
        int count = 0;
        for (PhysicalCard card : game.getGameState().getCardsInPlay()) {
            if (card != null && player.equals(card.getOwner()) && card.getBlueprint() != null
                    && card.getBlueprint().getCardCategory() == category)
                count++;
        }
        return count;
    }

    private static boolean hasOnTable(SwccgGame game, String player, String title) {
        for (PhysicalCard card : game.getGameState().getCardsInPlay()) {
            if (card != null && player.equals(card.getOwner()) && title.equals(card.getTitle()))
                return true;
        }
        return false;
    }

    private void give(String player, String achievementId, String detail) {
        if (player != null && _given.add(player + "\0" + achievementId))
            _earn.earn(player, achievementId, detail);
    }
}
