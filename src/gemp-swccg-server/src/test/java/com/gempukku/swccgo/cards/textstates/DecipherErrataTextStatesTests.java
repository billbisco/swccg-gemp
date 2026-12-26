package com.gempukku.swccgo.cards.textstates;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.logic.modifiers.MayNotBeForfeitedInBattleModifier;
import org.junit.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Decipher's errata texts (Glossary Version 2.0, November 1998; Glossary Supplement, 29 January 2002) that play differently
 * from the current card, each played beside it (docs/legacy-versions.md "Text states").
 */
public class DecipherErrataTextStatesTests extends TextStateTestBase {
    /** Id, date published, date superseded, text. */
    private static final String[][] STATES = {
            {"2_160d", "1998, 11, 1", "2013, 4, 16",
                    "Use 1 Force to deploy on opponent's side at any unoccupied site. Moves during your control phase, like a character, at normal use of the Force. When present with Leia or a warrior of ability < 3, choose one to be lost. Seeker also lost."},
            {"2_53o1", "1998, 11, 1", "2002, 1, 29",
                    "During a battle at a holosite, add one battle destiny. OR If a Wookiee survived a battle you just lost, deploy on one opponent's character of ability < 5 present. Character is Disarmed (power -1 and may no longer carry weapons)."},
            {"3_44o1", "1998, 11, 1", "2002, 1, 29",
                    "If opponent just deployed a card (except an Immediate Effect), use 3 Force to return it to opponent's hand. Any Force used to deploy that card remains used. On opponent's next turn, if possible, opponent must redeploy that card (for free) using same target(s)."},
            {"3_127o1", "1998, 11, 1", "2002, 1, 29",
                    "If opponent just deployed a card (except an Immediate Effect), use 3 Force to return it to opponent's hand. Any Force used to deploy that card remains used. On opponent's next turn, if possible, opponent must redeploy that card (for free) using same target(s)."},
            {"2_118d", "1998, 11, 1", "2003, 1, 27",
                    "Use 1 Force to target a starfighter's permanent pilot. Draw destiny. If destiny > 2, deploy on starfighter to remove permanent pilot (otherwise, Effect is lost). May add 1 pilot. (Immune to Alter.)"},
            {"3_76d", "1998, 11, 1", "2007, 7, 6",
                    "Deploy at same exterior site as your mining droid. 'Explodes' if a character deploys or moves (without using a vehicle or starfighter) to or across same site. Draw destiny. Character lost if destiny +2 > ability. Infantry Mine is also lost."},
            {"3_160d", "1998, 11, 1", "2007, 7, 6",
                    "Deploy at same exterior site as your mining droid. 'Explodes' if a character deploys or moves (without using a vehicle or starfighter) to or across same site. Draw destiny. Character lost if destiny +2 > ability. Infantry Mine is also lost."},
            {"3_42d", "1998, 11, 1", "2017, 5, 18",
                    "If opponent just initiated a battle at an exterior site with more than double your total power, use 1 Force to cancel the battle and move all your characters there to an adjacent site (for free) where the opponent has no presence."},
            {"3_19d", "1998, 11, 1", "2013, 4, 16",
                    "Whenever you just initiated a battle at same site as Shawn, your troopers at adjacent sites who have not already battled this turn may immediately move to same site."},
            {"2_140d", "1998, 11, 1", "2016, 9, 3",
                    "If a battle was just initiated at an interior site, use 1 Force to exclude from that battle all characters of ability > 2 and all leaders (on both sides)."},
            {"2_132d", "2002, 1, 29", "2007, 7, 6",
                    "If you just forfeited all your cards that participated in a battle you lost, cancel all remaining battle damage. (Immune to Sense.) OR Cancel Nightfall."},
            {"1_165d", "1998, 11, 1", "2013, 4, 16",
                    "Adds 2 to power of anything he pilots. Power +1 if at same site as Tarkin. If a battle was just initiated where Bast is aboard a starship, he may 'evacuate' (relocate) with one other non-droid character present to a related site."},
            {"2_42d", "2002, 1, 29", "2013, 4, 16",
                    "Deploy on Death Star: Trench. During your move phase, you may make an Attack Run as follows: Enter Trench: Move up to 3 of your starfighters into trench (for free). Dark Side may immediately follow with up to 3 TIEs (for free). Provide Cover: Identify your lead starfighter (Proton Torpedoes* required) and wingmen (if any). Turbolaser Batteries and TIEs with weapons may now target your starfighters (wingmen first, then lead if no wingmen remaining). Hit starfighters are immediately lost. It's Away!: Draw two destiny. Pull Up!: All starfighters now move to Death Star system (for free). If (total destiny + X + Y - Z) > 15, Death Star is \"blown away.\" X = ability of lead pilot or 3 if Targeting Computer is present. Y = total sites at largest Rebel Base (Yavin 4 or Hoth). Z = highest ability of TIE pilots present. *Your Proton Torpedoes are immune to Overload."},
    };

