package com.gempukku.swccgo.cards.set601.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_601_219_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("cody", "601_219");
                    put("obiwan", "1_21");
                    put("rex", "200_3"); // Captain Rex, 501st Legion
                    put("fives", "203_2"); // CT-5555 (Fives)
                    put("oddball", "208_3"); // CC-2237 (Odd Ball)
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("grievous", "203_27"); // General Grievous ([Separatist])
                    put("vader", "1_168");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void CommanderCodyStatsAreCorrect() {
        /**
         * Title: Commander Cody
         * Side: Light
         * Type: Republic
         * Uniqueness: UNIQUE
         * Destiny: 3
         * Deploy: 3
         * Power: 3
         * Ability: 2
         * Armor: 4
         * Forfeit: 5
         * Icons: Republic, Episode I, Warrior, Clone Army, Legacy Block 9
         * Keywords: Commander, Leader, Clone Trooper
         * Set: Virtual Block 9
         * Lore: Leader. Clone trooper.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("cody").getBlueprint();

        assertEquals("Commander Cody", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getArmor(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals("Leader. Clone trooper.", card.getLore());
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REPUBLIC);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REPUBLIC);
            add(Icon.EPISODE_I);
            add(Icon.WARRIOR);
            add(Icon.CLONE_ARMY);
            add(Icon.LEGACY_BLOCK_9);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.COMMANDER);
            add(Keyword.LEADER);
            add(Keyword.CLONE_TROOPER);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void CommanderCodyDeploysMinusOneToSameSiteAsObiWan() {
        for (boolean there : new boolean[]{true, false}) {
            var scn = Start();
            scn.MoveCardsToLocation(there ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation(), scn.GetLSCard("obiwan"));
            scn.MoveCardsToLSHand(scn.GetLSCard("cody"));
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.EnsureLSForcePile(5);
            scn.SkipToPhase(Phase.DEPLOY);
            int pile = scn.GetLSForcePileCount();
            scn.LSDeployCardAndPassResponses(scn.GetLSCard("cody"), scn.GetDSStartingLocation());
            assertEquals(there ? 2 : 3, pile - scn.GetLSForcePileCount());
        }
    }

    @Test
    public void CommanderCodyMakesSeparatistCardsHerePowerAndDefenseValueMinusOne() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("grievous"), scn.GetDSCard("vader"));
        int power = scn.GetPower(scn.GetDSCard("grievous")), defense = scn.GetDefense(scn.GetDSCard("grievous")), vader = scn.GetPower(scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("cody"));
        assertEquals(power, scn.GetPower(scn.GetDSCard("grievous")));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("cody"));
        assertEquals(power - 1, scn.GetPower(scn.GetDSCard("grievous")));
        assertEquals(defense - 1, scn.GetDefense(scn.GetDSCard("grievous")));
        assertEquals(vader, scn.GetPower(scn.GetDSCard("vader")));
    }

    private VirtualTableScenario DestinyDrawn(String... friends) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("cody"), scn.GetLSCard("obiwan"), scn.GetDSCard("vader"));
        for (String friend : friends) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard(friend));
        scn.EnsureDSForcePile(3);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.SkipToPowerSegment();
        scn.PrepareDSDestiny(5);
        scn.PrepareLSDestiny(5);
        for (int i = 0; i < 12 && !scn.LSDecisionAvailable("destiny - Optional"); i++) {
            if (Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("cody"), "Cancel")) return scn;
            Step(scn);
        }
        return scn;
    }

    @Test
    public void CommanderCodyWithRexOrTwoClonesMayCancelOneJustDrawnBattleDestiny() {
        for (String[] friends : new String[][]{{"rex"}, {"fives", "oddball"}}) {
            var scn = DestinyDrawn(friends);
            assertTrue(Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("cody"), "Cancel"));
            scn.LSUseCardAction(scn.GetLSCard("cody"), "Cancel");
            for (int i = 0; i < 30 && !scn.IsReachedDamageSegment(); i++) {
                assertFalse(Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("cody"), "Cancel"));
                Step(scn);
            }
            assertEquals(0, scn.GetDSTotalDestiny());
        }
    }

    @Test
    public void CommanderCodyWithOneOtherCloneMayNotCancelBattleDestiny() {
        assertFalse(Offered(DestinyDrawn("fives"), VirtualTableScenario.LS, DestinyDrawn("fives").GetLSCard("cody"), "Cancel"));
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
        else if (prompt.startsWith("Choose card to put on Lost Pile") || prompt.startsWith("Choose card to be lost")) scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (scn.GetAwaitingDecisionParams(decider).containsKey("results")) scn.PlayerDecided(decider, "0");
        else scn.PlayerPass(decider);
    }

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }
}
