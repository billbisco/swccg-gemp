package com.gempukku.swccgo.achievements.modules;

import com.gempukku.swccgo.achievements.BattleAchievementWatcher;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.BattleState;
import com.gempukku.swccgo.logic.timing.AchievementListener;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.results.AboutToForfeitCardFromTableResult;
import com.gempukku.swccgo.logic.timing.results.BattleEndedResult;
import com.gempukku.swccgo.logic.timing.results.ForceDrainCompletedResult;
import com.gempukku.swccgo.logic.timing.results.ForfeitedCardToLostPileFromTableResult;
import com.gempukku.swccgo.logic.timing.results.ForfeitedCardToUsedPileFromTableResult;
import com.gempukku.swccgo.logic.timing.results.HitResult;
import com.gempukku.swccgo.logic.timing.results.MovedResult;
import com.gempukku.swccgo.logic.timing.results.MovedUsingLandspeedResult;
import com.gempukku.swccgo.logic.timing.results.PlayCardResult;

import java.util.Collection;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Batch b28 (pass 3, factions and classes): troopers, guards and courts; professions; droid types. swccg-guild/work#1717.
 * <p>
 * Board rows (Lando with Cloud City troopers, 3 guards, the Imperial Ruling Council, 2 accountants, Coruscant Guards in
 * a senate majority) are checked only when a card is deployed or a move completes, and only for the players whose cards
 * were involved. Battle rows read the table once when the battle ends. Card actions with no result of their own report
 * a fact (hooks in Shawn Valdez, Rebel Trooper Recruit / Stormtrooper Cadet, Coruscant Guard, 2-1B, FX-7, FX-10 and
 * DoublePowerPresentInBattleEffect). Every row is earned at most once per player per game.
 */
public final class Batch28Module implements AchievementListener {
    static final String ON_THE_DOUBLE = "on-the-double";
    static final String HOLD_THE_LINE = "hold-the-line";
    static final String PAIRED = "paired-with-a-veteran";
    static final String LANDO = "attention-this-is-lando-calrissian";
    static final String SWORN = "sworn-protectors";
    static final String SENATE_GUARD = "senate-guard";
    static final String GUARD_DUTY = "guard-duty";
    static final String GUARDS_OF_THE_SENATE = "guards-of-the-senate";
    /** Retired by Bill 21 Dec 2026 (The Emperor's Council covers it); the watcher no longer awards it. */
    static final String RULING_COUNCIL = "the-imperial-ruling-council";
    static final String MOSEPS_ASSISTANT = "moseps-assistant";
    static final String COOKING = "cooking-the-books";
    static final String WILLROW = "willrow-hood";
    static final String TAIL_GUNNER = "tail-gunner";
    static final String LOCK_IT_DOWN = "see-if-you-cant-lock-it-down";
    static final String GONK = "gonk";
    static final String FIXIT = "fixit";

    private static final String IMPERIAL_SQUAD_LEADER = "Imperial Squad Leader";
    private static final String REBEL_SQUAD_LEADER = "Rebel Squad Leader";
    private static final Filter REACT_OFFICER = Filters.or(Filters.title("Echo Base Trooper Officer"), Filters.title("Snowtrooper Officer"));
    private static final Filter RECRUIT_OR_CADET = Filters.or(Filters.title("Rebel Trooper Recruit"), Filters.title("Stormtrooper Cadet"));
    /** "your leader or veteran trooper": a leader, or a trooper that is not a recruit or cadet. */
    private static final Filter LEADER_OR_VETERAN = Filters.and(Filters.character,
            Filters.or(Filters.leader, Filters.and(Filters.trooper, Filters.not(Filters.recruit), Filters.not(Filters.cadet))));
    private static final Filter GUARD = Filters.and(Filters.character, Filters.or(Filters.Rebel_Guard, Filters.Imperial_Trooper_Guard));
    private static final Filter JANUS = Filters.title("Janus Greejatus");
    private static final Filter SIM_ALOO = Filters.title("Sim Aloo");
    private static final Filter ARMED_ROYAL_GUARD = Filters.and(Filters.Royal_Guard, Filters.armedWith(Filters.Force_pike));
    private static final Filter AT_SENATE_GUARD = Filters.and(Filters.Coruscant_Guard, Filters.at(Filters.Galactic_Senate));
    private static final Filter BOARD_CARD = Filters.or(Filters.character, Filters.location);

    private static final Set<String> BOARD_ROWS = Set.of(LANDO, GUARD_DUTY, RULING_COUNCIL, COOKING);

