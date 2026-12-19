package com.gempukku.swccgo.achievements.modules;

import com.gempukku.swccgo.achievements.BattleAchievementWatcher;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.BattleState;
import com.gempukku.swccgo.game.state.ForceDrainState;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.game.state.WeaponFiringState;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.ModifierType;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;
import com.gempukku.swccgo.logic.timing.AchievementListener;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.results.BattleEndedResult;
import com.gempukku.swccgo.logic.timing.results.BattleInitiatedResult;
import com.gempukku.swccgo.logic.timing.results.DestinyDrawnResult;
import com.gempukku.swccgo.logic.timing.results.FiredWeaponResult;
import com.gempukku.swccgo.logic.timing.results.HitResult;
import com.gempukku.swccgo.logic.timing.results.LostCardFromTableResult;
import com.gempukku.swccgo.logic.timing.results.LostForceResult;
import com.gempukku.swccgo.logic.timing.results.MovedResult;
import com.gempukku.swccgo.logic.timing.results.PlayCardResult;
import com.gempukku.swccgo.logic.timing.results.RetrieveForceResult;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/**
 * Batch b31 (swccg-guild/work#1720): pass-3 rows from achievement-tests/proposals/pass3-locations-and-combos.md
 * (A2 "Systems") and pass3-weapons-devices-pilots.md (1. Bad weapons, 3. Pilot boosts). Rows are in catalog-b31.json.
 * Every row is earned at most once per player per game.
 * <p>
 * Report-only facts this module reads (all added for this batch): {@code meditation-chamber-ability} (Executor:
 * Meditation Chamber), {@code system-fetch} (Nal Hutta, Kirdo III, Tibrin), {@code permanent-pilots-removed} (Eject!
 * Eject!, Come With Me), {@code weapon-succeeded} and {@code weapon-backfired} (FireWeaponActionBuilder).
 */
public final class Batch31Module implements AchievementListener {
    static final String I_HAVE_FELT_HIM = "i-have-felt-him";
    static final String GALL_GARRISON = "gall-garrison";
    static final String ORD_MANTELL = "the-bounty-hunter-we-ran-into-on-ord-mantell";
    static final String ALDERAAN = "no-star-system-will-dare-oppose-the-emperor-now";
    static final String FONDOR = "fresh-from-the-fondor-yards";
    static final String TOP_OF_THE_CLASS = "top-of-the-class";
    static final String LOCAL_SUPPLIERS = "local-suppliers";
    static final String SUPPLY_LINES = "supply-lines";
    static final String TIBRIN_TRADE = "tibrin-trade";
    static final String STUN_SETTING = "stun-setting";
    static final String CAUTIOUS = "we-must-be-cautious";
    static final String BLAST_IT = "blast-it";
    static final String HOKEY_RELIGIONS = "hokey-religions-and-ancient-weapons";
    static final String SAVE_OUR_SKINS = "somebody-has-to-save-our-skins";
    static final String ACCIDENT = "an-accident-occurs";
    static final String BEST_STAR_PILOT = "the-best-star-pilot-in-the-galaxy";
    static final String BEGGARS_CANYON = "just-like-beggars-canyon-back-home";
    static final String IM_A_PILOT = "im-a-pilot-you-know";
    static final String TAKE_IT_FROM_HERE = "ill-take-it-from-here";

    private static final String RAITHAL = "Raithal";
    private static final String TIBRIN = "Tibrin";
    /** Systems whose own game text gets you a card (Local Suppliers); Tibrin counts only toward Supply Lines. */
    private static final Set<String> LOCAL_SYSTEMS = Set.of("Carida", "Rendili", "Nal Hutta", "Kirdo III");
    private static final Set<String> NUMBERS_INSERTS = Set.of("Never Tell Me The Odds", "3,720 To 1");
    private static final Set<String> PRIMITIVE_WEAPONS = Set.of("Ewok Bow", "Ewok Spear", "Gaderffii Stick", "Gamorrean Ax", "Vibro-Ax");
    private static final Set<String> LEIAS_WEAPONS = Set.of("Leia's Sporting Blaster", "Leia's Blaster Rifle");
    private static final String MOS_EISLEY_BLASTER = "Mos Eisley Blaster";
    private static final Filter PILOT_EFFECT = Filters.or(Filters.title("Ellorrs Madak"), Filters.title("Baniss Keeg"));
    private static final Filter ORD_MANTELL_LOCATION = Filters.partOfSystem(Title.Ord_Mantell);

