package com.gempukku.swccgo.cards.set1115.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1115_040_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("somersault", "5_70");
                    put("lsSkull", "6_74");
                    put("luke", "1_19");
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("chokk", "1115_40");
                    put("stormtrooper", "1_194");
                    put("skull", "7_264");
                    put("droid", "1_175");
                    put("trooper2", "1_194");
                }},
                40, 40,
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
    public void ChokkStatsAreCorrect() {
        var scn = new VirtualTableScenario(
                new HashMap<>() {{ put("filler", "1_19"); }},
                new HashMap<>() {{ put("chokk", "1115_40"); }},
                10, 10,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
        var card = scn.GetDSCard("chokk").getBlueprint();
        assertEquals("Chokk", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getArmor(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_15, card.getExpansionSet());
    }

    @Test
    public void ChokkStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("chokk").getBlueprint();

        assertEquals("Chokk", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getArmor(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.WARRIOR);
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BODYGUARD);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_15, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    private int forceSpentDeployingChokk(VirtualTableScenario scn, PhysicalCardImpl site) {
        var chokk = scn.GetDSCard("chokk");

        scn.MoveCardsToDSHand(chokk);
        scn.DSActivateForceCheat(6);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(chokk, site);
        assertAtLocation(site, chokk);
        return force - scn.GetDSForcePileCount();
    }


    @Test
    public void ChokkDeploysForOneLessToTatooine() {
        var scn = GetScenario();

        scn.StartGame();
        assertEquals(2, forceSpentDeployingChokk(scn, scn.GetDSStartingLocation()));
    }

    @Test
    public void ChokkDeploysForFullCostElsewhere() {
        var scn = GetScenario();

        scn.StartGame();
        assertEquals(3, forceSpentDeployingChokk(scn, scn.GetLSStartingLocation()));
    }

    @Test
    public void ChokkIsPlacedInUsedPileToStopInterruptsUntilTheWeaponsSegmentEnds() {
        var scn = GetScenario();
        var chokk = scn.GetDSCard("chokk");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var trooper2 = scn.GetDSCard("trooper2");
        var skull = scn.GetDSCard("skull");
        var rebel = scn.GetLSCard("rebel");
        var luke = scn.GetLSCard("luke");
        var lsSkull = scn.GetLSCard("lsSkull");
        var somersault = scn.GetLSCard("somersault");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, chokk, stormtrooper, rebel);
        scn.MoveCardsToTopOfOwnLostPile(trooper2, luke);
        scn.MoveCardsToDSHand(skull);
        scn.MoveCardsToLSHand(lsSkull, somersault);
        scn.LSActivateForceCheat(5);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(chokk, "Place in Used Pile");
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, chokk);
        assertEquals(force - 1, scn.GetDSForcePileCount());

        //test1: neither player may play an Interrupt during the weapons segment
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertFalse(scn.DSCardPlayAvailable(skull)); //test1
        scn.DSPass();
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertFalse(scn.LSCardPlayAvailable(lsSkull)); //test1
        scn.LSPass();

        //test2: afterwards they may
        scn.LSExpectDecision("Optional responses");
        assertTrue(scn.LSCardPlayAvailable(somersault)); //test2
    }

    @Test
    public void ChokkMayStayInBattle() {
        var scn = GetScenario();
        var chokk = scn.GetDSCard("chokk");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var trooper2 = scn.GetDSCard("trooper2");
        var skull = scn.GetDSCard("skull");
        var rebel = scn.GetLSCard("rebel");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, chokk, stormtrooper, rebel);
        scn.MoveCardsToTopOfOwnLostPile(trooper2);
        scn.MoveCardsToDSHand(skull);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        assertTrue(scn.IsParticipatingInBattle(chokk));
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertTrue(scn.DSCardPlayAvailable(skull));
    }

    @Test
    public void ChokkCannotBePlacedInUsedPileWhenAloneOrOnlyWithADroid() {
        var scn = GetScenario();
        var chokk = scn.GetDSCard("chokk");
        var droid = scn.GetDSCard("droid");
        var rebel = scn.GetLSCard("rebel");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, chokk, droid, rebel);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertAtLocation(site, chokk);
    }

    @Test
    public void ChokkCannotBePlacedInUsedPileForABattleAtAnotherSite() {
        var scn = GetScenario();
        var chokk = scn.GetDSCard("chokk");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var trooper2 = scn.GetDSCard("trooper2");
        var rebel = scn.GetLSCard("rebel");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), chokk, trooper2);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), stormtrooper, rebel);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
    }

    @Test
    public void ChokkCannotBePlacedInUsedPileWithoutForce() {
        var scn = GetScenario();
        var chokk = scn.GetDSCard("chokk");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var rebel = scn.GetLSCard("rebel");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, chokk, stormtrooper, rebel);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.DrainDSForcePileTo(0);
        scn.LSInitiateBattle(site);
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
    }
}
