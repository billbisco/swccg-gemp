package com.gempukku.swccgo.achievements.modules;

import com.gempukku.swccgo.achievements.BattleAchievementWatcher;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.BattleState;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.game.state.WeaponFiringState;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.ModifierType;
import com.gempukku.swccgo.logic.timing.AchievementListener;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.results.BattleEndedResult;
import com.gempukku.swccgo.logic.timing.results.BattleInitiatedResult;
import com.gempukku.swccgo.logic.timing.results.FiredWeaponResult;
import com.gempukku.swccgo.logic.timing.results.ForceDrainCompletedResult;
import com.gempukku.swccgo.logic.timing.results.ForfeitedCardToLostPileFromTableResult;
import com.gempukku.swccgo.logic.timing.results.HitResult;
import com.gempukku.swccgo.logic.timing.results.LostCardFromTableResult;
import com.gempukku.swccgo.logic.timing.results.LostForceResult;
import com.gempukku.swccgo.logic.timing.results.PlayCardResult;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Batch 16 (swccg-guild/work#1693): admirals and fleet command, and the 16 Admiral's Orders.
 * Each row is earned at most once per player per game.
 */
public final class Batch16Module implements AchievementListener {
    public static final String IMPERIAL_ADMIRALTY = "imperial-admiralty";
    public static final String PIETT_IN_COMMAND = "youre-in-command-now-admiral-piett";
    public static final String ACKBARS_COMMAND = "ackbars-command";
    public static final String THE_CHIMAERA = "the-chimaera";
    public static final String ADMIRALS_COMMAND = "admirals-command";
    public static final String PREPARE_FOR_MY_ARRIVAL = "prepare-for-my-arrival";
    public static final String AS_CLUMSY = "as-clumsy-as-he-is-stupid";
    public static final String FAILED_ME = "you-have-failed-me-for-the-last-time";
    public static final String FLEET_ORDERS = "fleet-orders";
    public static final String COUNTERMANDED = "countermanded";
    public static final String OUTFLANKED = "outflanked";
    public static final String SPUN_OUT = "spun-out";
    public static final String NOTHING_GETS_OFF = "nothing-gets-off-the-system";
    public static final String ADMIRAL_ON_THE_BRIDGE = "admiral-on-the-bridge";
    public static final String FLEET_AND_FIGHTERS = "fleet-and-fighters";
    public static final String ROLLING_OUT = "rolling-out";
    public static final String CONCENTRATE_FIRE = "concentrate-fire";
    public static final String SECOND_SHOT = "second-shot";
    public static final String BACK_TO_THE_HANGAR = "back-to-the-hangar";
    public static final String DOCKING_BAY_DRAIN = "docking-bay-drain";
    public static final String POINT_BLANK_RANGE = "point-blank-range";
    public static final String GOOD_TRICK = "thats-a-good-trick";
    public static final String OOPS = "oops";
    public static final String TORPEDOES_AWAY = "torpedoes-away";
    public static final String SHOOT_FIRST = "shoot-first";
    public static final String SMUGGLERS_SHORTCUT = "smugglers-shortcut";
    public static final String BLACK_SUN_RISING = "black-sun-rising";

    /** Card fact (Battle Deployment, Combined Fleet Action): card = the combat vehicle just deployed from Reserve Deck. */
    public static final String FACT_ORDER_VEHICLE = "order-vehicle-deployed";
    /** Card fact (Concentrate All Fire, Fighter Cover): the starship weapon destiny was canceled and redrawn. */
    public static final String FACT_WEAPON_REDRAW = "weapon-destiny-redrawn";
    /** Card fact (I'll Take The Leader, Fighters Coming In): card = the starfighter relocated to a docking bay. */
    public static final String FACT_HANGAR = "starfighter-relocated-to-docking-bay";
    /** Card fact (Taking Them With Us, Intensify The Forward Batteries): card = the capital starship whose defense value is -4. */
    public static final String FACT_DEFENSE_REDUCED = "capital-defense-reduced";
    /** Card fact (No Questions Asked): card = the blaster (or smuggler with a permanent blaster) about to fire. */
    public static final String FACT_NQA_FIRE = "no-questions-asked-fire";
    /** Card fact (No Questions Asked): card = the smuggler that just moved using landspeed. */
    public static final String FACT_NQA_MOVE = "no-questions-asked-move";
    /** Card fact (Black Sun Fleet): card = the [Independent] starship that just made a regular move. */
    public static final String FACT_BLACK_SUN_MOVE = "black-sun-fleet-move";
    /** Existing card fact (AddBattleDestinyEffect): card = the card adding the battle destiny. */
    private static final String FACT_BATTLE_DESTINY_ADDED = "battle-destiny-added";

    private static final Set<String> CAPITAL_SUPPORT = Set.of("Capital Support", "We're In Attack Position Now");
    private static final Set<String> FLEET_ACTION = Set.of("Combined Fleet Action", "Battle Deployment");
    private static final Set<String> CONCENTRATE = Set.of("Concentrate All Fire", "Fighter Cover");
    private static final Set<String> HANGAR_ORDERS = Set.of("I'll Take The Leader", "Fighters Coming In");
    private static final Set<String> SPINNING = Set.of("I'll Try Spinning", "The Deflector Shield Is Too Strong");
    private static final Set<String> LEFT = Set.of("Let's Go Left", "Nothing Can Get Through Our Shield");
    private static final String ALERT = "Alert My Star Destroyer!";
    /** Pilots deploy -1 (or -2 if an admiral) aboard capital starships: Capital Support (9_1) and We're In Attack Position Now (9_96). */
    private static final Set<String> PILOT_DISCOUNT_ORDERS = Set.of("9_1", "9_96");

    private final BattleAchievementWatcher.Earn _earn;
    /** player + "\0" + achievement id: rows already earned this game. */
    private final Set<String> _given = new HashSet<>();
    /** Your starfighters that fired a weapon in the current battle, per player. */
    private final Map<String, Set<PhysicalCard>> _fighterFired = new HashMap<>();
    /** Opponent's capital starships whose defense value a player reduced in the current battle, per player. */
    private final Map<String, Set<PhysicalCard>> _reduced = new HashMap<>();
    /** The weapon firing in which a player canceled and redrew the starship weapon destiny. */
    private final Map<String, WeaponFiringState> _redrawFiring = new HashMap<>();
    /** The blaster (or smuggler) about to fire through No Questions Asked, per player. */
    private final Map<String, PhysicalCard> _nqaPending = new HashMap<>();
    /** The weapon firing started through No Questions Asked, per player. */
    private final Map<String, WeaponFiringState> _nqaFiring = new HashMap<>();
    /** Starship moved through Black Sun Fleet -> the mover's turn number. */
    private final Map<PhysicalCard, Integer> _blackSunMoved = new HashMap<>();

    public Batch16Module(BattleAchievementWatcher.Earn earn) {
        _earn = earn;
    }

    @Override
    public void onEffectResult(SwccgGame game, EffectResult result) {
        if (result instanceof BattleInitiatedResult) {
            _fighterFired.clear();
            _reduced.clear();
        }
        else if (result instanceof BattleEndedResult ended) {
            onBattleEnded(game, ended.getBattleState());
            _fighterFired.clear();
            _reduced.clear();
        }
        else if (result instanceof PlayCardResult played)
            onPlayed(game, played);
        else if (result instanceof LostCardFromTableResult lost)
            onLost(game, lost.getCard(), lost.getSourceCard());
        else if (result instanceof ForfeitedCardToLostPileFromTableResult forfeited)
            onLost(game, forfeited.getCard(), null);
        else if (result instanceof LostForceResult lostForce)
            onLostForce(game, lostForce);
        else if (result instanceof FiredWeaponResult fired)
            onFired(game, fired);
        else if (result instanceof HitResult hit)
            onHit(game, hit);
        else if (result instanceof ForceDrainCompletedResult drain)
            onDrain(game, drain);
    }

    @Override
    public void onCardFact(SwccgGame game, String playerId, String factId, PhysicalCard card) {
        if (playerId == null || factId == null || card == null)
            return;
        switch (factId) {
            case FACT_BATTLE_DESTINY_ADDED:
                onBattleDestinyAdded(game, playerId, card);
                break;
            case FACT_ORDER_VEHICLE:
                if (card.getZone() != null && card.getZone().isInPlay() && Filters.combat_vehicle.accepts(game, card))
                    give(playerId, ROLLING_OUT);
                break;
            case FACT_WEAPON_REDRAW:
                WeaponFiringState firing = game.getGameState().getWeaponFiringState();
                if (firing != null)
                    _redrawFiring.put(playerId, firing);
                break;
            case FACT_HANGAR:
                if (playerId.equals(card.getOwner()) && Filters.starfighter.accepts(game, card))
                    give(playerId, BACK_TO_THE_HANGAR);
                break;
            case FACT_DEFENSE_REDUCED:
                if (game.getGameState().getBattleState() != null && !playerId.equals(card.getOwner()))
                    _reduced.computeIfAbsent(playerId, ignored -> new HashSet<>()).add(card);
                break;
            case FACT_NQA_FIRE:
                _nqaPending.put(playerId, card);
                _nqaFiring.remove(playerId);
                break;
            case FACT_NQA_MOVE:
                if (playerId.equals(card.getOwner()) && Filters.smuggler.accepts(game, card))
                    give(playerId, SMUGGLERS_SHORTCUT);
                break;
            case FACT_BLACK_SUN_MOVE:
                if (playerId.equals(card.getOwner()) && Filters.starship.accepts(game, card))
                    _blackSunMoved.put(card, game.getGameState().getPlayersLatestTurnNumber(playerId));
                break;
            default:
                break;
        }
    }

    /** Battle wins: Piett, Ackbar, Thrawn, Fleet And Fighters, Black Sun Rising. */
    private void onBattleEnded(SwccgGame game, BattleState state) {
        if (state == null || state.isCanceled())
            return;
        String winner = state.isWinner(game.getDarkPlayer()) ? game.getDarkPlayer()
                : (state.isWinner(game.getLightPlayer()) ? game.getLightPlayer() : null);
        if (winner == null)
            return;
        PhysicalCard location = state.getBattleLocation();
        if (location == null || !Filters.system.accepts(game, location))
            return;
        Collection<PhysicalCard> cards = participating(state, winner);
        if (cards == null)
            return;
        boolean dark = winner.equals(game.getDarkPlayer());
        boolean starfighter = false;
        boolean capital = false;
        for (PhysicalCard card : cards) {
            if (card == null || !winner.equals(card.getOwner()) || !Filters.starship.accepts(game, card))
                continue;
            if (Filters.starfighter.accepts(game, card))
                starfighter = true;
            if (Filters.capital_starship.accepts(game, card))
                capital = true;
            if (dark && Filters.and(Filters.Executor, Filters.hasPiloting(card, Filters.Piett)).accepts(game, card))
                give(winner, PIETT_IN_COMMAND);
            if (dark && Filters.and(Filters.Star_Destroyer, Filters.hasPiloting(card, Filters.Thrawn)).accepts(game, card))
                give(winner, THE_CHIMAERA);
            if (!dark && Filters.and(Filters.Home_One, Filters.hasPiloting(card, Filters.Ackbar)).accepts(game, card))
                give(winner, ACKBARS_COMMAND);
            Integer movedOnTurn = _blackSunMoved.get(card);
            if (dark && movedOnTurn != null && winner.equals(game.getGameState().getCurrentPlayerId())
                    && movedOnTurn == game.getGameState().getPlayersLatestTurnNumber(winner))
                give(winner, BLACK_SUN_RISING);
        }
        if (starfighter && capital && hasOrder(game, winner, FLEET_ACTION))
            give(winner, FLEET_AND_FIGHTERS);
    }

    private void onPlayed(SwccgGame game, PlayCardResult played) {
        PhysicalCard card = played.getPlayedCard();
        if (card == null || !played.isDeployed() || card.getOwner() == null || card.getBlueprint() == null)
            return;
        String owner = card.getOwner();
        // Admiral's Orders: Fleet Orders, and Countermanded while the replaced order is still on table.
        if (Filters.Admirals_Order.accepts(game, card)) {
            give(owner, FLEET_ORDERS);
            PhysicalCard other = Filters.findFirstFromAllOnTable(game, Filters.and(Filters.Admirals_Order, Filters.not(card)));
            if (other != null && other.getOwner() != null && !owner.equals(other.getOwner()))
                give(owner, COUNTERMANDED);
            return;
        }
        PhysicalCard on = played.getAttachedTo() != null ? played.getAttachedTo() : card.getAttachedTo();
        // Prepare For My Arrival: Alert My Star Destroyer! deployed on your character.
        if (ALERT.equals(card.getTitle())) {
            if (on != null && owner.equals(on.getOwner()) && Filters.character.accepts(game, on))
                give(owner, PREPARE_FOR_MY_ARRIVAL);
            return;
        }
        if (!Filters.and(Filters.character, Filters.admiral).accepts(game, card))
            return;
        // Admiral On The Bridge: aboard your capital starship while Capital Support or We're In Attack Position Now is on table.
        if (on != null && owner.equals(on.getOwner()) && Filters.capital_starship.accepts(game, on) && pilotDiscountOrderOnTable(game))
            give(owner, ADMIRAL_ON_THE_BRIDGE);
        // Imperial Admiralty: 3 or more of Dark's admirals on table.
        if (owner.equals(game.getDarkPlayer()) && countAdmirals(game, owner) >= 3)
            give(owner, IMPERIAL_ADMIRALTY);
    }

    private static int countAdmirals(SwccgGame game, String owner) {
        int count = 0;
        Filter admiral = Filters.and(Filters.character, Filters.admiral);
        for (PhysicalCard card : game.getGameState().getCardsInPlay()) {
            if (owner.equals(card.getOwner()) && card.getZone() != null && card.getZone().isInPlay() && admiral.accepts(game, card))
                count++;
        }
        return count;
    }

    private static boolean pilotDiscountOrderOnTable(SwccgGame game) {
        PhysicalCard order = Filters.findFirstFromAllOnTable(game, Filters.Admirals_Order);
        return order != null && order.getBlueprintId(true) != null && PILOT_DISCOUNT_ORDERS.contains(order.getBlueprintId(true));
    }

    /** As Clumsy As He Is Stupid / You Have Failed Me; That's A Good Trick / Oops! / Spun Out. */
    private void onLost(SwccgGame game, PhysicalCard card, PhysicalCard source) {
        if (card == null || card.getOwner() == null || card.getBlueprint() == null)
            return;
        String owner = card.getOwner();
        if (Filters.and(Filters.character, Filters.admiral).accepts(game, card)) {
            give(game.getOpponent(owner), AS_CLUMSY);
            give(owner, FAILED_ME);
        }
        if (source == null || source.getOwner() == null || !SPINNING.contains(source.getTitle()) || !Filters.starfighter.accepts(game, card))
            return;
        if (owner.equals(source.getOwner()))
            give(owner, OOPS);
        else {
            give(source.getOwner(), GOOD_TRICK);
            give(owner, SPUN_OUT);
        }
    }

    /** Outflanked, Nothing Gets Off The System, Torpedoes Away. */
    private void onLostForce(SwccgGame game, LostForceResult lost) {
        PhysicalCard source = lost.getSourceCard();
        String victim = lost.getPerformingPlayerId();
        if (source == null || victim == null || source.getOwner() == null || source.getOwner().equals(victim)
                || lost.isFromForceDrain() || lost.isBattleDamage() || !Filters.Admirals_Order.accepts(game, source))
            return;
        give(victim, OUTFLANKED);
        if (CAPITAL_SUPPORT.contains(source.getTitle()))
            give(source.getOwner(), NOTHING_GETS_OFF);
        if (LEFT.contains(source.getTitle()) && lost.getAmountOfForceLost() >= 2)
            give(source.getOwner(), TORPEDOES_AWAY);
    }

    /** Concentrate Fire; Shoot First (the No Questions Asked firing starts). */
    private void onFired(SwccgGame game, FiredWeaponResult fired) {
        PhysicalCard firing = fired.getCardFiringWeapon();
        PhysicalCard weapon = fired.getWeaponCardFired();
        if (firing == null || firing.getOwner() == null)
            return;
        String owner = firing.getOwner();
        PhysicalCard pending = _nqaPending.get(owner);
        if (pending != null && (pending == weapon || pending == firing)) {
            _nqaPending.remove(owner);
            WeaponFiringState state = game.getGameState().getWeaponFiringState();
            if (state != null)
                _nqaFiring.put(owner, state);
        }
        if (game.getGameState().getBattleState() == null || !Filters.starfighter.accepts(game, firing) || !hasOrder(game, owner, CONCENTRATE))
            return;
        Set<PhysicalCard> fighters = _fighterFired.computeIfAbsent(owner, ignored -> new HashSet<>());
        fighters.add(firing);
        if (fighters.size() >= 3)
            give(owner, CONCENTRATE_FIRE);
    }

    /** Second Shot, Point Blank Range, Shoot First. */
    private void onHit(SwccgGame game, HitResult hit) {
        PhysicalCard firing = hit.getCardFiringWeapon();
        PhysicalCard target = hit.getCardHit();
        if (firing == null || target == null || firing.getOwner() == null)
            return;
        String owner = firing.getOwner();
        WeaponFiringState current = game.getGameState().getWeaponFiringState();
        if (current != null && current == _redrawFiring.get(owner))
            give(owner, SECOND_SHOT);
        Set<PhysicalCard> reduced = _reduced.get(owner);
        if (reduced != null && reduced.contains(target) && !owner.equals(target.getOwner()) && isStarshipWeapon(game, hit))
            give(owner, POINT_BLANK_RANGE);
        if (current != null && current == _nqaFiring.get(owner) && Filters.character.accepts(game, target)
                && !owner.equals(target.getOwner()) && Filters.smuggler.accepts(game, firing))
            give(owner, SHOOT_FIRST);
    }

    private static boolean isStarshipWeapon(SwccgGame game, HitResult hit) {
        if (hit.getHitByPermanentWeapon() != null)
            return Filters.starship.accepts(game, hit.getCardFiringWeapon());
        return hit.getHitByCard() != null && Filters.starship_weapon.accepts(game, hit.getHitByCard());
    }

    /** Docking Bay Drain: the drain at a docking bay got +1 from your I'll Take The Leader or Fighters Coming In. */
    private void onDrain(SwccgGame game, ForceDrainCompletedResult drain) {
        PhysicalCard location = drain.getLocation();
        String drainer = drain.getPerformingPlayerId();
        if (location == null || drainer == null || !Filters.docking_bay.accepts(game, location))
            return;
        GameState gameState = game.getGameState();
        for (Modifier modifier : game.getModifiersQuerying().getModifiersAffectingCard(gameState, ModifierType.FORCE_DRAIN_AMOUNT, location)) {
            PhysicalCard source = modifier.getSource(gameState);
            if (source != null && drainer.equals(source.getOwner()) && HANGAR_ORDERS.contains(source.getTitle())
                    && modifier.isForPlayer(drainer) && modifier.getForceDrainModifier(drainer, gameState, game.getModifiersQuerying(), location) > 0) {
                give(drainer, DOCKING_BAY_DRAIN);
                return;
            }
        }
    }

    /** Admiral's Command: Imperial Command or Rebel Leadership adds a battle destiny in a battle at a system with your admiral. */
    private void onBattleDestinyAdded(SwccgGame game, String playerId, PhysicalCard card) {
        String title = card.getTitle();
        if (title == null || !(title.startsWith("Imperial Command") || title.startsWith("Rebel Leadership")))
            return;
        BattleState state = game.getGameState().getBattleState();
        if (state == null || state.getBattleLocation() == null || !Filters.system.accepts(game, state.getBattleLocation()))
            return;
        Collection<PhysicalCard> cards = state.getCardsParticipating(playerId);
        if (cards == null)
            return;
        for (PhysicalCard participant : cards) {
            if (participant != null && playerId.equals(participant.getOwner()) && Filters.and(Filters.character, Filters.admiral).accepts(game, participant)) {
                give(playerId, ADMIRALS_COMMAND);
                return;
            }
        }
    }

    private static boolean hasOrder(SwccgGame game, String player, Set<String> titles) {
        PhysicalCard order = Filters.findFirstFromAllOnTable(game, Filters.and(Filters.Admirals_Order, Filters.owner(player)));
        return order != null && titles.contains(order.getTitle());
    }

    private static Collection<PhysicalCard> participating(BattleState state, String player) {
        Collection<PhysicalCard> cards = state.getCardsParticipatingWhenResultDetermined(player);
        if (cards == null || cards.isEmpty())
            cards = state.getCardsParticipating(player);
        return cards;
    }

    private void give(String player, String id) {
        if (player != null && _given.add(player + "\0" + id))
            _earn.earn(player, id, null);
    }
}
