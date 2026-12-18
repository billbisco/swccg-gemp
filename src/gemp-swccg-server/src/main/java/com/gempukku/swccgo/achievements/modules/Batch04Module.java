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
import com.gempukku.swccgo.logic.timing.results.LostCardFromTableResult;
import com.gempukku.swccgo.logic.timing.results.MovedResult;
import com.gempukku.swccgo.logic.timing.results.PlayCardResult;
import com.gempukku.swccgo.logic.timing.results.PutCardInCardPileFromOffTableResult;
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

    private static final Filter ABYSSIN = Filters.species(Species.ABYSSIN);
    private static final Filter ARMED_WITH_GAMORREAN_AX = Filters.armedWith(Filters.title("Gamorrean Ax"));
    private static final Filter PALACE_GUARD = Filters.or(Filters.Gamorrean, Filters.Nikto, Filters.Weequay);
    private static final Filter CANTINA_OR_MOS_EISLEY = Filters.or(Filters.Cantina, Filters.Mos_Eisley);

    private final BattleAchievementWatcher.Earn _earn;
    /** playerId + "#" + achievement id, for every row already given this game. */
    private final Set<String> _given = new HashSet<String>();
    /** Monoc: 'regenerations' by each player's Myo or Abyssins this game. */
    private final Map<String, Integer> _regenerations = new HashMap<String, Integer>();
    /** Head Hunter: victims of each Amanaman or Dannik Jerriko card (by card id) this game. */
    private final Map<Integer, Integer> _victims = new HashMap<Integer, Integer>();

    public Batch04Module(BattleAchievementWatcher.Earn earn) {
        _earn = earn;
    }

    @Override
    public void onEffectResult(SwccgGame game, EffectResult result) {
        if (result instanceof PlayCardResult played) {
            if (played.isDeployed())
                onArrived(game, played.getPlayedCard(), true);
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
            checkJabbaEscortsLeia(game);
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
            if (playerId.equals(card.getOwner()) && _victims.merge(card.getCardId(), 1, Integer::sum) >= 2)
                give(playerId, HEAD_HUNTER, card.getTitle());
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
        if (Filters.Jabba.accepts(game, card) && !given(owner, SOON_YOU_WILL_LEARN))
            checkJabbaEscortsLeia(game);

        PhysicalCard site = game.getModifiersQuerying().getLocationThatCardIsAt(game.getGameState(), card);
        if (site == null || !Filters.site.accepts(game, site))
            return;
        if ((Filters.Klaatu.accepts(game, card) || Filters.Barada.accepts(game, card) || Filters.Nikto.accepts(game, card))
                && !given(owner, KLAATU_BARADA_NIKTO))
            checkKlaatuBaradaNikto(game, owner, site);
        if (Filters.Weequay.accepts(game, card) && !given(owner, SKIFF_CREW)
                && Filters.countActive(game, null, Filters.and(Filters.your(owner), Filters.character, Filters.Weequay, Filters.at(site))) >= 3)
            give(owner, SKIFF_CREW, site.getTitle());
        if (Filters.alien.accepts(game, card) && !given(owner, WRETCHED_HIVE) && CANTINA_OR_MOS_EISLEY.accepts(game, site)
                && speciesAt(game, owner, site, null) >= 4)
            give(owner, WRETCHED_HIVE, site.getTitle());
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

    /** Klaatu Barada Nikto: the owner's Klaatu, Barada and another Nikto at this one site. */
    private void checkKlaatuBaradaNikto(SwccgGame game, String owner, PhysicalCard site) {
        Collection<PhysicalCard> here = Filters.filterActive(game, null, Filters.and(Filters.your(owner), Filters.character, Filters.at(site)));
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
            give(owner, KLAATU_BARADA_NIKTO, site.getTitle());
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

    /** Distinct species among the owner's alien characters at {@code site}, leaving out {@code except}. */
    private static int speciesAt(SwccgGame game, String owner, PhysicalCard site, PhysicalCard except) {
        return speciesSetAt(game, owner, site, except).size();
    }

    private static Set<Species> speciesSetAt(SwccgGame game, String owner, PhysicalCard site, PhysicalCard except) {
        Set<Species> species = new HashSet<Species>();
        for (PhysicalCard card : Filters.filterActive(game, null, Filters.and(Filters.your(owner), Filters.character, Filters.alien, Filters.at(site)))) {
            if (card != except && card.getBlueprint().hasSpeciesAttribute() && card.getBlueprint().getSpecies() != null)
                species.add(card.getBlueprint().getSpecies());
        }
        return species;
    }

    /** Soon You Will Learn To Appreciate Me: a Jabba at the Audience Chamber escorting a captive Leia. */
    private void checkJabbaEscortsLeia(SwccgGame game) {
        if (game.getGameState() == null || game.getModifiersQuerying() == null)
            return;
        for (PhysicalCard jabba : Filters.filterActive(game, null, Filters.and(Filters.character, Filters.Jabba))) {
            String owner = jabba.getOwner();
            if (owner == null || given(owner, SOON_YOU_WILL_LEARN))
                continue;
            PhysicalCard location = game.getModifiersQuerying().getLocationThatCardIsAt(game.getGameState(), jabba);
            if (location == null || !Filters.Audience_Chamber.accepts(game, location))
                continue;
            for (PhysicalCard captive : game.getGameState().getCaptivesOfEscort(jabba)) {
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
        boolean saurinWithCousin = false;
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
            saurinWithCousin |= Filters.Saurin.accepts(game, card) && Filters.hasAttached(Filters.Saitorr_Kal_Fas).accepts(game, card);
            elom |= Filters.Elom.accepts(game, card);
            ponda |= Filters.Ponda_Baba.accepts(game, card);
            evazan |= Filters.Dr_Evazan.accepts(game, card);
            if (PALACE_GUARD.accepts(game, card))
                guards++;
            if (Filters.Gamorrean.accepts(game, card) && ARMED_WITH_GAMORREAN_AX.accepts(game, card))
                axGamorreans++;
        }
        boolean wookiee = false;
        boolean imperial = false;
        for (PhysicalCard card : theirs) {
            if (card == null || !Filters.character.accepts(game, card))
                continue;
            wookiee |= Filters.Wookiee.accepts(game, card);
            imperial |= Filters.Imperial.accepts(game, card);
        }

        if (ephantMon && jabba)
            give(winner, TRULY_LOYAL, null);
        if (trandoshan && wookiee)
            give(winner, TDOSHOK, null);
        if (saurinWithCousin)
            give(winner, GUARDED_BY_HIS_COUSIN, null);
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

    /** Monoc: Myo or an Abyssin 'regenerates' (its own text puts it from the Lost Pile in its owner's Used Pile). */
    private void onPutInPile(SwccgGame game, PutCardInCardPileFromOffTableResult put) {
        PhysicalCard card = put.getCard();
        if (card == null || card.getOwner() == null || put.getCardPile() != Zone.USED_PILE || put.getAction() == null
                || put.getAction().getActionSource() != card || !ABYSSIN.accepts(game, card))
            return;
        String owner = card.getOwner();
        if (_regenerations.merge(owner, 1, Integer::sum) >= 2)
            give(owner, MONOC, card.getTitle());
    }

    private boolean given(String player, String achievementId) {
        return _given.contains(player + "#" + achievementId);
    }

    private void give(String player, String achievementId, String detail) {
        if (player != null && _given.add(player + "#" + achievementId))
            _earn.earn(player, achievementId, detail);
    }
}
