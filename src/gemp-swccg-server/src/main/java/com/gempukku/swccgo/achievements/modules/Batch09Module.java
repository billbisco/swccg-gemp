package com.gempukku.swccgo.achievements.modules;

import com.gempukku.swccgo.achievements.BattleAchievementWatcher;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.BattleState;
import com.gempukku.swccgo.game.state.WeaponFiringState;
import com.gempukku.swccgo.logic.timing.AchievementListener;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.results.BattleEndedResult;
import com.gempukku.swccgo.logic.timing.results.BattleInitiatedResult;
import com.gempukku.swccgo.logic.timing.results.FiredWeaponResult;
import com.gempukku.swccgo.logic.timing.results.HitResult;
import com.gempukku.swccgo.logic.timing.results.IonizedResult;
import com.gempukku.swccgo.logic.timing.results.LostCardFromTableResult;
import com.gempukku.swccgo.logic.timing.results.MovedResult;
import com.gempukku.swccgo.logic.timing.results.PlayCardResult;
import com.gempukku.swccgo.logic.timing.results.RetrieveForceResult;
import com.gempukku.swccgo.logic.timing.results.VehicleCrashedResult;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/**
 * Batch b09 (ground-war): Imperial command and leaders on the ground, troopers and infantry, artillery, mines and
 * ground weapons. swccg-guild/work#1686.
 * <p>
 * Board rows (3 generals, a general + vehicle + trooper at one site, a sentry with its partner) are
 * checked only when a card that can change them deploys or moves, and only for its owner. Battle rows read the
 * winner's participants once, when the battle ends; Interrupts noted during a battle are forgotten when it ends.
 * Every row is earned at most once per player per game.
 */
public final class Batch09Module implements AchievementListener {
    static final String PREPARE_YOUR_TROOPS = "prepare-your-troops";
    static final String WELL_EARNED_COMMAND = "well-earned-command";
    static final String CHAIN_OF_COMMAND = "the-chain-of-command";
    static final String GROUND_ASSAULT = "prepare-for-ground-assault";
    static final String SENTRY_DUTY = "sentry-duty";
    static final String COMBINED_OPERATIONS = "combined-operations";
    static final String DETACHMENT = "send-a-detachment-down";
    static final String TROOPER_CHARGE = "trooper-charge";
    static final String AMBUSHED = "weve-been-ambushed";
    static final String REINFORCEMENTS = "reinforcements";
    static final String COUNTERATTACK = "counterattack";
    static final String BLAST_DOORS = "close-the-blast-doors";
    static final String CONCENTRATE_ALL_FIRE = "concentrate-all-fire";
    static final String OPEN_SHIELD = "prepare-to-open-shield";
    static final String FIRST_TRANSPORT = "the-first-transport-is-away";
    static final String REPEATING_FIRE = "repeating-fire";
    static final String MINEFIELD = "minefield";
    static final String BOOMA = "booma";
    static final String FIRE_AT_WILL = "fire-at-will";
    static final String PINNED_DOWN = "pinned-down";
    static final String ENERGY_SHELL = "energy-shell";

    private static final Set<String> LEADERSHIP = Set.of("Imperial Command", "Rebel Leadership");
    private static final Set<String> FLANKING = Set.of("Outflank", "Firefight");
    private static final Filter FLEET_ORDER_FILTER = Filters.or(Filters.title("Battle Deployment"), Filters.title("Combined Fleet Action"));
    private static final Set<String> AMBUSH_CARDS = Set.of("Counter Surprise Assault", "Surprise Counter Assault");
    private static final Set<String> REINFORCEMENT_CARDS = Set.of("Imperial Reinforcements", "Rebel Reinforcements");
    private static final Set<String> COUNTERATTACK_CARDS = Set.of("Counterattack", "Here We Go Again");
    private static final String WELL_EARNED = "Well-earned Command";
    private static final String TRANSPORT_UTINNI = "The First Transport Is Away!";
    private static final String PLANET_DEFENDER = "Planet Defender Ion Cannon";
    private static final String MEDIUM_REPEATING = "Medium Repeating Blaster Cannon";
    private static final String BOOMA_CARD = "Booma";
    private static final String ENERGY_SHELL_LAUNCHERS = "Energy Shell Launchers";
    private static final Set<String> BOARD_ROWS = Set.of(CHAIN_OF_COMMAND, GROUND_ASSAULT, SENTRY_DUTY);
    private static final Set<String> SENTRY_TITLES = Set.of("Hoth Sentry", "Death Star Sentry", "Yavin Sentry");