    private final BattleAchievementWatcher.Earn _earn;
    /** playerId + "#" + achievement id, for every row already given this game. */
    private final Set<String> _given = new HashSet<String>();
    /** Recruits and cadets about to be forfeited -> whether their owner's leader or veteran trooper was at the same site. */
    private final Map<PhysicalCard, Boolean> _forfeitWithVeteran = new IdentityHashMap<PhysicalCard, Boolean>();

    public Batch28Module(BattleAchievementWatcher.Earn earn) {
        _earn = earn;
    }

    @Override
    public void onEffectResult(SwccgGame game, EffectResult result) {
        if (result instanceof PlayCardResult played) {
            PhysicalCard card = played.getPlayedCard();
            if (played.isDeployed() && card != null && BOARD_CARD.accepts(game, card)) {
                checkBoard(game, card.getOwner());
                checkSenateGuards(game);
            }
        }
        else if (result instanceof MovedResult moved) {
            if (moved.isMoveComplete() && moved.getMovedCards() != null) {
                if (moved.isReact())
                    onReact(game, moved);
                Set<String> owners = new LinkedHashSet<String>();
                for (PhysicalCard card : moved.getMovedCards()) {
                    if (card != null && card.getOwner() != null && Filters.character.accepts(game, card))
                        owners.add(card.getOwner());
                }
                for (String owner : owners)
                    checkBoard(game, owner);
                if (!owners.isEmpty())
                    checkSenateGuards(game);
            }
        }
        else if (result instanceof BattleEndedResult ended)
            onBattleEnded(game, ended.getBattleState());
        else if (result instanceof ForceDrainCompletedResult drain)
            onDrain(game, drain);
        else if (result instanceof HitResult hit)
            onHit(game, hit);
        else if (result instanceof AboutToForfeitCardFromTableResult forfeiting)
            onAboutToForfeit(game, forfeiting.getCardToBeForfeited());
        else if (result instanceof ForfeitedCardToLostPileFromTableResult forfeited)
            onForfeited(forfeited.getCard());
        else if (result instanceof ForfeitedCardToUsedPileFromTableResult forfeited)
            onForfeited(forfeited.getCard());
    }

    @Override
    public void onResponsesFinished(SwccgGame game, Collection<? extends EffectResult> results) {
        // A 'squad' move: the leader and the 3 troopers added to his move arrive in one batch of landspeed results.
        List<MovedUsingLandspeedResult> moves = null;
        for (EffectResult result : results) {
            if (result instanceof MovedUsingLandspeedResult moved && moved.isMoveComplete()) {
                if (moves == null)
                    moves = new ArrayList<MovedUsingLandspeedResult>();
                moves.add(moved);
            }
        }
        if (moves == null || moves.size() != 4)
            return;
        for (MovedUsingLandspeedResult leaderMove : moves) {
            PhysicalCard leader = leaderMove.getMovedCards().iterator().next();
            if (leader == null || leader.getOwner() == null)
                continue;
            boolean imperial = IMPERIAL_SQUAD_LEADER.equals(leader.getTitle());
            boolean rebel = REBEL_SQUAD_LEADER.equals(leader.getTitle());
            if (!imperial && !rebel)
                continue;
            Filter squadMember = rebel ? Filters.or(Filters.trooper, Filters.Rebel_Guard) : Filters.trooper;
            int squad = 0;
            for (MovedUsingLandspeedResult other : moves) {
                PhysicalCard card = other.getMovedCards().iterator().next();
                if (other == leaderMove || card == null || !leader.getOwner().equals(card.getOwner())
                        || other.getMovedTo() != leaderMove.getMovedTo() || !squadMember.accepts(game, card))
                    continue;
                squad++;
            }
            if (squad == 3)
                give(leader.getOwner(), ON_THE_DOUBLE, leader.getTitle());
        }
    }

    @Override
    public void onCardFact(SwccgGame game, String playerId, String factId, PhysicalCard card) {
        if (playerId == null || card == null || factId == null)
            return;
        switch (factId) {
            case "shawn-valdez" -> {
                // Shawn Valdez moved this trooper of yours from an adjacent site into the battle he is in.
                BattleState battle = game.getGameState().getBattleState();
                if (battle != null && playerId.equals(card.getOwner()) && Filters.trooper.accepts(game, card)
                        && game.getModifiersQuerying().getLocationThatCardIsAt(game.getGameState(), card) == battle.getBattleLocation())
                    give(playerId, HOLD_THE_LINE, card.getTitle());
            }
            case "recruit-boost" -> {
                if (playerId.equals(card.getOwner()) && RECRUIT_OR_CADET.accepts(game, card))
                    give(playerId, PAIRED, card.getTitle());
            }
            case "coruscant-guard" -> {
                if (playerId.equals(card.getOwner()) && Filters.Coruscant_Guard.accepts(game, card)) {
                    give(playerId, SENATE_GUARD, card.getTitle());
                    checkSenateGuards(game);
                }
            }
            case "power-doubled" -> {
                if (playerId.equals(card.getOwner()) && Filters.power_droid.accepts(game, card))
                    give(playerId, GONK, card.getTitle());
            }
            case "medical-droid" -> {
                if (playerId.equals(card.getOwner()) && Filters.medical_droid.accepts(game, card))
                    give(playerId, FIXIT, card.getTitle());
            }
            default -> {
            }
        }
    }

