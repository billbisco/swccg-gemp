package com.gempukku.swccgo.seats;

import com.gempukku.swccgo.cards.GameConditions;
import com.gempukku.swccgo.common.GameTextActionId;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.seats.SeatPlan;
import com.gempukku.swccgo.game.seats.SeatsInPlay.UniqueCards;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import com.gempukku.swccgo.logic.effects.CrossOverCharacterEffect;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.gempukku.swccgo.game.seats.SeatsInPlay.UniqueCards.ONE_FOR_ALL;
import static com.gempukku.swccgo.game.seats.SeatsInPlay.UniqueCards.PER_PLAYER;
import static com.gempukku.swccgo.game.seats.SeatsInPlay.UniqueCards.PER_TEAM;
import static com.gempukku.swccgo.game.seats.SeatsInPlay.UniqueCards.UNLIMITED;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * The table option for unique cards: one for each player, for each team, for everybody together, or no limit. Four
 * players in two teams, p1 and p3 against p2 and p4, all with decks of one side, so that everybody could have the card.
 */
public class SeatsUniqueCardsTests {
    private static final Side D = Side.DARK, L = Side.LIGHT;
    private static final String LUKE = "1_19", JEDI_LUKE = "9_24", THRAWN = "10_40", RESERVE_PILOT = "2_103";
    private static final String DENGAR_WITH_CARBINE = "110_7", NO_ESCAPE = "13_78";

    private static SeatsTable table(UniqueCards option, Side side, String cards) {
        Map<String, String> extra = new HashMap<>();
        for (String player : new String[]{"p1", "p2", "p3", "p4"})
            extra.put(player, cards);
        SeatsTable table = SeatsTable.withCards(SeatPlan.Mode.TWO_ON_TWO, "wc96", extra, side, side, side, side);
        table.state().getSeatsInPlay().setUniqueCards(option);
        table.game.startGame();
        table.playTo("p1", Phase.CONTROL);
        return table;
    }

    /** The players who have no room for this card because of the cards on table, as "p1 p3". */
    private static String stopped(SeatsTable table, String blueprintId) {
        List<String> players = new ArrayList<>();
        for (String player : table.plan.getPlayers()) {
            if (table.game.getModifiersQuerying().isUniquenessOnTableLimitReached(table.state(), table.create(player, blueprintId)))
                players.add(player);
        }
        return String.join(" ", players);
    }

    private static boolean isOffered(SeatsTable table, String player, PhysicalCard card) {
        AwaitingDecision decision = table.feedback.getAwaitingDecision(player);
        return Arrays.asList(decision.getDecisionParameters().get("cardId")).contains(String.valueOf(card.getCardId()));
    }

    private static void deploy(SeatsTable table, String player, PhysicalCard card, PhysicalCard site) throws Exception {
        table.picksCard(player, card);
        table.playUntil(() -> table.feedback.getAwaitingDecision(player) != null, 50);
        table.answers(player, String.valueOf(site.getCardId()));
        assertTrue(table.playUntil(() -> card.getZone().isInPlay() && table.feedback.getAwaitingDecision(player) != null
                && table.feedback.getAwaitingDecision(player).getText().startsWith("Choose Deploy action"), 50));
    }

    @Test
    public void WhoIsStoppedByACardOnTable() {
        //test1: p1 has Luke on table; the same card and another card of the persona are stopped for p1, the team, all or nobody
        Map<UniqueCards, String> expected = Map.of(PER_PLAYER, "p1", PER_TEAM, "p1 p3", ONE_FOR_ALL, "p1 p2 p3 p4", UNLIMITED, "");
        for (UniqueCards option : UniqueCards.values()) {
            SeatsTable table = table(option, L, LUKE);
            table.at(table.site(), "p1", LUKE);
            assertEquals(option + " title", expected.get(option), stopped(table, LUKE));
            assertEquals(option + " persona", expected.get(option), stopped(table, JEDI_LUKE));
        }
    }

