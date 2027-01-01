package com.gempukku.swccgo.seats;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.cards.conditions.OccupiesCondition;
import com.gempukku.swccgo.common.GameEndReason;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.seats.SeatPlan;
import com.gempukku.swccgo.logic.conditions.Condition;
import com.gempukku.swccgo.logic.conditions.NoOpponentCondition;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import com.gempukku.swccgo.logic.decisions.AwaitingDecisionType;
import com.gempukku.swccgo.logic.effects.BreakCoverEffect;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.ModifierType;
import com.gempukku.swccgo.cards.conditions.OccupiesMoreThanOpponentCondition;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.seats.OpponentChoice;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;
import com.gempukku.swccgo.logic.timing.results.EndOfTurnResult;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/** Unchanged cards that say "opponent" at a table with more than one. */
public class SeatsCardTests {
    private static final Side D = Side.DARK, L = Side.LIGHT;

    private static SeatsTable table(Side[] sides, String... playersAndCards) {
        Map<String, String> cards = new HashMap<>();
        for (int i = 0; i < playersAndCards.length; i += 2)
            cards.put(playersAndCards[i], playersAndCards[i + 1]);
        SeatsTable table = SeatsTable.withCards(SeatPlan.Mode.FREE_FOR_ALL_3, "wc96", cards, sides);
        table.game.startGame();
        return table;
    }

    @Test
    public void ALastingEffectReachesEveryOpponentOnce() {
        //test1: Dark Waters, "opponent's Force drains here are -1"; when a player leaves, the effect stays for the others
        SeatsTable table = table(new Side[]{D, L, D}, "p1", "2_119");
        table.playTo("p1", Phase.CONTROL);
        PhysicalCard site = table.site();
        Map<String, Float> before = drains(table, site);
        table.state().attachCard(table.take("p1", "2_119"), site);
        Map<String, Float> after = drains(table, site);
        assertEquals(before.get("p1"), after.get("p1"));
        assertEquals(before.get("p2") - 1, after.get("p2"), 0);
        assertEquals(before.get("p3") - 1, after.get("p3"), 0);
        table.game.playerLost("p2", GameEndReason.LOSS__CONCEDED);
        table.game.carryOutPendingActionsUntilDecisionNeeded();
        assertTrue(table.playUntil(() -> !table.state().getSeatsInPlay().isLeaving("p2"), 50));
        assertEquals(before.get("p3") - 1, drains(table, site).get("p3"), 0);
    }

    private static Map<String, Float> drains(SeatsTable table, PhysicalCard site) {
        Map<String, Float> amounts = new HashMap<>();
        for (String player : table.plan.getPlayers()) {
            float amount = table.game.getModifiersQuerying().getForceDrainAmount(table.state(), site, player);
            amounts.put(player, amount);
        }
        return amounts;
    }

    @Test
    public void ACardIsOfferedAgainstThoseItCanBePlayedAgainst() throws Exception {
        //test2: Radar Scanner needs an opponent with a hand. The player facing it has none, but another one has
        SeatsTable table = table(new Side[]{L, D, D}, "p1", "1_104");
        table.playTo("p1", Phase.CONTROL);
        table.inHand("p1", "1_104");
        PhysicalCard vehicle = vehicleOrStarship(table);
        table.giveForce("p1", 3);
        emptyHand(table, "p2");
        table.playTo("p1", Phase.DEPLOY);
        assertTrue(vehicle.getZone().toString(), vehicle.getZone().isInPlay());
        table.picks("p1", "Peek at opponent's hand");
        assertTrue(table.playUntil(() -> showsHand(table, "p1", "p3"), 60));
    }

    @Test
    public void ThePlayerPicksWhenACardCanBePlayedAgainstSeveralOpponents() throws Exception {
        //test3: the same card with two opponents to choose from is one action
        SeatsTable table = table(new Side[]{L, D, D}, "p1", "1_104");
        table.playTo("p1", Phase.CONTROL);
        table.inHand("p1", "1_104");
        vehicleOrStarship(table);
        table.giveForce("p1", 3);
        table.playTo("p1", Phase.DEPLOY);
        assertEquals(1, Collections.frequency(table.actions("p1"), "Peek at opponent's hand"));
        table.picks("p1", "Peek at opponent's hand");
        assertEquals(Arrays.asList("p2", "p3"), Arrays.asList(table.feedback.getAwaitingDecision("p1").getDecisionParameters().get("results")));
        String question = table.feedback.getAwaitingDecision("p1").getText().replaceAll("<[^>]*>", "");
        assertTrue(question, question.endsWith(" - Peek at opponent's hand: whom?") && !question.startsWith(" "));
        table.answers("p1", "1");
        assertTrue(table.playUntil(() -> showsHand(table, "p1", "p3"), 60));
        assertEquals("p3", table.game.getOpponent("p1"));
    }

