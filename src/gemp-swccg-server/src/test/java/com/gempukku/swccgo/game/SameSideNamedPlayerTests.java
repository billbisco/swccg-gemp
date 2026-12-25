package com.gempukku.swccgo.game;

import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.SpotOverride;
import com.gempukku.swccgo.common.TargetingReason;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.state.DuelState;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import com.gempukku.swccgo.logic.effects.BlowAwayEffect;
import com.gempukku.swccgo.logic.effects.CaptureCharacterOnTableEffect;
import com.gempukku.swccgo.logic.effects.DuelEffect;
import com.gempukku.swccgo.logic.modifiers.CancelsGameTextOnSideOfLocationModifier;
import com.gempukku.swccgo.logic.modifiers.EachBattleDestinyModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.timing.StandardEffect;
import com.gempukku.swccgo.logic.timing.PassthruEffect;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.SameSideGameTests.Game;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static com.gempukku.swccgo.game.SameSideGameTests.A;
import static com.gempukku.swccgo.game.SameSideGameTests.ALICE_DARK;
import static com.gempukku.swccgo.game.SameSideGameTests.ALICE_LIGHT;
import static com.gempukku.swccgo.game.SameSideGameTests.B;
import static com.gempukku.swccgo.game.SameSideGameTests.deck;
import static com.gempukku.swccgo.game.SameSideGameTests.location;
import static com.gempukku.swccgo.game.SameSideGameTests.place;
import static com.gempukku.swccgo.game.SameSideGameTests.start;
import static com.gempukku.swccgo.game.SameSideGameTests.toFirstTurn;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * Same-side games: a card that names the Dark Side or Light Side player means its own player by the side printed on it and
 * the opponent by the other side, whatever their seats. Every check is made for both players and with both seatings, and
 * a game of Dark against Light goes by the sides as always.
 */
public class SameSideNamedPlayerTests {
    private static final long[] SEATINGS = {ALICE_DARK, ALICE_LIGHT};

    /** What is checked in one game: the player is the owner of the card. */
    private interface Check {
        void in(Game g, String player, String opponent);
    }

    /** Two decks of one side with the same extra cards; alice starts at the first location and bob at the second. */
    private static void everySeat(String startA, String startB, String[] extra, Check check) {
        for (long seed : SEATINGS)
            for (String player : List.of(A, B)) {
                Game g = start(deck("a", startA, extra), deck("b", startB, extra), seed);
                toFirstTurn(g);
                assertTrue(g.state().isSameSideGame());
                check.in(g, player, g.state().getOpponent(player));
            }
    }

    private static void light(String[] extra, Check check) {
        everySeat("1_138", "1_130", extra, check);
    }

    private static void dark(String[] extra, Check check) {
        everySeat("4_154", "12_176", extra, check);
    }

    private static PhysicalCard card(Game g, String player, String blueprintId) {
        for (PhysicalCard c : g.state().getAllPermanentCards())
            if (c.getBlueprintId(true).equals(blueprintId) && c.getOwner().equals(player) && !c.getZone().isInPlay())
                return c;
        throw new AssertionError(blueprintId + " is not in " + player + "'s deck");
    }

    private static PhysicalCard attach(Game g, String player, String blueprintId, PhysicalCard to) {
        PhysicalCard c = card(g, player, blueprintId);
        g.state().removeCardsFromZone(List.of(c));
        g.state().attachCard(c, to);
        g.state().reapplyAffectingForCard(g.game, c);
        return c;
    }

    private static PhysicalCard putOnTable(Game g, String player, String locationId) {
        // not from the deck, where it could be chosen as the starting location
        PhysicalCard c = g.state().createPhysicalCard(player, VirtualTableScenario._cardLibrary, locationId);
        g.state().addLocationToTable(g.game, c, g.state().getLocationPlacement(g.game, c, null, null).get(0));
        g.state().reapplyAffectingForCard(g.game, c);
        return c;
    }

