package com.gempukku.swccgo.cards.set9.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_9_155_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                    put("xwing2", "1_146");
                    put("corvette", "1_140");
                }},
                new HashMap<>() {{
                    put("dominator", "9_155");
                    put("tie1", "1_304");
                    put("tie2", "1_304");
                    put("tie3", "1_304");
                    put("battery", "12_187");
                    put("vsd", "2_155");
                    put("tatooine", "1_289");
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
    public void DominatorStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("dominator").getBlueprint();

        assertEquals("Dominator", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(7, card.getDeployCost(), scn.epsilon);
        assertEquals(6, card.getPower(), scn.epsilon);
        assertEquals(5, card.getArmor(), scn.epsilon);
        assertEquals(4, card.getHyperspeed(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.CAPITAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
            add(Icon.STARSHIP);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SHIP_DOCKING_CAPABILITY);
        }});
        assertEquals(4, card.getPilotCapacity());
        assertEquals(6, card.getPassengerCapacity());
        assertEquals(1, card.getVehicleCapacity());scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{ add(ModelType.VICTORY_CLASS_STAR_DESTROYER); }});
    }

    @Test
    public void DominatorPermanentPilotProvidesAbilityOfTwo() {
        var scn = GetScenario();
        var dominator = scn.GetDSCard("dominator");
        var tatooine = scn.GetDSCard("tatooine");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, dominator);
        assertEquals(2, scn.GetDSAbilityAtLocation(tatooine));
    }

    @Test
    public void DominatorHoldsTwoTIEs() {
        var scn = GetScenario();
        var dominator = scn.GetDSCard("dominator");
        var tie1 = scn.GetDSCard("tie1");
        var tie2 = scn.GetDSCard("tie2");
        var tie3 = scn.GetDSCard("tie3");
        var tatooine = scn.GetDSCard("tatooine");
        //test1: room for a second TIE
        //test2: not for a third
        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, dominator, tie3);
        scn.RemoveCardZone(tie1);
        scn.gameState().attachCardInStarfighterOrTIECapacitySlot(tie1, dominator);
        assertTrue(Filters.hasAvailableStarfighterOrTIECapacity(tie3).accepts(scn.game(), dominator)); //test1
        scn.RemoveCardZone(tie2);
        scn.gameState().attachCardInStarfighterOrTIECapacitySlot(tie2, dominator);
        assertFalse(Filters.hasAvailableStarfighterOrTIECapacity(tie3).accepts(scn.game(), dominator)); //test2
    }

    @Test
    public void DominatorLaserCannonBatteryMayDeployAboard() {
        var scn = GetScenario();
        var dominator = scn.GetDSCard("dominator");
        var battery = scn.GetDSCard("battery");
        var tatooine = scn.GetDSCard("tatooine");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, dominator);
        scn.MoveCardsToDSHand(battery);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(battery);
        scn.DSChooseCard(dominator);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(dominator, battery));
    }

    /** The battery aboard the Star Destroyer is fired once in a battle; may it be fired again? */
    private boolean MayFireAgain(VirtualTableScenario scn, String destroyer) {
        var xwing = scn.GetLSCard("xwing");
        var xwing2 = scn.GetLSCard("xwing2");
        var battery = scn.GetDSCard("battery");
        var tatooine = scn.GetDSCard("tatooine");
        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, scn.GetDSCard(destroyer), xwing, xwing2);
        scn.AttachCardsTo(scn.GetDSCard(destroyer), battery);
        scn.DSStartBattleAndSkipToWeaponsSegment(tatooine);
        Fire(scn, xwing);
        return scn.DSCardActionAvailable(battery);
    }

    private void Fire(VirtualTableScenario scn, PhysicalCardImpl target) {
        var battery = scn.GetDSCard("battery");
        scn.PrepareDSDestiny(1);
        scn.DSUseCardAction(battery);
        scn.DSChooseCard(target);
        scn.DSExpectDecision("Choose number for X");
        scn.DSDecided(0);
        scn.PassAllResponses();
        scn.LSPass();
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
    }

    @Test
    public void DominatorLaserCannonBatteryAboardMayFireTwicePerBattle() {
        var scn = GetScenario();
        var xwing2 = scn.GetLSCard("xwing2");
        var battery = scn.GetDSCard("battery");
        //test1: a second time, not a third
        //test2: aboard another Star Destroyer only once
        assertTrue(MayFireAgain(scn, "dominator"));
        Fire(scn, xwing2);
        assertFalse(scn.DSCardActionAvailable(battery)); //test1
        assertFalse(MayFireAgain(GetScenario(), "vsd")); //test2
    }
}