    @Test
    public void TheOwnerPicksWhoPaysWhenNobodyCausedATrigger() throws Exception {
        //test4: Your Destiny, "at the start of your turn opponent loses 3 Force" is one trigger, against the opponent picked
        SeatsTable table = table(new Side[]{D, L, L}, "p1", "9_134");
        table.playTo("p1", Phase.CONTROL);
        PhysicalCard battleground = table.site();
        table.state().attachCard(table.take("p1", "9_134"), battleground);
        PhysicalCard vader = table.take("p1", "1_168");
        table.state().playCardToLocation(vader, battleground, "p1");
        assertTrue(table.playUntil(() -> table.state().getCurrentPlayerId().equals("p1") && table.state().getSeatsInPlay().getRound() == 2, 2000));
        int second = table.state().getPlayerLifeForce("p2"), third = table.state().getPlayerLifeForce("p3");
        assertTrue(table.feedback.getAwaitingDecision("p1").getText(), table.feedback.getAwaitingDecision("p1").getText().matches(".*Your Destiny.*: whom\\?"));
        String asked = table.feedback.getAwaitingDecision("p1").getText().replaceAll("<[^>]*>", "");
        assertEquals("the card is named once: " + asked, asked.indexOf("Your Destiny"), asked.lastIndexOf("Your Destiny"));
        table.answers("p1", "1");
        assertTrue(table.playUntil(() -> table.state().getCurrentPhase() == Phase.ACTIVATE, 100));
        assertEquals(second, table.state().getPlayerLifeForce("p2"));
        assertEquals(third - 3, table.state().getPlayerLifeForce("p3"));
    }

    @Test
    public void EachPlayerMeansEveryone() {
        //test5: Visage Of The Emperor, "at the end of each player's turn, each player must lose 1 Force", with the table option that counts every turn
        SeatsTable table = table(new Side[]{D, L, D}, "p1", "4_135");
        table.state().getSeatsInPlay().setEveryTurnCounted(true);
        table.playTo("p1", Phase.DRAW);
        table.state().attachCard(table.take("p1", "4_135"), table.site());
        Map<String, Integer> before = new HashMap<>();
        for (String player : table.plan.getPlayers())
            before.put(player, table.state().getPlayerLifeForce(player));
        table.playTo("p2", Phase.ACTIVATE);
        for (String player : table.plan.getPlayers())
            assertEquals(player, before.get(player) - 1, table.state().getPlayerLifeForce(player));
    }

    @Test
    public void UnlessOpponentMeansUnlessAnyOpponent() {
        //test6: the condition of cards like Ultimatum fails as soon as one opponent is there, also one nobody is facing
        SeatsTable table = table(new Side[]{D, L, D});
        table.playTo("p1", Phase.CONTROL);
        PhysicalCard site = table.site();
        Condition nobodyThere = new NoOpponentCondition(table.game, "p1", each -> new OccupiesCondition(each, site));
        assertTrue(nobodyThere.isFulfilled(table.state(), table.game.getModifiersQuerying()));
        table.characterAt("p1", site);
        assertTrue(nobodyThere.isFulfilled(table.state(), table.game.getModifiersQuerying()));
        table.characterAt("p3", site);
        assertFalse(nobodyThere.isFulfilled(table.state(), table.game.getModifiersQuerying()));
        assertFalse(GameConditions.isTrueForNoOpponent(table.game, "p1", each -> GameConditions.occupies(table.game, each, site)));
    }

