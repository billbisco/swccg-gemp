package com.gempukku.swccgo.achievements.modules;

import com.gempukku.swccgo.achievements.BattleAchievementWatcher;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.BattleState;
import com.gempukku.swccgo.logic.timing.AchievementListener;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.results.BattleEndedResult;
import com.gempukku.swccgo.logic.timing.results.CaptureCharacterResult;
import com.gempukku.swccgo.logic.timing.results.GoneMissingResult;
import com.gempukku.swccgo.logic.timing.results.LostCardFromTableResult;
import com.gempukku.swccgo.logic.timing.results.MovedResult;
import com.gempukku.swccgo.logic.timing.results.PlayCardResult;
import com.gempukku.swccgo.logic.timing.results.PutCardInCardPileFromOffTableResult;
import com.gempukku.swccgo.logic.timing.results.ReleaseCaptiveResult;
import com.gempukku.swccgo.logic.timing.results.TookImprisonedCaptiveIntoCustodyResult;
import com.gempukku.swccgo.logic.timing.results.TookUnattendedFrozenCaptiveIntoCustodyResult;
import com.gempukku.swccgo.logic.timing.results.TransferredCaptiveToNewEscortResult;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Batch b04 (characters-and-factions): Jabba's court and the Audience Chamber, second half (Monoc to Head Hunter).
 * swccg-guild/work#1681.
 * <p>
 * Board rows are checked only when a character of the right kind is deployed or finishes a move, and only for that
 * card's owner (and only at that card's site for the same-site rows). Battle rows read the battle that just ended.
 * Every row is earned at most once per player per game.
 * <p>
 * Changed by Bill 21 Dec 2026: Klaatu Barada Nikto, Skiff Crew and Wretched Hive count the whole table; Monoc is
 * earned at the first 'regeneration'; T'doshok also counts an opponent's character with a bounty on it; Guarded By His
 * Cousin is deploying Sai'torr Kal Fas on a Saurin; Serial Head Hunter (head-hunter) adds Amanaman's and Dannik
 * Jerriko's victims together, and the new Head Hunter (first-victim) is their first victim; Soon You Will Learn To
 * Appreciate Me is any Jabba or bounty hunter escorting Leia, anywhere; the new Really Made Jabba's Tail Wiggle
 * (jabbas-tail-wiggle) is the Light player's Princess Leia Organa released.
 */
public final class Batch04Module implements AchievementListener {
    static final String MONOC = "monoc";
    static final String TRULY_LOYAL = "truly-loyal";
    static final String TDOSHOK = "tdoshok";
    static final String GUARDED_BY_HIS_COUSIN = "guarded-by-his-cousin";
    static final String COUNTER_ESPIONAGE = "counter-espionage";
    static final String AVENGE_THE_INVASION = "avenge-the-invasion";
    static final String EFFICIENT_ORGANIZERS = "efficient-organizers";
    static final String BO_SHUDA = "bo-shuda";
    static final String WRETCHED_HIVE = "wretched-hive";
    static final String HE_DOESNT_LIKE_YOU = "he-doesnt-like-you";
    static final String DEATH_SENTENCE = "i-have-the-death-sentence-on-twelve-systems";
    static final String OOTA_GOOTA = "oota-goota-solo";
    static final String PALACE_GUARDS = "palace-guards";
    static final String KAJAINSANIKTO = "kajainsanikto";
    static final String KLAATU_BARADA_NIKTO = "klaatu-barada-nikto";
    static final String GAMORREAN_GUARDS = "gamorrean-guards";
    static final String SKIFF_CREW = "skiff-crew";
    static final String OFFERING_TO_QUAY = "an-offering-to-quay";
    static final String SOON_YOU_WILL_LEARN = "soon-you-will-learn-to-appreciate-me";
    static final String MARKSMAN = "marksman";
    static final String HEAD_HUNTER = "head-hunter";
    static final String FIRST_VICTIM = "first-victim";
    static final String TAIL_WIGGLE = "jabbas-tail-wiggle";

