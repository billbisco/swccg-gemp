package com.gempukku.swccgo.achievements.modules;

import com.gempukku.swccgo.achievements.BattleAchievementWatcher;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.BattleState;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.timing.AchievementListener;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.results.BattleEndedResult;
import com.gempukku.swccgo.logic.timing.results.MovedResult;
import com.gempukku.swccgo.logic.timing.results.PlayCardResult;

import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Batch b10 (ground-war): the Battle of Naboo (Trade Federation army and Gungans), and transports, skiffs,
 * sandcrawlers, landspeeders, swoops and cloud cars. swccg-guild/work#1687.
 * <p>
 * Board rows (AAT + MTT + STAP, vehicles in a Landing Craft, characters aboard the Sail Barge, Force generated at
 * Tosche Station) are checked only when a card that can change them deploys or moves, and only for its owner.
 * Battle rows read the winner's participants once, when the battle ends. The rest are card facts reported by the
 * cards themselves (sale, Magnetic Suction Tube, Weather Vane rescue, Klaatu) or the existing "interrupt-played".
 * Every row is earned at most once per player per game.
 */
public final class Batch10Module implements AchievementListener {
    static final String BEGIN_LANDING = "begin-landing-your-troops";
    static final String INVASION = "the-invasion-is-on-schedule";
    static final String LANDING_CRAFT = "landing-craft";
    static final String GUNGAN_ARMY = "gungan-grand-army";
    static final String SAIL_BARGE = "jabbas-sail-barge";
    static final String SKIFF_FIGHT = "skiff-fight";
    static final String KLAATUS_GAMBIT = "klaatus-gambit";
    static final String HIRED_DRIVER = "hired-driver";
    static final String JAWA_TRADING = "jawa-trading-party";
    static final String INTO_SANDCRAWLER = "into-the-sandcrawler";
    static final String SUCKED_UP = "sucked-up";
    static final String XP_38 = "since-the-xp-38-came-out";
    static final String TOSCHE = "tosche-station";
    static final String SWOOP_GANG = "swoop-gang";
    static final String CLOUD_CAR_ESCORT = "cloud-car-escort";
    static final String LEIA_HEAR_ME = "leia-hear-me";
    static final String CAVALRY = "cavalry";
    static final String SMELL_BAD = "this-may-smell-bad-kid";
    static final String EOPIE_RIDE = "eopie-ride";
    static final String MOUNTED_PATROL = "mounted-patrol";

    private static final String SMELLED_BAD = "I Thought They Smelled Bad On The Outside";
    private static final Set<String> HIRED_DRIVERS = Set.of("Palace Raider", "Mercenary Pilot");
    private static final Filter TF_LANDING_CRAFT = Filters.and(ModelType.TRADE_FEDERATION_LANDING_CRAFT);

    private final BattleAchievementWatcher.Earn _earn;
    /** playerId + "#" + achievement id, for every row already given this game. */
    private final Set<String> _given = new HashSet<String>();

    public Batch10Module(BattleAchievementWatcher.Earn earn) {
        _earn = earn;
    }

    @Override
    public void onEffectResult(SwccgGame game, EffectResult result) {
        if (game == null || game.getGameState() == null)
            return;
        if (result instanceof PlayCardResult played) {
            PhysicalCard card = played.getPlayedCard();
            if (card != null && played.isDeployed() && card.getOwner() != null)
                checkBoard(game, card.getOwner(), card);
        }
        else if (result instanceof BattleEndedResult ended)
            onBattleEnded(game, ended);
        if (result instanceof MovedResult moved && moved.isMoveComplete() && moved.getMovedCards() != null) {
            for (PhysicalCard card : moved.getMovedCards()) {
                if (card != null && card.getOwner() != null)
                    checkBoard(game, card.getOwner(), card);
            }
        }
    }

    @Override
    public void onCardFact(SwccgGame game, String playerId, String factId, PhysicalCard card) {
        if (playerId == null || card == null || factId == null)
            return;
        switch (factId) {
            case "interrupt-played":
                if (SMELLED_BAD.equals(card.getTitle()))
                    give(playerId, SMELL_BAD, card.getTitle());
                break;
            case "damage-and-attrition-satisfied":
                if (Filters.Klaatu.accepts(game, card) && playerId.equals(card.getOwner()))
                    give(playerId, KLAATUS_GAMBIT, card.getTitle());
                break;
            case "sucked-up":
                if (card.getOwner() != null && !card.getOwner().equals(playerId)) {
                    give(playerId, INTO_SANDCRAWLER, card.getTitle());
                    give(card.getOwner(), SUCKED_UP, card.getTitle());
                }
                break;
            case "sale-completed":
                give(playerId, XP_38, card.getTitle());
                break;
            case "weather-vane-rescue":
                if (playerId.equals(card.getOwner()))
                    give(playerId, LEIA_HEAR_ME, card.getTitle());
                break;
            default:
                break;
        }
    }

