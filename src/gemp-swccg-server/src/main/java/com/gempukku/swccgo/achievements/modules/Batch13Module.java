package com.gempukku.swccgo.achievements.modules;

import com.gempukku.swccgo.achievements.BattleAchievementWatcher;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.logic.modifiers.ModifierType;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.BattleState;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.timing.AchievementListener;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.results.BattleDestinyDrawsCompleteForPlayerResult;
import com.gempukku.swccgo.logic.timing.results.BattleEndedResult;
import com.gempukku.swccgo.logic.timing.results.BattleInitiatedResult;
import com.gempukku.swccgo.logic.timing.results.EmbarkedResult;
import com.gempukku.swccgo.logic.timing.results.FiredWeaponResult;
import com.gempukku.swccgo.logic.timing.results.HitResult;
import com.gempukku.swccgo.logic.timing.results.LostCardFromTableResult;
import com.gempukku.swccgo.logic.timing.results.PlayCardResult;
import com.gempukku.swccgo.logic.timing.results.SquadronReplacementResult;

import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Batch 13 (swccg-guild/work#1690): TIEs and the Imperial starfighter corps.
 * Each row is earned at most once per player per game.
 */
public final class Batch13Module implements AchievementListener {
    public static final String ESCORT_FORMATION = "escort-formation";
    public static final String SABER_SQUADRON = "saber-squadron";
    public static final String ONYX_SQUADRON = "onyx-squadron";
    public static final String SCIMITAR_SQUADRON = "scimitar-squadron";
    public static final String LONG_RANGE_SCOUT = "long-range-scout";
    public static final String ONYX_LEADER = "onyx-leader";
    public static final String THE_181ST = "the-181st";
    public static final String STAY_IN_ATTACK_FORMATION = "stay-in-attack-formation";
    public static final String INTERCEPTOR_STRIKE = "interceptor-strike";
    public static final String BOMBER_DESTINY = "bomber-destiny";
    public static final String OFF_THE_ASSEMBLY_LINE = "off-the-assembly-line";
    public static final String OBSIDIAN_SQUADRON = "obsidian-squadron";
    public static final String SCYTHE_SQUADRON = "scythe-squadron";
    public static final String ACE_PILOT = "ace-pilot";

    /** Fact reported by Planetary Subjugation (Card7_235): "planetary-subjugation|n", n added to a TIE Bomber's destiny. */
    public static final String FACT_PLANETARY_SUBJUGATION = "planetary-subjugation|";

    /** The TIE models (squadrons count by the models they carry). */
    private static final Set<ModelType> TIE_MODELS = EnumSet.of(ModelType.TIE_AD, ModelType.TIE_ADVANCED_X1,
            ModelType.TIE_DEFENDER, ModelType.TIE_INTERCEPTOR, ModelType.TIE_LN, ModelType.TIE_RC, ModelType.TIE_SA,
            ModelType.TIE_SF, ModelType.TIE_SR, ModelType.TIE_VN);
    private static final Set<String> SABERS = Set.of("Saber 1", "Saber 2", "Saber 3", "Saber 4");
    private static final Set<String> SCYTHES = Set.of("Scythe 1", "Scythe 3");
    private static final Set<String> ACE_CARDS = Set.of("Legendary Starfighter", "Pride Of The Empire");
    private static final Filter OBSIDIAN_TIE = Filters.and(Filters.starship, Keyword.OBSIDIAN_SQUADRON);
    private static final Filter TIE_SQUADRON = Filters.and(Filters.squadron, Filters.TIE);
    private static final Filter SIENAR_FLEET_SYSTEMS = Filters.title(Title.Sienar_Fleet_Systems);

    private final BattleAchievementWatcher.Earn _earn;
    /** player + "\0" + achievement id: rows already earned this game. */
    private final Set<String> _given = new HashSet<>();
    /** TIE Interceptor firing during the current battle -> weapon (card or permanent weapon) -> times fired. */
    private final Map<PhysicalCard, Map<Object, Integer>> _interceptorFires = new IdentityHashMap<>();
    /** Starships hit during a move phase by a weapon Scythe 1 or Scythe 3 fired: permanent card id -> firing player. */
    private final Map<Integer, String> _scytheHits = new HashMap<>();

    public Batch13Module(BattleAchievementWatcher.Earn earn) {
        _earn = earn;
    }

    @Override
    public void onEffectResult(SwccgGame game, EffectResult result) {
        if (result instanceof BattleEndedResult ended) {
            _interceptorFires.clear();
            onBattleEnded(game, ended.getBattleState());
        }
        else if (result instanceof BattleInitiatedResult)
            _interceptorFires.clear();
        else if (result instanceof FiredWeaponResult fired)
            onFired(game, fired);
        else if (result instanceof HitResult hit)
            onHit(game, hit);
        else if (result instanceof LostCardFromTableResult lost)
            onLost(game, lost);
        else if (result instanceof PlayCardResult played)
            onPlayed(game, played);
        else if (result instanceof EmbarkedResult embarked)
            onEmbarked(game, embarked);
        else if (result instanceof SquadronReplacementResult replaced)
            onSquadronArrived(game, replaced.getSquadron());
        else if (result instanceof BattleDestinyDrawsCompleteForPlayerResult complete)
            onBattleDestinyComplete(game, complete.getPerformingPlayerId());
    }

    @Override
    public void onCardFact(SwccgGame game, String playerId, String factId, PhysicalCard card) {
        if (playerId == null || factId == null || !factId.startsWith(FACT_PLANETARY_SUBJUGATION))
            return;
        if (amount(factId) >= 5 && playerId.equals(game.getDarkPlayer()))
            give(playerId, BOMBER_DESTINY);
    }

    private void onBattleEnded(SwccgGame game, BattleState state) {
        if (state == null || state.isCanceled())
            return;
        String dark = game.getDarkPlayer();

        // Onyx Leader: your Yorr and your Jendon in the same battle (won or not).
        Collection<PhysicalCard> darkCards = participating(state, dark);
        if (darkCards != null && hasAny(game, darkCards, Filters.Yorr) && hasAny(game, darkCards, Filters.Jendon))
            give(dark, ONYX_LEADER);

        if (!state.isWinner(dark))
            return;
        List<PhysicalCard> ships = starships(game, darkCards);
        if (ships.isEmpty())
            return;
        PhysicalCard location = state.getBattleLocation();
        boolean inSpace = location != null && (Filters.system.accepts(game, location) || Filters.sector.accepts(game, location));

        if (inSpace) {
            Set<ModelType> models = EnumSet.noneOf(ModelType.class);
            for (PhysicalCard ship : ships) {
                for (ModelType model : ship.getBlueprint().getModelTypes()) {
                    if (TIE_MODELS.contains(model))
                        models.add(model);
                }
            }
            if (models.size() >= 3)
                give(dark, ESCORT_FORMATION);
            if (all(game, ships, Filters.TIE_Defender))
                give(dark, ONYX_SQUADRON);
            if (all(game, ships, Filters.TIE_sa))
                give(dark, SCIMITAR_SQUADRON);
        }

        // Stay In Attack Formation: a Vader's Custom TIE (Death Star Assault Squadron carries the persona) piloted by Vader.
        for (PhysicalCard ship : ships) {
            if (Filters.Vaders_Custom_TIE.accepts(game, ship) && Filters.hasPiloting(ship, Filters.Vader).accepts(game, ship)) {
                give(dark, STAY_IN_ATTACK_FORMATION);
                break;
            }
        }
    }

    /** The 181st: once battle destiny is drawn, Fel's "adds 1 for each piloted TIE Interceptor" adds 3 or more. */
    private void onBattleDestinyComplete(SwccgGame game, String player) {
        GameState gameState = game.getGameState();
        BattleState state = gameState.getBattleState();
        if (player == null || state == null || !player.equals(game.getDarkPlayer()) || state.getNumUncanceledBattleDestinyDrawn(player) <= 0)
            return;
        PhysicalCard location = state.getBattleLocation();
        if (location == null)
            return;
        float added = 0;
        for (Modifier modifier : game.getModifiersQuerying().getModifiersAffectingCard(gameState, ModifierType.TOTAL_BATTLE_DESTINY_AT_LOCATION, location)) {
            PhysicalCard source = modifier.getSource(gameState);
            if (source != null && player.equals(source.getOwner()) && modifier.isForPlayer(player) && Filters.Fel.accepts(game, source))
                added += modifier.getValue(gameState, game.getModifiersQuerying(), location);
        }
        if (added >= 3)
            give(player, THE_181ST);
    }

    private void onFired(SwccgGame game, FiredWeaponResult fired) {
        PhysicalCard interceptor = fired.getCardFiringWeapon();
        if (interceptor == null || game.getGameState().getBattleState() == null || !game.getDarkPlayer().equals(interceptor.getOwner())
                || !Filters.TIE_Interceptor.accepts(game, interceptor))
            return;
        Object weapon = fired.getWeaponCardFired() != null ? fired.getWeaponCardFired() : fired.getPermanentWeaponFired();
        if (weapon == null)
            return;
        Map<Object, Integer> fires = _interceptorFires.computeIfAbsent(interceptor, i -> new IdentityHashMap<>());
        if (fires.merge(weapon, 1, Integer::sum) >= 2)
            give(interceptor.getOwner(), INTERCEPTOR_STRIKE);
    }

    private void onHit(SwccgGame game, HitResult hit) {
        PhysicalCard firing = hit.getCardFiringWeapon();
        PhysicalCard target = hit.getCardHit();
        if (firing == null || target == null || !SCYTHES.contains(firing.getTitle()))
            return;
        String player = firing.getOwner();
        GameState gameState = game.getGameState();
        if (player == null || player.equals(target.getOwner()) || gameState.getCurrentPhase() != Phase.MOVE
                || !player.equals(gameState.getCurrentPlayerId()) || !Filters.starship.accepts(game, target))
            return;
        _scytheHits.put(target.getPermanentCardId(), player);
    }

    private void onLost(SwccgGame game, LostCardFromTableResult lost) {
        if (_scytheHits.isEmpty())
            return;
        PhysicalCard card = lost.getCard();
        if (card == null)
            return;
        String player = _scytheHits.remove(card.getPermanentCardId());
        GameState gameState = game.getGameState();
        if (player != null && gameState.getCurrentPhase() == Phase.MOVE && player.equals(gameState.getCurrentPlayerId()))
            give(player, SCYTHE_SQUADRON);
        if (gameState.getCurrentPhase() != Phase.MOVE)
            _scytheHits.clear();
    }

    private void onPlayed(SwccgGame game, PlayCardResult played) {
        PhysicalCard card = played.getPlayedCard();
        if (card == null || !played.isDeployed())
            return;
        String player = played.getPerformingPlayerId() != null ? played.getPerformingPlayerId() : card.getOwner();
        PhysicalCard on = played.getAttachedTo();

        // Ace Pilot (Generic): Legendary Starfighter or Pride Of The Empire deployed on your starfighter.
        if (on != null && ACE_CARDS.contains(card.getTitle()) && player.equals(on.getOwner()) && Filters.starfighter.accepts(game, on))
            give(player, ACE_PILOT);

        if (!game.getDarkPlayer().equals(player))
            return;
        if (SABERS.contains(card.getTitle()) || (on != null && SABERS.contains(on.getTitle())))
            checkSabers(game, player);
        if (Filters.TIE_sr.accepts(game, card) && countOnTable(game, player, Filters.TIE_sr) >= 3)
            give(player, LONG_RANGE_SCOUT);
        if (OBSIDIAN_TIE.accepts(game, card) && countOnTable(game, player, OBSIDIAN_TIE) >= 3)
            give(player, OBSIDIAN_SQUADRON);
        onSquadronArrived(game, card);
    }

    private void onEmbarked(SwccgGame game, EmbarkedResult embarked) {
        PhysicalCard to = embarked.getMovedTo();
        if (to != null && SABERS.contains(to.getTitle()) && game.getDarkPlayer().equals(to.getOwner()))
            checkSabers(game, to.getOwner());
    }

    /** Saber Squadron: your Saber 1-4 all on table, each piloted. */
    private void checkSabers(SwccgGame game, String player) {
        Set<String> piloted = new HashSet<>();
        for (PhysicalCard card : game.getGameState().getCardsInPlay()) {
            if (player.equals(card.getOwner()) && SABERS.contains(card.getTitle()) && Filters.piloted.accepts(game, card))
                piloted.add(card.getTitle());
        }
        if (piloted.size() == SABERS.size())
            give(player, SABER_SQUADRON);
    }

    /**
     * Off The Assembly Line (Bill, 18 Dec 2026): your TIE squadron arrives, deployed any way (normal deploy, Atmospheric
     * Assault, "may deploy without replacement" cards) or by replacing TIEs (SquadronReplacementResult), while your
     * Sienar Fleet Systems is on table. The table is looked at only when a TIE squadron arrives.
     */
    private void onSquadronArrived(SwccgGame game, PhysicalCard squadron) {
        String owner = squadron == null ? null : squadron.getOwner();
        if (owner == null || !owner.equals(game.getDarkPlayer()) || _given.contains(owner + "\0" + OFF_THE_ASSEMBLY_LINE)
                || !TIE_SQUADRON.accepts(game, squadron))
            return;
        if (countOnTable(game, owner, SIENAR_FLEET_SYSTEMS) > 0)
            give(owner, OFF_THE_ASSEMBLY_LINE);
    }

    private static int countOnTable(SwccgGame game, String player, Filter filter) {
        int count = 0;
        for (PhysicalCard card : game.getGameState().getCardsInPlay()) {
            if (player.equals(card.getOwner()) && card.getZone() != null && card.getZone().isInPlay() && filter.accepts(game, card))
                count++;
        }
        return count;
    }

    private static Collection<PhysicalCard> participating(BattleState state, String player) {
        Collection<PhysicalCard> cards = state.getCardsParticipatingWhenResultDetermined(player);
        if (cards == null || cards.isEmpty())
            cards = state.getCardsParticipating(player);
        return cards;
    }

    private static boolean hasAny(SwccgGame game, Collection<PhysicalCard> cards, Filter filter) {
        for (PhysicalCard card : cards) {
            if (card != null && filter.accepts(game, card))
                return true;
        }
        return false;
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
        for (PhysicalCard ship : ships) {
            if (!filter.accepts(game, ship))
                return false;
        }
        return true;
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
