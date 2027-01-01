package com.gempukku.swccgo.cards.set1230.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1230_062_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("order", "1230_62");
                    put("falcon", "1_143");
                    put("han", "1_11");
                    put("xwing", "1_146");
                    put("system", "1_127");
                    put("redemption", "5_87");
                    put("thaneespi", "9_12");
                }},
                new HashMap<>() {{
                    put("executor", "4_167");
                }},
                10, 10,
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
    public void StatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("order").getBlueprint();
        assertEquals("Taking Them With Us", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{ add(CardType.ADMIRALS_ORDER); }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.ADMIRALS_ORDER);
            add(Icon.LEGACY_BLOCK_3);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_3, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void Gameplay() {
        var scn = GetScenario();
        var order = scn.GetLSCard("order");
        scn.StartGame();
        scn.MoveCardsToLSHand(order);
        assertEquals("Taking Them With Us", order.getTitle());
        assertTrue(order.getBlueprint().hasVirtualSuffix());
    }

    private static final String CANCEL = "Cancel immunity to attrition";

    private float immunity(VirtualTableScenario scn, PhysicalCardImpl ship) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), ship);
    }

    /** Battle at the Tatooine system: the Falcon with Han (or an X-wing) against Executor. */
    private VirtualTableScenario battleAtSystem(boolean darkInitiates, boolean falcon) {
        var scn = GetScenario();
        var system = scn.GetLSCard("system");
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("order"));
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLocation(system, scn.GetDSCard("executor"), scn.GetLSCard(falcon ? "falcon" : "xwing"));
        if (falcon) {
            scn.BoardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard("han"));
        }
        if (darkInitiates) {
            scn.SkipToDSTurn(Phase.CONTROL);
            scn.EnsureDSForcePile(1);
            scn.DrainDSForcePileTo(1);
            scn.SkipToPhase(Phase.BATTLE);
            scn.DSInitiateBattle(system);
        } else {
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.EnsureLSForcePile(1);
            scn.DrainLSForcePileTo(1);
            scn.SkipToPhase(Phase.BATTLE);
            scn.LSInitiateBattle(system);
        }
        scn.PassAllResponses();
        return scn;
    }

    private void bothShipsLoseImmunity(VirtualTableScenario scn) {
        assertEquals(0, immunity(scn, scn.GetLSCard("falcon")), scn.epsilon);
        assertEquals(0, immunity(scn, scn.GetDSCard("executor")), scn.epsilon);
    }

    @Test
    public void TakingThemWithUsOpponentMayDoItToo() {
        var scn = battleAtSystem(true, true);
        scn.DSUseCardAction(scn.GetLSCard("order"), CANCEL);
        scn.DSChooseCard(scn.GetDSCard("executor"));
        scn.DSChooseCard(scn.GetLSCard("falcon"));
        scn.PassAllResponsesUntil("Force to lose");
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        bothShipsLoseImmunity(scn);
    }

    @Test
    public void TakingThemWithUsNeedsAUniqueStarshipWithImmunityOnEachSide() {
        var scn = battleAtSystem(false, false);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("order"), CANCEL));
    }

    @Test
    public void TakingThemWithUsYourMonCalamariPilotsDeployForOneToCapitalStarships() {
        var scn = GetScenario();
        var system = scn.GetLSCard("system");
        var thaneespi = scn.GetLSCard("thaneespi");
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("order"));
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLocation(system, scn.GetLSCard("redemption"));
        scn.MoveCardsToLSHand(thaneespi);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(1);
        scn.DrainLSForcePileTo(1);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(thaneespi);
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSStartingLocation()));
        scn.LSChooseCard(scn.GetLSCard("redemption"));
        scn.LSChoose("Pilot");
        scn.PassAllResponses();
        assertTrue(scn.IsAboardAsPilot(scn.GetLSCard("redemption"), thaneespi));
        assertEquals(0, scn.GetLSForcePileCount());
    }

    protected VirtualTableScenario GetScenarioWithOtherCards() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("order", "1230_62");
                    put("falcon", "1_143");
                    put("han", "1_11");
                    put("xwing", "1_146");
                    put("cruiser", "9_79");
                    put("system", "1_127");
                    put("ackbar", "1230_63");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                    put("slave", "5_177");
                    put("boba", "5_91");
                    put("tie", "1_304");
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

    private float ImmunityOf(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }

    private VirtualTableScenario Battle(String opponentsShip) {
        var scn = GetScenarioWithOtherCards();
        scn.StartGame();
        var system = scn.GetLSCard("system");
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("order"));
        scn.MoveCardsToLocation(system, scn.GetLSCard("falcon"), scn.GetLSCard("xwing"), scn.GetDSCard(opponentsShip));
        scn.BoardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard("han"));
        if (opponentsShip.equals("slave"))
            scn.BoardAsPilot(scn.GetDSCard("slave"), scn.GetDSCard("boba"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureLSForcePile(1);
        scn.DrainLSForcePileTo(1);
        scn.DrainDSForcePileTo(0);
        scn.LSInitiateBattle(system);
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void TakingThemWithUsCancelsImmunityOfBothStarshipsForOneForceWithoutUsableForce() {
        var scn = Battle("slave");
        assertEquals(0, scn.GetLSForcePileCount());
        assertEquals(5, ImmunityOf(scn, scn.GetLSCard("falcon")), scn.epsilon);
        assertEquals(5, ImmunityOf(scn, scn.GetDSCard("slave")), scn.epsilon);
        scn.LSUseCardAction(scn.GetLSCard("order"), "Cancel immunity to attrition");
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetLSCard("xwing")));
        scn.LSChooseCard(scn.GetLSCard("falcon"));
        scn.LSChooseCard(scn.GetDSCard("slave"));
        scn.PassAllResponses();
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(1, scn.GetLSLostPileCount());
        assertEquals(0, ImmunityOf(scn, scn.GetLSCard("falcon")), scn.epsilon);
        assertEquals(0, ImmunityOf(scn, scn.GetDSCard("slave")), scn.epsilon);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("order")));
        // For the whole turn, not only this battle
        while (scn.IsActiveBattle()) {
            if (scn.GetCurrentDecision().getText().contains("battle destiny?")) scn.PlayerChooseNo(scn.GetDecidingPlayer());
            else if (scn.AwaitingLSBattleDamagePayment()) scn.LSPayBattleDamageFromReserveDeck();
            else if (scn.AwaitingDSBattleDamagePayment()) scn.DSPayBattleDamageFromReserveDeck();
            else scn.PlayerPass(scn.GetDecidingPlayer());
        }
        scn.SkipToPhase(Phase.DRAW);
        assertEquals(0, ImmunityOf(scn, scn.GetLSCard("falcon")), scn.epsilon);
        scn.SkipToDSTurn();
        assertEquals(5, ImmunityOf(scn, scn.GetLSCard("falcon")), scn.epsilon);
    }
}
