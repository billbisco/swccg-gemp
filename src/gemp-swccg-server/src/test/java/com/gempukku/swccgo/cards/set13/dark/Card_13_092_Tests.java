package com.gempukku.swccgo.cards.set13.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.framework.Assertions.assertNotAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

/** Thok & Thug */
public class Card_13_092_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("blaster", "1_152"); // Blaster
                }},
                new HashMap<>() {{
                    put("card", "13_92"); // Thok & Thug
                    put("jabba", "6_109"); // Jabba The Hutt
                    put("chamber", "6_162"); // Jabba's Palace: Audience Chamber
                    put("motti", "1_164"); // Admiral Motti
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ThokThugStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Thok & Thug", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(7, card.getDeployCost(), scn.epsilon);
        assertEquals(8, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getArmor(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.REFLECTIONS_III);
            add(Icon.MAINTENANCE);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GUARD);
        }});
        assertEquals(Species.GAMORREAN, card.getSpecies());
    }

    @Test
    public void ThokThugDeploysForTwoLessToJabbasPalaceSite() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("chamber"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.DSActivateForceCheat(6);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(scn.GetDSCard("card"), scn.GetDSCard("chamber"));
        assertAtLocation(scn.GetDSCard("chamber"), scn.GetDSCard("card"));
        assertEquals(force - (7 - 2), scn.GetDSForcePileCount());
    }

    /** A battle at Marketplace between Luke and Thok & Thug; stops where Dark Side is offered the action, if it is. */
    private VirtualTableScenario GetBattle(boolean lsInitiates) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"), scn.GetLSCard("luke"));
        scn.DSActivateForceCheat(4);
        if (lsInitiates) {
            scn.SkipToPhase(Phase.DRAW);
            scn.PassDrawActions();
            scn.PassAllResponsesUntil("Choose maintenance option");
            scn.DSChoose("Use 2 Force");
            scn.PassAllResponses();
            scn.SkipToPhase(Phase.BATTLE);
            assertEquals(scn.LS, scn.GetCurrentPlayer());
        }
        else scn.SkipToPhase(Phase.BATTLE);
        if (lsInitiates) scn.LSUseCardAction(scn.GetDSStartingLocation(), "Initiate battle");
        else scn.DSUseCardAction(scn.GetDSStartingLocation(), "Initiate battle");
        scn.PassForceUseResponses();
        for (int i = 0; i < 20 && scn.GetCurrentDecision().getText().contains("esponses") && !IsOffered(scn); i++) scn.PlayerPass(scn.GetDecidingPlayer());
        return scn;
    }

    private boolean IsOffered(VirtualTableScenario scn) {
        return scn.DSDecisionAvailable("esponses") && scn.DSCardActionAvailable(scn.GetDSCard("card"), "Add to total power");
    }
    @Test
    public void ThokThugMayNotAddPowerWhenYouInitiateBattle() {
        assertFalse(IsOffered(GetBattle(false)));
    }

    /** The end of Dark Side's turn: the maintenance cost is due. */
    private VirtualTableScenario GetMaintenance() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.DRAW);
        scn.PassDrawActions();
        scn.PassAllResponsesUntil("Choose maintenance option");
        return scn;
    }
    @Test
    public void ThokThugMayBeMaintainedForTwoForce() {
        var scn = GetMaintenance();
        int force = scn.GetDSForcePileCount();
        scn.DSChoose("to maintain");
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        assertEquals(force - 2, scn.GetDSForcePileCount());
    }
    @Test
    public void ThokThugMayBeRecycledForLossOfOneForce() {
        var scn = GetMaintenance();
        int lost = scn.GetDSLostPileCount();
        scn.DSChoose("to recycle");
        scn.PassAllResponses();
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(lost + 1, scn.GetDSLostPileCount());
        assertNotAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        assertNotEquals(Zone.OUT_OF_PLAY, scn.GetDSCard("card").getZone());
    }
    @Test
    public void ThokThugMayBeSacrificed() {
        var scn = GetMaintenance();
        scn.DSChoose("Sacrifice");
        scn.PassAllResponses();
        assertInZone(Zone.OUT_OF_PLAY, scn.GetDSCard("card"));
    }

    @Test
    public void ThokThugMayUseUpToTwoForceToAddTwiceThatToTotalPowerWhenOpponentInitiatesBattle() {
        for (int x : new int[] {1, 2}) {
            var scn = GetBattle(true);
            int force = scn.GetDSForcePileCount();
            scn.DSUseCardAction(scn.GetDSCard("card"), "Add to total power");
            assertEquals(2, scn.DSGetChoiceMax());
            scn.DSDecided(x);
            scn.PassAllResponses();
            assertEquals(force - x, scn.GetDSForcePileCount());
            assertEquals(8 + 2 * x, scn.GetDSTotalPower());
        }
    }

    @Test
    public void ThokThugPreventsWeaponsFromTargetingYourAlienLeadersPresent() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"), scn.GetDSCard("jabba"), scn.GetDSCard("motti"), scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("blaster"));
        scn.LSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        scn.PassBattleStartResponses();
        scn.DSPass();
        scn.LSUseCardAction(scn.GetLSCard("blaster"), "Fire");
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetDSCard("card"), scn.GetDSCard("motti")));
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetDSCard("jabba")));
    }
}