    private final BattleAchievementWatcher.Earn _earn;
    /** playerId + "#" + achievement id, for every row already given this game. */
    private final Set<String> _given = new HashSet<String>();
    /** Per player, the battle rows set up during the current battle (Prepare Your Troops, Trooper Charge, Pinned Down). */
    private final Map<String, Set<String>> _thisBattle = new HashMap<String, Set<String>>();

    public Batch09Module(BattleAchievementWatcher.Earn earn) {
        _earn = earn;
    }

    @Override
    public void onEffectResult(SwccgGame game, EffectResult result) {
        if (result instanceof PlayCardResult played)
            onPlayed(game, played);
        else if (result instanceof MovedResult moved) {
            if (moved.isMoveComplete() && moved.getMovedCards() != null) {
                Set<String> owners = new LinkedHashSet<String>();
                for (PhysicalCard card : moved.getMovedCards()) {
                    if (card != null && card.getOwner() != null
                            && (Filters.character.accepts(game, card) || Filters.vehicle.accepts(game, card)))
                        owners.add(card.getOwner());
                }
                for (String owner : owners)
                    checkBoard(game, owner);
            }
        }
        else if (result instanceof BattleInitiatedResult)
            _thisBattle.clear();
        else if (result instanceof BattleEndedResult ended)
            onBattleEnded(game, ended);
        else if (result instanceof HitResult hit)
            onHit(game, hit);
        else if (result instanceof VehicleCrashedResult crashed)
            onCrashed(game, crashed);
        else if (result instanceof IonizedResult ionized)
            onIonized(game, ionized);
        else if (result instanceof FiredWeaponResult fired)
            onFired(game, fired);
        else if (result instanceof LostCardFromTableResult lost)
            onLost(game, lost);
        else if (result instanceof RetrieveForceResult retrieved)
            onRetrieved(retrieved);
    }

    @Override
    public void onCardFact(SwccgGame game, String playerId, String factId, PhysicalCard card) {
        if (playerId == null || card == null || factId == null)
            return;
        switch (factId) {
            case "battle-destiny-added":
                if (titled(card, FLANKING) && duringBattle(game))
                    note(playerId, PINNED_DOWN);
                if (titled(card, LEADERSHIP) && generalInBattleAtSite(game, playerId))
                    note(playerId, PREPARE_YOUR_TROOPS);
                break;
            case "battle-destiny-limited":
                if (titled(card, LEADERSHIP) && generalInBattleAtSite(game, playerId))
                    note(playerId, PREPARE_YOUR_TROOPS);
                break;
            case "trooper-charge":
                if (duringBattle(game))
                    note(playerId, TROOPER_CHARGE);
                break;
            case "drain-canceled-with":
                if (titled(card, AMBUSH_CARDS))
                    give(playerId, AMBUSHED, card.getTitle());
                break;
            case "interrupt-played":
                if (titled(card, COUNTERATTACK_CARDS))
                    give(playerId, COUNTERATTACK, card.getTitle());
                break;
            case "full-scale-alert":
                give(playerId, BLAST_DOORS, card.getTitle());
                break;
            default:
                break;
        }
    }

