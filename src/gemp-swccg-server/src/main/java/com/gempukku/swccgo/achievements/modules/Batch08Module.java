package com.gempukku.swccgo.achievements.modules;

import com.gempukku.swccgo.achievements.BattleAchievementWatcher;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.BattleState;
import com.gempukku.swccgo.game.state.ForceDrainState;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.timing.AchievementListener;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.results.BattleResultDeterminedResult;
import com.gempukku.swccgo.logic.timing.results.HitResult;
import com.gempukku.swccgo.logic.timing.results.LostCardFromTableResult;
import com.gempukku.swccgo.logic.timing.results.LostForceResult;
import com.gempukku.swccgo.logic.timing.results.MovedResult;
import com.gempukku.swccgo.logic.timing.results.PlayCardResult;
import com.gempukku.swccgo.logic.timing.results.VehicleCrashedResult;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Batch b08 (swccg-guild/work#1685): the ground war, part 1. Walkers (AT-AT and AT-ST), snowspeeders and other
 * T-47s, speeder bikes and the Endor ground war. Rows in {@code /achievements/catalog-b08.json}.
 * Each row is earned at most once per player per game.
 */
public final class Batch08Module implements AchievementListener {
    public static final String IMPERIAL_WALKERS = "imperial-walkers-are-coming-in";
    public static final String WALKER_GARRISON = "walker-garrison";
    public static final String YOU_MAY_START = "you-may-start-your-landing";
    public static final String SPOTTED_WALKERS = "weve-spotted-imperial-walkers";
    public static final String ALL_TERRAIN = "all-terrain-armored-transport";
    public static final String SCOUT_WALKERS = "scout-walkers";
    public static final String TRAMPLE = "trample";
    public static final String WALL_OF_FIRE = "wall-of-fire";
    public static final String OUT_OF_THE_SKY = "out-of-the-sky";
    public static final String TWO_SITES_AWAY = "two-sites-away";
    public static final String SURFACE_ATTACK = "prepare-for-a-surface-attack";
    public static final String KEEP_TIGHT = "keep-tight-now";
    public static final String ROGUE_SQUADRON = "rogue-squadron";
    public static final String GOOD_SHOT_JANSON = "good-shot-janson";
    public static final String SPEEDER_CHASE = "speeder-chase";
    public static final String JAM_THEIR_COMLINK = "quick-jam-their-comlink";
    public static final String BIKER_SCOUT_PATROL = "biker-scout-patrol";
    public static final String GLIDER_ATTACK = "glider-attack";

    /** Card fact reported by Prepare For A Surface Attack (13_082) when its trigger deploys a card. */
    public static final String SURFACE_ATTACK_FACT = "surface-attack-deployed";

    private static final String WALL_OF_FIRE_TITLE = "Wall Of Fire";
    private static final String ELECTRO_RANGEFINDER = "Electro-Rangefinder";
    private static final String HIGH_SPEED_TACTICS = "High-speed Tactics";
    private static final List<String> ROGUES = List.of(Title.Rogue_1, "Rogue 2", "Rogue 3", "Rogue 4");

    private final BattleAchievementWatcher.Earn _earn;
    /** player + achievement already earned this game. */
    private final Set<String> _given = new HashSet<>();
    /** victim#turn -> Force that victim lost to You May Start Your Landing during that turn. */
    private final Map<String, Integer> _landingLoss = new HashMap<>();

    public Batch08Module(BattleAchievementWatcher.Earn earn) {
        _earn = earn;
    }

    @Override
    public void onEffectResult(SwccgGame game, EffectResult result) {
        if (game == null || game.getGameState() == null)
            return;
        if (result instanceof PlayCardResult played)
            onPlayed(game, played);
        else if (result instanceof HitResult hit)
            onHit(game, hit);
        else if (result instanceof LostCardFromTableResult lost)
            onLost(game, lost);
        else if (result instanceof LostForceResult lostForce)
            onLostForce(game, lostForce);
        else if (result instanceof BattleResultDeterminedResult determined)
            onBattleResult(game, determined);
        else if (result instanceof VehicleCrashedResult crashed)
            onCrashed(crashed);
        if (result instanceof MovedResult moved)
            onMoved(game, moved);
    }

    @Override
    public void onCardFact(SwccgGame game, String playerId, String factId, PhysicalCard card) {
        if (card == null)
            return;
        if ("interrupt-played".equals(factId)) {
            if (hasTitle(card, Title.Get_Alongside_That_One) || hasTitle(card, HIGH_SPEED_TACTICS))
                give(playerId != null ? playerId : card.getOwner(), SPEEDER_CHASE, card.getTitle());
        }
        else if (SURFACE_ATTACK_FACT.equals(factId) && card.getZone() != null && card.getZone().isInPlay())
            give(playerId != null ? playerId : card.getOwner(), SURFACE_ATTACK, card.getTitle());
    }

    // --- Deploys and moves: AT-ATs at Hoth sites, T-47s, Rogue Squadron, biker scouts, AT-ST reacts ---

    private void onPlayed(SwccgGame game, PlayCardResult played) {
        PhysicalCard card = played.getPlayedCard();
        if (card == null || !played.isDeployed())
            return;
        String player = played.getPerformingPlayerId() != null ? played.getPerformingPlayerId() : card.getOwner();
        boolean atAt = Filters.AT_AT.accepts(game, card);
        if (atAt) {
            PhysicalCard where = played.getToLocation() != null ? played.getToLocation() : played.getAtLocation();
            if (where == null)
                where = card.getAtLocation();
            if (where != null && Filters.Hoth_site.accepts(game, where) && card.getAttachedTo() == null)
                give(player, IMPERIAL_WALKERS, card.getTitle());
            noteWalkerGarrison(game, card.getOwner());
        }
        if (played.isAsReact() && Filters.AT_ST.accepts(game, card) && reactsToBattleOrDrain(game, card.getAtLocation()))
            give(card.getOwner(), SCOUT_WALKERS, card.getTitle());
        if (Filters.T_47.accepts(game, card)) {
            noteKeepTight(game, card.getOwner());
            noteRogueSquadron(game, card.getOwner());
        }
        else if (Filters.speeder_bike.accepts(game, card))
            noteBikerScouts(game, card.getOwner());
        else
            notePilotAboard(game, card);
    }

    /** A character deployed or moved aboard a T-47 or a speeder bike can complete a piloted group. */
    private void notePilotAboard(SwccgGame game, PhysicalCard card) {
        PhysicalCard vehicle = card.getAttachedTo();
        if (vehicle == null || !Filters.character.accepts(game, card))
            return;
        if (Filters.T_47.accepts(game, vehicle))
            noteRogueSquadron(game, vehicle.getOwner());
        else if (Filters.speeder_bike.accepts(game, vehicle) && Filters.biker_scout.accepts(game, card))
            noteBikerScouts(game, vehicle.getOwner());
    }

    private void onMoved(SwccgGame game, MovedResult moved) {
        Collection<PhysicalCard> cards = moved.getMovedCards();
        if (cards == null || !moved.isMoveComplete())
            return;
        for (PhysicalCard card : cards) {
            if (card == null)
                continue;
            if (Filters.AT_AT.accepts(game, card))
                noteWalkerGarrison(game, card.getOwner());
            if (moved.isReact() && Filters.AT_ST.accepts(game, card) && reactsToBattleOrDrain(game, moved.getMovedTo()))
                give(card.getOwner(), SCOUT_WALKERS, card.getTitle());
            notePilotAboard(game, card);
        }
    }

    /** Scout Walkers: the react goes to the battle or the Force drain, not away from it. */
    private static boolean reactsToBattleOrDrain(SwccgGame game, PhysicalCard to) {
        if (to == null)
            return false;
        GameState gameState = game.getGameState();
        BattleState battle = gameState.getBattleState();
        if (battle != null && battle.getBattleLocation() != null && battle.getBattleLocation().getCardId() == to.getCardId())
            return true;
        ForceDrainState drain = gameState.getForceDrainState();
        return drain != null && drain.getLocation() != null && drain.getLocation().getCardId() == to.getCardId();
    }

    private void noteWalkerGarrison(SwccgGame game, String player) {
        if (player == null || given(player, WALKER_GARRISON))
            return;
        Set<Integer> sites = new HashSet<>();
        for (PhysicalCard card : game.getGameState().getCardsInPlay()) {
            if (card == null || !player.equals(card.getOwner()) || !Filters.AT_AT.accepts(game, card))
                continue;
            PhysicalCard at = card.getAtLocation();
            if (at != null && Filters.Hoth_site.accepts(game, at))
                sites.add(at.getCardId());
        }
        if (sites.size() >= 3)
            give(player, WALKER_GARRISON, sites.size() + " Hoth sites");
    }

    private void noteKeepTight(SwccgGame game, String player) {
        if (player == null || given(player, KEEP_TIGHT))
            return;
        int count = 0;
        for (PhysicalCard card : game.getGameState().getCardsInPlay()) {
            if (card != null && player.equals(card.getOwner()) && Filters.T_47.accepts(game, card))
                count++;
        }
        if (count >= 4)
            give(player, KEEP_TIGHT, count + " T-47s");
    }

    private void noteRogueSquadron(SwccgGame game, String player) {
        if (player == null || given(player, ROGUE_SQUADRON))
            return;
        Set<String> piloted = new HashSet<>();
        for (PhysicalCard card : game.getGameState().getCardsInPlay()) {
            if (card == null || !player.equals(card.getOwner()) || !ROGUES.contains(card.getTitle()))
                continue;
            if (Filters.piloted.accepts(game, card))
                piloted.add(card.getTitle());
        }
        if (piloted.size() == ROGUES.size())
            give(player, ROGUE_SQUADRON, null);
    }

    private void noteBikerScouts(SwccgGame game, String player) {
        if (player == null || given(player, BIKER_SCOUT_PATROL))
            return;
        GameState gameState = game.getGameState();
        int count = 0;
        for (PhysicalCard card : gameState.getCardsInPlay()) {
            if (card == null || !player.equals(card.getOwner()) || !Filters.speeder_bike.accepts(game, card))
                continue;
            for (PhysicalCard pilot : gameState.getPilotCardsAboard(game.getModifiersQuerying(), card, false)) {
                if (Filters.biker_scout.accepts(game, pilot)) {
                    count++;
                    break;
                }
            }
        }
        if (count >= 4)
            give(player, BIKER_SCOUT_PATROL, count + " speeder bikes");
    }

    // --- Weapons and interrupts ---

    private void onHit(SwccgGame game, HitResult hit) {
        PhysicalCard by = hit.getHitByCard();
        PhysicalCard target = hit.getCardHit();
        if (by == null || target == null)
            return;
        if (Title.Ewok_Glider.equals(by.getTitle()) && (Filters.character.accepts(game, target) || Filters.creature.accepts(game, target))) {
            give(by.getOwner(), GLIDER_ATTACK, target.getTitle());
            return;
        }
        if (!Filters.AT_AT_Cannon.accepts(game, by))
            return;
        give(by.getOwner(), OUT_OF_THE_SKY, target.getTitle());
        if (hasRangefinder(by) && sitesApart(game, by, target) == 2)
            give(by.getOwner(), TWO_SITES_AWAY, target.getTitle());
    }

    /** Electro-Rangefinder on the cannon (Hoth), or on the AT-AT carrying it (the later printing). */
    private static boolean hasRangefinder(PhysicalCard cannon) {
        if (attachedTitled(cannon, ELECTRO_RANGEFINDER))
            return true;
        return cannon.getAttachedTo() != null && attachedTitled(cannon.getAttachedTo(), ELECTRO_RANGEFINDER);
    }

    private static boolean attachedTitled(PhysicalCard card, String title) {
        List<PhysicalCard> attached = card.getCardsAttached();
        if (attached == null)
            return false;
        for (PhysicalCard on : attached) {
            if (on != null && title.equals(on.getTitle()))
                return true;
        }
        return false;
    }

    private static int sitesApart(SwccgGame game, PhysicalCard weapon, PhysicalCard target) {
        GameState gameState = game.getGameState();
        PhysicalCard from = game.getModifiersQuerying().getLocationHere(gameState, weapon);
        PhysicalCard to = game.getModifiersQuerying().getLocationHere(gameState, target);
        if (from == null || to == null || !Filters.site.accepts(game, from) || !Filters.site.accepts(game, to))
            return -1;
        Integer distance = game.getModifiersQuerying().getDistanceBetweenSites(gameState, from, to);
        return distance == null ? -1 : distance;
    }

    private void onLost(SwccgGame game, LostCardFromTableResult lost) {
        PhysicalCard source = lost.getSourceCard();
        PhysicalCard card = lost.getCard();
        if (source == null || card == null || source.getOwner() == null || source.getOwner().equals(card.getOwner()))
            return;
        if (hasTitle(source, Title.Trample) && Filters.character.accepts(game, card))
            give(source.getOwner(), TRAMPLE, card.getTitle());
        else if (hasTitle(source, WALL_OF_FIRE_TITLE) && Filters.trooper.accepts(game, card))
            give(source.getOwner(), WALL_OF_FIRE, card.getTitle());
    }

    private void onCrashed(VehicleCrashedResult crashed) {
        PhysicalCard by = crashed.getCrashedByCard();
        PhysicalCard vehicle = crashed.getVehicleCrashed();
        if (by == null || vehicle == null || !Title.Power_Harpoon.equals(by.getTitle()))
            return;
        if (by.getOwner() != null && !by.getOwner().equals(vehicle.getOwner()))
            give(by.getOwner(), GOOD_SHOT_JANSON, vehicle.getTitle());
    }

    // --- Force loss: You May Start Your Landing ---

    private void onLostForce(SwccgGame game, LostForceResult lost) {
        PhysicalCard source = lost.getSourceCard();
        String victim = lost.getPerformingPlayerId();
        if (source == null || victim == null || lost.isFromForceDrain() || !Title.You_May_Start_Your_Landing.equals(source.getTitle()))
            return;
        String causer = source.getOwner();
        if (causer == null || causer.equals(victim))
            return;
        GameState gameState = game.getGameState();
        String turnPlayer = gameState.getCurrentPlayerId();
        String key = victim + "#" + turnPlayer + "#" + (turnPlayer == null ? 0 : gameState.getPlayersLatestTurnNumber(turnPlayer));
        int total = _landingLoss.merge(key, 1, Integer::sum);
        if (total >= 3) {
            give(causer, YOU_MAY_START, total + " Force");
            give(victim, SPOTTED_WALKERS, total + " Force");
        }
    }

    // --- Battles ---

    private void onBattleResult(SwccgGame game, BattleResultDeterminedResult determined) {
        String winner = determined.getWinner();
        BattleState battle = game.getGameState().getBattleState();
        if (winner == null || battle == null || determined.getLocation() == null || !Filters.site.accepts(game, determined.getLocation()))
            return;
        Collection<PhysicalCard> cards = battle.getCardsParticipating(winner);
        if (cards == null)
            return;
        boolean atAt = false;
        boolean atSt = false;
        boolean bike = false;
        for (PhysicalCard card : cards) {
            if (card == null)
                continue;
            atAt |= Filters.AT_AT.accepts(game, card);
            atSt |= Filters.AT_ST.accepts(game, card);
            if (!bike && Filters.speeder_bike.accepts(game, card))
                bike = !game.getGameState().getPilotCardsAboard(game.getModifiersQuerying(), card, false).isEmpty();
        }
        if (atAt && atSt)
            give(winner, ALL_TERRAIN, determined.getLocation().getTitle());
        if (bike)
            give(winner, JAM_THEIR_COMLINK, determined.getLocation().getTitle());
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