    /** Carries out an effect of the player as an action of its own; every choice is the first one. */
    private static void carryOut(Game g, String player, PhysicalCard source, java.util.function.Function<TopLevelGameTextAction, StandardEffect> effect) {
        TopLevelGameTextAction action = new TopLevelGameTextAction(source, player, source.getCardId());
        action.setText("Test");
        action.appendEffect(effect.apply(action));
        boolean[] done = {false};
        action.appendEffect(new PassthruEffect(action) {
            @Override
            protected void doPlayEffect(SwccgGame game) {
                done[0] = true;
            }
        });
        g.game.getActionsEnvironment().addActionToStack(action);
        AwaitingDecision phase = null;
        for (String p : List.of(A, B))
            if (g.feedback.getAwaitingDecision(p) != null) {
                phase = g.feedback.getAwaitingDecision(p);
                g.feedback.participantDecided(p);
            }
        assertNotNull(phase);
        g.game.carryOutPendingActionsUntilDecisionNeeded();
        for (int i = 0; i < 200 && !done[0]; i++)
            for (String p : List.of(A, B)) {
                AwaitingDecision d = g.feedback.getAwaitingDecision(p);
                if (d == null || done[0])
                    continue;
                g.feedback.participantDecided(p);
                try {
                    d.decisionMade(d.getText().contains("ptional") ? "" : SameSideGameTests.answer(d));
                } catch (Exception e) {
                    throw new RuntimeException(d.getText(), e);
                }
                g.game.carryOutPendingActionsUntilDecisionNeeded();
            }
        assertTrue("the effect was not carried out", done[0]);
    }

    private static List<Modifier> modifiers(Game g, PhysicalCard card, Class<? extends Modifier> type) {
        List<Modifier> found = new ArrayList<>();
        for (Modifier modifier : card.getBlueprint().getWhileInPlayModifiers(g.game, card))
            if (type.isInstance(modifier))
                found.add(modifier);
        return found;
    }

    private static int lost(Game g, String player) {
        return g.state().getLostPile(player).size();
    }

    // ---- Who loses Force when a location is blown away ----

    private static void assertBlownAwayCosts(String id, int force, boolean light, boolean itsPlayerLoses) {
        String[] extra = {};
        Check check = (g, player, opponent) -> {
            PhysicalCard generators = putOnTable(g, player, id);
            int mine = lost(g, player), theirs = lost(g, opponent);
            // the location itself is lost too, by its owner
            carryOut(g, opponent, card(g, opponent, light ? "1_28" : "1_194"), action -> new BlowAwayEffect(action, generators));
            int myLoss = lost(g, player) - mine, theirLoss = lost(g, opponent) - theirs;
            assertTrue(id + " " + player + ": " + myLoss + " and " + theirLoss, (itsPlayerLoses ? myLoss : theirLoss) >= force);
            assertTrue(id + " " + player + ": " + myLoss + " and " + theirLoss, (itsPlayerLoses ? theirLoss : myLoss) <= 1);
        };
        if (light)
            light(extra, check);
        else
            dark(extra, check);
    }

    @Test
    public void LightSideLosesForceForTheMainPowerGeneratorsMeansTheirPlayerOnALightCard() {
        assertBlownAwayCosts("3_61", 8, true, true);
        assertBlownAwayCosts("210_15", 8, true, true);
        assertBlownAwayCosts("1261_112", 8, true, true);
    }

    @Test
    public void LightSideLosesForceForTheMainPowerGeneratorsMeansTheOpponentOnADarkCard() {
        assertBlownAwayCosts("222_9", 5, false, false);
        assertBlownAwayCosts("1282_8", 3, false, false);
    }

    @Test
    public void DarkSideLosesForceForTheLightDeathStarMeansTheOpponent() {
        light(new String[]{"7_117"}, (g, player, opponent) ->
                assertEquals(opponent, g.state().getPlayerWhoLoses(Side.DARK, card(g, player, "7_117"))));
    }

    @Test
    public void ThatThingsOperationalCostsItsOwnPlayerDoubleForce() {
        dark(new String[]{"9_135"}, (g, player, opponent) ->
                assertEquals(player, g.state().getPlayerCalled(Side.DARK, card(g, player, "9_135"))));
    }

