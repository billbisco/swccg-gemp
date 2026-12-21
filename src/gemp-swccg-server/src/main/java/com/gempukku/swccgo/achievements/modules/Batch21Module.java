package com.gempukku.swccgo.achievements.modules;

import com.gempukku.swccgo.achievements.BattleAchievementWatcher;
import com.gempukku.swccgo.common.TargetId;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.timing.AchievementListener;
import com.gempukku.swccgo.logic.timing.Action;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.results.AttachedCardFromTableResult;
import com.gempukku.swccgo.logic.timing.results.EatenResult;
import com.gempukku.swccgo.logic.timing.results.LostCardFromTableResult;
import com.gempukku.swccgo.logic.timing.results.PlacedCardOutOfPlayFromOffTableResult;
import com.gempukku.swccgo.logic.timing.results.PlacedCardOutOfPlayFromTableResult;
import com.gempukku.swccgo.logic.timing.results.PlayCardResult;
import com.gempukku.swccgo.logic.timing.results.PutCardToHandFromOffTableResult;
import com.gempukku.swccgo.logic.timing.results.ReleaseCaptiveResult;
import com.gempukku.swccgo.logic.timing.results.StolenResult;

import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Set;

/**
 * Batch 21 (swccg-guild/work#1698): Epic Events and signature Effects, second half (rows 13 to 24 of section 8 of
 * achievement-tests/proposals/strategy-and-card-types.md). Rows are in catalog-b21.json. Every row is earned at most
 * once per player per game. Each check starts with one {@code instanceof} and a card title, so nothing scans the
 * table except the rare Jedi Test failure (one look for Broken Concentration) and Failure At The Cave's deploy (one
 * look for the Jedi Test it suspends).
 */
public final class Batch21Module implements AchievementListener {
    static final String CAPTAIN_NEEDA = "apology-accepted-captain-needa";
    static final String FULL_RESPONSIBILITY = "i-take-full-responsibility";
    static final String EMPERORS_PRIZE = "the-emperors-prize";
    static final String PRIZE_FOR_THE_EMPEROR = "a-prize-for-the-emperor";
    static final String YOU_WILL_DIE = "now-young-skywalker-you-will-die";
    static final String SPOILS_OF_YAVIN = "spoils-of-yavin";
    static final String AUNT_BERU = "coming-aunt-beru";
    static final String ANSWERING_THE_CALL = "answering-the-call";
    static final String RESCUE_YOU = "im-here-to-rescue-you";
    static final String PRISONER_TRANSFER = "prisoner-transfer-from-cell-block-1138";
    static final String SEARCH_YOUR_FEELINGS = "search-your-feelings";
    static final String NOT_TRUE = "thats-not-true-thats-impossible";
    static final String HE_WILL_BE_A_JEDI = "he-will-be-a-jedi-i-promise";
    static final String FAILURE_AT_THE_CAVE = "failure-at-the-cave";
    static final String WHATS_IN_THERE = "whats-in-there";
    static final String RIGGED_TO_BLOW = "rigged-to-blow";
    static final String BOOBY_TRAPPED = "booby-trapped";
    static final String GOOD_AS_NEW = "good-as-new";
    static final String SINGLE_FILE = "single-file-to-hide-their-numbers";

    private static final String REPORT_TO_LORD_VADER = "Report To Lord Vader";
    private static final String APOLOGY_ACCEPTED = "Apology Accepted";
    /** The Premiere Introductory Two-Player Game Vader (and its reprints) is the one titled just "Vader". */
    private static final String VADER = "Vader";
    private static final String LUKE_LUUUUKE = "Luke? Luuuuke!";
    private static final String PROGRAM_TRAP = "Program Trap";
    private static final String THE_EMPERORS_PRIZE = "The Emperor's Prize";
    private static final String I_AM_YOUR_FATHER = "I Am Your Father";
    private static final String NECKLACE = "Organa's Ceremonial Necklace";
    private static final String FALLEN_MENTOR = "Weapon Of A Fallen Mentor";
    private static final String FAILURE_CARD = "Failure At The Cave";
    private static final String BANTHA_HERD = "Bantha Herd";
    private static final String BACTA_TANK = "Bacta Tank";

    private final BattleAchievementWatcher.Earn _earn;
    /** player + '\0' + achievement id: each row is earned once per player per game. */
    private final Set<String> _given = new HashSet<>();
    /**
     * Cards just eaten -> the eating creature's owner. A creature's attack has no performing player, so a Sarlacc's
     * "placed out of play" that follows is credited to the creature's owner (as the main watcher does for Gone).
     */
    private final Map<PhysicalCard, String> _eatenBy = new IdentityHashMap<>();

    public Batch21Module(BattleAchievementWatcher.Earn earn) {
        _earn = earn;
    }