    // --- Board rows: checked only for the owner of a card that just deployed or moved ---

    private void checkBoard(SwccgGame game, String player, PhysicalCard card) {
        boolean vehicle = Filters.vehicle.accepts(game, card);
        boolean character = Filters.character.accepts(game, card);
        if (vehicle && !given(player, INVASION)
                && (Filters.AAT.accepts(game, card) || Filters.MTT.accepts(game, card) || Filters.STAP.accepts(game, card)))
            checkInvasion(game, player);
        if ((vehicle || TF_LANDING_CRAFT.accepts(game, card)) && !given(player, LANDING_CRAFT))
            checkLandingCraft(game, player);
        if ((character || Filters.Jabbas_Sail_Barge.accepts(game, card) || Filters.Passenger_Deck.accepts(game, card))
                && !given(player, SAIL_BARGE))
            checkSailBarge(game, player);
        if ((character || Filters.Toche_Station.accepts(game, card)) && !given(player, TOSCHE))
            checkTosche(game, player);
    }

    private void checkInvasion(SwccgGame game, String player) {
        Filter yours = Filters.your(player);
        if (Filters.countActive(game, null, Filters.and(yours, Filters.AAT)) > 0
                && Filters.countActive(game, null, Filters.and(yours, Filters.MTT)) > 0
                && Filters.countActive(game, null, Filters.and(yours, Filters.STAP)) > 0)
            give(player, INVASION, null);
    }

    /** Vehicles carried in the capacity of your Trade Federation Landing Craft. */
    private void checkLandingCraft(SwccgGame game, String player) {
        for (PhysicalCard craft : Filters.filterActive(game, null, Filters.and(Filters.your(player), TF_LANDING_CRAFT))) {
            int vehicles = 0;
            List<PhysicalCard> attached = craft.getCardsAttached();
            if (attached == null)
                continue;
            for (PhysicalCard aboard : attached) {
                if (aboard != null && Filters.vehicle.accepts(game, aboard))
                    vehicles++;
            }
            if (vehicles >= 3) {
                give(player, LANDING_CRAFT, vehicles + " vehicles");
                return;
            }
        }
    }

    /** Characters aboard your Jabba's Sail Barge, plus characters at your Passenger Deck site. */
    private void checkSailBarge(SwccgGame game, String player) {
        Collection<PhysicalCard> barges = Filters.filterActive(game, null, Filters.and(Filters.your(player), Filters.Jabbas_Sail_Barge));
        for (PhysicalCard barge : barges) {
            Set<PhysicalCard> aboard = new HashSet<PhysicalCard>(Filters.filterActive(game, null,
                    Filters.and(Filters.character, Filters.aboard(barge))));
            aboard.addAll(Filters.filterActive(game, null, Filters.and(Filters.character,
                    Filters.at(Filters.and(Filters.your(player), Filters.Passenger_Deck)))));
            if (aboard.size() >= 5) {
                give(player, SAIL_BARGE, aboard.size() + " characters");
                return;
            }
        }
    }

    private void checkTosche(SwccgGame game, String player) {
        GameState gameState = game.getGameState();
        for (PhysicalCard site : Filters.filterTopLocationsOnTable(game, Filters.Toche_Station)) {
            float generated = game.getModifiersQuerying().getForceGenerationFromLocation(gameState, site, player);
            if (generated >= 6) {
                give(player, TOSCHE, Math.round(generated) + " Force");
                return;
            }
        }
    }

    // --- Battle rows: the winner's participants when the result was determined ---

