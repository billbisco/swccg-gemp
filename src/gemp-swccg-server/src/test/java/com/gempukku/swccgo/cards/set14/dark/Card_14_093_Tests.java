package com.gempukku.swccgo.cards.set14.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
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

/** Activate The Droids */
public class Card_14_093_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("card", "14_93"); // Activate The Droids
                    put("flagship", "14_114"); // Blockade Flagship
                    put("bridge", "12_164"); // Blockade Flagship: Bridge
                    put("droid", "14_80"); // Infantry Battle Droid
                    put("naboo", "12_169"); // Naboo
                    put("swamp", "12_171"); // Naboo: Swamp
                    put("trooper", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ActivateTheDroidsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Activate The Droids", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.THEED_PALACE);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void ActivateTheDroidsDeploysOnYourBlockadeFlagship() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("naboo"));
        scn.MoveCardsToLocation(scn.GetDSCard("naboo"), scn.GetDSCard("flagship"));
        scn.MoveLocationToTable(scn.GetDSCard("bridge"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("card"));
        if (scn.DSAnyDecisionsAvailable() && scn.DSHasCardChoiceAvailable(scn.GetDSCard("flagship"))) {
            assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetDSCard("bridge")));
            scn.DSChooseCard(scn.GetDSCard("flagship"));
        }
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("flagship"), scn.GetDSCard("card")));
    }

    /** The Effect is on the Blockade Flagship at Naboo; you battle Luke at Naboo: Swamp with the given card. */
    private VirtualTableScenario GetBattle(String character, boolean dsInitiates) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("naboo"));
        scn.MoveLocationToTable(scn.GetDSCard("swamp"));
        scn.MoveCardsToLocation(scn.GetDSCard("naboo"), scn.GetDSCard("flagship"));
        scn.AttachCardsTo(scn.GetDSCard("flagship"), scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSCard("swamp"), scn.GetDSCard(character), scn.GetLSCard("luke"));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSFiller(1), scn.GetDSFiller(2));
        if (dsInitiates) scn.SkipToPhase(Phase.BATTLE);
        else scn.SkipToLSTurn(Phase.BATTLE);
        if (dsInitiates) scn.DSUseCardAction(scn.GetDSCard("swamp"), "Initiate battle");
        else scn.LSUseCardAction(scn.GetDSCard("swamp"), "Initiate battle");
        scn.PassForceUseResponses();
        for (int i = 0; i < 20 && scn.GetCurrentDecision().getText().contains("esponses") && !IsOffered(scn); i++) scn.PlayerPass(scn.GetDecidingPlayer());
        return scn;
    }

    private boolean IsOffered(VirtualTableScenario scn) {
        return scn.DSDecisionAvailable("esponses") && scn.DSCardActionAvailable(scn.GetDSCard("card"));
    }
    @Test
    public void ActivateTheDroidsMayActivateTwoForceWhenYouInitiateBattleWithBattleDroid() {
        var scn = GetBattle("droid", true);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("card"));
        scn.DSChoose("ctivate");
        scn.PassAllResponses();
        if (scn.DSDecisionAvailable("activate")) scn.DSDecided(2);
        scn.PassAllResponses();
        assertEquals(force + 2, scn.GetDSForcePileCount());
        assertEquals(2, scn.GetDSLostPileCount());
    }
    @Test
    public void ActivateTheDroidsMayRetrieveOneForceInstead() {
        var scn = GetBattle("droid", true);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("card"));
        scn.DSChoose("etrieve");
        scn.PassAllResponses();
        assertEquals(force, scn.GetDSForcePileCount());
        assertEquals(2 - 1, scn.GetDSLostPileCount());
    }
    @Test
    public void ActivateTheDroidsMayBeDeclined() {
        var scn = GetBattle("droid", true);
        int force = scn.GetDSForcePileCount();
        assertTrue(IsOffered(scn));
        scn.PassAllResponses();
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertEquals(force, scn.GetDSForcePileCount());
        assertEquals(2, scn.GetDSLostPileCount());
    }
    @Test
    public void ActivateTheDroidsDoesNothingWithoutBattleDroidOrWhenOpponentInitiates() {
        assertFalse(IsOffered(GetBattle("trooper", true)));
        assertFalse(IsOffered(GetBattle("droid", false)));
    }
}
