package com.gempukku.swccgo.achievements;

import java.util.ArrayList;
import java.util.List;

/** Sense, Alter, sabacc, reacts, grabs, and other plays. */
public final class PlaysGroupAwards {
    public static final String KEEP_FIRING = "keep-firing";
    public static final String I_SENSE_SOMETHING = "i-sense-something";
    public static final String STRONG_INFLUENCE = "strong-influence";
    public static final String THE_WEAK_MINDED = "the-weak-minded";
    /** A Presence I've Not Felt Since (a-presence-ive-not-felt-since) was combined into I Am Altering The Deal
     *  (Bill, 27 Dec 2026). The catalog keeps it retired so awards stored before then still show. */
    public static final String A_PRESENCE = "a-presence-ive-not-felt-since";
    public static final String I_AM_ALTERING = "i-am-altering-the-deal";
    public static final String LOYAL_BEAST = "loyal-beast";
    public static final String SPARED = "spared";
    public static final String BAD_FEELING = "i-have-a-bad-feeling-about-this";
    public static final String DEFLECTED = "deflected";
    public static final String FAIR_MOVE = "he-made-a-fair-move";
    public static final String HHHHRRRRR_GHH = "hhhhrrrrr-ghh";
    public static final String LUCKY = "lucky";
    public static final String GAMBLERS_LUCK = "gamblers-luck";
    public static final String WILD_CARD = "wild-card";
    public static final String CHEATER = "cheater";
    public static final String BAD_LUCK = "bad-luck";
    public static final String GAMBLERS_FOLLY = "gamblers-folly";
    /** The sabacc achievements: the only ones a sabacc table (swccg-guild/work#89, #1670) can give. */
    public static final java.util.Set<String> SABACC = java.util.Set.of(LUCKY, GAMBLERS_LUCK, WILD_CARD, CHEATER, BAD_LUCK, GAMBLERS_FOLLY);

    /** May this player earn this achievement here? Anywhere but a sabacc table, yes; at a table only the punter, and
     *  only the sabacc achievements (swccg-guild/work#1670) and the campaign's (#1660). */
    public static boolean atSabaccTable(com.gempukku.swccgo.logic.sabacc.SabaccTable table, String playerId, String achievementId) {
        if (table == null)
            return true;
        if (table.getDealerPlayerId().equals(playerId) && !table.isBetweenPlayers())
            return false;
        // A scripted table (the campaign's prologue) has rigged hands: only the campaign's own awards, such as Fleeced
        if (table.isScripted())
            return SabaccCampaignAwards.ALL.contains(achievementId);
        return SABACC.contains(achievementId) || SabaccCampaignAwards.ALL.contains(achievementId);
    }
    public static final String THE_WAGER = "the-wager";
    public static final String THE_HOUSE = "the-house";
    public static final String INCOMING = "incoming";
    public static final String THEY_REACTED = "they-reacted";
    public static final String FULL_RESPONSE = "full-response";
    public static final String GRABBED = "grabbed";
    public static final String GRABBED_FROM_YOU = "grabbed-from-you";
    public static final String THREE_GRABS = "three-grabs";
    public static final String STOLEN = "stolen";
    public static final String TAKEN = "taken";
    public static final String THREE_DOWN = "three-down";
    public static final String NO_ONE_ON_BOARD = "no-one-on-board";
    public static final String VUL_TAZAENE = "vul-tazaene";
    public static final String VUL_TAZAENE_SUPERSTAR = "vul-tazaene-superstar";
    public static final String RENNEK = "rennek";
    public static final String CELEBRATION = "celebration";
    public static final String OCCUPATION = "occupation";
    public static final String IM_WITH_YOU_TOO = "im-with-you-too";
    public static final String THEIR_CHAIN = "their-chain";
    public static final String SHIELDS_UP = "shields-up";
    public static final String MAJORITY = "majority";
    public static final String THE_COUNCIL = "the-council";
    public static final String THEIR_COUNCIL = "their-council";

    public static final String SENSE = "Sense";
    public static final String ALTER = "Alter";
    public static final String INTERRUPT = "Interrupt";
    public static final String EFFECT = "Effect";
    public static final String HOUJIX = "Houjix";
    public static final String GHHHK = "Ghhhk";
    public static final String SCANNING_CREW = "Scanning Crew";
    public static final String RENNEK_NAME = "Rennek";

    private PlaysGroupAwards() {
    }

    public static List<EarnedAchievement> interruptRepeats(String player, int count) {
        List<EarnedAchievement> awards = new ArrayList<>();
        addAmount(awards, player, count, 3, KEEP_FIRING);
        return awards;
    }

