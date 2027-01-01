package com.gempukku.swccgo.cards.set202.light;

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

/** Corran Horn In Rogue 9 */
public class Card_202_008_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "202_8"); // Corran Horn In Rogue 9
                    put("kessel", "1_126"); // Kessel
                    put("xwing", "1_146"); // X-wing
                    put("corvette", "1_140"); // Corellian Corvette
                }},
                new HashMap<>() {{
                    put("tie", "1_303"); // TIE Advanced x1
                    put("cannon", "9_181"); // SFS L-s7.2 TIE Cannon
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void CorranHornInRogue9StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Corran Horn In Rogue 9", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(5, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getPower(), scn.epsilon);
        assertEquals(5, card.getManeuver(), scn.epsilon);
        assertEquals(5, card.getHyperspeed(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.NAV_COMPUTER);
            add(Icon.PILOT);
            add(Icon.SCOMP_LINK);
            add(Icon.VIRTUAL_SET_2);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ROGUE_SQUADRON);
        }});
    }

    @Test
    public void CorranHornInRogue9PermanentPilotProvidesAbilityOfFourAndIsImmuneToAttritionLessThanFour() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("kessel"));
        scn.MoveCardsToLocation(scn.GetLSCard("kessel"), scn.GetLSCard("card"));
        assertEquals(4, scn.GetLSAbilityAtLocation(scn.GetLSCard("kessel")));
        assertEquals(4, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSCard("card")), scn.epsilon);
    }

    /** A TIE fires at the corvette (armor 4) with destiny 6. */
    private boolean IsCorvetteHit(boolean rogue9) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("kessel"));
        scn.MoveCardsToLocation(scn.GetLSCard("kessel"), scn.GetLSCard("corvette"), scn.GetDSCard("tie"));
        if (rogue9)
            scn.MoveCardsToLocation(scn.GetLSCard("kessel"), scn.GetLSCard("card"));
        scn.AttachCardsTo(scn.GetDSCard("tie"), scn.GetDSCard("cannon"));
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetLSCard("kessel"));
        scn.PassAllResponses();
        scn.PrepareDSDestiny(6);
        scn.DSUseCardAction(scn.GetDSCard("cannon"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("corvette"));
        scn.PassAllResponses();
        return scn.GetLSCard("corvette").isHit();
    }

    @Test
    public void CorranHornInRogue9SubtractsTwoFromWeaponDestinyDrawsHere() {
        assertTrue(IsCorvetteHit(false));
        assertFalse(IsCorvetteHit(true));
    }

    /** Attrition against Dark Side when Light Side draws 3 for battle destiny. */
    private int GetAttrition(String other) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("kessel"));
        scn.MoveCardsToLocation(scn.GetLSCard("kessel"), scn.GetLSCard("card"), scn.GetLSCard(other), scn.GetDSCard("tie"));
        scn.EnsureLSForcePile(2);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(scn.GetLSCard("kessel"));
        scn.PassAllResponses();
        scn.PrepareLSDestiny(3);
        scn.SkipToDamageSegment(true);
        return scn.GetUnpaidDSAttrition();
    }

    @Test
    public void CorranHornInRogue9AddsOneToAttritionAgainstOpponentWhileWithSnubFighter() {
        assertEquals(3 + 1, GetAttrition("xwing"));
        assertEquals(3, GetAttrition("corvette"));
    }
}