    // ---- Game text that is canceled ----

    @Test
    public void RebelTechCancelsTheHalfThatFacesTheOpponentAtYourYavin4Sites() {
        for (String tech : new String[]{"1103_17", "2210_110"})
            for (long seed : SEATINGS) {
                // Massassi Throne Room is alice's; its Dark half faces bob
                Game g = start(deck("a", "1_138", tech), deck("b", "1_130", tech), seed);
                toFirstTurn(g);
                PhysicalCard throneRoom = location(g, "1_138");
                place(g, B, tech, location(g, "1_130"));
                assertTrue("bob's Rebel Tech is about bob's sites", g.game.getModifiersQuerying().getCardsMarkingGameTextCanceledForPlayer(g.state(), throneRoom, B).isEmpty());
                place(g, A, tech, location(g, "1_130"));
                assertFalse(tech + " seed " + seed, g.game.getModifiersQuerying().getCardsMarkingGameTextCanceledForPlayer(g.state(), throneRoom, B).isEmpty());
                assertTrue(tech + " seed " + seed, g.game.getModifiersQuerying().getCardsMarkingGameTextCanceledForPlayer(g.state(), throneRoom, A).isEmpty());
            }
    }

    @Test
    public void ObiWanCancelsTheHalfOfHisOwnPlayer() {
        for (String obiWan : new String[]{"200_23", "200_145", "601_230"})
            light(new String[]{obiWan}, (g, player, opponent) -> {
                List<Modifier> cancels = modifiers(g, place(g, player, obiWan, location(g, "1_130")), CancelsGameTextOnSideOfLocationModifier.class);
                assertEquals(1, cancels.size());
                assertTrue(cancels.get(0).isForPlayer(player));
                assertFalse(cancels.get(0).isForPlayer(opponent));
            });
    }

    // ---- Modifiers for a named player and cards of a named side ----

    @Test
    public void AhsokaSubtractsFromTheOpponentsBattleDestiny() {
        light(new String[]{"211_59"}, (g, player, opponent) -> {
            List<Modifier> destiny = modifiers(g, place(g, player, "211_59", location(g, "1_130")), EachBattleDestinyModifier.class);
            assertEquals(1, destiny.size());
            assertTrue(destiny.get(0).isForPlayer(opponent));
            assertFalse(destiny.get(0).isForPlayer(player));
        });
    }

    @Test
    public void LevelSixCoreShaftCorridorAddsPowerWhileItsPlayerControlsIt() {
        light(new String[]{"1_19"}, (g, player, opponent) -> {
            PhysicalCard corridor = putOnTable(g, player, "101_1");
            PhysicalCard theirs = place(g, opponent, "1_19", corridor);
            float alone = g.game.getModifiersQuerying().getPower(g.state(), theirs);
            g.state().removeCardsFromZone(List.of(theirs));
            g.state().addCardToZone(theirs, Zone.LOST_PILE, opponent);
            PhysicalCard mine = place(g, player, "1_19", corridor);
            assertEquals("only for its own player", alone + 2, g.game.getModifiersQuerying().getPower(g.state(), mine), 0.001f);
        });
    }

    @Test
    public void DataVaultHoldsStardustWhileTheOpponentOccupiesIt() {
        light(new String[]{"209_18"}, (g, player, opponent) -> {
            PhysicalCard vault = putOnTable(g, player, "209_25");
            PhysicalCard carrier = place(g, player, "1_28", vault);
            attach(g, player, "209_18", carrier);
            PhysicalCard elsewhere = location(g, "1_130");
            assertFalse("the player occupies it", g.game.getModifiersQuerying().mayNotMoveFromLocationToLocationWithoutUsingHyperspeed(g.state(), carrier, vault, elsewhere, false));
            place(g, opponent, "1_28", vault);
            assertTrue("the opponent occupies it", g.game.getModifiersQuerying().mayNotMoveFromLocationToLocationWithoutUsingHyperspeed(g.state(), carrier, vault, elsewhere, false));
        });
    }

