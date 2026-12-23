package com.gempukku.swccgo.achievements.modules;

import com.gempukku.swccgo.achievements.BattleAchievementWatcher;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.BattleState;
import com.gempukku.swccgo.logic.timing.AchievementListener;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.results.BattleEndedResult;
import com.gempukku.swccgo.logic.timing.results.ForceDrainCompletedResult;
import com.gempukku.swccgo.logic.timing.results.LostForceResult;
import com.gempukku.swccgo.logic.timing.results.MovedResult;
import com.gempukku.swccgo.logic.timing.results.PlayCardResult;
import com.gempukku.swccgo.logic.timing.results.PutCardToHandFromOffTableResult;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

/**
 * Batch b25 (pass 3 species): Mon Calamari, Twi'lek, Gran, Klatooinian, H'nemthe, Toydarian (Watto), Quarren,
 * Pacithhip, Dresselian, Defel and Morseerian, Talz. swccg-guild/work#1714, proposals in
 * achievement-tests/proposals/pass3-species.md. Rows are in catalog-b25.json.
 * <p>
 * Board rows are checked only when one of the player's characters is deployed, and only for that card's owner.
 * The card-text rows come from report-only card facts (Oola, Bib Fortuna, Ree-Yees, M'iiyoom Onith, Watto's Chance
 * Cube, Bok Askol, Major Panno, Talz) or from the results the cards already emit. Every row is earned at most once per
 * player per game.
 */
public final class Batch25Module implements AchievementListener {
    static final String MON_CALAMARI_REFUGEES = "mon-calamari-refugees";
    static final String MORE_TIME = "weve-got-to-give-them-more-time";
    static final String DESPERATE_TO_ESCAPE = "desperate-to-escape";
    static final String DIE_WANNA_WANGA = "die-wanna-wanga";
    static final String JABBAS_MAJORDOMO = "jabbas-majordomo";
    static final String KINYEN = "kinyen";
    static final String FOND_OF_EXPLOSIONS = "fond-of-making-things-explode";
    static final String KLATOOINE = "klatooine";
    static final String BODYGUARD = "bodyguard";
    static final String NIGHTLILLY = "nightlilly";
    static final String STARFARING_EXPLORERS = "starfaring-explorers";
    static final String LOADED_CUBE = "loaded-cube";
    static final String SQUID_HEADS = "squid-heads";
    static final String EMBEZZLEMENT = "embezzlement";
    static final String WARRIOR_AFTER_ALL = "a-warrior-after-all";
    static final String COMBAT_THE_SUBJUGATION = "combat-the-subjugation";
    static final String STRIKE_LOGISTICS = "strike-logistics";
    static final String RESISTANCE_FIGHTERS = "resistance-fighters";
    static final String ALIEN_COMMUNITY = "mos-eisley-alien-community";
    static final String FRIEND_AND_PROTECTOR = "friend-and-protector";
    static final String MUFTAK_AND_KABE = "muftak-and-kabe";

    private static final String[] BOARD_ROWS = {MON_CALAMARI_REFUGEES, KINYEN, KLATOOINE, STARFARING_EXPLORERS,
            SQUID_HEADS, RESISTANCE_FIGHTERS, MUFTAK_AND_KABE};

    private static final Filter THANEESPI = Filters.title("First Officer Thaneespi");
    private static final Filter CHOKK = Filters.title("Chokk");
    private static final Filter ORRIMAARKO = Filters.title(Title.Orrimaarko);
    /** Resistance Fighters (Bill 21 Dec 2026): any Dresselian, so Orrimaarko and Major Panno count too. */
    private static final Filter DRESSELIAN = Filters.species(Species.DRESSELIAN);
    private static final Filter GRAN = Filters.species(Species.GRAN);
    private static final Filter KLATOOINIAN = Filters.species(Species.KLATOOINIAN);
    private static final Filter HNEMTHE = Filters.species(Species.HNEMTHE);
    private static final Filter QUARREN = Filters.species(Species.QUARREN);
    private static final Filter CHADRA_FAN = Filters.species(Species.CHADRAFAN);
    /** Bib Fortuna (either card: the Reflections III Bib has no leader keyword) or any other alien leader but Jabba. */
    /** Cards (permanent ids: a card from the Reserve Deck gets a new card id) whose deploy now in progress is for free or costs 0 Force (Jabba's Majordomo). */
    private final java.util.Set<Integer> _costNothing = new java.util.HashSet<>();
    private static final Filter NON_UNIQUE_ALIEN = Filters.and(Filters.non_unique, Filters.alien);
    private static final Set<String> ALIEN_COMMUNITY_SOURCES = Set.of(Title.Arleil, "Chall Bekan");

    private final BattleAchievementWatcher.Earn _earn;
    /** playerId + "#" + achievement id, for every row already given this game. */
    private final Set<String> _given = new HashSet<String>();

    public Batch25Module(BattleAchievementWatcher.Earn earn) {
        _earn = earn;
    }

