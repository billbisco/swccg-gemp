package com.gempukku.swccgo.cards.set221.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.game.state.WhileInPlayData;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_221_040_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("reign", "11_33"); // End Of A Reign
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("malediction", "221_40");
                    put("revenge", "217_20"); // Revenge Of The Sith (Epic Event with your apprentice)
                    put("vader", "1_168"); // Darth Vader
                    put("storm", "1_194");
                    put("fett", "105_4"); // Boba Fett (ability 2)
                    put("xizor", "10_45"); // Prince Xizor (ability 3)
                    put("saber", "1230_59"); // Darth Vader's Lightsaber ([Death Star II])
                    put("oldsaber", "1_324"); // Vader's Lightsaber (no [Death Star II])
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void VadersMaledictionStatsAreCorrect() {
        /**
         * Title: Vader's Malediction
         * Side: Dark
         * Type: Effect
         * Subtype: NORMAL
         * Uniqueness: UNIQUE
         * Destiny: 3
         * Icons: Effect, Cloud City, Virtual Set 21
         * Set: Virtual Set 21
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("malediction").getBlueprint();

        assertEquals("Vader's Malediction", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.SET_21, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.CLOUD_CITY);
            add(Icon.VIRTUAL_SET_21);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private boolean MayDeploy(String apprentice) {
        var scn = Start();
        if (apprentice != null) {
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("revenge"));
            scn.GetDSCard("revenge").setWhileInPlayData(new WhileInPlayData(apprentice));
        }
        scn.MoveCardsToDSHand(scn.GetDSCard("malediction"));
        DSReady(scn, 2);
        return scn.DSDeployAvailable(scn.GetDSCard("malediction"));
    }

    @Test
    public void VadersMaledictionDeploysOnlyIfVaderIsYourApprentice() {
        assertTrue(MayDeploy("Vader"));
        assertFalse(MayDeploy("Maul"));
        assertFalse(MayDeploy(null));
    }

    private boolean VadersTextCanceled(boolean effect) {
        var scn = Start();
        if (effect) scn.MoveCardsToDSSideOfTable(scn.GetDSCard("malediction"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        scn.MoveCardsToLSHand(scn.GetLSCard("reign"));
        scn.SkipToLSTurn();
        scn.LSActivateForceCheat(5);
        scn.SkipToPhase(Phase.CONTROL);
        scn.LSPlayCard(scn.GetLSCard("reign"), "game text");
        scn.LSChooseCard(scn.GetDSCard("vader"));
        scn.PassAllResponses();
        return scn.game().getModifiersQuerying().isGameTextCanceled(scn.gameState(), scn.GetDSCard("vader"));
    }

    @Test
    public void VadersMaledictionKeepsVadersGameTextFromBeingCanceled() {
        assertFalse(VadersTextCanceled(true));
        assertTrue(VadersTextCanceled(false));
    }

    private int DrainWith(boolean effect, String weapon, boolean alone) {
        var scn = Start();
        if (effect) scn.MoveCardsToDSSideOfTable(scn.GetDSCard("malediction"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        if (weapon != null) scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard(weapon));
        if (!alone) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("storm"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(scn.GetDSStartingLocation());
        for (int i = 0; i < 12 && !scn.AwaitingLSForceLossPayment(); i++) Step(scn);
        return scn.GetForceDrainTotal();
    }

    @Test
    public void VadersMaledictionAddsOneToForceDrainWhereVaderAloneWithDeathStarIILightsaber() {
        assertEquals(DrainWith(false, "saber", true) + 1, DrainWith(true, "saber", true));
        assertEquals(DrainWith(false, "saber", false), DrainWith(true, "saber", false));
        assertEquals(DrainWith(false, "oldsaber", true), DrainWith(true, "oldsaber", true));
        assertEquals(DrainWith(false, null, true), DrainWith(true, null, true));
    }

    private VirtualTableScenario DrawingForDestiny(String card) {
        var scn = Start();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("malediction"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("fett"), scn.GetDSCard("xizor"), scn.GetLSCard("trooper"));
        scn.EnsureDSForcePile(2);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.SkipToPowerSegment();
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard(card));
        for (int i = 0; i < 40 && !scn.IsReachedDamageSegment() && !Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("malediction"), "into hand"); i++) Step(scn);
        return scn;
    }

    @Test
    public void VadersMaledictionMayTakeVaderDrawnForDestinyIntoHand() {
        var scn = DrawingForDestiny("vader");
        scn.DSUseCardAction(scn.GetDSCard("malediction"), "into hand");
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("vader"));
    }

    @Test
    public void VadersMaledictionDoesNotTakeOtherCardDrawnForDestinyIntoHand() {
        var scn = DrawingForDestiny("storm");
        assertTrue(scn.IsReachedDamageSegment());
        assertFalse(Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("malediction"), "into hand"));
    }

    @Test
    public void VadersMaledictionIsImmuneToAlter() {
        var scn = Start();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("malediction"));
        assertTrue(ImmuneTo(scn, scn.GetDSCard("malediction"), Title.Alter));
    }

    private boolean ImmuneTo(VirtualTableScenario scn, PhysicalCardImpl card, String title) {
        return scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), card, title);
    }

    private void DSReady(VirtualTableScenario scn, int force) {
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(force);
        scn.SkipToPhase(Phase.DEPLOY);
    }

    private void Step(VirtualTableScenario scn) {
        String decider = scn.GetDecidingPlayer();
        String prompt = scn.GetAwaitingDecision(decider).getText();
        boolean dark = decider.equals(VirtualTableScenario.DS);
        if (prompt.contains("battle destiny?")) scn.PlayerChooseYes(decider);
        else if (prompt.startsWith("Choose Activate action") && dark) scn.DSActivateMaxForceAndPass();
        else if (prompt.startsWith("Choose Activate action")) scn.LSActivateMaxForceAndPass();
        else if (prompt.contains("Required responses")) scn.PlayerDecided(decider, "0");
        else if (prompt.startsWith("Choose Force to lose or a card from battle") && dark) scn.DSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose or a card from battle")) scn.LSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose") && dark) scn.DSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose")) scn.LSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose a card from battle to forfeit") && !prompt.contains("if desired"))
            scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (prompt.startsWith("Choose card to put on Lost Pile")) scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (scn.GetAwaitingDecisionParams(decider).containsKey("results")) scn.PlayerDecided(decider, "0");
        else scn.PlayerPass(decider);
    }

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }
}
