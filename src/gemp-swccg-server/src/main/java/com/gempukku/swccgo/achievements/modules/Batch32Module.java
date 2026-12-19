package com.gempukku.swccgo.achievements.modules;

import com.gempukku.swccgo.achievements.BattleAchievementWatcher;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.BattleState;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.timing.AchievementListener;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.results.BattleEndedResult;
import com.gempukku.swccgo.logic.timing.results.BattleInitiatedResult;
import com.gempukku.swccgo.logic.timing.results.CaptureCharacterResult;
import com.gempukku.swccgo.logic.timing.results.DeliveredCaptiveToPrisonResult;
import com.gempukku.swccgo.logic.timing.results.FiredWeaponResult;
import com.gempukku.swccgo.logic.timing.results.HitResult;
import com.gempukku.swccgo.logic.timing.results.LostCardFromTableResult;
import com.gempukku.swccgo.logic.timing.results.PlayCardResult;
import com.gempukku.swccgo.logic.timing.results.ReleaseCaptiveResult;
import com.gempukku.swccgo.logic.timing.results.TransferredDeviceOrWeaponResult;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Batch 32 (swccg-guild/work#1721): hidden weapons and capturing, and devices not yet featured (sections 2 and 5 of
 * achievement-tests/proposals/pass3-weapons-devices-pilots.md). Rows are in catalog-b32.json. Every row is earned at
 * most once per player per game.
 */
public final class Batch32Module implements AchievementListener {
    static final String AS_YOU_WISH = "as-you-wish";
    static final String EXECUTOR = "concentrate-all-fire-on-that-super-star-destroyer";
    static final String MODIFIED = "modified-for-battle";
    static final String WATCH_YOURSELF = "watch-yourself";
    static final String ALIVE = "i-want-them-alive";
    static final String BINDERS = "bring-me-solo-and-the-wookiee";
    static final String DUNGEON = "into-the-dungeon";
    static final String CUT_LOOSE = "cut-them-loose";
    static final String MERCENARY = "your-friend-is-quite-a-mercenary";
    static final String FULLY_CHARGED = "fully-charged";
    static final String POWER_DROID = "ambulatory-power-generator";
    static final String GENERATORS = "defending-the-power-generators";
    static final String TRENCHES = "firing-from-the-trenches";
    static final String HOLOCAM = "the-eyes-of-the-empire";
    static final String BOUSHH = "boushhs-disguise";
    static final String JOURNAL = "bens-journal";

    private static final String LIGHT_REPEATING = "Light Repeating Blaster Rifle";
    private static final String ARTILLERY_REMOTE = "Artillery Remote";
    private static final String MERCENARY_ARMOR = "Mercenary Armor";

    private final BattleAchievementWatcher.Earn _earn;
    /** player + '\0' + achievement id: each row is earned once per player per game. */
    private final Set<String> _given = new HashSet<>();
    /** Weapons (permanent card id) deployed during the current battle: Watch Yourself. */
    private final Set<Integer> _deployedThisBattle = new HashSet<>();
    /** Players whose Observation Holocam added power in the current battle. */
    private final Set<String> _holocamThisBattle = new HashSet<>();
    /** Captive (permanent card id) -> player whose Arc Welder or 8D8 is releasing it. */
    private final Map<Integer, String> _droidReleases = new HashMap<>();

    public Batch32Module(BattleAchievementWatcher.Earn earn) {
        _earn = earn;
    }

    @Override
    public void onEffectResult(SwccgGame game, EffectResult result) {
        if (result instanceof HitResult hit)
            onHit(game, hit);
        else if (result instanceof FiredWeaponResult fired)
            onFired(fired);
        else if (result instanceof CaptureCharacterResult captured)
            onCaptured(game, captured);
        else if (result instanceof LostCardFromTableResult lost)
            onLost(game, lost);
        else if (result instanceof DeliveredCaptiveToPrisonResult delivered)
            onDelivered(delivered);
        else if (result instanceof ReleaseCaptiveResult released)
            onReleased(released);
        else if (result instanceof PlayCardResult played)
            onPlayed(game, played);
        else if (result instanceof TransferredDeviceOrWeaponResult transferred)
            onDeviceMoved(game, transferred.getDeviceOrWeapon());
        else if (result instanceof BattleEndedResult ended)
            onBattleEnded(game, ended);
        else if (result instanceof BattleInitiatedResult) {
            // A new battle: nothing from an earlier one carries over (in case its end was never reported).
            _deployedThisBattle.clear();
            _holocamThisBattle.clear();
        }
    }