    private static final Filter ABYSSIN = Filters.species(Species.ABYSSIN);
    private static final Filter ARMED_WITH_GAMORREAN_AX = Filters.armedWith(Filters.title("Gamorrean Ax"));
    private static final Filter PALACE_GUARD = Filters.or(Filters.Gamorrean, Filters.Nikto, Filters.Weequay);
    private static final Filter OPPONENTS_PREY = Filters.or(Filters.Wookiee, Filters.hasAttached(Filters.any_bounty));
    private static final Filter LEIAS_ESCORT = Filters.and(Filters.character, Filters.or(Filters.Jabba, Filters.bounty_hunter));
    /** The card Princess Leia Organa (Jabba's Palace and its Virtual reprints): deploys only as an escorted captive. */
    private static final String PRINCESS_LEIA_ORGANA = "Princess Leia Organa";

    private final BattleAchievementWatcher.Earn _earn;
    /** playerId + "#" + achievement id, for every row already given this game. */
    private final Set<String> _given = new HashSet<String>();
    /** Serial Head Hunter: victims of each player's Amanaman and Dannik Jerriko cards together, this game. */
    private final Map<String, Integer> _victims = new HashMap<String, Integer>();

    public Batch04Module(BattleAchievementWatcher.Earn earn) {
        _earn = earn;
    }

    @Override
    public void onEffectResult(SwccgGame game, EffectResult result) {
        if (result instanceof PlayCardResult played) {
            if (played.isDeployed()) {
                PhysicalCard card = played.getPlayedCard();
                onArrived(game, card, true);
                if (card != null && card.getBlueprint().hasPersona(Persona.LEIA))
                    checkEscortsLeia(game);
                else if (card != null && Filters.Saitorr_Kal_Fas.accepts(game, card))
                    onSaitorrDeployed(game, card);
            }
        }
        else if (result instanceof MovedResult moved) {
            if (moved.isMoveComplete() && moved.getMovedCards() != null) {
                for (PhysicalCard card : moved.getMovedCards())
                    onArrived(game, card, false);
            }
        }
        else if (result instanceof BattleEndedResult ended)
            onBattleEnded(game, ended);
        else if (result instanceof LostCardFromTableResult lost)
            onLost(game, lost);
        else if (result instanceof PutCardInCardPileFromOffTableResult put)
            onPutInPile(game, put);
        else if (result instanceof CaptureCharacterResult || result instanceof TransferredCaptiveToNewEscortResult
                || result instanceof TookImprisonedCaptiveIntoCustodyResult || result instanceof TookUnattendedFrozenCaptiveIntoCustodyResult)
            checkEscortsLeia(game);
        else if (result instanceof ReleaseCaptiveResult released)
            onReleased(released.getCaptiveReleased());
        else if (result instanceof GoneMissingResult missing) {
            if (missing.wasCaptive())
                onReleased(missing.getMissingCharacter());
        }
    }

    @Override
    public void onCardFact(SwccgGame game, String playerId, String factId, PhysicalCard card) {
        if (playerId == null || card == null)
            return;
        if ("yarkora-broke-cover".equals(factId)) {
            // card = the spy whose cover the player's Yarkora just broke.
            if (!playerId.equals(card.getOwner()))
                give(playerId, COUNTER_ESPIONAGE, card.getTitle());
        }
        else if ("reorder-force-pile".equals(factId)) {
            if (playerId.equals(card.getOwner()) && "Shasa Tiel".equals(card.getTitle()))
                give(playerId, EFFICIENT_ORGANIZERS, null);
        }
        else if ("head-hunter-victim".equals(factId)) {
            // card = the Amanaman or Dannik Jerriko that just 'beheaded' a victim or ate its soup.
            if (playerId.equals(card.getOwner())) {
                give(playerId, FIRST_VICTIM, card.getTitle());
                if (_victims.merge(playerId, 1, Integer::sum) >= 2)
                    give(playerId, HEAD_HUNTER, card.getTitle());
            }
        }
    }