    @Test
    public void DarkSideMeansEveryDarkPlayer() throws Exception {
        //test7: Ahsoka Tano, "each Dark battle destiny here is -1", counts for both Dark players and not for the Light ones
        SeatsTable table = table(new Side[]{L, D, D}, "p1", "211_59");
        table.playTo("p1", Phase.CONTROL);
        PhysicalCard site = table.site();
        PhysicalCard ahsoka = table.take("p1", "211_59");
        table.state().playCardToLocation(ahsoka, site, "p1");
        table.characterAt("p2", site);
        table.giveForce("p1", 5);
        table.playTo("p1", Phase.BATTLE);
        table.picks("p1", "Initiate battle");
        assertTrue(table.playUntil(() -> table.state().isDuringBattle(), 50));
        List<String> affected = new ArrayList<>();
        for (Modifier modifier : table.game.getModifiersQuerying().getModifiersAffectingCard(table.state(), ModifierType.EACH_BATTLE_DESTINY_AT_LOCATION, site)) {
            if (modifier.getSource(table.state()) == ahsoka)
                affected.add(modifier.getForPlayer());
        }
        assertEquals(Arrays.asList("p2", "p3"), affected);
    }

    @Test
    public void PartnersEachUseTheirOwnCopyOfAUniqueCard() throws Exception {
        //test8: Grand Admiral Thrawn of both partners at one site; both count, except in a battle, which is between two players
        Map<String, String> cards = new HashMap<>();
        cards.put("p1", "10_40");
        cards.put("p3", "10_40");
        SeatsTable table = SeatsTable.withCards(SeatPlan.Mode.TWO_ON_TWO, "wc96", cards, D, L, D, L);
        table.game.startGame();
        table.playTo("p1", Phase.CONTROL);
        PhysicalCard site = table.site();
        PhysicalCard first = table.take("p1", "10_40"), third = table.take("p3", "10_40");
        table.state().playCardToLocation(first, site, "p1");
        table.state().playCardToLocation(third, site, "p3");
        table.characterAt("p2", site);
        table.playTo("p3", Phase.DEPLOY);
        assertTrue(Filters.Thrawn.accepts(table.game, first) && Filters.Thrawn.accepts(table.game, third));
        assertEquals(Arrays.asList(true, true), Arrays.asList(table.state().isCardInPlayActive(first), table.state().isCardInPlayActive(third)));
        assertEquals(2, power(table, site, "p1"), 0);
        assertEquals(2, power(table, site, "p3"), 0);
        table.giveForce("p3", 3);
        table.playTo("p3", Phase.BATTLE);
        table.picks("p3", "Initiate battle");
        assertTrue(table.playUntil(() -> table.state().isDuringBattle(), 50));
        assertTrue(Filters.participatingInBattle.accepts(table.game, third));
        assertFalse(Filters.participatingInBattle.accepts(table.game, first));
        assertTrue(table.playUntil(() -> !table.state().isDuringBattle(), 200));
        assertEquals(site, first.getAtLocation());
        assertEquals(2, power(table, site, "p1"), 0);
    }

    private static float power(SeatsTable table, PhysicalCard site, String player) {
        return table.game.getModifiersQuerying().getTotalPowerAtLocation(table.state(), site, player, false, false);
    }

    @Test
    public void LimitsOnATitleAreCountedForEachPlayer() throws Exception {
        //test9: p1 deploys Thrawn; that uses up p1's title for the turn and the game, not that of another Dark player
        SeatsTable table = table(new Side[]{D, L, D}, "p1", "10_40,10_40", "p3", "10_40");
        table.playTo("p1", Phase.CONTROL);
        PhysicalCard site = table.site();
        PhysicalCard thrawn = table.inHand("p1", "10_40"), again = table.inHand("p1", "10_40"), other = table.inHand("p3", "10_40");
        table.giveForce("p1", 15);
        table.playTo("p1", Phase.DEPLOY);
        assertFalse(table.game.getModifiersQuerying().isPlayingCardTitleTurnLimitReached(table.state(), again));
        table.picksCard("p1", thrawn);
        table.answers("p1", String.valueOf(site.getCardId()));
        assertTrue(table.playUntil(() -> thrawn.getZone().isInPlay(), 50));
        assertTrue(table.game.getModifiersQuerying().isPlayingCardTitleTurnLimitReached(table.state(), again));
        assertFalse(table.game.getModifiersQuerying().isPlayingCardTitleTurnLimitReached(table.state(), other));
        assertTrue(table.game.getModifiersQuerying().isUniquenessOnTableLimitReached(table.state(), again));
        assertFalse(table.game.getModifiersQuerying().isUniquenessOnTableLimitReached(table.state(), other));
        assertFalse(GameConditions.isOncePerGame(table.game, again, GameTextActionId.DEPLOY_CARD_ACTION));
        assertTrue(GameConditions.isOncePerGame(table.game, other, GameTextActionId.DEPLOY_CARD_ACTION));
    }

