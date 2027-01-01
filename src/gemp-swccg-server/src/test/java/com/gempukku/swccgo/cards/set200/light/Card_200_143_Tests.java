package com.gempukku.swccgo.cards.set200.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_200_143_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("alter", "200_143");
                    put("alter2", "200_143");
                    put("alterPrinted", "1_71"); // Alter
                    put("luke", "1_19"); // Luke Skywalker (ability 4)
                    put("trooper1", "1_28");
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("sense", "1_267");
                    put("sunsdown", "1_230"); // Sunsdown
                    put("utinni", "1_222"); // Lateral Damage (a Utinni Effect)
                    put("noTry", "4_134"); // There Is No Try
                    put("yavin4", "1_296");
                    put("vader", "1_168");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void AlterStatsAreCorrect() {
        /**
         * Title: Alter
         * Side: Light
         * Type: Interrupt
         * Subtype: USED_OR_LOST
         * Uniqueness: UNRESTRICTED
         * Destiny: 4
         * Icons: Interrupt, Coruscant, Episode I, Virtual Set 0
         * Set: Virtual Set 0
         * Lore: The Force can be used to affect the things around a Jedi. 'Always remember, your focus determines your reality.'
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("alter").getBlueprint();

        assertEquals("Alter", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals("The Force can be used to affect the things around a Jedi. 'Always remember, your focus determines your reality.'", card.getLore());
        assertEquals(ExpansionSet.SET_0, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
            add(Icon.VIRTUAL_SET_0);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("yavin4"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"), scn.GetLSCard("trooper1"));
        scn.MoveCardsToLSHand(scn.GetLSCard("alter"));
        return scn;
    }

    private VirtualTableScenario AlterOnTable(int destiny, String character, PhysicalCardImpl effect, VirtualTableScenario scn) {
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.PrepareLSDestiny(destiny);
        scn.LSPlayLostInterrupt(scn.GetLSCard("alter"));
        scn.LSChooseCard(effect);
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetDSCard("vader")));
        scn.LSChooseCard(scn.GetLSCard(character));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("alter"));
        return scn;
    }

    @Test
    public void AlterCancelsEffectWhenDestinyIsLessThanAbility() {
        //test1: destiny 3 against ability 4; test2: destiny 4 against ability 4 fails; test3: destiny 1 against ability 1 fails
        for (int test = 1; test <= 3; test++) {
            var scn = Start();
            var effect = scn.GetDSCard("sunsdown");
            scn.AttachCardsTo(scn.GetDSCard("yavin4"), effect);
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("vader"));
            AlterOnTable(test == 1 ? 3 : test == 2 ? 4 : 1, test == 3 ? "trooper1" : "luke", effect, scn);
            assertInZone(test == 1 ? Zone.LOST_PILE : Zone.ATTACHED, effect);
        }
    }

    @Test
    public void AlterCancelsUtinniEffect() {
        var scn = Start();
        var effect = scn.GetDSCard("utinni");
        scn.MoveCardsToLocation(scn.GetDSCard("yavin4"), scn.GetLSCard("xwing"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("vader"));
        scn.MoveCardsToDSHand(effect);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.PrepareDSDestiny(5);
        scn.DSDeployCard(effect);
        scn.DSChooseCard(scn.GetDSCard("yavin4"));
        scn.DSChooseCard(scn.GetLSCard("xwing"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("yavin4"), effect));
        AlterOnTable(3, "luke", effect, scn);
        assertInZone(Zone.LOST_PILE, effect);
    }

    @Test
    public void AlterCancelsEffectAsItIsDeployed() {
        var scn = Start();
        scn.MoveCardsToDSHand(scn.GetDSCard("sunsdown"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("sunsdown"));
        scn.DSChooseCard(scn.GetDSCard("yavin4"));
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("alter"), "Draw destiny to cancel");
        scn.PrepareLSDestiny(3);
        scn.LSPlayCard(scn.GetLSCard("alter"), "Draw destiny to cancel");
        scn.LSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("sunsdown"), scn.GetLSCard("alter"));
    }

    @Test
    public void AlterCancelsSenseAsUsedInterrupt() {
        var scn = Start();
        scn.MoveCardsToLSHand(scn.GetLSCard("alter2"));
        scn.MoveCardsToDSHand(scn.GetDSCard("sense"));
        scn.AttachCardsTo(scn.GetDSCard("yavin4"), scn.GetDSCard("sunsdown"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("vader"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayLostInterrupt(scn.GetLSCard("alter"));
        scn.LSChooseCard(scn.GetDSCard("sunsdown"));
        scn.LSChooseCard(scn.GetLSCard("luke"));
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("sense"), "");
        scn.PrepareDSDestiny(1);
        scn.DSPlayCard(scn.GetDSCard("sense"));
        scn.DSChooseCard(scn.GetDSCard("vader"));
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("alter2"), "Cancel Sense");
        scn.PrepareLSDestiny(1);
        scn.LSPlayCard(scn.GetLSCard("alter2"), "Cancel Sense");
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, scn.GetLSCard("alter2"));
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("sense"), scn.GetDSCard("sunsdown"), scn.GetLSCard("alter"));
    }

    @Test
    public void AlterLosesNoForceToThereIsNoTryWhenItSucceeds() {
        //test1: canceling with this Alter loses nothing; test2: with the printed Alter it does
        for (String alter : new String[]{"alter", "alterPrinted"}) {
            var scn = Start();
            scn.MoveCardsToLSHand(scn.GetLSCard("alterPrinted"));
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("noTry"));
            scn.AttachCardsTo(scn.GetDSCard("yavin4"), scn.GetDSCard("sunsdown"));
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.PrepareLSDestiny(3);
            scn.LSPlayCard(scn.GetLSCard(alter));
            scn.LSChooseCard(scn.GetDSCard("sunsdown"));
            scn.LSChooseCard(scn.GetLSCard("luke"));
            boolean loss = false;
            for (int i = 0; i < 40 && !scn.AwaitingDSControlPhaseActions(); i++) {
                loss |= scn.AwaitingLSForceLossPayment();
                Step(scn);
            }
            assertInZone(Zone.LOST_PILE, scn.GetDSCard("sunsdown"));
            assertEquals(alter.equals("alterPrinted"), loss);
        }
    }

    @Test
    public void AlterIsImmuneToOpponentsObjective() {
        var scn = GetScenario();
        assertTrue(scn.GetLSCard("alter").getBlueprint().isImmuneToOpponentsObjective());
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
        else scn.PlayerPass(decider);
    }

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }

    private void PassUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        for (int i = 0; i < 40 && !Offered(scn, player, card, text); i++) {
            Step(scn);
        }
        assertTrue(Offered(scn, player, card, text));
    }
}
