package com.gempukku.swccgo.cards.set14.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.function.BooleanSupplier;

import static org.junit.Assert.*;

public class Card_14_128_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("speeder", "3_69");
                    put("wedge", "2_23");
                }},
                new HashMap<>() {{
                    put("shells", "14_128");
                    put("aat", "14_121");
                    put("scout", "8_171");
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
    public void EnergyShellLaunchersStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("shells").getBlueprint();

        assertEquals("Energy Shell Launchers", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.THEED_PALACE, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.VEHICLE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.THEED_PALACE);
            add(Icon.WEAPON);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void EnergyShellLaunchersDeploysOnlyOnYourAAT() {
        var scn = GetScenario();
        var shells = scn.GetDSCard("shells");
        var aat = scn.GetDSCard("aat");
        var scout = scn.GetDSCard("scout");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToDSHand(shells);
        scn.MoveCardsToLocation(dsLocation, aat, scout);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(shells);
        assertEquals(1, scn.DSGetCardChoiceCount());
        scn.DSChooseCard(aat);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(aat, shells));
    }

    /** Passes responses until the condition holds. */
    private void PassResponsesUntil(VirtualTableScenario scn, BooleanSupplier condition) {
        for (int i = 0; i < 40 && !condition.getAsBoolean(); i++) {
            assertTrue(scn.GetCurrentDecision().getText().contains("esponses"));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertTrue(condition.getAsBoolean());
    }

    /** The AAT fires at Wedge (destiny 4) for 1 Force. */
    private void FireAtWedge(VirtualTableScenario scn, int destiny) {
        var speeder = scn.GetLSCard("speeder");
        var wedge = scn.GetLSCard("wedge");
        var shells = scn.GetDSCard("shells");
        var aat = scn.GetDSCard("aat");
        var vader = scn.GetDSCard("vader");
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(dsLocation, aat, wedge, speeder);
        scn.BoardAsPilot(aat, vader);
        scn.AttachCardsTo(aat, shells);
        scn.EnsureDSForcePile(5);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(dsLocation);
        scn.PassAllResponses();
        int force = scn.GetDSForcePileCount();
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(shells);
        assertTrue(scn.DSHasCardChoicesAvailable(wedge, speeder));
        scn.DSChooseCard(wedge);
        scn.PassForceUseResponses();
        assertEquals(force - 1, scn.GetDSForcePileCount());
    }

    @Test
    public void EnergyShellLaunchersHitsTargetIfDestinyEqualsItsDestinyNumber() {
        var scn = GetScenario();
        var wedge = scn.GetLSCard("wedge");

        scn.StartGame();
        FireAtWedge(scn, 4);
        scn.PassAllResponses();
        assertTrue(wedge.isHit());
    }

    @Test
    public void EnergyShellLaunchersMissesTargetIfDestinyIsGreater() {
        var scn = GetScenario();
        //5, without subtracting
        var wedge = scn.GetLSCard("wedge");

        scn.StartGame();
        FireAtWedge(scn, 5);
        scn.PassAllResponses();
        assertFalse(wedge.isHit());
    }

    @Test
    public void EnergyShellLaunchersMaySubtractOneFromDestiny() {
        var scn = GetScenario();
        var wedge = scn.GetLSCard("wedge");
        var shells = scn.GetDSCard("shells");

        scn.StartGame();
        FireAtWedge(scn, 5);
        PassResponsesUntil(scn, () -> scn.DSAnyDecisionsAvailable() && scn.GetDSAvailableActions().contains("Subtract 1 from total weapon destiny"));
        scn.DSUseCardAction(shells, "Subtract 1 from total weapon destiny");
        scn.PassAllResponses();
        assertTrue(wedge.isHit());
    }

    @Test
    public void EnergyShellLaunchersMissesTargetIfDestinyIsLess() {
        var scn = GetScenario();
        var wedge = scn.GetLSCard("wedge");

        scn.StartGame();
        FireAtWedge(scn, 3);
        scn.PassAllResponses();
        assertFalse(wedge.isHit());
    }
}
