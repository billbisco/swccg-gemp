package com.gempukku.swccgo.cards.set4.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_4_175_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("leia", "1_17");
                    put("trooper", "1_28");
                    put("rifle", "1_152");
                    put("threepio", "1_5");
                }},
                new HashMap<>() {{
                    put("gun", "4_175");
                    put("bossk", "4_92");
                    put("trooper1", "1_194");
                    put("jawa", "1_182");
                    put("boba", "105_4");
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
    public void BossksMortarGunStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("gun").getBlueprint();

        assertEquals("Bossk's Mortar Gun", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DAGOBAH, card.getExpansionSet());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertTrue(card.hasPersona(Persona.BOSSKS_MORTAR_GUN));
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
            add(Icon.DAGOBAH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private void DeployAndAssertForceUsed(VirtualTableScenario scn, PhysicalCardImpl bearer, int expected) {
        var luke = scn.GetLSCard("luke");
        var gun = scn.GetDSCard("gun");
        var bossk = scn.GetDSCard("bossk");
        var trooper1 = scn.GetDSCard("trooper1");
        var jawa = scn.GetDSCard("jawa");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), bossk, trooper1, jawa, luke);
        scn.MoveCardsToDSHand(gun);
        scn.DSActivateForceCheat(6);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(gun);
        assertTrue(scn.DSHasCardChoicesAvailable(bossk, trooper1));
        assertTrue(scn.DSHasCardChoicesNotAvailable(jawa, luke));
        scn.DSChooseCard(bearer);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(bearer, gun));
        assertEquals(force - expected, scn.GetDSForcePileCount());
    }

    private void Fire(VirtualTableScenario scn, int destiny) {
        var luke = scn.GetLSCard("luke");
        var leia = scn.GetLSCard("leia");
        var rifle = scn.GetLSCard("rifle");
        var threepio = scn.GetLSCard("threepio");
        var gun = scn.GetDSCard("gun");
        var bossk = scn.GetDSCard("bossk");
        var trooper1 = scn.GetDSCard("trooper1");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, bossk, trooper1, luke, leia, threepio);
        scn.AttachCardsTo(bossk, gun);
        scn.AttachCardsTo(luke, rifle);
        scn.DSActivateForceCheat(6);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        int force = scn.GetDSForcePileCount();
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(gun, "Fire");
        scn.PassAllResponses();
        assertEquals(force - 2, scn.GetDSForcePileCount());
    }

    private void BattleWithForceLeft(VirtualTableScenario scn, int force) {
        var luke = scn.GetLSCard("luke");
        var gun = scn.GetDSCard("gun");
        var bossk = scn.GetDSCard("bossk");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, bossk, luke);
        scn.AttachCardsTo(bossk, gun);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSActivateForceCheat(4);
        scn.DrainDSForcePileTo(force + 1);
        scn.DSInitiateBattle(site);
        assertEquals(force, scn.GetDSForcePileCount());
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
    }

    @Test
    public void BossksMortarGunDeploysOnBosskForTwoForce() {
        var scn = GetScenario();
        var bossk = scn.GetDSCard("bossk");

        DeployAndAssertForceUsed(scn, bossk, 2);
    }

    @Test
    public void BossksMortarGunDeploysOnOtherWarriorForFourForce() {
        var scn = GetScenario();
        var trooper1 = scn.GetDSCard("trooper1");

        DeployAndAssertForceUsed(scn, trooper1, 4);
    }

    @Test
    public void BossksMortarGunLosesOneOpponentsCardWithThatDestinyNumberOfYourChoice() {
        var scn = GetScenario();
        //test1: opponent's cards of destiny 1; not your own
        //test2: the chosen one is lost, the other stays
        var luke = scn.GetLSCard("luke");
        var leia = scn.GetLSCard("leia");
        var rifle = scn.GetLSCard("rifle");
        var threepio = scn.GetLSCard("threepio");
        var gun = scn.GetDSCard("gun");
        var bossk = scn.GetDSCard("bossk");
        var trooper1 = scn.GetDSCard("trooper1");

        Fire(scn, 1);
        assertTrue(scn.DSHasCardChoicesAvailable(luke, leia)); //test1
        assertTrue(scn.DSHasCardChoicesNotAvailable(bossk, trooper1, gun, threepio, rifle));
        scn.DSChooseCard(leia);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, leia); //test2
        assertAtLocation(scn.GetDSStartingLocation(), luke, bossk, trooper1);
    }

    @Test
    public void BossksMortarGunLosesNothingWhenNoCardHasThatDestinyNumber() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var leia = scn.GetLSCard("leia");
        var threepio = scn.GetLSCard("threepio");
        var gun = scn.GetDSCard("gun");
        var bossk = scn.GetDSCard("bossk");
        var trooper1 = scn.GetDSCard("trooper1");

        Fire(scn, 7);
        assertAtLocation(scn.GetDSStartingLocation(), luke, leia, threepio, bossk, trooper1);
        assertTrue(scn.IsAttachedTo(bossk, gun));
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
    }

    @Test
    public void BossksMortarGunExplodesWhenDestinyIsZero() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var leia = scn.GetLSCard("leia");
        var gun = scn.GetDSCard("gun");
        var bossk = scn.GetDSCard("bossk");
        var trooper1 = scn.GetDSCard("trooper1");

        Fire(scn, 0);
        scn.DSChooseCard(bossk);
        scn.PassAllResponses();
        assertTrue(scn.GetDSLostPile().contains(bossk));
        assertTrue(scn.GetDSLostPile().contains(gun));
        assertAtLocation(scn.GetDSStartingLocation(), luke, leia, trooper1);
    }

    @Test
    public void BossksMortarGunFiresWithTwoForce() {
        var scn = GetScenario();
        var gun = scn.GetDSCard("gun");

        BattleWithForceLeft(scn, 2);
        assertTrue(scn.DSCardActionAvailable(gun, "Fire"));
    }

    @Test
    public void BossksMortarGunCannotFireWithOneForce() {
        var scn = GetScenario();
        var gun = scn.GetDSCard("gun");

        BattleWithForceLeft(scn, 1);
        assertFalse(scn.DSCardActionAvailable(gun, "Fire"));
    }
}