    @Test
    public void EachPlayersReserveDeckIsRevealed() throws Exception {
        //test10: Echo Base Trooper on Hoth, "reveal the top card of each player's Reserve Deck"
        SeatsTable table = table(new Side[]{L, D, D}, "p1", "222_20");
        table.playTo("p1", Phase.CONTROL);
        table.state().playCardToLocation(table.take("p1", "222_20"), table.newLocation("p1", "3_62"), "p1"); //Hoth: North Ridge
        table.playTo("p1", Phase.DEPLOY);
        table.picks("p1", "Reveal top card of Reserve Decks");
        assertTrue(table.playUntil(() -> table.messages().stream().filter(message -> message.contains("reveals")).count() >= 3, 60));
    }

    @Test
    public void MoreThanOpponentMeansMoreThanEachOfThem() {
        //test11: "while you occupy more battlegrounds than opponent"
        SeatsTable table = table(new Side[]{D, L, D});
        table.playTo("p1", Phase.CONTROL);
        PhysicalCard first = table.site(), second = table.site();
        Condition more = new OccupiesMoreThanOpponentCondition("p1", Filters.any);
        table.characterAt("p1", first);
        assertTrue(more.isFulfilled(table.state(), table.game.getModifiersQuerying()));
        table.characterAt("p3", first);
        assertFalse(more.isFulfilled(table.state(), table.game.getModifiersQuerying()));
        table.characterAt("p1", second);
        table.characterAt("p2", second);
        assertTrue(more.isFulfilled(table.state(), table.game.getModifiersQuerying()));
        table.characterAt("p3", second);
        assertFalse(more.isFulfilled(table.state(), table.game.getModifiersQuerying()));
    }

    @Test
    public void TheEndOfATurnIsAboutThePlayerWhoseTurnItIs() {
        //test12: Visage Of The Emperor, "each player loses 1 Force at the end of their own turn"
        SeatsTable table = table(new Side[]{D, L, L}, "p1", "213_16");
        table.playTo("p1", Phase.DRAW);
        table.state().attachCard(table.take("p1", "213_16"), table.site());
        table.playTo("p2", Phase.DRAW);
        int second = table.state().getPlayerLifeForce("p2"), third = table.state().getPlayerLifeForce("p3");
        table.playTo("p3", Phase.ACTIVATE);
        assertEquals(second - 1, table.state().getPlayerLifeForce("p2"));
        assertEquals(third, table.state().getPlayerLifeForce("p3"));
        assertEquals("p2", OpponentChoice.causedBy(tableOfTurn(table, "p2"), new EndOfTurnResult()));
    }

    private static SwccgGame tableOfTurn(SeatsTable table, String player) {
        table.playTo(player, Phase.CONTROL);
        return table.game;
    }

    @Test
    public void APodraceHasOneWinnerAndTheLastOpponentLoses() {
        //test13: three players race; the highest total wins, the lowest of the winner's opponents loses
        SeatsTable table = table(new Side[]{D, L, D}, "p1", "11_94");
        table.playTo("p1", Phase.CONTROL);
        PhysicalCard arena = table.location("p1", "11_94");
        assertNull(table.game.getModifiersQuerying().getPlayerLeadingPodrace(table.state()));
        raceDestinies(table, arena, "p1", 2);
        raceDestinies(table, arena, "p2", 1);
        raceDestinies(table, arena, "p3", 6);
        ModifiersQuerying querying = table.game.getModifiersQuerying();
        assertTrue(querying.getHighestRaceTotal(table.state(), "p3") > querying.getHighestRaceTotal(table.state(), "p1"));
        assertTrue(querying.getHighestRaceTotal(table.state(), "p1") > querying.getHighestRaceTotal(table.state(), "p2"));
        assertEquals("p3", querying.getPlayerLeadingPodrace(table.state()));
        assertEquals("p2", querying.getPlayerLastInPodrace(table.state(), "p3"));
    }