    @Override
    public void onEffectResult(SwccgGame game, EffectResult result) {
        if (result instanceof LostCardFromTableResult lost)
            onLost(game, lost);
        else if (result instanceof PlayCardResult played)
            onPlayed(game, played);
        else if (result instanceof EatenResult eaten) {
            if (eaten.getCardEaten() != null && eaten.getEatenByCard() != null)
                _eatenBy.put(eaten.getCardEaten(), eaten.getEatenByCard().getOwner());
        }
        else if (result instanceof PlacedCardOutOfPlayFromTableResult placed)
            onOutOfPlay(game, placed.getCard(),
                    placed.getCauseCard() != null ? placed.getCauseCard().getOwner() : placed.getPerformingPlayerId());
        else if (result instanceof PlacedCardOutOfPlayFromOffTableResult placed)
            onOutOfPlay(game, placed.getCard(), placed.getPerformingPlayerId());
        else if (result instanceof AttachedCardFromTableResult attached)
            onAttached(game, attached);
        else if (result instanceof ReleaseCaptiveResult released)
            onReleased(game, released);
        else if (result instanceof StolenResult stolen)
            onStolen(game, stolen);
        else if (result instanceof PutCardToHandFromOffTableResult toHand)
            onToHand(game, toHand);
    }

    @Override
    public void onCardFact(SwccgGame game, String playerId, String factId, PhysicalCard card) {
        if (playerId == null || card == null)
            return;
        if ("battle-destiny-added".equals(factId)) {
            if (BANTHA_HERD.equals(card.getTitle()) && playerId.equals(card.getOwner()))
                give(playerId, SINGLE_FILE, null);
        }
        else if ("jedi-test-failed".equals(factId))
            onJediTestFailed(game, playerId);
    }

    /** Apology Accepted, Captain Needa / I Take Full Responsibility; Coming, Aunt Beru; Rigged To Blow. */
    private void onLost(SwccgGame game, LostCardFromTableResult lost) {
        PhysicalCard source = lost.getSourceCard();
        PhysicalCard card = lost.getCard();
        if (source == null || card == null || source == card || source.getTitle() == null)
            return;
        String title = source.getTitle();
        String actor = source.getOwner();
        String victim = card.getOwner();
        if (actor == null || victim == null || !Filters.character.accepts(game, card))
            return;
        if (REPORT_TO_LORD_VADER.equals(title)) {
            if (Filters.Imperial.accepts(game, card)) {
                give(actor, CAPTAIN_NEEDA, card.getTitle());
                if (!victim.equals(actor))
                    give(victim, FULL_RESPONSIBILITY, card.getTitle());
            }
        }
        else if (APOLOGY_ACCEPTED.equals(title)
                || (VADER.equals(title) && Filters.Vader.accepts(game, source))) {
            if (Filters.Imperial.accepts(game, card) && victim.equals(actor))
                give(actor, CAPTAIN_NEEDA, card.getTitle());
        }
        else if (LUKE_LUUUUKE.equals(title)) {
            if (Filters.Rebel.accepts(game, card) && !victim.equals(actor)) {
                give(actor, AUNT_BERU, card.getTitle());
                give(victim, ANSWERING_THE_CALL, card.getTitle());
            }
        }
        else if (PROGRAM_TRAP.equals(title)) {
            if (!victim.equals(actor)) {
                give(actor, RIGGED_TO_BLOW, card.getTitle());
                give(victim, BOOBY_TRAPPED, card.getTitle());
            }
        }
    }

    /** The Emperor's Prize; Search Your Feelings; He Will Be A Jedi (Weapon Of A Fallen Mentor, a lightsaber from the Lost Pile); Failure At The Cave. */
    private void onPlayed(SwccgGame game, PlayCardResult played) {
        PhysicalCard card = played.getPlayedCard();
        if (card == null || card.getOwner() == null || card.getTitle() == null)
            return;
        String player = card.getOwner();
        String title = card.getTitle();
        GameState gameState = game.getGameState();
        if (THE_EMPERORS_PRIZE.equals(title)) {
            PhysicalCard luke = card.getTargetedCard(gameState, TargetId.UTINNI_EFFECT_TARGET_1);
            if (luke != null && luke.getOwner() != null && !luke.getOwner().equals(player) && Filters.Luke.accepts(game, luke)) {
                give(player, EMPERORS_PRIZE, null);
                give(luke.getOwner(), PRIZE_FOR_THE_EMPEROR, null);
            }
        }
        else if (I_AM_YOUR_FATHER.equals(title)) {
            PhysicalCard luke = played.getAttachedTo();
            if (luke != null && luke.getOwner() != null && !luke.getOwner().equals(player) && Filters.Luke.accepts(game, luke)) {
                give(player, SEARCH_YOUR_FEELINGS, null);
                give(luke.getOwner(), NOT_TRUE, null);
            }
        }
        else if (FALLEN_MENTOR.equals(title)) {
            give(player, HE_WILL_BE_A_JEDI, title);
        }
        else if (FAILURE_CARD.equals(title)) {
            PhysicalCard apprentice = card.getTargetedCard(gameState, TargetId.UTINNI_EFFECT_TARGET_1);
            if (apprentice == null)
                return;
            for (PhysicalCard test : Filters.filterAllOnTable(game, Filters.jediTestTargetingApprentice(Filters.sameCardId(apprentice)))) {
                if (test.getOwner() != null && !test.getOwner().equals(player)) {
                    give(player, FAILURE_AT_THE_CAVE, test.getTitle());
                    give(test.getOwner(), WHATS_IN_THERE, test.getTitle());
                }
            }
        }
        else if (played.isDeployed() && (played.getPlayedCardFrom() == Zone.LOST_PILE || played.getPlayedCardFrom() == Zone.TOP_OF_LOST_PILE)
                && Filters.lightsaber.accepts(game, card)) {
            PhysicalCard bearer = played.getAttachedTo();
            if (bearer != null && player.equals(bearer.getOwner()) && Filters.character.accepts(game, bearer))
                give(player, HE_WILL_BE_A_JEDI, title);
        }
    }

