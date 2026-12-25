package com.gempukku.swccgo.cards.set5.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.function.BooleanSupplier;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Captain Han Solo */
public class Card_5_001_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "5_1"); // Captain Han Solo
                    put("falcon", "1_143"); // Millennium Falcon
                    put("xwing", "1_146"); // X-wing
                    put("hoth", "3_55"); // Hoth
                    put("perimeter", "3_56"); // Hoth: Defensive Perimeter (3rd Marker)
                    put("other", "2_71"); // Red 5
                }},
                new HashMap<>() {{
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void CaptainHanSoloStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Captain Han Solo", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.CLOUD_CITY);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.CAPTAIN);
            add(Keyword.SMUGGLER);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.HAN);
        }});
    }

    @Test
    public void CaptainHanSoloDeploysOnlyOnFalconHothOrCloudCity() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("hoth"));
        scn.MoveLocationToTable(scn.GetLSCard("perimeter"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("falcon"), scn.GetLSCard("other"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.LSActivateForceCheat(4);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("card"));
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetLSCard("falcon"), scn.GetLSCard("perimeter"), scn.GetLSStartingLocation()));
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetLSCard("other")));
        scn.LSChooseCard(scn.GetLSCard("perimeter"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("perimeter"), scn.GetLSCard("card"));
    }
    @Test
    public void CaptainHanSoloAddsPowerManeuverAndBattleDestinyWhenPilotingFalcon() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("falcon"), scn.GetDSCard("destroyer"));
        scn.BoardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard("card"));
        scn.BoardAsPilot(scn.GetDSCard("destroyer"), scn.GetDSCard("vader"));
        assertEquals(3 + 3, scn.GetPower(scn.GetLSCard("falcon")));
        assertEquals(4 + 2, scn.GetManeuver(scn.GetLSCard("falcon")));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        assertEquals(1, scn.game().getModifiersQuerying().getNumBattleDestinyDraws(scn.gameState(), scn.LS, false, false));
    }
    @Test
    public void CaptainHanSoloAddsOnlyPowerWhenPilotingAnotherStarship() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("other"), scn.GetDSCard("destroyer"));
        scn.BoardAsPilot(scn.GetLSCard("other"), scn.GetLSCard("card"));
        scn.BoardAsPilot(scn.GetDSCard("destroyer"), scn.GetDSCard("vader"));
        assertEquals(3 + 3, scn.GetPower(scn.GetLSCard("other")));
        assertEquals(4, scn.GetManeuver(scn.GetLSCard("other")));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        assertEquals(0, scn.game().getModifiersQuerying().getNumBattleDestinyDraws(scn.gameState(), scn.LS, false, false));
    }

    /** Passes responses until the condition holds. */
    private void PassResponsesUntil(VirtualTableScenario scn, BooleanSupplier condition) {
        for (int i = 0; i < 40 && !condition.getAsBoolean(); i++) {
            assertTrue(scn.GetCurrentDecision().getText().contains("esponses"));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertTrue(condition.getAsBoolean());
    }

    /** Vader is about to draw battle destiny against Captain Han, first a 5 and then a 2 if it is redrawn. */
    private VirtualTableScenario GetBattleDestiny(int force) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("card"), scn.GetDSCard("vader"));
        scn.LSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DrainLSForcePileTo(force);
        scn.DSInitiateBattle(scn.GetLSStartingLocation());
        scn.PassAllResponses();
        scn.PrepareDSDestiny(2);
        scn.PrepareDSDestiny(5);
        scn.PassWeaponsSegmentActions();
        scn.PassResponses("BEFORE_BATTLE_DESTINY_DRAWS");
        scn.DSChooseYes();
        PassResponsesUntil(scn, () -> scn.LSDecisionAvailable("esponses") && scn.LSCardActionAvailable(scn.GetLSCard("card")) || !scn.GetCurrentDecision().getText().contains("esponses"));
        return scn;
    }
    @Test
    public void CaptainHanSoloMayUseTwoForceToCancelOpponentsDestinyAndCauseRedrawOncePerBattle() {
        var scn = GetBattleDestiny(4);
        scn.LSUseCardAction(scn.GetLSCard("card"), "Cancel destiny");
        PassResponsesUntil(scn, () -> scn.LSDecisionAvailable("esponses") && scn.LSCardActionAvailable(scn.GetLSCard("card")) || !scn.GetCurrentDecision().getText().contains("esponses"));
        assertFalse(scn.LSDecisionAvailable("esponses") && scn.LSCardActionAvailable(scn.GetLSCard("card")));
        assertEquals(4 - 2, scn.GetLSForcePileCount());
        assertEquals(2 + 1, scn.GetDSTotalDestiny());
    }
    @Test
    public void CaptainHanSoloMayDeclineToCancelDestiny() {
        var scn = GetBattleDestiny(4);
        assertTrue(scn.LSCardActionAvailable(scn.GetLSCard("card"), "Cancel destiny"));
        scn.PassAllResponses();
        assertEquals(5 + 1, scn.GetDSTotalDestiny());
    }
    @Test
    public void CaptainHanSoloMayNotCancelDestinyWithOnlyOneForce() {
        var scn = GetBattleDestiny(1);
        assertFalse(scn.LSDecisionAvailable("esponses") && scn.LSCardActionAvailable(scn.GetLSCard("card")));
        assertEquals(5 + 1, scn.GetDSTotalDestiny());
    }
}