    /** Stacks cards of destiny 3 as race destinies of a player. */
    private static void raceDestinies(SeatsTable table, PhysicalCard arena, String player, int number) {
        for (PhysicalCard card : new ArrayList<>(table.state().getReserveDeck(player))) {
            if (number > 0 && Float.valueOf(3).equals(card.getBlueprint().getDestiny())) {
                table.state().removeCardsFromZone(Collections.singleton(card));
                card.setRaceDestinyForPlayer(player);
                table.state().stackCard(card, arena, false, false, false);
                number--;
            }
        }
        assertEquals("cards of destiny 3", 0, number);
    }

    @Test
    public void DarkSideHandCardsAreThoseOfTheOpponentWithMost() {
        //test14: Brainiac's forfeit is the number of Dark Side cards in hand: those of the opponent with the most
        SeatsTable table = table(new Side[]{L, D, D}, "p1", "2_2");
        table.playTo("p1", Phase.CONTROL);
        PhysicalCard brainiac = table.take("p1", "2_2");
        table.state().playCardToLocation(brainiac, table.site(), "p1");
        PhysicalCard extra = table.state().getReserveDeck("p3").get(0);
        table.state().removeCardsFromZone(Collections.singleton(extra));
        table.state().addCardToZone(extra, Zone.HAND, "p3");
        int dark = Math.max(table.state().getHand("p2").size(), table.state().getHand("p3").size());
        assertEquals(dark, table.game.getModifiersQuerying().getForfeit(table.state(), brainiac), 0);
    }

    @Test
    public void OneOtherPlayersForcePilePaysForAJawa() throws Exception {
        //test15: Jawa, "to deploy, requires 1 Force from each player's Force Pile": one other player pays, whom p1 chooses
        SeatsTable table = table(new Side[]{D, L, L}, "p1", "12_108,1_293");
        table.playTo("p1", Phase.CONTROL);
        PhysicalCard site = table.location("p1", "1_293"), jawa = table.inHand("p1", "12_108");
        table.giveForce("p1", 3);
        table.playTo("p1", Phase.DEPLOY);
        assertEquals(0, table.state().getForcePile("p2").size() + table.state().getForcePile("p3").size());
        assertFalse(GameConditions.canUseForceToDeployCard(table.game, jawa, jawa, null, false, 0, false));
        table.giveForce("p3", 2);
        assertTrue(GameConditions.canUseForceToDeployCard(table.game, jawa, jawa, null, false, 0, false));
        table.playTo("p2", Phase.ACTIVATE);
        table.playTo("p1", Phase.CONTROL);
        table.giveForce("p1", 3);
        table.giveForce("p2", 1);
        table.giveForce("p3", 1);
        table.playTo("p1", Phase.DEPLOY);
        Map<String, Integer> before = new HashMap<>();
        for (String player : table.plan.getPlayers())
            before.put(player, table.state().getForcePile(player).size());
        table.picksCard("p1", jawa);
        table.answers("p1", String.valueOf(site.getCardId()));
        assertTrue(table.pending(), table.playUntil(() -> table.pending().contains("whose Force"), 30));
        table.answers("p1", "1");
        assertTrue(table.playUntil(() -> jawa.getZone().isInPlay(), 30));
        for (String player : table.plan.getPlayers())
            assertEquals(player, before.get(player) - (player.equals("p2") ? 0 : 1), table.state().getForcePile(player).size());
    }

    @Test
    public void AFinishedPodraceHasAWinnerAndOneLoser() throws Exception {
        //test16: Boonta Eve Podrace; p3 wins and retrieves Force, p2 comes last and loses 6, p1 loses nothing
        SeatsTable table = table(new Side[]{D, L, D}, "p1", "11_94,11_79");
        table.playTo("p1", Phase.CONTROL);
        PhysicalCard arena = table.location("p1", "11_94");
        table.state().attachCard(table.take("p1", "11_79"), arena);
        table.playTo("p1", Phase.DEPLOY);
        table.picks("p1", "Initiate a Podrace");
        assertTrue(table.playUntil(() -> table.state().isDuringPodrace(), 30));
        raceDestinies(table, arena, "p1", 2);
        raceDestinies(table, arena, "p2", 1);
        raceDestinies(table, arena, "p3", 9);
        int first = table.state().getPlayerLifeForce("p1"), second = table.state().getPlayerLifeForce("p2"), third = table.state().getPlayerLifeForce("p3");
        assertTrue(table.playUntil(() -> !table.state().isDuringPodrace(), 200));
        assertEquals("p3", table.state().getPodraceWinner());
        assertEquals("p2", table.state().getPodraceLoser());
        // Their race destinies went to their Used Piles
        assertEquals(first + 2, table.state().getPlayerLifeForce("p1"));
        assertEquals(second + 1 - 6, table.state().getPlayerLifeForce("p2"));
        assertEquals(third + 9, table.state().getPlayerLifeForce("p3"));
        assertTrue(table.state().getStackedCards(arena).isEmpty());
    }