    /** A card was just deployed, or finished a move: check the board rows it can complete, for its owner. */
    private void onArrived(SwccgGame game, PhysicalCard card, boolean deployed) {
        if (card == null || card.getOwner() == null || game.getGameState() == null || game.getModifiersQuerying() == null
                || !Filters.character.accepts(game, card))
            return;
        String owner = card.getOwner();
        if (deployed && Filters.Rodian.accepts(game, card) && !given(owner, OOTA_GOOTA)
                && Filters.countActive(game, null, Filters.and(Filters.your(owner), Filters.character, Filters.Rodian)) >= 3)
            give(owner, OOTA_GOOTA, null);
        if (deployed && Filters.Nikto.accepts(game, card) && !given(owner, KAJAINSANIKTO)
                && Filters.countActive(game, null, Filters.and(Filters.your(owner), Filters.character, Filters.Nikto)) >= 3)
            give(owner, KAJAINSANIKTO, null);
        if ((Filters.Ponda_Baba.accepts(game, card) || Filters.species(Species.AQUALISH).accepts(game, card)) && !given(owner, HE_DOESNT_LIKE_YOU))
            checkPondaBaba(game, owner);
        if (deployed && (Filters.Klaatu.accepts(game, card) || Filters.Barada.accepts(game, card) || Filters.Nikto.accepts(game, card))
                && !given(owner, KLAATU_BARADA_NIKTO))
            checkKlaatuBaradaNikto(game, owner);
        if (deployed && Filters.Weequay.accepts(game, card) && !given(owner, SKIFF_CREW)
                && Filters.countActive(game, null, Filters.and(Filters.your(owner), Filters.character, Filters.Weequay)) >= 3)
            give(owner, SKIFF_CREW, null);
        if (deployed && Filters.alien.accepts(game, card) && !given(owner, WRETCHED_HIVE)
                && speciesOnTable(game, owner) >= 4)
            give(owner, WRETCHED_HIVE, null);

        PhysicalCard site = game.getModifiersQuerying().getLocationThatCardIsAt(game.getGameState(), card);
        if (site == null || !Filters.site.accepts(game, site))
            return;
        if ((Filters.alien.accepts(game, card) || Filters.Jabba.accepts(game, card)) && !given(owner, BO_SHUDA)
                && Filters.Audience_Chamber.accepts(game, site))
            checkBoShuda(game, owner, site);
    }

    /** He Doesn't Like You: Ponda Baba at the Audience Chamber and 2 or more other Aqualish on table. */
    private void checkPondaBaba(SwccgGame game, String owner) {
        Collection<PhysicalCard> characters = Filters.filterActive(game, null, Filters.and(Filters.your(owner), Filters.character));
        for (PhysicalCard ponda : characters) {
            if (!Filters.Ponda_Baba.accepts(game, ponda))
                continue;
            PhysicalCard location = game.getModifiersQuerying().getLocationThatCardIsAt(game.getGameState(), ponda);
            if (location == null || !Filters.Audience_Chamber.accepts(game, location))
                continue;
            int others = 0;
            for (PhysicalCard card : characters) {
                if (card != ponda && Filters.species(Species.AQUALISH).accepts(game, card))
                    others++;
            }
            if (others >= 2) {
                give(owner, HE_DOESNT_LIKE_YOU, ponda.getTitle());
                return;
            }
        }
    }

    /** Klaatu Barada Nikto: the owner's Klaatu, Barada and another Nikto anywhere on table. */
    private void checkKlaatuBaradaNikto(SwccgGame game, String owner) {
        Collection<PhysicalCard> here = Filters.filterActive(game, null, Filters.and(Filters.your(owner), Filters.character));
        boolean klaatu = false;
        boolean barada = false;
        boolean nikto = false;
        for (PhysicalCard card : here) {
            if (Filters.Klaatu.accepts(game, card))
                klaatu = true;
            else if (Filters.Barada.accepts(game, card))
                barada = true;
            else if (Filters.Nikto.accepts(game, card))
                nikto = true;
        }
        if (klaatu && barada && nikto)
            give(owner, KLAATU_BARADA_NIKTO, null);
    }

