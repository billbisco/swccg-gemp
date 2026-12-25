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
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_200_034_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("blaster", "200_34");
                    put("han", "1_11");
                    put("luke", "1_19");
                    put("obiwan", "1_21"); // Obi-Wan Kenobi (a Jedi)
                    put("gun1", "1_152");
                    put("gun2", "1_152");
                    put("saber", "1_155"); // Jedi Lightsaber
                    put("yutani", "200_4"); // Captain Yutani With Blaster Cannon ([Permanent Weapon])
                    put("artillery", "12_66"); // Rebel Artillery
                    put("dunes", "1_130");
                }},
                new HashMap<>() {{
                    put("eweb", "3_159"); // E-web Blaster
                    put("vader", "1_168");
                    put("levitation", "5_160"); // Weapon Levitation
                    put("alter", "1_234");
                    put("core", "1_283"); // Death Star: Central Core
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void AGoodBlasterAtYourSideStatsAreCorrect() {
        /**
         * Title: A Good Blaster At Your Side
         * Side: Light
         * Type: Effect
         * Subtype: NORMAL
         * Uniqueness: UNIQUE
         * Destiny: 3
         * Icons: Effect, A New Hope, Virtual Set 0
         * Set: Virtual Set 0
         * Lore: 'I've been looking forward to this for a long time.' 'Yes, I'll bet you have.' Han abruptly ended his conversation with Greedo and flipped Wuher a credit to pay for the cleanup.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("blaster").getBlueprint();

        assertEquals("A Good Blaster At Your Side", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals("'I've been looking forward to this for a long time.' 'Yes, I'll bet you have.' Han abruptly ended his conversation with Greedo and flipped Wuher a credit to pay for the cleanup.", card.getLore());
        assertEquals(ExpansionSet.SET_0, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.A_NEW_HOPE);
            add(Icon.VIRTUAL_SET_0);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario StartWithEffect() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("blaster"));
        scn.MoveLocationToTable(scn.GetLSCard("dunes"));
        scn.MoveLocationToTable(scn.GetDSCard("core"));
        return scn;
    }

    private boolean WeaponMayBeStolen(String carrier, String weapon) {
        var scn = StartWithEffect();
        scn.MoveCardsToLocation(scn.GetLSCard("dunes"), scn.GetLSCard(carrier), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetLSCard(carrier), scn.GetLSCard(weapon));
        scn.MoveCardsToDSHand(scn.GetDSCard("levitation"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetLSCard("dunes"));
        for (int i = 0; i < 6 && !scn.AwaitingDSWeaponsSegmentActions(); i++) {
            if (Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("levitation"), "teal")) return true;
            Step(scn);
        }
        return false;
    }

    @Test
    public void AGoodBlasterAtYourSideStopsStealingNonLightsaberWeaponsOfNonJedi() {
        assertFalse(WeaponMayBeStolen("han", "gun1"));
        assertTrue(WeaponMayBeStolen("luke", "saber"));
        assertTrue(WeaponMayBeStolen("obiwan", "gun1"));
    }

    private int Loss(VirtualTableScenario scn) {
        var effect = scn.GetLSCard("blaster");
        scn.SkipToLSTurn(Phase.CONTROL);
        int lost = scn.GetDSLostPileCount();
        StepTo(scn, VirtualTableScenario.LS, Phase.DEPLOY);
        assertFalse(scn.LSCardActionAvailable(effect, "Make opponent lose"));
        return scn.GetDSLostPileCount() - lost;
    }

    @Test
    public void AGoodBlasterAtYourSideMakesOpponentLoseForceForEachSiteYouControlWithBlaster() {
        //test1: two battleground sites; test2: a [Permanent Weapon] or a lightsaber does not count
        //test3: a non-battleground site does not count; test4: neither does a site you only occupy
        var scn = StartWithEffect();
        scn.MoveCardsToLocation(scn.GetLSCard("dunes"), scn.GetLSCard("han"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("obiwan"));
        scn.AttachCardsTo(scn.GetLSCard("han"), scn.GetLSCard("gun1"));
        scn.AttachCardsTo(scn.GetLSCard("obiwan"), scn.GetLSCard("gun2"));
        assertEquals(2, Loss(scn)); //test1
        scn = StartWithEffect();
        scn.MoveCardsToLocation(scn.GetLSCard("dunes"), scn.GetLSCard("yutani"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("saber"));
        assertEquals(0, Loss(scn)); //test2
        scn = StartWithEffect();
        scn.MoveCardsToLocation(scn.GetDSCard("core"), scn.GetLSCard("han"));
        scn.AttachCardsTo(scn.GetLSCard("han"), scn.GetLSCard("gun1"));
        assertEquals(0, Loss(scn)); //test3
        scn = StartWithEffect();
        scn.MoveCardsToLocation(scn.GetLSCard("dunes"), scn.GetLSCard("han"), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetLSCard("han"), scn.GetLSCard("gun1"));
        assertEquals(0, Loss(scn)); //test4
    }

    @Test
    public void AGoodBlasterAtYourSideLossMayBeCausedOnceDuringControlPhase() {
        var scn = StartWithEffect();
        var effect = scn.GetLSCard("blaster");
        scn.MoveCardsToLocation(scn.GetLSCard("dunes"), scn.GetLSCard("han"));
        scn.AttachCardsTo(scn.GetLSCard("han"), scn.GetLSCard("gun1"));
        scn.SkipToLSTurn(Phase.CONTROL);
        int lost = scn.GetDSLostPileCount();
        scn.LSUseCardAction(effect, "Make opponent lose 1 Force");
        scn.PassAllResponses();
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(effect, "Make opponent lose"));
        StepTo(scn, VirtualTableScenario.LS, Phase.DEPLOY);
        assertEquals(lost + 1, scn.GetDSLostPileCount());
    }

    @Test
    public void AGoodBlasterAtYourSideMakesRebelArtilleryLostInterrupt() {
        for (boolean withEffect : new boolean[]{true, false}) {
            var scn = StartWithEffect();
            if (!withEffect) scn.MoveOutOfPlay(scn.GetLSCard("blaster"));
            scn.MoveCardsToLocation(scn.GetLSCard("dunes"), scn.GetLSCard("han"));
            scn.AttachCardsTo(scn.GetLSCard("han"), scn.GetLSCard("gun1"));
            scn.MoveCardsToLSHand(scn.GetLSCard("artillery"));
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.LSPlayCard(scn.GetLSCard("artillery"));
            for (int i = 0; i < 40 && !scn.AwaitingDSControlPhaseActions(); i++) Step(scn);
            assertInZone(withEffect ? Zone.LOST_PILE : Zone.USED_PILE, scn.GetLSCard("artillery"));
        }
    }

    @Test
    public void AGoodBlasterAtYourSideIsImmuneToAlter() {
        var scn = StartWithEffect();
        scn.MoveCardsToLocation(scn.GetLSCard("dunes"), scn.GetDSCard("vader"));
        scn.MoveCardsToDSHand(scn.GetDSCard("alter"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("alter")));
    }

    private void StepTo(VirtualTableScenario scn, String player, Phase phase) {
        for (int i = 0; i < 300 && !(scn.GetCurrentPlayer().equals(player) && scn.GetCurrentPhase() == phase
                && player.equals(scn.GetDecidingPlayer()) && scn.DecisionAvailable(player, " action or Pass")); i++) Step(scn);
        assertEquals(player, scn.GetCurrentPlayer());
        assertEquals(phase, scn.GetCurrentPhase());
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

    @Test
    public void AGoodBlasterAtYourSideDoesNotCountOpponentsBlasterAtSiteYouControl() {
        //test1: opponent's artillery blaster with nobody to fire it; test2: your own blaster at the same site
        var scn = StartWithEffect();
        scn.MoveCardsToLocation(scn.GetLSCard("dunes"), scn.GetLSCard("han"), scn.GetDSCard("eweb"));
        assertEquals(0, Loss(scn)); //test1
        scn = StartWithEffect();
        scn.MoveCardsToLocation(scn.GetLSCard("dunes"), scn.GetLSCard("han"));
        scn.AttachCardsTo(scn.GetLSCard("han"), scn.GetLSCard("gun1"));
        assertEquals(1, Loss(scn)); //test2
    }
}