    private static LocalDate date(String text) {
        String[] parts = text.split(", ");
        return LocalDate.of(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]), Integer.parseInt(parts[2]));
    }

    @Test
    public void DecipherErrataTextsStatsAndDatesAreCorrect() {
        var library = new SwccgCardBlueprintLibrary();
        for (String[] row : STATES) {
            var errata = library.getSwccgoCardBlueprint(row[0]);
            var bare = library.getSwccgoCardBlueprint(row[0].replaceAll("[a-z]\\d?$", ""));
            assertEquals(row[0], row[3], errata.getGameText());
            assertEquals(row[0], "D-E1", errata.getTextState().label());
            assertEquals(row[0], date(row[1]), errata.getTextState().printedOn());
            assertEquals(row[0], date(row[2]), errata.getTextState().supersededOn());
            assertEquals(row[0], bare.getTitle(), errata.getTitle());
            assertEquals(row[0], bare.getUniqueness(), errata.getUniqueness());
            assertEquals(row[0], bare.getDestiny(), errata.getDestiny());
            assertEquals(row[0], bare.getCardSubtype(), errata.getCardSubtype());
        }
    }

    // ---------------------------------------------------------------- Leia Seeker

    private static boolean leiaSeekerFinds(String id, String targetId, boolean aboard) {
        var scn = ground(Map.of("target", targetId, "crawler", "1_150"), Map.of("seeker", id));
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.SkipToPhase(Phase.CONTROL);
        if (aboard) {
            scn.MoveCardsToLocation(site, scn.GetLSCard("crawler"));
            scn.BoardAsPassenger(scn.GetLSCard("crawler"), scn.GetLSCard("target"));
        }
        else {
            scn.MoveCardsToLocation(site, scn.GetLSCard("target"));
        }
        scn.MoveCardsToOpponentLocation(site, scn.GetDSCard("seeker"));
        scn.PassControlActions();
        settle(scn);
        assertEquals(lost(scn.GetLSCard("target")), lost(scn.GetDSCard("seeker")));
        return lost(scn.GetDSCard("seeker"));
    }

    @Test
    public void LeiaSeekerErrataFindsLeiaPresentWhateverHerAbility() {
        assertTrue(leiaSeekerFinds("2_160d", "1_17", false));
        assertFalse(leiaSeekerFinds("2_160", "1_17", false));
        // Present with it: not aboard an enclosed vehicle, unlike the printed card
        assertFalse(leiaSeekerFinds("2_160d", "1_28", true));
        assertTrue(leiaSeekerFinds("2_160o", "1_28", true));
    }

    @Test
    public void LeiaSeekerErrataMovesDuringYourControlPhase() {
        for (String id : List.of("2_160d", "2_160")) {
            var scn = ground(Map.of(), Map.of("seeker", id, "farm", "1_294"));
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetDSCard("farm"));
            scn.MoveCardsToOpponentLocation(scn.GetDSStartingLocation(), scn.GetDSCard("seeker"));
            scn.SkipToDSTurn(Phase.CONTROL);
            assertEquals(id.equals("2_160d"), scn.DSMoveAvailable(scn.GetDSCard("seeker")));
        }
    }

    // ---------------------------------------------------------------- Let The Wookiee Win

    @Test
    public void LetTheWookieeWinFirstErrataPlaysAfterTheBattle() {
        for (String id : List.of("2_53o1", "2_53")) {
            var scn = ground(Map.of("win", id, "chewie", "2_3"), Map.of("vader", "1_168"));
            var site = scn.GetDSStartingLocation();
            scn.StartGame();
            scn.MoveCardsToLocation(site, scn.GetLSCard("chewie"), scn.GetDSCard("vader"), scn.GetDSFiller(1));
            scn.MoveCardsToLSHand(scn.GetLSCard("win"));
            scn.DSStartBattleAndSkipToWeaponsSegment(site);
            scn.SkipToPowerSegment();
            scn.SkipBattleDestinyDraws(false);
            boolean justLost = passResponsesUntil(scn, () -> lightMay(scn, scn.GetLSCard("win"), "Disarm character"));
            assertEquals(id.equals("2_53"), justLost);
            if (!justLost) {
                passResponsesUntil(scn, scn::AwaitingLSBattleDamagePayment);
                while (scn.AwaitingLSBattleDamagePayment()) {
                    scn.LSChooseCard(scn.GetTopOfLSReserveDeck());
                    passResponsesUntil(scn, () -> scn.AwaitingLSBattleDamagePayment() || lightMay(scn, scn.GetLSCard("win"), "Disarm character"));
                }
                assertTrue(lightMay(scn, scn.GetLSCard("win"), "Disarm character"));
                scn.LSPlayCard(scn.GetLSCard("win"), "Disarm character");
                scn.LSChooseCard(scn.GetDSFiller(1));
                scn.PassAllResponses();
                assertTrue(scn.GetDSFiller(1).isDisarmed());
            }
        }
    }

    // ---------------------------------------------------------------- It Can Wait, I'd Just As Soon Kiss A Wookiee

    /** Dark Side deploys a blaster on one of two Stormtroopers and Light Side returns it to hand; then Dark Side's next deploy phase. */
    private static VirtualTableScenario blasterReturned(String id) {
        var scn = ground(Map.of("wait", id), Map.of("blaster", "1_317"));
        var blaster = scn.GetDSCard("blaster");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSFiller(1), scn.GetDSFiller(2));
        scn.MoveCardsToLSHand(scn.GetLSCard("wait"));
        scn.MoveCardsToDSHand(blaster);
        scn.LSActivateForceCheat(3);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(blaster);
        scn.DSChooseCard(scn.GetDSFiller(1));
        assertTrue(passResponsesUntil(scn, () -> lightMay(scn, scn.GetLSCard("wait"), "Return")));
        scn.LSPlayCard(scn.GetLSCard("wait"), "Return");
        scn.PassAllResponses();
        assertInHand(blaster);
        scn.SkipToDSTurn(Phase.DEPLOY);
        return scn;
    }

    @Test
    public void ItCanWaitFirstErrataCardMustBeRedeployedOnTheSameTarget() {
        // Same target: only the Stormtrooper that had the blaster. As printed: any warrior at the same location
        for (String id : List.of("3_44o1", "3_44o")) {
            var scn = blasterReturned(id);
            int force = scn.GetDSForcePileCount();
            scn.DSUseCardAction(scn.GetDSCard("blaster"), "Deploy");
            assertEquals(id, id.equals("3_44o"), scn.DSHasCardChoiceAvailable(scn.GetDSFiller(2)));
            if (scn.DSHasCardChoiceAvailable(scn.GetDSFiller(1))) {
                scn.DSChooseCard(scn.GetDSFiller(1));
            }
            scn.PassAllResponses();
            assertTrue(scn.IsAttachedTo(scn.GetDSFiller(1), scn.GetDSCard("blaster")));
            assertEquals(force, scn.GetDSForcePileCount());
        }
    }

    @Test
    public void ItCanWaitFirstErrataRedeploysTheCardAtTheEndOfTheDeployPhase() {
        for (String id : List.of("3_44o1", "3_44")) {
            var scn = blasterReturned(id);
            scn.PassDeployActions();
            settle(scn);
            assertEquals(id, id.equals("3_44o1"), scn.IsAttachedTo(scn.GetDSFiller(1), scn.GetDSCard("blaster")));
        }
    }

    @Test
    public void IdJustAsSoonKissAWookieeFirstErrataCardMustBeRedeployedToTheSameLocation() {
        for (String id : List.of("3_127o1", "3_127")) {
            var scn = ground(Map.of("trooper", "1_28"), Map.of("kiss", id));
            var trooper = scn.GetLSCard("trooper");
            scn.StartGame();
            scn.MoveCardsToDSHand(scn.GetDSCard("kiss"));
            scn.MoveCardsToLSHand(trooper);
            scn.DSActivateForceCheat(4);
            scn.SkipToLSTurn(Phase.DEPLOY);
            scn.LSDeployCard(trooper);
            scn.LSChooseCard(scn.GetLSStartingLocation());
            assertTrue(passResponsesUntil(scn, () -> darkMay(scn, scn.GetDSCard("kiss"), "Return")));
            scn.DSPlayCard(scn.GetDSCard("kiss"), "Return");
            scn.PassAllResponses();
            assertInHand(trooper);
            scn.SkipToLSTurn(Phase.DEPLOY);
            scn.LSDeployCard(trooper);
            assertEquals(id, id.equals("3_127"), scn.LSHasCardChoiceAvailable(scn.GetDSStartingLocation()));
        }
    }

    // ---------------------------------------------------------------- Come With Me

    @Test
    public void ComeWithMeErrataAddsOnePilot() {
        for (String id : List.of("2_118d", "2_118")) {
            var scn = space(Map.of(), Map.of("effect", id, "ship", "221_42"));
            var ship = scn.GetDSCard("ship");
            scn.StartGame();
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), ship);
            scn.MoveCardsToDSHand(scn.GetDSCard("effect"));
            scn.SkipToDSTurn(Phase.DEPLOY);
            int capacity = scn.gameState().getAvailablePilotCapacity(scn.game().getModifiersQuerying(), ship, null);
            scn.PrepareDSDestiny(3);
            scn.DSDeployCard(scn.GetDSCard("effect"));
            scn.DSChooseCard(ship);
            scn.PassAllResponses();
            assertTrue(scn.game().getModifiersQuerying().getPermanentPilotsAboard(scn.gameState(), ship).isEmpty());
            assertEquals(id, capacity + (id.equals("2_118d") ? 1 : 2), scn.gameState().getAvailablePilotCapacity(scn.game().getModifiersQuerying(), ship, null));
        }
    }

    // ---------------------------------------------------------------- Infantry Mine

    @Test
    public void InfantryMineErrataComparesDestinyWithAbility() {
        // Boba Fett (ability 2, armor 5): 1 + 2
        for (String id : List.of("3_76d", "3_76")) {
            var scn = ground(Map.of("mine", id), Map.of("boba", "105_4"));
            scn.StartGame();
            scn.AttachCardsTo(scn.GetDSStartingLocation(), scn.GetLSCard("mine"));
            scn.MoveCardsToDSHand(scn.GetDSCard("boba"));
            scn.DSActivateForceCheat(5);
            scn.SkipToPhase(Phase.DEPLOY);
            scn.PrepareLSDestiny(1);
            scn.DSDeployCard(scn.GetDSCard("boba"));
            scn.DSChooseCard(scn.GetDSStartingLocation());
            scn.PassAllResponses();
            assertEquals(id, id.equals("3_76d"), lost(scn.GetDSCard("boba")));
        }
        // Heavy Infantry Mandalorian (ability 2, armor 4): 1 + 2
        for (String id : List.of("3_160d", "3_160")) {
            var scn = ground(Map.of("mando", "216_30"), Map.of("mine", id));
            var mando = scn.GetLSCard("mando");
            scn.StartGame();
            scn.AttachCardsTo(scn.GetDSStartingLocation(), scn.GetDSCard("mine"));
            scn.MoveCardsToLSHand(mando);
            scn.LSActivateForceCheat(8);
            scn.SkipToLSTurn(Phase.DEPLOY);
            scn.PrepareDSDestiny(1);
            scn.LSDeployCard(mando);
            scn.LSChooseCard(scn.GetDSStartingLocation());
            scn.PassAllResponses();
            assertEquals(id, id.equals("3_160d"), lost(mando));
        }
    }

    // ---------------------------------------------------------------- Fall Back!

    @Test
    public void FallBackErrataMovesCharactersAboardVehiclesToo() {
        for (String id : List.of("3_42d", "3_42")) {
            var scn = ground(Map.of("fallback", id, "speeder", "3_69"), Map.of("plains", "3_148", "ridge", "3_149", "kitik", "1_183", "vader", "1_168"));
            var plains = scn.GetDSCard("plains");
            var ridge = scn.GetDSCard("ridge");
            scn.StartGame();
            scn.MoveLocationToTable(plains);
            scn.MoveLocationToTable(ridge);
            scn.MoveCardsToLocation(plains, scn.GetLSFiller(1), scn.GetLSCard("speeder"), scn.GetDSCard("kitik"), scn.GetDSCard("vader"));
            scn.BoardAsPassenger(scn.GetLSCard("speeder"), scn.GetLSFiller(2));
            scn.MoveCardsToLSHand(scn.GetLSCard("fallback"));
            scn.LSActivateForceCheat(2);
            scn.SkipToDSTurn(Phase.BATTLE);
            scn.DSUseCardAction(plains, "Initiate battle");
            scn.PassForceUseResponses();
            assertTrue(passResponsesUntil(scn, () -> lightMay(scn, scn.GetLSCard("fallback"), "Fall back")));
            scn.LSPlayCard(scn.GetLSCard("fallback"), "Fall back");
            scn.LSChooseCard(ridge);
            settle(scn);
            assertFalse(scn.IsActiveBattle());
            assertAtLocation(ridge, scn.GetLSFiller(1));
            assertEquals(id, id.equals("3_42"), scn.IsAboard(scn.GetLSCard("speeder"), scn.GetLSFiller(2)));
        }
    }

    // ---------------------------------------------------------------- Shawn Valdez

    @Test
    public void ShawnValdezErrataMoveIsNotTheTroopersRegularMove() {
        for (String id : List.of("3_19d", "3_19")) {
            var scn = ground(Map.of("shawn", id, "trooper", "1_28"), Map.of("cantina", "1_290"));
            var site = scn.GetDSStartingLocation();
            var trooper = scn.GetLSCard("trooper");
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetDSCard("cantina"));
            scn.MoveCardsToLocation(site, scn.GetLSCard("shawn"), scn.GetDSFiller(1));
            scn.MoveCardsToLocation(scn.GetDSCard("cantina"), trooper);
            scn.LSActivateForceCheat(6);
            scn.SkipToLSTurn(Phase.BATTLE);
            // The trooper already made its regular move this turn
            scn.game().getModifiersQuerying().regularMovePerformed(trooper);
            scn.LSUseCardAction(site, "Initiate battle");
            scn.PassForceUseResponses();
            boolean offered = passResponsesUntil(scn, () -> lightMay(scn, scn.GetLSCard("shawn"), "Move adjacent trooper here"));
            assertEquals(id, id.equals("3_19d"), offered);
            if (offered) {
                scn.LSUseCardAction(scn.GetLSCard("shawn"), "Move adjacent trooper here");
                scn.LSChooseCard(trooper);
                settle(scn);
                assertAtLocation(site, trooper);
            }
        }
    }

    // ---------------------------------------------------------------- Ghhhk

    @Test
    public void GhhhkErrataMayNotBePlayedWhileACardThatMayNotBeForfeitedIsLeft() {
        for (String id : List.of("2_132d", "2_132")) {
            var scn = ground(Map.of("chewie", "2_3", "luke", "1_19"), Map.of("ghhhk", id));
            var site = scn.GetDSStartingLocation();
            scn.StartGame();
            scn.MoveCardsToLocation(site, scn.GetLSCard("chewie"), scn.GetLSCard("luke"), scn.GetDSFiller(1), scn.GetDSFiller(2));
            scn.MoveCardsToDSHand(scn.GetDSCard("ghhhk"));
            scn.ApplyAdHocModifier(new MayNotBeForfeitedInBattleModifier(scn.GetDSFiller(2), scn.GetDSFiller(2)));
            scn.LSStartBattleAndSkipToWeaponsSegment(site);
            scn.SkipToDamageSegment(false);
            passResponsesUntil(scn, scn::AwaitingDSBattleDamagePayment);
            scn.DSChooseCard(scn.GetDSFiller(1));
            assertEquals(id, id.equals("2_132"), passResponsesUntil(scn, () -> darkMay(scn, scn.GetDSCard("ghhhk"), "Cancel all remaining battle damage")));
        }
    }

    // ---------------------------------------------------------------- Chief Bast

    @Test
    public void ChiefBastErrataEvacuatesFromABattleAtACloudSector() {
        for (String id : List.of("1_165d", "1_165o", "1_165")) {
            var scn = ground(Map.of("xwing", "1_146", "bespin", "5_76", "clouds", "5_85"), Map.of("bast", id, "destroyer", "1_302"));
            var clouds = scn.GetLSCard("clouds");
            var bast = scn.GetDSCard("bast");
            var ship = scn.GetDSCard("destroyer");
            var walkway = scn.GetLSStartingLocation();
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetLSCard("bespin"));
            scn.MoveLocationToTable(clouds);
            scn.MoveCardsToLocation(clouds, ship, scn.GetLSCard("xwing"));
            scn.BoardAsPilot(ship, bast);
            scn.BoardAsPassenger(ship, scn.GetDSFiller(1));
            scn.DSActivateForceCheat(4);
            scn.SkipToDSTurn(Phase.BATTLE);
            scn.DSUseCardAction(clouds, "Initiate battle");
            scn.PassForceUseResponses();
            boolean may = passResponsesUntil(scn, () -> darkMay(scn, bast, "'Evacuate' to related site"));
            assertEquals(id, !id.equals("1_165"), may);
            if (may) {
                scn.DSUseCardAction(bast, "'Evacuate' to related site");
                // Chasm Walkway is the related (Bespin) site
                if (scn.DSHasCardChoiceAvailable(walkway)) {
                    scn.DSChooseCard(walkway);
                }
                if (scn.DSHasCardChoiceAvailable(scn.GetDSFiller(1))) {
                    scn.DSChooseCard(scn.GetDSFiller(1));
                }
                settle(scn);
                assertAtLocation(walkway, bast, scn.GetDSFiller(1));
            }
        }
    }
}