    private final BattleAchievementWatcher.Earn _earn;
    /** player + '\0' + achievement id: each row is earned once per player per game. */
    private final Set<String> _given = new HashSet<>();
    /** Players whose Vader applied his ability for battle destiny through the Meditation Chamber in the current battle. */
    private final Set<String> _meditated = new HashSet<>();
    /** Player -> the cards of theirs that fired a primitive weapon in the current battle. */
    private final Map<String, Set<Integer>> _primitiveFirers = new HashMap<>();
    /** Player -> the systems whose game text got them a card this game (Supply Lines). */
    private final Map<String, Set<String>> _suppliers = new HashMap<>();

    public Batch31Module(BattleAchievementWatcher.Earn earn) {
        _earn = earn;
    }

    @Override
    public void onEffectResult(SwccgGame game, EffectResult result) {
        if (result instanceof FiredWeaponResult fired)
            onFired(game, fired);
        else if (result instanceof HitResult hit)
            onHit(game, hit);
        else if (result instanceof LostCardFromTableResult lost)
            onLost(game, lost);
        else if (result instanceof LostForceResult lost)
            onLostForce(game, lost);
        else if (result instanceof DestinyDrawnResult drawn)
            onDestinyDrawn(game, drawn);
        else if (result instanceof RetrieveForceResult retrieved)
            onRetrieved(retrieved);
        else if (result instanceof PlayCardResult played)
            onPlayed(game, played);
        else if (result instanceof BattleInitiatedResult) {
            _meditated.clear();
            _primitiveFirers.clear();
            checkPilots(game, game.getDarkPlayer());
            checkPilots(game, game.getLightPlayer());
        }
        else if (result instanceof BattleEndedResult ended)
            onBattleEnded(game, ended);
        if (result instanceof MovedResult moved && moved.isMoveComplete())
            onMoved(game, moved.getMovedCards());
    }

    @Override
    public void onCardFact(SwccgGame game, String playerId, String factId, PhysicalCard card) {
        if (playerId == null || factId == null)
            return;
        switch (factId) {
            case "meditation-chamber-ability" -> {
                if (game.getGameState().isDuringBattle())
                    _meditated.add(playerId);
            }
            case "system-fetch" -> {
                if (card != null)
                    fetched(playerId, card.getTitle());
            }
            case "permanent-pilots-removed" -> give(playerId, TAKE_IT_FROM_HERE, card != null ? card.getTitle() : null);
            case "weapon-succeeded" -> {
                if (card != null && Filters.character.accepts(game, card) && card.getOwner() != null && !playerId.equals(card.getOwner()))
                    give(playerId, STUN_SETTING, weaponTitle(game, card));
            }
            case "weapon-backfired" -> give(playerId, BLAST_IT, card != null ? card.getTitle() : null);
            default -> {
            }
        }
    }

    // ---- Systems --------------------------------------------------------------------------------------------------

    /** A system's game text got {@code player} a card: Local Suppliers, Tibrin Trade, Supply Lines. */
    private void fetched(String player, String title) {
        if (title == null)
            return;
        if (LOCAL_SYSTEMS.contains(title))
            give(player, LOCAL_SUPPLIERS, title);
        else if (TIBRIN.equals(title))
            give(player, TIBRIN_TRADE, title);
        else
            return;
        Set<String> systems = _suppliers.computeIfAbsent(player, p -> new LinkedHashSet<>());
        systems.add(title);
        if (systems.size() >= 2)
            give(player, SUPPLY_LINES, String.join(", ", systems));
    }

    /** Carida (retrieve a trooper into hand) and Rendili (retrieve a Victory-class Star Destroyer) retrieve Force. */
    private void onRetrieved(RetrieveForceResult retrieved) {
        PhysicalCard source = retrieved.getSourceCard();
        String player = retrieved.getPerformingPlayerId();
        if (source == null || player == null || retrieved.getMostRecentCardRetrieved() == null)
            return;
        String title = source.getTitle();
        if ("Carida".equals(title) || "Rendili".equals(title))
            fetched(player, title);
    }

