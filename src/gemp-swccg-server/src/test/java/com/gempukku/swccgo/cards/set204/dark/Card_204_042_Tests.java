package com.gempukku.swccgo.cards.set204.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_204_042_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("han", "1_11");
                    put("blaster", "1_152");
                    put("luke", "1_19");
                    put("saber", "3_71");
                    put("sorry", "2_57");
                    put("nabrun", "1_97");
                }},
                new HashMap<>() {{
                    put("greedo", "204_42");
                    put("ponda", "1_190");
                    put("storm", "1_194");
                    put("vader", "1_168");
                    put("vadersaber", "1_324");
                    put("cantina", "1_290");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void GreedoStatsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("greedo").getBlueprint();

        assertEquals("Greedo", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(ExpansionSet.SET_4, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals(Species.RODIAN, card.getSpecies());
        assertEquals("Male Rodian bounty hunter. Sent by Jabba to capture Han. Arrogant, overconfident and not too bright. Trained by bounty hunters Nataz and Goa, who betrayed him to Thuku.", card.getLore());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.WARRIOR);
            add(Icon.A_NEW_HOPE);
            add(Icon.VIRTUAL_SET_4);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BOUNTY_HUNTER);
        }});
    }

    private VirtualTableScenario Table(String... dark) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("cantina"));
        for (String card : dark) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard(card));
        return scn;
    }

    private VirtualTableScenario LSBattle(String handCard) {
        var scn = Table("storm");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        scn.MoveCardsToDSHand(scn.GetDSCard(handCard));
        scn.EnsureDSForcePile(5);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(scn.GetDSStartingLocation());
        for (int i = 0; i < 30 && !scn.AwaitingLSWeaponsSegmentActions() && !Offered(scn, VirtualTableScenario.DS, scn.GetDSCard(handCard), "react"); i++) Step(scn);
        return scn;
    }

    @Test
    public void GreedoMayDeployAsAReact() {
        //test1: he joins the battle; test2: another alien may not
        var scn = LSBattle("greedo");
        scn.DSUseCardAction(scn.GetDSCard("greedo"), "react");
        for (int i = 0; i < 30 && !scn.AwaitingLSWeaponsSegmentActions(); i++) {
            if (mayChoose(scn, VirtualTableScenario.DS, scn.GetDSStartingLocation())) scn.DSChooseCard(scn.GetDSStartingLocation());
            else Step(scn);
        }
        assertTrue(scn.IsParticipatingInBattle(scn.GetDSCard("greedo"))); //test1
        scn = LSBattle("ponda");
        assertTrue(scn.AwaitingLSWeaponsSegmentActions()); //test2
        assertEquals(Zone.HAND, scn.GetDSCard("ponda").getZone());
    }

    private VirtualTableScenario LightsaberBattle(boolean greedoHere, int force) {
        var scn = Table("vader");
        scn.MoveCardsToLocation(greedoHere ? scn.GetDSStartingLocation() : scn.GetDSCard("cantina"), scn.GetDSCard("greedo"));
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("vadersaber"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetLSCard("han"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("saber"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.EnsureLSForcePile(force);
        scn.DrainLSForcePileTo(force);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        for (int i = 0; i < 20 && !scn.AwaitingDSWeaponsSegmentActions(); i++) Step(scn);
        return scn;
    }

    @Test
    public void GreedoMakesOpponentUseOneForceToFireAWeaponAtSameSite() {
        //test1: 1 Force for a lightsaber that fires for free; test2: not without Force; test3: free while Greedo is at another site
        var scn = LightsaberBattle(true, 3);
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("saber"), "Fire");
        scn.LSUseCardAction(scn.GetLSCard("saber"), "Fire");
        scn.LSChooseCard(scn.GetDSCard("vader"));
        Settle(scn);
        assertEquals(3 - 1, scn.GetLSForcePileCount()); //test1
        scn = LightsaberBattle(true, 0);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("saber"), "Fire")); //test2
        scn = LightsaberBattle(false, 0);
        scn.DSPass();
        assertTrue(scn.LSCardActionAvailable(scn.GetLSCard("saber"), "Fire")); //test3
    }

    @Test
    public void GreedoDoesNotMakeYouUseForceToFireYourWeapons() {
        var scn = LightsaberBattle(true, 0);
        int before = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("vadersaber"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("luke"));
        Settle(scn);
        assertEquals(before, scn.GetDSForcePileCount());
    }

    private VirtualTableScenario SorryAboutTheMess(boolean greedoHere) {
        var scn = Table("storm");
        scn.MoveCardsToLocation(greedoHere ? scn.GetDSStartingLocation() : scn.GetDSCard("cantina"), scn.GetDSCard("greedo"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("han"));
        scn.AttachCardsTo(scn.GetLSCard("han"), scn.GetLSCard("blaster"));
        scn.MoveCardsToLSHand(scn.GetLSCard("sorry"));
        scn.EnsureLSForcePile(5);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.PrepareLSDestiny(6);
        scn.LSPlayCard(scn.GetLSCard("sorry"));
        scn.LSChooseCard(scn.GetLSCard("blaster"));
        Settle(scn);
        return scn;
    }

    @Test
    public void GreedoMustBeTargetedByWeaponsFiredUsingSorryAboutTheMess() {
        //test1: Greedo is shot without a choice, the stormtrooper is safe; test2: if he is not there, the stormtrooper is shot
        var scn = SorryAboutTheMess(true);
        assertEquals(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("greedo").getZone()); //test1
        assertEquals(Zone.AT_LOCATION, scn.GetDSCard("storm").getZone());
        scn = SorryAboutTheMess(false);
        assertEquals(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("storm").getZone()); //test2
    }

    private VirtualTableScenario NabrunLeids(boolean fromGreedo) {
        var scn = Table("greedo");
        scn.MoveCardsToLocation(fromGreedo ? scn.GetDSStartingLocation() : scn.GetDSCard("cantina"), scn.GetLSCard("luke"));
        scn.MoveCardsToLSHand(scn.GetLSCard("nabrun"));
        scn.EnsureLSForcePile(5);
        scn.SkipToLSTurn(Phase.CONTROL);
        return scn;
    }

    @Test
    public void GreedoKeepsNabrunLeidsFromTransportingCharactersToOrFromHere() {
        //test1: not from here; test2: not to here, but to another site
        var scn = NabrunLeids(true);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("nabrun"))); //test1
        scn = NabrunLeids(false);
        scn.LSPlayCard(scn.GetLSCard("nabrun"));
        scn.LSChooseCard(scn.GetDSCard("cantina"));
        assertTrue(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSStartingLocation())); //test2
        assertFalse(mayChoose(scn, VirtualTableScenario.LS, scn.GetDSStartingLocation()));
    }

    private void Settle(VirtualTableScenario scn) {
        for (int i = 0; i < 60 && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("ction or Pass")
                && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("segment action"); i++) Step(scn);
    }

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }

    private void PassUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        for (int i = 0; i < 100 && !Offered(scn, player, card, text); i++) {
            Step(scn);
        }
        assertTrue(Offered(scn, player, card, text));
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
        else if (scn.GetAwaitingDecisionParams(decider).containsKey("cardId") && scn.GetAwaitingDecisionParams(decider).containsKey("min")
                && !scn.GetADParam(decider, "min")[0].equals("0")) {
            var selectable = scn.GetAwaitingDecisionParams(decider).get("selectable");
            int first = selectable == null ? 0 : List.of(selectable).indexOf("true");
            scn.PlayerDecided(decider, scn.GetADParam(decider, "cardId")[first]);
        } else scn.PlayerPass(decider);
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }
}
