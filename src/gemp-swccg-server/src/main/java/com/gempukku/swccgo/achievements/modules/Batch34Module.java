package com.gempukku.swccgo.achievements.modules;

import com.gempukku.swccgo.achievements.BattleAchievementWatcher;
import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.BattleState;
import com.gempukku.swccgo.logic.timing.AchievementListener;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.results.EndOfTurnResult;
import com.gempukku.swccgo.logic.timing.results.ForfeitedCardToLostPileFromTableResult;
import com.gempukku.swccgo.logic.timing.results.ForfeitedCardToUsedPileFromTableResult;
import com.gempukku.swccgo.logic.timing.results.LostCardFromTableResult;
import com.gempukku.swccgo.logic.timing.results.PlayCardResult;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Batch 34: new rows from Bill's review of 21 Dec 2026. Rows are in catalog-b34.json.
 * <ul>
 * <li>Three siblings of No Match For A Good Blaster: the winner never played an Effect, never deployed a character, or
 * never deployed a starship. Checked once, in {@link #onGameFinished}; any win counts.</li>
 * <li>Starship versions of Expendable / Eject: a starship forfeited while attrition is owed (the battle state notes
 * it; see {@code ForfeitCardsFromTableSimultaneouslyEffect}).</li>
 * <li>Somehow Palpatine Returned: a unique character, starship or vehicle that left play in an earlier turn is
 * deployed again (the same card, another copy, or another version of the same persona).</li>
 * </ul>
 * Each row is earned at most once per player per game. The only per-turn work is one pass, at the end of each turn,
 * over the player's own unique cards deployed this game.
 */
public final class Batch34Module implements AchievementListener {
    public static final String NO_EFFECT = "your-mind-powers-will-not-work-on-me";
    public static final String NO_CHARACTER = "theres-no-one-aboard";
    public static final String NO_STARSHIP = "im-never-gonna-get-out-of-here";
    public static final String SCRAP_METAL = "scrap-metal";
    public static final String BAIL_OUT = "bail-out";
    public static final String PALPATINE_RETURNED = "somehow-palpatine-returned";

    private final BattleAchievementWatcher.Earn _earn;
    /** player + '\0' + achievement id: rows already earned this game. */
    private final Set<String> _given = new HashSet<>();
    /** Card types (Effect, character, starship) each player played or deployed this game. */
    private final Map<String, Set<CardCategory>> _played = new HashMap<>();
    /** Unique characters, starships and vehicles deployed this game and not yet seen out of play at a turn's end. */
    private final List<PhysicalCard> _deployedUniques = new ArrayList<>();
    /** player + '\0' + key: unique cards of the player seen out of play at the end of an earlier turn. */
    private final Set<String> _leftPlay = new HashSet<>();

    public Batch34Module(BattleAchievementWatcher.Earn earn) {
        _earn = earn;
    }

    @Override
    public void onEffectResult(SwccgGame game, EffectResult result) {
        if (result instanceof PlayCardResult played)
            onPlayed(played);
        else if (result instanceof EndOfTurnResult)
            onEndOfTurn();
        else if (result instanceof ForfeitedCardToLostPileFromTableResult forfeited)
            onLeftTable(game, forfeited.getCard());
        else if (result instanceof ForfeitedCardToUsedPileFromTableResult forfeited)
            onLeftTable(game, forfeited.getCard());
        else if (result instanceof LostCardFromTableResult lost)
            onLeftTable(game, lost.getCard());
    }

    @Override
    public void onGameFinished(SwccgGame game, String winner, String winReason) {
        if (winner == null)
            return;
        Set<CardCategory> played = _played.getOrDefault(winner, Set.of());
        if (!played.contains(CardCategory.EFFECT))
            give(winner, NO_EFFECT, null);
        if (!played.contains(CardCategory.CHARACTER))
            give(winner, NO_CHARACTER, null);
        if (!played.contains(CardCategory.STARSHIP))
            give(winner, NO_STARSHIP, null);
    }

    private void onPlayed(PlayCardResult played) {
        PhysicalCard card = played.getPlayedCard();
        if (card == null || card.getOwner() == null || card.getBlueprint() == null)
            return;
        CardCategory category = card.getBlueprint().getCardCategory();
        if (category != CardCategory.EFFECT && category != CardCategory.CHARACTER && category != CardCategory.STARSHIP
                && category != CardCategory.VEHICLE)
            return;
        String owner = card.getOwner();
        if (category != CardCategory.VEHICLE)
            _played.computeIfAbsent(owner, key -> EnumSet.noneOf(CardCategory.class)).add(category);
        if (category == CardCategory.EFFECT || card.getBlueprint().getUniqueness() != Uniqueness.UNIQUE)
            return;
        for (String key : keys(card)) {
            if (_leftPlay.contains(owner + '\0' + key)) {
                give(owner, PALPATINE_RETURNED, card.getTitle());
                break;
            }
        }
        if (!_deployedUniques.contains(card))
            _deployedUniques.add(card);
    }

    /**
     * Somehow Palpatine Returned: a deployed unique card that is out of play when a turn ends left play in that turn
     * (or earlier), so deploying it (or its persona) again from the next turn on counts. A copy deployed again within
     * the same turn is in play at the turn's end, so that turn's leaving is not counted.
     */
    private void onEndOfTurn() {
        if (_deployedUniques.isEmpty())
            return;
        List<PhysicalCard> gone = new ArrayList<>();
        Set<String> inPlay = new HashSet<>();
        for (Iterator<PhysicalCard> it = _deployedUniques.iterator(); it.hasNext(); ) {
            PhysicalCard card = it.next();
            if (card.getZone() != null && card.getZone().isInPlay()) {
                for (String key : keys(card))
                    inPlay.add(card.getOwner() + '\0' + key);
            }
            else {
                gone.add(card);
                it.remove();
            }
        }
        for (PhysicalCard card : gone) {
            for (String key : keys(card)) {
                String ownerKey = card.getOwner() + '\0' + key;
                if (!inPlay.contains(ownerKey))
                    _leftPlay.add(ownerKey);
            }
        }
    }

    /** The persona(s) of the card, or its title when it has none. */
    private static Set<String> keys(PhysicalCard card) {
        Set<String> keys = new HashSet<>();
        Set<Persona> personas = card.getBlueprint().getPersonas();
        if (personas != null) {
            for (Persona persona : personas)
                keys.add("persona:" + persona.name());
        }
        if (keys.isEmpty() && card.getTitle() != null)
            keys.add("title:" + card.getTitle());
        return keys;
    }

    /** Scrap Metal / Bail Out: a starship forfeited while its owner still owed attrition. */
    private void onLeftTable(SwccgGame game, PhysicalCard card) {
        if (card == null || card.getOwner() == null || card.getBlueprint() == null
                || card.getBlueprint().getCardCategory() != CardCategory.STARSHIP)
            return;
        BattleState battle = game.getGameState().getBattleState();
        if (battle == null || !battle.wasForfeitedToAttrition(card))
            return;
        String owner = card.getOwner();
        give(owner, BAIL_OUT, card.getTitle());
        String opponent = game.getOpponent(owner);
        if (opponent != null && !opponent.equals(owner))
            give(opponent, SCRAP_METAL, card.getTitle());
    }

    private void give(String player, String id, String detail) {
        if (player != null && _given.add(player + '\0' + id))
            _earn.earn(player, id, detail);
    }
}