    public static List<EarnedAchievement> senseAlter(String actor, String victim, String actorCardTitle,
            String canceledCardType, boolean sameOwner) {
        List<EarnedAchievement> awards = new ArrayList<>();
        boolean sense = SENSE.equals(actorCardTitle);
        boolean alter = ALTER.equals(actorCardTitle);
        if (!sense && !alter)
            return awards;
        boolean interrupt = INTERRUPT.equals(canceledCardType);
        boolean effect = EFFECT.equals(canceledCardType);
        if (!interrupt && !effect)
            return awards;
        if (sameOwner) {
            // I Am Altering The Deal: your own Sense cancels your own Interrupt, or your own Alter cancels your own Effect.
            if ((sense && interrupt) || (alter && effect))
                add(awards, actor, I_AM_ALTERING);
            return awards;
        }
        if (sense && interrupt)
            add(awards, actor, I_SENSE_SOMETHING);
        if (alter && effect)
            add(awards, actor, STRONG_INFLUENCE);
        if (victim != null && !victim.equals(actor))
            add(awards, victim, THE_WEAK_MINDED);
        return awards;
    }

    /**
     * The creature a battle-damage-canceling card is named for: Houjix or Ghhhk when the card carries that title,
     * including the Reflections II combo cards "Houjix & Out Of Nowhere" and "Ghhhk & Those Rebels Won't Escape Us",
     * whose own title is the combined name; otherwise the card's title.
     */
    public static String beastTitle(String title, List<String> titles) {
        if (titles != null) {
            if (titles.contains(HOUJIX))
                return HOUJIX;
            if (titles.contains(GHHHK))
                return GHHHK;
        }
        return title;
    }

    public static List<EarnedAchievement> beast(String actor, String opponent, String creatureTitle, int damageCanceled) {
        List<EarnedAchievement> awards = new ArrayList<>();
        if (!HOUJIX.equals(creatureTitle) && !GHHHK.equals(creatureTitle))
            return awards;
        if (damageCanceled < 10)
            return awards;
        addAmount(awards, actor, damageCanceled, 10, LOYAL_BEAST);
        if (opponent != null && !opponent.equals(actor))
            awards.add(new EarnedAchievement(opponent, SPARED, Integer.toString(damageCanceled)));
        return awards;
    }

    public static List<EarnedAchievement> retarget(String actor, String cardOwner) {
        List<EarnedAchievement> awards = new ArrayList<>();
        add(awards, actor, BAD_FEELING);
        if (actor != null && cardOwner != null && !actor.equals(cardOwner))
            add(awards, cardOwner, DEFLECTED);
        return awards;
    }

    /**
     * One card's action made {@code victim} lose {@code cardsLost} cards from hand at once: cards lost from hand
     * (Monnok, Grimtaash, M'iiyoom Onith, ...) or Force lost from hand (Fear). {@code actor} owns that card.
     */
    public static List<EarnedAchievement> fairMove(String actor, String victim, int cardsLost) {
        List<EarnedAchievement> awards = new ArrayList<>();
        if (cardsLost < 2 || actor == null || victim == null || victim.equals(actor))
            return awards;
        awards.add(new EarnedAchievement(actor, FAIR_MOVE, Integer.toString(cardsLost)));
        awards.add(new EarnedAchievement(victim, HHHHRRRRR_GHH, Integer.toString(cardsLost)));
        return awards;
    }

    public static List<EarnedAchievement> sabacc(String winner, String loser, boolean perfect, boolean clone, boolean landoAdjusted) {
        List<EarnedAchievement> awards = new ArrayList<>();
        if (winner != null && !winner.equals(loser)) {
            add(awards, winner, LUCKY);
            if (perfect && !landoAdjusted)
                add(awards, winner, GAMBLERS_LUCK);
            if (clone)
                add(awards, winner, WILD_CARD);
            if (landoAdjusted)
                add(awards, winner, CHEATER);
        }
        if (loser != null && !loser.equals(winner)) {
            add(awards, loser, BAD_LUCK);
            if (perfect)
                add(awards, loser, GAMBLERS_FOLLY);
        }
        return awards;
    }

    public static List<EarnedAchievement> wager(String winner, String loser) {
        return pair(winner, THE_WAGER, loser, THE_HOUSE);
    }

    public static List<EarnedAchievement> react(String player, String opponent, int cardsToThisBattle) {
        List<EarnedAchievement> awards = new ArrayList<>();
        if (cardsToThisBattle < 1)
            return awards;
        add(awards, player, INCOMING);
        if (cardsToThisBattle >= 3)
            addAmount(awards, player, cardsToThisBattle, 3, FULL_RESPONSE);
        if (opponent != null && !opponent.equals(player))
            add(awards, opponent, THEY_REACTED);
        return awards;
    }