    @Test
    public void OneOtherPlayerPaysForKalitsJawas() throws Exception {
        //test17: Kalit, "your Jawa Siesta deploys for 6 Force from each player": not offered while no other player can pay
        for (boolean somebodyCanPay : new boolean[]{false, true}) {
            SeatsTable table = table(new Side[]{L, D, D}, "p1", "6_22,1_51");
            table.playTo("p1", Phase.CONTROL);
            table.at(table.site(), "p1", "6_22");
            PhysicalCard siesta = table.inHand("p1", "1_51");
            table.giveForce("p1", 6);
            table.giveForce("p2", 5);
            table.giveForce("p3", somebodyCanPay ? 6 : 5);
            table.playTo("p1", Phase.DEPLOY);
            Map<String, Integer> before = new HashMap<>();
            for (String player : table.plan.getPlayers())
                before.put(player, table.state().getForcePile(player).size());
            table.picksCard("p1", siesta);
            boolean asked = table.playUntil(() -> table.feedback.getAwaitingDecision("p1") != null
                    && table.feedback.getAwaitingDecision("p1").getText().startsWith("Deploy for 6 force"), 20);
            assertEquals(somebodyCanPay, asked);
            if (asked) {
                table.answers("p1", "0");
                assertTrue(table.playUntil(() -> siesta.getZone().isInPlay(), 30));
                for (String player : table.plan.getPlayers())
                    assertEquals(player, before.get(player) - (player.equals("p2") ? 0 : 6), table.state().getForcePile(player).size());
            }
        }
    }

    @Test
    public void AnUndercoverDroidHelpsTheLightPlayerInTheBattle() throws Exception {
        //test18: U-3PO, "if undercover at a battle, adds his power to Light Side"; when his cover is broken a Light player may steal him
        SeatsTable table = table(new Side[]{D, D, L}, "p1", "2_107");
        table.playTo("p1", Phase.CONTROL);
        PhysicalCard site = table.site();
        PhysicalCard droid = table.at(site, "p1", "2_107");
        table.state().putUndercover(droid);
        table.characterAt("p2", site);
        PhysicalCard light = table.characterAt("p3", site);
        table.playTo("p2", Phase.CONTROL);
        table.giveForce("p2", 5);
        table.playTo("p2", Phase.BATTLE);
        float alone = power(table, site, "p3"), dark = power(table, site, "p2");
        table.picks("p2", "Initiate battle");
        assertTrue(table.playUntil(() -> table.state().isDuringBattle(), 50));
        assertEquals("p3", table.game.getOpponent("p2"));
        assertEquals(alone + 1, table.game.getModifiersQuerying().getTotalPowerAtLocation(table.state(), site, "p3", true, false), 0);
        assertEquals(dark, table.game.getModifiersQuerying().getTotalPowerAtLocation(table.state(), site, "p2", true, false), 0);
        assertTrue(table.playUntil(() -> !table.state().isDuringBattle(), 200));
        table.playTo("p3", Phase.CONTROL);
        table.willPerform("p3", light, action -> new BreakCoverEffect(action, droid));
        assertTrue(table.playUntil(() -> table.feedback.getAwaitingDecision("p3") != null
                && table.feedback.getAwaitingDecision("p3").getText().startsWith("Do you want to 'steal'"), 30));
        table.answers("p3", "0");
        assertTrue(table.playUntil(() -> droid.getOwner().equals("p3"), 30));
        assertEquals(site, droid.getAtLocation());
    }

