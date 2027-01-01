package com.gempukku.swccgo.cards.set3.dark;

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

/** Captain Lennox */
public class Card_3_084_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146"); // X-wing
                }},
                new HashMap<>() {{
                    put("card", "3_84"); // Captain Lennox
                    put("tyrant", "3_153"); // Tyrant
                    put("devastator", "1_301"); // Devastator
                    put("beam", "2_115"); // Tractor Beam
                    put("system", "1_282"); // Dantooine
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void CaptainLennoxStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Captain Lennox", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.HOTH);
            add(Icon.IMPERIAL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.CAPTAIN);
            add(Keyword.LEADER);
        }});
    }

    @Test
    public void CaptainLennoxAddsTwoToPowerOfWhatHePilots() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("system"));
        scn.MoveCardsToLocation(scn.GetDSCard("system"), scn.GetDSCard("devastator"));
        scn.BoardAsPilot(scn.GetDSCard("devastator"), scn.GetDSCard("card"));
        assertEquals(9 + 2, scn.GetPower(scn.GetDSCard("devastator")));
    }

    @Test
    public void CaptainLennoxAddsThreeToPowerOfTyrant() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("system"));
        scn.MoveCardsToLocation(scn.GetDSCard("system"), scn.GetDSCard("tyrant"));
        scn.BoardAsPilot(scn.GetDSCard("tyrant"), scn.GetDSCard("card"));
        assertEquals(8 + 3, scn.GetPower(scn.GetDSCard("tyrant")));
        assertTrue(scn.IsMatchingPilot(scn.GetDSCard("tyrant"), scn.GetDSCard("card")));
    }

    /** Devastator carries a Tractor Beam and has an X-wing at its system. */
    private void SetupTractorBeam(VirtualTableScenario scn) {
        scn.MoveLocationToTable(scn.GetDSCard("system"));
        scn.MoveCardsToLocation(scn.GetDSCard("system"), scn.GetDSCard("devastator"), scn.GetLSCard("xwing"));
        scn.AttachCardsTo(scn.GetDSCard("devastator"), scn.GetDSCard("beam"));
        scn.EnsureDSForcePile(6);
    }

    @Test
    public void CaptainLennoxUsesTractorBeamOnceDuringOwnersControlPhaseWhileAboardStarDestroyer() {
        var scn = GetScenario();
        scn.StartGame();
        SetupTractorBeam(scn);
        scn.BoardAsPassenger(scn.GetDSCard("devastator"), scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.PrepareDSDestiny(6);
        scn.DSUseCardAction(scn.GetDSCard("card"), "Use tractor beam");
        scn.DSChooseCard(scn.GetDSCard("beam"));
        scn.PassAllResponses();
        assertEquals(VirtualTableScenario.DS, scn.GetLSCard("xwing").getOwner());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }

    @Test
    public void CaptainLennoxMayNotUseTractorBeamWhileNotAboardStarDestroyer() {
        var scn = GetScenario();
        scn.StartGame();
        SetupTractorBeam(scn);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }
}
