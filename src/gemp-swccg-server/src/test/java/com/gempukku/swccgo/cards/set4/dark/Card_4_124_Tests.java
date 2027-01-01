package com.gempukku.swccgo.cards.set4.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_4_124_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("falcon", "1_143");
                    put("gold5", "1_142");
                    put("xwing", "1_146");
                    put("occupied", "2_71");
                    put("pilot", "1_11");
                }},
                new HashMap<>() {{
                    put("effect", "4_124");
                    put("destroyer", "1_302");
                    put("tie", "1_304");
                    put("ion", "1_318");
                    put("beam", "2_115");
                    put("victory", "2_155");
                }},
                10, 10,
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
    public void IWantThatShipStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("effect").getBlueprint();

        assertEquals("I Want That Ship", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals("Like nerf herders herding nerfs, Imperial commanders often use TIE fighters to drive fleeing Rebel ships into tractor beam range.", card.getLore());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.DAGOBAH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertEquals(ExpansionSet.DAGOBAH, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
    }

    private VirtualTableScenario attachedInBattle(String ship, String enemy) {
        var scn = GetScenario();
        var system = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(system, scn.GetLSCard(ship), scn.GetDSCard(enemy));
        scn.BoardAsPilot(scn.GetLSCard(ship), scn.GetLSCard("pilot"));
        scn.AttachCardsTo(scn.GetLSCard(ship), scn.GetDSCard("effect"));
        scn.DSActivateForceCheat(6);
        return scn;
    }

    @Test
    public void IWantThatShipDeploysOnlyOnOpponentsUniqueStarshipWhereYouDoNotOccupy() {
        var scn = GetScenario();
        var effect = scn.GetDSCard("effect");
        scn.StartGame();
        scn.MoveCardsToDSHand(effect);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("falcon"), scn.GetLSCard("gold5"), scn.GetLSCard("xwing"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("occupied"), scn.GetDSCard("tie"));
        scn.SkipToPhase(Phase.DEPLOY);

        scn.DSDeployCard(effect);
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetLSCard("falcon"), scn.GetLSCard("gold5")));
        assertTrue(scn.DSHasCardChoicesNotAvailable(scn.GetLSCard("xwing"), scn.GetLSCard("occupied"), scn.GetDSCard("tie")));
    }

    private void forfeitAndExpectForceLoss(String ship, String enemy, int loss) {
        var scn = attachedInBattle(ship, enemy);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetLSStartingLocation());
        scn.SkipToDamageSegment();
        scn.LSPayBattleDamageFromCardInPlay(scn.GetLSCard(ship));
        scn.LSChooseYes();
        scn.PassAllResponsesUntil("Choose card to put on Lost Pile");
        scn.LSChooseCard(scn.GetLSCard("pilot"));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("effect"));
        expectForceLoss(scn, loss);
    }

    private void expectForceLoss(VirtualTableScenario scn, int loss) {
        int lifeForce = scn.GetLSLifeForceRemaining();
        for(int i = 0; i < loss; ++i) {
            assertTrue(scn.AwaitingLSForceLossPayment());
            scn.LSPayForceLossFromReserveDeck();
            scn.PassAllResponses();
        }
        assertFalse(scn.AwaitingLSForceLossPayment());
        assertEquals(lifeForce - loss, scn.GetLSLifeForceRemaining());
    }

    @Test
    public void IWantThatShipCostsOpponentThreeForceWhenStarshipIsLost() {
        forfeitAndExpectForceLoss("gold5", "victory", 3);
    }

    @Test
    public void IWantThatShipCostsOpponentFiveForceWhenFalconIsLost() {
        forfeitAndExpectForceLoss("falcon", "destroyer", 5);
    }

    @Test
    public void IWantThatShipSubtractsTwoFromManeuverWhenTargetedByIonCannonOnly() {
        // Falcon with Han piloting is maneuver 6; destiny 3 + 2 exceeds it only once 2 is subtracted
        var scn = fireAtFalconDrawing("ion", 3);
        assertEquals(0, scn.GetManeuver(scn.GetLSCard("falcon")));
    }

    @Test
    public void IWantThatShipIonCannonMissesIfDestinyDoesNotExceedReducedManeuver() {
        var scn = fireAtFalconDrawing("ion", 2);
        assertEquals(6, scn.GetManeuver(scn.GetLSCard("falcon")));
    }

    private VirtualTableScenario fireAtFalconDrawing(String weapon, int destiny) {
        var scn = attachedInBattle("falcon", "destroyer");
        var falcon = scn.GetLSCard("falcon");
        scn.AttachCardsTo(scn.GetDSCard("destroyer"), scn.GetDSCard(weapon));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetLSStartingLocation());
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(scn.GetDSCard(weapon));
        scn.DSChooseCard(falcon);
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void IWantThatShipCostsOpponentFiveForceWhenFalconIsCaptured() {
        var scn = attachedInBattle("falcon", "destroyer");
        var falcon = scn.GetLSCard("falcon");
        var effect = scn.GetDSCard("effect");
        scn.AttachCardsTo(scn.GetDSCard("destroyer"), scn.GetDSCard("beam"));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetLSStartingLocation());
        scn.SkipToDamageSegment();
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PrepareDSDestiny(7);
        scn.DSUseCardAction(scn.GetDSCard("beam"));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, effect);
        assertTrue(Filters.captured_starship.accepts(scn.game(), falcon));
        expectForceLoss(scn, 5);
    }
}
