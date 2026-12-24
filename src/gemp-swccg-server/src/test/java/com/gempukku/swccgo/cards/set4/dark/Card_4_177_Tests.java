package com.gempukku.swccgo.cards.set4.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_4_177_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("artoo", "2_14");
                }},
                new HashMap<>() {{
                    put("inhibitor", "4_177");
                    put("ig88", "4_101");
                    put("bossk", "4_92");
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
    public void IG88sNeuralInhibitorStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("inhibitor").getBlueprint();

        assertEquals("IG-88's Neural Inhibitor", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DAGOBAH, card.getExpansionSet());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.WEAPON);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void IG88sNeuralInhibitorDeploysFreeOnIG88AndForTwoForceOnOtherBountyHunter() {
        var scn = GetScenario();
        //test1: only bounty hunters may carry it
        //test2: free on IG-88
        var inhibitor = scn.GetDSCard("inhibitor");
        var ig88 = scn.GetDSCard("ig88");
        var bossk = scn.GetDSCard("bossk");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToDSHand(inhibitor);
        scn.MoveCardsToLocation(dsLocation, ig88, bossk, vader);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(inhibitor);
        assertTrue(scn.DSHasCardChoicesAvailable(ig88, bossk)); //test1
        assertFalse(scn.DSHasCardChoiceAvailable(vader));
        scn.DSChooseCard(ig88);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(ig88, inhibitor));
        assertEquals(force, scn.GetDSForcePileCount()); //test2
    }

    @Test
    public void IG88sNeuralInhibitorCostsTwoForceOnAnotherBountyHunter() {
        var scn = GetScenario();
        var inhibitor = scn.GetDSCard("inhibitor");
        var ig88 = scn.GetDSCard("ig88");
        var bossk = scn.GetDSCard("bossk");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToDSHand(inhibitor);
        scn.MoveCardsToLocation(dsLocation, ig88, bossk);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(inhibitor);
        scn.DSChooseCard(bossk);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(bossk, inhibitor));
        assertEquals(force - 2, scn.GetDSForcePileCount());
    }

    @Test
    public void IG88sNeuralInhibitorMayNotDeployOnAnotherBountyHunterWithOneForce() {
        var scn = GetScenario();
        var inhibitor = scn.GetDSCard("inhibitor");
        var bossk = scn.GetDSCard("bossk");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToDSHand(inhibitor);
        scn.MoveCardsToLocation(dsLocation, bossk);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DrainDSForcePileTo(1);
        scn.PassControlActions();
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSCardPlayAvailable(inhibitor));
    }

    /** IG-88 fires at Luke (ability 4) with the given destiny. */
    private void FireAtLuke(VirtualTableScenario scn, int destiny) {
        var luke = scn.GetLSCard("luke");
        var artoo = scn.GetLSCard("artoo");
        var inhibitor = scn.GetDSCard("inhibitor");
        var ig88 = scn.GetDSCard("ig88");
        var dsLocation = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(dsLocation, ig88, luke, artoo);
        scn.AttachCardsTo(ig88, inhibitor);
        scn.SkipToPhase(Phase.BATTLE);
        scn.EnsureDSForcePile(6);
        scn.DSInitiateBattle(dsLocation);
        scn.PassAllResponses();
        int force = scn.GetDSForcePileCount();
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(inhibitor);
        assertFalse(scn.DSHasCardChoiceAvailable(artoo));
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        assertEquals(force - 3, scn.GetDSForcePileCount());
    }

    @Test
    public void IG88sNeuralInhibitorResetsPowerForfeitAndLandspeedUntilEndOfYourNextTurn() {
        var scn = GetScenario();
        //test1: destiny 4 + 1 > 4, for 3 Force
        //test2: still during your next turn
        //test3: over after it
        var luke = scn.GetLSCard("luke");

        var lsLocation = scn.GetLSStartingLocation();
        FireAtLuke(scn, 4); //StartGame
        assertEquals(0, scn.GetPower(luke)); //test1
        assertEquals(0, scn.GetForfeit(luke));
        assertEquals(0, scn.GetLandspeed(luke));
        assertEquals(4, scn.GetAbility(luke));
        assertFalse(luke.isHit());
        scn.MoveCardsToLocation(lsLocation, luke);
        scn.SkipToDamageSegment();
        scn.PassDamageSegmentActions();
        scn.SkipToLSTurn(Phase.CONTROL);
        assertEquals(0, scn.GetPower(luke)); //test2
        scn.SkipToDSTurn(Phase.DRAW);
        assertEquals(0, scn.GetPower(luke));
        assertEquals(0, scn.GetForfeit(luke));
        assertEquals(0, scn.GetLandspeed(luke));
        scn.SkipToLSTurn();
        assertEquals(3, scn.GetPower(luke)); //test3
        assertEquals(7, scn.GetForfeit(luke));
        assertEquals(1, scn.GetLandspeed(luke));
    }

    @Test
    public void IG88sNeuralInhibitorHasNoEffectIfDestinyPlusOneEqualsAbility() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");

        FireAtLuke(scn, 3); //StartGame
        assertEquals(3, scn.GetPower(luke));
        assertEquals(7, scn.GetForfeit(luke));
        assertEquals(1, scn.GetLandspeed(luke));
    }

    /** IG-88 battles Luke after having this much Force left to use in the battle. */
    private void BattleWithForce(VirtualTableScenario scn, int force) {
        var luke = scn.GetLSCard("luke");
        var inhibitor = scn.GetDSCard("inhibitor");
        var ig88 = scn.GetDSCard("ig88");
        var dsLocation = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(dsLocation, ig88, luke);
        scn.AttachCardsTo(ig88, inhibitor);
        scn.SkipToPhase(Phase.BATTLE);
        scn.EnsureDSForcePile(6);
        scn.DrainDSForcePileTo(force + 1);
        scn.DSInitiateBattle(dsLocation);
        scn.PassAllResponses();
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
    }

    @Test
    public void IG88sNeuralInhibitorRequiresThreeForceToFire() {
        var scn = GetScenario();
        var inhibitor = scn.GetDSCard("inhibitor");

        BattleWithForce(scn, 3); //StartGame
        assertTrue(scn.DSCardActionAvailable(inhibitor));
    }

    @Test
    public void IG88sNeuralInhibitorMayNotBeFiredWithTwoForce() {
        var scn = GetScenario();
        var inhibitor = scn.GetDSCard("inhibitor");

        BattleWithForce(scn, 2); //StartGame
        assertFalse(scn.DSCardActionAvailable(inhibitor));
    }
}