    @Test
    public void ADarkSideCharacterOnALightCardIsTheOpponents() {
        // Yoda: no battles where present unless a Dark Side character of ability > 3 is there
        light(new String[]{"4_2", "1_19", "1220_127", "1106_14"}, (g, player, opponent) -> {
            PhysicalCard site = location(g, "1_130");
            place(g, player, "4_2", site);
            place(g, player, "1_19", site);
            assertTrue("your own Luke is no Dark Side character", g.game.getModifiersQuerying().mayNotInitiateBattleAtLocation(g.state(), site, opponent));
            PhysicalCard luke = place(g, opponent, "1_19", site);
            assertFalse(g.game.getModifiersQuerying().mayNotInitiateBattleAtLocation(g.state(), site, opponent));
            for (String leia : new String[]{"1220_127", "1106_14"}) {
                assertTrue(Filters.ofSideCalled(card(g, player, leia), Side.DARK).accepts(g.game, luke));
                assertFalse(Filters.ofSideCalled(card(g, opponent, leia), Side.DARK).accepts(g.game, luke));
            }
        });
    }

    @Test
    public void ALightSideCharacterOnADarkCardIsTheOpponents() {
        for (String jquille : new String[]{"1108_40", "1108_40o", "1230_9"})
            dark(new String[]{jquille}, (g, player, opponent) -> {
                PhysicalCard theirs = place(g, opponent, "1_194", location(g, "12_176"));
                assertTrue(Filters.ofSideCalled(card(g, player, jquille), Side.LIGHT).accepts(g.game, theirs));
                assertFalse(Filters.ofSideCalled(card(g, opponent, jquille), Side.LIGHT).accepts(g.game, theirs));
            });
    }

    // ---- Capturing ----

    @Test
    public void TwoDarkPlayersCaptureEachOthersCards() {
        dark(new String[]{"2_115", "2_111", "1_302", "1_168"}, (g, player, opponent) -> {
            PhysicalCard site = location(g, "12_176");
            PhysicalCard mine = place(g, player, "1_302", site), theirs = place(g, opponent, "1_302", site);
            for (String id : new String[]{"2_115", "2_111"}) {
                PhysicalCard beam = card(g, player, id);
                assertTrue(id, Filters.canBeTargetedBy(beam, TargetingReason.TO_BE_CAPTURED).accepts(g.game, theirs));
                assertFalse(id, Filters.canBeTargetedBy(beam, TargetingReason.TO_BE_CAPTURED).accepts(g.game, mine));
            }
            PhysicalCard vader = place(g, player, "1_168", site), prisoner = place(g, opponent, "1_194", site);
            assertTrue(g.game.getModifiersQuerying().canEscortCaptive(g.state(), vader, prisoner, false));
            assertFalse(g.game.getModifiersQuerying().canEscortCaptive(g.state(), vader, place(g, player, "1_194", site), false));
            carryOut(g, player, card(g, player, "1_194"), action -> new CaptureCharacterOnTableEffect(action, prisoner));
            assertTrue(prisoner.isCaptive());
            assertEquals(vader, prisoner.getEscort());
        });
    }

    @Test
    public void TwoLightPlayersCaptureNothing() {
        light(new String[]{"1_19"}, (g, player, opponent) -> {
            PhysicalCard theirs = place(g, opponent, "1_28", location(g, "1_130"));
            PhysicalCard luke = place(g, player, "1_19", location(g, "1_130"));
            assertFalse(Filters.canBeTargetedBy(luke, TargetingReason.TO_BE_CAPTURED).accepts(g.game, theirs));
            assertFalse(g.game.getModifiersQuerying().canEscortCaptive(g.state(), luke, theirs, false));
        });
    }

