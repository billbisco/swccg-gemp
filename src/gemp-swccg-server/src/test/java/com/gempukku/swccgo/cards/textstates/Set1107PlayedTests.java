package com.gempukku.swccgo.cards.textstates;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.modifiers.querying.Cards;
import org.junit.Test;

import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Original Virtual Set 7: each older text is played where it differs from the current card. */
public class Set1107PlayedTests extends PlayedTextStateTestBase {
    // ---- 1107_1o Chewbacca, Protector

    @Test
    public void ChewbaccaPrintedHelpsLeiaFromARelatedSiteToo() {
        for (String id : List.of("1107_1o", "1107_1"))
            for (String where : List.of("same", "related", "unrelated")) {
                var scn = game(cards("chewie", id, "leia", "1_17"), cards("corridor", "5_173"));
                var chewie = scn.GetLSCard("chewie");
                var leia = scn.GetLSCard("leia");
                scn.StartGame();
                scn.MoveLocationToTable(scn.GetDSCard("corridor"));
                scn.MoveCardsToLocation(light(scn), chewie);
                scn.MoveCardsToLocation(where.equals("same") ? light(scn) : where.equals("related") ? scn.GetDSCard("corridor") : dark(scn), leia);
                ready(scn, LS, Phase.CONTROL, 4);
                boolean helps = where.equals("same") || where.equals("related") && id.endsWith("o");
                assertEquals(id + where, helps, query(scn).isProhibitedFromHavingGameTextCanceled(scn.gameState(), leia));
                assertEquals(id + where, helps, scn.LSCardActionAvailable(chewie, "bottom card of Force Pile"));
                if (!helps) continue;
                int force = scn.GetLSForcePileCount();
                int hand = scn.GetLSHandCount();
                use(scn, LS, chewie, "bottom card of Force Pile");
                scn.PassAllResponses();
                assertEquals(force - 1, scn.GetLSForcePileCount());
                assertEquals(hand + 1, scn.GetLSHandCount());
            }
    }