    @Override
    public void onEffectResult(SwccgGame game, EffectResult result) {
        if (result instanceof PlayCardResult played) {
            PhysicalCard card = played.getPlayedCard();
            if (played.isDeployed() && card != null && card.getOwner() != null && Filters.character.accepts(game, card)) {
                checkBoard(game, card.getOwner());
                onCharacterDeployed(game, card);
                checkBodyguard(game, card);
            }
        }
        else if (result instanceof MovedResult moved && moved.isMoveComplete()) {
            for (PhysicalCard card : moved.getMovedCards())
                checkBodyguard(game, card);
        }
        else if (result instanceof BattleEndedResult ended)
            onBattleEnded(game, ended);
        else if (result instanceof ForceDrainCompletedResult drained)
            onForceDrained(game, drained);
        else if (result instanceof LostForceResult lost)
            onLostForce(game, lost);
        else if (result instanceof PutCardToHandFromOffTableResult toHand)
            onTakenIntoHand(game, toHand);
    }

    @Override
    public void onCardFact(SwccgGame game, String playerId, String factId, PhysicalCard card) {
        if (playerId == null || card == null || factId == null || !playerId.equals(card.getOwner()))
            return;
        switch (factId) {
            case "deploy-cost-start":
                _costNothing.remove(card.getPermanentCardId());
                break;
            case "deploy-for-free":
            case "deploy-cost-zero":
                _costNothing.add(card.getPermanentCardId());
                break;
            case "oola-dance":
                give(playerId, DESPERATE_TO_ESCAPE, null);
                break;
            case "bib-reactivate":
                give(playerId, DIE_WANNA_WANGA, null);
                break;
            case "ree-yees":
                give(playerId, FOND_OF_EXPLOSIONS, null);
                break;
            case "miiyoom":
                give(playerId, NIGHTLILLY, null);
                break;
            case "chance-cube-even":
                give(playerId, LOADED_CUBE, null);
                break;
            case "bok-askol-warrior":
                give(playerId, WARRIOR_AFTER_ALL, null);
                break;
            case "talz-protect":
                // The card is the restored character; it is the player's own (Talz's text only targets your characters).
                give(playerId, FRIEND_AND_PROTECTOR, card.getTitle());
                break;
            default:
                if (factId.startsWith("panno-activate|")) {
                    int amount = parse(factId.substring("panno-activate|".length()));
                    if (amount >= 4)
                        give(playerId, STRIKE_LOGISTICS, String.valueOf(amount));
                }
                break;
        }
    }

    /**
     * Jabba's Majordomo (Bill, 23 Dec 2026): your alien deploys for free, or for 0 Force after every reduction (Jabba,
     * Scum And Villainy, ...), to the location where your Jabba is. The engine reports "deploy-for-free" or
     * "deploy-cost-start" when the deploy cost is applied, and "deploy-cost-zero" when the Force cost comes to 0.
     */
    private void onCharacterDeployed(SwccgGame game, PhysicalCard card) {
        boolean costNothing = _costNothing.remove(card.getPermanentCardId());
        String player = card.getOwner();
        if (!costNothing || _given.contains(player + "#" + JABBAS_MAJORDOMO) || !Filters.alien.accepts(game, card)
                || Filters.Jabba.accepts(game, card))
            return;
        PhysicalCard location = game.getModifiersQuerying().getLocationThatCardIsAt(game.getGameState(), card);
        if (location == null)
            return;
        Collection<PhysicalCard> jabbas = Filters.filterActive(game, null,
                Filters.and(Filters.your(player), Filters.Jabba, Filters.at(location)));
        if (!jabbas.isEmpty())
            give(player, JABBAS_MAJORDOMO, card.getTitle());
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
        PhysicalCard location = state.getBattleLocation();
        if (location != null && Filters.system.accepts(game, location) && !_given.contains(winner + "#" + MORE_TIME)) {
            for (PhysicalCard ship : cards) {
                if (winner.equals(ship.getOwner()) && Filters.Star_Cruiser.accepts(game, ship) && thaneespiWithMonCalamari(game, winner, ship)) {
                    give(winner, MORE_TIME, ship.getTitle());
                    break;
                }
            }
        }
    }

    /**
     * Bodyguard (Bill 21 Dec 2026: no battle needed): the player's Chokk and one of their alien leaders are at the same
     * site. Checked when Chokk or an alien leader deploys or finishes a move.
     */
    private void checkBodyguard(SwccgGame game, PhysicalCard card) {
        String player = card == null ? null : card.getOwner();
        if (player == null || _given.contains(player + "#" + BODYGUARD) || !Filters.character.accepts(game, card))
            return;
        boolean isChokk = CHOKK.accepts(game, card);
        if (!isChokk && !Filters.alien_leader.accepts(game, card))
            return;
        PhysicalCard site = game.getModifiersQuerying().getLocationThatCardIsAt(game.getGameState(), card);
        if (site == null || !Filters.site.accepts(game, site))
            return;
        Filter partner = isChokk ? Filters.alien_leader : CHOKK;
        if (!Filters.filterActive(game, null, Filters.and(Filters.your(player), Filters.character, Filters.other(card), partner, Filters.at(site))).isEmpty())
            give(player, BODYGUARD, site.getTitle());
    }