    @Test
    public void HypoWorksForEitherDarkPlayer() {
        dark(new String[]{"2_112", "2_93", "1_168"}, (g, player, opponent) -> {
            PhysicalCard site = location(g, "12_176");
            place(g, player, "1_168", site);
            PhysicalCard prisoner = place(g, opponent, "1_194", site);
            carryOut(g, player, card(g, player, "1_194"), action -> new CaptureCharacterOnTableEffect(action, prisoner));
            PhysicalCard hypo = attach(g, player, "2_112", place(g, player, "2_93", site));
            assertTrue(Filters.canSpot(g.game, hypo, SpotOverride.INCLUDE_CAPTIVE, Filters.and(Filters.captive, Filters.presentWith(hypo))));
            g.state().startPlayerTurn(player);
            g.state().setCurrentPhase(com.gempukku.swccgo.common.Phase.CONTROL);
            g.state().addCardToZone(removed(g, opponent), Zone.HAND, opponent);
            assertFalse(hypo.getBlueprint().getTopLevelActions(player, g.game, hypo).isEmpty());
        });
    }

    private static PhysicalCard removed(Game g, String player) {
        PhysicalCard c = card(g, player, "1_194");
        g.state().removeCardsFromZone(List.of(c));
        return c;
    }

    // ---- Duels ----

    @Test
    public void ADuelBelongsToTheOwnersOfTheCharactersNotToTheSeats() {
        String[] duels = {"5_129", "1240_37", "2240_37", "2240_1037", "2240_2037", "1261_39"};
        for (String id : duels)
            dark(new String[]{id, "1_168"}, (g, player, opponent) -> {
                PhysicalCard site = location(g, "12_176");
                PhysicalCard mine = place(g, player, "1_168", site), theirs = place(g, opponent, "1_194", site);
                PhysicalCard source = card(g, player, id);
                carryOut(g, player, source, action -> {
                    return new DuelEffect(action, mine, theirs, source.getBlueprint().getDuelDirections(g.game));
                });
                String log = SameSideGameTests.log(g);
                // Vader (ability 6) against a stormtrooper (ability 1): the totals are listed under their own players
                assertTrue(id + "\n" + log, log.contains(player + "'s final duel total"));
                assertTrue(id + "\n" + log, log.contains(opponent + "'s final duel total"));
                assertNull(g.state().getDuelState());
            });
    }

    @Test
    public void DuelStateNamesTheOwners() {
        dark(new String[]{"5_129", "1_168"}, (g, player, opponent) -> {
            PhysicalCard mine = place(g, player, "1_168", location(g, "12_176")), theirs = place(g, opponent, "1_194", location(g, "12_176"));
            PhysicalCard source = card(g, player, "5_129");
            DuelState duel = new DuelState(g.game, player, source, location(g, "12_176"), mine, theirs, source.getBlueprint().getDuelDirections(g.game));
            assertEquals(player, duel.getDarkPlayer());
            assertEquals(opponent, duel.getLightPlayer());
            assertEquals(mine, duel.getCharacter(player));
            assertEquals(theirs, duel.getCharacter(opponent));
        });
    }

    // ---- Dark against Light ----

    @Test
    public void DarkAgainstLightGoesByTheSides() {
        Game g = start(deck("a", "2_143", "1_168"), deck("b", "1_138", "1_19", "4_2"), ALICE_DARK);
        toFirstTurn(g);
        PhysicalCard vader = card(g, A, "1_168"), luke = card(g, B, "1_19");
        for (PhysicalCard any : new PhysicalCard[]{vader, luke}) {
            assertEquals(A, g.state().getPlayerCalled(Side.DARK, any));
            assertEquals(B, g.state().getPlayerCalled(Side.LIGHT, any));
            assertEquals(List.of(A), g.state().getPlayersCalled(Side.DARK, any));
        }
        assertEquals(Side.DARK, g.state().getDeckSide(A));
        assertEquals(Side.LIGHT, g.state().getDeckSide(B));
        assertTrue(g.state().isCapturableBy(luke, vader));
        assertFalse(g.state().isCapturableBy(vader, luke));
        assertEquals(A, g.state().getCapturingPlayer(luke));
        assertTrue(Filters.ofSideCalled(luke, Side.DARK).accepts(g.game, vader));
        assertFalse(Filters.ofSideCalled(vader, Side.DARK).accepts(g.game, luke));
        assertNull(g.game.getSameSideDeckSide());
    }
}