    @Override
    public void onCardFact(SwccgGame game, String playerId, String factId, PhysicalCard card) {
        if (playerId == null || factId == null)
            return;
        switch (factId) {
            case "droid-release":
                if (card != null)
                    _droidReleases.put(card.getPermanentCardId(), playerId);
                break;
            case "observation-holocam-power":
                _holocamThisBattle.add(playerId);
                break;
            case "obi-wans-journal-cancel":
                give(playerId, JOURNAL, null);
                break;
            default:
                break;
        }
    }

    // ---- Weapons hitting -----------------------------------------------------------------------------------------

    private void onHit(SwccgGame game, HitResult hit) {
        PhysicalCard target = hit.getCardHit();
        PhysicalCard weapon = hit.getHitByCard();
        if (target == null || weapon == null || weapon.getOwner() == null)
            return;
        String owner = weapon.getOwner();
        boolean permanent = hit.getHitByPermanentWeapon() != null;
        if (Filters.Executor.accepts(game, target) && target.getOwner() != null && !owner.equals(target.getOwner()))
            give(owner, EXECUTOR, target.getTitle());
        if (permanent || !Filters.weapon.accepts(game, weapon))
            return;
        GameState gameState = game.getGameState();
        boolean artillery = Filters.artillery_weapon.accepts(game, weapon);
        PhysicalCard firing = hit.getCardFiringWeapon();
        // Fully Charged: the warrior firing carries a Portable Fusion Generator.
        if ((artillery || Filters.blaster_rifle.accepts(game, weapon)) && firing != null
                && Filters.hasAttached(Filters.Portable_Fusion_Generator).accepts(game, firing))
            give(owner, FULLY_CHARGED, weapon.getTitle());
        // Ambulatory Power Generator: the same test GEMP uses to power artillery and the Light Repeating Blaster Rifle.
        if ((artillery || LIGHT_REPEATING.equals(weapon.getTitle()))
                && Filters.presentWith(null, Filters.and(Filters.owner(owner), Filters.power_droid)).accepts(game, weapon))
            give(owner, POWER_DROID, weapon.getTitle());
        if (!artillery)
            return;
        PhysicalCard weaponAt = game.getModifiersQuerying().getLocationThatCardIsAt(gameState, weapon);
        // Defending The Power Generators: only the Light Side text of the site powers artillery there.
        if (owner.equals(game.getLightPlayer()) && weaponAt != null && Filters.Main_Power_Generators.accepts(game, weaponAt))
            give(owner, GENERATORS, weapon.getTitle());
        // Firing From The Trenches: the warrior with Artillery Remote is not at the weapon's site.
        if (firing != null && Filters.hasAttached(Filters.title(ARTILLERY_REMOTE)).accepts(game, firing)) {
            PhysicalCard firingAt = game.getModifiersQuerying().getLocationThatCardIsAt(gameState, firing);
            if (firingAt != null && weaponAt != null && firingAt.getCardId() != weaponAt.getCardId())
                give(owner, TRENCHES, weapon.getTitle());
        }
    }

    /** Watch Yourself: a weapon deployed during this battle fires in it. */
    private void onFired(FiredWeaponResult fired) {
        PhysicalCard weapon = fired.getWeaponCardFired();
        if (weapon == null || weapon.getOwner() == null || _deployedThisBattle.isEmpty())
            return;
        if (_deployedThisBattle.contains(weapon.getPermanentCardId()))
            give(weapon.getOwner(), WATCH_YOURSELF, weapon.getTitle());
    }

    // ---- Captives ------------------------------------------------------------------------------------------------

    private void onCaptured(SwccgGame game, CaptureCharacterResult captured) {
        PhysicalCard character = captured.getCapturedCard();
        PhysicalCard source = captured.getSourceCard();
        if (character == null || character.getOwner() == null)
            return;
        PhysicalCard escort = captured.getSeizedBy();
        if (escort != null && escort.getOwner() != null && !escort.getOwner().equals(character.getOwner())
                && Filters.hasAttached(Filters.Binders).accepts(game, escort)
                && game.getGameState().getCaptivesOfEscort(escort).size() >= 2)
            give(escort.getOwner(), BINDERS, escort.getTitle());
        if (source == null || source.getOwner() == null || source.getOwner().equals(character.getOwner()) || source.getTitle() == null)
            return;
        String owner = source.getOwner();
        String title = source.getTitle();
        if (title.startsWith("Hidden Weapons"))
            give(owner, AS_YOU_WISH, character.getTitle());
        // We Have A Prisoner's other option (characters aboard a captured starship) is not 'instead of lost or
        // forfeited'; only captures during a battle count.
        if ((title.contains("We Have A Prisoner") || title.contains("All Wrapped Up")) && game.getGameState().isDuringBattle())
            give(owner, ALIVE, character.getTitle());
        if (title.contains("Oo-ta Goo-ta"))
            give(owner, MERCENARY, character.getTitle());
    }

