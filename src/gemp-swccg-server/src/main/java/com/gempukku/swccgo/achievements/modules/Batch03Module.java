package com.gempukku.swccgo.achievements.modules;

import com.gempukku.swccgo.achievements.BattleAchievementWatcher;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.timing.AchievementListener;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.results.HitResult;
import com.gempukku.swccgo.logic.timing.results.MovedResult;
import com.gempukku.swccgo.logic.timing.results.PlayCardResult;
import com.gempukku.swccgo.logic.timing.results.StolenResult;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Batch b03 (characters-and-factions): Jabba's court and the Audience Chamber, first half (Favor Of The Court to
 * Poison Stinger). swccg-guild/work#1680.
 * <p>
 * The leader rows (a leader at the Audience Chamber with 2 or more others of its group on table) and Favor Of The
 * Court are checked only when one of the player's characters (or a Sai'torr Kal Fas) is deployed or finishes a
 * move, and only for that card's owner. Every row is earned at most once per player per game.
 */
public final class Batch03Module implements AchievementListener {
    static final String FAVOR_OF_THE_COURT = "favor-of-the-court";
    static final String JURI_JUICE = "juri-juice";
    static final String DANGEROUS_PREDATOR = "dangerous-predator";
    static final String FROM_BYSS = "from-byss";
    static final String GUN_RUNNERS = "gun-runners";
    static final String LADY_VALARIAN = "in-league-with-lady-valarian";
    static final String WHINERS = "regarded-as-whiners";
    static final String RAID_INSTIGATOR = "raid-instigator";
    static final String SUCCESS_OF_BOSSK = "the-success-of-bossk";
    static final String COMBAT_EXPERT = "combat-expert";
    static final String MYSTERIOUS = "mysterious-and-secretive";
    static final String REBEL_COURIER = "rebel-courier";
    static final String HATES_HER_JOB = "hates-her-job";
    static final String JIZZ_WAILER = "lead-jizz-wailer";
    static final String PAID_BY_JABBA = "paid-very-well-by-jabba";
    static final String STAND_GUARD = "stand-guard-at-the-entrance";
    static final String SYCOPHANT = "notorious-sycophant";
    static final String SPICE_TRADER = "spice-trader";
    static final String STICKY_FINGERS = "sticky-fingers";
    private static final String RETRACTABLE_ARM = "Retractable Arm";
    static final String POISON_STINGER = "poison-stinger";

    /**
     * A leader whose game text boosts a group while at the Audience Chamber. {@code id} is its own row in this batch,
     * or null when its row is built elsewhere (it still counts for Favor Of The Court).
     */
    private record Court(String id, Filter leader, Filter group) {
    }

    private static final List<Court> COURTS = List.of(
            new Court(JURI_JUICE, Filters.Kabe, Filters.species(Species.CHADRAFAN)),
            new Court(DANGEROUS_PREDATOR, Filters.Dice_Ibegon, Filters.species(Species.FLORN_LAMPROID)),
            new Court(FROM_BYSS, Filters.Myo, Filters.species(Species.ABYSSIN)),
            new Court(GUN_RUNNERS, Filters.Ephant_Mon, Filters.species(Species.CHEVIN)),
            new Court(LADY_VALARIAN, Filters.title("J'Quille"), Filters.Whiphid),
            new Court(WHINERS, Filters.title("Pote Snitkin"), Filters.Skrilling),
            new Court(RAID_INSTIGATOR, Filters.Taym_Drengaren, Filters.Tusken_Raider),
            new Court(SUCCESS_OF_BOSSK, Filters.Bossk, Filters.Trandoshan),
            new Court(COMBAT_EXPERT, Filters.title("Garon Nas Tal"), Filters.or(Filters.Saurin, Filters.trainedBy(Filters.Saitorr_Kal_Fas))),
            new Court(MYSTERIOUS, Filters.title("Saelt-Marae"), Filters.Yarkora),
            new Court(REBEL_COURIER, Filters.title("Tanus Spijek"), Filters.Elom),
            new Court(HATES_HER_JOB, Filters.title("Shasa Tiel"), Filters.Ishi_Tib),
            new Court(JIZZ_WAILER, Filters.title("Droopy McCool"), Filters.Kitonak),
            new Court(PAID_BY_JABBA, Filters.title("Geezum"), Filters.Snivvian),
            new Court(STAND_GUARD, Filters.title("Ortugg"), Filters.Gamorrean),
            new Court(SYCOPHANT, Filters.title("Beedo"), Filters.Rodian),
            new Court(SPICE_TRADER, Filters.title("Palejo Reshad"), Filters.Corellian),
            // Leaders whose own rows are in other batches: they count for Favor Of The Court only.
            new Court(null, Filters.Momaw_Nadon, Filters.species(Species.ITHORIAN)),
            new Court(null, Filters.Ponda_Baba, Filters.species(Species.AQUALISH)),
            new Court(null, Filters.Ardon_Crell, Filters.title("Moisture Farmer")),
            new Court(null, Filters.Kalit, Filters.Jawa),
            new Court(null, Filters.Wittin, Filters.Jawa),
            new Court(null, Filters.title("Max Rebo"), Filters.musician),
            new Court(null, Filters.title("Greeata"), Filters.musician));

