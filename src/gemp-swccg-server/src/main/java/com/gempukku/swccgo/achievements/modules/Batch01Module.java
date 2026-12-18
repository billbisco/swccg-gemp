package com.gempukku.swccgo.achievements.modules;

import com.gempukku.swccgo.achievements.BattleAchievementWatcher;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.BattleState;
import com.gempukku.swccgo.logic.timing.AchievementListener;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.results.BattleEndedResult;
import com.gempukku.swccgo.logic.timing.results.LostCardFromTableResult;
import com.gempukku.swccgo.logic.timing.results.MovedResult;
import com.gempukku.swccgo.logic.timing.results.PlayCardResult;
import com.gempukku.swccgo.logic.timing.results.VehicleCrashedResult;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/**
 * Batch b01 (characters-and-factions): musicians and the Max Rebo Band, Ewoks, Gungans. swccg-guild/work#1678.
 * <p>
 * Board rows (3 musicians at a site, 4 Ewoks on Endor, ...) are checked only when a card is deployed or a move
 * completes, and only for the owners of the cards involved. Every row is earned at most once per player per game.
 */
public final class Batch01Module implements AchievementListener {
    static final String LAPTI_NEK = "lapti-nek";
    static final String JEDI_ROCKS = "jedi-rocks";
    static final String MAD_ABOUT_ME = "mad-about-me";
    static final String MODAL_NODES = "the-modal-nodes";
    static final String CANTINA_BAND = "cantina-band";
    static final String GALACTIC_DANCE = "galactic-dance";
    static final String JAM_SESSION = "jam-session";
    static final String CHARMING = "charming-to-the-last";
    static final String GUEST_LIST = "not-on-the-guest-list";
    static final String WE_DONT_SERVE = "we-dont-serve-their-kind-here";
    static final String LAST_CALL = "last-call";
    static final String PART_OF_THE_TRIBE = "part-of-the-tribe";
    static final String YUB_NUB = "yub-nub";
    static final String FURBALL = "not-bad-for-a-little-furball";
    static final String SHORT_HELP = "short-help-is-better-than-no-help";
    static final String GRAND_ARMY = "wesa-gotta-grand-army";
    static final String NO_DIEN = "gungans-no-dien-without-a-fight";
    static final String EXSQUEEZE_ME = "exsqueeze-me";
    static final String ENERGY_SHIELD = "energy-shield";

    private static final Set<String> BOARD_ROWS = Set.of(LAPTI_NEK, JEDI_ROCKS, MAD_ABOUT_ME, PART_OF_THE_TRIBE, GRAND_ARMY, ENERGY_SHIELD);
    private static final Set<String> BAND_LEADERS = Set.of("Max Rebo", "Greeata");
    private static final Set<String> DRAIN_CANCEL_GRANTERS = Set.of("Max Rebo", "Sy Snootles");
    private static final Set<String> WAGER_BITH = Set.of("Figrin D'an", "Barquin D'an");
    private static final Set<String> EWOK_VEHICLE_CARDS = Set.of("Ewok Log Jam", "Ewok And Roll", "Ewok Catapult");
    private static final String WUHER = "Wuher";

    private final BattleAchievementWatcher.Earn _earn;
    /** playerId + "#" + achievement id, for every row already given this game. */
    private final Set<String> _given = new HashSet<String>();

    public Batch01Module(BattleAchievementWatcher.Earn earn) {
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
        else if (result instanceof BattleEndedResult ended)
            onBattleEnded(game, ended);
        else if (result instanceof LostCardFromTableResult lost)
            onLost(game, lost);
        else if (result instanceof VehicleCrashedResult crashed)
            onCrashed(crashed);
    }