    /** No Star System Will Dare Oppose The Emperor Now: a Force drain of 3 or more at Alderaan. */
    private void onLostForce(SwccgGame game, LostForceResult lost) {
        if (lost.isFromForceDrain()) {
            if (lost.getAmountOfForceLost() < 3)
                return;
            ForceDrainState drain = game.getGameState().getForceDrainState();
            if (drain != null && drain.getLocation() != null && drain.getPlayerId() != null
                    && Filters.Alderaan_location.accepts(game, drain.getLocation()))
                give(drain.getPlayerId(), ALDERAAN, drain.getLocation().getTitle());
            return;
        }
        // Top Of The Class, second part: an opponent loses Force to a Numbers insert while Raithal adds to your troopers.
        PhysicalCard source = lost.getSourceCard();
        String victim = lost.getPerformingPlayerId();
        if (source == null || source.getOwner() == null || victim == null || victim.equals(source.getOwner())
                || !hasTitle(source, NUMBERS_INSERTS))
            return;
        String causer = source.getOwner();
        if (given(causer, TOP_OF_THE_CLASS))
            return;
        for (PhysicalCard trooper : Filters.filterActive(game, null, Filters.and(Filters.owner(causer), Filters.trooper))) {
            if (raithalAddsTo(game, trooper)) {
                give(causer, TOP_OF_THE_CLASS, source.getTitle());
                return;
            }
        }
    }

    /** Top Of The Class, first part: your trooper drawn for destiny while your Raithal adds to its destiny. */
    private void onDestinyDrawn(SwccgGame game, DestinyDrawnResult drawn) {
        PhysicalCard card = drawn.getCard();
        if (card == null || card.getOwner() == null || drawn.isCanceled() || drawn.wasSubstituteInsteadOfDraw()
                || given(card.getOwner(), TOP_OF_THE_CLASS) || !Filters.trooper.accepts(game, card))
            return;
        if (raithalAddsTo(game, card))
            give(card.getOwner(), TOP_OF_THE_CLASS, card.getTitle());
    }

    /** True if an active destiny modifier from Raithal (the card's own player's) applies to {@code card}. */
    private static boolean raithalAddsTo(SwccgGame game, PhysicalCard card) {
        GameState gameState = game.getGameState();
        ModifiersQuerying query = game.getModifiersQuerying();
        for (Modifier modifier : query.getModifiersAffectingCard(gameState, ModifierType.DESTINY, card)) {
            PhysicalCard source = modifier.getSource(gameState);
            if (source != null && RAITHAL.equals(source.getTitle()) && modifier.getDestinyModifier(gameState, query, card) > 0)
                return true;
        }
        return false;
    }

    /** Fresh From The Fondor Yards, and the board rows (Ord Mantell, pilot boosts) after a deploy. */
    private void onPlayed(SwccgGame game, PlayCardResult played) {
        PhysicalCard card = played.getPlayedCard();
        if (card == null || card.getOwner() == null || !played.isDeployed())
            return;
        String owner = card.getOwner();
        if (Filters.Executor.accepts(game, card)) {
            PhysicalCard location = game.getModifiersQuerying().getLocationThatCardIsAt(game.getGameState(), card);
            if (location != null && Filters.Fondor.accepts(game, location))
                give(owner, FONDOR, location.getTitle());
        }
        if (owner.equals(game.getDarkPlayer()) && ordMantellRelevant(game, card))
            checkOrdMantell(game);
        if (pilotRelevant(game, card))
            checkPilots(game, owner);
    }

    private void onMoved(SwccgGame game, Collection<PhysicalCard> moved) {
        if (moved == null)
            return;
        Set<String> owners = new LinkedHashSet<>();
        boolean darkBountyHunterMayHaveArrived = false;
        for (PhysicalCard card : moved) {
            if (card != null && card.getOwner() != null) {
                owners.add(card.getOwner());
                darkBountyHunterMayHaveArrived |= card.getOwner().equals(game.getDarkPlayer()) && ordMantellRelevant(game, card);
            }
        }
        if (darkBountyHunterMayHaveArrived)
            checkOrdMantell(game);
        for (String owner : owners)
            checkPilots(game, owner);
    }

    /** A bounty hunter, or a starship or vehicle that may carry one. */
    private static boolean ordMantellRelevant(SwccgGame game, PhysicalCard card) {
        return Filters.or(Filters.bounty_hunter, Filters.starship, Filters.vehicle).accepts(game, card);
    }

