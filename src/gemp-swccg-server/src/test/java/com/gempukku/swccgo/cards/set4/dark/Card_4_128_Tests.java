package com.gempukku.swccgo.cards.set4.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_4_128_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("boshek", "1_4");
                }},
                new HashMap<>() {{
                    put("anger", "4_128");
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
    public void MuchAngerInHimStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("anger").getBlueprint();

        assertEquals("Much Anger In Him", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DAGOBAH, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
    }

    @Test
    public void MuchAngerInHimDeploysOnlyOnRebel() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var boshek = scn.GetLSCard("boshek");
        var anger = scn.GetDSCard("anger");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToDSHand(anger);
        scn.MoveCardsToLocation(dsLocation, luke, boshek, vader);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(anger);
        assertEquals(1, scn.DSGetCardChoiceCount());
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(luke, anger));
    }

    /** Vader is at the Marketplace, Luke bears the Effect; opponent's battle phase begins. */
    private void SkipToOpponentsBattlePhase(VirtualTableScenario scn, PhysicalCardImpl lukesLocation) {
        var luke = scn.GetLSCard("luke");
        var anger = scn.GetDSCard("anger");
        var vader = scn.GetDSCard("vader");
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(dsLocation, vader);
        scn.MoveCardsToLocation(lukesLocation, luke);
        scn.AttachCardsTo(luke, anger);
        scn.SkipToLSTurn(Phase.BATTLE);
    }

    @Test
    public void MuchAngerInHimOpponentLosesFourForceAtEndOfBattlePhaseWithoutBattleThere() {
        var scn = GetScenario();

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        SkipToOpponentsBattlePhase(scn, dsLocation);
        scn.PassBattleActions();
        scn.PassAllResponses();
        assertTrue(scn.AwaitingLSForceLossPayment());
        scn.LSPayRemainingForceLossFromReserveDeck();
        assertEquals(4, scn.GetLSLostPileCount());
    }

    @Test
    public void MuchAngerInHimOpponentLosesNothingIfBattleTookPlaceThere() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        SkipToOpponentsBattlePhase(scn, dsLocation);
        scn.LSInitiateBattle(dsLocation);
        scn.SkipToDamageSegment(false);
        int lost = scn.GetLSLostPileCount();
        scn.LSChooseCard(luke);
        scn.PassAllResponses();
        scn.SkipToPhase(Phase.MOVE);
        assertFalse(scn.AwaitingLSForceLossPayment());
    }

    @Test
    public void MuchAngerInHimOpponentLosesNothingIfYouHaveNoPresenceThere() {
        var scn = GetScenario();

        scn.StartGame();
        var lsLocation = scn.GetLSStartingLocation();
        SkipToOpponentsBattlePhase(scn, lsLocation);
        scn.PassBattleActions();
        assertFalse(scn.AwaitingLSForceLossPayment());
        assertEquals(Phase.MOVE, scn.GetCurrentPhase());
    }

    @Test
    public void MuchAngerInHimOpponentLosesNothingAtEndOfYourBattlePhase() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var anger = scn.GetDSCard("anger");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(dsLocation, vader, luke);
        scn.AttachCardsTo(luke, anger);
        scn.SkipToPhase(Phase.BATTLE);
        scn.PassBattleActions();
        assertFalse(scn.AwaitingLSForceLossPayment());
        assertEquals(Phase.MOVE, scn.GetCurrentPhase());
    }
}
