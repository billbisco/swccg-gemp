package com.gempukku.swccgo.achievements.modules;

import com.gempukku.swccgo.achievements.BattleAchievementWatcher;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.timing.AchievementListener;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.results.FrozenResult;
import com.gempukku.swccgo.logic.timing.results.MovedResult;
import com.gempukku.swccgo.logic.timing.results.PlayCardResult;

import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/**
 * Batch b07 (characters-and-factions): professions. swccg-guild/work#1684.
 * <p>
 * The board rows (3 bounty hunters on table, 3 smugglers at one site, ...) are checked only when one of a player's
 * profession characters is deployed or finishes a move, and only for that card's owner. Prepare The Chamber reacts to
 * the engine's {@link FrozenResult}. Every row is earned at most once per player per game. Rows whose catalog side is
 * Dark Side are given only to the Dark Side player.
 */
public final class Batch07Module implements AchievementListener {
    static final String SUBSTANTIAL_REWARD = "a-substantial-reward";
    static final String SCOUNDRELS = "scoundrels";
    static final String TABLE_STAKES = "table-stakes";
    static final String CON_ARTISTS = "con-artists";
    static final String DOUBLE_AGENTS = "double-agents";
    static final String INTELLIGENCE_NETWORK = "intelligence-network";
    static final String SHADY_PAST = "shady-past";
    static final String TAXATION = "taxation";
    static final String HIRED_GUNS = "hired-guns";
    static final String CONTRACT_KILLERS = "contract-killers";
    static final String TIBANNA_GAS = "tibanna-gas";
    static final String PREPARE_THE_CHAMBER = "prepare-the-chamber";
    static final String CHEAP_MANUAL_LABOR = "cheap-manual-labor";
    static final String AGENTS_IN_THE_FIELD = "agents-in-the-field";

    private static final Set<String> BOARD_ROWS = Set.of(SUBSTANTIAL_REWARD, SCOUNDRELS, TABLE_STAKES, CON_ARTISTS,
            DOUBLE_AGENTS, INTELLIGENCE_NETWORK, SHADY_PAST, TAXATION, HIRED_GUNS, CONTRACT_KILLERS, TIBANNA_GAS,
            CHEAP_MANUAL_LABOR, AGENTS_IN_THE_FIELD);
    private static final Set<String> DARK_ONLY = Set.of(SUBSTANTIAL_REWARD, SHADY_PAST, TAXATION, HIRED_GUNS,
            CONTRACT_KILLERS, PREPARE_THE_CHAMBER, CHEAP_MANUAL_LABOR);
    private static final String LABRIA = "Labria";
    private static final String OPERATIVE_SUFFIX = " Operative";

    private static final Filter MERCENARY = Filters.and(Keyword.MERCENARY);
    /** Characters whose arrival or move can change a board row. */
    private static final Filter PROFESSION = Filters.or(Filters.bounty_hunter, Filters.smuggler, Filters.gambler,
            Filters.thief, Filters.spy, Filters.information_broker, Filters.tax_collector, MERCENARY,
            Filters.assassin, Filters.gas_miner, Filters.Ugnaught, Filters.operative);
    /** Shady Past counts these at Tatooine sites, besides Labria. */
    private static final Filter SHADY = Filters.or(Filters.thief, Filters.gambler, Filters.information_broker);

    private final BattleAchievementWatcher.Earn _earn;
    /** playerId + "#" + achievement id, for every row already given this game. */
    private final Set<String> _given = new HashSet<String>();

    public Batch07Module(BattleAchievementWatcher.Earn earn) {
        _earn = earn;
    }

    @Override
    public void onEffectResult(SwccgGame game, EffectResult result) {
        if (result instanceof PlayCardResult played) {
            if (played.isDeployed() && boardCard(game, played.getPlayedCard()))
                checkBoard(game, played.getPlayedCard().getOwner());
        }
        else if (result instanceof MovedResult moved) {
            if (moved.isMoveComplete() && moved.getMovedCards() != null) {
                Set<String> owners = new LinkedHashSet<String>();
                for (PhysicalCard card : moved.getMovedCards()) {
                    if (boardCard(game, card))
                        owners.add(card.getOwner());
                }
                for (String owner : owners)
                    checkBoard(game, owner);
            }
        }
        else if (result instanceof FrozenResult frozen)
            onFrozen(game, frozen);
    }

    private void onFrozen(SwccgGame game, FrozenResult frozen) {
        String player = frozen.getPerformingPlayerId();
        PhysicalCard captive = frozen.getCaptive();
        if (player == null || captive == null || game.getGameState() == null || game.getModifiersQuerying() == null)
            return;
        int ugnaughts = 0;
        for (PhysicalCard card : Filters.filterActive(game, null, Filters.and(Filters.your(player), Filters.character, Filters.Ugnaught))) {
            PhysicalCard site = siteOf(game, card);
            if (site != null && Filters.Carbonite_Chamber.accepts(game, site))
                ugnaughts++;
        }
        if (ugnaughts >= 2)
            give(game, player, PREPARE_THE_CHAMBER, captive.getTitle());
    }