    @Test
    public void AnObjectiveFlipsBackWhenAnyOpponentControlsMore() {
        //test19: three Objectives with "flip this card if opponent controls more Tatooine sites than you"; p3 is not faced
        String[] tatooineSites = {"1_293", "1_292", "1_295", "1_294", "1_291"};
        for (String objective : new String[]{"301_4", "201_39", "1210_68"}) {
            SeatsTable table = table(new Side[]{D, L, L}, "p1", objective + "," + String.join(",", tatooineSites));
            table.playTo("p1", Phase.CONTROL);
            for (String site : tatooineSites) {
                if (table.canPlace("p1", site))
                    table.location("p1", site);
            }
            List<PhysicalCard> sites = new ArrayList<>(Filters.filterTopLocationsOnTable(table.game, Filters.Tatooine_site));
            PhysicalCard first = sites.get(0), second = sites.get(1), third = sites.get(2);
            PhysicalCard onTable = Filters.findFirstActive(table.game, null, Filters.and(Filters.Objective, Filters.owner("p1")));
            PhysicalCard card = onTable != null ? onTable : table.take("p1", objective);
            if (onTable == null)
                table.state().addCardToZone(card, Zone.SIDE_OF_TABLE, "p1");
            table.state().flipCard(table.game, card, true);
            table.characterAt("p1", first);
            table.characterAt("p3", second);
            table.playTo("p1", Phase.DEPLOY);
            assertEquals("p2", table.game.getOpponent("p1"));
            assertTrue(objective + " with as many sites", card.isFlipped());
            table.characterAt("p3", third);
            assertTrue(objective, table.playUntil(() -> !card.isFlipped(), 60));
        }
    }

    @Test
    public void AnInsertCardIsAboutThePlayerInWhoseDeckItWas() throws Exception {
        //test20: 3,720 To 1 is put in the Reserve Deck of the opponent picked, and then compares the characters of p1 and that player
        SeatsTable table = table(new Side[]{D, L, L}, "p1", "4_114");
        table.playTo("p1", Phase.CONTROL);
        PhysicalCard site = table.site();
        table.characterAt("p1", site);
        PhysicalCard insert = table.inHand("p1", "4_114");
        table.giveForce("p1", 5);
        table.playTo("p1", Phase.DEPLOY);
        table.picksCard("p1", insert);
        assertTrue(table.pending(), table.playUntil(() -> table.feedback.getAwaitingDecision("p1") != null
                && "Choose player".equals(table.feedback.getAwaitingDecision("p1").getText()), 10));
        assertEquals(Arrays.asList("p2", "p3"), Arrays.asList(table.feedback.getAwaitingDecision("p1").getDecisionParameters().get("results")));
        table.answers("p1", "1");
        assertTrue(table.playUntil(() -> table.state().getReserveDeck("p3", false).contains(insert), 30));
        for (PhysicalCard card : new ArrayList<>(table.state().getReserveDeck("p3", false))) {
            if (card == insert)
                break;
            table.state().removeCardsFromZone(Collections.singleton(card));
            table.state().addCardToZone(card, Zone.USED_PILE, "p3");
        }
        assertTrue(table.pending(), table.playUntil(() -> table.messages().stream().anyMatch(message -> message.startsWith("p3's total is ")), 200));
        assertTrue(table.messages().stream().noneMatch(message -> message.startsWith("p2's total is ")));
    }

    /** Whether a player is shown exactly the cards in another player's hand. */
    private static boolean showsHand(SeatsTable table, String player, String owner) {
        AwaitingDecision decision = table.feedback.getAwaitingDecision(player);
        String[] shown = decision == null ? null : decision.getDecisionParameters().get("blueprintId");
        List<String> hand = new ArrayList<>();
        for (PhysicalCard card : table.state().getHand(owner))
            hand.add(card.getBlueprintId(true));
        return shown != null && decision.getDecisionType() == AwaitingDecisionType.ARBITRARY_CARDS && Arrays.asList(shown).equals(hand);
    }

    private static PhysicalCard vehicleOrStarship(SeatsTable table) {
        for (PhysicalCard card : new ArrayList<>(table.state().getReserveDeck("p1"))) {
            if (card.getBlueprint().getCardCategory() == com.gempukku.swccgo.common.CardCategory.STARSHIP) {
                table.state().removeCardsFromZone(Collections.singleton(card));
                table.state().playCardToLocation(card, table.site(), "p1");
                return card;
            }
        }
        throw new IllegalStateException("No starship");
    }

    private static void emptyHand(SeatsTable table, String player) {
        List<PhysicalCard> hand = new ArrayList<>(table.state().getHand(player));
        table.state().removeCardsFromZone(hand);
        for (PhysicalCard card : hand)
            table.state().addCardToZone(card, Zone.RESERVE_DECK, player);
    }
}
