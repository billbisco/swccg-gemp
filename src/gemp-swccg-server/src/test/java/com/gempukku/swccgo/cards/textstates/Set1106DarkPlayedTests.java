package com.gempukku.swccgo.cards.textstates;

import com.gempukku.swccgo.cards.effects.RelocateFromLocationToWeatherVane;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.LoseForceEffect;
import com.gempukku.swccgo.logic.modifiers.ForceDrainModifier;
import com.gempukku.swccgo.logic.modifiers.ForceLossModifier;
import org.junit.Test;

import java.util.List;

import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Original Virtual Set 6 Dark Side (and 702): each older text is played where it differs from the current card. */
public class Set1106DarkPlayedTests extends PlayedTextStateTestBase {
    // ---- Firepower: 702_200096, 1106_34o

    /** Light Side deployed a trooper and did not battle; Dark Side controls Marketplace and the Tatooine system. */
    private static VirtualTableScenario endOfLightTurn(String id) {
        var scn = game(cards("trooper", REBEL_TROOPER, "tatooine", "1_127"), cards("shield", id, "tie", "1_304", "vader", VADER, "guard", TROOPER, "lost", TROOPER));
        var trooper = scn.GetLSCard("trooper");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("shield"));
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetDSCard("tie"));
        scn.MoveCardsToLocation(dark(scn), scn.GetDSCard("vader"), scn.GetDSCard("guard"));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("lost"));
        scn.MoveCardsToLSHand(trooper);
        ready(scn, LS, Phase.DEPLOY, 5);
        pays(scn, LS, trooper, light(scn));
        return scn;
    }

    @Test
    public void FirepowerBlankedRetrievesOneForce() {
        var scn = endOfLightTurn("702_200096");
        var firepower = scn.GetDSCard("shield");
        assertTrue(offeredBefore(scn, DS, firepower, "Retrieve 1 Force", () -> scn.GetCurrentPlayer().equals(DS)));
        int lost = scn.GetDSLostPileCount();
        scn.DSUseCardAction(firepower, "Retrieve 1 Force");
        scn.PassAllResponses();
        assertEquals(lost - 1, scn.GetDSLostPileCount());
    }

    @Test
    public void FirepowerPunishesMovingAwayDuringYourTurn() {
        for (String id : List.of("702_200096", "1106_34o")) {
            var scn = game(cards("escape", "1_88", "xwing", "1_146", "tatooine", "1_127", "kessel", "1_126"), cards("shield", id, "star", "1_302"));
            var tatooine = scn.GetLSCard("tatooine");
            scn.StartGame();
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("shield"));
            scn.MoveLocationToTable(tatooine);
            scn.MoveLocationToTable(scn.GetLSCard("kessel"));
            scn.MoveCardsToLocation(tatooine, scn.GetLSCard("xwing"), scn.GetDSCard("star"));
            scn.MoveCardsToLSHand(scn.GetLSCard("escape"));
            scn.SkipToDSTurn(Phase.CONTROL);
            scn.EnsureDSForcePile(3);
            scn.EnsureLSForcePile(3);
            scn.SkipToPhase(Phase.BATTLE);
            scn.DSUseCardAction(tatooine, "Initiate battle");
            scn.PassForceUseResponses();
            scn.LSPlayCard(scn.GetLSCard("escape"));
            scn.PassAllResponsesUntil("Force to lose");
            int lost = scn.GetLSLostPileCount();
            scn.LSPayRemainingForceLossFromReserveDeck();
            assertEquals(id, lost + 2, scn.GetLSLostPileCount());
        }
    }

    @Test
    public void FirepowerPrintedMustSelectACardFromLostPileThenRelocatesThatManyCards() {
        for (boolean stack : List.of(true, false)) {
            var scn = endOfLightTurn("1106_34o");
            var firepower = scn.GetDSCard("shield");
            var lost = scn.GetDSCard("lost");
            var guard = scn.GetDSCard("guard");
            stepUntil(scn, () -> scn.DSDecisionAvailable("Choose where to place"));
            scn.DSChooseOption(stack ? "Stack here" : "Take into hand");
            chooseUntil(scn, DS, () -> lost.getZone() != Zone.LOST_PILE && lost.getZone() != Zone.TOP_OF_LOST_PILE, lost);
            scn.PassAllResponses();
            assertEquals(stack, scn.IsStackedOn(firepower, lost));
            assertEquals(!stack, lost.getZone() == Zone.HAND);
            scn.SkipToDSTurn(Phase.MOVE);
            scn.DrainDSForcePileTo(0);
            assertEquals(stack, scn.DSCardActionAvailable(firepower, "Relocate"));
            if (!stack) continue;
            search(scn, DS, firepower, "Relocate", guard);
            chooseUntil(scn, DS, () -> guard.getAtLocation() == light(scn), light(scn));
        }
    }

    // ---- 1106_30o Boba Fett's Blaster Rifle

    @Test
    public void BlasterRiflePrintedTargetsAnAdjacentSiteAndHitsVehicles() {
        for (String id : List.of("1106_30o", "1106_30")) {
            boolean old = id.endsWith("o");
            var scn = game(cards("luke", LUKE, "speeder", "3_69"), cards("rifle", id, "boba", "5_91", "trooper", TROOPER, "beach", "1_290"));
            var rifle = scn.GetDSCard("rifle");
            scn.StartGame();
            scn.MoveCardsToLocation(light(scn), scn.GetDSCard("boba"), scn.GetLSCard("luke"), scn.GetLSCard("speeder"));
            scn.AttachCardsTo(scn.GetDSCard("boba"), rifle);
            scn.SkipToDSTurn(Phase.BATTLE);
            scn.EnsureDSForcePile(3);
            scn.DSStartBattleAndSkipToWeaponsSegment(light(scn));
            assertEquals(old, scn.DSCardActionAvailable(rifle, "Fire at vehicle"));
            if (!old) continue;
            scn.PrepareDSDestiny(6);
            search(scn, DS, rifle, "Fire at vehicle", scn.GetLSCard("speeder"));
            scn.PassWeaponFireWithDestinyDraw();
            scn.PassAllResponses();
            assertTrue(scn.GetLSCard("speeder").isHit());
        }
    }

    @Test
    public void BlasterRiflePrintedHoldsOpponentHereDuringBattlesAndDownloadsAnEffectAboutJabba() {
        for (String id : List.of("1106_30o", "1106_30")) {
            boolean old = id.endsWith("o");
            var scn = game(cards("luke", LUKE), cards("rifle", id, "boba", "5_91", "bounty", "1106_40", "rack", "1_211"));
            var rifle = scn.GetDSCard("rifle");
            var luke = scn.GetLSCard("luke");
            scn.StartGame();
            scn.MoveCardsToLocation(light(scn), scn.GetDSCard("boba"), luke);
            scn.AttachCardsTo(scn.GetDSCard("boba"), rifle);
            ready(scn, DS, Phase.DEPLOY, 6);
            assertEquals(old, scn.DSCardActionAvailable(rifle, "Deploy Effect"));
            if (!old) continue;
            inReserveDeck(scn, scn.GetDSCard("bounty"), scn.GetDSCard("rack"));
            use(scn, DS, rifle, "Deploy Effect");
            scn.PassAllResponses();
            assertTrue(mayChoose(scn, DS, scn.GetDSCard("bounty")));
            assertFalse(mayChoose(scn, DS, scn.GetDSCard("rack")));
            scn.DSChooseCard(scn.GetDSCard("bounty"));
            chooseUntil(scn, DS, () -> scn.GetDSCard("bounty").getZone().isInPlay() && scn.GetCurrentDecision().getText().contains("Deploy action"), scn.GetDSCard("boba"), light(scn));
            scn.SkipToPhase(Phase.BATTLE);
            assertFalse(mayNotMoveAway(scn, luke));
            scn.DSStartBattleAndSkipToWeaponsSegment(light(scn));
            assertTrue(mayNotMoveAway(scn, luke));
        }
    }

    // ---- 1106_31o Captain Bewil

    @Test
    public void CaptainBewilPrintedDeploysForOne() {
        for (String id : List.of("1106_31o", "1106_31")) {
            boolean old = id.endsWith("o");
            var scn = game(cards(), cards("bewil", id, "access", "5_122", "interrupt", "1_239", "corridor", "5_173"));
            var bewil = scn.GetDSCard("bewil");
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetDSCard("corridor"));
            scn.MoveCardsToDSHand(bewil);
            ready(scn, DS, Phase.DEPLOY, 6);
            assertEquals(old ? 1 : 3, pays(scn, DS, bewil, dark(scn)));
            scn.LSPass();
            search(scn, DS, bewil, "Restricted Access", scn.GetDSCard("access"));
            scn.PassAllResponses();
            chooseUntil(scn, DS, () -> scn.AwaitingLSDeployPhaseActions(), dark(scn), light(scn), scn.GetDSCard("corridor"));
            assertTrue(scn.GetDSCard("access").getZone().isInPlay() || scn.GetDSCard("access").isInserted());
            stepUntil(scn, () -> scn.AwaitingLSDeployPhaseActions());
            scn.LSPass();
            assertFalse(scn.DSCardActionAvailable(bewil, "Restricted Access"));
        }
    }

    // ---- 1106_32o, 1106_32o1 Despair

    @Test
    public void DespairOlderTextsStopMovementDuringYourWholeTurn() {
        for (String id : List.of("1106_32o", "1106_32o1", "1106_32")) {
            var scn = game(cards("luke", LUKE, "han", HAN), cards("despair", id, "vader", VADER));
            scn.StartGame();
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("despair"));
            scn.MoveCardsToLocation(dark(scn), scn.GetDSCard("vader"));
            scn.MoveCardsToLocation(light(scn), scn.GetLSCard("han"));
            scn.CaptureCardWith(scn.GetDSCard("vader"), scn.GetLSCard("luke"));
            scn.FreezeCard(scn.GetLSCard("luke"));
            for (Phase phase : List.of(Phase.CONTROL, Phase.BATTLE, Phase.MOVE)) {
                scn.SkipToDSTurn(phase);
                assertEquals(id + phase, !id.equals("1106_32") || phase == Phase.BATTLE, query(scn).mayNotMove(scn.gameState(), scn.GetLSCard("han")));
            }
            scn.SkipToLSTurn(Phase.MOVE);
            assertFalse(query(scn).mayNotMove(scn.gameState(), scn.GetLSCard("han")));
        }
    }

    @Test
    public void DespairPrintedForceDrainWithJabbasPrizeMayNotBeCanceledOrModifiedByOpponent() {
        for (String id : List.of("1106_32o", "1106_32o1")) {
            boolean old = id.equals("1106_32o");
            var scn = game(cards("luke", LUKE, "trooper", REBEL_TROOPER), cards("despair", id, "prize", "10_42", "vader", VADER));
            var site = light(scn);
            scn.StartGame();
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("despair"));
            scn.MoveCardsToLocation(site, scn.GetDSCard("vader"));
            float alone = drainAmount(scn, site, DS);
            scn.MoveCardsToLocation(site, scn.GetDSCard("prize"));
            assertEquals(alone + 2, drainAmount(scn, site, DS), 0);
            scn.ApplyAdHocModifier(new ForceDrainModifier(scn.GetLSStartingLocation(), site, -1, DS));
            assertEquals(4, deployCost(scn, scn.GetLSCard("luke"), site) - scn.GetLSCard("luke").getBlueprint().getDeployCost() + 3, 0);
            assertEquals(id, old, query(scn).cantCancelForceDrainAtLocation(scn.gameState(), site, scn.GetLSCard("luke"), LS, DS));
        }
    }

    // ---- 1106_38o Imperial Decree

    /** Dark Side occupies two battlegrounds; Light Side's card makes them lose 4 Force. */
    private static int lostWithDecree(String id, boolean laterReduction) {
        var scn = game(cards("luke", LUKE), cards("decree", id, "trooper", TROOPER, "trooper2", TROOPER));
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("decree"));
        scn.MoveCardsToLocation(light(scn), scn.GetDSCard("trooper"));
        scn.MoveCardsToLocation(dark(scn), scn.GetDSCard("trooper2"), scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.CONTROL);
        int lost = scn.GetDSLostPileCount();
        var luke = scn.GetLSCard("luke");
        scn.ExecuteAdHocEffect(LS, luke, new LoseForceEffect(new TopLevelGameTextAction(luke, LS, luke.getCardId()), DS, 5));
        useWhenOffered(scn, DS, scn.GetDSCard("decree"), "Reduce Force loss by 2");
        var state = scn.gameState().getTopForceLossState();
        stepUntil(scn, () -> state.getLoseForceEffect().getForceLossRemaining(scn.game()) == 3);
        // another card reduces what is left
        if (laterReduction) scn.game().getModifiersEnvironment().addUntilEndOfForceLossModifier(new ForceLossModifier(light(scn), -1, DS, state.getId()));
        payAll(scn);
        return scn.GetDSLostPileCount() - lost;
    }

    @Test
    public void ImperialDecreePrintedLossMayNotBeFurtherReduced() {
        assertEquals(3, lostWithDecree("1106_38o", false));
        assertEquals(3, lostWithDecree("1106_38", false));
        assertEquals(3, lostWithDecree("1106_38o", true));
        assertEquals(2, lostWithDecree("1106_38", true));
    }

    /** Light Side drains 2 at their War Room, not a battleground; Dark Side occupies one battleground. */
    @Test
    public void ImperialDecreePrintedAlsoReducesForceDrainsAtNonBattlegrounds() {
        for (String id : List.of("1106_38o", "1106_38")) {
            var scn = game(cards("luke", LUKE, "room", "1_139"), cards("decree", id, "trooper", TROOPER));
            var room = scn.GetLSCard("room");
            scn.StartGame();
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("decree"));
            scn.MoveLocationToTable(room);
            scn.MoveCardsToLocation(room, scn.GetLSCard("luke"));
            scn.MoveCardsToLocation(dark(scn), scn.GetDSCard("trooper"));
            scn.ApplyAdHocModifier(new ForceDrainModifier(scn.GetLSStartingLocation(), room, 2, LS));
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.LSForceDrainAt(room);
            assertEquals(id, id.endsWith("o"), offeredBefore(scn, DS, scn.GetDSCard("decree"), "Reduce Force loss", () -> !scn.IsActiveForceDrain()));
        }
    }

    // ---- 1106_39o Imperial Propaganda

    @Test
    public void ImperialPropagandaPrintedAlsoReducesLossFromYourOwnCard() {
        for (String id : List.of("1106_39o", "1106_39")) {
            var scn = game(cards(), cards("propaganda", id, "propaganda2", id, "own", TROOPER));
            scn.StartGame();
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("propaganda"), scn.GetDSCard("propaganda2"));
            scn.MoveCardsToLocation(dark(scn), scn.GetDSCard("own"));
            scn.SkipToLSTurn(Phase.CONTROL);
            assertEquals(id, id.endsWith("o") ? 1 : 3, loses(scn, DS, 3, scn.GetDSCard("own")));
        }
    }

    // ---- 1106_40o Jabba's Influence

    @Test
    public void JabbasInfluencePrintedAddsTwoProtectsAliensFromCreaturesAndDownloadsEachTurn() {
        for (String id : List.of("1106_40o", "1106_40")) {
            boolean old = id.endsWith("o");
            var scn = game(cards(), cards("influence", id, "chamber", "6_162", "jabba", "7_182", "greedo", "2_89", "boba", "5_91", "labria", "1_184", "ponda", "1_190", "rancor", "6_139"));
            var influence = scn.GetDSCard("influence");
            var chamber = scn.GetDSCard("chamber");
            var jabba = scn.GetDSCard("jabba");
            var greedo = scn.GetDSCard("greedo");
            scn.StartGame();
            scn.MoveLocationToTable(chamber);
            scn.MoveCardsToLocation(chamber, jabba, greedo, scn.GetDSCard("boba"));
            int power = scn.GetPower(greedo);
            int boba = scn.GetPower(scn.GetDSCard("boba"));
            scn.MoveCardsToDSSideOfTable(influence);
            assertEquals(power + (old ? 2 : 1), scn.GetPower(greedo));
            assertEquals(boba, scn.GetPower(scn.GetDSCard("boba")));
            assertEquals(old, query(scn).isProhibitedFromAttackingTarget(scn.gameState(), scn.GetDSCard("rancor"), jabba));
            for (String alien : List.of("labria", "ponda")) {
                ready(scn, DS, Phase.DEPLOY, 10);
                boolean may = old || alien.equals("labria");
                assertEquals(id + alien, may, scn.DSCardActionAvailable(influence, "Deploy non-bounty hunter alien"));
                if (!may) continue;
                var found = scn.GetDSCard(alien);
                search(scn, DS, influence, "Deploy non-bounty hunter alien", found);
                chooseUntil(scn, DS, () -> found.getZone() == Zone.AT_LOCATION, chamber);
                stepUntil(scn, () -> scn.AwaitingLSDeployPhaseActions());
                scn.LSPass();
                assertFalse(scn.DSCardActionAvailable(influence, "Deploy non-bounty hunter alien"));
                scn.SkipToLSTurn();
            }
        }
    }

    // ---- 1106_41o Kuat Drive Yards

    @Test
    public void KuatDriveYardsPrintedLimitsFearWillKeepThemInLineInsteadOfCancelingIt() {
        for (String id : List.of("1106_41o", "1106_41")) {
            boolean old = id.endsWith("o");
            var scn = game(cards("trooper", REBEL_TROOPER), cards("kuat", id, "fear", "1102_32", "devastator", "1_301", "deathstar", "2_143"));
            var fear = scn.GetDSCard("fear");
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetDSCard("deathstar"));
            scn.AttachCardsTo(scn.GetDSCard("deathstar"), fear);
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("kuat"));
            scn.SkipToDSTurn(Phase.CONTROL);
            assertEquals(old, fear.getZone().isInPlay());
            if (old) assertEquals(2, loses(scn, LS, 5, fear));
        }
    }

    @Test
    public void KuatDriveYardsPrintedDownloadsASystemAndHelpsOnlyYourShips() {
        for (String id : List.of("1106_41o", "1106_41")) {
            boolean old = id.endsWith("o");
            var scn = game(cards(), cards("kuat", id, "devastator", "1_301", "tatooine", "1_289"));
            var kuat = scn.GetDSCard("kuat");
            scn.StartGame();
            scn.MoveCardsToDSSideOfTable(kuat);
            ready(scn, DS, Phase.DEPLOY, 6);
            inReserveDeck(scn, scn.GetDSCard("tatooine"));
            int force = scn.GetDSForcePileCount();
            search(scn, DS, kuat, "battleground system", scn.GetDSCard("tatooine"));
            chooseUntil(scn, DS, () -> scn.AwaitingLSDeployPhaseActions(), scn.GetDSCard("tatooine"));
            assertInZone(Zone.LOCATIONS, scn.GetDSCard("tatooine"));
            assertEquals(force - 2, scn.GetDSForcePileCount());
        }
    }

    // ---- 1106_42o Lando Calrissian

    @Test
    public void LandoPrintedHasFivePowerAndSevenForfeit() {
        for (String id : List.of("1106_42o", "1106_42")) {
            boolean old = id.endsWith("o");
            var scn = game(cards("luke", LUKE), cards("lando", id, "hero", "7_245", "devastator", "1_301", "tatooine", "1_289"));
            var lando = scn.GetDSCard("lando");
            var luke = scn.GetLSCard("luke");
            scn.StartGame();
            scn.MoveCardsToLocation(light(scn), lando, luke);
            assertEquals(old ? 5 : 3, scn.GetPower(lando));
            assertEquals(old ? 7 : 4, scn.GetForfeit(lando));
            scn.SkipToDSTurn(Phase.CONTROL);
            search(scn, DS, lando, "A Real Hero", scn.GetDSCard("hero"));
            scn.PassAllResponses();
            assertInZone(Zone.HAND, scn.GetDSCard("hero"));
            scn.SkipToPhase(Phase.BATTLE);
            scn.EnsureDSForcePile(3);
            scn.DSInitiateBattle(light(scn));
            scn.SkipToPowerSegment();
            // his power against Luke's 3
            assertEquals(old ? 5 : 3, scn.GetDSTotalPower());
        }
    }

    // ---- 1106_45o Special Delivery

    /** Vader beats the trooper, and Old Ben would take the forfeited trooper from Lost Pile. */
    private static VirtualTableScenario revived(String prison) {
        var scn = game(cards("trooper", REBEL_TROOPER, "oldben", "1_100"), cards("delivery", "1106_45o", "vader", VADER, "corridor", "1_284", "tower", "5_172"));
        var site = dark(scn);
        var trooper = scn.GetLSCard("trooper");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("delivery"));
        if (prison != null) scn.MoveLocationToTable(scn.GetDSCard(prison));
        scn.MoveCardsToLocation(site, trooper, scn.GetDSCard("vader"));
        scn.MoveCardsToLSHand(scn.GetLSCard("oldben"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.EnsureLSForcePile(2);
        scn.EnsureDSForcePile(1);
        scn.DSInitiateBattle(site);
        scn.SkipToDamageSegment(false);
        for (int i = 0; i < 10 && !scn.AwaitingLSBattleDamagePayment(); i++)
            scn.PlayerPass(scn.GetDecidingPlayer());
        scn.LSPayBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        while (scn.GetUnpaidLSBattleDamage() > 2) {
            scn.LSPayBattleDamageFromReserveDeck();
            scn.PassAllResponses();
        }
        scn.LSChooseCard(trooper);
        useWhenOffered(scn, LS, scn.GetLSCard("oldben"), null);
        chooseUntil(scn, LS, () -> offered(scn, DS, scn.GetDSCard("delivery"), "Imprison character"), trooper);
        scn.DSUseCardAction(scn.GetDSCard("delivery"), "Imprison character");
        return scn;
    }

    @Test
    public void SpecialDeliveryPrintedImprisonsTheCharacterOrPlacesThemInUsedPile() {
        for (boolean imprison : List.of(true, false)) {
            var scn = revived("corridor");
            var trooper = scn.GetLSCard("trooper");
            stepUntil(scn, () -> scn.DSDecisionAvailable("Choose what to do"));
            scn.DSChooseOption(imprison ? "Imprison" : "Place in Used Pile");
            chooseUntil(scn, DS, () -> imprison ? trooper.isCaptive() : trooper.getZone() == Zone.USED_PILE || trooper.getZone() == Zone.TOP_OF_USED_PILE, scn.GetDSCard("corridor"));
            if (imprison) assertTrue(scn.IsAttachedTo(scn.GetDSCard("corridor"), trooper));
        }
        var none = revived(null);
        stepUntil(none, () -> none.GetLSUsedPile().contains(none.GetLSCard("trooper")));
    }

    @Test
    public void SpecialDeliveryPrintedDownloadsAnEffectOncePerTurn() {
        for (String id : List.of("1106_45o", "1106_45")) {
            var scn = game(cards(), cards("delivery", id, "chamber", "5_166", "console", "5_107", "effect", "1_211"));
            scn.StartGame();
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("delivery"));
            scn.MoveLocationToTable(scn.GetDSCard("chamber"));
            scn.AttachCardsTo(scn.GetDSCard("chamber"), scn.GetDSCard("console"));
            ready(scn, DS, Phase.DEPLOY, 3);
            search(scn, DS, scn.GetDSCard("delivery"), "Deploy an Effect", scn.GetDSCard("effect"));
            stepUntil(scn, () -> scn.GetDSCard("effect").getZone().isInPlay());
        }
    }

    // ---- 1106_46o The Emperor

    @Test
    public void TheEmperorPrintedMayMakeACharacterDefenseValueMinusFour() {
        var scn = game(cards("luke", LUKE), cards("emperor", "1106_46o"));
        var luke = scn.GetLSCard("luke");
        var emperor = scn.GetDSCard("emperor");
        scn.StartGame();
        scn.MoveCardsToLocation(dark(scn), emperor, luke);
        int defense = scn.GetDefense(luke);
        scn.SkipToDSTurn(Phase.CONTROL);
        int lost = scn.GetDSLostPileCount();
        search(scn, DS, emperor, "defense value -4", luke);
        payAll(scn);
        assertEquals(lost + 1, scn.GetDSLostPileCount());
        assertEquals(defense - 4, scn.GetDefense(luke));
        stepUntil(scn, () -> scn.AwaitingLSControlPhaseActions());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(emperor, "Target a character present"));
        scn.SkipToLSTurn();
        assertEquals(defense, scn.GetDefense(luke));
    }

    @Test
    public void TheEmperorPrintedHasPoliticsAndKeepsHisGameTextOnlyAtOpponentsSenate() {
        for (boolean theirs : List.of(true, false)) {
            var scn = game(cards("senate", "12_75"), cards("emperor", "1106_46o", "senate", "12_167"));
            var emperor = scn.GetDSCard("emperor");
            var senate = theirs ? scn.GetLSCard("senate") : scn.GetDSCard("senate");
            scn.StartGame();
            scn.MoveLocationToTable(senate);
            scn.MoveCardsToLocation(senate, emperor);
            assertEquals(theirs ? 4 : 0, query(scn).getPolitics(scn.gameState(), emperor), 0);
            assertEquals(theirs, query(scn).isProhibitedFromHavingGameTextCanceled(scn.gameState(), emperor));
        }
    }

    // ---- 1106_47o The Emperor's Prize

    @Test
    public void TheEmperorsPrizePrintedMakesOpponentLoseForceAndIsCanceledWhenLukeArrives() {
        for (boolean lukeHere : List.of(false, true)) {
            var scn = game(cards("luke", LUKE), cards("prize", "1106_47o", "vader", VADER));
            var prize = scn.GetDSCard("prize");
            var vader = scn.GetDSCard("vader");
            scn.StartGame();
            scn.MoveCardsToLocation(dark(scn), vader);
            scn.MoveCardsToDSHand(prize);
            ready(scn, DS, Phase.DEPLOY, 6);
            // "if Luke on table"
            assertFalse(scn.DSDeployAvailable(prize));
            scn.MoveCardsToLocation(light(scn), scn.GetLSCard("luke"));
            scn.SkipToLSTurn();
            ready(scn, DS, Phase.DEPLOY, 6);
            scn.DSDeployCard(prize);
            chooseUntil(scn, DS, () -> scn.IsAttachedTo(vader, prize), vader, scn.GetLSCard("luke"));
            if (lukeHere) {
                scn.MoveCardsToLocation(dark(scn), scn.GetLSCard("luke"));
                scn.SkipToLSTurn(Phase.CONTROL);
                assertFalse(prize.getZone().isInPlay());
            } else {
                scn.SkipToLSTurn(Phase.MOVE);
                int lost = scn.GetLSLostPileCount();
                stepUntil(scn, () -> scn.GetCurrentPhase() == Phase.DRAW);
                assertEquals(lost + 1, scn.GetLSLostPileCount());
            }
        }
    }

    // ---- 1106_49o Weather Vane

    @Test
    public void WeatherVanePrintedMakesTheOwnerOfTheCharacterLoseOneForce() {
        for (String id : List.of("1106_49o", "1106_49")) {
            var scn = game(cards("luke", LUKE), cards("vane", id));
            var luke = scn.GetLSCard("luke");
            var source = dark(scn);
            scn.StartGame();
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("vane"));
            scn.MoveCardsToLocation(light(scn), luke);
            scn.SkipToDSTurn(Phase.DEPLOY);
            int lost = scn.GetLSLostPileCount();
            scn.DSExecuteAdHocEffect(source, new RelocateFromLocationToWeatherVane(new TopLevelGameTextAction(source, DS, source.getCardId()), luke));
            payAll(scn);
            assertTrue(scn.IsStackedOn(scn.GetDSCard("vane"), luke));
            assertEquals(id, lost + (id.endsWith("o") ? 1 : 0), scn.GetLSLostPileCount());
        }
    }

    // ---- 1106_50o We're The Bait

    @Test
    public void WereTheBaitPrintedTakesAnEffectIntoHandAndProtectsVadersForceDrain() {
        var scn = game(cards("trap", "5_55", "trooper", REBEL_TROOPER), cards("bait", "1106_50o", "vane", "5_127", "rack", "1_211", "vader", VADER));
        var bait = scn.GetDSCard("bait");
        var site = light(scn);
        scn.StartGame();
        assertTrue(bait.getBlueprint().isImmuneToCardTitle(Title.Alter));
        assertTrue(query(scn).isImmuneToCardTitle(scn.gameState(), bait, Title.Alter));
        scn.MoveCardsToDSSideOfTable(bait);
        var trooper = scn.GetLSCard("trooper");
        assertFalse(query(scn).cantCancelForceDrainAtLocation(scn.gameState(), site, trooper, LS, DS));
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"));
        assertTrue(query(scn).cantCancelForceDrainAtLocation(scn.gameState(), site, trooper, LS, DS));
        assertFalse(query(scn).cantCancelForceDrainAtLocation(scn.gameState(), dark(scn), trooper, LS, DS));
        ready(scn, DS, Phase.CONTROL, 3);
        inReserveDeck(scn, scn.GetDSCard("vane"), scn.GetDSCard("rack"));
        int force = scn.GetDSForcePileCount();
        use(scn, DS, bait, "Take Effect into hand");
        scn.PassAllResponses();
        assertFalse(mayChoose(scn, DS, scn.GetDSCard("rack")));
        choose(scn, DS, scn.GetDSCard("vane"));
        scn.PassAllResponses();
        assertInZone(Zone.HAND, scn.GetDSCard("vane"));
        assertEquals(force - 1, scn.GetDSForcePileCount());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(bait));
    }
}