    @Override
    public void onCardFact(SwccgGame game, String playerId, String factId, PhysicalCard card) {
        if (playerId == null || card == null || factId == null)
            return;
        switch (factId) {
            case "drain-canceled-by":
                // Max Rebo (Bith Shuffle) or Sy Snootles (Ommni Box) let the canceling player's Interrupt cancel the drain.
                if (DRAIN_CANCEL_GRANTERS.contains(card.getTitle()) && playerId.equals(card.getOwner()))
                    give(playerId, GALACTIC_DANCE, card.getTitle());
                break;
            case "wager-win-by":
                if (WAGER_BITH.contains(card.getTitle()) && otherBithAtSameSite(game, card) >= 2)
                    give(playerId, MODAL_NODES, card.getTitle());
                break;
            case "jam":
                if (!playerId.equals(card.getOwner()))
                    give(playerId, JAM_SESSION, card.getTitle());
                break;
            case "charm":
                if (!playerId.equals(card.getOwner()))
                    give(playerId, CHARMING, card.getTitle());
                break;
            case "bouncer":
                if (!playerId.equals(card.getOwner()))
                    give(playerId, GUEST_LIST, card.getTitle());
                break;
            case "ewok-rescue":
                give(playerId, SHORT_HELP, card.getTitle());
                break;
            case "gungan-destiny":
                give(playerId, EXSQUEEZE_ME, card.getTitle());
                break;
            default:
                break;
        }
    }

    private void onBattleEnded(SwccgGame game, BattleEndedResult ended) {
        BattleState state = ended.getBattleState();
        if (state == null || state.isCanceled())
            return;
        String winner = state.isWinner(game.getDarkPlayer()) ? game.getDarkPlayer()
                : (state.isWinner(game.getLightPlayer()) ? game.getLightPlayer() : null);
        if (winner == null)
            return;
        Collection<PhysicalCard> cards = state.getCardsParticipatingWhenResultDetermined(winner);
        if (cards == null || cards.isEmpty())
            cards = state.getCardsParticipating(winner);
        if (cards == null)
            return;
        int characters = 0;
        boolean allMusicians = true;
        boolean allEwoks = true;
        boolean allGungans = true;
        for (PhysicalCard card : cards) {
            if (card == null || !Filters.character.accepts(game, card))
                continue;
            characters++;
            allMusicians &= Filters.musician.accepts(game, card);
            allEwoks &= Filters.Ewok.accepts(game, card);
            allGungans &= Filters.Gungan.accepts(game, card);
        }
        if (characters == 0)
            return;
        if (allMusicians)
            give(winner, CANTINA_BAND, null);
        if (allEwoks)
            give(winner, YUB_NUB, null);
        if (allGungans)
            give(winner, NO_DIEN, null);
    }

    private void onLost(SwccgGame game, LostCardFromTableResult lost) {
        PhysicalCard card = lost.getCard();
        PhysicalCard source = lost.getSourceCard();
        if (card == null || source == null || card.getOwner() == null || source.getOwner() == null
                || card.getOwner().equals(source.getOwner()))
            return;
        String title = source.getTitle();
        if (WUHER.equals(title) && (Filters.weapon.accepts(game, card) || Filters.droid.accepts(game, card))) {
            give(source.getOwner(), WE_DONT_SERVE, card.getTitle());
            give(card.getOwner(), LAST_CALL, card.getTitle());
        }
        else if (EWOK_VEHICLE_CARDS.contains(title) && Filters.vehicle.accepts(game, card))
            give(source.getOwner(), FURBALL, card.getTitle());
    }

    private void onCrashed(VehicleCrashedResult crashed) {
        PhysicalCard vehicle = crashed.getVehicleCrashed();
        PhysicalCard by = crashed.getCrashedByCard();
        if (vehicle == null || by == null || by.getOwner() == null || by.getOwner().equals(vehicle.getOwner()))
            return;
        if (EWOK_VEHICLE_CARDS.contains(by.getTitle()))
            give(by.getOwner(), FURBALL, vehicle.getTitle());
    }