    private void onPlayed(SwccgGame game, PlayCardResult played) {
        PhysicalCard card = played.getPlayedCard();
        if (card == null || !played.isDeployed())
            return;
        String player = played.getPerformingPlayerId() != null ? played.getPerformingPlayerId() : card.getOwner();
        if (Filters.weapon.accepts(game, card) && duringBattle(game))
            give(player, FIRE_AT_WILL, card.getTitle());
        if (card.getOwner() != null && (Filters.character.accepts(game, card) || Filters.vehicle.accepts(game, card)
                || titled(card, SENTRY_TITLES)))
            checkBoard(game, card.getOwner());
    }

    private void onBattleEnded(SwccgGame game, BattleEndedResult ended) {
        BattleState state = ended.getBattleState();
        Map<String, Set<String>> noted = new HashMap<String, Set<String>>(_thisBattle);
        _thisBattle.clear();
        if (state == null || state.isCanceled())
            return;
        String winner = state.isWinner(game.getDarkPlayer()) ? game.getDarkPlayer()
                : (state.isWinner(game.getLightPlayer()) ? game.getLightPlayer() : null);
        if (winner == null)
            return;
        for (String row : noted.getOrDefault(winner, Set.of()))
            give(winner, row, null);
        PhysicalCard location = state.getBattleLocation();
        if (location == null || !Filters.site.accepts(game, location))
            return;
        Collection<PhysicalCard> cards = state.getCardsParticipatingWhenResultDetermined(winner);
        if (cards == null || cards.isEmpty())
            cards = state.getCardsParticipating(winner);
        if (cards == null)
            return;
        // Send A Detachment Down: every winning card that adds ability here is a trooper or a creature vehicle.
        int withAbility = 0;
        boolean allAbilityFromDetachment = true;
        boolean wellEarned = false;
        Filter hasWellEarned = Filters.hasAttached(Filters.title(WELL_EARNED));
        for (PhysicalCard card : cards) {
            if (card == null || !winner.equals(card.getOwner()))
                continue;
            if (allAbilityFromDetachment && game.getModifiersQuerying().getAbility(game.getGameState(), card, true) > 0) {
                withAbility++;
                allAbilityFromDetachment = Filters.trooper.accepts(game, card) || Filters.creature_vehicle.accepts(game, card);
            }
            if (!wellEarned && (Filters.general.accepts(game, card) || Filters.commander.accepts(game, card))
                    && hasWellEarned.accepts(game, card))
                wellEarned = true;
        }
        if (withAbility > 0 && allAbilityFromDetachment)
            give(winner, DETACHMENT, location.getTitle());
        if (wellEarned)
            give(winner, WELL_EARNED_COMMAND, location.getTitle());
        if (!_given.contains(winner + "#" + COMBINED_OPERATIONS)
                && Filters.countActive(game, null, Filters.and(Filters.your(winner), FLEET_ORDER_FILTER)) > 0
                && Filters.countActive(game, null, Filters.and(Filters.relatedSystem(location), Filters.occupies(winner))) > 0)
            give(winner, COMBINED_OPERATIONS, location.getTitle());
    }

    private void onHit(SwccgGame game, HitResult hit) {
        PhysicalCard target = hit.getCardHit();
        PhysicalCard weapon = weaponOf(game, hit.getHitByCard());
        if (target == null || weapon == null || weapon.getOwner() == null)
            return;
        if (ENERGY_SHELL_LAUNCHERS.equals(weapon.getTitle()))
            give(weapon.getOwner(), ENERGY_SHELL, target.getTitle());
        if (Filters.vehicle.accepts(game, target) && Filters.artillery_weapon.accepts(game, weapon))
            give(weapon.getOwner(), CONCENTRATE_ALL_FIRE, weapon.getTitle());
    }

    private void onCrashed(SwccgGame game, VehicleCrashedResult crashed) {
        PhysicalCard vehicle = crashed.getVehicleCrashed();
        PhysicalCard weapon = weaponOf(game, crashed.getCrashedByCard());
        if (vehicle != null && weapon != null && weapon.getOwner() != null && Filters.artillery_weapon.accepts(game, weapon))
            give(weapon.getOwner(), CONCENTRATE_ALL_FIRE, weapon.getTitle());
    }

