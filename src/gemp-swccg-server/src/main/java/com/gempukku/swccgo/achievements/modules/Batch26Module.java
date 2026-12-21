package com.gempukku.swccgo.achievements.modules;

import com.gempukku.swccgo.achievements.BattleAchievementWatcher;
import com.gempukku.swccgo.cards.conditions.InSenateMajorityCondition;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.BattleState;
import com.gempukku.swccgo.game.state.ForceDrainState;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.timing.Action;
import com.gempukku.swccgo.logic.timing.AchievementListener;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.results.BattleEndedResult;
import com.gempukku.swccgo.logic.timing.results.CaptureCharacterResult;
import com.gempukku.swccgo.logic.timing.results.EndOfPhaseResult;
import com.gempukku.swccgo.logic.timing.results.HitResult;
import com.gempukku.swccgo.logic.timing.results.LostForceResult;
import com.gempukku.swccgo.logic.timing.results.PlayCardResult;
import com.gempukku.swccgo.logic.timing.results.PutCardToHandFromOffTableResult;
import com.gempukku.swccgo.logic.timing.results.RetrieveForceResult;
import com.gempukku.swccgo.logic.timing.results.StackedCardResult;

import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * Batch b26 (swccg-guild/work#1715, part of #1707): pass 3 species rows, part 2. Dug (Sebulba), Anx, Arcona,
 * Nimbanel, Baragwin and Ugnaught, Amanin, Sullustan, Yarkora, the destiny-trick extras (Rune Haako, the dark
 * Yuzzum) and the first four one-card species (Salacious Crumb, Kal'Falnl C'ndros, Leesub Sirln, Leslomy Tacema).
 * Rows: catalog-b26.json. Every row is earned at most once per player per game.
 * <p>
 * Count rows are checked only when a character of that species is deployed; Hem Dazon's stack when a card is
 * stacked on him or a deploy phase ends; battle rows when a battle ends.
 */
public final class Batch26Module implements AchievementListener {
    static final String BAD_TEMPERED = "bad-tempered";
    static final String A_BET_AGAINST_WATTO = "a-bet-against-watto";
    static final String KNOWN_FOR_HIS_PATIENCE = "known-for-his-patience";
    static final String SALT_CONSUMPTION = "salt-consumption";
    static final String SALT_FREE = "salt-free";
    static final String FORTUNE_TELLER = "fortune-teller";
    static final String THE_NEXT_WRITE_OFF = "the-next-write-off";
    static final String MISSING_ITEMS = "good-at-finding-missing-items";
    static final String PRIMITIVE_HUNTERS = "primitive-hunters";
    static final String YEAH_I_SAID_CLOSER = "yeah-i-said-closer";
    static final String BLUE_FIVE = "blue-five";
    static final String TBAC_FARMERS = "tbac-farmers";
    static final String TRUE_MOTIVATIONS = "true-motivations";
    static final String A_SHARP_LEGAL_MIND = "a-sharp-legal-mind";
    static final String HUNT_IN_PACKS = "hunt-in-packs";
    static final String AH_HAHAHAHAHA = "ah-hahahahaha";
    static final String OUTDRAWN = "outdrawn";
    static final String LUCKY_GUESS = "lucky-guess";
    static final String DUROS_NAVIGATOR = "duros-navigator";

    private static final String GRAXOL_KELVYYN = "Graxol Kelvyyn";
    private static final String HOROX_RYYDER = "Horox Ryyder";
    private static final String HEM_DAZON = "Hem Dazon";
    private static final String AMANIN = "Amanin";
    private static final String LESLOMY_TACEMA = "Leslomy Tacema";
    private static final String UGNAUGHT = "Ugnaught";
    private static final String YOXGIT = "Yoxgit";
    private static final Filter WEAPON_OR_DEVICE = Filters.or(Filters.weapon, Filters.device);
    private static final Filter ARCONA = Filters.species(Species.ARCONA);
    private static final Filter BARAGWIN = Filters.species(Species.BARAGWIN);

    private final BattleAchievementWatcher.Earn _earn;
    /** player + '\0' + achievement id: each row is earned once per player per game. */
    private final Set<String> _given = new HashSet<>();
    /** Hem Dazons seen this game (deployed, or a card stacked on him), by card id. */
    private final Map<Integer, PhysicalCard> _hemDazons = new LinkedHashMap<>();

    public Batch26Module(BattleAchievementWatcher.Earn earn) {
        _earn = earn;
    }

    @Override
    public void onEffectResult(SwccgGame game, EffectResult result) {
        if (result instanceof PlayCardResult played)
            onPlayed(game, played);
        else if (result instanceof StackedCardResult stacked)
            onStacked(game, stacked.getStackedOn());
        else if (result instanceof EndOfPhaseResult)
            onEndOfPhase(game);
        else if (result instanceof RetrieveForceResult retrieved)
            onRetrieved(game, retrieved);
        else if (result instanceof PutCardToHandFromOffTableResult taken)
            onTakenIntoHand(game, taken);
        else if (result instanceof LostForceResult lost)
            onLostForce(game, lost);
        else if (result instanceof BattleEndedResult ended)
            onBattleEnded(game, ended);
        else if (result instanceof HitResult hit)
            onHit(game, hit);
        else if (result instanceof CaptureCharacterResult captured)
            onCaptured(game, captured);
    }

    @Override
    public void onCardFact(SwccgGame game, String playerId, String factId, PhysicalCard card) {
        if (playerId == null || factId == null || card == null)
            return;
        switch (factId) {
            case "sebulba-power" -> {
                // Sebulba made an opponent's character power -3 (card: the character).
                if (!playerId.equals(card.getOwner()))
                    give(playerId, BAD_TEMPERED, card.getTitle());
            }
            case "tawss-khaa-correct" -> give(playerId, FORTUNE_TELLER, null);
            case "baragwin-exchange" -> {
                // Baragwin exchanged a card in hand for a weapon or device in the Lost Pile (card: the one taken).
                if (playerId.equals(card.getOwner()) && WEAPON_OR_DEVICE.accepts(game, card))
                    give(playerId, MISSING_ITEMS, card.getTitle());
            }
            case "saelt-marae-peek" -> give(playerId, TRUE_MOTIVATIONS, null);
            case "rune-haako-reset" -> {
                // The opponent's destiny matched Rune Haako's number and is reset to 0 (card: the destiny card).
                if (!playerId.equals(card.getOwner()))
                    give(playerId, A_SHARP_LEGAL_MIND, card.getTitle());
            }
            case "salacious-crumb-lost" -> give(playerId, AH_HAHAHAHAHA, null);
            case "kalfalnl-reset" -> give(playerId, OUTDRAWN, null);
            case "leesub-correct" -> {
                // Leesub Sirln guessed right; the card from the opponent's hand is lost (card: that card).
                if (!playerId.equals(card.getOwner()))
                    give(playerId, LUCKY_GUESS, card.getTitle());
            }
            default -> {
            }
        }
    }

    /** Count rows: 3 or more Arcona (Salt-Free) or Yarkora (T'bac Farmers); Hem Dazon remembered for his stack. */
    private void onPlayed(SwccgGame game, PlayCardResult played) {
        PhysicalCard card = played.getPlayedCard();
        if (!played.isDeployed() || card == null || card.getOwner() == null || !Filters.character.accepts(game, card))
            return;
        String owner = card.getOwner();
        if (HEM_DAZON.equals(card.getTitle()))
            _hemDazons.put(card.getCardId(), card);
        if (ARCONA.accepts(game, card) && !given(owner, SALT_FREE)
                && Filters.countActive(game, null, Filters.and(Filters.your(owner), Filters.character, ARCONA)) >= 3)
            give(owner, SALT_FREE, null);
        if (Filters.Yarkora.accepts(game, card) && !given(owner, TBAC_FARMERS)
                && Filters.countActive(game, null, Filters.and(Filters.your(owner), Filters.character, Filters.Yarkora)) >= 3)
            give(owner, TBAC_FARMERS, null);
    }

    /** A card was stacked from hand or a pile; Hem Dazon's 'salt consumption' from hand is one. */
    private void onStacked(SwccgGame game, PhysicalCard stackedOn) {
        if (stackedOn == null || !HEM_DAZON.equals(stackedOn.getTitle()))
            return;
        _hemDazons.put(stackedOn.getCardId(), stackedOn);
        checkHemDazon(game, stackedOn);
    }

    /** A card stacked from the Force Pile reports no result, so each remembered Hem Dazon is checked as a deploy phase ends. */
    private void onEndOfPhase(SwccgGame game) {
        if (_hemDazons.isEmpty() || game.getGameState() == null || game.getGameState().getCurrentPhase() != Phase.DEPLOY)
            return;
        for (PhysicalCard hem : _hemDazons.values())
            checkHemDazon(game, hem);
    }

    private void checkHemDazon(SwccgGame game, PhysicalCard hem) {
        String owner = hem.getOwner();
        if (owner == null || given(owner, SALT_CONSUMPTION) || hem.getZone() == null || !hem.getZone().isInPlay())
            return;
        int stacked = game.getGameState().getStackedCards(hem).size();
        if (stacked >= 3)
            give(owner, SALT_CONSUMPTION, String.valueOf(stacked));
    }

    /** Graxol Kelvyyn's bet, Amanin's hunt and Baragwin's retrieval of a weapon or device on top of the Lost Pile. */
    private void onRetrieved(SwccgGame game, RetrieveForceResult retrieved) {
        PhysicalCard source = retrieved.getSourceCard();
        String player = retrieved.getPerformingPlayerId();
        if (source == null || player == null || !player.equals(source.getOwner()) || retrieved.getAmountOfForceRetrieved() <= 0)
            return;
        if (GRAXOL_KELVYYN.equals(source.getTitle()))
            give(player, A_BET_AGAINST_WATTO, null);
        else if (AMANIN.equals(source.getTitle()))
            give(player, PRIMITIVE_HUNTERS, null);
        else if (BARAGWIN.accepts(game, source)) {
            PhysicalCard card = retrieved.getMostRecentCardRetrieved();
            if (card != null && WEAPON_OR_DEVICE.accepts(game, card))
                give(player, MISSING_ITEMS, card.getTitle());
        }
    }

    /** Ugnaught and Yoxgit take a weapon or device into hand from the Lost Pile (their only take-into-hand text). */
    private void onTakenIntoHand(SwccgGame game, PutCardToHandFromOffTableResult taken) {
        Action action = taken.getAction();
        PhysicalCard card = taken.getCard();
        String player = taken.getPerformingPlayerId();
        if (action == null || card == null || player == null)
            return;
        PhysicalCard source = action.getActionSource();
        if (source == null || !player.equals(source.getOwner()) || !player.equals(card.getOwner())
                || !(UGNAUGHT.equals(source.getTitle()) || YOXGIT.equals(source.getTitle())))
            return;
        if (WEAPON_OR_DEVICE.accepts(game, card))
            give(player, MISSING_ITEMS, card.getTitle());
    }

    /**
     * The Next Write-Off (Bill 21 Dec 2026: Mosep's own effect, any amount): the drainer's opponent loses a Force from
     * their Reserve Deck to a drain at the drainer's Mosep's site or an adjacent one.
     */
    private void onLostForce(SwccgGame game, LostForceResult lost) {
        if (!lost.isFromForceDrain() || game.getGameState() == null
                || (lost.getZone() != Zone.RESERVE_DECK && lost.getZone() != Zone.TOP_OF_RESERVE_DECK))
            return;
        ForceDrainState drain = game.getGameState().getForceDrainState();
        if (drain == null || drain.getLocation() == null || drain.getPlayerId() == null
                || drain.getPlayerId().equals(lost.getPerformingPlayerId())
                || given(drain.getPlayerId(), THE_NEXT_WRITE_OFF))
            return;
        PhysicalCard location = drain.getLocation();
        for (PhysicalCard mosep : Filters.filterActive(game, null, Filters.and(Filters.your(drain.getPlayerId()), Filters.Mosep))) {
            if (Filters.sameOrAdjacentSite(mosep).accepts(game, location)) {
                give(drain.getPlayerId(), THE_NEXT_WRITE_OFF, location.getTitle());
                return;
            }
        }
    }

    private void onBattleEnded(SwccgGame game, BattleEndedResult ended) {
        BattleState state = ended.getBattleState();
        if (state == null || state.isCanceled() || game.getGameState() == null)
            return;
        String winner = state.isWinner(game.getDarkPlayer()) ? game.getDarkPlayer()
                : (state.isWinner(game.getLightPlayer()) ? game.getLightPlayer() : null);
        if (winner == null)
            return;
        Collection<PhysicalCard> cards = state.getCardsParticipatingWhenResultDetermined(winner);
        if (cards == null || cards.isEmpty())
            cards = state.getCardsParticipating(winner);
        if (cards == null)
            return;
        PhysicalCard location = state.getBattleLocation();

        // Known For His Patience: a battleground system, while the winner's Horox Ryyder is in a senate majority.
        if (location != null && !given(winner, KNOWN_FOR_HIS_PATIENCE) && Filters.battleground_system.accepts(game, location)) {
            for (PhysicalCard horox : Filters.filterActive(game, null, Filters.and(Filters.your(winner), Filters.title(HOROX_RYYDER)))) {
                if (new InSenateMajorityCondition(horox).isFulfilled(game.getGameState(), game.getModifiersQuerying())) {
                    give(winner, KNOWN_FOR_HIS_PATIENCE, location.getTitle());
                    break;
                }
            }
        }

        boolean nien = false, lando = false, ellorrsPilot = false;
        for (PhysicalCard card : cards) {
            if (card == null || !winner.equals(card.getOwner()))
                continue;
            if (Filters.Nien_Nunb.accepts(game, card))
                nien = true;
            if (Filters.General_Calrissian.accepts(game, card))
                lando = true;
            if (!ellorrsPilot && (Filters.starship.accepts(game, card) || Filters.vehicle.accepts(game, card)))
                ellorrsPilot = pilotedWithEllorrsMadak(game, card, winner);
        }
        if (nien && lando)
            give(winner, YEAH_I_SAID_CLOSER, null);
        if (ellorrsPilot && !given(winner, DUROS_NAVIGATOR)
                && Filters.countActive(game, null, Filters.and(Filters.your(winner), Filters.title(LESLOMY_TACEMA), Filters.at(Filters.Audience_Chamber))) >= 1)
            give(winner, DUROS_NAVIGATOR, null);
    }

    /** A character of {@code player} with Ellorrs Madak on them is piloting (or driving) this starship or vehicle. */
    private static boolean pilotedWithEllorrsMadak(SwccgGame game, PhysicalCard craft, String player) {
        GameState gameState = game.getGameState();
        for (PhysicalCard pilot : gameState.getPilotCardsAboard(game.getModifiersQuerying(), craft, false)) {
            if (!player.equals(pilot.getOwner()))
                continue;
            for (PhysicalCard attached : gameState.getAttachedCards(pilot)) {
                if (Filters.Ellorrs_Madak.accepts(game, attached))
                    return true;
            }
        }
        return false;
    }

    /** Blue Five: a weapon of a B-wing piloted by Ten Numb hits a starship. */
    private void onHit(SwccgGame game, HitResult hit) {
        PhysicalCard target = hit.getCardHit();
        if (target == null || !Filters.starship.accepts(game, target))
            return;
        PhysicalCard firing = hit.getCardFiringWeapon();
        if (firing == null && hit.getHitByCard() != null)
            firing = hit.getHitByCard().getAttachedTo();
        if (firing == null || firing.getOwner() == null || given(firing.getOwner(), BLUE_FIVE) || !Filters.B_wing.accepts(game, firing))
            return;
        for (PhysicalCard pilot : game.getGameState().getPilotCardsAboard(game.getModifiersQuerying(), firing, false)) {
            if (Filters.Ten_Numb.accepts(game, pilot) && firing.getOwner().equals(pilot.getOwner())) {
                give(firing.getOwner(), BLUE_FIVE, target.getTitle());
                return;
            }
        }
    }

    /**
     * Hunt In Packs (Bill 21 Dec 2026: any capture, not only We Have A Prisoner): an opponent's character is captured
     * at a site where the capturer's Yuzzum is.
     */
    private void onCaptured(SwccgGame game, CaptureCharacterResult captured) {
        PhysicalCard victim = captured.getCapturedCard();
        if (victim == null || victim.getOwner() == null)
            return;
        String player = captured.getPerformingPlayerId();
        if (player == null)
            player = game.getOpponent(victim.getOwner());
        if (player == null || player.equals(victim.getOwner()) || given(player, HUNT_IN_PACKS))
            return;
        PhysicalCard site = game.getGameState().getBattleLocation();
        if (site == null)
            site = game.getModifiersQuerying().getLocationThatCardIsAt(game.getGameState(), victim);
        if (site == null || !Filters.site.accepts(game, site))
            return;
        if (Filters.countActive(game, null, Filters.and(Filters.your(player), Filters.Yuzzum, Filters.at(site))) >= 1)
            give(player, HUNT_IN_PACKS, victim.getTitle());
    }

    private boolean given(String player, String achievementId) {
        return _given.contains(player + "\0" + achievementId);
    }

    private void give(String player, String achievementId, String detail) {
        if (player != null && _given.add(player + "\0" + achievementId))
            _earn.earn(player, achievementId, detail);
    }
}