    /** Board rows for one player, after one of their cards deployed or moved. */
    private void checkBoard(SwccgGame game, String player) {
        if (player == null || game.getGameState() == null || game.getModifiersQuerying() == null || allGiven(player))
            return;
        Map<PhysicalCard, Integer> musiciansAt = new HashMap<PhysicalCard, Integer>();
        Map<PhysicalCard, Integer> bithAt = new HashMap<PhysicalCard, Integer>();
        Set<PhysicalCard> leadersAt = new HashSet<PhysicalCard>();
        int ewoksOnEndor = 0;
        int gungans = 0;
        for (PhysicalCard card : Filters.filterActive(game, null, Filters.and(Filters.your(player), Filters.character))) {
            PhysicalCard site = siteOf(game, card);
            boolean musician = Filters.musician.accepts(game, card);
            if (site != null && musician) {
                musiciansAt.merge(site, 1, Integer::sum);
                if (BAND_LEADERS.contains(card.getTitle()))
                    leadersAt.add(site);
            }
            if (site != null && Filters.Bith.accepts(game, card))
                bithAt.merge(site, 1, Integer::sum);
            if (Filters.Ewok.accepts(game, card)) {
                PhysicalCard location = game.getModifiersQuerying().getLocationThatCardIsAt(game.getGameState(), card);
                if (location != null && Filters.Endor_location.accepts(game, location))
                    ewoksOnEndor++;
            }
            if (Filters.Gungan.accepts(game, card))
                gungans++;
        }
        for (Map.Entry<PhysicalCard, Integer> entry : musiciansAt.entrySet()) {
            if (entry.getValue() >= 3)
                give(player, LAPTI_NEK, entry.getKey().getTitle());
            // Max Rebo or Greeata plus 4 or more other musicians: 5 musicians there, one of them a band leader.
            if (entry.getValue() >= 5 && leadersAt.contains(entry.getKey()) && Filters.Audience_Chamber.accepts(game, entry.getKey()))
                give(player, JEDI_ROCKS, entry.getKey().getTitle());
        }
        for (Map.Entry<PhysicalCard, Integer> entry : bithAt.entrySet()) {
            if (entry.getValue() >= 3)
                give(player, MAD_ABOUT_ME, entry.getKey().getTitle());
        }
        if (ewoksOnEndor >= 4)
            give(player, PART_OF_THE_TRIBE, null);
        if (gungans >= 4)
            give(player, GRAND_ARMY, null);
        if (!_given.contains(player + "#" + ENERGY_SHIELD) && fambaaCarriesTwoAtShield(game, player))
            give(player, ENERGY_SHIELD, null);
    }

    /** Only characters, vehicles (a Fambaa with riders) and Gungan Energy Shield change the board rows. */
    private static boolean boardCard(SwccgGame game, PhysicalCard card) {
        return card != null && card.getOwner() != null
                && (Filters.character.accepts(game, card) || Filters.vehicle.accepts(game, card) || Filters.Gungan_Energy_Shield.accepts(game, card));
    }

    /** Your Fambaa with 2 or more characters aboard, at the site of your Gungan Energy Shield. */
    private static boolean fambaaCarriesTwoAtShield(SwccgGame game, String player) {
        for (PhysicalCard shield : Filters.filterActive(game, null, Filters.and(Filters.your(player), Filters.Gungan_Energy_Shield))) {
            PhysicalCard site = siteOf(game, shield);
            if (site == null)
                continue;
            Filter fambaaHere = Filters.and(Filters.your(player), Filters.Fambaa, Filters.vehicle, Filters.at(site));
            for (PhysicalCard fambaa : Filters.filterActive(game, null, fambaaHere)) {
                if (Filters.countActive(game, null, Filters.and(Filters.character, Filters.aboard(fambaa))) >= 2)
                    return true;
            }
        }
        return false;
    }

    /** Bith other than the wagering card at its site, whoever owns them. */
    private static int otherBithAtSameSite(SwccgGame game, PhysicalCard bith) {
        PhysicalCard site = siteOf(game, bith);
        if (site == null)
            return 0;
        int count = 0;
        for (PhysicalCard card : Filters.filterActive(game, null, Filters.and(Filters.Bith, Filters.character, Filters.other(bith)))) {
            if (siteOf(game, card) == site)
                count++;
        }
        return count;
    }

    private static PhysicalCard siteOf(SwccgGame game, PhysicalCard card) {
        PhysicalCard location = game.getModifiersQuerying().getLocationThatCardIsAt(game.getGameState(), card);
        return location != null && Filters.site.accepts(game, location) ? location : null;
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
