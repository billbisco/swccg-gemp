package com.gempukku.swccgo.cards.set3.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Blizzard 1 */
public class Card_3_154o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("generators", "3_61"); // Main Power Generators
                }},
                new HashMap<>() {{
                    put("card", "3_154o");
                    put("perimeter", "3_144"); // Defensive Perimeter
                    put("cannon", "3_158"); // AT AT Cannon
                    put("ttmg", "3_115"); // Target The Main Generator
                    put("pilot", "1_180"); // Imperial Pilot
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                "anything_goes");
    }

    @Test
    public void Blizzard1PrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Blizzard 1", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(7, card.getPower(), scn.epsilon);
        assertEquals(7, card.getArmor(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(6, card.getDeployCost(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.COMBAT, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.VEHICLE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.HOTH);
            add(Icon.SCOMP_LINK);
            add(Icon.VEHICLE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ENCLOSED);
        }});
        assertEquals(2, card.getPilotCapacity());
        assertEquals(8, card.getPassengerCapacity());
    }

    @Test
    public void Blizzard1PrintedIsImmuneToAttritionLessThanFour() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        scn.BoardAsPilot(scn.GetDSCard("card"), scn.GetDSCard("pilot"));
        assertEquals(4, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetDSCard("card")), scn.epsilon);
    }


    private VirtualTableScenario GetTargeted(int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("generators"));
        scn.MoveLocationToTable(scn.GetDSCard("perimeter"));
        scn.MoveCardsToLocation(scn.GetDSCard("perimeter"), scn.GetDSCard("card"));
        scn.BoardAsPilot(scn.GetDSCard("card"), scn.GetDSCard("pilot"));
        scn.AttachCardsTo(scn.GetDSCard("card"), scn.GetDSCard("cannon"));
        scn.MoveCardsToDSHand(scn.GetDSCard("ttmg"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(6);
        scn.PrepareDSDestiny(destiny);
        scn.DSPlayCard(scn.GetDSCard("ttmg"));
        scn.DSChooseCard(scn.GetDSCard("cannon"));
        scn.DSChooseCard(scn.GetDSCard("pilot"));
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void Blizzard1PrintedAddsOneToTotalWhenTargetingTheMainGenerator() {
        var scn = GetTargeted(4); //4 + 1 from Defensive Perimeter + ability of 2 + 1 for the third marker + 1 is more than 8
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertTrue(scn.GetLSCard("generators").isBlownAway());
        scn = GetTargeted(3);
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.GetLSCard("generators").isBlownAway());
    }
}