    @Test
    public void DotsAreCountedInTheSameWay() {
        //test2: Reserve Pilot, two dots: one of p1 and one of p2 leave room for a third except when all share the two
        Map<UniqueCards, String> expected = Map.of(PER_PLAYER, "", PER_TEAM, "", ONE_FOR_ALL, "p1 p2 p3 p4", UNLIMITED, "");
        Map<UniqueCards, String> afterThird = Map.of(PER_PLAYER, "", PER_TEAM, "p1 p3", ONE_FOR_ALL, "p1 p2 p3 p4", UNLIMITED, "");
        for (UniqueCards option : UniqueCards.values()) {
            SeatsTable table = table(option, D, RESERVE_PILOT);
            PhysicalCard site = table.site();
            table.at(site, "p1", RESERVE_PILOT);
            table.at(site, "p2", RESERVE_PILOT);
            assertEquals(option.toString(), expected.get(option), stopped(table, RESERVE_PILOT));
            table.at(site, "p3", RESERVE_PILOT);
            assertEquals(option.toString(), afterThird.get(option), stopped(table, RESERVE_PILOT));
        }
    }

    @Test
    public void APermanentWeaponCounts() {
        //test3: Dengar with his Blaster Carbine stops the weapon as a card of its own, and Dengar without it
        Map<UniqueCards, String> expected = Map.of(PER_PLAYER, "p1", PER_TEAM, "p1 p3", ONE_FOR_ALL, "p1 p2 p3 p4", UNLIMITED, "");
        for (UniqueCards option : UniqueCards.values()) {
            SeatsTable table = table(option, D, DENGAR_WITH_CARBINE);
            table.at(table.site(), "p1", DENGAR_WITH_CARBINE);
            assertEquals(option.toString(), expected.get(option), stopped(table, "4_176"));
            assertEquals(option.toString(), expected.get(option), stopped(table, "4_100"));
        }
    }

    @Test
    public void PlayedOneAfterTheOther() throws Exception {
        //test4: p1 deploys Thrawn and holds a second one: with no limit it may follow in the same turn, and both stay on table
        for (UniqueCards option : UniqueCards.values()) {
            SeatsTable table = table(option, D, THRAWN + "," + THRAWN);
            PhysicalCard site = table.site();
            PhysicalCard first = table.inHand("p1", THRAWN), second = table.inHand("p1", THRAWN);
            table.giveForce("p1", 20);
            table.playTo("p1", Phase.DEPLOY);
            deploy(table, "p1", first, site);
            assertEquals(option.toString(), option == UNLIMITED, isOffered(table, "p1", second));
            if (option == UNLIMITED) {
                deploy(table, "p1", second, site);
                table.playTo("p3", Phase.DEPLOY);
                assertEquals(Arrays.asList(site, site), Arrays.asList(first.getAtLocation(), second.getAtLocation()));
            }
        }
    }

    @Test
    public void AnotherPlayerIsOfferedTheCardOrNot() {
        //test5: p1's Luke is on table, p3 and p2 have one in hand and the Force for it
        for (UniqueCards option : UniqueCards.values()) {
            SeatsTable table = table(option, L, LUKE);
            table.at(table.site(), "p1", LUKE);
            PhysicalCard partners = table.inHand("p3", LUKE), opponents = table.inHand("p2", LUKE);
            table.giveForce("p2", 9);
            table.giveForce("p3", 9);
            table.playTo("p2", Phase.DEPLOY);
            assertEquals(option.toString(), option != ONE_FOR_ALL, isOffered(table, "p2", opponents));
            table.playTo("p3", Phase.DEPLOY);
            assertEquals(option.toString(), option == PER_PLAYER || option == UNLIMITED, isOffered(table, "p3", partners));
        }
    }

