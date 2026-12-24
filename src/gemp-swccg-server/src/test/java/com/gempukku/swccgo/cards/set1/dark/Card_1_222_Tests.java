package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1_222_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("damage", "1_222");
                    put("tie", "1_304");
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void LateralDamageStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("damage").getBlueprint();

        assertEquals("Lateral Damage", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.UTINNI, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** Dark Side deploys Lateral Damage on Tibrin, targeting the X-wing at Dantooine. */
    private void Deploy(VirtualTableScenario scn) {
        var damage = scn.GetDSCard("damage");
        var xwing = scn.GetLSCard("xwing");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), xwing);
        scn.MoveCardsToDSHand(damage);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(damage);
        scn.DSChooseCard(scn.GetLSStartingLocation());
        scn.DSChooseCard(xwing);
        scn.PassAllResponses();
    }

    /** The X-wing moves to Tibrin in Light Side's move phase and draws this destiny. */
    private void ReachWithDestiny(VirtualTableScenario scn, int destiny) {
        var xwing = scn.GetLSCard("xwing");
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        scn.SkipToPhase(Phase.MOVE);
        scn.PrepareLSDestiny(destiny);
        scn.LSMoveCard(xwing, scn.GetLSStartingLocation());
        PassUntilMovePhaseAction(scn);
    }

    /** Passes optional and required responses until a player may act in the move phase. */
    private void PassUntilMovePhaseAction(VirtualTableScenario scn) {
        for (int i = 0; i < 40 && !scn.AwaitingDSMovePhaseActions() && !scn.AwaitingLSMovePhaseActions(); ++i)
            scn.PlayerPass(scn.GetDecidingPlayer());
    }

    @Test
    public void LateralDamageMakesTargetPowerAndForfeitZero() {
        var scn = GetScenario();
        //test1: before
        //test2: on a system, while the target is elsewhere
        var damage = scn.GetDSCard("damage");
        var xwing = scn.GetLSCard("xwing");
        assertEquals(3, xwing.getBlueprint().getPower(), scn.epsilon); //test1
        Deploy(scn);
        assertTrue(scn.IsAttachedTo(scn.GetLSStartingLocation(), damage)); //test2
        assertEquals(0, scn.GetPower(xwing)); //test2
        assertEquals(0, scn.GetForfeit(xwing)); //test2
    }

    @Test
    public void LateralDamageMayNotTargetYourOwnStarship() {
        var scn = GetScenario();
        var damage = scn.GetDSCard("damage");
        scn.StartGame();
        scn.MoveCardsToDSHand(damage);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("tie"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSDeployAvailable(damage));
    }

    @Test
    public void LateralDamageIsCanceledWhenTargetReachesItAndDrawsDestinyThree() {
        var scn = GetScenario();
        var damage = scn.GetDSCard("damage");
        var xwing = scn.GetLSCard("xwing");
        Deploy(scn);
        ReachWithDestiny(scn, 3);
        assertAtLocation(scn.GetLSStartingLocation(), xwing);
        assertInZone(Zone.LOST_PILE, damage);
        assertEquals(3, scn.GetPower(xwing));
        assertEquals(4, scn.GetForfeit(xwing));
    }

    @Test
    public void LateralDamageStaysWithDestinyTwoAndDestinyIsDrawnAgainNextMovePhase() {
        var scn = GetScenario();
        //test1: destiny 2 does not cancel it
        //test2: not a second draw in the same move phase
        //test3: drawn again by the end of the next move phase
        var damage = scn.GetDSCard("damage");
        var xwing = scn.GetLSCard("xwing");
        Deploy(scn);
        ReachWithDestiny(scn, 2);
        assertTrue(scn.IsAttachedTo(scn.GetLSStartingLocation(), damage)); //test1
        assertEquals(0, scn.GetPower(xwing)); //test1
        scn.PrepareLSDestiny(3);
        scn.SkipToPhase(Phase.DRAW);
        assertTrue(scn.IsAttachedTo(scn.GetLSStartingLocation(), damage)); //test2
        scn.SkipToDSTurn(Phase.MOVE);
        scn.PrepareLSDestiny(3);
        scn.DSPass();
        assertTrue(scn.LSCardActionAvailable(damage, "Draw destiny"));
        scn.LSUseCardAction(damage, "Draw destiny");
        PassUntilMovePhaseAction(scn);
        assertInZone(Zone.LOST_PILE, damage); //test3
    }
}
