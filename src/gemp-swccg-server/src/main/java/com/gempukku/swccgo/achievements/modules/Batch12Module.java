package com.gempukku.swccgo.achievements.modules;

import com.gempukku.swccgo.achievements.AchievementTitles;
import com.gempukku.swccgo.achievements.BattleAchievementWatcher;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.BattleState;
import com.gempukku.swccgo.logic.timing.AchievementListener;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.results.BattleEndedResult;
import com.gempukku.swccgo.logic.timing.results.BattleInitiatedResult;
import com.gempukku.swccgo.logic.timing.results.ExcludedFromBattleResult;
import com.gempukku.swccgo.logic.timing.results.FiredWeaponResult;
import com.gempukku.swccgo.logic.timing.results.HitResult;
import com.gempukku.swccgo.logic.timing.results.PlayCardResult;
import com.gempukku.swccgo.logic.timing.results.RetrieveForceResult;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Batch 12 (swccg-guild/work#1689): snub fighters and the Rebel starfighter mix; matching pilots and named starships.
 * Each row is earned at most once per player per game.
 */
public final class Batch12Module implements AchievementListener {
    public static final String ALL_FIGHTERS_FOLLOW_ME = "all-fighters-follow-me";
    public static final String BALANCED_ATTACK = "balanced-attack";
    public static final String LOCK_S_FOILS = "lock-s-foils-in-attack-position";
    public static final String GREEN_SQUADRON = "green-squadron";
    public static final String GOLD_SQUADRON = "gold-squadron";
    public static final String BLUE_SQUADRON = "blue-squadron";
    public static final String HEADHUNTERS = "headhunters";
    public static final String B_WING_BARRAGE = "b-wing-barrage";
    public static final String GREEN_LEADERS_SHOT = "green-leaders-shot";
    public static final String KOENSAYR_LINE = "koensayr-line";
    public static final String HEADHUNTER_COVER = "headhunter-cover";
    public static final String STANDING_BY = "standing-by";
    public static final String MAN_YOUR_SHIPS = "man-your-ships";
    public static final String RED_FIVE_STANDING_BY = "red-five-standing-by";
    public static final String WINGMEN = "wingmen";
    public static final String BRAVO_SQUADRON = "bravo-squadron";
    public static final String SHES_GOT_IT = "shes-got-it-where-it-counts";
    public static final String TWO_OF_THEM = "two-of-them-coming-right-at-us";
    public static final String SUBSTANTIAL_REWARD = "there-will-be-a-substantial-reward";
    public static final String EMPERORS_ARRIVAL = "the-emperors-arrival";
    public static final String LORD_VADERS_SHUTTLE = "lord-vaders-shuttle";
    public static final String IT_CHECKS_OUT = "it-checks-out";

    /** Facts reported by card hooks (Card7_084, Card9_032, ReportMatchingPairDeployedEffect). */
    public static final String FACT_BALANCED_ATTACK = "balanced-attack|";
    public static final String FACT_CLOSE_AIR_SUPPORT = "close-air-support";
    public static final String FACT_MATCHING_PAIR = "matching-pair-deployed";

    private static final Filter[] SNUB_CLASSES = {Filters.A_wing, Filters.B_wing, Filters.X_wing, Filters.Y_wing, Filters.Z_95};
    private static final Filter BOUNTY_HUNTER_STARSHIP = Filters.or(Filters.Slave_I, Filters.Hounds_Tooth,
            Filters.persona(Persona.IG2000), Filters.persona(Persona.MIST_HUNTER), Filters.Punishing_One);
    private static final Filter VADERS_PERSONAL_SHUTTLE = Filters.persona(Persona.VADERS_PERSONAL_SHUTTLE);
    private static final String EMPERORS_PERSONAL_SHUTTLE = "Emperor's Personal Shuttle";

    private final BattleAchievementWatcher.Earn _earn;
    /** player + "\0" + achievement id: rows already earned this game. */
    private final Set<String> _given = new HashSet<>();
    /** B-wing firing during the current battle -> the weapons (card or permanent weapon) it fired. */
    private final Map<PhysicalCard, Set<Object>> _bwingWeapons = new IdentityHashMap<>();
    /** player -> starfighters deployed with their matching pilot by Squadron Assignments and the like this game. */
    private final Map<String, Set<Integer>> _pairsDeployed = new HashMap<>();

    public Batch12Module(BattleAchievementWatcher.Earn earn) {
        _earn = earn;
    }

    @Override
    public void onEffectResult(SwccgGame game, EffectResult result) {
        if (result instanceof BattleEndedResult ended) {
            _bwingWeapons.clear();
            onBattleEnded(game, ended.getBattleState());
        }
        else if (result instanceof BattleInitiatedResult)
            _bwingWeapons.clear();
        else if (result instanceof FiredWeaponResult fired)
            onFired(game, fired);
        else if (result instanceof HitResult hit)
            onHit(game, hit);
        else if (result instanceof PlayCardResult played)
            onPlayed(game, played);
        else if (result instanceof RetrieveForceResult retrieved)
            onRetrieved(game, retrieved);
        else if (result instanceof ExcludedFromBattleResult excluded)
            onExcluded(game, excluded);
    }

    @Override
    public void onCardFact(SwccgGame game, String playerId, String factId, PhysicalCard card) {
        if (playerId == null || factId == null)
            return;
        if (factId.startsWith(FACT_BALANCED_ATTACK)) {
            if (amount(factId) >= 3 && playerId.equals(game.getLightPlayer()))
                give(playerId, BALANCED_ATTACK);
        }
        else if (FACT_CLOSE_AIR_SUPPORT.equals(factId)) {
            if (playerId.equals(game.getLightPlayer()))
                give(playerId, HEADHUNTER_COVER);
        }
        else if (FACT_MATCHING_PAIR.equals(factId) && card != null) {
            Set<Integer> starfighters = _pairsDeployed.computeIfAbsent(playerId, p -> new HashSet<>());
            if (starfighters.add(card.getPermanentCardId()) && starfighters.size() >= 3)
                give(playerId, MAN_YOUR_SHIPS);
        }
    }

    private void onBattleEnded(SwccgGame game, BattleState state) {
        if (state == null || state.isCanceled())
            return;
        String dark = game.getDarkPlayer();
        String light = game.getLightPlayer();
        String winner = state.isWinner(dark) ? dark : (state.isWinner(light) ? light : null);
        if (winner == null)
            return;
        String loser = winner.equals(dark) ? light : dark;
        PhysicalCard location = state.getBattleLocation();
        boolean atSystem = location != null && Filters.system.accepts(game, location);
        boolean inSpace = atSystem || (location != null && Filters.sector.accepts(game, location));
        List<PhysicalCard> ships = starships(game, participating(state, winner));
        if (ships.isEmpty())
            return;

        // Standing By: 2 or more starfighters, each piloted by its matching pilot (a permanent pilot is not a matching pilot).
        int matched = 0;
        for (PhysicalCard ship : ships) {
            if (Filters.starfighter.accepts(game, ship) && hasMatchingPilotPiloting(game, ship))
                matched++;
        }
        if (matched >= 2)
            give(winner, STANDING_BY);

        // Two Of Them, Coming Right At Us: exactly one starship against 2 or more.
        if (ships.size() == 1 && starships(game, participating(state, loser)).size() >= 2)
            give(winner, TWO_OF_THEM);

        if (winner.equals(light)) {
            for (PhysicalCard ship : ships) {
                if (Filters.Red_5.accepts(game, ship) && lukePilotsWithR2(game, ship)) {
                    give(winner, RED_FIVE_STANDING_BY);
                    break;
                }
            }
            if (atSystem && all(game, ships, Filters.N1_starfighter))
                give(winner, BRAVO_SQUADRON);
            if (inSpace)
                lightFleetRows(game, winner, ships);
        }
        else {
            if (inSpace && count(game, ships, BOUNTY_HUNTER_STARSHIP) >= 2)
                give(winner, SUBSTANTIAL_REWARD);
            if (atSystem) {
                for (PhysicalCard ship : ships) {
                    if (EMPERORS_PERSONAL_SHUTTLE.equals(ship.getTitle()) && Filters.hasAboard(ship, Filters.Emperor).accepts(game, ship))
                        give(winner, EMPERORS_ARRIVAL);
                    if (VADERS_PERSONAL_SHUTTLE.accepts(game, ship) && Filters.hasAboard(ship, Filters.Vader).accepts(game, ship))
                        give(winner, LORD_VADERS_SHUTTLE);
                }
            }
        }
    }

    /** Light wins at a system or sector: the snub fighter class rows. */
    private void lightFleetRows(SwccgGame game, String winner, List<PhysicalCard> ships) {
        int classes = 0;
        for (Filter snubClass : SNUB_CLASSES) {
            if (count(game, ships, snubClass) > 0)
                classes++;
        }
        if (classes >= 3)
            give(winner, ALL_FIGHTERS_FOLLOW_ME);
        if (all(game, ships, Filters.A_wing))
            give(winner, GREEN_SQUADRON);
        if (all(game, ships, Filters.Y_wing))
            give(winner, GOLD_SQUADRON);
        if (all(game, ships, Filters.B_wing))
            give(winner, BLUE_SQUADRON);
        if (all(game, ships, Filters.Z_95))
            give(winner, HEADHUNTERS);
        if (count(game, ships, Filters.or(Filters.X_wing, Filters.B_wing)) >= 2 && sFoilsLockedThisTurn(game, winner))
            give(winner, LOCK_S_FOILS);
    }

    /** S-foils keeps its 'locked' data from the control phase it is used until the start of its owner's next turn. */
    private static boolean sFoilsLockedThisTurn(SwccgGame game, String player) {
        if (!player.equals(game.getGameState().getCurrentPlayerId()))
            return false;
        for (PhysicalCard card : game.getGameState().getCardsInPlay()) {
            if (player.equals(card.getOwner()) && card.getWhileInPlayData() != null && Filters.S_foils.accepts(game, card))
                return true;
        }
        return false;
    }

    private static boolean hasMatchingPilotPiloting(SwccgGame game, PhysicalCard ship) {
        for (PhysicalCard pilot : game.getGameState().getPilotCardsAboard(game.getModifiersQuerying(), ship, false)) {
            if (game.getModifiersQuerying().isMatchingPair(game.getGameState(), pilot, ship))
                return true;
        }
        return false;
    }

    private static boolean lukePilotsWithR2(SwccgGame game, PhysicalCard red5) {
        boolean luke = false;
        for (PhysicalCard pilot : game.getGameState().getPilotCardsAboard(game.getModifiersQuerying(), red5, false)) {
            if (Filters.Luke.accepts(game, pilot))
                luke = true;
        }
        return luke && Filters.hasAboard(red5, Filters.R2D2).accepts(game, red5);
    }

    private void onFired(SwccgGame game, FiredWeaponResult fired) {
        PhysicalCard bwing = fired.getCardFiringWeapon();
        if (bwing == null || game.getGameState().getBattleState() == null || !game.getLightPlayer().equals(bwing.getOwner())
                || !Filters.B_wing.accepts(game, bwing))
            return;
        Object weapon = fired.getWeaponCardFired() != null ? fired.getWeaponCardFired() : fired.getPermanentWeaponFired();
        if (weapon == null)
            return;
        Set<Object> weapons = _bwingWeapons.computeIfAbsent(bwing, b -> Collections.newSetFromMap(new IdentityHashMap<>()));
        weapons.add(weapon);
        if (weapons.size() >= 2)
            give(bwing.getOwner(), B_WING_BARRAGE);
    }

    private void onHit(SwccgGame game, HitResult hit) {
        PhysicalCard cannon = hit.getHitByCard();
        PhysicalCard target = hit.getCardHit();
        if (cannon == null || target == null || !"A-wing Cannon".equals(cannon.getTitle()) || !game.getLightPlayer().equals(cannon.getOwner()))
            return;
        if (Filters.starfighter.accepts(game, target) || Filters.squadron.accepts(game, target))
            give(cannon.getOwner(), GREEN_LEADERS_SHOT);
    }

    private void onPlayed(SwccgGame game, PlayCardResult played) {
        PhysicalCard card = played.getPlayedCard();
        if (card == null || !played.isDeployed())
            return;
        String player = played.getPerformingPlayerId() != null ? played.getPerformingPlayerId() : card.getOwner();
        if (!game.getLightPlayer().equals(player))
            return;
        if (Filters.Tydirium.accepts(game, card))
            give(player, IT_CHECKS_OUT);
        PhysicalCard on = played.getAttachedTo();
        if (on != null && Filters.Special_Modifications.accepts(game, card) && player.equals(on.getOwner()) && Filters.Falcon.accepts(game, on))
            give(player, SHES_GOT_IT);
    }

    private void onRetrieved(SwccgGame game, RetrieveForceResult retrieved) {
        PhysicalCard source = retrieved.getSourceCard();
        PhysicalCard card = retrieved.getMostRecentCardRetrieved();
        if (source == null || card == null || !AchievementTitles.hasTitle(source, "Koensayr Manufacturing") || !game.getLightPlayer().equals(source.getOwner()))
            return;
        if (Filters.Y_wing.accepts(game, card))
            give(source.getOwner(), KOENSAYR_LINE);
    }

    private void onExcluded(SwccgGame game, ExcludedFromBattleResult excluded) {
        for (PhysicalCard card : excluded.getCardsExcluded()) {
            PhysicalCard by = excluded.getExcludedByCard(card);
            if (by == null || !"Antilles Maneuver".equals(by.getTitle()) || !game.getLightPlayer().equals(by.getOwner())
                    || by.getOwner().equals(card.getOwner()))
                continue;
            if (Filters.starfighter.accepts(game, card) || Filters.combat_vehicle.accepts(game, card))
                give(by.getOwner(), WINGMEN);
        }
    }

    private static Collection<PhysicalCard> participating(BattleState state, String player) {
        Collection<PhysicalCard> cards = state.getCardsParticipatingWhenResultDetermined(player);
        if (cards == null || cards.isEmpty())
            cards = state.getCardsParticipating(player);
        return cards;
    }

    private static List<PhysicalCard> starships(SwccgGame game, Collection<PhysicalCard> cards) {
        List<PhysicalCard> ships = new ArrayList<>();
        if (cards == null)
            return ships;
        for (PhysicalCard card : cards) {
            if (card != null && Filters.starship.accepts(game, card))
                ships.add(card);
        }
        return ships;
    }

    private static boolean all(SwccgGame game, List<PhysicalCard> ships, Filter filter) {
        return count(game, ships, filter) == ships.size();
    }

    private static int count(SwccgGame game, List<PhysicalCard> ships, Filter filter) {
        int count = 0;
        for (PhysicalCard ship : ships) {
            if (filter.accepts(game, ship))
                count++;
        }
        return count;
    }

    private static int amount(String factId) {
        try {
            return Integer.parseInt(factId.substring(factId.indexOf('|') + 1));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private void give(String player, String id) {
        if (player != null && _given.add(player + "\0" + id))
            _earn.earn(player, id, null);
    }
}