    /** Board rows for one player, after one of their profession characters deployed or moved. */
    private void checkBoard(SwccgGame game, String player) {
        if (player == null || game.getGameState() == null || game.getModifiersQuerying() == null || allGiven(game, player))
            return;
        int bountyHunters = 0, gamblers = 0, thieves = 0, spies = 0, brokers = 0, taxCollectors = 0, mercenaries = 0,
                assassins = 0, ugnaughts = 0, gasMinersOnCloudCity = 0, operativesHome = 0, shadyOnTatooine = 0;
        boolean labriaOnTatooine = false;
        Map<PhysicalCard, Integer> smugglersAt = new HashMap<PhysicalCard, Integer>();
        for (PhysicalCard card : Filters.filterActive(game, null, Filters.and(Filters.your(player), Filters.character, PROFESSION))) {
            if (Filters.bounty_hunter.accepts(game, card))
                bountyHunters++;
            if (Filters.gambler.accepts(game, card))
                gamblers++;
            if (Filters.thief.accepts(game, card))
                thieves++;
            if (Filters.spy.accepts(game, card))
                spies++;
            if (Filters.information_broker.accepts(game, card))
                brokers++;
            if (Filters.tax_collector.accepts(game, card))
                taxCollectors++;
            if (MERCENARY.accepts(game, card))
                mercenaries++;
            if (Filters.assassin.accepts(game, card))
                assassins++;
            if (Filters.Ugnaught.accepts(game, card))
                ugnaughts++;
            PhysicalCard site = siteOf(game, card);
            if (site == null)
                continue;
            if (Filters.smuggler.accepts(game, card))
                smugglersAt.merge(site, 1, Integer::sum);
            if (Filters.gas_miner.accepts(game, card) && Filters.Cloud_City_location.accepts(game, site))
                gasMinersOnCloudCity++;
            if (Filters.operative.accepts(game, card) && atNamedPlanet(game, card, site))
                operativesHome++;
            if (Filters.Tatooine_site.accepts(game, site)) {
                if (LABRIA.equals(card.getTitle()))
                    labriaOnTatooine = true;
                else if (SHADY.accepts(game, card))
                    shadyOnTatooine++;
            }
        }
        if (bountyHunters >= 3)
            give(game, player, SUBSTANTIAL_REWARD, null);
        for (Map.Entry<PhysicalCard, Integer> entry : smugglersAt.entrySet()) {
            if (entry.getValue() >= 3)
                give(game, player, SCOUNDRELS, entry.getKey().getTitle());
        }
        if (gamblers >= 3)
            give(game, player, TABLE_STAKES, null);
        if (thieves >= 3)
            give(game, player, CON_ARTISTS, null);
        if (spies >= 3)
            give(game, player, DOUBLE_AGENTS, null);
        if (brokers >= 3)
            give(game, player, INTELLIGENCE_NETWORK, null);
        if (labriaOnTatooine && shadyOnTatooine >= 3)
            give(game, player, SHADY_PAST, null);
        if (taxCollectors >= 2)
            give(game, player, TAXATION, null);
        if (mercenaries >= 3)
            give(game, player, HIRED_GUNS, null);
        if (assassins >= 3)
            give(game, player, CONTRACT_KILLERS, null);
        if (gasMinersOnCloudCity >= 3)
            give(game, player, TIBANNA_GAS, null);
        if (ugnaughts >= 3)
            give(game, player, CHEAP_MANUAL_LABOR, null);
        if (operativesHome >= 3)
            give(game, player, AGENTS_IN_THE_FIELD, null);
    }

    /** An operative at a site of the planet its title names: "Kashyyyk Operative" at a Kashyyyk site. */
    private static boolean atNamedPlanet(SwccgGame game, PhysicalCard operative, PhysicalCard site) {
        String title = operative.getTitle();
        if (title == null || !title.endsWith(OPERATIVE_SUFFIX))
            return false;
        String planet = title.substring(0, title.length() - OPERATIVE_SUFFIX.length());
        return planet.equals(site.getPartOfSystem());
    }

    private static boolean boardCard(SwccgGame game, PhysicalCard card) {
        return card != null && card.getOwner() != null && Filters.character.accepts(game, card) && PROFESSION.accepts(game, card);
    }

    private static PhysicalCard siteOf(SwccgGame game, PhysicalCard card) {
        PhysicalCard location = game.getModifiersQuerying().getLocationThatCardIsAt(game.getGameState(), card);
        return location != null && Filters.site.accepts(game, location) ? location : null;
    }

    private boolean allGiven(SwccgGame game, String player) {
        boolean dark = player.equals(game.getDarkPlayer());
        for (String id : BOARD_ROWS) {
            if ((dark || !DARK_ONLY.contains(id)) && !_given.contains(player + "#" + id))
                return false;
        }
        return true;
    }

    private void give(SwccgGame game, String player, String achievementId, String detail) {
        if (player == null || (DARK_ONLY.contains(achievementId) && !player.equals(game.getDarkPlayer())))
            return;
        if (_given.add(player + "#" + achievementId))
            _earn.earn(player, achievementId, detail);
    }
}