    private static final Set<String> BOARD_ROWS;
    static {
        Set<String> rows = new HashSet<String>();
        rows.add(FAVOR_OF_THE_COURT);
        for (Court court : COURTS) {
            if (court.id() != null)
                rows.add(court.id());
        }
        BOARD_ROWS = rows;
    }

    private final BattleAchievementWatcher.Earn _earn;
    /** playerId + "#" + achievement id, for every row already given this game. */
    private final Set<String> _given = new HashSet<String>();

    public Batch03Module(BattleAchievementWatcher.Earn earn) {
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
        else if (result instanceof StolenResult stolen)
            onStolen(game, stolen);
        else if (result instanceof HitResult hit)
            onHit(game, hit);
    }

    @Override
    public void onCardFact(SwccgGame game, String playerId, String factId, PhysicalCard card) {
        // Chadra-Fan 'steals' a character weapon from the opponent's hand into its owner's hand.
        if ("steal-by".equals(factId) && playerId != null && card != null && playerId.equals(card.getOwner())
                && "Chadra-Fan".equals(card.getTitle()))
            give(playerId, STICKY_FINGERS, card.getTitle());
    }

    /**
     * Kabe 'steals' a weapon or device at his site and holds it himself, or an R-unit droid carrying its owner's
     * Retractable Arm 'steals' one present with it (the Arm attaches the stolen card to the droid).
     */
    private void onStolen(SwccgGame game, StolenResult stolen) {
        PhysicalCard card = stolen.getStolenCard();
        String thief = stolen.getPerformingPlayerId();
        // A stolen card's owner is already the thief here; the card it was taken from tells whose it was.
        PhysicalCard from = stolen.getStolenFrom();
        if (card == null || thief == null || from == null || from.getOwner() == null || thief.equals(from.getOwner()))
            return;
        PhysicalCard holder = card.getAttachedTo();
        if (holder == null || !thief.equals(holder.getOwner())
                || !(Filters.weapon.accepts(game, card) || Filters.device.accepts(game, card)))
            return;
        if (Filters.Kabe.accepts(game, holder) || hasOwnRetractableArm(game, holder, thief))
            give(thief, STICKY_FINGERS, card.getTitle());
    }

    /** The R-unit droid holding the stolen card carries a Retractable Arm of the thief's. */
    private static boolean hasOwnRetractableArm(SwccgGame game, PhysicalCard droid, String thief) {
        if (!Filters.R_unit.accepts(game, droid))
            return false;
        for (PhysicalCard attached : game.getGameState().getAttachedCards(droid)) {
            if (RETRACTABLE_ARM.equals(attached.getTitle()) && thief.equals(attached.getOwner()))
                return true;
        }
        return false;
    }

    private void onHit(SwccgGame game, HitResult hit) {
        PhysicalCard by = hit.getHitByCard();
        PhysicalCard target = hit.getCardHit();
        if (by == null || target == null || by.getOwner() == null || by.getOwner().equals(target.getOwner()))
            return;
        if (Filters.Dice_Ibegon.accepts(game, by) && Filters.character.accepts(game, target))
            give(by.getOwner(), POISON_STINGER, target.getTitle());
    }

    /** Leader rows and Favor Of The Court for one player, after one of their characters deployed or moved. */
    private void checkBoard(SwccgGame game, String player) {
        if (player == null || game.getGameState() == null || game.getModifiersQuerying() == null || allGiven(player))
            return;
        Collection<PhysicalCard> characters = Filters.filterActive(game, null, Filters.and(Filters.your(player), Filters.character));
        List<PhysicalCard> atChamber = new ArrayList<PhysicalCard>();
        for (PhysicalCard card : characters) {
            PhysicalCard location = game.getModifiersQuerying().getLocationThatCardIsAt(game.getGameState(), card);
            if (location != null && Filters.Audience_Chamber.accepts(game, location))
                atChamber.add(card);
        }
        if (atChamber.isEmpty())
            return;
        int courts = 0;
        for (Court court : COURTS) {
            PhysicalCard leader = null;
            for (PhysicalCard card : atChamber) {
                if (court.leader().accepts(game, card)) {
                    leader = card;
                    break;
                }
            }
            if (leader == null)
                continue;
            int others = 0;
            for (PhysicalCard card : characters) {
                if (card != leader && court.group().accepts(game, card) && ++others >= 2)
                    break;
            }
            if (others >= 1)
                courts++;
            if (others >= 2 && court.id() != null)
                give(player, court.id(), leader.getTitle());
        }
        if (courts >= 3)
            give(player, FAVOR_OF_THE_COURT, null);
    }

    /** Only characters, and Sai'torr Kal Fas (it 'trains' a character for Combat Expert), change the board rows. */
    private static boolean boardCard(SwccgGame game, PhysicalCard card) {
        return card != null && card.getOwner() != null
                && (Filters.character.accepts(game, card) || Filters.Saitorr_Kal_Fas.accepts(game, card));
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
