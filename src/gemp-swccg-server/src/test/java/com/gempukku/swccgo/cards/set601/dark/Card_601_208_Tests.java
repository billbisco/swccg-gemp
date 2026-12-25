package com.gempukku.swccgo.cards.set601.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_601_208_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                    put("maneuvers", "1_70");
                }},
                new HashMap<>() {{
                    put("conquest", "601_208");
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                "anything_goes"
        );
    }

    @Test
    public void ConquestStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("conquest").getBlueprint();

        assertEquals("Conquest", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(8, card.getDeployCost(), scn.epsilon);
        assertEquals(8, card.getPower(), scn.epsilon);
        assertEquals(5, card.getArmor(), scn.epsilon);
        assertEquals(3, card.getHyperspeed(), scn.epsilon);
        assertEquals(8, card.getForfeit(), scn.epsilon);
        assertTrue(card.hasVirtualSuffix());
        assertEquals(CardSubtype.CAPITAL, card.getCardSubtype());
        assertEquals(6, card.getPilotCapacity());
        assertEquals(8, card.getPassengerCapacity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
            add(Icon.A_NEW_HOPE);
            add(Icon.LEGACY_BLOCK_1);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SHIP_DOCKING_CAPABILITY);
        }});
    }

    /** Light Side plays A Few Maneuvers during a battle at the system. */
    private VirtualTableScenario PlayManeuvers() {
        var scn = GetScenario();
        var conquest = scn.GetDSCard("conquest");
        var xwing = scn.GetLSCard("xwing");
        var maneuvers = scn.GetLSCard("maneuvers");
        var system = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(system, conquest, xwing);
        scn.MoveCardsToLSHand(maneuvers);
        scn.LSStartBattleAndSkipToWeaponsSegment(system);
        scn.LSPlayCard(maneuvers);
        scn.LSChooseCard(xwing);
        return scn;
    }

    @Test
    public void ConquestLosesOneForceToCancelInterruptDuringBattle() {
        var scn = PlayManeuvers();
        var conquest = scn.GetDSCard("conquest");
        var xwing = scn.GetLSCard("xwing");
        var maneuvers = scn.GetLSCard("maneuvers");
        scn.DSUseCardAction(conquest);
        scn.PassAllResponses();
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, maneuvers);
        assertEquals(1, scn.GetDSLostPileCount());
        assertEquals(4, scn.GetManeuver(xwing));
    }

    @Test
    public void ConquestCancelIsOptional() {
        var scn = PlayManeuvers();
        var conquest = scn.GetDSCard("conquest");
        var xwing = scn.GetLSCard("xwing");
        assertTrue(scn.DSCardActionAvailable(conquest));
        scn.PassAllResponses();
        assertEquals(6, scn.GetManeuver(xwing));
        assertEquals(0, scn.GetDSLostPileCount());
    }
}