    /**
     * His High Exaltedness (bo-shuda; Bill, 18 Dec 2026): the owner's Jabba at the Audience Chamber with the owner's aliens
     * of 4 or more other species there. Jabba's own species (Hutt) is not one of the 4.
     */
    private void checkBoShuda(SwccgGame game, String owner, PhysicalCard chamber) {
        Collection<PhysicalCard> jabbas = Filters.filterActive(game, null, Filters.and(Filters.your(owner), Filters.character, Filters.Jabba, Filters.at(chamber)));
        for (PhysicalCard jabba : jabbas) {
            Set<Species> species = speciesSetAt(game, owner, chamber, jabba);
            if (jabba.getBlueprint().hasSpeciesAttribute())
                species.remove(jabba.getBlueprint().getSpecies());
            if (species.size() >= 4) {
                give(owner, BO_SHUDA, jabba.getTitle());
                return;
            }
        }
    }

    /** Distinct species among the owner's alien characters anywhere on table (the species line). */
    private static int speciesOnTable(SwccgGame game, String owner) {
        Set<Species> species = new HashSet<Species>();
        for (PhysicalCard card : Filters.filterActive(game, null, Filters.and(Filters.your(owner), Filters.character, Filters.alien))) {
            if (card.getBlueprint().hasSpeciesAttribute() && card.getBlueprint().getSpecies() != null)
                species.add(card.getBlueprint().getSpecies());
        }
        return species.size();
    }

    private static Set<Species> speciesSetAt(SwccgGame game, String owner, PhysicalCard site, PhysicalCard except) {
        Set<Species> species = new HashSet<Species>();
        for (PhysicalCard card : Filters.filterActive(game, null, Filters.and(Filters.your(owner), Filters.character, Filters.alien, Filters.at(site)))) {
            if (card != except && card.getBlueprint().hasSpeciesAttribute() && card.getBlueprint().getSpecies() != null)
                species.add(card.getBlueprint().getSpecies());
        }
        return species;
    }

