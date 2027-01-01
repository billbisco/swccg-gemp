package com.gempukku.swccgo.cards.set3.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

public class Card_3_084o_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("lennox", "3_84o");
                    put("tyrant", "3_153");
                    put("devastator", "1_301");
                    put("scout", "3_156");
                    put("beam", "2_115");
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void CaptainLennoxStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("lennox").getBlueprint();

        assertEquals("Captain Lennox", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.HOTH, card.getExpansionSet());
        assertEquals(Rarity.U1, card.getRarity());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.HOTH);
            add(Icon.IMPERIAL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.CAPTAIN);
            add(Keyword.LEADER);
        }});
    }

    @Test
    public void CaptainLennoxAddsThreeToPowerOfTyrant() {
        var scn = GetScenario();
        var lennox = scn.GetDSCard("lennox");
        var tyrant = scn.GetDSCard("tyrant");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, tyrant);
        scn.BoardAsPilot(tyrant, lennox);
        assertEquals(11, scn.GetPower(tyrant));
    }

    @Test
    public void CaptainLennoxAddsTwoToPowerOfAnotherStarship() {
        var scn = GetScenario();
        var lennox = scn.GetDSCard("lennox");
        var devastator = scn.GetDSCard("devastator");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, devastator);
        scn.BoardAsPilot(devastator, lennox);
        assertEquals(11, scn.GetPower(devastator));
    }

    @Test
    public void CaptainLennoxDoesNotAddToPowerOfAVehicle() {
        var scn = GetScenario();
        var lennox = scn.GetDSCard("lennox");
        var scout = scn.GetDSCard("scout");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, scout);
        scn.BoardAsPilot(scout, lennox);
        assertEquals(3, scn.GetPower(scout));
    }

    @Test
    public void CaptainLennoxMayUseItsTractorBeamOnceDuringYourControlPhase() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        var lennox = scn.GetDSCard("lennox");
        var devastator = scn.GetDSCard("devastator");
        var beam = scn.GetDSCard("beam");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, devastator, xwing);
        scn.BoardAsPilot(devastator, lennox);
        scn.AttachCardsTo(devastator, beam);
        scn.DSActivateForceCheat(6);
        scn.SkipToPhase(Phase.CONTROL);
        int force = scn.GetDSForcePileCount();
        scn.PrepareDSDestiny(5);
        scn.DSUseCardAction(lennox, "Use tractor beam");
        scn.DSChooseCard(beam);
        scn.PassAllResponses();
        assertEquals(force - 2, scn.GetDSForcePileCount());
        assertEquals(scn.DS, xwing.getOwner());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(lennox));
    }
}
