package com.gempukku.swccgo.cards.set4.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_4_150_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("nabrun", "1_97");
                    put("claw", "4_11");
                    put("escape", "1_88");
                    put("closer", "4_47");
                    put("scout", "3_16");
                    put("leia", "1_17");
                    put("xwing", "1_146");
                    put("plaza", "5_84");
                    put("field", "4_81");
                    put("roche", "7_124");
                }},
                new HashMap<>() {{
                    put("rebels", "4_150");
                    put("destroyer", "1_302");
                    put("dantooine", "1_282");
                    put("vader", "1_168");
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
    public void ThoseRebelsWontEscapeUsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("rebels").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.DAGOBAH, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void ThoseRebelsWontEscapeUsCancelsNabrunLeidsAsUsedInterrupt() {
        var scn = GetScenario();
        var nabrun = scn.GetLSCard("nabrun");
        var leia = scn.GetLSCard("leia");
        var rebels = scn.GetDSCard("rebels");

        scn.StartGame();
        scn.MoveCardsToLSHand(nabrun);
        scn.MoveCardsToDSHand(rebels);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), leia);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPlayCard(nabrun);
        scn.LSChooseCard(scn.GetLSStartingLocation());
        scn.LSChooseCard(scn.GetDSStartingLocation());
        scn.LSChooseCard(leia);
        scn.PassDestinyDrawResponses();
        scn.LSChooseYes();
        scn.PassForceUseResponses();
        scn.DSPlayUsedInterrupt(rebels);
        scn.PassAllResponses();

        assertInZone(Zone.TOP_OF_USED_PILE, rebels);
        assertInZone(Zone.TOP_OF_LOST_PILE, nabrun);
        assertAtLocation(scn.GetLSStartingLocation(), leia);
    }

    @Test
    public void ThoseRebelsWontEscapeUsCancelsLandingClawOnTableDuringYourMovePhaseAsLostInterrupt() {
        var scn = GetScenario();
        //test1: not during your deploy phase
        //test2: during your move phase, also while the starfighter is attached and 'concealed'
        var claw = scn.GetLSCard("claw");
        var xwing = scn.GetLSCard("xwing");
        var rebels = scn.GetDSCard("rebels");
        var destroyer = scn.GetDSCard("destroyer");
        var dantooine = scn.GetDSCard("dantooine");

        scn.StartGame();
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToLocation(dantooine, xwing, destroyer);
        scn.AttachCardsTo(xwing, claw);
        scn.MoveCardsToDSHand(rebels);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(claw, "Attach");
        scn.LSChooseCard(destroyer);
        scn.PassAllResponses();
        assertTrue(xwing.isConcealed());
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertFalse(scn.DSCardPlayAvailable(rebels)); //test1

        scn.SkipToPhase(Phase.MOVE);
        scn.DSPlayLostInterrupt(rebels);
        scn.DSChooseCard(claw);
        scn.PassAllResponses();

        assertInZone(Zone.LOST_PILE, claw, rebels); //test2
        assertFalse(xwing.isConcealed());
        assertAtLocation(dantooine, xwing);
    }

    @Test
    public void ThoseRebelsWontEscapeUsCannotCancelLandingClawDuringOpponentsMovePhase() {
        var scn = GetScenario();
        var claw = scn.GetLSCard("claw");
        var xwing = scn.GetLSCard("xwing");
        var rebels = scn.GetDSCard("rebels");
        var destroyer = scn.GetDSCard("destroyer");
        var dantooine = scn.GetDSCard("dantooine");

        scn.StartGame();
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToLocation(dantooine, xwing, destroyer);
        scn.AttachCardsTo(xwing, claw);
        scn.MoveCardsToDSHand(rebels);
        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSPass();

        assertTrue(scn.AwaitingDSMovePhaseActions());
        assertFalse(scn.DSCardPlayAvailable(rebels));
    }

    @Test
    public void ThoseRebelsWontEscapeUsCancelsHyperEscapeAsLostInterrupt() {
        var scn = GetScenario();
        var escape = scn.GetLSCard("escape");
        var xwing = scn.GetLSCard("xwing");
        var rebels = scn.GetDSCard("rebels");
        var destroyer = scn.GetDSCard("destroyer");
        var dantooine = scn.GetDSCard("dantooine");

        scn.StartGame();
        scn.MoveLocationToTable(dantooine);
        scn.MoveLocationToTable(scn.GetLSCard("roche"));
        scn.MoveCardsToLocation(dantooine, xwing, destroyer);
        scn.MoveCardsToLSHand(escape);
        scn.MoveCardsToDSHand(rebels);
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSUseCardAction(dantooine, "Initiate battle");
        scn.PassForceUseResponses();
        scn.DSPass();
        scn.LSPlayCard(escape);
        scn.DSPlayLostInterrupt(rebels);
        scn.PassAllResponses();

        assertInZone(Zone.LOST_PILE, rebels, escape);
        assertTrue(scn.IsActiveBattle());
        assertAtLocation(dantooine, xwing);
    }

    @Test
    public void ThoseRebelsWontEscapeUsCancelsCloserAsLostInterrupt() {
        var scn = GetScenario();
        var closer = scn.GetLSCard("closer");
        var xwing = scn.GetLSCard("xwing");
        var field = scn.GetLSCard("field");
        var roche = scn.GetLSCard("roche");
        var rebels = scn.GetDSCard("rebels");

        scn.StartGame();
        scn.MoveLocationToTable(roche);
        scn.MoveLocationToTable(field);
        scn.MoveCardsToLocation(roche, xwing);
        scn.MoveCardsToLSHand(closer);
        scn.MoveCardsToDSHand(rebels);
        scn.SkipToLSTurn(Phase.MOVE);
        scn.EnsureLSForcePile(1);
        scn.LSPlayCard(closer);
        scn.LSChooseCard(xwing);
        scn.LSChooseCard(field);
        scn.PassForceUseResponses();
        scn.DSPlayLostInterrupt(rebels);
        scn.PassAllResponses();

        assertInZone(Zone.LOST_PILE, rebels, closer);
        assertAtLocation(roche, xwing);
    }

    @Test
    public void ThoseRebelsWontEscapeUsCancelsOneReact() {
        var scn = GetScenario();
        var scout = scn.GetLSCard("scout");
        var leia = scn.GetLSCard("leia");
        var plaza = scn.GetLSCard("plaza");
        var rebels = scn.GetDSCard("rebels");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var walkway = scn.GetLSStartingLocation();
        scn.MoveLocationToTable(plaza);
        scn.MoveCardsToLocation(plaza, scout);
        scn.MoveCardsToLocation(walkway, leia, vader);
        scn.MoveCardsToDSHand(rebels);
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSUseCardAction(walkway, "Initiate battle");
        scn.PassForceUseResponses();
        scn.DSPass();
        scn.LSUseCardAction(scout);
        scn.LSChooseCard(walkway);
        scn.DSPlayLostInterrupt(rebels);
        scn.PassAllResponses();

        assertInZone(Zone.TOP_OF_LOST_PILE, rebels);
        assertAtLocation(plaza, scout);
        assertFalse(scn.IsParticipatingInBattle(scout));
    }
}