    /** The Bounty Hunter We Ran Into On Ord Mantell: a Dark Side bounty hunter at Ord Mantell (system or site, aboard counts). */
    private void checkOrdMantell(SwccgGame game) {
        String dark = game.getDarkPlayer();
        if (dark == null || given(dark, ORD_MANTELL))
            return;
        GameState gameState = game.getGameState();
        for (PhysicalCard hunter : Filters.filterActive(game, null, Filters.and(Filters.owner(dark), Filters.bounty_hunter))) {
            PhysicalCard location = game.getModifiersQuerying().getLocationThatCardIsAt(gameState, hunter);
            if (location != null && ORD_MANTELL_LOCATION.accepts(game, location)) {
                give(dark, ORD_MANTELL, hunter.getTitle());
                return;
            }
        }
    }

    // ---- Pilot boosts ---------------------------------------------------------------------------------------------

    private static boolean pilotRelevant(SwccgGame game, PhysicalCard card) {
        return Filters.or(Filters.character, Filters.starship, Filters.vehicle, Filters.Effect).accepts(game, card);
    }

    /**
     * The Best Star-Pilot In The Galaxy (4 or more) and Just Like Beggar's Canyon Back Home (5 or more): for each of the
     * player's starships and vehicles, the POWER modifiers on it are summed per pilot. A modifier counts toward a pilot
     * when its source is that pilot or a card attached to that pilot (Ellorrs Madak, Baniss Keeg), and the pilot is
     * piloting it.
     */
    private void checkPilots(SwccgGame game, String player) {
        if (player == null || given(player, BEGGARS_CANYON))
            return;
        GameState gameState = game.getGameState();
        ModifiersQuerying query = game.getModifiersQuerying();
        for (PhysicalCard craft : Filters.filterActive(game, null, Filters.and(Filters.owner(player), Filters.or(Filters.starship, Filters.vehicle)))) {
            Map<PhysicalCard, Float> perPilot = new HashMap<>();
            for (Modifier modifier : query.getModifiersAffectingCard(gameState, ModifierType.POWER, craft)) {
                PhysicalCard source = modifier.getSource(gameState);
                if (source == null)
                    continue;
                PhysicalCard pilot = Filters.character.accepts(game, source) ? source : source.getAttachedTo();
                if (pilot == null || !player.equals(pilot.getOwner()) || !Filters.character.accepts(game, pilot)
                        || !Filters.hasPiloting(pilot).accepts(game, craft))
                    continue;
                perPilot.merge(pilot, modifier.getPowerModifier(gameState, query, craft), Float::sum);
            }
            for (Map.Entry<PhysicalCard, Float> entry : perPilot.entrySet()) {
                float added = entry.getValue();
                String detail = entry.getKey().getTitle() + " +" + Math.round(added) + " to " + craft.getTitle();
                if (added >= 4)
                    give(player, BEST_STAR_PILOT, detail);
                if (added >= 5)
                    give(player, BEGGARS_CANYON, detail);
            }
        }
    }

    // ---- Weapons --------------------------------------------------------------------------------------------------

    private void onFired(SwccgGame game, FiredWeaponResult fired) {
        PhysicalCard weapon = fired.getWeaponCardFired();
        if (weapon == null || weapon.getOwner() == null)
            return;
        String owner = weapon.getOwner();
        if (MOS_EISLEY_BLASTER.equals(weapon.getTitle()))
            give(owner, CAUTIOUS, weapon.getTitle());
        PhysicalCard firer = fired.getCardFiringWeapon();
        if (firer != null && game.getGameState().isDuringBattle() && isPrimitive(weapon))
            _primitiveFirers.computeIfAbsent(owner, p -> new HashSet<>()).add(firer.getCardId());
    }

    private static boolean isPrimitive(PhysicalCard weapon) {
        String title = weapon.getTitle();
        return title != null && (PRIMITIVE_WEAPONS.contains(title) || title.contains("Electropole"));
    }

    private void onHit(SwccgGame game, HitResult hit) {
        PhysicalCard weapon = hit.getHitByCard();
        if (weapon == null || weapon.getOwner() == null || hit.getHitByPermanentWeapon() != null || hit.getCardHit() == null)
            return;
        if (LEIAS_WEAPONS.contains(weapon.getTitle()))
            give(weapon.getOwner(), SAVE_OUR_SKINS, hit.getCardHit().getTitle());
    }