    /** Hold The Line: your trooper reacts to a Hoth site where your Echo Base Trooper Officer or Snowtrooper Officer is. */
    private void onReact(SwccgGame game, MovedResult moved) {
        PhysicalCard to = moved.getMovedTo();
        if (to == null || !Filters.Hoth_site.accepts(game, to))
            return;
        for (PhysicalCard card : moved.getMovedCards()) {
            if (card == null || card.getOwner() == null || !Filters.trooper.accepts(game, card))
                continue;
            String owner = card.getOwner();
            if (Filters.countActive(game, null, Filters.and(Filters.your(owner), REACT_OFFICER, Filters.at(to))) >= 1)
                give(owner, HOLD_THE_LINE, to.getTitle());
        }
    }

    private void onBattleEnded(SwccgGame game, BattleState state) {
        if (state == null || state.isCanceled())
            return;
        String winner = state.isWinner(game.getDarkPlayer()) ? game.getDarkPlayer()
                : (state.isWinner(game.getLightPlayer()) ? game.getLightPlayer() : null);
        if (winner == null)
            return;
        Collection<PhysicalCard> cards = state.getCardsParticipatingWhenResultDetermined(winner);
        if (cards == null || cards.isEmpty())
            cards = state.getCardsParticipating(winner);
        if (cards != null) {
            for (PhysicalCard card : cards) {
                if (card != null && ARMED_ROYAL_GUARD.accepts(game, card)) {
                    give(winner, SWORN, card.getTitle());
                    break;
                }
            }
        }
        PhysicalCard location = state.getBattleLocation();
        if (location != null && !_given.contains(winner + "#" + LOCK_IT_DOWN)) {
            int droids = 0;
            for (PhysicalCard droid : Filters.filterActive(game, null, Filters.and(Filters.your(winner), Filters.droid,
                    Filters.or(Filters.aboardAnyStarship, Filters.aboardAnyVehicle)))) {
                if (game.getModifiersQuerying().getLocationThatCardIsAt(game.getGameState(), droid) == location)
                    droids++;
            }
            if (droids >= 2)
                give(winner, LOCK_IT_DOWN, location.getTitle());
        }
    }

    private void onDrain(SwccgGame game, ForceDrainCompletedResult drain) {
        PhysicalCard location = drain.getLocation();
        String drainer = drain.getPerformingPlayerId();
        if (location == null || drainer == null)
            return;
        if (Filters.Jabbas_Palace_site.accepts(game, location)
                && Filters.countActive(game, null, Filters.and(Filters.your(drainer), Filters.Gailid, Filters.at(Filters.Audience_Chamber))) >= 1)
            give(drainer, MOSEPS_ASSISTANT, location.getTitle());
        if (Filters.Bespin_cloud_sector.accepts(game, location)
                && Filters.countActive(game, null, Filters.and(Filters.your(drainer), Filters.Tibanna_Gas_Miner, Filters.at(Filters.Cloud_City_site))) >= 1)
            give(drainer, WILLROW, location.getTitle());
    }

    /** Tail Gunner: a starship or vehicle weapon hits a starship or vehicle while the owner's gunner is aboard the shooter. */
    private void onHit(SwccgGame game, HitResult hit) {
        PhysicalCard target = hit.getCardHit();
        PhysicalCard by = hit.getHitByCard();
        if (target == null || by == null || !Filters.or(Filters.starship, Filters.vehicle).accepts(game, target))
            return;
        PhysicalCard shooter = hit.getCardFiringWeapon();
        if (hit.getHitByPermanentWeapon() != null) {
            if (shooter == null)
                shooter = by;
        }
        else {
            if (!Filters.or(Filters.starship_weapon, Filters.vehicle_weapon).accepts(game, by))
                return;
            if (shooter == null)
                shooter = by.getAttachedTo();
        }
        if (shooter == null || shooter.getOwner() == null || !Filters.or(Filters.starship, Filters.vehicle).accepts(game, shooter))
            return;
        String owner = shooter.getOwner();
        if (Filters.hasAboard(shooter, Filters.and(Filters.your(owner), Filters.gunner)).accepts(game, shooter))
            give(owner, TAIL_GUNNER, shooter.getTitle());
    }