    /** First Officer Thaneespi pilots {@code ship} (a Star Cruiser) with another Mon Calamari pilot aboard. */
    private static boolean thaneespiWithMonCalamari(SwccgGame game, String player, PhysicalCard ship) {
        for (PhysicalCard thaneespi : Filters.filterActive(game, null,
                Filters.and(Filters.your(player), THANEESPI, Filters.piloting(Filters.sameCardId(ship))))) {
            if (Filters.hasAboard(thaneespi, Filters.and(Filters.other(thaneespi), Filters.Mon_Calamari_character, Filters.pilot)).accepts(game, ship))
                return true;
        }
        return false;
    }

    /** Embezzlement: the drain is where Tessek's +1 applies (your non-unique alien there, your Tessek at the Audience Chamber). */
    private void onForceDrained(SwccgGame game, ForceDrainCompletedResult drained) {
        String player = drained.getPerformingPlayerId();
        PhysicalCard location = drained.getLocation();
        if (player == null || location == null || _given.contains(player + "#" + EMBEZZLEMENT))
            return;
        if (Filters.filterActive(game, null, Filters.and(Filters.your(player), Filters.Tessek, Filters.at(Filters.Audience_Chamber))).isEmpty())
            return;
        if (!Filters.filterActive(game, null, Filters.and(Filters.your(player), NON_UNIQUE_ALIEN, Filters.at(location))).isEmpty())
            give(player, EMBEZZLEMENT, location.getTitle());
    }

    /** Combat The Subjugation: Orrimaarko's own 2 Force loss (it only fires after a battle won against an Imperial). */
    private void onLostForce(SwccgGame game, LostForceResult lost) {
        PhysicalCard source = lost.getSourceCard();
        String victim = lost.getPerformingPlayerId();
        if (source == null || victim == null || source.getOwner() == null || victim.equals(source.getOwner())
                || lost.isBattleDamage() || lost.isFromForceDrain() || !ORRIMAARKO.accepts(game, source)
                || lost.getAmountOfForceLost() < 2)
            return;
        give(source.getOwner(), COMBAT_THE_SUBJUGATION, null);
    }

    /** Mos Eisley Alien Community: Arleil Schous or Chall Bekan took a non-unique alien into hand from Reserve Deck. */
    private void onTakenIntoHand(SwccgGame game, PutCardToHandFromOffTableResult toHand) {
        PhysicalCard card = toHand.getCard();
        PhysicalCard source = toHand.getAction() != null ? toHand.getAction().getActionSource() : null;
        if (card == null || source == null || source.getOwner() == null || !ALIEN_COMMUNITY_SOURCES.contains(source.getTitle())
                || !source.getOwner().equals(card.getOwner()) || !NON_UNIQUE_ALIEN.accepts(game, card))
            return;
        give(source.getOwner(), ALIEN_COMMUNITY, card.getTitle());
    }

    /** Board rows for one player, after one of their characters deployed. */
    private void checkBoard(SwccgGame game, String player) {
        if (allBoardRowsGiven(player))
            return;
        int monCalamari = 0, gran = 0, klatooinians = 0, hnemthe = 0, quarren = 0, dresselians = 0;
        boolean talz = false, chadraFan = false;
        for (PhysicalCard card : Filters.filterActive(game, null, Filters.and(Filters.your(player), Filters.character))) {
            if (Filters.Mon_Calamari_character.accepts(game, card))
                monCalamari++;
            if (GRAN.accepts(game, card))
                gran++;
            if (KLATOOINIAN.accepts(game, card))
                klatooinians++;
            if (HNEMTHE.accepts(game, card))
                hnemthe++;
            if (QUARREN.accepts(game, card))
                quarren++;
            if (DRESSELIAN.accepts(game, card))
                dresselians++;
            if (Filters.Talz.accepts(game, card))
                talz = true;
            if (CHADRA_FAN.accepts(game, card))
                chadraFan = true;
        }
        if (monCalamari >= 3)
            give(player, MON_CALAMARI_REFUGEES, null);
        if (gran >= 3)
            give(player, KINYEN, null);
        if (klatooinians >= 3)
            give(player, KLATOOINE, null);
        if (hnemthe >= 3)
            give(player, STARFARING_EXPLORERS, null);
        if (quarren >= 3)
            give(player, SQUID_HEADS, null);
        if (dresselians >= 3)
            give(player, RESISTANCE_FIGHTERS, null);
        if (talz && chadraFan)
            give(player, MUFTAK_AND_KABE, null);
    }

    private boolean allBoardRowsGiven(String player) {
        for (String id : BOARD_ROWS) {
            if (!_given.contains(player + "#" + id))
                return false;
        }
        return true;
    }

    private static int parse(String text) {
        int value = 0;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c < '0' || c > '9')
                return 0;
            value = value * 10 + (c - '0');
        }
        return value;
    }

    private void give(String player, String achievementId, String detail) {
        if (player != null && _given.add(player + "#" + achievementId))
            _earn.earn(player, achievementId, detail);
    }
}