    private void onLost(SwccgGame game, LostCardFromTableResult lost) {
        PhysicalCard card = lost.getCard();
        PhysicalCard source = lost.getSourceCard();
        if (card == null || card.getOwner() == null || source == null)
            return;
        // Gall: "once per battle you may choose a target just 'hit' by a blaster or rifle ... to be lost" (the card checks the hit).
        if (Title.Gall.equals(source.getTitle()) && Filters.character.accepts(game, card) && lost.getPerformingPlayerId() != null)
            give(lost.getPerformingPlayerId(), GALL_GARRISON, card.getTitle());
        // Friendly Fire / Collateral Damage (and their Alter combos).
        if (source.getOwner() != null && !source.getOwner().equals(card.getOwner()) && Filters.character.accepts(game, card)
                && (hasTitle(source, Set.of(Title.Friendly_Fire, Title.Collateral_Damage))))
            give(source.getOwner(), ACCIDENT, card.getTitle());
        // The Virtual Leia's Sporting Blaster makes its target lost without a 'hit'.
        WeaponFiringState firing = game.getGameState().getWeaponFiringState();
        PhysicalCard weapon = firing != null ? firing.getCardFiring() : null;
        if (weapon != null && weapon.getOwner() != null && LEIAS_WEAPONS.contains(weapon.getTitle()) && firing.getTargets() != null
                && firing.getTargets().contains(card))
            give(weapon.getOwner(), SAVE_OUR_SKINS, card.getTitle());
    }

    private static String weaponTitle(SwccgGame game, PhysicalCard target) {
        WeaponFiringState firing = game.getGameState().getWeaponFiringState();
        PhysicalCard weapon = firing != null ? firing.getCardFiring() : null;
        return weapon != null ? weapon.getTitle() : target.getTitle();
    }

    // ---- Battles --------------------------------------------------------------------------------------------------

    private void onBattleEnded(SwccgGame game, BattleEndedResult ended) {
        BattleState state = ended.getBattleState();
        Set<String> meditated = new HashSet<>(_meditated);
        Map<String, Set<Integer>> firers = new HashMap<>(_primitiveFirers);
        _meditated.clear();
        _primitiveFirers.clear();
        if (state == null || state.isCanceled())
            return;
        String winner = state.isWinner(game.getDarkPlayer()) ? game.getDarkPlayer()
                : (state.isWinner(game.getLightPlayer()) ? game.getLightPlayer() : null);
        if (winner == null)
            return;
        PhysicalCard location = state.getBattleLocation();
        String where = location != null ? location.getTitle() : null;
        if (meditated.contains(winner))
            give(winner, I_HAVE_FELT_HIM, where);
        Set<Integer> fired = firers.get(winner);
        if (fired != null && fired.size() >= 2)
            give(winner, HOKEY_RELIGIONS, where);
        if (!given(winner, IM_A_PILOT))
            checkImAPilot(game, state, winner);
    }

    /** I'm A Pilot, You Know: a won battle in which your character with Ellorrs Madak or Baniss Keeg pilots a participant. */
    private void checkImAPilot(SwccgGame game, BattleState state, String winner) {
        Collection<PhysicalCard> cards = state.getCardsParticipatingWhenResultDetermined(winner);
        if (cards == null || cards.isEmpty())
            cards = state.getCardsParticipating(winner);
        if (cards == null)
            return;
        Collection<PhysicalCard> pilots = Filters.filterActive(game, null,
                Filters.and(Filters.owner(winner), Filters.character, Filters.hasAttached(PILOT_EFFECT)));
        if (pilots.isEmpty())
            return;
        for (PhysicalCard craft : cards) {
            if (craft == null || !Filters.or(Filters.starship, Filters.vehicle).accepts(game, craft))
                continue;
            for (PhysicalCard pilot : pilots) {
                if (Filters.hasPiloting(pilot).accepts(game, craft)) {
                    give(winner, IM_A_PILOT, pilot.getTitle() + " in " + craft.getTitle());
                    return;
                }
            }
        }
    }

    // ---- Helpers --------------------------------------------------------------------------------------------------

    private static boolean hasTitle(PhysicalCard card, Set<String> titles) {
        if (card.getTitles() != null) {
            for (String title : card.getTitles()) {
                if (titles.contains(title))
                    return true;
            }
        }
        return titles.contains(card.getTitle());
    }

    private boolean given(String player, String id) {
        return _given.contains(player + '\0' + id);
    }

    private void give(String player, String id, String detail) {
        if (player != null && _given.add(player + '\0' + id))
            _earn.earn(player, id, detail);
    }
}