    private void onBattleEnded(SwccgGame game, BattleEndedResult ended) {
        BattleState state = ended.getBattleState();
        if (state == null || state.isCanceled())
            return;
        PhysicalCard location = state.getBattleLocation();
        if (location == null)
            return;
        checkMountedPatrol(game, state, game.getDarkPlayer(), location);
        checkMountedPatrol(game, state, game.getLightPlayer(), location);
        String winner = state.isWinner(game.getDarkPlayer()) ? game.getDarkPlayer()
                : (state.isWinner(game.getLightPlayer()) ? game.getLightPlayer() : null);
        if (winner == null)
            return;
        Collection<PhysicalCard> cards = state.getCardsParticipatingWhenResultDetermined(winner);
        if (cards == null || cards.isEmpty())
            cards = state.getCardsParticipating(winner);
        if (cards == null)
            return;
        GameState gameState = game.getGameState();
        // Participants plus the characters aboard participating vehicles (passengers and riders).
        Set<PhysicalCard> yours = new LinkedHashSet<PhysicalCard>();
        for (PhysicalCard card : cards) {
            if (card == null || !winner.equals(card.getOwner()))
                continue;
            yours.add(card);
            if (Filters.vehicle.accepts(game, card) && card.getCardsAttached() != null) {
                for (PhysicalCard aboard : card.getCardsAttached()) {
                    if (aboard != null && winner.equals(aboard.getOwner()) && Filters.character.accepts(game, aboard))
                        yours.add(aboard);
                }
            }
        }
        int pilotedAats = 0, creatures = 0, skiffs = 0, jawas = 0, swoopsByMercenaries = 0, cloudCars = 0;
        boolean sandcrawler = false, hiredDriver = false, eopieRide = false;
        for (PhysicalCard card : yours) {
            if (Filters.character.accepts(game, card)) {
                if (Filters.Jawa.accepts(game, card))
                    jawas++;
                continue;
            }
            if (!Filters.vehicle.accepts(game, card))
                continue;
            List<PhysicalCard> drivers = gameState.getPilotCardsAboard(game.getModifiersQuerying(), card, false);
            if (Filters.AAT.accepts(game, card) && Filters.piloted.accepts(game, card))
                pilotedAats++;
            if (Filters.creature_vehicle.accepts(game, card))
                creatures++;
            if (Filters.skiff.accepts(game, card))
                skiffs++;
            if (Filters.sandcrawler.accepts(game, card))
                sandcrawler = true;
            if (Filters.cloud_car.accepts(game, card) || Filters.Patrol_Craft.accepts(game, card))
                cloudCars++;
            if (Filters.transport_vehicle.accepts(game, card) && anyTitled(drivers, HIRED_DRIVERS))
                hiredDriver = true;
            if (Filters.swoop.accepts(game, card) && anyMatch(game, drivers, Filters.Swoop_Mercenary))
                swoopsByMercenaries++;
            List<PhysicalCard> riders = gameState.getPassengerCardsAboard(card);
            if (Filters.Eopie.accepts(game, card) && anyMatch(game, riders, Filters.Amidala))
                eopieRide = true;
        }
        boolean site = Filters.site.accepts(game, location);
        String where = location.getTitle();
        if (site && pilotedAats >= 2)
            give(winner, BEGIN_LANDING, where);
        if (creatures >= 2 && Filters.Battle_Plains.accepts(game, location))
            give(winner, GUNGAN_ARMY, where);
        if (creatures >= 3)
            give(winner, CAVALRY, where);
        if (site && skiffs >= 2)
            give(winner, SKIFF_FIGHT, where);
        if (hiredDriver)
            give(winner, HIRED_DRIVER, where);
        if (sandcrawler && jawas >= 3 && Filters.Tatooine_site.accepts(game, location))
            give(winner, JAWA_TRADING, where);
        if (swoopsByMercenaries >= 2)
            give(winner, SWOOP_GANG, where);
        if (cloudCars >= 2 && Filters.cloud_sector.accepts(game, location))
            give(winner, CLOUD_CAR_ESCORT, where);
        if (eopieRide)
            give(winner, EOPIE_RIDE, where);
    }

    /**
     * Mounted Patrol (Bill, 18 Dec 2026: no win needed): {@code player} drew battle destiny (from any source) in a battle
     * where their Dewback ridden by a Sandtrooper or Ronto ridden by a Jawa participates. Won, lost or tied.
     */
    private void checkMountedPatrol(SwccgGame game, BattleState state, String player, PhysicalCard location) {
        if (player == null || given(player, MOUNTED_PATROL) || state.getNumBattleDestinyDrawn(player) <= 0)
            return;
        Collection<PhysicalCard> cards = state.getCardsParticipatingWhenResultDetermined(player);
        if (cards == null || cards.isEmpty())
            cards = state.getCardsParticipating(player);
        if (cards == null)
            return;
        GameState gameState = game.getGameState();
        for (PhysicalCard card : cards) {
            if (card == null || !player.equals(card.getOwner()))
                continue;
            boolean dewback = Filters.Dewback.accepts(game, card);
            if (!dewback && !Filters.Ronto.accepts(game, card))
                continue;
            if (anyMatch(game, gameState.getPassengerCardsAboard(card), dewback ? Filters.sandtrooper : Filters.Jawa)) {
                give(player, MOUNTED_PATROL, location.getTitle());
                return;
            }
        }
    }

    // --- Helpers ---

    private static boolean anyTitled(List<PhysicalCard> cards, Set<String> titles) {
        for (PhysicalCard card : cards) {
            if (card != null && card.getTitle() != null && titles.contains(card.getTitle()))
                return true;
        }
        return false;
    }

    private static boolean anyMatch(SwccgGame game, List<PhysicalCard> cards, Filter filter) {
        for (PhysicalCard card : cards) {
            if (card != null && filter.accepts(game, card))
                return true;
        }
        return false;
    }

    private boolean given(String player, String id) {
        return _given.contains(player + "#" + id);
    }

    private void give(String player, String achievementId, String detail) {
        if (player != null && _given.add(player + "#" + achievementId))
            _earn.earn(player, achievementId, detail);
    }
}