    @Test
    public void PlayedThisTurn() {
        //test6: a card that deploys counts for whom the option says, an Interrupt always for its player only
        Map<UniqueCards, String> expected = Map.of(PER_PLAYER, "p1", PER_TEAM, "p1 p3", ONE_FOR_ALL, "p1 p2 p3 p4", UNLIMITED, "");
        for (UniqueCards option : UniqueCards.values()) {
            SeatsTable table = table(option, L, LUKE);
            assertEquals(option.toString(), expected.get(option), stoppedThisTurnAfter(table, LUKE));
            assertEquals(option.toString(), "p1", stoppedThisTurnAfter(table, "1_110"));
        }
    }

    private static String stoppedThisTurnAfter(SeatsTable table, String blueprintId) {
        PhysicalCard played = table.create("p1", blueprintId);
        played.getTitleComponents().forEach(component ->
                table.game.getModifiersQuerying().getTitleComponentPlayedTurnLimitCounter(played, component).incrementToLimit(Integer.MAX_VALUE, 1));
        List<String> players = new ArrayList<>();
        for (String player : table.plan.getPlayers()) {
            if (table.game.getModifiersQuerying().isPlayingCardTitleTurnLimitReached(table.state(), table.create(player, blueprintId)))
                players.add(player);
        }
        return String.join(" ", players);
    }

    @Test
    public void LocationsStayAsTheyAre() {
        //test7: a unique site is there once for the whole table in every mode, whoever wants to put it down
        for (UniqueCards option : UniqueCards.values()) {
            SeatsTable table = table(option, L, LUKE);
            PhysicalCard site = table.site();
            String blueprintId = site.getBlueprintId(true);
            assertEquals(option.toString(), site.getOwner(), stopped(table, blueprintId));
            assertEquals(option.toString(), 1, table.state().getTopLocations().stream().filter(top -> top.getTitle().equals(site.getTitle())).count());
        }
    }

    @Test
    public void DefensiveShieldsStayOneForEachPlayer() {
        //test8: also with one for all and with no limit
        for (UniqueCards option : UniqueCards.values()) {
            SeatsTable table = table(option, D, NO_ESCAPE);
            PhysicalCard shield = table.takeFromAnywhere("p1", NO_ESCAPE);
            table.state().addCardToZone(shield, Zone.SIDE_OF_TABLE, "p1");
            assertEquals(option.toString(), "p1", stopped(table, NO_ESCAPE));
        }
    }

    @Test
    public void EverybodyCanStart() {
        //test9: all four start with Hunt Down and its Visage Of The Emperor; later nobody may deploy one more
        for (UniqueCards option : new UniqueCards[]{PER_TEAM, ONE_FOR_ALL}) {
            SeatsTable table = table(option, D, "7_297,4_161,4_163,4_135");
            List<String> objectives = new ArrayList<>(), visages = new ArrayList<>();
            for (PhysicalCard card : Filters.filterAllOnTable(table.game, Filters.Objective))
                objectives.add(card.getOwner());
            for (PhysicalCard card : Filters.filterAllOnTable(table.game, Filters.title("Visage Of The Emperor")))
                visages.add(card.getOwner());
            Collections.sort(objectives);
            Collections.sort(visages);
            assertEquals(option.toString(), Arrays.asList("p1", "p2", "p3", "p4"), objectives);
            assertEquals(option.toString(), Arrays.asList("p1", "p2", "p3", "p4"), visages);
            assertEquals(option.toString(), "p1 p2 p3 p4", stopped(table, "4_135"));
            table.playTo("p2", Phase.DEPLOY);
            assertEquals(option.toString(), 4, Filters.filterAllOnTable(table.game, Filters.title("Visage Of The Emperor")).size());
        }
    }

    @Test
    public void ACardThatChangesHandsStays() {
        //test10: one for all: Luke crosses over to p2 while p3's Luke is on table; both stay, and nobody may add one
        SeatsTable table = table(ONE_FOR_ALL, L, LUKE);
        PhysicalCard site = table.site(), crossing = table.at(site, "p1", LUKE), other = table.at(site, "p3", LUKE);
        table.willPerform("p1", crossing, action -> new CrossOverCharacterEffect(action, crossing));
        table.playTo("p2", Phase.DEPLOY);
        assertTrue(crossing.isCrossedOver());
        assertEquals(Arrays.asList(site, site), Arrays.asList(crossing.getAtLocation(), other.getAtLocation()));
        assertEquals("p1 p2 p3 p4", stopped(table, LUKE));
    }