    @Test
    public void ChewbaccaPrintedDownloadsOneCardEachDeployPhase() {
        var scn = game(cards("chewie", "1107_1o", "boushh", "110_1", "ax", "6_90"), cards("scout", "3_156"));
        var chewie = scn.GetLSCard("chewie");
        var boushh = scn.GetLSCard("boushh");
        scn.StartGame();
        scn.MoveCardsToLocation(light(scn), chewie);
        ready(scn, LS, Phase.DEPLOY, 8);
        scn.MoveCardsToTopOfLSReserveDeck(boushh);
        assertTrue(scn.LSCardActionAvailable(chewie, "Vibro-Ax"));
        use(scn, LS, chewie, "Deploy Boushh");
        scn.PassAllResponses();
        scn.LSChooseCard(boushh);
        scn.LSChooseCard(light(scn));
        scn.PassAllResponses();
        assertAtLocation(light(scn), boushh);
        scn.DSPass();
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSCardActionAvailable(chewie, "Deploy Boushh"));
        assertFalse(scn.LSCardActionAvailable(chewie, "Vibro-Ax"));
    }

    // ---- 1107_2o Dash Rendar

    @Test
    public void DashPrintedDrawsBattleDestinyAgainstAnyCombatVehicle() {
        for (String id : List.of("1107_2o", "1107_2")) {
            var scn = game(cards("dash", id, "rogue1", "3_66", "droid", "7_3"), cards("scout", "3_156", "alien", "6_103", "mos", "1_295"));
            var mos = scn.GetDSCard("mos");
            scn.StartGame();
            scn.MoveLocationToTable(mos);
            scn.MoveCardsToLocation(mos, scn.GetLSCard("rogue1"), scn.GetLSCard("droid"), scn.GetDSCard("scout"));
            scn.BoardAsPilot(scn.GetLSCard("rogue1"), scn.GetLSCard("dash"));
            scn.BoardAsPilot(scn.GetDSCard("scout"), scn.GetDSCard("alien"));
            scn.SkipToPhase(Phase.BATTLE);
            scn.DSStartBattleAndSkipToWeaponsSegment(mos);
            assertEquals(id, id.endsWith("o") ? 1 : 0, scn.GetLSBattleDestinyCount());
        }
    }

    // ---- 1107_6o Leebo

    @Test
    public void LeeboPrintedPutsTheCardInForcePileForOneForceOrLosesItForALostForce() {
        for (String choice : List.of("Use 1 Force", "Lose 1 Force", "Leave it")) {
            var scn = game(cards("leebo", "1107_6o"), cards("top", TROOPER));
            var leebo = scn.GetLSCard("leebo");
            var top = scn.GetDSCard("top");
            scn.StartGame();
            scn.MoveCardsToLocation(light(scn), leebo);
            ready(scn, LS, Phase.CONTROL, 3);
            scn.MoveCardsToTopOfDSReserveDeck(top);
            int force = scn.GetLSForcePileCount();
            int lost = scn.GetLSLostPileCount();
            use(scn, LS, leebo, "Peek at top");
            for (int i = 0; i < 10 && !scn.LSDecisionAvailable("Choose what to do"); i++)
                scn.PlayerPass(scn.GetDecidingPlayer());
            var options = scn.LSGetMultipleChoices();
            scn.LSChooseOption(options.stream().filter(option -> option.startsWith(choice)).findFirst().orElseThrow());
            payAll(scn);
            boolean used = choice.startsWith("Use");
            boolean lostIt = choice.startsWith("Lose");
            assertEquals(choice, used, List.of(Zone.FORCE_PILE, Zone.TOP_OF_FORCE_PILE).contains(top.getZone()));
            assertEquals(choice, lostIt, List.of(Zone.LOST_PILE, Zone.TOP_OF_LOST_PILE).contains(top.getZone()));
            assertEquals(choice, lost + (lostIt ? 1 : 0), scn.GetLSLostPileCount());
            assertEquals(choice, force - (used ? 1 : 0), scn.GetLSForcePileCount());
        }
    }

    @Test
    public void LeeboPrintedAddsTwoToPowerOfAnythingHePilots() {
        var scn = game(cards("leebo", "1107_6o", "outrider", "10_17"), cards("tatooine", "1_289"));
        var outrider = scn.GetLSCard("outrider");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), outrider);
        int power = outrider.getBlueprint().getPower().intValue();
        scn.BoardAsPilot(outrider, scn.GetLSCard("leebo"));
        assertEquals(power + 2, scn.GetPower(outrider));
    }

    // ---- 1107_10o, 1107_10o1 Tawss Khaa; 1107_12o Bane Malar

    /** X counts the cards stacked on Weapons Display (V), also those stacked after Tawss Khaa arrived. */
    @Test
    public void TawssKhaaOlderTextsAddXToPowerAtABattlegroundAndToAForceDrain() {
        for (String id : List.of("1107_10o", "1107_10o1")) {
            var scn = game(cards("tawss", id, "display", "1106_24o", "a", REBEL_TROOPER, "b", REBEL_TROOPER, "room", "1_139"), cards());
            var tawss = scn.GetLSCard("tawss");
            var display = scn.GetLSCard("display");
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetLSCard("room"));
            scn.MoveCardsToLSSideOfTable(display);
            scn.MoveCardsToLocation(light(scn), tawss);
            int power = scn.GetPower(tawss);
            scn.StackCardsOn(display, scn.GetLSCard("a"));
            assertEquals(id, power + 1, scn.GetPower(tawss));
            scn.StackCardsOn(display, scn.GetLSCard("b"));
            assertEquals(id, power + 2, scn.GetPower(tawss));
            ready(scn, LS, Phase.CONTROL, 1);
            float drain = drainAmount(scn, light(scn), LS);
            scn.LSForceDrainAt(light(scn));
            useWhenOffered(scn, LS, tawss, "Add X to Force drain");
            scn.PassAllResponses();
            assertEquals(id, drain + 2, scn.GetForceDrainTotal(), 0);
            payAll(scn);
            // once per game
            ready(scn, LS, Phase.CONTROL, 1);
            scn.LSForceDrainAt(light(scn));
            assertFalse(offeredBefore(scn, LS, tawss, "Add X to Force drain", () -> !scn.IsActiveForceDrain()));
            scn.MoveCardsToLocation(scn.GetLSCard("room"), tawss);
            assertEquals(id, power, scn.GetPower(tawss));
        }
    }

    @Test
    public void TawssKhaaPrintedProtectsForceDrainsFromANonBattlegroundTheErratumDoesNot() {
        for (String id : List.of("1107_10o", "1107_10o1"))
            for (boolean battleground : List.of(true, false)) {
                var scn = game(cards("tawss", id, "hut", "1_134"), cards("trooper", TROOPER));
                var hut = scn.GetLSCard("hut");
                scn.StartGame();
                // no Dark Side icons: not a battleground
                scn.MoveLocationToTable(hut);
                var here = battleground ? dark(scn) : hut;
                scn.MoveCardsToLocation(here, scn.GetLSCard("tawss"));
                for (var site : List.of(hut, dark(scn)))
                    assertEquals(id + battleground, battleground || id.equals("1107_10o"),
                            query(scn).cantCancelForceDrainAtLocation(scn.gameState(), site, scn.GetDSCard("trooper"), DS, LS));
                assertFalse(query(scn).cantCancelForceDrainAtLocation(scn.gameState(), light(scn), scn.GetDSCard("trooper"), DS, LS));
            }
    }

    @Test
    public void BaneMalarPrintedDeploysForTwoAddsXAndProtectsForceDrainsAtRelatedSites() {
        for (String id : List.of("1107_12o", "1107_12")) {
            boolean old = id.endsWith("o");
            var scn = game(cards("trooper", REBEL_TROOPER), cards("bane", id, "firepower", "1106_34o", "a", TROOPER, "b", TROOPER, "cantina", "1_290"));
            var bane = scn.GetDSCard("bane");
            var cantina = scn.GetDSCard("cantina");
            scn.StartGame();
            scn.MoveLocationToTable(cantina);
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("firepower"));
            scn.StackCardsOn(scn.GetDSCard("firepower"), scn.GetDSCard("a"), scn.GetDSCard("b"));
            scn.MoveCardsToDSHand(bane);
            ready(scn, DS, Phase.DEPLOY, 5);
            assertEquals(old ? 2 : 3, pays(scn, DS, bane, dark(scn)));
            assertTrue(query(scn).cantCancelForceDrainAtLocation(scn.gameState(), dark(scn), scn.GetLSCard("trooper"), LS, DS));
            assertEquals(old, query(scn).cantCancelForceDrainAtLocation(scn.gameState(), cantina, scn.GetLSCard("trooper"), LS, DS));
            ready(scn, DS, Phase.CONTROL, 1);
            float drain = drainAmount(scn, dark(scn), DS);
            scn.DSForceDrainAt(dark(scn));
            boolean offered = offeredBefore(scn, DS, bane, "Add X to Force drain", () -> !scn.IsActiveForceDrain());
            assertEquals(old, offered);
            if (!old) continue;
            use(scn, DS, bane, "Add X to Force drain");
            scn.PassAllResponses();
            assertEquals(drain + 2, scn.GetForceDrainTotal(), 0);
        }
    }

    // ---- 1107_11o, 1107_11o1 Uh-oh!

    private static final String[] BAND = {"1_9", "2_13", "2_7", "6_11", "6_21"};

    /** Figrin D'an's power, forfeit and destiny with this many other musicians, with the Effect on table or in hand. */
    private static int[] figrin(String id, int others, boolean onTable, boolean atClakdor) {
        var scn = game(cards("uhoh", id, "m0", BAND[0], "m1", BAND[1], "m2", BAND[2], "m3", BAND[3], "m4", BAND[4], "clakdor", "2_60", "xwing", "1_146"), cards());
        scn.StartGame();
        var figrin = scn.GetLSCard("m0");
        if (onTable) scn.MoveCardsToLSSideOfTable(scn.GetLSCard("uhoh"));
        for (int i = 0; i <= others; i++) {
            assertTrue(BAND[i], Filters.musician.accepts(scn.game(), scn.GetLSCard("m" + i)));
            scn.MoveCardsToLocation(light(scn), scn.GetLSCard("m" + i));
        }
        if (atClakdor) {
            scn.MoveLocationToTable(scn.GetLSCard("clakdor"));
            scn.MoveCardsToLocation(scn.GetLSCard("clakdor"), scn.GetLSCard("xwing"));
        }
        return new int[]{scn.GetPower(figrin), scn.GetForfeit(figrin), scn.GetDestiny(figrin)};
    }

    @Test
    public void UhOhOlderTextsCountTheOtherMusiciansPresent() {
        for (String id : List.of("1107_11o", "1107_11o1", "1107_11")) {
            for (int others : List.of(0, 1, 3, 4)) {
                int bonus = id.equals("1107_11o") ? others : id.equals("1107_11o1") ? Math.min(3, others) : 0;
                int[] without = figrin(id, others, false, false);
                int[] with = figrin(id, others, true, false);
                assertEquals(id + others, without[0] + bonus, with[0]);
                assertEquals(id + others, without[1] + bonus, with[1]);
                assertEquals(id + others, without[2], with[2]);
            }
            assertEquals(id, figrin(id, 0, false, true)[2] + (id.equals("1107_11") ? 0 : 2), figrin(id, 0, true, true)[2]);
        }
    }

    @Test
    public void UhOhOlderTextsForbidNeverTellMeTheOdds() {
        for (String id : List.of("1107_11o", "1107_11o1", "1107_11")) {
            var scn = game(cards("uhoh", id, "odds", "4_27"), cards());
            scn.StartGame();
            scn.MoveCardsToLSSideOfTable(scn.GetLSCard("uhoh"));
            assertEquals(id, !id.equals("1107_11"), query(scn).isPlayingCardProhibited(scn.gameState(), scn.GetLSCard("odds"), false));
        }
    }

    @Test
    public void UhOhPrintedRetrievesForAnySiteTheErratumOnlyForBattlegrounds() {
        for (String id : List.of("1107_11o", "1107_11o1")) {
            // the War Room is not a battleground
            var scn = game(cards("uhoh", id, "m0", BAND[0], "m1", BAND[1], "room", "1_139"), cards());
            var uhoh = scn.GetLSCard("uhoh");
            scn.StartGame();
            scn.MoveCardsToLSSideOfTable(uhoh);
            scn.MoveLocationToTable(scn.GetLSCard("room"));
            scn.MoveCardsToLocation(light(scn), scn.GetLSCard("m0"));
            scn.MoveCardsToLocation(scn.GetLSCard("room"), scn.GetLSCard("m1"));
            for (int i = 1; i <= 4; i++) scn.MoveCardsToTopOfLSLostPile(scn.GetLSFiller(i));
            scn.SkipToLSTurn(Phase.CONTROL);
            int lost = scn.GetLSLostPileCount();
            use(scn, LS, uhoh, "Retrieve Force");
            scn.PassAllResponses();
            assertEquals(id, lost - (id.equals("1107_11o") ? 2 : 1), scn.GetLSLostPileCount());
            scn.DSPass();
            assertFalse(scn.LSCardActionAvailable(uhoh, "Retrieve Force"));
        }
    }

    @Test
    public void UhOhPrintedDownloadsOncePerTurnTheErratumWithoutLimit() {
        for (String id : List.of("1107_11o", "1107_11o1")) {
            var scn = game(cards("uhoh", id, "m0", BAND[0], "neb", "7_34", "clakdor", "2_60"), cards());
            var uhoh = scn.GetLSCard("uhoh");
            scn.StartGame();
            scn.MoveCardsToLSSideOfTable(uhoh);
            ready(scn, LS, Phase.DEPLOY, 6);
            inReserveDeck(scn, scn.GetLSCard("neb"), scn.GetLSCard("clakdor"));
            search(scn, LS, uhoh, "from Reserve Deck", scn.GetLSCard("m0"));
            chooseUntil(scn, LS, () -> scn.AwaitingDSDeployPhaseActions(), light(scn));
            assertAtLocation(light(scn), scn.GetLSCard("m0"));
            scn.DSPass();
            assertEquals(id, id.equals("1107_11o1"), scn.LSCardActionAvailable(uhoh, "from Reserve Deck"));
        }
    }

    // ---- 1107_14o Flagship Operations

    @Test
    public void FlagshipOperationsPrintedCountsOnlyUniqueTies() {
        for (String id : List.of("1107_14o", "1107_14"))
            for (boolean unique : List.of(true, false)) {
                var scn = game(cards("luke", LUKE), cards("flagship", id, "a", unique ? "1_299" : "1_304", "b", unique ? "1_300" : "1_304", "pa", "1_180", "pb", "1_180", "tatooine", "1_289", "vader", VADER));
                var tatooine = scn.GetDSCard("tatooine");
                scn.StartGame();
                scn.MoveLocationToTable(tatooine);
                scn.AttachCardsTo(tatooine, scn.GetDSCard("flagship"));
                scn.MoveCardsToLocation(tatooine, scn.GetDSCard("a"), scn.GetDSCard("b"));
                scn.BoardAsPilot(scn.GetDSCard("a"), scn.GetDSCard("pa"));
                scn.BoardAsPilot(scn.GetDSCard("b"), scn.GetDSCard("pb"));
                scn.MoveCardsToLocation(dark(scn), scn.GetDSCard("vader"), scn.GetLSCard("luke"));
                scn.SkipToDSTurn(Phase.BATTLE);
                scn.EnsureDSForcePile(1);
                scn.DSStartBattleAndSkipToWeaponsSegment(dark(scn));
                assertEquals(id + unique, unique || !id.endsWith("o"), scn.DSCardActionAvailable(scn.GetDSCard("flagship"), "Add 3 to total power"));
            }
    }

    // ---- 1107_15o Frustration

    private static VirtualTableScenario frustration(String id, boolean objective) {
        var outside = new StartingSetup() {
            @Override
            public HashMap<String, String> Cards() {
                return cards("agents", "10_29");
            }

            @Override
            public void Setup(VirtualTableScenario scn) {
            }
        };
        var scn = new VirtualTableScenario(cards("luke", LUKE, "obiwan", "1_21"),
                cards("frustration", id, "xizor", "10_45", "guri", "10_41", "r2", "2_99", "ship", "1_301", "system", "1_282", "a", TROOPER, "b", "1_164", "c", "1_172"),
                20, 20, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, outside, "anything_goes");
        scn.StartGame();
        if (objective) {
            var agents = scn.GetDSCard("agents");
            scn.MoveCardsToDSSideOfTable(agents);
            agents.setFlipped(true);
            assertTrue(agents.isFlipped());
        }
        return scn;
    }

    @Test
    public void FrustrationPrintedNeedsVengeanceOfTheDarkPrinceToReorder() {
        for (String id : List.of("1107_15o", "1107_15"))
            for (boolean objective : List.of(true, false)) {
                var scn = frustration(id, objective);
                var card = scn.GetDSCard("frustration");
                scn.MoveLocationToTable(scn.GetDSCard("system"));
                scn.MoveCardsToLocation(scn.GetDSCard("system"), scn.GetDSCard("ship"));
                scn.BoardAsPassenger(scn.GetDSCard("ship"), scn.GetDSCard("r2"));
                scn.MoveCardsToDSHand(card);
                scn.SkipToDSTurn(Phase.CONTROL);
                scn.EnsureDSForcePile(10);
                scn.SkipToPhase(Phase.DRAW);
                scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("c"), scn.GetDSCard("b"), scn.GetDSCard("a"));
                use(scn, DS, scn.GetDSCard("r2"), "Peek at top 3 cards of Reserve Deck");
                boolean offered = offeredBefore(scn, DS, card, "Peek at and reorder top 3", () -> scn.AwaitingLSDrawPhaseActions());
                assertEquals(id + objective, objective || !id.endsWith("o"), offered);
                if (!id.endsWith("o") || !offered) continue;
                scn.DSPlayCard(card, "Peek at and reorder top 3");
                for (String next : List.of("b", "a", "c")) choose(scn, DS, scn.GetDSCard(next));
                stepUntil(scn, () -> scn.DSDecisionAvailable("into hand?"));
                assertEquals(scn.GetDSCard("c"), scn.GetTopOfDSReserveDeck());
                scn.DSChooseYes();
                scn.PassAllResponses();
                assertInZone(Zone.HAND, scn.GetDSCard("c"));
            }
    }

    @Test
    public void FrustrationPrintedRetrievesTheBottomCardOfLostPileIntoHand() {
        var scn = frustration("1107_15o", false);
        var card = scn.GetDSCard("frustration");
        scn.MoveCardsToLocation(dark(scn), scn.GetLSCard("luke"), scn.GetLSCard("obiwan"), scn.GetDSCard("xizor"), scn.GetDSCard("guri"));
        scn.MoveCardsToDSHand(card);
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("a"), scn.GetDSCard("b"));
        var bottom = scn.GetDSLostPile().getLast();
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.EnsureDSForcePile(6);
        scn.DSInitiateBattle(dark(scn));
        for (int i = 0; i < 10 && !offered(scn, DS, card, "Add 5"); i++) scn.PlayerPass(scn.GetDecidingPlayer());
        scn.DSPlayCard(card, "Add 5 to total battle destiny");
        stepUntil(scn, () -> scn.DSDecisionAvailable("Retrieve the bottom card"));
        scn.DSChooseYes();
        scn.PassAllResponses();
        assertEquals(Zone.HAND, bottom.getZone());
        scn.PrepareDSDestiny(2);
        scn.SkipToEndOfPowerSegment(true);
        assertEquals(7, scn.GetDSTotalDestiny());
    }

    // ---- 1107_19o Slave I

    @Test
    public void SlaveIPrintedReactsOnlyWithBobaFettOfDestinyBelowThree() {
        // 5_91 has destiny 1, 13_59 (a [Maintenance] card) and Bossk are not the same thing
        for (String id : List.of("1107_19o", "1107_19", "1220_79"))
            for (String pilot : List.of("5_91", "13_59", "4_92")) {
                boolean fett = !pilot.equals("4_92");
                var scn = game(cards("luke", LUKE, "xwing", "1_146"), cards("slave", id, "pilot", pilot, "tie", "4_173", "tatooine", "1_289"));
                var slave = scn.GetDSCard("slave");
                var hunter = scn.GetDSCard("pilot");
                var tatooine = scn.GetDSCard("tatooine");
                scn.StartGame();
                scn.MoveLocationToTable(tatooine);
                scn.MoveCardsToLocation(tatooine, scn.GetLSCard("xwing"), scn.GetDSCard("tie"));
                scn.BoardAsPilot(scn.GetLSCard("xwing"), scn.GetLSCard("luke"));
                scn.MoveCardsToDSHand(slave, hunter);
                scn.SkipToLSTurn(Phase.BATTLE);
                scn.EnsureLSForcePile(2);
                scn.DrainDSForcePileTo(0);
                boolean may = fett && (id.endsWith("o") ? hunter.getBlueprint().getDestiny() < 3 : !pilot.equals("13_59"));
                scn.LSUseCardAction(tatooine, "Initiate battle");
                assertEquals(id + pilot, may, offeredBefore(scn, DS, slave, null, () -> scn.GetCurrentPhase() == Phase.MOVE));
                if (!may) continue;
                scn.DSUseCardAction(slave);
                chooseUntil(scn, DS, () -> scn.IsAboardAsPilot(slave, hunter), tatooine, hunter);
                assertAtLocation(tatooine, slave);
                assertEquals(0, scn.GetDSForcePileCount());
            }
    }
}
