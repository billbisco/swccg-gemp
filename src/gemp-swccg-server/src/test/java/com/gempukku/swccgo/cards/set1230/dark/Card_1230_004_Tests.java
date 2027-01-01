package com.gempukku.swccgo.cards.set1230.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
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

public class Card_1230_004_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("bike", "8_83");
                    put("mando", "227_26");
                    put("leia", "1261_69");
                }},
                new HashMap<>() {{
                    put("igar", "1230_4");
                    put("walker", "8_172");
                    put("ship", "1_301");
                    put("swoop", "7_314");
                    put("clearing", "8_164");
                    put("stormtrooper", "1_194");
                    put("dark", "8_161");
                    put("ancient", "8_158");
                    put("dantooine", "1_282");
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
    public void CommanderIgarStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("igar").getBlueprint();

        assertEquals("Commander Igar", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
            add(Keyword.COMMANDER);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{

        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.ENDOR);
            add(Icon.LEGACY_BLOCK_3);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_3, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    private void startWalkerBattleAgainstTwoDestinies(VirtualTableScenario scn, PhysicalCardImpl vehicle, int force) {
        var igar = scn.GetDSCard("igar");
        var mando = scn.GetLSCard("mando");
        var dark = scn.GetDSCard("dark");

        scn.StartGame();
        scn.MoveLocationToTable(dark);
        scn.MoveCardsToLocation(dark, vehicle, mando);
        scn.BoardAsPilot(vehicle, igar);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.DrainDSForcePileTo(force);
        scn.PrepareLSDestiny(2);
        scn.PrepareLSDestiny(3);
        scn.LSInitiateBattle(dark);
        scn.SkipToPowerSegment();
        scn.LSChooseYes();
    }

    private void passToSecondDestiny(VirtualTableScenario scn) {
        scn.PassDestinyDrawResponses();
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
        scn.DSExpectDecision("DESTINY_DRAWN");
    }

    private void startBattleWithSpeederBikeNextDoor(VirtualTableScenario scn, PhysicalCardImpl vehicle) {
        var igar = scn.GetDSCard("igar");
        var bike = scn.GetLSCard("bike");
        var dark = scn.GetDSCard("dark");
        var ancient = scn.GetDSCard("ancient");

        scn.StartGame();
        scn.MoveLocationToTable(dark);
        scn.MoveLocationToTable(ancient);
        scn.MoveCardsToLocation(dark, vehicle, scn.GetLSCard("mando"));
        scn.BoardAsPilot(vehicle, igar);
        scn.MoveCardsToLocation(ancient, bike);
        scn.BoardAsPilot(bike, scn.GetLSCard("leia"));
        scn.LSActivateForceCheat(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(dark);
        scn.LSExpectDecision("Battle just initiated");
    }


    @Test
    public void CommanderIgarAddsThreeToPowerOfCombatVehicleHePilots() {
        var scn = GetScenario();
        var igar = scn.GetDSCard("igar");
        var walker = scn.GetDSCard("walker");
        var dark = scn.GetDSCard("dark");

        scn.StartGame();
        scn.MoveLocationToTable(dark);
        scn.MoveCardsToLocation(dark, walker);
        scn.BoardAsPilot(walker, igar);
        assertEquals(6, scn.GetPower(walker)); //3 printed
    }

    @Test
    public void CommanderIgarAddsTwoToPowerOfAnythingElseHePilots() {
        var scn = GetScenario();
        var igar = scn.GetDSCard("igar");
        var ship = scn.GetDSCard("ship");
        var dantooine = scn.GetDSCard("dantooine");

        scn.StartGame();
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToLocation(dantooine, ship);
        int withoutIgar = scn.GetPower(ship);
        scn.BoardAsPilot(ship, igar);
        assertEquals(withoutIgar + 2, scn.GetPower(ship));
    }

    @Test
    public void CommanderIgarCancelsOpponentsSecondBattleDestinyButNotTheFirst() {
        var scn = GetScenario();
        var igar = scn.GetDSCard("igar");
        var walker = scn.GetDSCard("walker");
        startWalkerBattleAgainstTwoDestinies(scn, walker, 2);

        //test1: the first battle destiny may not be canceled
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
        scn.DSExpectDecision("DESTINY_DRAWN");
        assertFalse(scn.DSCardActionAvailable(igar)); //test1

        //test2: the second may, for 1 Force
        scn.PassDestinyDrawResponses();
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(igar, "Cancel battle destiny");
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetDSForcePileCount()); //test2
        assertEquals(3, scn.GetLSTotalDestiny()); //test2
    }

    @Test
    public void CommanderIgarMayLeaveOpponentsSecondBattleDestinyUncanceled() {
        var scn = GetScenario();
        var igar = scn.GetDSCard("igar");
        var walker = scn.GetDSCard("walker");
        startWalkerBattleAgainstTwoDestinies(scn, walker, 2);
        int force = scn.GetDSForcePileCount();
        scn.PassAllResponses();
        assertEquals(force, scn.GetDSForcePileCount());
        assertEquals(5, scn.GetLSTotalDestiny());
    }

    @Test
    public void CommanderIgarCannotCancelBattleDestinyWithoutForce() {
        var scn = GetScenario();
        var igar = scn.GetDSCard("igar");
        var walker = scn.GetDSCard("walker");
        startWalkerBattleAgainstTwoDestinies(scn, walker, 0);
        passToSecondDestiny(scn);
        assertFalse(scn.DSCardActionAvailable(igar));
    }

    @Test
    public void CommanderIgarCannotCancelBattleDestinyWhilePilotingANonCombatVehicle() {
        var scn = GetScenario();
        var igar = scn.GetDSCard("igar");
        var swoop = scn.GetDSCard("swoop");
        startWalkerBattleAgainstTwoDestinies(scn, swoop, 2);
        passToSecondDestiny(scn);
        assertFalse(scn.DSCardActionAvailable(igar));
    }

    @Test
    public void CommanderIgarCannotCancelBattleDestinyAtARelatedSite() {
        var scn = GetScenario();
        var igar = scn.GetDSCard("igar");
        var walker = scn.GetDSCard("walker");
        var dark = scn.GetDSCard("dark");
        var ancient = scn.GetDSCard("ancient");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var mando = scn.GetLSCard("mando");

        scn.StartGame();
        scn.MoveLocationToTable(dark);
        scn.MoveLocationToTable(ancient);
        scn.MoveCardsToLocation(dark, walker);
        scn.BoardAsPilot(walker, igar);
        scn.MoveCardsToLocation(ancient, stormtrooper, mando);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(ancient);
        scn.PassAllResponses();
        scn.SkipToPowerSegment();
        scn.LSChooseYes();
        passToSecondDestiny(scn);
        assertFalse(scn.DSCardActionAvailable(igar));
    }

    @Test
    public void CommanderIgarCancelsAReactFromARelatedSiteForOneForce() {
        var scn = GetScenario();
        var igar = scn.GetDSCard("igar");
        var walker = scn.GetDSCard("walker");
        var bike = scn.GetLSCard("bike");
        startBattleWithSpeederBikeNextDoor(scn, walker);
        int force = scn.GetDSForcePileCount();
        scn.LSUseCardAction(bike);
        scn.LSChooseCard(scn.GetDSCard("dark"));
        scn.PassResponses("Use 1 Force");
        scn.DSUseCardAction(igar, "Cancel 'react'");
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetDSForcePileCount());
        assertAtLocation(scn.GetDSCard("ancient"), bike);
        assertFalse(scn.IsParticipatingInBattle(bike));
    }

    @Test
    public void CommanderIgarMayLetAReactFromARelatedSiteHappen() {
        var scn = GetScenario();
        var igar = scn.GetDSCard("igar");
        var walker = scn.GetDSCard("walker");
        var bike = scn.GetLSCard("bike");
        startBattleWithSpeederBikeNextDoor(scn, walker);
        scn.LSUseCardAction(bike);
        scn.LSChooseCard(scn.GetDSCard("dark"));
        scn.PassAllResponses();
        assertTrue(scn.IsParticipatingInBattle(bike));
    }

    @Test
    public void CommanderIgarCannotCancelAReactWhilePilotingANonCombatVehicle() {
        var scn = GetScenario();
        var igar = scn.GetDSCard("igar");
        var swoop = scn.GetDSCard("swoop");
        var bike = scn.GetLSCard("bike");
        startBattleWithSpeederBikeNextDoor(scn, swoop);
        scn.LSUseCardAction(bike);
        scn.LSChooseCard(scn.GetDSCard("dark"));
        scn.PassResponses("Use 1 Force");
        scn.DSExpectDecision("as a 'react'");
        assertFalse(scn.DSCardActionAvailable(igar));
    }

    @Test
    public void CommanderIgarCancelsOnlyOneThingPerTurn() {
        var scn = GetScenario();
        var igar = scn.GetDSCard("igar");
        var walker = scn.GetDSCard("walker");
        var bike = scn.GetLSCard("bike");
        startBattleWithSpeederBikeNextDoor(scn, walker);
        scn.LSUseCardAction(bike);
        scn.LSChooseCard(scn.GetDSCard("dark"));
        scn.PassResponses("Use 1 Force");
        scn.DSUseCardAction(igar, "Cancel 'react'");
        scn.PassAllResponses();
        scn.DSActivateForceCheat(3);
        scn.SkipToPowerSegment();
        scn.PassResponses("BATTLE_DESTINY_DRAWS_COMPLETE_FOR_PLAYER");
        scn.LSChooseYes();
        passToSecondDestiny(scn);
        assertTrue(scn.GetDSForcePileCount() > 0);
        assertFalse(scn.DSCardActionAvailable(igar));
    }

    @Test
    public void CommanderIgarCannotCancelAReactToAnotherSite() {
        var scn = GetScenario();
        var igar = scn.GetDSCard("igar");
        var walker = scn.GetDSCard("walker");
        var dark = scn.GetDSCard("dark");
        var ancient = scn.GetDSCard("ancient");
        var clearing = scn.GetDSCard("clearing");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var bike = scn.GetLSCard("bike");
        var luke = scn.GetLSCard("luke");
        var leia = scn.GetLSCard("leia");

        scn.StartGame();
        scn.MoveLocationToTable(clearing);
        scn.MoveLocationToTable(dark);
        scn.MoveLocationToTable(ancient);
        scn.MoveCardsToLocation(clearing, walker);
        scn.BoardAsPilot(walker, igar);
        scn.MoveCardsToLocation(dark, stormtrooper, luke);
        scn.MoveCardsToLocation(ancient, bike);
        scn.BoardAsPilot(bike, leia);
        scn.LSActivateForceCheat(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(dark);
        scn.LSUseCardAction(bike);
        scn.LSChooseCard(dark);
        scn.PassResponses("Use 1 Force");
        scn.DSExpectDecision("as a 'react'");
        assertFalse(scn.DSCardActionAvailable(igar));
    }
}
