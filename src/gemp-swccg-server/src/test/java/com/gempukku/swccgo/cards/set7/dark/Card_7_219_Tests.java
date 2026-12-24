package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_7_219_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("obiwan", "1_21");
                    put("luke", "1_19");
                    put("lando", "5_5");
                    put("homeone", "9_74");
                    put("falcon", "1_143");
                    put("alter", "1_71");
                    put("yavin", "1_135");
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("day", "7_219");
                    put("hoth", "3_143");
                    put("vader", "1_168");
                    put("blastdoor", "1_210");
                    put("deathstar", "2_143");
                    put("superlaser", "2_161");
                    put("ignition", "2_130");
                    put("corridor", "1_286");
                    put("warroom", "1_287");
                    put("core", "1_283");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void ADayLongRememberedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("day").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_LOCATION);
        }});
    }

    @Test
    public void ADayLongRememberedDeploysOnlyOnYavin4OrHothSystem() {
        var scn = GetScenario();
        var day = scn.GetDSCard("day");
        var hoth = scn.GetDSCard("hoth");
        var deathstar = scn.GetDSCard("deathstar");
        var yavin = scn.GetLSCard("yavin");

        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveLocationToTable(hoth);
        scn.MoveLocationToTable(deathstar);
        scn.MoveCardsToDSHand(day);
        scn.SkipToDSTurn(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(day);
        assertTrue(scn.DSHasCardChoicesAvailable(yavin, hoth));
        assertTrue(scn.DSHasCardChoicesNotAvailable(deathstar, scn.GetDSStartingLocation()));
        scn.DSChooseCard(yavin);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(yavin, day));
        assertEquals(force, scn.GetDSForcePileCount());
    }

    @Test
    public void ADayLongRememberedCannotDeployWhileObiWanIsOnTable() {
        var scn = GetScenario();
        var day = scn.GetDSCard("day");
        var hoth = scn.GetDSCard("hoth");
        var obiwan = scn.GetLSCard("obiwan");

        scn.StartGame();
        scn.MoveLocationToTable(hoth);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), obiwan);
        scn.MoveCardsToDSHand(day);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertFalse(scn.DSDeployAvailable(day));
    }

    @Test
    public void ADayLongRememberedIsCanceledWhenObiWanDeploysButNotWhenAnotherCharacterDoes() {
        var scn = GetScenario();
        var day = scn.GetDSCard("day");
        var hoth = scn.GetDSCard("hoth");
        var obiwan = scn.GetLSCard("obiwan");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        scn.MoveLocationToTable(hoth);
        scn.AttachCardsTo(hoth, day);
        scn.MoveCardsToLSHand(obiwan, luke);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(12);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCardAndPassResponses(luke, scn.GetLSStartingLocation());
        assertTrue(scn.IsAttachedTo(hoth, day));
        scn.DSPass();
        scn.LSDeployCardAndPassResponses(obiwan, scn.GetLSStartingLocation());
        assertInZone(Zone.LOST_PILE, day);
    }

    @Test
    public void ADayLongRememberedDoesNothingBeforeTheSystemIsBlownAway() {
        var scn = GetScenario();
        var day = scn.GetDSCard("day");
        var hoth = scn.GetDSCard("hoth");
        var luke = scn.GetLSCard("luke");
        var homeone = scn.GetLSCard("homeone");
        var xwing = scn.GetLSCard("xwing");

        scn.StartGame();
        scn.MoveLocationToTable(hoth);
        scn.AttachCardsTo(hoth, day);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), luke);
        scn.MoveCardsToLSHand(xwing);
        assertTrue(scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), luke) > 0);
        assertEquals(2, scn.GetDeployCost(xwing));
    }

    /** Fires the superlaser at Yavin 4: 7 + 2 Death Star sites - 0. */
    private void BlowAwayYavin4(VirtualTableScenario scn) {
        var deathstar = scn.GetDSCard("deathstar");
        var superlaser = scn.GetDSCard("superlaser");
        var ignition = scn.GetDSCard("ignition");
        var corridor = scn.GetDSCard("corridor");
        var warroom = scn.GetDSCard("warroom");
        var yavin = scn.GetLSCard("yavin");
        scn.MoveLocationToTable(yavin);
        scn.MoveLocationToTable(deathstar);
        scn.MoveLocationToTable(corridor);
        scn.MoveLocationToTable(warroom);
        scn.AttachCardsTo(deathstar, superlaser);
        deathstar.setSystemOrbited("Yavin 4");
        scn.MoveCardsToDSHand(ignition);
        scn.AttachCardsTo(yavin, scn.GetDSCard("day"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.PrepareDSDestiny(7);
        scn.DSPlayCard(ignition);
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertTrue(yavin.isBlownAway());
    }

    @Test
    public void ADayLongRememberedRelocatesToOpponentsSideOfTableWhenItsSystemIsBlownAway() {
        var scn = GetScenario();
        //test1: relocated to the Light Side of the table
        //test2: Rebels and Rebel starships are deploy +8; other cards are not
        //test3: Rebels and Rebel starships lose immunity to attrition; others keep theirs
        var day = scn.GetDSCard("day");
        var vader = scn.GetDSCard("vader");
        var luke = scn.GetLSCard("luke");
        var lando = scn.GetLSCard("lando");
        var homeone = scn.GetLSCard("homeone");
        var falcon = scn.GetLSCard("falcon");
        var xwing = scn.GetLSCard("xwing");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), luke, vader);
        scn.MoveCardsToLSHand(xwing, lando, falcon);
        assertTrue(scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), luke) > 0);
        int falconCost = scn.GetDeployCost(falcon);
        BlowAwayYavin4(scn);
        assertInZone(Zone.SIDE_OF_TABLE, day); //test1
        assertEquals(scn.LS, day.getZoneOwner());
        assertEquals(2 + 8, scn.GetDeployCost(xwing)); //test2
        assertEquals(3, scn.GetDeployCost(lando));
        assertEquals(0, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), luke), scn.epsilon); //test3
        assertTrue(scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), vader) > 0);
    }

    @Test
    public void ADayLongRememberedIsImmuneToAlter() {
        var scn = GetScenario();
        var day = scn.GetDSCard("day");
        var hoth = scn.GetDSCard("hoth");
        var blastdoor = scn.GetDSCard("blastdoor");
        var alter = scn.GetLSCard("alter");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        scn.MoveLocationToTable(hoth);
        scn.AttachCardsTo(hoth, day);
        scn.MoveCardsToDSSideOfTable(blastdoor);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), luke);
        scn.MoveCardsToLSHand(alter);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(alter);
        assertTrue(scn.LSHasCardChoiceAvailable(blastdoor));
        assertFalse(scn.LSHasCardChoiceAvailable(day));
    }
}
