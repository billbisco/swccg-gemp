package com.gempukku.swccgo.cards.textstates;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.effects.RelocateBetweenLocationsEffect;
import com.gempukku.swccgo.logic.modifiers.IconModifier;
import com.gempukku.swccgo.logic.modifiers.MayNotMoveModifier;
import com.gempukku.swccgo.logic.modifiers.ModifierType;
import com.gempukku.swccgo.logic.modifiers.PowerModifier;
import org.junit.Test;

import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.again;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.offered;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.onTable;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.scenario;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.stepUntil;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.toPhase;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.zone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

/** Sentences of Virtual cards that the game played otherwise than printed (each fails on the code before its fix). */
public class VirtualSentencesPlayedAsPrintedTests {
    private static final String LS = VirtualTableScenario.LS;
    private static final String DS = VirtualTableScenario.DS;

    /** There Is No Try & Oppressive Enforcement: "Revolution is canceled here" (1112_42), "Revolution is canceled" (1240_36). */
    @Test
    public void ThereIsNoTryCancelsRevolutionAsFarAsItsTextSays() {
        for (String id : new String[]{"1112_42", "1240_36"}) {
            for (boolean here : new boolean[]{true, false}) {
                for (boolean first : new boolean[]{true, false}) {
                    var scn = scenario("L:revolution=1_62", "D:try=" + id, "D:room=1240_51");
                    var room = scn.GetDSCard("room");
                    var revolution = scn.GetLSCard("revolution");
                    var target = here ? room : scn.GetDSStartingLocation();
                    scn.StartGame();
                    scn.MoveLocationToTable(room);
                    if (first) {
                        scn.AttachCardsTo(target, revolution);
                        scn.MoveCardsToDSHand(scn.GetDSCard("try"));
                        toPhase(scn, DS, Phase.DEPLOY, 6);
                        scn.DSPlayCard(scn.GetDSCard("try"));
                        scn.DSChooseCard(room);
                    } else {
                        scn.AttachCardsTo(room, scn.GetDSCard("try"));
                        scn.MoveCardsToLSHand(revolution);
                        toPhase(scn, LS, Phase.DEPLOY, 6);
                        scn.LSPlayCard(revolution);
                        scn.LSChooseCard(target);
                    }
                    scn.PassAllResponses();
                    boolean canceled = here || id.equals("1240_36");
                    assertEquals(id + " here " + here + " first " + first, canceled ? Zone.LOST_PILE : Zone.ATTACHED, zone(revolution));
                }
            }
        }
    }

