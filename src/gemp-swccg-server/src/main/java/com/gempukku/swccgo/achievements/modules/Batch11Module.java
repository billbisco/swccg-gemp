package com.gempukku.swccgo.achievements.modules;

import com.gempukku.swccgo.achievements.BattleAchievementWatcher;
import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.BattleState;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.timing.AchievementListener;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.results.BattleResultDeterminedResult;
import com.gempukku.swccgo.logic.timing.results.CaptureCharacterResult;
import com.gempukku.swccgo.logic.timing.results.EmbarkedResult;
import com.gempukku.swccgo.logic.timing.results.EndOfPhaseResult;
import com.gempukku.swccgo.logic.timing.results.FoundResult;
import com.gempukku.swccgo.logic.timing.results.MovedResult;
import com.gempukku.swccgo.logic.timing.results.PlayCardResult;
import com.gempukku.swccgo.logic.timing.results.StackedCardResult;
import com.gempukku.swccgo.logic.timing.results.StartOfPhaseResult;

import java.util.Collection;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Batch b11 (swccg-guild/work#1688): the ground war, part 4. Matching pilots and named crews; vehicle decks in
 * general. Rows in {@code /achievements/catalog-b11.json}. Each row is earned at most once per player per game.
 */
public final class Batch11Module implements AchievementListener {
    public static final String MATCHED_UP = "matched-up";
    public static final String WEVE_FOUND_THEM = "weve-found-them";
    public static final String GROUND_ASSAULT = "ground-assault";
    public static final String ARMORED_COLUMN = "armored-column";
    public static final String MECHANIZED_DIVISION = "mechanized-division";
    public static final String STAY_IN_FORMATION = "stay-in-formation";
    public static final String LANDSPEED_6 = "landspeed-6";
    public static final String COMBINED_ARMS = "combined-arms";
    public static final String CRASH_SITE_MEMORIAL = "crash-site-memorial";
    public static final String NEVER_GET_IT_OUT = "well-never-get-it-out-now";

    /** Card fact from Nice Of You Guys To Drop By (3_46, 15_110, 15_111): it sends this missing character to Used Pile. */
    public static final String MISSING_SENT_TO_USED_FACT = "missing-character-sent-to-used-pile";
    /** Card fact from Dagobah: Swamp (4_87): this starship or vehicle just sank. */
    public static final String SUNK_FACT = "sunk-at-dagobah-swamp";

    private static final Set<CardSubtype> VEHICLE_KINDS =
            EnumSet.of(CardSubtype.COMBAT, CardSubtype.TRANSPORT, CardSubtype.SHUTTLE, CardSubtype.CREATURE);

    private final BattleAchievementWatcher.Earn _earn;
    /** player + achievement already earned this game. */
    private final Set<String> _given = new HashSet<>();
    /** player -> vehicle subtypes that player deployed this game (Combined Arms). */
    private final Map<String, Set<CardSubtype>> _kindsDeployed = new HashMap<>();
    /** permanent card id of an opponent's character just found by a Hunting Party -> the player who found it. */
    private final Map<Integer, String> _foundByOpponent = new HashMap<>();

    public Batch11Module(BattleAchievementWatcher.Earn earn) {
        _earn = earn;
    }

    @Override
    public void onEffectResult(SwccgGame game, EffectResult result) {
        if (game == null || game.getGameState() == null)
            return;
        if (result instanceof PlayCardResult played)
            onPlayed(game, played);
        else if (result instanceof BattleResultDeterminedResult determined)
            onBattleResult(game, determined);
        else if (result instanceof FoundResult found)
            onFound(found);
        else if (result instanceof CaptureCharacterResult captured)
            onCaptured(captured);
        else if (result instanceof StackedCardResult stacked)
            onStacked(game, stacked);
        else if (result instanceof MovedResult moved) {
            if (moved.isMoveComplete())
                noteLandspeed(game);
        }
        else if (result instanceof EmbarkedResult
                || result instanceof StartOfPhaseResult
                || result instanceof EndOfPhaseResult)
            noteLandspeed(game);
    }

    @Override
    public void onCardFact(SwccgGame game, String playerId, String factId, PhysicalCard card) {
        if (card == null)
            return;
        if (MISSING_SENT_TO_USED_FACT.equals(factId)) {
            String player = playerId != null ? playerId : card.getOwner();
            if (player != null && player.equals(card.getOwner()))
                give(player, WEVE_FOUND_THEM, card.getTitle());
        }
        else if (SUNK_FACT.equals(factId))
            give(card.getOwner(), NEVER_GET_IT_OUT, card.getTitle());
    }

    // --- Deploys: combat vehicle counts, copies, vehicle kinds, landspeed ---

    private void onPlayed(SwccgGame game, PlayCardResult played) {
        PhysicalCard card = played.getPlayedCard();
        if (card == null || !played.isDeployed())
            return;
        boolean vehicle = noteKind(game, card);
        if (played.getOtherPlayedCard() != null)
            vehicle |= noteKind(game, played.getOtherPlayedCard());
        if (vehicle) {
            noteCombatVehicles(game, card.getOwner());
            noteFormation(game, card.getOwner());
        }
        // Anything deployed can raise a vehicle's landspeed (a droid or Sensor Panel aboard, a driver).
        noteLandspeed(game);
    }

    /** Combined Arms: records the vehicle subtype; returns true if the card is a vehicle. */
    private boolean noteKind(SwccgGame game, PhysicalCard card) {
        if (!Filters.vehicle.accepts(game, card))
            return false;
        String player = card.getOwner();
        CardSubtype kind = card.getBlueprint().getCardSubtype();
        if (player == null || kind == null || !VEHICLE_KINDS.contains(kind) || given(player, COMBINED_ARMS))
            return true;
        Set<CardSubtype> kinds = _kindsDeployed.computeIfAbsent(player, p -> EnumSet.noneOf(CardSubtype.class));
        if (kinds.add(kind) && kinds.size() == VEHICLE_KINDS.size())
            give(player, COMBINED_ARMS, card.getTitle());
        return true;
    }

    private void noteCombatVehicles(SwccgGame game, String player) {
        if (player == null || given(player, MECHANIZED_DIVISION))
            return;
        int count = 0;
        for (PhysicalCard card : game.getGameState().getCardsInPlay()) {
            if (card != null && player.equals(card.getOwner()) && Filters.combat_vehicle.accepts(game, card))
                count++;
        }
        if (count >= 3)
            give(player, GROUND_ASSAULT, count + " combat vehicles");
        if (count >= 5)
            give(player, ARMORED_COLUMN, count + " combat vehicles");
        if (count >= 7)
            give(player, MECHANIZED_DIVISION, count + " combat vehicles");
    }

    private void noteFormation(SwccgGame game, String player) {
        if (player == null || given(player, STAY_IN_FORMATION))
            return;
        Map<String, Integer> copies = new HashMap<>();
        for (PhysicalCard card : game.getGameState().getCardsInPlay()) {
            if (card == null || !player.equals(card.getOwner()) || !Filters.vehicle.accepts(game, card)
                    || Filters.unique.accepts(game, card))
                continue;
            int count = copies.merge(card.getTitle(), 1, Integer::sum);
            if (count >= 4) {
                give(player, STAY_IN_FORMATION, count + " x " + card.getTitle());
                return;
            }
        }
    }

    /**
     * Landspeed 6. Landspeed changes when something boards or deploys aboard, or by an Interrupt for the rest of the
     * turn (Accelerate), so this looks on deploys, moves, embarks and phase changes, and only until both players
     * have it.
     */
    private void noteLandspeed(SwccgGame game) {
        if (game.getModifiersQuerying() == null)
            return;
        GameState gameState = game.getGameState();
        for (PhysicalCard card : gameState.getCardsInPlay()) {
            if (card == null || card.getOwner() == null || card.getBlueprint().getCardCategory() != CardCategory.VEHICLE
                    || given(card.getOwner(), LANDSPEED_6))
                continue;
            if (game.getModifiersQuerying().getLandspeed(gameState, card) >= 6f)
                give(card.getOwner(), LANDSPEED_6, card.getTitle());
        }
    }

    // --- Battles: Matched Up ---

    private void onBattleResult(SwccgGame game, BattleResultDeterminedResult determined) {
        String winner = determined.getWinner();
        BattleState battle = game.getGameState().getBattleState();
        if (winner == null || battle == null || given(winner, MATCHED_UP) || determined.getLocation() == null
                || !Filters.site.accepts(game, determined.getLocation()))
            return;
        Collection<PhysicalCard> cards = battle.getCardsParticipating(winner);
        if (cards == null)
            return;
        for (PhysicalCard card : cards) {
            if (card != null && winner.equals(card.getOwner()) && Filters.vehicle.accepts(game, card) && hasMatchingPilotPiloting(game, card)) {
                give(winner, MATCHED_UP, card.getTitle());
                return;
            }
        }
    }

    /** A pilot character aboard that matches the vehicle (Rebel Flight Suit included); a permanent pilot is not one. */
    private static boolean hasMatchingPilotPiloting(SwccgGame game, PhysicalCard vehicle) {
        for (PhysicalCard pilot : game.getGameState().getPilotCardsAboard(game.getModifiersQuerying(), vehicle, false)) {
            if (game.getModifiersQuerying().isMatchingPair(game.getGameState(), pilot, vehicle))
                return true;
        }
        return false;
    }

    // --- Missing characters: We've Found Them ---

    private void onFound(FoundResult found) {
        PhysicalCard character = found.getCharacterFound();
        String finder = found.getPerformingPlayerId();
        if (character == null || finder == null)
            return;
        if (finder.equals(character.getOwner()))
            give(finder, WEVE_FOUND_THEM, character.getTitle());
        else
            _foundByOpponent.put(character.getPermanentCardId(), finder);
    }

    private void onCaptured(CaptureCharacterResult captured) {
        PhysicalCard character = captured.getCapturedCard();
        String captor = captured.getPerformingPlayerId();
        if (character == null || captor == null || captor.equals(character.getOwner()))
            return;
        String finder = _foundByOpponent.remove(character.getPermanentCardId());
        if (captured.cardWasMissing() || captor.equals(finder))
            give(captor, WEVE_FOUND_THEM, character.getTitle());
    }

    // --- Crash Site Memorial ---

    private void onStacked(SwccgGame game, StackedCardResult stacked) {
        PhysicalCard memorial = stacked.getStackedOn();
        if (memorial == null || memorial.getOwner() == null || given(memorial.getOwner(), CRASH_SITE_MEMORIAL)
                || !hasTitle(memorial, Title.Crash_Site_Memorial))
            return;
        List<PhysicalCard> cards = game.getGameState().getStackedCards(memorial);
        int count = cards == null ? 0 : cards.size();
        if (count >= 3)
            give(memorial.getOwner(), CRASH_SITE_MEMORIAL, count + " cards");
    }

    // --- Helpers ---

    private static boolean hasTitle(PhysicalCard card, String title) {
        List<String> titles = card.getTitles();
        if (titles != null && titles.contains(title))
            return true;
        return title.equals(card.getTitle());
    }

    private boolean given(String player, String id) {
        return _given.contains(player + "\0" + id);
    }

    private void give(String player, String id, String detail) {
        if (player == null || !_given.add(player + "\0" + id))
            return;
        _earn.earn(player, id, detail);
    }
}