    public static List<EarnedAchievement> grab(String grabber, String victim, int grabsThisGame) {
        List<EarnedAchievement> awards = new ArrayList<>();
        add(awards, grabber, GRABBED);
        addAmount(awards, grabber, grabsThisGame, 3, THREE_GRABS);
        if (victim != null && !victim.equals(grabber))
            add(awards, victim, GRABBED_FROM_YOU);
        return awards;
    }

    public static List<EarnedAchievement> stolen(String taker, String owner) {
        if (taker != null && taker.equals(owner))
            return new ArrayList<>();
        return pair(taker, STOLEN, owner, TAKEN);
    }

    public static List<EarnedAchievement> faceDown(String player, int count) {
        List<EarnedAchievement> awards = new ArrayList<>();
        addAmount(awards, player, count, 3, THREE_DOWN);
        return awards;
    }

    public static List<EarnedAchievement> scanningCrew(String player, String sourceTitle) {
        List<EarnedAchievement> awards = new ArrayList<>();
        if (SCANNING_CREW.equals(sourceTitle))
            add(awards, player, NO_ONE_ON_BOARD);
        return awards;
    }

    public static List<EarnedAchievement> vulTazaene(String player, int added, int destinyWas, boolean kiffexOnTable) {
        List<EarnedAchievement> awards = new ArrayList<>();
        // Vul Tazaene: add 2 to a destiny of 2. Superstar: Kiffex doubles him, so he adds 4 to a destiny of 4
        // while Kiffex is on table (Bill, 13 Dec 2026, swccg-guild/work#1637).
        if (added == 2 && destinyWas == 2)
            add(awards, player, VUL_TAZAENE);
        else if (added == 4 && destinyWas == 4 && kiffexOnTable)
            add(awards, player, VUL_TAZAENE_SUPERSTAR);
        return awards;
    }

    /** The opponent's side (That Power) was retired 18 Dec 2026. */
    public static List<EarnedAchievement> rennek(String player, String title, int power) {
        List<EarnedAchievement> awards = new ArrayList<>();
        if (title == null || !title.contains(RENNEK_NAME) || power < 6)
            return awards;
        addAmount(awards, player, power, 6, RENNEK);
        return awards;
    }

    /** The opponent's side (Their Party) was retired 18 Dec 2026. */
    public static List<EarnedAchievement> celebration(String player) {
        return single(player, CELEBRATION);
    }

    /** The opponent's side (Occupied) was retired 18 Dec 2026. */
    public static List<EarnedAchievement> occupation(String player) {
        return single(player, OCCUPATION);
    }

    public static List<EarnedAchievement> chain(String player, String opponent, boolean hasThatsOne, boolean hasCountMeIn,
            boolean hasImWithYouToo) {
        if (!hasThatsOne || !hasCountMeIn || !hasImWithYouToo)
            return new ArrayList<>();
        return pair(player, IM_WITH_YOU_TOO, opponent, THEIR_CHAIN);
    }

    public static List<EarnedAchievement> defensiveShield(String player) {
        List<EarnedAchievement> awards = new ArrayList<>();
        add(awards, player, SHIELDS_UP);
        return awards;
    }

    /** The opponent's side (Their Majority) was retired 18 Dec 2026. */
    public static List<EarnedAchievement> senate(String player) {
        return single(player, MAJORITY);
    }

    public static List<EarnedAchievement> jediCouncil(String player, String opponent, int count) {
        List<EarnedAchievement> awards = new ArrayList<>();
        if (count < 6)
            return awards;
        addAmount(awards, player, count, 6, THE_COUNCIL);
        if (opponent != null && !opponent.equals(player))
            awards.add(new EarnedAchievement(opponent, THEIR_COUNCIL, Integer.toString(count)));
        return awards;
    }

    private static List<EarnedAchievement> single(String player, String id) {
        List<EarnedAchievement> awards = new ArrayList<>();
        add(awards, player, id);
        return awards;
    }

    private static List<EarnedAchievement> pair(String actor, String actorId, String other, String otherId) {
        List<EarnedAchievement> awards = new ArrayList<>();
        add(awards, actor, actorId);
        if (other != null && !other.equals(actor))
            add(awards, other, otherId);
        return awards;
    }

    private static void add(List<EarnedAchievement> awards, String player, String id) {
        if (player != null)
            awards.add(new EarnedAchievement(player, id, null));
    }

    private static void addAmount(List<EarnedAchievement> awards, String player, int amount, int step, String id) {
        if (player != null && amount >= step)
            awards.add(new EarnedAchievement(player, id, Integer.toString(amount)));
    }
}