    @Test
    public void OnlyYourOwnCharacterIsReplaced() {
        //test11: one for all: Jedi Knight Luke may be deployed on the player's own Luke, but not on that of somebody else
        for (String owner : new String[]{"p1", "p2", "p3"}) {
            SeatsTable table = table(ONE_FOR_ALL, L, LUKE + "," + JEDI_LUKE);
            table.at(table.site(), owner, LUKE);
            PhysicalCard better = table.inHand("p1", JEDI_LUKE);
            table.giveForce("p1", 12);
            table.playTo("p1", Phase.DEPLOY);
            assertEquals(owner, owner.equals("p1"), isOffered(table, "p1", better));
        }
    }

    @Test
    public void OutOfPlayIsItsOwnRule() {
        //test12: no limit on table, but p1's Luke out of play still stops p1, and all with "True out of play"
        SeatsTable table = table(UNLIMITED, L, LUKE);
        table.state().addCardToZone(table.take("p1", LUKE), Zone.OUT_OF_PLAY, "p1");
        assertEquals("p1", stopped(table, JEDI_LUKE));
        table.state().getSeatsInPlay().setTrueOutOfPlay(true);
        assertEquals("p1 p2 p3 p4", stopped(table, JEDI_LUKE));
    }

    @Test
    public void TwoCopiesAddOnlyOnce() {
        //test13: no limit: "your total Force generation is +1" of two Lukes is +1, as for all cards of one title that do not say cumulative
        SeatsTable table = table(UNLIMITED, L, LUKE + "," + LUKE);
        PhysicalCard site = table.site();
        while (Filters.on("Tatooine").accepts(table.game, site))
            site = table.site();
        float without = table.game.getModifiersQuerying().getTotalForceGeneration(table.state(), "p1");
        table.at(site, "p1", LUKE);
        table.playTo("p1", Phase.DEPLOY);
        assertEquals(without + 1, table.game.getModifiersQuerying().getTotalForceGeneration(table.state(), "p1"), 0);
        table.at(site, "p1", LUKE);
        table.playTo("p1", Phase.BATTLE);
        assertEquals(without + 1, table.game.getModifiersQuerying().getTotalForceGeneration(table.state(), "p1"), 0);
    }

    @Test
    public void CardsThatFetchLukeKnowTheOption() {
        //test14: "deploy Luke from Reserve Deck", by persona and by title, with p2's Luke on table
        Map<UniqueCards, String> expected = Map.of(PER_PLAYER, "p1 p3 p4", PER_TEAM, "p1 p3", ONE_FOR_ALL, "", UNLIMITED, "p1 p2 p3 p4");
        for (UniqueCards option : UniqueCards.values()) {
            SeatsTable table = table(option, L, LUKE);
            PhysicalCard site = table.site();
            table.at(site, "p2", LUKE);
            List<String> byPersona = new ArrayList<>(), byTitle = new ArrayList<>();
            for (String player : table.plan.getPlayers()) {
                table.playTo(player, Phase.DEPLOY);
                PhysicalCard source = table.create(player, LUKE);
                if (GameConditions.canDeployCardFromReserveDeck(table.game, player, source, GameTextActionId.GENERAL_WHORM_LOATHSOM__DEPLOY_VENTRESS_FROM_RESERVE_DECK, Persona.LUKE))
                    byPersona.add(player);
                if (GameConditions.canDeployCardFromReserveDeck(table.game, player, source, GameTextActionId.GENERAL_WHORM_LOATHSOM__DEPLOY_VENTRESS_FROM_RESERVE_DECK, "Luke Skywalker"))
                    byTitle.add(player);
            }
            assertEquals(option.toString(), expected.get(option), String.join(" ", byPersona));
            assertEquals(option.toString(), expected.get(option), String.join(" ", byTitle));
        }
    }
}