    /** Ionized while Planet Defender Ion Cannon is the weapon firing (the result does not name the weapon). */
    private void onIonized(SwccgGame game, IonizedResult ionized) {
        PhysicalCard starship = ionized.getCardIonized();
        PhysicalCard weapon = weaponOf(game, null);
        if (starship != null && weapon != null && weapon.getOwner() != null && PLANET_DEFENDER.equals(weapon.getTitle())
                && Filters.capital_starship.accepts(game, starship))
            give(weapon.getOwner(), OPEN_SHIELD, starship.getTitle());
    }

    private void onFired(SwccgGame game, FiredWeaponResult fired) {
        PhysicalCard weapon = fired.getWeaponCardFired();
        if (weapon == null || weapon.getOwner() == null || !MEDIUM_REPEATING.equals(weapon.getTitle()))
            return;
        Collection<PhysicalCard> targets = fired.getTargets();
        if (targets == null || targets.size() < 2 || !fired.getTargetsNotHit().isEmpty())
            return;
        int characters = 0;
        for (PhysicalCard target : targets) {
            if (target != null && Filters.character.accepts(game, target))
                characters++;
        }
        if (characters >= 2)
            give(weapon.getOwner(), REPEATING_FIRE, null);
    }

    private void onLost(SwccgGame game, LostCardFromTableResult lost) {
        PhysicalCard card = lost.getCard();
        if (card == null || card.getOwner() == null)
            return;
        PhysicalCard weapon = weaponOf(game, lost.getSourceCard());
        if (weapon == null || weapon.getOwner() == null || weapon.getOwner().equals(card.getOwner()))
            return;
        boolean character = Filters.character.accepts(game, card);
        boolean vehicle = Filters.vehicle.accepts(game, card);
        if (Filters.mine.accepts(game, weapon) && (character || vehicle || Filters.starship.accepts(game, card)))
            give(weapon.getOwner(), MINEFIELD, card.getTitle());
        if (BOOMA_CARD.equals(weapon.getTitle()) && (character || vehicle))
            give(weapon.getOwner(), BOOMA, card.getTitle());
    }

    private void onRetrieved(RetrieveForceResult retrieved) {
        PhysicalCard source = retrieved.getSourceCard();
        String player = retrieved.getPerformingPlayerId();
        if (source == null || player == null)
            return;
        // One result per card retrieved; the amount is the count so far in this retrieval.
        if (retrieved.getAmountOfForceRetrieved() == 2 && titled(source, REINFORCEMENT_CARDS))
            give(player, REINFORCEMENTS, source.getTitle());
        if (retrieved.getAmountOfForceRetrieved() == 1 && TRANSPORT_UTINNI.equals(source.getTitle()))
            give(player, FIRST_TRANSPORT, source.getTitle());
    }

    /** Board rows for one player, after one of their characters, vehicles or sentry Effects deployed or moved. */
    private void checkBoard(SwccgGame game, String player) {
        if (player == null || game.getGameState() == null || game.getModifiersQuerying() == null || allGiven(player))
            return;
        // Light Side only (Bill, 21 Dec 2026): Dark has just two Decipher generals (Tagge, Veers); Imperial Admiralty is its row.
        if (!_given.contains(player + "#" + CHAIN_OF_COMMAND) && player.equals(game.getLightPlayer())
                && Filters.countActive(game, null, Filters.and(Filters.your(player), Filters.general)) >= 3)
            give(player, CHAIN_OF_COMMAND, null);
        if (!_given.contains(player + "#" + GROUND_ASSAULT))
            checkGroundAssault(game, player);
        if (!_given.contains(player + "#" + SENTRY_DUTY))
            checkSentry(game, player);
    }

