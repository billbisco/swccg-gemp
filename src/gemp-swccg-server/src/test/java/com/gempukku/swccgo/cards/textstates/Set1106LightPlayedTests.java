package com.gempukku.swccgo.cards.textstates;

import com.gempukku.swccgo.cards.effects.RelocateFromLocationToWeatherVane;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.modifiers.querying.Cards;
import org.junit.Test;

import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Original Virtual Set 6 (and 220, 702): each older text is played where it differs from the current card. */
public class Set1106LightPlayedTests extends PlayedTextStateTestBase {
    // ---- 220_10o Thrown Back

    @Test
    public void ThrownBackPrintedShufflesHandForTwoForceNotThree() {
        for (String id : List.of("220_10o", "220_10")) {
            var scn = game(cards("back", id), cards());
            var back = scn.GetLSCard("back");
            scn.StartGame();
            scn.MoveCardsToLSSideOfTable(back);
            for (int i = 1; i <= 16; i++)
                scn.MoveCardsToDSHand(scn.GetDSFiller(i));
            scn.SkipToPhase(Phase.DRAW);
            scn.EnsureLSForcePile(2);
            scn.DrainLSForcePileTo(2);
            String player = scn.GetCurrentPlayer();
            boolean offered = offeredBefore(scn, LS, back, null, () -> !scn.GetCurrentPlayer().equals(player));
            assertEquals(id, id.equals("220_10o"), offered);
            if (offered) {
                int hand = scn.GetDSHandCount();
                assertTrue(hand >= 15);
                scn.LSUseCardAction(back);
                scn.PassAllResponses();
                assertEquals(9, scn.GetDSHandCount());
                assertEquals(0, scn.GetLSForcePileCount());
            }
        }
    }

    // ---- 702_200096 Firepower, 702_203030 Drop!

    @Test
    public void DropPrintedPlacesACardUnderUsedPileEvenWithYourProtocolDroid() {
        for (String id : List.of("702_203030o", "702_203030"))
            for (boolean droid : List.of(false, true)) {
                var scn = game(cards(), cards("drop", id, "droid", "1_194", "protocol", "4_91"));
                var drop = scn.GetDSCard("drop");
                scn.StartGame();
                scn.MoveCardsToDSSideOfTable(drop);
                scn.MoveCardsToDSHand(scn.GetDSFiller(1));
                if (droid) scn.MoveCardsToLocation(dark(scn), scn.GetDSCard("protocol"));
                scn.SkipToDSTurn(Phase.DEPLOY);
                assertEquals(id + droid, !droid || id.endsWith("o"), scn.DSCardActionAvailable(drop, "bottom of Used Pile"));
                if (droid && id.endsWith("o")) {
                    int used = scn.GetDSUsedPileCount();
                    scn.DSUseCardAction(drop, "bottom of Used Pile");
                    chooseUntil(scn, DS, () -> inUsedPile(scn.GetDSFiller(1)), scn.GetDSFiller(1));
                    assertEquals(used + 1, scn.GetDSUsedPileCount());
                }
            }
    }

    // ---- 1106_3o Beldon's Eye

