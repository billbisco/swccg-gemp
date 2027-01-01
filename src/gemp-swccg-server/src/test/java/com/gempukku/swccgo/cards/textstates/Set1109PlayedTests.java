package com.gempukku.swccgo.cards.textstates;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.DrawDestinyEffect;
import com.gempukku.swccgo.logic.effects.LoseCardFromTableEffect;
import com.gempukku.swccgo.logic.modifiers.AddsBattleDestinyModifier;
import com.gempukku.swccgo.logic.modifiers.PowerModifier;
import org.junit.Test;

import java.util.List;
import java.util.function.Function;

import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Original Virtual Set 9: each older text is played where it differs from the current card. */
public class Set1109PlayedTests extends PlayedTextStateTestBase {
    /** Takes default choices until a just drawn destiny lets the player use the card; false if the battle ends first. */
    private static boolean inBattleOffered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        return offeredBefore(scn, player, card, text, () -> !scn.IsActiveBattle());
    }

    // ---- 1109_5o Count Me In

    @Test
    public void CountMeInPrintedDeploysForFreeAndRetrievesTwoForce() {
        var scn = game(cards("count", "1109_5o", "leia", "1_17"), cards());
        var count = scn.GetLSCard("count");
        scn.StartGame();
        scn.MoveCardsToLocation(light(scn), scn.GetLSCard("leia"));
        scn.MoveCardsToLSHand(count);
        for (int i = 1; i <= 4; i++) scn.MoveCardsToTopOfLSLostPile(scn.GetLSFiller(i));
        ready(scn, LS, Phase.DEPLOY, 1);
        scn.DrainLSForcePileTo(0);
        int lost = scn.GetLSLostPileCount();
        scn.LSDeployCard(count);
        chooseUntil(scn, LS, () -> scn.AwaitingDSDeployPhaseActions(), scn.GetLSCard("leia"));
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("leia"), count));
        assertEquals(lost - 2, scn.GetLSLostPileCount());
    }

    /** Dark Side draws battle destiny at Chasm Walkway: with ability 3 (a single draw is enabled ad hoc) or 6. */
    @Test
    public void CountMeInPrintedCancelsBattleDestinyOfAWeakOpponentAtNonNabooSites() {
        for (String character : List.of("1_178", VADER)) {
            var scn = game(cards("count", "1109_5o", "leia", "1_17", "han", HAN), cards("character", character));
            var site = light(scn);
            scn.StartGame();
            scn.MoveCardsToLocation(site, scn.GetLSCard("leia"), scn.GetDSCard("character"));
            scn.AttachCardsTo(scn.GetLSCard("leia"), scn.GetLSCard("count"));
            scn.ApplyAdHocModifier(new AddsBattleDestinyModifier(site, 1, DS));
            scn.SkipToDSTurn(Phase.BATTLE);
            scn.EnsureDSForcePile(2);
            scn.DSStartBattleAndSkipToWeaponsSegment(site);
            int ability = scn.GetDSAbilityAtLocation(site);
            scn.PrepareDSDestiny(4);
            scn.PrepareDSDestiny(4);
            int destiny = 0;
            for (int i = 0; i < 60 && scn.IsActiveBattle(); i++) {
                destiny = Math.max(destiny, scn.GetDSTotalDestiny());
                step(scn);
            }
            assertEquals(character, ability > 3, destiny > 0);
        }
    }

    @Test
    public void CountMeInPrintedIsPlacedInLostPileToCancelACharacterWeaponDestiny() {
        var scn = game(cards("count", "1109_5o", "leia", "1_17", "luke", LUKE), cards("vader", VADER, "saber", "1_324"));
        var count = scn.GetLSCard("count");
        var luke = scn.GetLSCard("luke");
        scn.StartGame();
        scn.MoveCardsToLocation(light(scn), scn.GetLSCard("leia"), luke, scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetLSCard("leia"), count);
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("saber"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.EnsureDSForcePile(3);
        scn.DSStartBattleAndSkipToWeaponsSegment(light(scn));
        scn.PrepareDSDestiny(1);
        scn.PrepareDSDestiny(6);
        use(scn, DS, scn.GetDSCard("saber"), "Fire");
        chooseUntil(scn, DS, () -> offered(scn, LS, count, "Place in Lost Pile"), luke);
        use(scn, LS, count, "Place in Lost Pile");
        for (int i = 0; i < 20 && !scn.GetCurrentDecision().getText().contains("Weapons segment"); i++) step(scn);
        assertInZone(Zone.LOST_PILE, count);
        assertFalse(luke.isHit());
    }

    // ---- 1109_9o General Solo

    @Test
    public void GeneralSoloPrintedLetsBothPlayersActivateTwoForceInstead() {
        var scn = game(cards("solo", "1109_9o"), cards("vader", VADER));
        var solo = scn.GetLSCard("solo");
        scn.StartGame();
        scn.MoveCardsToLocation(light(scn), solo, scn.GetDSCard("vader"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureLSForcePile(4);
        scn.LSStartBattleAndSkipToWeaponsSegment(light(scn));
        int lsForce = scn.GetLSForcePileCount();
        int dsForce = scn.GetDSForcePileCount();
        use(scn, LS, solo, "Both players may activate");
        stepUntil(scn, () -> scn.LSDecisionAvailable("Choose Force to activate"));
        scn.LSDecided(2);
        stepUntil(scn, () -> scn.DSDecisionAvailable("Choose Force to activate"));
        scn.DSDecided(1);
        stepUntil(scn, () -> scn.GetCurrentDecision().getText().contains("egment"));
        assertEquals(lsForce - 1 + 2, scn.GetLSForcePileCount());
        assertEquals(dsForce + 1, scn.GetDSForcePileCount());
        for (int i = 0; i < 3 && !scn.GetDecidingPlayer().equals(LS); i++) scn.PlayerPass(DS);
        assertFalse(scn.LSCardActionAvailable(solo, "Both players"));
        assertFalse(scn.LSCardActionAvailable(solo, "Play an Interrupt"));
    }

    // ---- 1109_10o I'm With You Too

    @Test
    public void ImWithYouTooPrintedCancelsBattleDestinyAtAnyLocation() {
        for (String id : List.of("1109_10o", "1109_10")) {
            // Luke is on Cloud City; the battle is on Tatooine
            var scn = game(cards("with", id, "luke", LUKE, "obi", "1_21"), cards("vader", VADER));
            var with = scn.GetLSCard("with");
            scn.StartGame();
            scn.MoveCardsToLocation(light(scn), scn.GetLSCard("luke"));
            scn.AttachCardsTo(scn.GetLSCard("luke"), with);
            scn.MoveCardsToLocation(dark(scn), scn.GetLSCard("obi"), scn.GetDSCard("vader"));
            scn.SkipToDSTurn(Phase.BATTLE);
            scn.EnsureDSForcePile(2);
            scn.DSInitiateBattle(dark(scn));
            boolean offered = inBattleOffered(scn, LS, with, "cancel battle destiny");
            assertEquals(id, id.endsWith("o"), offered);
            if (!offered) continue;
            int lost = scn.GetLSLostPileCount();
            use(scn, LS, with, "cancel battle destiny");
            payAll(scn);
            assertEquals(lost + 3, scn.GetLSLostPileCount());
        }
    }

    @Test
    public void ImWithYouTooPrintedDeploysOnAnEpisodeOneThroneRoomAndShufflesForACaptiveLuke() {
        for (String id : List.of("1109_10o", "1109_10")) {
            boolean old = id.endsWith("o");
            var scn = game(cards("with", id, "luke", LUKE, "theed", "12_83"), cards("vader", VADER, "emperor", "9_109"));
            var with = scn.GetLSCard("with");
            var theed = scn.GetLSCard("theed");
            scn.StartGame();
            scn.MoveLocationToTable(theed);
            scn.MoveCardsToLocation(dark(scn), scn.GetDSCard("vader"));
            scn.MoveCardsToLSHand(with);
            ready(scn, LS, Phase.DEPLOY, 5);
            assertEquals(id, old, scn.LSDeployAvailable(with));
            if (!old) continue;
            scn.LSDeployCard(with);
            chooseUntil(scn, LS, () -> scn.IsAttachedTo(theed, with), theed);
            stepUntil(scn, () -> scn.AwaitingDSDeployPhaseActions());
            scn.DSPass();
            assertFalse(scn.LSCardActionAvailable(with, "Shuffle"));
            scn.MoveCardsToLocation(dark(scn), scn.GetLSCard("luke"));
            scn.CaptureCardWith(scn.GetDSCard("vader"), scn.GetLSCard("luke"));
            scn.MoveCardsToLocation(theed, scn.GetDSCard("emperor"));
            ready(scn, LS, Phase.CONTROL, 1);
            use(scn, LS, with, "Shuffle opponent's Reserve Deck");
            scn.PassAllResponses();
            scn.DSPass();
            assertFalse(scn.LSCardActionAvailable(with, "Shuffle"));
        }
    }

    // ---- 1109_12o Jedi Lightsaber

    @Test
    public void JediLightsaberPrintedDeploysOnAnyJediMasterAndIgnoresJediCouncilChamber() {
        for (String id : List.of("1109_12o", "1109_12")) {
            boolean old = id.endsWith("o");
            // a Jedi Master who is neither Mace nor Yoda
            var scn = game(cards("saber", id, "mundi", "12_21", "luke", LUKE, "chamber", "12_76", "blue", "1_155"), cards());
            var saber = scn.GetLSCard("saber");
            var mundi = scn.GetLSCard("mundi");
            scn.StartGame();
            assertTrue(Filters.Jedi_Master.accepts(scn.game(), mundi));
            scn.MoveLocationToTable(scn.GetLSCard("chamber"));
            scn.MoveCardsToLocation(light(scn), mundi, scn.GetLSCard("luke"));
            scn.MoveCardsToLSHand(saber);
            ready(scn, LS, Phase.DEPLOY, 5);
            assertEquals(id, old, scn.LSDeployAvailable(saber));
            if (!old) continue;
            scn.LSDeployCard(saber);
            assertFalse(mayChoose(scn, LS, scn.GetLSCard("luke")));
            chooseUntil(scn, LS, () -> scn.IsAttachedTo(mundi, saber), mundi);
            scn.PassAllResponses();
            assertTrue(query(scn).isLocationGameTextCanceledForPlayer(scn.gameState(), scn.GetLSCard("chamber"), DS));
            assertFalse(query(scn).isLocationGameTextCanceledForPlayer(scn.gameState(), scn.GetLSCard("chamber"), LS));
            // so this non-unique lightsaber's Force drain bonus is not canceled
            ready(scn, LS, Phase.CONTROL, 1);
            float drain = drainAmount(scn, light(scn), LS);
            scn.LSForceDrainAt(light(scn));
            useWhenOffered(scn, LS, saber, "Add 1 to Force drain");
            scn.PassAllResponses();
            assertEquals(drain + 1, scn.GetForceDrainTotal(), 0);
        }
    }

    @Test
    public void JediLightsaberPrintedHitsACharacterButLosesADroid() {
        for (boolean droid : List.of(true, false)) {
            var scn = game(cards("saber", "1109_12o", "mace", "14_18"), cards("target", droid ? "2_99" : TROOPER, "vader", VADER));
            var saber = scn.GetLSCard("saber");
            var target = scn.GetDSCard("target");
            scn.StartGame();
            assertEquals(droid, Filters.droid.accepts(scn.game(), target));
            scn.MoveCardsToLocation(light(scn), scn.GetLSCard("mace"), target, scn.GetDSCard("vader"));
            scn.AttachCardsTo(scn.GetLSCard("mace"), saber);
            scn.SkipToLSTurn(Phase.BATTLE);
            scn.EnsureLSForcePile(3);
            scn.LSStartBattleAndSkipToWeaponsSegment(light(scn));
            scn.PrepareLSDestiny(6);
            scn.PrepareLSDestiny(6);
            use(scn, LS, saber, droid ? "Fire at droid" : "Fire");
            chooseUntil(scn, LS, () -> target.isHit() || target.getZone() == Zone.LOST_PILE || target.getZone() == Zone.TOP_OF_LOST_PILE, target);
            assertEquals(!droid, target.isHit() && target.getZone() == Zone.AT_LOCATION);
            if (!droid) assertEquals(0, scn.GetForfeit(target));
        }
    }

    // ---- 1109_14o Mace Windu

    @Test
    public void MaceWinduPrintedTakesDeflectionAndOrLightsaberTwicePerGameAndDeploysForSix() {
        var scn = game(cards("mace", "1109_14o", "deflection", "6_61", "deflection2", "6_61", "deflection3", "6_61", "saber", "1109_12"), cards());
        var mace = scn.GetLSCard("mace");
        scn.StartGame();
        scn.MoveCardsToLSHand(mace);
        ready(scn, LS, Phase.DEPLOY, 8);
        inReserveDeck(scn, scn.GetLSCard("deflection"), scn.GetLSCard("deflection2"), scn.GetLSCard("deflection3"), scn.GetLSCard("saber"));
        assertEquals(6, pays(scn, LS, mace, light(scn)));
        scn.DSPass();
        search(scn, LS, mace, "Blaster Deflection and/or Jedi Lightsaber", scn.GetLSCard("deflection"));
        chooseUntil(scn, LS, () -> scn.AwaitingDSDeployPhaseActions(), scn.GetLSCard("saber"));
        assertEquals(2, scn.GetLSHand().stream().filter(card -> card.getTitle().contains("Deflection") || card.getTitle().contains("Jedi Lightsaber")).count());
        scn.DSPass();
        search(scn, LS, mace, "Blaster Deflection and/or Jedi Lightsaber", List.of("deflection", "deflection2", "deflection3").stream().map(scn::GetLSCard).filter(card -> card.getZone() != Zone.HAND).findFirst().orElseThrow());
        stepUntil(scn, () -> scn.AwaitingDSDeployPhaseActions());
        assertEquals(3, scn.GetLSHand().stream().filter(card -> card.getTitle().contains("Deflection") || card.getTitle().contains("Jedi Lightsaber")).count());
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(mace));
    }

    // ---- 1109_15o Mon Mothma

    @Test
    public void MonMothmaPrintedAddsHerAbilityToOrSubtractsItFromAnEpicEventDestiny() {
        for (String choice : List.of("Add", "Subtract", "neither")) {
            var scn = game(cards("mothma", "1109_15o", "run", "2_42", "notEpic", "1_28"), cards());
            var mothma = scn.GetLSCard("mothma");
            scn.StartGame();
            scn.MoveCardsToLocation(light(scn), mothma, scn.GetLSCard("notEpic"));
            scn.MoveCardsToLSSideOfTable(scn.GetLSCard("run"));
            ready(scn, LS, Phase.CONTROL, 3);
            int force = scn.GetLSForcePileCount();
            var source = scn.GetLSCard(choice.equals("neither") ? "notEpic" : "run");
            float[] total = {-1};
            var action = new TopLevelGameTextAction(source, LS, source.getCardId());
            action.appendEffect(new DrawDestinyEffect(action, LS) {
                @Override
                protected void destinyDraws(SwccgGame game, List<PhysicalCard> destinyCardDraws, List<Float> destinyDrawValues, Float totalDestiny) {
                    total[0] = totalDestiny;
                }
            });
            scn.PrepareLSDestiny(5);
            scn.carryOutEffectInPhaseActionByPlayer(LS, action);
            String text = choice.equals("neither") ? "Epic Event destiny" : choice;
            boolean offered = offeredBefore(scn, LS, mothma, text, () -> total[0] >= 0);
            assertEquals(!choice.equals("neither"), offered);
            if (offered) use(scn, LS, mothma, text);
            stepUntil(scn, () -> total[0] >= 0);
            assertEquals(choice.equals("Add") ? 9 : choice.equals("Subtract") ? 1 : 5, total[0], 0);
            assertEquals(force - (offered ? 1 : 0), scn.GetLSForcePileCount());
        }
    }

    // ---- 1109_16o No Questions Asked

    @Test
    public void NoQuestionsAskedPrintedHelpsAlienPilotsAndAddsBattleDestinyWithCorellia() {
        for (boolean corellia : List.of(true, false)) {
            var scn = game(cards("asked", "1109_16o", "ywing", "1_147", "alien", "10_6", "corellia", "2_61", "guard", "1_146", "tatooine", "1_127"), cards("tie", "1_304", "star", "1_302"));
            var tatooine = scn.GetLSCard("tatooine");
            var ywing = scn.GetLSCard("ywing");
            scn.StartGame();
            scn.MoveCardsToLSSideOfTable(scn.GetLSCard("asked"));
            scn.MoveLocationToTable(tatooine);
            scn.MoveLocationToTable(scn.GetLSCard("corellia"));
            if (corellia) scn.MoveCardsToLocation(scn.GetLSCard("corellia"), scn.GetLSCard("guard"));
            scn.MoveCardsToLocation(tatooine, ywing, scn.GetDSCard("star"));
            assertEquals(0, immuneToAttritionLessThan(scn, ywing), 0);
            scn.BoardAsPilot(ywing, scn.GetLSCard("alien"));
            assertEquals(4, immuneToAttritionLessThan(scn, ywing), 0);
            scn.SkipToLSTurn(Phase.BATTLE);
            scn.EnsureLSForcePile(2);
            scn.LSStartBattleAndSkipToWeaponsSegment(tatooine);
            assertEquals(corellia ? 1 : 0, query(scn).getNumDestinyDrawsToTotalPowerOnly(scn.gameState(), LS, false, false));
        }
    }

    // ---- 1109_17o Quick Draw

    @Test
    public void QuickDrawPrintedFiresALightsaberAtAVehicleForTwoForceWithDestinyMinusOne() {
        for (String id : List.of("1109_17o", "1109_17")) {
            boolean old = id.endsWith("o");
            var scn = game(cards("quick", id, "luke", LUKE, "saber", "1_155"), cards("walker", "3_156", "pilot", "1_180"));
            var saber = scn.GetLSCard("saber");
            var walker = scn.GetDSCard("walker");
            scn.StartGame();
            scn.MoveCardsToLSSideOfTable(scn.GetLSCard("quick"));
            scn.MoveCardsToLocation(dark(scn), scn.GetLSCard("luke"), walker);
            scn.BoardAsPilot(walker, scn.GetDSCard("pilot"));
            scn.AttachCardsTo(scn.GetLSCard("luke"), saber);
            scn.SkipToLSTurn(Phase.BATTLE);
            scn.EnsureLSForcePile(6);
            scn.LSStartBattleAndSkipToWeaponsSegment(dark(scn));
            int force = scn.GetLSForcePileCount();
            assertTrue(scn.LSCardActionAvailable(saber, "Fire"));
            scn.PrepareLSDestiny(4);
            scn.PrepareLSDestiny(4);
            scn.LSUseCardAction(saber);
            for (int i = 0; i < 6 && scn.GetLSForcePileCount() == force; i++) {
                if (mayChoose(scn, LS, walker)) scn.LSChooseCard(walker);
                else step(scn);
            }
            assertEquals(id, old ? 2 : 1, force - scn.GetLSForcePileCount());
        }
    }

    @Test
    public void QuickDrawPrintedSavesOneLostCharacterWeaponEachTurnForFree() {
        for (String id : List.of("1109_17o", "1109_17")) {
            boolean old = id.endsWith("o");
            var scn = game(cards("quick", id, "luke", LUKE, "saber", "1_155", "blaster", "1_152"), cards());
            var quick = scn.GetLSCard("quick");
            var source = light(scn);
            scn.StartGame();
            scn.MoveCardsToLSSideOfTable(quick);
            scn.MoveCardsToLocation(source, scn.GetLSCard("luke"));
            scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("saber"), scn.GetLSCard("blaster"));
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.DrainLSForcePileTo(0);
            for (String weapon : List.of("saber", "blaster")) {
                var lost = scn.GetLSCard(weapon);
                scn.LSExecuteAdHocEffect(source, new LoseCardFromTableEffect(new TopLevelGameTextAction(source, LS, source.getCardId()), lost));
                boolean offered = offeredBefore(scn, LS, quick, "Used Pile", () -> scn.AwaitingDSControlPhaseActions());
                assertEquals(id + weapon, old && weapon.equals("saber"), offered);
                if (offered) {
                    use(scn, LS, quick, "Used Pile");
                    stepUntil(scn, () -> scn.AwaitingDSControlPhaseActions());
                }
                assertEquals(offered, inUsedPile(lost));
                scn.DSPass();
            }
        }
    }

    // ---- 1109_19o Superficial Damage, 1109_39o Inconsequential Losses

    @Test
    public void SuperficialDamageAndItsTwinPrintedSendAnyLostWeaponToItsOwnersUsedPile() {
        for (boolean light : List.of(true, false))
            for (boolean old : List.of(true, false)) {
                String id = (light ? "1109_19" : "1109_39") + (old ? "o" : "");
                var scn = game(cards("effect", light ? id : "1_28", "luke", LUKE, "blaster", "1_152", "saber", "1_155"), cards("effect", light ? TROOPER : id, "vader", VADER, "rifle", "1_312"));
                String player = light ? LS : DS;
                var source = light(scn);
                scn.StartGame();
                scn.MoveCardsToSideOfTable(player, light ? scn.GetLSCard("effect") : scn.GetDSCard("effect"));
                scn.MoveCardsToLocation(source, scn.GetLSCard("luke"), scn.GetDSCard("vader"));
                scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("blaster"), scn.GetLSCard("saber"));
                scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("rifle"));
                scn.SkipToLSTurn(Phase.CONTROL);
                for (var weapon : List.of(scn.GetLSCard("blaster"), scn.GetDSCard("rifle"), scn.GetLSCard("saber"))) {
                    scn.LSExecuteAdHocEffect(source, new LoseCardFromTableEffect(new TopLevelGameTextAction(source, LS, source.getCardId()), weapon));
                    stepUntil(scn, () -> scn.AwaitingDSControlPhaseActions());
                    assertEquals(id + weapon.getTitle(), old && weapon != scn.GetLSCard("saber"), inUsedPile(weapon));
                    scn.DSPass();
                }
            }
    }

    @Test
    public void SuperficialDamageAndItsTwinPrintedDownloadOneWeaponEachDeployPhase() {
        for (boolean light : List.of(true, false)) {
            String player = light ? LS : DS;
            var scn = game(cards("effect", light ? "1109_19o" : "1_28", "ship1", "1_146", "ship2", "1_146", "w1", "7_162", "w2", "7_162", "system", "1_127"),
                    cards("effect", light ? TROOPER : "1109_39o", "ship1", "1_304", "ship2", "1_304", "w1", "9_181", "w2", "9_181"));
            Function<String, PhysicalCardImpl> card = name -> light ? scn.GetLSCard(name) : scn.GetDSCard(name);
            var system = scn.GetLSCard("system");
            scn.StartGame();
            scn.MoveLocationToTable(system);
            scn.MoveCardsToSideOfTable(player, card.apply("effect"));
            scn.MoveCardsToHand(card.apply("ship1"), card.apply("ship2"));
            ready(scn, player, Phase.DEPLOY, 10);
            inReserveDeck(scn, card.apply("w1"), card.apply("w2"));
            for (String ship : List.of("ship1", "ship2")) {
                if (light) scn.LSDeployCard(card.apply(ship));
                else scn.DSDeployCard(card.apply(ship));
                choose(scn, player, system);
                boolean offered = offeredBefore(scn, player, card.apply("effect"), "Deploy a weapon for free",
                        () -> light ? scn.AwaitingDSDeployPhaseActions() : scn.AwaitingLSDeployPhaseActions());
                assertEquals(player + ship, ship.equals("ship1"), offered);
                if (offered) {
                    use(scn, player, card.apply("effect"), "Deploy a weapon for free");
                    chooseUntil(scn, player, () -> light ? scn.AwaitingDSDeployPhaseActions() : scn.AwaitingLSDeployPhaseActions(), card.apply("w1"), card.apply("ship1"));
                    assertTrue(card.apply("w1").getAttachedTo() == card.apply("ship1") || card.apply("w2").getAttachedTo() == card.apply("ship1"));
                }
                scn.PlayerPass(light ? DS : LS);
            }
        }
    }

    // ---- 1109_23o Tydirium

    @Test
    public void TydiriumPrintedLetsCharactersBoardAnywhereAndScoutPilotsForTwoLess() {
        for (String id : List.of("1109_23o", "1109_23")) {
            boolean old = id.endsWith("o");
            var scn = game(cards("tydirium", id, "han", HAN, "scout", "8_24"), cards("deathstar", "2_143"));
            var tydirium = scn.GetLSCard("tydirium");
            var han = scn.GetLSCard("han");
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetDSCard("deathstar"));
            assertEquals(0, scn.GetIconCount(scn.GetDSCard("deathstar"), Icon.LIGHT_FORCE));
            scn.MoveCardsToLocation(scn.GetDSCard("deathstar"), tydirium);
            scn.MoveCardsToLSHand(han);
            ready(scn, LS, Phase.DEPLOY, 8);
            scn.LSDeployCard(han);
            // unpiloted, so Light Side has no presence there
            assertEquals(id, old, mayChoose(scn, LS, tydirium));
            if (!old) continue;
            choose(scn, LS, tydirium);
            stepUntil(scn, () -> han.getAttachedTo() == tydirium);
            assertEquals(han.getBlueprint().getDeployCost(), deployCost(scn, han, tydirium), 0);
            var scout = scn.GetLSCard("scout");
            assertTrue(Filters.and(Filters.scout, Filters.pilot).accepts(scn.game(), scout));
            assertEquals(scout.getBlueprint().getDeployCost() - 2, deployCost(scn, scout, tydirium), 0);
        }
    }

    @Test
    public void TydiriumPrintedTakesNoBattleDamageAloneAtASystem() {
        for (boolean alone : List.of(true, false)) {
            var scn = game(cards("tydirium", "1109_23o", "han", HAN, "xwing", "1_146"), cards("star", "1_302", "tatooine", "1_289"));
            var tatooine = scn.GetDSCard("tatooine");
            scn.StartGame();
            scn.MoveLocationToTable(tatooine);
            scn.MoveCardsToLocation(tatooine, scn.GetLSCard("tydirium"), scn.GetDSCard("star"));
            scn.BoardAsPilot(scn.GetLSCard("tydirium"), scn.GetLSCard("han"));
            if (!alone) scn.MoveCardsToLocation(tatooine, scn.GetLSCard("xwing"));
            scn.ApplyAdHocModifier(new PowerModifier(tatooine, scn.GetDSCard("star"), 6));
            scn.SkipToDSTurn(Phase.BATTLE);
            scn.EnsureDSForcePile(2);
            scn.DSInitiateBattle(tatooine);
            float damage = 0;
            for (int i = 0; i < 60 && scn.IsActiveBattle(); i++) {
                if (scn.IsReachedDamageSegment()) damage = Math.max(damage, scn.GetUnpaidLSBattleDamage());
                step(scn);
            }
            assertEquals(alone, damage == 0);
        }
    }

    // ---- 1109_25o Wicket

    @Test
    public void WicketPrintedMovesEwoksAndRebelScoutsForFreeOnEndor() {
        for (String id : List.of("1109_25o", "1109_25")) {
            var scn = game(cards("wicket", id, "village", "8_71", "forest", "8_74", "ewok", "8_16", "scout", "8_10", "luke", LUKE), cards());
            var village = scn.GetLSCard("village");
            var forest = scn.GetLSCard("forest");
            scn.StartGame();
            scn.MoveLocationToTable(village);
            scn.MoveLocationToTable(forest);
            scn.MoveCardsToLocation(village, scn.GetLSCard("wicket"), scn.GetLSCard("ewok"), scn.GetLSCard("scout"), scn.GetLSCard("luke"));
            scn.SkipToLSTurn(Phase.DEPLOY);
            scn.DrainLSForcePileTo(0);
            scn.SkipToPhase(Phase.MOVE);
            for (String name : List.of("ewok", "scout", "luke"))
                assertEquals(id + name, id.endsWith("o") && !name.equals("luke"), scn.LSMoveAvailable(scn.GetLSCard(name)));
        }
    }

    // ---- 1109_32o Dreaded Imperial Starfleet

    @Test
    public void DreadedImperialStarfleetPrintedDownloadsAnyTieSquadronForTwoLess() {
        // Death Star Assault Squadron has neither of the icons that the current text needs
        for (String squadron : List.of("2_153", "7_303")) {
            var scn = game(cards(), cards("dreaded", "1109_32o", "isd", "1_302", "squadron", squadron, "tatooine", squadron.equals("7_303") ? "2_143" : "1_289"));
            var tatooine = scn.GetDSCard("tatooine");
            var squad = scn.GetDSCard("squadron");
            scn.StartGame();
            scn.MoveLocationToTable(tatooine);
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("dreaded"));
            scn.MoveCardsToDSHand(scn.GetDSCard("isd"));
            ready(scn, DS, Phase.DEPLOY, 20);
            inReserveDeck(scn, squad);
            scn.DSDeployCard(scn.GetDSCard("isd"));
            choose(scn, DS, tatooine);
            for (int i = 0; i < 10 && !offered(scn, DS, scn.GetDSCard("dreaded"), "Deploy a squadron there"); i++) step(scn);
            int force = scn.GetDSForcePileCount();
            search(scn, DS, scn.GetDSCard("dreaded"), "Deploy a squadron there", squad);
            stepUntil(scn, () -> scn.AwaitingLSDeployPhaseActions());
            assertAtLocation(tatooine, squad, scn.GetDSCard("isd"));
            assertEquals(squadron, squadron.equals("2_153") ? 0 : squad.getBlueprint().getDeployCost().intValue() - 2, force - scn.GetDSForcePileCount());
        }
    }

    // ---- 1109_34o Establish Secret Base

    @Test
    public void EstablishSecretBasePrintedDownloadsTheNamedCards() {
        for (String id : List.of("1109_34o", "1109_34")) {
            var scn = game(cards(), cards("base", id, "endor", "8_157", "bunker", "8_160", "scout", "8_92", "dyer", "8_93", "hewex", "8_105", "renz", "8_103", "order", "8_123", "tracking", "8_130", "command", "8_133", "aratech", "8_117", "motti", "1_164"));
            var base = scn.GetDSCard("base");
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetDSCard("endor"));
            scn.MoveLocationToTable(scn.GetDSCard("bunker"));
            scn.MoveCardsToLocation(scn.GetDSCard("bunker"), scn.GetDSCard("scout"));
            scn.AttachCardsTo(scn.GetDSCard("endor"), base);
            ready(scn, DS, Phase.DEPLOY, 10);
            for (String name : List.of("dyer", "hewex", "renz", "order", "aratech", "motti")) inReserveDeck(scn, scn.GetDSCard(name));
            look(scn, DS, base, null);
            for (String name : List.of("dyer", "hewex", "renz")) assertEquals(id + name, id.endsWith("o"), mayChoose(scn, DS, scn.GetDSCard(name)));
            assertFalse(mayChoose(scn, DS, scn.GetDSCard("motti")));
            if (!id.endsWith("o")) continue;
            chooseUntil(scn, DS, () -> scn.GetDSCard("dyer").getZone() == Zone.AT_LOCATION, scn.GetDSCard("dyer"), scn.GetDSCard("bunker"));
        }
    }
}
