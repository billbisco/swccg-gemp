package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_2_142_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("falcon", "1_143");
                    put("han", "1_11");
                    put("luke", "1_19");
                    put("quad", "1_159");
                    put("rebel", "1_28");
                    put("leia", "1_17");
                }},
                new HashMap<>() {{
                    put("devastator", "1_301");
                    put("beam", "2_115");
                    put("kessel", "1_288");
                    put("vader", "1_168");
                    put("tarkin", "1_179");
                    put("prisoner", "2_142");
                }},
                30, 30,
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
    public void WeHaveAPrisonerStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var bp = scn.GetDSCard("prisoner").getBlueprint();

        assertEquals("We Have A Prisoner", bp.getTitle());
        assertEquals(Side.DARK, bp.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, bp.getUniqueness());
        assertEquals(3, bp.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(bp, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        assertEquals(CardSubtype.LOST, bp.getCardSubtype());
        scn.BlueprintIconCheck(bp, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.A_NEW_HOPE);
        }});
        scn.BlueprintKeywordCheck(bp, new ArrayList<>());
    }

    private void Capture(VirtualTableScenario scn) {
        var falcon = scn.GetLSCard("falcon");
        var han = scn.GetLSCard("han");
        var luke = scn.GetLSCard("luke");
        var quad = scn.GetLSCard("quad");
        var devastator = scn.GetDSCard("devastator");
        var beam = scn.GetDSCard("beam");
        var kessel = scn.GetDSCard("kessel");
        var tarkin = scn.GetDSCard("tarkin");
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, devastator, falcon);
        scn.BoardAsPilot(falcon, han);
        scn.BoardAsPassenger(falcon, luke);
        scn.BoardAsPilot(devastator, tarkin);
        scn.BoardAsPassenger(devastator, scn.GetDSCard("vader"));
        scn.AttachCardsTo(falcon, quad);
        scn.AttachCardsTo(devastator, beam);
        scn.gameState().captureStarship(scn.game(), falcon, devastator);
    }

    @Test
    public void WeHaveAPrisonerIsNotPlayableOnCapturedStarshipWithoutEnoughForce() {
        var scn = GetScenario();
        var prisoner = scn.GetDSCard("prisoner");

        scn.StartGame();
        //test1: 3 Force is not enough for two characters; test2: 4 Force is
        Capture(scn);
        scn.MoveCardsToDSHand(prisoner);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DrainDSForcePileTo(3);
        assertFalse(scn.DSCardPlayAvailable(prisoner)); //test1
    }

    private void ForfeitLeia(VirtualTableScenario scn, PhysicalCardImpl card) {
        var leia = scn.GetLSCard("leia");
        var vader = scn.GetDSCard("vader");
        var prisoner = scn.GetDSCard("prisoner");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), leia, vader);
        scn.MoveCardsToDSHand(prisoner);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        scn.SkipToDamageSegment(false);
        scn.LSChooseCard(leia);
    }

    @Test
    public void WeHaveAPrisonerCapturesOpponentsCharacterAboutToBeForfeitedForOneForce() {
        var scn = GetScenario();
        var leia = scn.GetLSCard("leia");
        var prisoner = scn.GetDSCard("prisoner");

        scn.StartGame();
        //test1: uses 1 Force; test2: captured instead of lost; test3: Lost Interrupt
        ForfeitLeia(scn, prisoner);
        int force = scn.GetDSForcePileCount();
        scn.DSPlayCard(prisoner);
        scn.DSChooseCard(leia);
        scn.PassAllResponses();
        assertTrue(scn.DSChoiceAvailable("Seize"));
        scn.DSChoose("Seize");
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetDSForcePileCount()); //test1
        assertTrue(leia.isCaptive()); //test2
        assertInZone(Zone.LOST_PILE, prisoner); //test3
    }

    @Test
    public void WeHaveAPrisonerCapturesAllCharactersOnCapturedStarshipForTwoForceEach() {
        var scn = GetScenario();
        var falcon = scn.GetLSCard("falcon");
        var han = scn.GetLSCard("han");
        var luke = scn.GetLSCard("luke");
        var quad = scn.GetLSCard("quad");
        var prisoner = scn.GetDSCard("prisoner");

        scn.StartGame();
        //test1: uses 4 Force for two characters; test2: both are captured; test3: the starship's weapon is not affected
        Capture(scn);
        scn.MoveCardsToDSHand(prisoner);
        scn.DSActivateForceCheat(6);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSPlayCard(prisoner);
        scn.DSChooseCard(falcon);
        scn.PassAllResponses();
        assertEquals(force - 4, scn.GetDSForcePileCount()); //test1
        assertTrue(scn.DSHasCardChoiceNotAvailable(quad)); //test3
        scn.DSChooseCard(han);
        scn.PassAllResponses();
        scn.DSChoose("Seize");
        scn.DSChooseCard(scn.GetDSCard("tarkin"));
        scn.PassAllResponses();
        scn.DSChoose("Seize");
        scn.PassAllResponses();
        assertTrue(han.isCaptive()); //test2
        assertTrue(luke.isCaptive());
        assertTrue(scn.IsAttachedTo(falcon, quad));
    }
}
