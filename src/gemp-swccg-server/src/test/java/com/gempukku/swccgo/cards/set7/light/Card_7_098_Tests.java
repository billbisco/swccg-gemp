package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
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

/** Power Pivot */
public class Card_7_098_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "7_98"); // Power Pivot
                    put("tibrin", "6_87"); // Tibrin
                    put("xwing", "1_146"); // X-wing
                    put("xwing2", "1_146"); // X-wing
                    put("red5", "2_71"); // Red 5
                    put("torpedoes", "1_158"); // Proton Torpedoes
                }},
                new HashMap<>() {{
                    put("tieFighter", "1_304"); // TIE Fighter
                    put("devastator", "1_301"); // Devastator
                    put("interceptor", "9_175"); // TIE Interceptor
                    put("cannon", "2_158"); // Enhanced TIE Laser Cannon
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DSStartingLocation("1_282"),
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void PowerPivotStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Power Pivot", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Light Side's X-wing fights Devastator at Dantooine; these torpedoes are on this starship. */
    private VirtualTableScenario GetBattleScenario(String armed, boolean armedInBattle) {
        var scn = GetScenario();
        var system = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tibrin"));
        scn.MoveCardsToLocation(system, scn.GetLSCard("xwing"), scn.GetDSCard("devastator"), scn.GetDSCard("tieFighter"));
        scn.MoveCardsToLocation(scn.GetLSCard("tibrin"), scn.GetDSCard("interceptor"));
        if (armed != null) {
            if (!armed.equals("xwing"))
                scn.MoveCardsToLocation(armedInBattle ? system : scn.GetLSCard("tibrin"), scn.GetLSCard(armed));
            scn.AttachCardsTo(scn.GetLSCard(armed), scn.GetLSCard("torpedoes"));
        }
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(system);
        scn.PassBattleStartResponses();
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        return scn;
    }

    @Test
    public void PowerPivotReducesOneOpponentsStarshipToPowerZeroForOneForceLost() {
        var scn = GetBattleScenario("xwing", true);
        int lost = scn.GetLSLostPileCount();
        scn.LSPlayCard(scn.GetLSCard("card"));
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetDSCard("tieFighter")));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetDSCard("interceptor")));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard("xwing")));
        scn.LSChooseCard(scn.GetDSCard("devastator"));
        scn.PassAllResponsesUntil("Force to lose");
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(0, scn.GetPower(scn.GetDSCard("devastator")));
        assertEquals(1, scn.GetPower(scn.GetDSCard("tieFighter")));
        assertEquals(lost + 2, scn.GetLSLostPileCount());
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("card"));
    }

    @Test
    public void PowerPivotRequiresAnArmedStarshipInTheBattle() {
        var unarmed = GetBattleScenario(null, true);
        assertFalse(unarmed.LSCardPlayAvailable(unarmed.GetLSCard("card")));
        var elsewhere = GetBattleScenario("xwing2", false);
        assertFalse(elsewhere.LSCardPlayAvailable(elsewhere.GetLSCard("card")));
        var other = GetBattleScenario("xwing2", true);
        assertTrue(other.LSCardPlayAvailable(other.GetLSCard("card")));
    }

    @Test
    public void PowerPivotRequiresTheArmedStarshipToBePiloted() {
        var scn = GetBattleScenario("red5", true);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("card")));
    }

    private void PassUntilHit(VirtualTableScenario scn) {
        scn.PassForceUseResponses();
        scn.PassResponses("Fire ");
        scn.PassDestinyDrawResponses();
        scn.PassResponses("ABOUT_TO_BE_HIT");
    }

    /** Your X-wing has just 'hit' a TIE Fighter. */
    private VirtualTableScenario GetHitScenario() {
        var scn = GetBattleScenario("xwing", true);
        scn.LSUseCardAction(scn.GetLSCard("torpedoes"));
        scn.LSChooseCard(scn.GetDSCard("tieFighter"));
        scn.PrepareLSDestiny(7);
        PassUntilHit(scn);
        scn.DSPass();
        return scn;
    }

    @Test
    public void PowerPivotPlacesOpponentsStarshipJustHitInLostPile() {
        var scn = GetHitScenario();
        int lost = scn.GetLSLostPileCount();
        scn.LSPlayCard(scn.GetLSCard("card"));
        scn.LSChooseCard(scn.GetDSCard("tieFighter"));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("tieFighter"), scn.GetLSCard("card"));
        assertEquals(lost + 1, scn.GetLSLostPileCount());
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("devastator"));
    }

    @Test
    public void PowerPivotIsOptionalWhenOpponentsStarshipIsJustHit() {
        var scn = GetHitScenario();
        assertTrue(scn.LSCardPlayAvailable(scn.GetLSCard("card")));
        scn.LSDecline();
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("tieFighter"));
        assertTrue(scn.GetDSCard("tieFighter").isHit());
        assertInZone(Zone.HAND, scn.GetLSCard("card"));
    }

    @Test
    public void PowerPivotMayNotTargetYourOwnStarshipJustHit() {
        var scn = GetScenario();
        var system = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(system, scn.GetLSCard("xwing"), scn.GetDSCard("tieFighter"));
        scn.AttachCardsTo(scn.GetDSCard("tieFighter"), scn.GetDSCard("cannon"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(system);
        scn.PassBattleStartResponses();
        scn.DSUseCardAction(scn.GetDSCard("cannon"));
        scn.DSChooseCard(scn.GetLSCard("xwing"));
        scn.PrepareDSDestiny(7);
        PassUntilHit(scn);
        scn.LSExpectDecision("HIT -");
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("card")));
        scn.PassAllResponses();
        assertTrue(scn.GetLSCard("xwing").isHit());
    }
}