    private static VirtualTableScenario eye(String id, boolean colony) {
        var outside = new StartingSetup() {
            @Override
            public HashMap<String, String> Cards() {
                return cards("colony", "109_4");
            }

            @Override
            public void Setup(VirtualTableScenario scn) {
            }
        };
        var scn = new VirtualTableScenario(cards("eye", id, "outrider", "10_17", "dash", "10_6", "bespin", "5_76"), cards("tie", "1_304", "pilot", "1_171", "cannon", "1_318", "star", "1_301", "turbo", "1_324"),
                20, 20, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                outside, StartingSetup.NoDSShields, "anything_goes");
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("eye"));
        if (colony) scn.MoveCardsToLSSideOfTable(scn.GetLSCard("colony"));
        scn.MoveLocationToTable(scn.GetLSCard("bespin"));
        return scn;
    }

    @Test
    public void BeldonsEyePrintedDeploysTheStarfighterThePilotOrBothForFreeOncePerGame() {
        for (boolean colony : List.of(true, false)) {
            var scn = eye("1106_3o", colony);
            var eye = scn.GetLSCard("eye");
            scn.MoveCardsToLSHand(scn.GetLSCard("outrider"), scn.GetLSCard("dash"));
            ready(scn, LS, Phase.DEPLOY, 1);
            scn.DrainLSForcePileTo(0);
            assertEquals(colony, scn.LSCardActionAvailable(eye, "Deploy starfighter and pilot"));
            assertEquals(colony, scn.LSCardActionAvailable(eye, "Independent starfighter from hand"));
            // the pilot alone needs his starfighter on table
            assertFalse(scn.LSCardActionAvailable(eye, "matching pilot from hand"));
        }
        // both, for free
        var both = eye("1106_3o", true);
        both.MoveCardsToLSHand(both.GetLSCard("outrider"), both.GetLSCard("dash"));
        ready(both, LS, Phase.DEPLOY, 1);
        both.DrainLSForcePileTo(0);
        both.LSUseCardAction(both.GetLSCard("eye"), "Deploy starfighter and pilot");
        both.PassAllResponses();
        both.LSChooseNo();
        choose(both, LS, both.GetLSCard("outrider"));
        if (mayChoose(both, LS, both.GetLSCard("dash"))) choose(both, LS, both.GetLSCard("dash"));
        for (int i = 0; i < 20 && !both.AwaitingDSDeployPhaseActions(); i++) {
            if (mayChoose(both, LS, both.GetLSCard("bespin"))) choose(both, LS, both.GetLSCard("bespin"));
            else both.PassAllResponses();
        }
        assertAtLocation(both.GetLSCard("bespin"), both.GetLSCard("outrider"));
        assertTrue(both.IsAboardAsPilot(both.GetLSCard("outrider"), both.GetLSCard("dash")));
        both.DSPass();
        assertFalse(both.LSCardActionAvailable(both.GetLSCard("eye")));
    }

    @Test
    public void BeldonsEyePrintedDeploysOnlyAMatchingPilotAboardAStarfighterOnTable() {
        var scn = eye("1106_3o", true);
        var outrider = scn.GetLSCard("outrider");
        var dash = scn.GetLSCard("dash");
        scn.MoveCardsToLocation(scn.GetLSCard("bespin"), outrider);
        scn.MoveCardsToLSHand(dash);
        ready(scn, LS, Phase.DEPLOY, 1);
        scn.DrainLSForcePileTo(0);
        scn.LSUseCardAction(scn.GetLSCard("eye"), "matching pilot from hand");
        chooseUntil(scn, LS, () -> scn.IsAboardAsPilot(outrider, dash), dash, outrider);
        stepUntil(scn, () -> scn.AwaitingDSDeployPhaseActions());
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("eye")));
    }

    // ---- 1106_5o Bright Hope

    @Test
    public void BrightHopePrintedDeploysLikeAStarfighterForTwoAndCancelsBattleDestinyForFree() {
        for (String id : List.of("1106_5o", "1106_5")) {
            boolean old = id.endsWith("o");
            var scn = game(cards("hope", id, "corvette", "1_140", "tatooine", "1_127"), cards("devastator", "1_301", "vader", VADER));
            var hope = scn.GetLSCard("hope");
            var tatooine = scn.GetLSCard("tatooine");
            scn.StartGame();
            assertEquals(old ? 3 : 2, hope.getBlueprint().getPower(), 0);
            scn.MoveLocationToTable(tatooine);
            scn.MoveCardsToLocation(tatooine, scn.GetDSCard("devastator"), scn.GetLSCard("corvette"));
            scn.BoardAsPilot(scn.GetDSCard("devastator"), scn.GetDSCard("vader"));
            scn.MoveCardsToLSHand(hope);
            ready(scn, LS, Phase.DEPLOY, 8);
            assertEquals(old ? 2 : 3, pays(scn, LS, hope, tatooine));
            assertEquals(old, scn.game().getModifiersQuerying().isMovesLikeStarfighter(scn.gameState(), hope));
            scn.SkipToPhase(Phase.BATTLE);
            scn.LSInitiateBattle(tatooine);
            scn.DrainLSForcePileTo(0);
            assertEquals(old, offeredBefore(scn, LS, hope, "Cancel", () -> !scn.IsActiveBattle()));
        }
    }

    // ---- 1106_6o, 1106_27o Civil Disorder and its Dark Side twin

    @Test
    public void CivilDisorderPrintedActivatesAForceAndTakesTheTopmostCharacterIntoHand() {
        for (boolean light : List.of(true, false)) {
            String player = light ? LS : DS;
            var scn = game(cards("disorder", "1106_6o", "luke", "1_19", "trooper", "1_28", "barrier", "1_105"),
                    cards("disorder", "1106_27o", "vader", "1_168", "trooper", TROOPER, "barrier", "1_249"));
            var disorder = light ? scn.GetLSCard("disorder") : scn.GetDSCard("disorder");
            var trooper = light ? scn.GetLSCard("trooper") : scn.GetDSCard("trooper");
            var barrier = light ? scn.GetLSCard("barrier") : scn.GetDSCard("barrier");
            var site = light(scn);
            scn.StartGame();
            scn.MoveCardsToSideOfTable(player, disorder);
            scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("vader"));
            scn.MoveCardsToTopOfLostPile(player, trooper, barrier);
            if (light) scn.SkipToLSTurn(Phase.BATTLE);
            else scn.SkipToDSTurn(Phase.BATTLE);
            scn.EnsureForcePile(player, 2);
            if (light) scn.LSUseCardAction(site, "Initiate battle");
            else scn.DSUseCardAction(site, "Initiate battle");
            scn.PassForceUseResponses();
            for (int i = 0; i < 6 && !offered(scn, player, disorder, "Activate 1 Force"); i++)
                scn.PlayerPass(scn.GetDecidingPlayer());
            assertTrue(offered(scn, player, disorder, "Take topmost character"));
            int reserve = light ? scn.GetLSReserveDeckCount() : scn.GetDSReserveDeckCount();
            useWhenOffered(scn, player, disorder, "Activate 1 Force");
            for (int i = 0; i < 6 && !offered(scn, player, disorder, "Take topmost character"); i++)
                scn.PlayerPass(scn.GetDecidingPlayer());
            assertEquals(reserve - 1, light ? scn.GetLSReserveDeckCount() : scn.GetDSReserveDeckCount());
            useWhenOffered(scn, player, disorder, "Take topmost character");
            for (int i = 0; i < 6 && trooper.getZone() != Zone.HAND; i++) {
                if (mayChoose(scn, player, trooper)) choose(scn, player, trooper);
                else scn.PassAllResponses();
            }
            assertInZone(Zone.HAND, trooper);
            assertInZone(Zone.LOST_PILE, barrier);
        }
    }

    // ---- 1106_7o Computer Interface

    @Test
    public void ComputerInterfacePrintedMayBePlayedMoreThanTwiceEachTurn() {
        for (String id : List.of("1106_7o", "1106_7")) {
            var scn = game(cards("a", id, "b", id, "c", id, "lobot", "5_6"), cards());
            scn.StartGame();
            scn.MoveCardsToLocation(light(scn), scn.GetLSCard("lobot"));
            scn.MoveCardsToLSHand(scn.GetLSCard("a"), scn.GetLSCard("b"), scn.GetLSCard("c"));
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.EnsureLSForcePile(4);
            for (String copy : List.of("a", "b", "c")) {
                boolean may = !copy.equals("c") || id.endsWith("o");
                assertEquals(id + copy, may, scn.LSCardPlayAvailable(scn.GetLSCard(copy)));
                if (!may) break;
                var seen = scn.GetTopOfLSReserveDeck();
                scn.LSPlayCard(scn.GetLSCard(copy));
                for (int i = 0; i < 30 && !scn.AwaitingDSControlPhaseActions(); i++) {
                    if (mayChoose(scn, LS, seen) && seen.getZone() != Zone.HAND) choose(scn, LS, seen);
                    else if (scn.LSGetDecision() != null && scn.LSGetDecision().getText().contains("Choose")) {
                        var choices = scn.GetADParamAsList(LS, "cardId");
                        scn.PlayerDecided(LS, scn.LSGetChoiceMin() == 0 || choices == null ? "" : choices.getFirst());
                    }
                    else scn.PassAllResponses();
                }
                scn.DSPass();
            }
        }
    }

    // ---- 1106_10o Hopping Mad

    @Test
    public void HoppingMadPrintedKeepsSavripFromBeingCanceledAtABattlegroundSite() {
        for (boolean battleground : List.of(true, false)) {
            var scn = game(cards("hopping", "1106_10o", "threepio", "1_5", "savrip", "1_55", "room", "1_139"), cards("alter", "1_234", "vader", VADER));
            var savrip = scn.GetLSCard("savrip");
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetLSCard("room"));
            scn.MoveCardsToLSSideOfTable(savrip);
            scn.MoveCardsToLocation(battleground ? light(scn) : scn.GetLSCard("room"), scn.GetLSCard("threepio"));
            scn.AttachCardsTo(scn.GetLSCard("threepio"), scn.GetLSCard("hopping"));
            scn.MoveCardsToDSHand(scn.GetDSCard("alter"));
            scn.MoveCardsToLocation(dark(scn), scn.GetDSCard("vader"));
            scn.SkipToDSTurn(Phase.CONTROL);
            scn.DSPlayCard(scn.GetDSCard("alter"));
            assertTrue(mayChoose(scn, DS, scn.GetLSCard("hopping")));
            assertEquals(!battleground, mayChoose(scn, DS, savrip));
        }
    }

    // ---- 1106_11o Imperial Atrocity

    /** Light Side's own card makes them lose 3 Force in Dark Side's control phase. */
    @Test
    public void ImperialAtrocityPrintedAlsoReducesLossFromYourOwnCard() {
        for (String id : List.of("1106_11o", "1106_11")) {
            var scn = game(cards("atrocity", id, "atrocity2", id, "own", REBEL_TROOPER), cards());
            scn.StartGame();
            scn.MoveCardsToLSSideOfTable(scn.GetLSCard("atrocity"), scn.GetLSCard("atrocity2"));
            scn.MoveCardsToLocation(light(scn), scn.GetLSCard("own"));
            scn.SkipToDSTurn(Phase.CONTROL);
            assertEquals(id, id.endsWith("o") ? 1 : 3, loses(scn, LS, 3, scn.GetLSCard("own")));
        }
    }

    // ---- 1106_17o Princess Leia

    @Test
    public void PrincessLeiaPrintedDownloadsOneCardOncePerTurn() {
        for (String id : List.of("1106_17o", "1106_17")) {
            boolean old = id.endsWith("o");
            var scn = game(cards("leia", id, "sporting", "1_156", "rifle", "7_161", "reflection", "4_33"), cards());
            var leia = scn.GetLSCard("leia");
            var sporting = scn.GetLSCard("sporting");
            scn.StartGame();
            scn.MoveCardsToLocation(light(scn), leia);
            ready(scn, LS, Phase.DEPLOY, 6);
            assertTrue(scn.LSCardActionAvailable(leia, "Leia Of Alderaan or Reflection"));
            search(scn, LS, leia, "matching blaster", sporting);
            chooseUntil(scn, LS, () -> scn.AwaitingDSDeployPhaseActions(), leia);
            assertTrue(scn.IsAttachedTo(leia, sporting));
            scn.DSPass();
            assertEquals(!old, scn.LSCardActionAvailable(leia, "Leia Of Alderaan or Reflection"));
            assertEquals(!old, scn.LSCardActionAvailable(leia, "matching blaster"));
        }
    }

    // ---- 1106_22o Weather Vane

    @Test
    public void WeatherVanePrintedLetsTheOwnerOfTheCharacterDrawACard() {
        for (String id : List.of("1106_22o", "1106_22"))
            for (boolean yours : List.of(true, false)) {
                var scn = game(cards("vane", id, "luke", LUKE), cards("vader", VADER));
                var vane = scn.GetLSCard("vane");
                var character = yours ? scn.GetLSCard("luke") : scn.GetDSCard("vader");
                var source = dark(scn);
                String owner = yours ? LS : DS;
                scn.StartGame();
                scn.MoveCardsToLSSideOfTable(vane);
                scn.MoveCardsToLocation(light(scn), character);
                scn.SkipToDSTurn(Phase.DEPLOY);
                scn.DSExecuteAdHocEffect(source, new RelocateFromLocationToWeatherVane(new TopLevelGameTextAction(source, DS, source.getCardId()), character));
                boolean offered = offeredBefore(scn, owner, vane, "Draw top card", () -> scn.GetCurrentPhase() == Phase.BATTLE);
                assertEquals(id + owner, id.endsWith("o"), offered);
                assertTrue(scn.IsStackedOn(vane, character));
                if (offered) {
                    int hand = yours ? scn.GetLSHandCount() : scn.GetDSHandCount();
                    use(scn, owner, vane, "Draw top card");
                    scn.PassAllResponses();
                    assertEquals(hand + 1, yours ? scn.GetLSHandCount() : scn.GetDSHandCount());
                }
            }
    }

    // ---- 1106_24o Weapons Display

    @Test
    public void WeaponsDisplayPrintedPunishesExclusionsOnlyDuringYourTurn() {
        for (String id : List.of("1106_24o", "1106_24")) {
            var scn = game(cards("display", id, "han", HAN, "bothan", "7_5"), cards("jquille", "6_110"));
            var jquille = scn.GetDSCard("jquille");
            var site = dark(scn);
            scn.StartGame();
            scn.MoveCardsToLSSideOfTable(scn.GetLSCard("display"));
            scn.MoveCardsToLocation(site, jquille, scn.GetLSCard("bothan"), scn.GetLSCard("han"));
            scn.SkipToDSTurn(Phase.BATTLE);
            scn.EnsureDSForcePile(1);
            scn.DSUseCardAction(site, "Initiate battle");
            useWhenOffered(scn, DS, jquille, null);
            scn.DSChooseCard(scn.GetLSCard("bothan"));
            scn.PassAllResponses();
            assertFalse(scn.IsParticipatingInBattle(scn.GetLSCard("bothan")));
            assertEquals(id, !id.endsWith("o"), scn.AwaitingDSForceLossPayment());
        }
    }

    @Test
    public void WeaponsDisplayPrintedMustSelectACardFromLostPileThenRelocatesThatManyCards() {
        for (boolean stack : List.of(true, false)) {
            var scn = game(cards("display", "1106_24o", "xwing", "1_146", "tatooine", "1_127", "han", HAN, "bothan", "7_5", "lost", REBEL_TROOPER), cards("trooper", TROOPER));
            var display = scn.GetLSCard("display");
            var lost = scn.GetLSCard("lost");
            var trooper = scn.GetDSCard("trooper");
            scn.StartGame();
            scn.MoveCardsToLSSideOfTable(display);
            scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
            scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("xwing"));
            scn.MoveCardsToLocation(light(scn), scn.GetLSCard("han"), scn.GetLSCard("bothan"));
            scn.MoveCardsToTopOfLSLostPile(lost);
            scn.MoveCardsToDSHand(trooper);
            ready(scn, DS, Phase.DEPLOY, 5);
            pays(scn, DS, trooper, dark(scn));
            // no "may": the player cannot pass this
            stepUntil(scn, () -> scn.LSDecisionAvailable("Choose where to place"));
            scn.LSChooseOption(stack ? "Stack here" : "Take into hand");
            chooseUntil(scn, LS, () -> lost.getZone() != Zone.LOST_PILE && lost.getZone() != Zone.TOP_OF_LOST_PILE, lost);
            scn.PassAllResponses();
            assertEquals(stack, scn.IsStackedOn(display, lost));
            assertEquals(!stack, lost.getZone() == Zone.HAND);
            scn.SkipToLSTurn(Phase.MOVE);
            scn.DrainLSForcePileTo(0);
            assertEquals(stack, scn.LSCardActionAvailable(display, "Relocate"));
            if (!stack) continue;
            var han = scn.GetLSCard("han");
            search(scn, LS, display, "Relocate", han);
            chooseUntil(scn, LS, () -> han.getAtLocation() == dark(scn), dark(scn));
            stepUntil(scn, () -> scn.AwaitingDSMovePhaseActions());
            scn.DSPass();
            // one card here: one relocation each turn
            assertFalse(scn.LSCardActionAvailable(display, "Relocate"));
        }
    }
}
