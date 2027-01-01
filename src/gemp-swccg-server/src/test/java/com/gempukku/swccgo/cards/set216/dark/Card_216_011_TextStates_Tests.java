package com.gempukku.swccgo.cards.set216.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.cards.textstates.ModernTextStateSupport.*;
import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Older Players Committee text of 216_11 against the current card. */
public class Card_216_011_TextStates_Tests {
    @Test
    public void OnTheVergeOfGreatnessPrintedTextStateInfoAndStats() {
        var scn = unstarted(cards(), cards("card", "216_11o"));
        var card = scn.GetDSCard("card").getBlueprint();
        assertTextState(card, "216_11", "Printed", LocalDate.of(2021, 9, 3),
                "Deploy [Set 16] Death Star and Scarif systems, Citadel Tower, Commence Primary Ignition, and Shield Gate.\nFor remainder of game, you may not deploy characters of ability > 4 (except Vader). Vader is power +2 and he (or a Star Destroyer he is piloting) may make a regular move to a battle just initiated.\nWhile this side up, once per turn, may [download] a site (or Imperial trooper) to Scarif.\nFlip this card if Krennic or Tarkin on Scarif and Death Star orbiting Scarif.");
        assertEquals(0, card.getDestiny(), 0.01);
        scn.BlueprintIconCheck(card, List.of(Icon.OBJECTIVE, Icon.VIRTUAL_SET_16));
        var back = scn.GetDSCard("card").getOtherSideBlueprint();
        assertEquals(Title.Taking_Control_Of_The_Weapon, back.getTitle());
        assertEquals(7, back.getDestiny(), 0.01);
        assertEquals("216_11", back.getTextState().currentId());
        assertTrue(back.getGameText().startsWith("While this side up, your Force generation is +2 for each 'blown away' Scarif site."));
    }

    private static StartingSetup verge(String id) {
        return new StartingSetup() {
            @Override
            public HashMap<String, String> Cards() {
                return cards("verge", id, "deathstar", "216_7", "scarif", "216_13", "tower", "216_15", "gate", "216_18", "ignition", "209_45");
            }

            @Override
            public void Setup(VirtualTableScenario scn) {
            }
        };
    }

    private static VirtualTableScenario game(String id) {
        var scn = table(cards("rebel", "1_28", "luke", "1_19"), cards("vader", "1_168", "krennic", "209_36", "tarkin", "1_179", "ponda", "1_190", "emperor", "9_109", "trooper", "1_194",
                "beach", "216_14", "command", "216_16", "doctrine", "200_113", "commander", "2_91"), StartingSetup.DefaultLSGroundLocation, verge(id));
        scn.StartGame();
        return scn;
    }

    @Test
    public void OnTheVergeOfGreatnessPrintedAlsoDeploysCommencePrimaryIgnition() {
        for (String id : new String[]{"216_11o", "216_11"}) {
            var scn = game(id);
            assertInZone(Zone.LOCATIONS, scn.GetDSCard("deathstar"), scn.GetDSCard("scarif"), scn.GetDSCard("tower"));
            assertTrue(scn.IsAttachedTo(scn.GetDSCard("scarif"), scn.GetDSCard("gate")));
            assertEquals(id.equals("216_11o"), scn.IsAttachedTo(scn.GetDSCard("deathstar"), scn.GetDSCard("ignition")));
        }
    }

    @Test
    public void OnTheVergeOfGreatnessPrintedRestrictsAbilityInsteadOfNonImperials() {
        for (String id : new String[]{"216_11o", "216_11"}) {
            var scn = game(id);
            scn.MoveCardsToHand(scn.GetDSCard("ponda"), scn.GetDSCard("emperor"), scn.GetDSCard("vader"));
            ready(scn, DS, 12, Phase.DEPLOY);
            assertEquals(id.equals("216_11o"), scn.DSDeployAvailable(scn.GetDSCard("ponda")));
            assertEquals(id.equals("216_11"), scn.DSDeployAvailable(scn.GetDSCard("emperor")));
            assertTrue(scn.DSDeployAvailable(scn.GetDSCard("vader")));
        }
    }

