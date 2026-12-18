package com.gempukku.swccgo.achievements.modules;

import com.gempukku.swccgo.achievements.BattleAchievementWatcher;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgCardBlueprint;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.BattleState;
import com.gempukku.swccgo.logic.timing.AchievementListener;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.results.BattleEndedResult;
import com.gempukku.swccgo.logic.timing.results.BattleInitiatedResult;
import com.gempukku.swccgo.logic.timing.results.BattleResultDeterminedResult;
import com.gempukku.swccgo.logic.timing.results.ForfeitedCardToLostPileFromTableResult;
import com.gempukku.swccgo.logic.timing.results.HitResult;
import com.gempukku.swccgo.logic.timing.results.LostCardFromTableResult;
import com.gempukku.swccgo.logic.timing.results.MovedResult;
import com.gempukku.swccgo.logic.timing.results.PlayCardResult;
import com.gempukku.swccgo.logic.timing.results.PutCardToHandFromOffTableResult;
import com.gempukku.swccgo.logic.timing.results.RelocatedBetweenLocationsResult;
import com.gempukku.swccgo.logic.timing.results.RelocatingBetweenLocationsResult;
import com.gempukku.swccgo.logic.timing.results.TransferredBetweenDockedStarshipsResult;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Batch 14 (swccg-guild/work#1691): capital starships and fleets.
 * Each row is earned at most once per player per game.
 */
public final class Batch14Module implements AchievementListener {
    public static final String ENGAGE_THOSE_STAR_DESTROYERS = "engage-those-star-destroyers";
    public static final String ABANDON_SHIP = "abandon-ship";
    public static final String TOO_LATE = "too-late";
    public static final String WEVE_LOST_OUR_BRIDGE_DEFLECTOR_SHIELDS = "weve-lost-our-bridge-deflector-shields";
    public static final String YOUR_FLEET_IS_LOST = "your-fleet-is-lost";
    public static final String OUR_CRUISERS_CANT_REPEL = "our-cruisers-cant-repel-firepower-of-that-magnitude";
    public static final String IMPERIAL_FLEET_IN_ORBIT = "imperial-fleet-in-orbit";
    public static final String THE_IMPERIAL_STARFLEET = "the-imperial-starfleet";
    public static final String MASSING_NEAR_SULLUST = "massing-near-sullust";
    public static final String BLOCKADE_RUNNER = "blockade-runner";
    public static final String THE_MEDICAL_FRIGATE = "the-medical-frigate";
    public static final String KATANA_FLEET = "katana-fleet";
    public static final String VICTORY_FLEET = "victory-fleet";
    public static final String LORD_VADERS_FLAGSHIP = "lord-vaders-flagship";
    public static final String FLYING_HANGAR = "flying-hangar";
    public static final String WITNESS_THE_FIREPOWER = "witness-the-firepower";
    public static final String HOLD_YOUR_FIRE = "hold-your-fire-theres-no-life-forms";
    public static final String PATCH_HER_UP = "patch-her-up";
    public static final String TOO_CLOSE_TO_THE_SYSTEM = "too-close-to-the-system";
    public static final String COLLISION_COURSE = "collision-course";
    public static final String OUT_OF_CONTROL = "out-of-control";
    public static final String CORELLIAN_SLIP = "corellian-slip";
    public static final String STRIKE_AND_FADE = "strike-and-fade";

    /** Card fact (MayNotMoveOrBattle... / MayNotBattle... effects): the performing player stopped the card from battling. */
    public static final String FACT_TAKEN_OUT_OF_BATTLE = "taken-out-of-battle";
    /** Card fact (Tallon Roll cards): the Tallon Roll did not make the targeted starfighter lost; player = that starfighter's owner. */
    public static final String FACT_TALLON_ROLL_FAILED = "tallon-roll-failed";
    /** Card fact (CancelCardBeingPlayedEffect): a Tallon Roll being played was canceled; card = the Tallon Roll. */
    public static final String FACT_TALLON_ROLL_CANCELED = "tallon-roll-canceled";
    /** Card fact (Hit And Run): its starships have moved away; player = who played it. */
    public static final String FACT_HIT_AND_RUN = "hit-and-run";

    private static final Set<String> HANGAR_SOURCES = Set.of("Docking And Repair Facilities", "Return To Base");
    private static final Set<String> RESCUE_SOURCES = Set.of("Escape Pod", "Evacuate?");
    private static final String COLLISION = "Collision!";
    private static final String PROBLEM = "I've Got A Problem Here";
    private static final String FLAGSHIP_OPERATIONS = "Flagship Operations";

    private final BattleAchievementWatcher.Earn _earn;
    /** player + "\0" + achievement id: rows already earned this game. */
    private final Set<String> _given = new HashSet<>();
    /** Owners whose Star Destroyer was lost during the current battle. */
    private final Set<String> _starDestroyerLostInBattle = new HashSet<>();
    /** Starships that fired a weapon hitting an opponent's starship during the current battle. */
    private final Set<PhysicalCard> _hitters = new HashSet<>();

    public Batch14Module(BattleAchievementWatcher.Earn earn) {
        _earn = earn;
    }

    @Override
    public void onEffectResult(SwccgGame game, EffectResult result) {
        if (result instanceof BattleInitiatedResult) {
            _starDestroyerLostInBattle.clear();
            _hitters.clear();
        }
        else if (result instanceof BattleEndedResult ended) {
            onBattleEnded(game, ended.getBattleState());
            _starDestroyerLostInBattle.clear();
            _hitters.clear();
        }
        else if (result instanceof LostCardFromTableResult lost)
            onLost(game, lost.getCard(), lost.getSourceCard());
        else if (result instanceof ForfeitedCardToLostPileFromTableResult forfeited)
            onLost(game, forfeited.getCard(), null);
        else if (result instanceof BattleResultDeterminedResult)
            onResultDetermined(game);
        else if (result instanceof PlayCardResult played)
            onPlayed(game, played);
        else if (result instanceof RelocatedBetweenLocationsResult relocated)
            onRescued(game, relocated.getActionSource(), relocated.getMovedCards(), relocated.getMovedTo());
        else if (result instanceof RelocatingBetweenLocationsResult relocating)
            onRelocatingAboard(game, relocating);
        else if (result instanceof MovedResult moved)
            onMoved(game, moved);
        else if (result instanceof TransferredBetweenDockedStarshipsResult transferred)
            checkHangarOf(game, transferred.getTransferredCard());
        else if (result instanceof PutCardToHandFromOffTableResult toHand)
            onTakenIntoHand(game, toHand);
        else if (result instanceof HitResult hit)
            onHit(game, hit);
    }

    @Override
    public void onCardFact(SwccgGame game, String playerId, String factId, PhysicalCard card) {
        if (playerId == null || factId == null || card == null)
            return;
        switch (factId) {
            case FACT_TAKEN_OUT_OF_BATTLE:
                // Too Close To The System: an opponent's starship may not battle because of you.
                if (!playerId.equals(card.getOwner()) && Filters.starship.accepts(game, card))
                    give(playerId, TOO_CLOSE_TO_THE_SYSTEM);
                break;
            case FACT_TALLON_ROLL_FAILED:
                give(playerId, CORELLIAN_SLIP);
                break;
            case FACT_TALLON_ROLL_CANCELED:
                if (card.getOwner() != null)
                    give(game.getOpponent(card.getOwner()), CORELLIAN_SLIP);
                break;
            case FACT_HIT_AND_RUN:
                onHitAndRun(game, playerId);
                break;
            default:
                break;
        }
    }

    /** Engage Those Star Destroyers / Abandon Ship, and the battle-win rows. */
    private void onBattleEnded(SwccgGame game, BattleState state) {
        if (state == null || state.isCanceled())
            return;
        String winner = state.isWinner(game.getDarkPlayer()) ? game.getDarkPlayer()
                : (state.isWinner(game.getLightPlayer()) ? game.getLightPlayer() : null);
        if (winner == null)
            return;
        String loser = game.getOpponent(winner);
        if (_starDestroyerLostInBattle.contains(loser)) {
            give(winner, ENGAGE_THOSE_STAR_DESTROYERS);
            give(loser, ABANDON_SHIP);
        }

        PhysicalCard location = state.getBattleLocation();
        if (location == null || !Filters.system.accepts(game, location))
            return;
        List<PhysicalCard> ships = starships(game, participating(state, winner));
        if (ships.isEmpty())
            return;
        boolean light = winner.equals(game.getLightPlayer());
        if (light) {
            if (count(ships, ModelType.CORELLIAN_CORVETTE) >= 2)
                give(winner, BLOCKADE_RUNNER);
            if (count(ships, ModelType.NEBULON_B_FRIGATE) + count(ships, ModelType.MODIFIED_NEBULON_B_FRIGATE) >= 1)
                give(winner, THE_MEDICAL_FRIGATE);
        }
        else {
            if (count(ships, ModelType.DREADNAUGHT_CLASS_HEAVY_CRUISER) >= 1)
                give(winner, KATANA_FLEET);
            if (count(ships, ModelType.VICTORY_CLASS_STAR_DESTROYER) >= 2)
                give(winner, VICTORY_FLEET);
        }
    }

    /** Witness The Firepower: total power (with battle destiny) when the battle's result is determined. */
    private void onResultDetermined(SwccgGame game) {
        BattleState state = game.getGameState().getBattleState();
        if (state == null || state.getBattleLocation() == null)
            return;
        PhysicalCard location = state.getBattleLocation();
        if (!Filters.system.accepts(game, location) && !Filters.sector.accepts(game, location))
            return;
        for (String player : List.of(game.getDarkPlayer(), game.getLightPlayer())) {
            if (state.getTotalPower(game, player) >= 30)
                give(player, WITNESS_THE_FIREPOWER);
        }
    }

    private void onLost(SwccgGame game, PhysicalCard card, PhysicalCard source) {
        if (card == null || card.getOwner() == null || card.getBlueprint() == null)
            return;
        SwccgCardBlueprint blueprint = card.getBlueprint();
        String owner = card.getOwner();
        String opponent = game.getOpponent(owner);
        List<ModelType> models = blueprint.getModelTypes();
        boolean starDestroyer = models != null && (models.contains(ModelType.IMPERIAL_CLASS_STAR_DESTROYER)
                || models.contains(ModelType.INTERDICTOR_CLASS_STAR_DESTROYER) || models.contains(ModelType.RESURGENT_CLASS_STAR_DESTROYER)
                || models.contains(ModelType.SUPER_CLASS_STAR_DESTROYER) || models.contains(ModelType.VICTORY_CLASS_STAR_DESTROYER));
        if (starDestroyer && game.getGameState().getBattleState() != null)
            _starDestroyerLostInBattle.add(owner);
        if (blueprint.hasPersona(Persona.EXECUTOR)) {
            give(opponent, TOO_LATE);
            give(owner, WEVE_LOST_OUR_BRIDGE_DEFLECTOR_SHIELDS);
        }
        if (models != null && models.contains(ModelType.MON_CALAMARI_STAR_CRUISER)) {
            give(opponent, YOUR_FLEET_IS_LOST);
            give(owner, OUR_CRUISERS_CANT_REPEL);
        }
        if (source == null || source.getTitle() == null || source.getOwner() == null || source.getOwner().equals(owner))
            return;
        if (COLLISION.equals(source.getTitle()) && Filters.starship.accepts(game, card))
            give(source.getOwner(), COLLISION_COURSE);
        if (source.getTitle().startsWith(PROBLEM) && Filters.starfighter.accepts(game, card))
            give(source.getOwner(), OUT_OF_CONTROL);
    }

    private void onPlayed(SwccgGame game, PlayCardResult played) {
        PhysicalCard card = played.getPlayedCard();
        if (card == null || !played.isDeployed() || card.getOwner() == null)
            return;
        PhysicalCard on = played.getAttachedTo() != null ? played.getAttachedTo() : card.getAttachedTo();
        // Lord Vader's Flagship: Flagship Operations deployed on the Executor.
        if (FLAGSHIP_OPERATIONS.equals(card.getTitle()) && on != null && on.getBlueprint() != null && on.getBlueprint().hasPersona(Persona.EXECUTOR))
            give(card.getOwner(), LORD_VADERS_FLAGSHIP);
        if (Filters.starship.accepts(game, card)) {
            checkFleetAt(game, card);
            checkHangarOf(game, card);
        }
    }

    private void onMoved(SwccgGame game, MovedResult moved) {
        Collection<PhysicalCard> cards = moved.getMovedCards();
        if (cards == null)
            return;
        for (PhysicalCard card : cards) {
            if (card != null && card.getOwner() != null && Filters.starship.accepts(game, card)) {
                checkFleetAt(game, card);
                checkHangarOf(game, card);
            }
        }
    }

    /** Imperial Fleet In Orbit, The Imperial Starfleet, Massing Near Sullust: a Star Destroyer or Star Cruiser arrived. */
    private void checkFleetAt(SwccgGame game, PhysicalCard ship) {
        String owner = ship.getOwner();
        boolean starDestroyer = Filters.Star_Destroyer.accepts(game, ship);
        boolean starCruiser = Filters.Star_Cruiser.accepts(game, ship);
        if (!starDestroyer && !starCruiser)
            return;
        PhysicalCard system = ship.getAtLocation();
        int atSystem = 0;
        int onTable = 0;
        Filter filter = starDestroyer ? Filters.Star_Destroyer : Filters.Star_Cruiser;
        for (PhysicalCard card : game.getGameState().getCardsInPlay()) {
            if (!owner.equals(card.getOwner()) || card.getZone() == null || !card.getZone().isInPlay() || !filter.accepts(game, card))
                continue;
            onTable++;
            if (system != null && system == card.getAtLocation())
                atSystem++;
        }
        boolean atASystem = system != null && Filters.system.accepts(game, system);
        if (starDestroyer) {
            if (atASystem && atSystem >= 3)
                give(owner, IMPERIAL_FLEET_IN_ORBIT);
            if (onTable >= 5)
                give(owner, THE_IMPERIAL_STARFLEET);
        }
        else if (atASystem && atSystem >= 3)
            give(owner, MASSING_NEAR_SULLUST);
    }

    /** Flying Hangar: a starfighter went aboard (or a capital starship arrived); count the starfighters aboard. */
    private void checkHangarOf(SwccgGame game, PhysicalCard card) {
        if (card == null)
            return;
        PhysicalCard capital = card.getAttachedTo();
        if (capital == null || !card.isInCargoHoldAsStarfighterOrTIE() || !Filters.capital_starship.accepts(game, capital) || capital.getOwner() == null)
            return;
        int aboard = 0;
        for (PhysicalCard attached : capital.getCardsAttached()) {
            if (attached.isInCargoHoldAsStarfighterOrTIE() && Filters.starfighter.accepts(game, attached))
                aboard++;
        }
        if (aboard >= 4)
            give(capital.getOwner(), FLYING_HANGAR);
    }

    /** Hold Your Fire: Escape Pod or Evacuate? relocated your characters to a planet site. */
    private void onRescued(SwccgGame game, PhysicalCard source, Collection<PhysicalCard> moved, PhysicalCard to) {
        if (source == null || !RESCUE_SOURCES.contains(source.getTitle()) || moved == null || source.getOwner() == null)
            return;
        for (PhysicalCard card : moved) {
            if (card != null && source.getOwner().equals(card.getOwner()) && Filters.character.accepts(game, card)) {
                give(source.getOwner(), HOLD_YOUR_FIRE);
                return;
            }
        }
    }

    /** Evacuate? to another of your capital starships reports only the relocating result, after the character is aboard. */
    private void onRelocatingAboard(SwccgGame game, RelocatingBetweenLocationsResult relocating) {
        PhysicalCard source = relocating.getActionSource();
        PhysicalCard card = relocating.getCardMoving();
        if (source == null || card == null || !RESCUE_SOURCES.contains(source.getTitle()) || card.getAttachedTo() == null
                || relocating.getMovingTo() == null || Filters.site.accepts(game, relocating.getMovingTo()))
            return;
        onRescued(game, source, List.of(card), relocating.getMovingTo());
    }

    /** Patch Her Up: a starship taken into hand from Docking And Repair Facilities or Return To Base. */
    private void onTakenIntoHand(SwccgGame game, PutCardToHandFromOffTableResult toHand) {
        PhysicalCard card = toHand.getCard();
        PhysicalCard source = toHand.getAction() != null ? toHand.getAction().getActionSource() : null;
        if (card == null || source == null || !HANGAR_SOURCES.contains(source.getTitle()) || card.getBlueprint() == null
                || !Filters.starship.accepts(game, card))
            return;
        String player = toHand.getPerformingPlayerId() != null ? toHand.getPerformingPlayerId() : source.getOwner();
        give(player, PATCH_HER_UP);
    }

    /** Strike And Fade: remember starships that hit an opponent's starship in this battle. */
    private void onHit(SwccgGame game, HitResult hit) {
        PhysicalCard firing = hit.getCardFiringWeapon();
        PhysicalCard target = hit.getCardHit();
        if (firing == null || target == null || game.getGameState().getBattleState() == null || firing.getOwner() == null
                || firing.getOwner().equals(target.getOwner()) || !Filters.starship.accepts(game, firing) || !Filters.starship.accepts(game, target))
            return;
        _hitters.add(firing);
    }

    /** Hit And Run resolved: one of your starships that hit an opponent's starship has left the battle location. */
    private void onHitAndRun(SwccgGame game, String player) {
        BattleState state = game.getGameState().getBattleState();
        if (state == null || _hitters.isEmpty())
            return;
        PhysicalCard battleLocation = state.getBattleLocation();
        for (PhysicalCard ship : _hitters) {
            if (player.equals(ship.getOwner()) && ship.getZone() != null && ship.getZone().isInPlay()
                    && ship.getAtLocation() != null && ship.getAtLocation() != battleLocation) {
                give(player, STRIKE_AND_FADE);
                return;
            }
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

    private static int count(List<PhysicalCard> ships, ModelType model) {
        int count = 0;
        for (PhysicalCard ship : ships) {
            List<ModelType> models = ship.getBlueprint() == null ? null : ship.getBlueprint().getModelTypes();
            if (models != null && models.contains(model))
                count++;
        }
        return count;
    }

    private void give(String player, String id) {
        if (player != null && _given.add(player + "\0" + id))
            _earn.earn(player, id, null);
    }
}