    /** Now, Young Skywalker, You Will Die: an opponent's Luke placed out of play by your card or action. */
    private void onOutOfPlay(SwccgGame game, PhysicalCard card, String actor) {
        String eater = card == null ? null : _eatenBy.remove(card);
        if (actor == null)
            actor = eater;
        if (card == null || actor == null || card.getOwner() == null || actor.equals(card.getOwner()))
            return;
        if (Filters.Luke.accepts(game, card))
            give(actor, YOU_WILL_DIE, null);
    }

    /** Spoils Of Yavin: the necklace's target 'steals' it (the Utinni Effect attaches to that Imperial). */
    private void onAttached(SwccgGame game, AttachedCardFromTableResult attached) {
        PhysicalCard necklace = attached.getAttachedCard();
        PhysicalCard imperial = attached.getAttachedTo();
        if (necklace == null || imperial == null || !NECKLACE.equals(necklace.getTitle()) || necklace.getOwner() == null)
            return;
        if (necklace.getOwner().equals(imperial.getOwner()) && Filters.Imperial.accepts(game, imperial))
            give(necklace.getOwner(), SPOILS_OF_YAVIN, imperial.getTitle());
    }

    /** I'm Here To Rescue You / Prisoner Transfer From Cell Block 1138: a captive released at a Death Star (or Death Star II) site. */
    private void onReleased(SwccgGame game, ReleaseCaptiveResult released) {
        PhysicalCard captive = released.getCaptiveReleased();
        if (captive == null || captive.getOwner() == null)
            return;
        PhysicalCard site = game.getModifiersQuerying().getLocationThatCardIsAt(game.getGameState(), captive);
        if (site == null || !(Filters.Death_Star_site.accepts(game, site) || Filters.Death_Star_II_site.accepts(game, site)))
            return;
        give(captive.getOwner(), RESCUE_YOU, site.getTitle());
        // Bill 21 Dec 2026: any Death Star site, whoever owns the site card; the captive owner's opponent earns it.
        String captor = game.getOpponent(captive.getOwner());
        if (captor != null && !captor.equals(captive.getOwner()))
            give(captor, PRISONER_TRANSFER, site.getTitle());
    }

    /** He Will Be A Jedi, I Promise: a lightsaber stolen out of a pile (Aurra Sing takes it from the just-lost character). */
    private void onStolen(SwccgGame game, StolenResult stolen) {
        PhysicalCard saber = stolen.getStolenCard();
        String player = stolen.getPerformingPlayerId();
        if (saber == null || player == null || stolen.getStolenFrom() != null)
            return;
        PhysicalCard bearer = saber.getAttachedTo();
        if (bearer != null && Filters.lightsaber.accepts(game, saber) && Filters.character.accepts(game, bearer))
            give(player, HE_WILL_BE_A_JEDI, saber.getTitle());
    }

    /**
     * Good As New (Light Side, Bill 18 Dec 2026): a character taken into hand from your Bacta Tank. Starships from
     * Return To Base / Docking And Repair Facilities belong to Patch Her Up (Batch14Module).
     */
    private void onToHand(SwccgGame game, PutCardToHandFromOffTableResult toHand) {
        Action action = toHand.getAction();
        PhysicalCard source = action != null ? action.getActionSource() : null;
        PhysicalCard card = toHand.getCard();
        if (source == null || card == null || source.getOwner() == null || !BACTA_TANK.equals(source.getTitle()))
            return;
        if (source.getOwner().equals(card.getOwner()) && Filters.character.accepts(game, card))
            give(source.getOwner(), GOOD_AS_NEW, source.getTitle());
    }

    /** Failure At The Cave / What's In There?: a Jedi Test attempt failed while the failer's opponent has Broken Concentration on table. */
    private void onJediTestFailed(SwccgGame game, String failer) {
        String opponent = game.getOpponent(failer);
        if (opponent == null || opponent.equals(failer))
            return;
        if (!Filters.filterAllOnTable(game, Filters.and(Filters.Broken_Concentration, Filters.owner(opponent))).isEmpty()) {
            give(opponent, FAILURE_AT_THE_CAVE, "Broken Concentration");
            give(failer, WHATS_IN_THERE, "Broken Concentration");
        }
    }

    private void give(String player, String id, String detail) {
        if (player != null && _given.add(player + '\0' + id))
            _earn.earn(player, id, detail);
    }
}
