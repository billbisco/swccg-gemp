package com.gempukku.swccgo.cards.set11.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_11_017_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("effect", "11_17");
                    put("immediate", "11_23");
                    put("goonee", "7_62");
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("points", "9_129");
                    put("kessel", "1_288");
                    put("destroyer", "1_302");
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
    public void DontDoThatAgainStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("effect").getBlueprint();

        assertEquals("Don't Do That Again", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.TATOOINE, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.TATOOINE);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void DontDoThatAgainDeploysOnTableAndIsImmuneToAlter() {
        var scn = GetScenario();
        var effect = scn.GetLSCard("effect");

        scn.StartGame();
        scn.MoveCardsToLSHand(effect);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(effect);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, effect);
        assertTrue(effect.getBlueprint().isImmuneToCardTitle(Title.Alter));
    }

    @Test
    public void DontDoThatAgainTakesImmediateEffectIntoHandOncePerGame() {
        var scn = GetScenario();
        var effect = scn.GetLSCard("effect");
        var immediate = scn.GetLSCard("immediate");
        var goonee = scn.GetLSCard("goonee");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(effect);
        scn.MoveCardsToBottomOfLSReserveDeck(immediate, goonee);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(effect, "Take Immediate Effect");
        assertEquals(1, scn.LSGetSelectableCount());
        scn.LSChooseCard(immediate);
        scn.PassAllResponses();
        assertInHand(immediate);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardActionAvailable(effect));
    }

    @Test
    public void DontDoThatAgainSuspendsMobilizationPointsWhileOpponentOccupiesNoBattlegroundSystem() {
        var scn = GetScenario();
        //test1: no battleground system occupied
        //test2: Dark Side occupies one
        var effect = scn.GetLSCard("effect");
        var points = scn.GetDSCard("points");
        var kessel = scn.GetDSCard("kessel");
        var destroyer = scn.GetDSCard("destroyer");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(effect);
        scn.MoveCardsToDSSideOfTable(points);
        scn.MoveLocationToTable(kessel);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(points.isSuspended()); //test1
        scn.MoveCardsToLocation(kessel, destroyer);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(points.isSuspended()); //test2
    }
}