    private void checkGroundAssault(SwccgGame game, String player) {
        Map<PhysicalCard, Integer> kindsAt = new HashMap<PhysicalCard, Integer>();
        Filter units = Filters.and(Filters.your(player), Filters.or(Filters.general, Filters.vehicle, Filters.trooper));
        for (PhysicalCard card : Filters.filterActive(game, null, units)) {
            PhysicalCard site = siteOf(game, card);
            if (site == null)
                continue;
            int kinds = (Filters.general.accepts(game, card) ? 1 : 0) | (Filters.vehicle.accepts(game, card) ? 2 : 0)
                    | (Filters.trooper.accepts(game, card) ? 4 : 0);
            int all = kindsAt.merge(site, kinds, (a, b) -> a | b);
            if (all == 7) {
                give(player, GROUND_ASSAULT, site.getTitle());
                return;
            }
        }
    }

    /** The partners' own condition: Hoth Sentry with McQuarrie on Hoth, and so on (Card7_018, Card7_171, Card7_019). */
    private void checkSentry(SwccgGame game, String player) {
        if (sentryPair(game, player, Filters.Hoth_Sentry, Filters.McQuarrie, "Hoth"))
            give(player, SENTRY_DUTY, "Hoth Sentry");
        else if (sentryPair(game, player, Filters.Death_Star_Sentry, Filters.Grenwick, "Death Star"))
            give(player, SENTRY_DUTY, "Death Star Sentry");
        else if (sentryPair(game, player, Filters.Yavin_Sentry, Filters.Grondorn, "Yavin 4"))
            give(player, SENTRY_DUTY, "Yavin Sentry");
    }

    private static boolean sentryPair(SwccgGame game, String player, Filter sentry, Filter partner, String planet) {
        return Filters.countActive(game, null, Filters.and(Filters.your(player), sentry)) > 0
                && Filters.countActive(game, null, Filters.and(Filters.your(player), partner, Filters.on(planet))) > 0;
    }

    /** Your general takes part in the current battle, and the battle is at a site. */
    private static boolean generalInBattleAtSite(SwccgGame game, String player) {
        BattleState state = game.getGameState().getBattleState();
        if (state == null || state.getBattleLocation() == null || !Filters.site.accepts(game, state.getBattleLocation()))
            return false;
        for (PhysicalCard card : state.getCardsParticipating(player)) {
            if (card != null && player.equals(card.getOwner()) && Filters.general.accepts(game, card))
                return true;
        }
        return false;
    }

    private static boolean duringBattle(SwccgGame game) {
        return game.getGameState() != null && game.getGameState().isDuringBattle();
    }

    /** The weapon behind a result: the card itself when it is a weapon, otherwise the weapon now firing. */
    private static PhysicalCard weaponOf(SwccgGame game, PhysicalCard card) {
        if (card != null && Filters.weapon.accepts(game, card))
            return card;
        WeaponFiringState firing = game.getGameState() == null ? null : game.getGameState().getWeaponFiringState();
        PhysicalCard firingCard = firing == null ? null : firing.getCardFiring();
        return firingCard != null && Filters.weapon.accepts(game, firingCard) ? firingCard : null;
    }

    private static PhysicalCard siteOf(SwccgGame game, PhysicalCard card) {
        PhysicalCard location = game.getModifiersQuerying().getLocationThatCardIsAt(game.getGameState(), card);
        return location != null && Filters.site.accepts(game, location) ? location : null;
    }

    private static boolean titled(PhysicalCard card, Set<String> titles) {
        if (card.getTitle() != null && titles.contains(card.getTitle()))
            return true;
        if (card.getTitles() != null) {
            for (String title : card.getTitles()) {
                if (titles.contains(title))
                    return true;
            }
        }
        return false;
    }

    private void note(String player, String row) {
        if (!_given.contains(player + "#" + row))
            _thisBattle.computeIfAbsent(player, p -> new HashSet<String>()).add(row);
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
