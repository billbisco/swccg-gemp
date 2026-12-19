package com.gempukku.swccgo.achievements.modules;

import com.gempukku.swccgo.achievements.BattleAchievementWatcher;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.BattleState;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.ModifierType;
import com.gempukku.swccgo.logic.timing.AchievementListener;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.results.BattleEndedResult;
import com.gempukku.swccgo.logic.timing.results.BattleInitiatedResult;
import com.gempukku.swccgo.logic.timing.results.BattleResultDeterminedResult;
import com.gempukku.swccgo.logic.timing.results.CaptureCharacterResult;
import com.gempukku.swccgo.logic.timing.results.LostForceResult;
import com.gempukku.swccgo.logic.timing.results.MovedResult;
import com.gempukku.swccgo.logic.timing.results.PlayCardResult;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Batch 29 (swccg-guild/work#1718): pass 3 starship and vehicle classes (factions file, sections F and G) and the
 * Reflections combo-card and starting-credit rows (locations file, sections B2 and B3).
 * Each row is earned at most once per player per game.
 */
public final class Batch29Module implements AchievementListener {
    public static final String BLACK_SQUADRON = "black-squadron";
    public static final String FORWARD_SCOUTS = "forward-scouts";
    public static final String PLANETARY_ASSAULT = "planetary-assault";
    public static final String ESCORT_FRIGATE = "escort-frigate";
    public static final String ON_A_DIPLOMATIC_MISSION = "on-a-diplomatic-mission";
    public static final String DARK_FORCE = "dark-force";
    public static final String PUT_CAPTAIN_SOLO_IN_THE_CARGO_HOLD = "put-captain-solo-in-the-cargo-hold";
    public static final String RESTRICTED_JAMMING_TECHNOLOGY = "restricted-jamming-technology";
    public static final String UNDERWORLD_CHANNELS = "underworld-channels";
    public static final String ACROSS_THE_DUNE_SEA = "across-the-dune-sea";
    public static final String TWO_HALVES = "two-halves";
    public static final String BETTER_TOGETHER = "better-together";
    public static final String FAST_ON_THE_DRAW = "fast-on-the-draw";
    public static final String NO_TIME_TO_DISCUSS = "no-time-to-discuss-this-as-a-committee";
    public static final String THERES_NOTHING_FOR_ME_HERE_NOW = "theres-nothing-for-me-here-now";
    public static final String DONT_GET_TECHNICAL_WITH_ME = "dont-get-technical-with-me";
    public static final String PAID_IN_FULL = "paid-in-full";
    public static final String MONEY_WELL_SPENT = "money-well-spent";
    public static final String BIG_SPENDER = "big-spender";

    /** Card fact (Quick Draw, Crack Shot &amp; Quick Draw, Quick Reflexes, Quick Reflexes &amp; All Wrapped Up): card = the blaster deployed or the Hidden Weapons taken. */
    public static final String FACT_FAST_ON_THE_DRAW = "fast-on-the-draw";
    /** Card fact (Artoo, I Have A Bad Feeling About This): its "opponent draws no battle destiny" part resolved; card = the Interrupt. */
    public static final String FACT_ARTOO_NO_BATTLE_DESTINY = "artoo-no-battle-destiny";
    /** Card fact (AddBattleDestinyEffect): card = the card whose action added battle destiny. */
    public static final String FACT_BATTLE_DESTINY_ADDED = "battle-destiny-added";
    /** Card fact (SatisfyAllBattleDamageEffect): "battle-damage-canceled|N", N = damage remaining; card = the action's source. */
    public static final String FACT_BATTLE_DAMAGE_CANCELED = "battle-damage-canceled|";
    /** Card fact (starting-credit purchase): "bought-with-credits|N", N = the card's credits; card = the card bought. */
    public static final String FACT_BOUGHT_WITH_CREDITS = "bought-with-credits|";
    /** Fact (starting-credit purchase): "credits-spent|S|B", S = credits spent, B = the budget. */
    public static final String FACT_CREDITS_SPENT = "credits-spent|";

    private static final String DEATH_STAR_ASSAULT_SQUADRON = "Death Star Assault Squadron";
    private static final String TIE_VANGUARD = "TIE Vanguard";
    private static final String GIFT_OF_THE_MENTOR_COMBO = "Gift Of The Mentor & Skywalkers";
    private static final String DARK_COLLABORATION_COMBO = "Dark Collaboration & Charming To The Last";
    private static final String WERE_LEAVING = "We're Leaving";
    private static final String OWEN_LARS = "Owen Lars";
    private static final String BERU_LARS = "Beru Lars";
    private static final Filter BLACK_SQUADRON_TIE = Filters.Black_Squadron_tie;

    private final BattleAchievementWatcher.Earn _earn;
    /** player + "\0" + achievement id: rows already earned this game. */
    private final Set<String> _given = new HashSet<>();
    /** Two Halves: the different combo-card titles each player played or deployed this game. */
    private final Map<String, Set<String>> _combos = new HashMap<>();
    /** Money Well Spent: cards each player bought with starting credits and has not yet played or deployed. */
    private final Map<String, Set<PhysicalCard>> _boughtUnplayed = new HashMap<>();
    /** Money Well Spent: how many cards each player bought. */
    private final Map<String, Integer> _boughtCount = new HashMap<>();

    public Batch29Module(BattleAchievementWatcher.Earn earn) {
        _earn = earn;
    }

    @Override
    public void onEffectResult(SwccgGame game, EffectResult result) {
        if (result instanceof PlayCardResult played)
            onPlayed(game, played);
        else if (result instanceof BattleEndedResult ended)
            onBattleEnded(game, ended.getBattleState());
        else if (result instanceof BattleInitiatedResult || result instanceof BattleResultDeterminedResult)
            checkLukeBonus(game);
        else if (result instanceof LostForceResult lost)
            onLostForce(lost);
        else if (result instanceof CaptureCharacterResult captured)
            onCaptured(game, captured);
        else if (result instanceof MovedResult moved)
            onMoved(game, moved);
    }

    @Override
    public void onFact(SwccgGame game, String playerId, String factId) {
        if (playerId == null || factId == null || !factId.startsWith(FACT_CREDITS_SPENT))
            return;
        String[] parts = factId.split("\\|");
        if (parts.length != 3 || !parts[1].matches("\\d+") || !parts[2].matches("\\d+"))
            return;
        int spent = Integer.parseInt(parts[1]);
        int budget = Integer.parseInt(parts[2]);
        // Paid In Full: every starting credit spent on the opening hand.
        if (budget > 0 && spent == budget)
            give(playerId, PAID_IN_FULL);
    }

    @Override
    public void onCardFact(SwccgGame game, String playerId, String factId, PhysicalCard card) {
        if (playerId == null || factId == null || card == null)
            return;
        if (FACT_FAST_ON_THE_DRAW.equals(factId))
            give(playerId, FAST_ON_THE_DRAW);
        else if (FACT_ARTOO_NO_BATTLE_DESTINY.equals(factId))
            give(playerId, DONT_GET_TECHNICAL_WITH_ME);
        else if (FACT_BATTLE_DESTINY_ADDED.equals(factId))
            onBattleDestinyAdded(game, playerId, card);
        else if (factId.startsWith(FACT_BATTLE_DAMAGE_CANCELED)) {
            // No Time To Discuss This As A Committee: your We're Leaving (or its combo) cancels the remaining damage.
            if (playerId.equals(card.getOwner()) && card.getTitles().contains(WERE_LEAVING) && amount(factId) > 0)
                give(playerId, NO_TIME_TO_DISCUSS);
        }
        else if (factId.startsWith(FACT_BOUGHT_WITH_CREDITS))
            onBought(playerId, card, amount(factId));
    }

    // ---- Deploys and plays -------------------------------------------------------------------------------------

    private void onPlayed(SwccgGame game, PlayCardResult played) {
        PhysicalCard card = played.getPlayedCard();
        if (card == null || card.getBlueprint() == null)
            return;
        String player = played.getPerformingPlayerId() != null ? played.getPerformingPlayerId() : card.getOwner();
        if (player == null)
            return;
        onTwoHalves(player, card);
        onMoneySpent(player, card);
        if (!played.isDeployed())
            return;
        if (played.isAsReact()) {
            onForwardScouts(game, player, card, played.getToLocation());
            if (Filters.Slave_I.accepts(game, card) && player.equals(card.getOwner()))
                give(player, RESTRICTED_JAMMING_TECHNOLOGY);
        }
        if (Filters.starship.accepts(game, card)) {
            checkStarshipClasses(game, card);
            checkBlackSquadron(game, card);
            checkSlaveI(game, card);
        }
        else if (card.getAttachedTo() != null) {
            checkBlackSquadron(game, card.getAttachedTo());
            checkEscortAboard(game, card);
        }
    }

    /** Two Halves: 3 different combo cards (a title joining two cards with "&amp;") played or deployed in one game. */
    private void onTwoHalves(String player, PhysicalCard card) {
        String title = card.getTitle();
        if (title == null || _given.contains(player + "\0" + TWO_HALVES))
            return;
        if (card.getTitles().size() < 2 && !title.contains(" & "))
            return;
        Set<String> titles = _combos.computeIfAbsent(player, p -> new HashSet<>());
        titles.add(title);
        if (titles.size() >= 3)
            give(player, TWO_HALVES);
    }

    /** Money Well Spent: the last of 2 or more cards bought with starting credits is played or deployed. */
    private void onMoneySpent(String player, PhysicalCard card) {
        Set<PhysicalCard> unplayed = _boughtUnplayed.get(player);
        if (unplayed == null || !unplayed.remove(card))
            return;
        if (unplayed.isEmpty() && _boughtCount.getOrDefault(player, 0) >= 2)
            give(player, MONEY_WELL_SPENT);
    }

    /** Forward Scouts: a react deploy to the system or sector where the player's TIE Vanguard is. */
    private void onForwardScouts(SwccgGame game, String player, PhysicalCard card, PhysicalCard toLocation) {
        PhysicalCard location = toLocation != null ? toLocation : card.getAtLocation();
        if (location == null || (!Filters.system.accepts(game, location) && !Filters.sector.accepts(game, location)))
            return;
        for (PhysicalCard vanguard : game.getGameState().getCardsInPlay()) {
            if (vanguard != card && player.equals(vanguard.getOwner()) && TIE_VANGUARD.equals(vanguard.getTitle())
                    && vanguard.getAtLocation() == location) {
                give(player, FORWARD_SCOUTS);
                return;
            }
        }
    }

    /** Escort Frigate, On A Diplomatic Mission, Dark Force: one of these starships arrived. */
    private void checkStarshipClasses(SwccgGame game, PhysicalCard ship) {
        String owner = ship.getOwner();
        if (owner == null)
            return;
        boolean frigate = isFrigate(ship);
        boolean corvette = Filters.Corellian_corvette.accepts(game, ship);
        boolean dreadnaught = isDreadnaught(ship);
        if (!frigate && !corvette && !dreadnaught)
            return;
        int frigates = 0;
        int corvettes = 0;
        boolean tantive = false;
        int dreadnaughtsHere = 0;
        PhysicalCard system = ship.getAtLocation();
        for (PhysicalCard card : game.getGameState().getCardsInPlay()) {
            if (!owner.equals(card.getOwner()) || card.getZone() == null || !card.getZone().isInPlay()
                    || !Filters.starship.accepts(game, card))
                continue;
            if (isFrigate(card))
                frigates++;
            if (Filters.Corellian_corvette.accepts(game, card)) {
                corvettes++;
                tantive |= Filters.Tantive_IV.accepts(game, card);
            }
            if (isDreadnaught(card) && system != null && card.getAtLocation() == system)
                dreadnaughtsHere++;
        }
        if (frigate && frigates >= 3)
            give(owner, ESCORT_FRIGATE);
        if (corvette && corvettes >= 3 && tantive)
            give(owner, ON_A_DIPLOMATIC_MISSION);
        if (dreadnaught && dreadnaughtsHere >= 2 && system != null && Filters.system.accepts(game, system))
            give(owner, DARK_FORCE);
    }

    /** Black Squadron: 3 or more piloted Black Squadron TIEs on table; a Death Star Assault Squadron counts as 3. */
    private void checkBlackSquadron(SwccgGame game, PhysicalCard ship) {
        String owner = ship.getOwner();
        if (owner == null || _given.contains(owner + "\0" + BLACK_SQUADRON)
                || (!DEATH_STAR_ASSAULT_SQUADRON.equals(ship.getTitle()) && !BLACK_SQUADRON_TIE.accepts(game, ship)))
            return;
        int count = 0;
        for (PhysicalCard card : game.getGameState().getCardsInPlay()) {
            if (!owner.equals(card.getOwner()) || card.getZone() == null || !card.getZone().isInPlay())
                continue;
            if (DEATH_STAR_ASSAULT_SQUADRON.equals(card.getTitle()))
                count += 3;
            else if (BLACK_SQUADRON_TIE.accepts(game, card) && Filters.piloted.accepts(game, card))
                count++;
        }
        if (count >= 3)
            give(owner, BLACK_SQUADRON);
    }

    private static boolean isFrigate(PhysicalCard card) {
        List<ModelType> models = card.getBlueprint() == null ? null : card.getBlueprint().getModelTypes();
        return models != null && (models.contains(ModelType.NEBULON_B_FRIGATE) || models.contains(ModelType.MODIFIED_NEBULON_B_FRIGATE));
    }

    private static boolean isDreadnaught(PhysicalCard card) {
        List<ModelType> models = card.getBlueprint() == null ? null : card.getBlueprint().getModelTypes();
        return models != null && models.contains(ModelType.DREADNAUGHT_CLASS_HEAVY_CRUISER);
    }

    // ---- Slave I and captives ----------------------------------------------------------------------------------

    private void onMoved(SwccgGame game, MovedResult moved) {
        Collection<PhysicalCard> cards = moved.getMovedCards();
        if (cards == null)
            return;
        for (PhysicalCard card : cards) {
            if (card == null || card.getBlueprint() == null)
                continue;
            if (Filters.starship.accepts(game, card)) {
                checkSlaveI(game, card);
                if (isDreadnaught(card))
                    checkStarshipClasses(game, card);
            }
            else if (card.getAttachedTo() != null) {
                checkEscortAboard(game, card);
                checkBlackSquadron(game, card.getAttachedTo());
            }
        }
    }

    private void onCaptured(SwccgGame game, CaptureCharacterResult captured) {
        PhysicalCard escort = captured.getSeizedBy();
        if (escort != null)
            checkEscortAboard(game, escort);
    }

    /** Put Captain Solo In The Cargo Hold: one of the ship's own characters aboard it is escorting a captive. */
    private void checkSlaveI(SwccgGame game, PhysicalCard ship) {
        if (ship.getOwner() == null || !Filters.Slave_I.accepts(game, ship))
            return;
        for (PhysicalCard aboard : ship.getCardsAttached())
            checkEscortAboard(game, aboard);
    }

    private void checkEscortAboard(SwccgGame game, PhysicalCard character) {
        PhysicalCard ship = character.getAttachedTo();
        String owner = character.getOwner();
        if (ship == null || owner == null || !owner.equals(ship.getOwner()) || character.isCaptive()
                || character.getCardsEscorting().isEmpty() || !Filters.character.accepts(game, character)
                || !Filters.Slave_I.accepts(game, ship))
            return;
        give(owner, PUT_CAPTAIN_SOLO_IN_THE_CARGO_HOLD);
    }

    // ---- Battles -----------------------------------------------------------------------------------------------

    private void onBattleEnded(SwccgGame game, BattleState state) {
        if (state == null || state.isCanceled())
            return;
        String winner = state.isWinner(game.getDarkPlayer()) ? game.getDarkPlayer()
                : (state.isWinner(game.getLightPlayer()) ? game.getLightPlayer() : null);
        PhysicalCard location = state.getBattleLocation();
        if (winner == null || location == null || !Filters.site.accepts(game, location))
            return;

        // Planetary Assault: the winner's Victory-class Star Destroyer is at the battle site's related system.
        if (Filters.planet_site.accepts(game, location)) {
            Filter related = Filters.relatedSystem(location);
            for (PhysicalCard card : game.getGameState().getCardsInPlay()) {
                if (winner.equals(card.getOwner()) && card.getZone() != null && card.getZone().isInPlay()
                        && Filters.Victory_class_Star_Destroyer.accepts(game, card) && card.getAtLocation() != null
                        && related.accepts(game, card.getAtLocation())) {
                    give(winner, PLANETARY_ASSAULT);
                    break;
                }
            }
        }

        // Across The Dune Sea: one of the winner's vehicles in the battle has 3 or more characters aboard.
        Collection<PhysicalCard> cards = participating(state, winner);
        if (cards == null)
            return;
        for (PhysicalCard vehicle : cards) {
            if (vehicle == null || !winner.equals(vehicle.getOwner()) || !Filters.vehicle.accepts(game, vehicle))
                continue;
            int aboard = 0;
            for (PhysicalCard card : vehicle.getCardsAttached()) {
                if (!card.isCaptive() && Filters.character.accepts(game, card))
                    aboard++;
            }
            if (aboard >= 3) {
                give(winner, ACROSS_THE_DUNE_SEA);
                return;
            }
        }
    }

    /**
     * There's Nothing For Me Here Now: when a battle starts and when its result is determined, the light player's
     * participating Luke has a power modifier whose source is their own Owen Lars or Beru Lars (the bonus those cards
     * give when lost from table during the opponent's turn).
     */
    private void checkLukeBonus(SwccgGame game) {
        GameState gameState = game.getGameState();
        BattleState state = gameState.getBattleState();
        if (state == null)
            return;
        for (String player : List.of(game.getDarkPlayer(), game.getLightPlayer())) {
            if (_given.contains(player + "\0" + THERES_NOTHING_FOR_ME_HERE_NOW))
                continue;
            Collection<PhysicalCard> cards = state.getCardsParticipating(player);
            if (cards == null)
                continue;
            for (PhysicalCard luke : cards) {
                if (luke == null || !player.equals(luke.getOwner()) || !Filters.Luke.accepts(game, luke))
                    continue;
                for (Modifier modifier : game.getModifiersQuerying().getModifiersAffectingCard(gameState, ModifierType.POWER, luke)) {
                    PhysicalCard source = modifier.getSource(gameState);
                    if (source != null && player.equals(source.getOwner()) && source.getZone() != null && !source.getZone().isInPlay()
                            && (source.getTitles().contains(OWEN_LARS) || source.getTitles().contains(BERU_LARS))) {
                        give(player, THERES_NOTHING_FOR_ME_HERE_NOW);
                        break;
                    }
                }
            }
        }
    }

    /** Better Together: the combo Interrupt's own action added 4 battle destiny for its owner. */
    private void onBattleDestinyAdded(SwccgGame game, String player, PhysicalCard source) {
        String title = source.getTitle();
        if (!player.equals(source.getOwner()) || (!GIFT_OF_THE_MENTOR_COMBO.equals(title) && !DARK_COLLABORATION_COMBO.equals(title)))
            return;
        GameState gameState = game.getGameState();
        BattleState state = gameState.getBattleState();
        if (state == null || state.getBattleLocation() == null)
            return;
        int added = 0;
        for (Modifier modifier : game.getModifiersQuerying().getModifiersAffectingCard(gameState, ModifierType.NUM_BATTLE_DESTINY_DRAWS, state.getBattleLocation())) {
            if (modifier.getSource(gameState) == source && modifier.isForPlayer(player))
                added += (int) modifier.getValue(gameState, game.getModifiersQuerying(), state.getBattleLocation());
        }
        if (added >= 4)
            give(player, BETTER_TOGETHER);
    }

    // ---- Force loss ----------------------------------------------------------------------------------------------

    /** Underworld Channels: the opponent loses Force to the player's LE-BO2D9 (its text needs a completed run). */
    private void onLostForce(LostForceResult lost) {
        PhysicalCard source = lost.getSourceCard();
        String loser = lost.getPerformingPlayerId();
        if (source == null || loser == null || source.getOwner() == null || loser.equals(source.getOwner()))
            return;
        if (Title.Leebo.equals(source.getTitle()))
            give(source.getOwner(), UNDERWORLD_CHANNELS);
    }

    // ---- Starting credits ----------------------------------------------------------------------------------------

    private void onBought(String player, PhysicalCard card, int credits) {
        // Big Spender: a 4-credit card bought for the opening hand.
        if (credits >= 4)
            give(player, BIG_SPENDER);
        _boughtUnplayed.computeIfAbsent(player, p -> new HashSet<>()).add(card);
        _boughtCount.merge(player, 1, Integer::sum);
    }

    private static Collection<PhysicalCard> participating(BattleState state, String player) {
        Collection<PhysicalCard> cards = state.getCardsParticipatingWhenResultDetermined(player);
        if (cards == null || cards.isEmpty())
            cards = state.getCardsParticipating(player);
        return cards;
    }

    /** The number after the last '|' in a fact id such as "bought-with-credits|4". */
    private static int amount(String factId) {
        String digits = factId.substring(factId.lastIndexOf('|') + 1);
        return digits.matches("\\d+") ? Integer.parseInt(digits) : 0;
    }

    private void give(String player, String id) {
        if (player != null && _given.add(player + "\0" + id))
            _earn.earn(player, id, null);
    }
}