    @Test
    public void OnTheVergeOfGreatnessPrintedMakesVaderPowerPlusTwo() {
        for (String id : new String[]{"216_11o", "216_11"}) {
            var scn = game(id);
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("vader"));
            assertEquals(6 + (id.equals("216_11o") ? 2 : 0), scn.GetPower(scn.GetDSCard("vader")));
        }
    }

    @Test
    public void OnTheVergeOfGreatnessPrintedMovesVaderToABattleJustInitiatedOnTheFrontSide() {
        for (String id : new String[]{"216_11o", "216_11"}) {
            var scn = game(id);
            var tower = scn.GetDSCard("tower");
            var beach = scn.GetDSCard("beach");
            scn.MoveLocationToTable(beach);
            scn.MoveCardsToLocation(beach, scn.GetDSCard("vader"));
            scn.MoveCardsToLocation(tower, scn.GetDSCard("trooper"), scn.GetLSCard("rebel"));
            battle(scn, DS, tower);
            boolean offered = offeredUntil(scn, DS, scn.GetDSCard("verge"), "Move Vader", () -> scn.AwaitingLSWeaponsSegmentActions() || scn.AwaitingDSWeaponsSegmentActions());
            assertEquals(id.equals("216_11o"), offered);
            if (offered) {
                scn.DSUseCardAction(scn.GetDSCard("verge"), "Move Vader");
                choose(scn, DS, scn.GetDSCard("vader"));
                for (int i = 0; i < 40 && !scn.AwaitingDSWeaponsSegmentActions(); i++)
                    step(scn);
                assertAtLocation(tower, scn.GetDSCard("vader"));
            }
        }
    }

    @Test
    public void OnTheVergeOfGreatnessPrintedDeploysAnImperialTrooperToScarifOncePerTurn() {
        var scn = game("216_11o");
        ready(scn, DS, 6, Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("trooper"), scn.GetDSCard("ponda"));
        scn.DSUseCardAction(scn.GetDSCard("verge"), "Deploy a site or Imperial trooper");
        for (int i = 0; i < 20 && !mayChoose(scn, DS, scn.GetDSCard("trooper")); i++)
            step(scn);
        assertFalse(mayChoose(scn, DS, scn.GetDSCard("ponda")));
        scn.DSChooseCard(scn.GetDSCard("trooper"));
        if (mayChoose(scn, DS, scn.GetDSCard("tower")))
            scn.DSChooseCard(scn.GetDSCard("tower"));
        settle(scn);
        assertAtLocation(scn.GetDSCard("tower"), scn.GetDSCard("trooper"));
        stepTo(scn, DS, Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("verge")));
    }

    private static VirtualTableScenario flipped() {
        var scn = game("216_11o");
        scn.GetDSCard("deathstar").setSystemOrbited("Scarif");
        scn.MoveCardsToLocation(scn.GetDSCard("tower"), scn.GetDSCard("tarkin"));
        stepTo(scn, DS, Phase.CONTROL);
        assertTrue(scn.GetDSCard("verge").isFlipped());
        return scn;
    }

    @Test
    public void TakingControlOfTheWeaponPrintedAddsTwoForceForEachBlownAwayScarifSite() {
        var scn = flipped();
        var modifiers = scn.game().getModifiersQuerying();
        float before = modifiers.getTotalForceGeneration(scn.gameState(), DS);
        scn.MoveLocationToTable(scn.GetDSCard("beach"));
        float withBeach = modifiers.getTotalForceGeneration(scn.gameState(), DS);
        scn.GetDSCard("beach").setBlownAway(true);
        assertEquals(withBeach - 1 + 2, modifiers.getTotalForceGeneration(scn.gameState(), DS), 1.01);
        assertTrue(modifiers.getTotalForceGeneration(scn.gameState(), DS) >= before + 2);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("verge"), "Deploy"));
    }

    @Test
    public void TakingControlOfTheWeaponPrintedHelpsTarkinDoctrineAndCommencePrimaryIgnition() {
        var scn = flipped();
        var modifiers = scn.game().getModifiersQuerying();
        scn.AttachCardsTo(scn.GetDSCard("deathstar"), scn.GetDSCard("doctrine"));
        assertTrue(modifiers.isImmuneToCardTitle(scn.gameState(), scn.GetDSCard("doctrine"), Title.Alter));
        assertEquals(5 + 3, modifiers.getEpicEventCalculationTotal(scn.gameState(), scn.GetDSCard("ignition"), 5), 0.01);
        scn.MoveCardsToHand(scn.GetDSCard("tarkin"));
        assertEquals(5, modifiers.getEpicEventCalculationTotal(scn.gameState(), scn.GetDSCard("ignition"), 5), 0.01);
    }

    @Test
    public void TakingControlOfTheWeaponPrintedPlacesALostCharacterOutOfPlayUnlessOpponentLosesOneForce() {
        for (boolean pays : new boolean[]{false, true}) {
            var scn = flipped();
            var verge = scn.GetDSCard("verge");
            scn.MoveCardsToLocation(scn.GetDSCard("tower"), scn.GetLSCard("rebel"));
            stepTo(scn, DS, Phase.DEPLOY);
            int life = scn.GetLSLifeForceRemaining();
            scn.DSExecuteAdHocEffect(verge, new com.gempukku.swccgo.logic.effects.LoseCardFromTableEffect(
                    new com.gempukku.swccgo.logic.actions.TopLevelGameTextAction(verge, DS, verge.getCardId()), scn.GetLSCard("rebel")));
            passUntil(scn, DS, verge, "out of play");
            scn.DSUseCardAction(verge, "out of play");
            for (int i = 0; i < 20 && !scn.LSDecisionAvailable("lose 1 Force"); i++)
                step(scn);
            if (pays) scn.LSChooseYes();
            else scn.LSChooseNo();
            settle(scn);
            assertInZone(pays ? Zone.LOST_PILE : Zone.OUT_OF_PLAY, scn.GetLSCard("rebel"));
            assertEquals(pays ? 1 : 0, life - scn.GetLSLifeForceRemaining());
        }
    }

    @Test
    public void TakingControlOfTheWeaponPrintedFlipsWithoutYourLeaderOnScarifAndLeavesPlayWithoutShieldGate() {
        var scn = flipped();
        scn.MoveCardsToHand(scn.GetDSCard("tarkin"));
        scn.MoveCardsToLocation(scn.GetDSCard("tower"), scn.GetDSCard("commander"));
        stepTo(scn, DS, Phase.DEPLOY);
        assertTrue(scn.GetDSCard("verge").isFlipped());
        scn.MoveCardsToHand(scn.GetDSCard("commander"));
        stepTo(scn, DS, Phase.BATTLE);
        assertFalse(scn.GetDSCard("verge").isFlipped());
        scn = flipped();
        scn.MoveOutOfPlay(scn.GetDSCard("gate"));
        stepTo(scn, DS, Phase.DEPLOY);
        assertInZone(Zone.OUT_OF_PLAY, scn.GetDSCard("verge"));
    }
}