    /**
     * Soon You Will Learn To Appreciate Me: a Jabba or bounty hunter escorting an opponent's captive Leia, anywhere.
     * Checked on a capture, captive transfer or custody result, and when a Leia card is deployed (Princess Leia Organa
     * deploys as an escorted captive of Jabba or a bounty hunter).
     */
    private void checkEscortsLeia(SwccgGame game) {
        if (game.getGameState() == null || game.getModifiersQuerying() == null)
            return;
        for (PhysicalCard escort : Filters.filterActive(game, null, LEIAS_ESCORT)) {
            String owner = escort.getOwner();
            if (owner == null || given(owner, SOON_YOU_WILL_LEARN))
                continue;
            for (PhysicalCard captive : game.getGameState().getCaptivesOfEscort(escort)) {
                if (!owner.equals(captive.getOwner()) && captive.getBlueprint().hasPersona(Persona.LEIA)) {
                    give(owner, SOON_YOU_WILL_LEARN, captive.getTitle());
                    break;
                }
            }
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
        String loser = game.getOpponent(winner);
        Collection<PhysicalCard> ours = participants(state, winner);
        Collection<PhysicalCard> theirs = participants(state, loser);

        boolean ephantMon = false;
        boolean jabba = false;
        boolean trandoshan = false;
        boolean elom = false;
        boolean ponda = false;
        boolean evazan = false;
        int guards = 0;
        int axGamorreans = 0;
        for (PhysicalCard card : ours) {
            if (card == null || !Filters.character.accepts(game, card))
                continue;
            ephantMon |= Filters.Ephant_Mon.accepts(game, card);
            jabba |= Filters.Jabba.accepts(game, card);
            trandoshan |= Filters.Bossk.accepts(game, card) || Filters.Trandoshan.accepts(game, card);
            elom |= Filters.Elom.accepts(game, card);
            ponda |= Filters.Ponda_Baba.accepts(game, card);
            evazan |= Filters.Dr_Evazan.accepts(game, card);
            if (PALACE_GUARD.accepts(game, card))
                guards++;
            if (Filters.Gamorrean.accepts(game, card) && ARMED_WITH_GAMORREAN_AX.accepts(game, card))
                axGamorreans++;
        }
        boolean prey = false;
        boolean imperial = false;
        for (PhysicalCard card : theirs) {
            if (card == null || !Filters.character.accepts(game, card))
                continue;
            prey |= OPPONENTS_PREY.accepts(game, card);
            imperial |= Filters.Imperial.accepts(game, card);
        }

        if (ephantMon && jabba)
            give(winner, TRULY_LOYAL, null);
        if (trandoshan && prey)
            give(winner, TDOSHOK, null);
        if (elom && imperial)
            give(winner, AVENGE_THE_INVASION, null);
        if (ponda && evazan)
            give(winner, DEATH_SENTENCE, null);
        if (axGamorreans >= 2)
            give(winner, GAMORREAN_GUARDS, null);
        PhysicalCard site = state.getBattleLocation();
        if (guards >= 2 && !winner.equals(state.getPlayerInitiatedBattle()) && site != null
                && Filters.Jabbas_Palace_site.accepts(game, site))
            give(winner, PALACE_GUARDS, site.getTitle());
    }

    private static Collection<PhysicalCard> participants(BattleState state, String player) {
        Collection<PhysicalCard> cards = state.getCardsParticipatingWhenResultDetermined(player);
        if (cards == null || cards.isEmpty())
            cards = state.getCardsParticipating(player);
        return cards != null ? cards : Collections.<PhysicalCard>emptyList();
    }

    /** Marksman (Weequay Marksman or IG-88 'assassinates') and An Offering To Quay (Weequay Hunter's sacrifice). */
    private void onLost(SwccgGame game, LostCardFromTableResult lost) {
        PhysicalCard source = lost.getSourceCard();
        PhysicalCard card = lost.getCard();
        if (source == null || card == null || source.getOwner() == null || card.getOwner() == null)
            return;
        String player = source.getOwner();
        if (!player.equals(card.getOwner())) {
            if (("Weequay Marksman".equals(source.getTitle()) || Filters.IG88.accepts(game, source))
                    && Filters.character.accepts(game, card))
                give(player, MARKSMAN, card.getTitle());
        }
        else if ("Weequay Hunter".equals(source.getTitle()) && Filters.bantha.accepts(game, card))
            give(player, OFFERING_TO_QUAY, card.getTitle());
    }

    /** Guarded By His Cousin: the player's Sai'torr Kal Fas was just deployed on the player's Saurin. */
    private void onSaitorrDeployed(SwccgGame game, PhysicalCard saitorr) {
        PhysicalCard on = saitorr.getAttachedTo();
        String owner = saitorr.getOwner();
        if (on != null && owner != null && owner.equals(on.getOwner()) && Filters.Saurin.accepts(game, on))
            give(owner, GUARDED_BY_HIS_COUSIN, on.getTitle());
    }

    /**
     * Really Made Jabba's Tail Wiggle: the player's Princess Leia Organa is released. She deploys only as an escorted
     * captive of Jabba or a bounty hunter, and her payoff ("If released, retrieve 5 Force"; the Virtual cards: escort
     * lost and retrieve 3 cards) comes with the release.
     */
    private void onReleased(PhysicalCard captive) {
        if (captive != null && captive.getOwner() != null && PRINCESS_LEIA_ORGANA.equals(captive.getBlueprint().getTitle()))
            give(captive.getOwner(), TAIL_WIGGLE, captive.getTitle());
    }

    /** Monoc: Myo or an Abyssin 'regenerates' (its own text puts it from the Lost Pile in its owner's Used Pile). */
    private void onPutInPile(SwccgGame game, PutCardInCardPileFromOffTableResult put) {
        PhysicalCard card = put.getCard();
        if (card == null || card.getOwner() == null || put.getCardPile() != Zone.USED_PILE || put.getAction() == null
                || put.getAction().getActionSource() != card || !ABYSSIN.accepts(game, card))
            return;
        give(card.getOwner(), MONOC, card.getTitle());
    }

    private boolean given(String player, String achievementId) {
        return _given.contains(player + "#" + achievementId);
    }

    private void give(String player, String achievementId, String detail) {
        if (player != null && _given.add(player + "#" + achievementId))
            _earn.earn(player, achievementId, detail);
    }
}