    /** Quite A Mercenary: Elis Helrot and the characters it just transported are lost. */
    private void onLost(SwccgGame game, LostCardFromTableResult lost) {
        PhysicalCard card = lost.getCard();
        PhysicalCard source = lost.getSourceCard();
        if (card == null || source == null || source.getTitle() == null || !source.getTitle().contains("Quite A Mercenary"))
            return;
        if (source.getOwner() != null && card.getOwner() != null && !source.getOwner().equals(card.getOwner())
                && Filters.character.accepts(game, card))
            give(source.getOwner(), MERCENARY, card.getTitle());
    }

    private void onDelivered(DeliveredCaptiveToPrisonResult delivered) {
        PhysicalCard escort = delivered.getEscort();
        PhysicalCard captive = delivered.getCaptive();
        String player = escort != null ? escort.getOwner() : delivered.getPerformingPlayerId();
        if (player != null)
            give(player, DUNGEON, captive == null ? null : captive.getTitle());
    }

    private void onReleased(ReleaseCaptiveResult released) {
        PhysicalCard captive = released.getCaptiveReleased();
        if (captive == null || _droidReleases.isEmpty())
            return;
        String player = _droidReleases.remove(captive.getPermanentCardId());
        if (player != null)
            give(player, CUT_LOOSE, captive.getTitle());
    }

    // ---- Deploys: weapons during a battle, starship devices --------------------------------------------------------

    private void onPlayed(SwccgGame game, PlayCardResult played) {
        PhysicalCard card = played.getPlayedCard();
        if (card == null || card.getOwner() == null || !played.isDeployed())
            return;
        if (Filters.weapon.accepts(game, card) && game.getGameState().isDuringBattle())
            _deployedThisBattle.add(card.getPermanentCardId());
        if (Filters.device.accepts(game, card))
            onDeviceMoved(game, card);
    }

    /** A device was deployed or transferred: if it is on a starship, count the owner's devices on all their starships. */
    private void onDeviceMoved(SwccgGame game, PhysicalCard device) {
        if (device == null || device.getOwner() == null || !Filters.device.accepts(game, device))
            return;
        String owner = device.getOwner();
        PhysicalCard on = device.getAttachedTo();
        if (on == null || !Filters.starship.accepts(game, on) || _given.contains(owner + "\0" + MODIFIED))
            return;
        GameState gameState = game.getGameState();
        int devices = 0;
        for (PhysicalCard starship : gameState.getCardsInPlay()) {
            if (!owner.equals(starship.getOwner()) || !Filters.starship.accepts(game, starship))
                continue;
            for (PhysicalCard attached : gameState.getAttachedCards(starship)) {
                if (owner.equals(attached.getOwner()) && Filters.device.accepts(game, attached))
                    devices++;
            }
        }
        if (devices >= 3)
            give(owner, MODIFIED, String.valueOf(devices));
    }

    // ---- Battles ---------------------------------------------------------------------------------------------------

    private void onBattleEnded(SwccgGame game, BattleEndedResult ended) {
        Set<String> holocam = new HashSet<>(_holocamThisBattle);
        _holocamThisBattle.clear();
        _deployedThisBattle.clear();
        BattleState state = ended.getBattleState();
        if (state == null || state.isCanceled())
            return;
        String winner = state.isWinner(game.getDarkPlayer()) ? game.getDarkPlayer()
                : (state.isWinner(game.getLightPlayer()) ? game.getLightPlayer() : null);
        if (winner == null)
            return;
        if (holocam.contains(winner))
            give(winner, HOLOCAM, null);
        Collection<PhysicalCard> cards = state.getCardsParticipatingWhenResultDetermined(winner);
        if (cards == null || cards.isEmpty())
            cards = state.getCardsParticipating(winner);
        if (cards == null)
            return;
        for (PhysicalCard card : cards) {
            if (card != null && winner.equals(card.getOwner()) && Filters.Rebel.accepts(game, card)
                    && wears(game, card, MERCENARY_ARMOR)) {
                give(winner, BOUSHH, card.getTitle());
                return;
            }
        }
    }

    /**
     * The card has a card of this title attached. Read from the table rather than with Filters.hasAttached: in GEMP today
     * hasAttached does not find Mercenary Armor on its wearer (and the armor's power +3 does not apply either).
     */
    private static boolean wears(SwccgGame game, PhysicalCard card, String title) {
        for (PhysicalCard attached : game.getGameState().getAttachedCards(card)) {
            if (title.equals(attached.getTitle()))
                return true;
        }
        return false;
    }

    private void give(String player, String achievementId, String detail) {
        if (player != null && _given.add(player + "\0" + achievementId))
            _earn.earn(player, achievementId, detail);
    }
}
