package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_1_055_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("mantellianSavrip", "1_55");
                    put("threepio", "1_5");
                    put("luke", "1_19");
                    put("han", "1_11");
                    put("trooper", "1_28");
                    put("blaster", "1_152");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("stormtrooper", "1_194");
                    put("dengar", "4_100");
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
    public void MantellianSavripStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("mantellianSavrip").getBlueprint();

        assertEquals("Mantellian Savrip", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEJARIK);
        }});
    }

    /** Vader defeats Luke, with no battle destiny. Han and a blaster are in hand. */
    private void LoseBattle(VirtualTableScenario scn) {
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("mantellianSavrip"));
        scn.MoveCardsToLSHand(scn.GetLSCard("han"), scn.GetLSCard("blaster"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("trooper"), scn.GetDSCard("vader"), scn.GetDSCard("dengar"));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.SkipToDamageSegment(false);
    }

    @Test
    public void MantellianSavripCostsThreeForceToDeploy() {
        var scn = GetScenario();
        var mantellianSavrip = scn.GetLSCard("mantellianSavrip");

        scn.StartGame();
        scn.MoveCardsToLSHand(mantellianSavrip);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(4);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(mantellianSavrip);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, mantellianSavrip);
        assertEquals(force - 3, scn.GetLSForcePileCount());
    }

    @Test
    public void MantellianSavripDeploysForFreeIfC3POIsOnTable() {
        var scn = GetScenario();
        var mantellianSavrip = scn.GetLSCard("mantellianSavrip");
        var threepio = scn.GetLSCard("threepio");

        scn.StartGame();
        scn.MoveCardsToLSHand(mantellianSavrip);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), threepio);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.DrainLSForcePileTo(0);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(mantellianSavrip);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, mantellianSavrip);
    }

    @Test
    public void MantellianSavripLetsYouUseACharacterFromHandAgainstBattleDamageAfterLosingABattle() {
        //test1: a weapon in hand may not be used
        //test2: battle damage reduced by Han's forfeit of 6
        //test3: Han is in Lost Pile
        var scn = GetScenario();
        var mantellianSavrip = scn.GetLSCard("mantellianSavrip");
        var han = scn.GetLSCard("han");
        var blaster = scn.GetLSCard("blaster");

        LoseBattle(scn);
        int damage = scn.GetUnpaidLSBattleDamage();
        scn.LSUseCardAction(mantellianSavrip);
        assertTrue(scn.LSHasCardChoicesAvailable(han));
        assertTrue(scn.LSHasCardChoiceNotAvailable(blaster)); //test1
        scn.LSChooseCard(han);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, han); //test3
        assertEquals(damage - 6, scn.GetUnpaidLSBattleDamage()); //test2
    }

    @Test
    public void MantellianSavripMayNotBeUsedAfterWinningABattle() {
        //test1: opponent, who lost, has battle damage; you may not use cards from hand
        var scn = GetScenario();
        var mantellianSavrip = scn.GetLSCard("mantellianSavrip");
        var han = scn.GetLSCard("han");
        var luke = scn.GetLSCard("luke");
        var stormtrooper = scn.GetDSCard("stormtrooper");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(mantellianSavrip);
        scn.MoveCardsToLSHand(han);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), luke, stormtrooper);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(2);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.SkipToDamageSegment(false);
        assertTrue(scn.LSWonBattle());
        assertTrue(scn.AwaitingDSBattleDamagePayment());
        if (scn.LSAnyDecisionsAvailable()) {
            fail();
        }
    }
}
