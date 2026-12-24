package com.gempukku.swccgo.cards.set14.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.function.BooleanSupplier;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_14_103_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("leia", "1_17");
                }},
                new HashMap<>() {{
                    put("halt", "14_103");
                    put("droid", "12_118");
                    put("trooper", "1_194");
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
    public void HaltStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("halt").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.THEED_PALACE, card.getExpansionSet());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.THEED_PALACE);
            add(Icon.EPISODE_I);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** Passes responses until the condition holds. */
    private void PassResponsesUntil(VirtualTableScenario scn, BooleanSupplier condition) {
        for (int i = 0; i < 40 && !condition.getAsBoolean(); i++) {
            assertTrue(scn.GetCurrentDecision().getText().contains("esponses"));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertTrue(condition.getAsBoolean());
    }

    @Test
    public void HaltResetsLandspeedOfCharacterAtSameSiteAsYourBattleDroidForRemainderOfTurn() {
        var scn = GetScenario();
        //test1: any character there may be chosen, one at another site may not
        //test2: landspeed 0 this turn, 1 again next turn
        var luke = scn.GetLSCard("luke");
        var leia = scn.GetLSCard("leia");
        var halt = scn.GetDSCard("halt");
        var droid = scn.GetDSCard("droid");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), droid, luke, trooper);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), leia);
        scn.MoveCardsToDSHand(halt);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSPlayCard(halt);
        assertTrue(scn.DSHasCardChoicesAvailable(luke, trooper)); //test1
        assertFalse(scn.DSHasCardChoiceAvailable(leia));
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        assertEquals(0, scn.GetLandspeed(luke)); //test2
        assertInZone(Zone.USED_PILE, halt);
        scn.SkipToLSTurn();
        assertEquals(1, scn.GetLandspeed(luke));
    }

    @Test
    public void HaltResetsLandspeedInAnyDeployPhaseButInNoOtherPhase() {
        var scn = GetScenario();
        //test1: the opponent's control phase
        //test2: the opponent's deploy phase
        var luke = scn.GetLSCard("luke");
        var halt = scn.GetDSCard("halt");
        var droid = scn.GetDSCard("droid");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), droid, luke);
        scn.MoveCardsToDSHand(halt);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPass();
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardPlayAvailable(halt)); //test1
        scn.DSPass();
        scn.LSPass();
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertTrue(scn.DSCardPlayAvailable(halt)); //test2
    }

    @Test
    public void HaltCannotResetLandspeedWithoutYourBattleDroid() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var halt = scn.GetDSCard("halt");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), trooper, luke);
        scn.MoveCardsToDSHand(halt);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertFalse(scn.DSCardPlayAvailable(halt));
    }

    /** Light Side deploys Luke next to the battle droid. */
    private void LSDeploysLukeAndDSPlaysHalt(VirtualTableScenario scn) {
        var luke = scn.GetLSCard("luke");
        var halt = scn.GetDSCard("halt");
        var droid = scn.GetDSCard("droid");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), droid);
        scn.MoveCardsToLSHand(luke);
        scn.MoveCardsToDSHand(halt);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(5);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(luke);
        scn.LSChooseCard(scn.GetDSStartingLocation());
        PassResponsesUntil(scn, () -> scn.DSAnyDecisionsAvailable() && scn.DSCardPlayAvailable(halt, "Make opponent use Force"));
        scn.DSPlayCard(halt, "Make opponent use Force");
    }

    @Test
    public void HaltOpponentMayUseOneForceToKeepCharacterJustDeployed() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        LSDeploysLukeAndDSPlaysHalt(scn);
        scn.PassAllResponses();
        int force = scn.GetLSForcePileCount();
        scn.LSChoose("Use 1 Force");
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetLSForcePileCount());
        assertAtLocation(scn.GetDSStartingLocation(), luke);
    }

    @Test
    public void HaltOpponentMayPlaceCharacterJustDeployedInHandInstead() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        LSDeploysLukeAndDSPlaysHalt(scn);
        scn.PassAllResponses();
        int force = scn.GetLSForcePileCount();
        scn.LSChoose("in hand");
        scn.PassAllResponses();
        assertEquals(force, scn.GetLSForcePileCount());
        assertInHand(luke);
    }

    @Test
    public void HaltCharacterReturnsToHandWhenOpponentHasNoForceToUse() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        LSDeploysLukeAndDSPlaysHalt(scn);
        scn.DrainLSForcePileTo(0);
        scn.PassAllResponses();
        assertInHand(luke);
    }

    @Test
    public void HaltCannotAnswerDeployToAnotherSite() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var halt = scn.GetDSCard("halt");
        var droid = scn.GetDSCard("droid");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), droid);
        scn.MoveCardsToLSHand(luke);
        scn.MoveCardsToDSHand(halt);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(luke);
        scn.LSChooseCard(scn.GetLSStartingLocation());
        PassResponsesUntil(scn, () -> luke.getZone() == Zone.AT_LOCATION && scn.DSAnyDecisionsAvailable());
        assertFalse(scn.DSCardPlayAvailable(halt, "Make opponent use Force"));
    }
}