    /** "may then use two weapons" follows "may steal (and then use) an opponent's lightsaber just lost". */
    @Test
    public void LordVaderUsesTwoWeaponsOnlyAfterTakingAnOpponentsLightsaber() {
        for (String id : new String[]{"1230_13", "2230_13"}) {
            var scn = scenario("L:saber=1_155", "D:vader=" + id, "D:own=1_324");
            var vader = scn.GetDSCard("vader");
            scn.StartGame();
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), vader);
            scn.AttachCardsTo(vader, scn.GetDSCard("own"));
            assertEquals(id, 1, scn.game().getModifiersQuerying().getIconCount(scn.gameState(), vader, Icon.WARRIOR));
            scn.GetLSCard("saber").setOwner(DS); // stolen
            scn.AttachCardsTo(vader, scn.GetLSCard("saber"));
            assertEquals(id, 2, scn.game().getModifiersQuerying().getIconCount(scn.gameState(), vader, Icon.WARRIOR));
        }
    }

    /** "with a pilot character aboard": a pilot who is a passenger is aboard too; a passenger without pilot skill is no pilot. */
    @Test
    public void AcesProtectAStarfighterWithAPilotCharacterAboardAsAPassenger() {
        for (boolean pilot : new boolean[]{true, false}) {
            var light = scenario("L:aces=1271_45", "L:falcon=1_143", "L:man=" + (pilot ? "2_23" : "1_28"), "L:system=1_135", "D:x=1_194");
            light.StartGame();
            light.MoveLocationToTable(light.GetLSCard("system"));
            light.MoveCardsToLocation(light.GetLSCard("system"), light.GetLSCard("falcon"));
            light.BoardAsPassenger(light.GetLSCard("falcon"), light.GetLSCard("man"));
            light.MoveCardsToLSSideOfTable(light.GetLSCard("aces"));
            assertEquals(pilot ? 4 : 0, light.game().getModifiersQuerying().getImmunityToAttritionLessThan(light.gameState(), light.GetLSCard("falcon")), 0);

            var dark = scenario("L:x=1_28", "D:aces=1271_26", "D:hunter=4_170", "D:man=" + (pilot ? "9_103" : "1_194"), "D:system=1_289");
            dark.StartGame();
            dark.MoveLocationToTable(dark.GetDSCard("system"));
            dark.MoveCardsToLocation(dark.GetDSCard("system"), dark.GetDSCard("hunter"));
            dark.BoardAsPassenger(dark.GetDSCard("hunter"), dark.GetDSCard("man"));
            dark.MoveCardsToDSSideOfTable(dark.GetDSCard("aces"));
            assertEquals(pilot ? 4 : 0, dark.game().getModifiersQuerying().getImmunityToAttritionLessThan(dark.gameState(), dark.GetDSCard("hunter")), 0);
        }
    }

    /** "opponent's starship present without a pilot character aboard is power -3". */
    @Test
    public void AtmosphericAssaultSparesAStarshipWithAPilotCharacterAboardAsAPassenger() {
        for (String id : new String[]{"1106_28", "1220_53"}) {
            for (boolean pilot : new boolean[]{true, false}) {
                var scn = scenario("L:xwing=1_146", "L:falcon=1_143", "L:flyer=2_23", "L:man=1_28", "L:system=1_135", "D:assault=" + id, "D:tie=1_304", "D:vader=1_168");
                var system = scn.GetLSCard("system");
                scn.StartGame();
                scn.MoveLocationToTable(system);
                // The Falcon has a permanent pilot here, so that it can be in the battle without a character piloting it
                scn.MoveCardsToLocation(system, scn.GetLSCard("falcon"), scn.GetDSCard("tie"));
                scn.BoardAsPassenger(scn.GetLSCard("falcon"), scn.GetLSCard(pilot ? "flyer" : "man"));
                scn.BoardAsPilot(scn.GetDSCard("tie"), scn.GetDSCard("vader"));
                scn.MoveCardsToDSHand(scn.GetDSCard("assault"));
                boolean without = Filters.not(Filters.hasAboard(scn.GetDSCard("assault"), Filters.pilot_character)).accepts(scn.game(), scn.GetLSCard("falcon"));
                assertEquals(!pilot, without);
                scn.MoveCardsToLocation(system, scn.GetLSCard("xwing"));
                toPhase(scn, DS, Phase.BATTLE, 5);
                scn.DSInitiateBattle(system);
                stepUntil(scn, scn::AwaitingDSWeaponsSegmentActions);
                scn.DSPlayCard(scn.GetDSCard("assault"));
                assertTrue(scn.DSHasCardChoiceAvailable(scn.GetLSCard("xwing")));
                assertEquals(id, !pilot, scn.DSHasCardChoiceAvailable(scn.GetLSCard("falcon")));
            }
        }
    }

    /** "During your control phase, opponent loses ...": you choose when; at the latest at the end of the phase. */
    private void controlPhaseLoss(String id, boolean battleground) {
        for (boolean chosen : new boolean[]{true, false}) {
            var scn = scenario("L:x=1_28", "D:droid=1273_3");
            scn.StartGame();
            var objective = onTable(scn, DS, id);
            scn.gameState().flipCard(scn.game(), objective, true);
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("droid"));
            toPhase(scn, DS, Phase.CONTROL, 4);
            int amount = !battleground ? 1 : Filters.countTopLocationsOnTable(scn.game(), Filters.and(Filters.battleground, Filters.controls(DS)));
            assertTrue(amount > 0);
            int life = scn.GetLSLifeForceRemaining();
            assertTrue(id, scn.AwaitingDSControlPhaseActions());
            assertTrue(id, offered(scn, DS, objective, "Make opponent lose " + amount + " Force"));
            if (chosen) {
                scn.DSUseCardAction(objective, "Make opponent lose " + amount + " Force");
                stepUntil(scn, () -> scn.GetLSLifeForceRemaining() == life - amount);
                again(scn, DS);
                assertFalse(id, offered(scn, DS, objective, "Make opponent lose"));
            }
            stepUntil(scn, () -> scn.GetCurrentPhase() != Phase.CONTROL);
            assertEquals(id, life - amount, scn.GetLSLifeForceRemaining());
        }
    }

    @Test
    public void AValuableHostageForceLossIsAtTheMomentYouChoose() {
        controlPhaseLoss("1273_20", true);
        controlPhaseLoss("2273_20", true);
    }

    @Test
    public void FearedThroughoutTheGalaxyForceLossIsAtTheMomentYouChoose() {
        controlPhaseLoss("1281_24", false);
        controlPhaseLoss("2281_24", false);
    }

    private static float battleDestinyBonus(VirtualTableScenario scn, String player) {
        var querying = scn.game().getModifiersQuerying();
        var location = scn.gameState().getBattleLocation();
        float total = 0;
        for (var modifier : querying.getModifiersAffectingCard(scn.gameState(), ModifierType.EACH_BATTLE_DESTINY_AT_LOCATION, location))
            if (modifier.getSource(scn.gameState()) == scn.GetLSCard("cfa")) total += modifier.getBattleDestinyAtLocationModifier(player, scn.gameState(), querying, location);
        return total;
    }

    /** "your ... starship pairs ... your battle destiny draws there (and at related sites)". */
    @Test
    public void CombinedFleetActionAddsToYourBattleDestinyOnly() {
        var scn = scenario("L:cfa=1274_13", "L:red1=1_144", "L:xwing=1_146", "L:luke=1_19", "L:system=1_135",
                "D:black2=1_299", "D:tie=1_304", "D:vader=1_168");
        var system = scn.GetLSCard("system");
        scn.StartGame();
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("cfa"));
        scn.MoveCardsToLocation(system, scn.GetLSCard("red1"), scn.GetLSCard("xwing"), scn.GetDSCard("black2"), scn.GetDSCard("tie"));
        scn.BoardAsPilot(scn.GetLSCard("red1"), scn.GetLSCard("luke"));
        scn.BoardAsPilot(scn.GetDSCard("black2"), scn.GetDSCard("vader"));
        toPhase(scn, LS, Phase.BATTLE, 5);
        scn.LSInitiateBattle(system);
        assertEquals(1, battleDestinyBonus(scn, LS), 0);
        assertEquals(0, battleDestinyBonus(scn, DS), 0);
    }

    @Test
    public void CombinedFleetActionDoesNotAddToBattleDestinyAtASector() {
        var scn = scenario("L:cfa=1274_13", "L:red1=1_144", "L:xwing=1_146", "L:car=1_147", "L:bespin=5_76", "L:clouds=5_85", "D:tie=1_304");
        var clouds = scn.GetLSCard("clouds");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("bespin"));
        scn.MoveLocationToTable(clouds);
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("cfa"));
        scn.MoveCardsToLocation(scn.GetLSCard("bespin"), scn.GetLSCard("red1"), scn.GetLSCard("xwing"));
        scn.MoveCardsToLocation(clouds, scn.GetLSCard("car"), scn.GetDSCard("tie"));
        toPhase(scn, LS, Phase.BATTLE, 5);
        scn.LSInitiateBattle(clouds);
        assertEquals(0, battleDestinyBonus(scn, LS), 0);
    }

    /** "+2 if pilot also a smuggler or gambler, +3 if both": both skills of one pilot, not one skill each of two pilots. */
    @Test
    public void NoQuestionsAskedAddsThreeOnlyForAPilotWithBothSkills() {
        for (String id : new String[]{"1109_16", "1240_65"}) {
            var scn = scenario("L:nqa=" + id, "L:falcon=1_143", "L:smuggler=2_23", "L:gambler=102_2", "L:both=1_11", "L:system=1_135", "D:x=1_194");
            var falcon = scn.GetLSCard("falcon");
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetLSCard("system"));
            scn.MoveCardsToLocation(scn.GetLSCard("system"), falcon);
            scn.BoardAsPilot(falcon, scn.GetLSCard("smuggler"), scn.GetLSCard("gambler"));
            int power = scn.GetPower(falcon);
            scn.MoveCardsToLSSideOfTable(scn.GetLSCard("nqa"));
            assertEquals(id, power + 2, scn.GetPower(falcon));

            scn = scenario("L:nqa=" + id, "L:falcon=1_143", "L:both=1_11", "L:system=1_135", "D:x=1_194");
            falcon = scn.GetLSCard("falcon");
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetLSCard("system"));
            scn.MoveCardsToLocation(scn.GetLSCard("system"), falcon);
            scn.BoardAsPilot(falcon, scn.GetLSCard("both"));
            power = scn.GetPower(falcon);
            scn.MoveCardsToLSSideOfTable(scn.GetLSCard("nqa"));
            assertEquals(id, power + 3, scn.GetPower(falcon));
        }
    }

    /** "for opponent's character to pass": a character who is relocated does not pass the gate. */
    @Test
    public void LaserGateDoesNotChargeARelocatedCharacter() {
        for (String id : new String[]{"1112_36", "1240_18"}) {
            var scn = scenario("L:luke=1_19", "D:gate=" + id, "D:corridor=1_284", "D:military=1_286");
            var luke = scn.GetLSCard("luke");
            var corridor = scn.GetDSCard("corridor");
            var military = scn.GetDSCard("military");
            scn.StartGame();
            scn.MoveLocationToTable(corridor);
            scn.MoveLocationToTable(military);
            scn.PlaceBetweenSites(corridor, military, scn.GetDSCard("gate"));
            scn.MoveCardsToLocation(corridor, luke);
            toPhase(scn, LS, Phase.MOVE, 5);
            int life = scn.GetLSLifeForceRemaining();
            var action = new com.gempukku.swccgo.logic.actions.TopLevelGameTextAction(luke, LS, luke.getCardId());
            action.appendEffect(new RelocateBetweenLocationsEffect(action, luke, military));
            scn.carryOutEffectInPhaseActionByPlayer(LS, action);
            again(scn, LS);
            assertEquals(military, luke.getAtLocation());
            assertEquals(id, life, scn.GetLSLifeForceRemaining());
        }
    }

    /** "If a character or starship's power was just reduced, reset that card's power to its printed power". */
    @Test
    public void PerimeterScanAnswersAReductionOfARaisedPower() {
        for (String id : new String[]{"1113_10", "1220_151", "1113_16"}) {
            boolean dark = id.equals("1113_16"); // ComScan Detection, the Dark Side counterpart
            var scn = scenario((dark ? "D" : "L") + ":scan=" + id, "L:luke=1_19", "D:trooper=1_194", "D:blaster=1_317", "D:weaken=5_139");
            var scan = dark ? scn.GetDSCard("scan") : scn.GetLSCard("scan");
            String player = dark ? DS : LS;
            var luke = scn.GetLSCard("luke");
            var site = scn.GetDSStartingLocation();
            scn.StartGame();
            scn.MoveCardsToLocation(site, luke, scn.GetDSCard("trooper"));
            scn.AttachCardsTo(scn.GetDSCard("trooper"), scn.GetDSCard("blaster"));
            int printed = scn.GetPower(luke);
            scn.ApplyAdHocModifier(new PowerModifier(luke, Filters.sameCardId(luke), 9));
            scn.MoveCardsToDSHand(scn.GetDSCard("weaken"));
            if (dark) scn.MoveCardsToDSHand(scan);
            else scn.MoveCardsToLSHand(scan);
            toPhase(scn, DS, Phase.BATTLE, 5);
            scn.DSStartBattleAndSkipToWeaponsSegment(site);
            scn.DSPlayCard(scn.GetDSCard("weaken"), "power");
            scn.DSChooseCard(scn.GetDSCard("blaster"));
            scn.DSChooseCard(luke);
            stepUntil(scn, () -> offered(scn, player, scan, "Reset power to printed"));
            assertTrue(scn.GetPower(luke) > printed);
            if (dark) scn.DSPlayCard(scan, "Reset power to printed");
            else scn.LSPlayCard(scan, "Reset power to printed");
            scn.PassAllResponses();
            assertEquals(id, printed, scn.GetPower(luke));
        }
    }

    /** "opponent must lose 1 Force or place that card in Lost Pile": placed there, it is not 'about to be lost'. */
    @Test
    public void HeIsNotReadyPlacesTheCardInLostPile() {
        var scn = scenario("L:wookiee=1250_54", "D:he=1240_26");
        var wookiee = scn.GetLSCard("wookiee");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), wookiee);
        scn.ApplyAdHocModifier(new IconModifier(wookiee, Filters.sameCardId(wookiee), Icon.MAINTENANCE));
        scn.ApplyAdHocModifier(new IconModifier(wookiee, Filters.sameCardId(wookiee), Icon.REFLECTIONS_III));
        scn.AttachCardsTo(wookiee, scn.GetDSCard("he"));
        scn.SkipToLSTurn(Phase.MOVE);
        stepUntil(scn, () -> OlderVmTexts.asked(scn, LS, "Place target in Lost Pile"));
        scn.LSChooseOption("Place target in Lost Pile");
        for (int i = 0; i < 10 && zone(wookiee) != Zone.LOST_PILE; ++i) {
            assertFalse(offered(scn, LS, wookiee, "Save attached cards"));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertEquals(Zone.LOST_PILE, zone(wookiee));
    }

    /** A card that may not move may not be relocated. */
    @Test
    public void AurraSingAndPaplooDoNotRelocateACardThatMayNotMove() {
        for (boolean held : new boolean[]{false, true}) {
            var scn = scenario("L:obiwan=1_21", "D:aurra=1112_24");
            var aurra = scn.GetDSCard("aurra");
            scn.StartGame();
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("obiwan"));
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), aurra);
            if (held) scn.ApplyAdHocModifier(new MayNotMoveModifier(aurra));
            scn.SkipToLSTurn(Phase.ACTIVATE);
            scn.LSPass();
            stepUntil(scn, () -> scn.GetDecidingPlayer().equals(DS) || scn.GetCurrentPhase() != Phase.ACTIVATE);
            assertEquals(!held, scn.GetCurrentPhase() == Phase.ACTIVATE && offered(scn, DS, aurra, "Relocate to a Jedi's site"));

            var other = scenario("L:paploo=210_22", "L:scout=3_16", "L:scout2=3_16", "L:forest=8_72", "L:trail=8_75", "D:trooper=1_194", "D:tarkin=1_179");
            var forest = other.GetLSCard("forest");
            other.StartGame();
            other.MoveLocationToTable(forest);
            other.MoveLocationToTable(other.GetLSCard("trail"));
            other.MoveCardsToLocation(forest, other.GetLSCard("paploo"), other.GetLSCard("scout"), other.GetLSCard("scout2"), other.GetDSCard("trooper"));
            if (held) other.ApplyAdHocModifier(new MayNotMoveModifier(other.GetDSCard("trooper")));
            toPhase(other, LS, Phase.BATTLE, 5);
            other.LSInitiateBattle(forest);
            stepUntil(other, other::AwaitingLSWeaponsSegmentActions);
            assertEquals(!held, offered(other, LS, other.GetLSCard("paploo"), "Relocate characters to adjacent site"));
        }
    }

    @Test
    public void EyesInTheDarkNamesTheVirtualBlock5WipeThemOut() {
        var scn = scenario("L:eyes=1240_85");
        assertTrue(scn.GetLSCard("eyes").getBlueprint().getGameText().contains("[Virtual Block 5] Wipe Them Out, All Of Them ignores this site"));
        assertNotEquals("", scn.GetLSCard("eyes").getBlueprint().getGameText());
    }
}