    private void onAboutToForfeit(SwccgGame game, PhysicalCard card) {
        if (card == null || card.getOwner() == null || !RECRUIT_OR_CADET.accepts(game, card)
                || _given.contains(card.getOwner() + "#" + PAIRED))
            return;
        PhysicalCard site = game.getModifiersQuerying().getLocationThatCardIsAt(game.getGameState(), card);
        boolean veteran = site != null && Filters.countActive(game, null, Filters.and(Filters.your(card.getOwner()),
                Filters.not(Filters.sameCardId(card)), LEADER_OR_VETERAN, Filters.at(site))) >= 1;
        _forfeitWithVeteran.put(card, veteran);
    }

    private void onForfeited(PhysicalCard card) {
        Boolean veteran = card == null ? null : _forfeitWithVeteran.remove(card);
        if (Boolean.TRUE.equals(veteran))
            give(card.getOwner(), PAIRED, card.getTitle());
    }

    /** Board rows for one player, after one of their cards deployed or moved. */
    private void checkBoard(SwccgGame game, String player) {
        if (player == null || game.getGameState() == null || game.getModifiersQuerying() == null || allGiven(player))
            return;
        int guards = 0;
        int accountants = 0;
        Map<PhysicalCard, Integer> cloudCityTroopersAt = new HashMap<PhysicalCard, Integer>();
        Set<PhysicalCard> landoAt = new HashSet<PhysicalCard>();
        Map<PhysicalCard, Integer> councilAt = new HashMap<PhysicalCard, Integer>();
        for (PhysicalCard card : Filters.filterActive(game, null, Filters.and(Filters.your(player), Filters.character))) {
            if (GUARD.accepts(game, card))
                guards++;
            if (Filters.accountant.accepts(game, card))
                accountants++;
            PhysicalCard location = game.getModifiersQuerying().getLocationThatCardIsAt(game.getGameState(), card);
            if (location == null)
                continue;
            int council = Filters.Emperor.accepts(game, card) ? 1 : (JANUS.accepts(game, card) ? 2 : (SIM_ALOO.accepts(game, card) ? 4 : 0));
            if (council != 0)
                councilAt.merge(location, council, (a, b) -> a | b);
            if (!Filters.Cloud_City_site.accepts(game, location))
                continue;
            if (Filters.Lando.accepts(game, card))
                landoAt.add(location);
            if (Filters.Cloud_City_trooper.accepts(game, card))
                cloudCityTroopersAt.merge(location, 1, Integer::sum);
        }
        if (guards >= 3)
            give(player, GUARD_DUTY, null);
        if (accountants >= 2)
            give(player, COOKING, null);
        for (PhysicalCard site : landoAt) {
            if (cloudCityTroopersAt.getOrDefault(site, 0) >= 2)
                give(player, LANDO, site.getTitle());
        }
        for (Map.Entry<PhysicalCard, Integer> entry : councilAt.entrySet()) {
            if (entry.getValue() == 7)
                give(player, RULING_COUNCIL, entry.getKey().getTitle());
        }
    }

    /** Guards Of The Senate: the player with the senate majority has 2 or more Coruscant Guards at Galactic Senate. */
    private void checkSenateGuards(SwccgGame game) {
        if (game.getGameState() == null || game.getModifiersQuerying() == null)
            return;
        for (String player : new String[]{game.getDarkPlayer(), game.getLightPlayer()}) {
            if (player == null || _given.contains(player + "#" + GUARDS_OF_THE_SENATE))
                continue;
            if (Filters.countActive(game, null, Filters.and(Filters.your(player), AT_SENATE_GUARD)) < 2)
                continue;
            if (player.equals(game.getModifiersQuerying().getPlayerWithSenateMajority(game.getGameState())))
                give(player, GUARDS_OF_THE_SENATE, null);
        }
    }

    private boolean allGiven(String player) {
        for (String id : BOARD_ROWS) {
            if (!_given.contains(player + "#" + id))
                return false;
        }
        return true;
    }

    private void give(String player, String achievementId, String detail) {
        if (player != null && _given.add(player + "#" + achievementId))
            _earn.earn(player, achievementId, detail);
    }
}
