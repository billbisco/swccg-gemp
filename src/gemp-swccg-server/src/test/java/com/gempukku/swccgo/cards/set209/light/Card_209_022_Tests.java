package com.gempukku.swccgo.cards.set209.light;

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

public class Card_209_022_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rescue", "209_22");
                    put("corvette", "1_140"); // Corellian Corvette
                    put("leia", "1_17"); // Leia Organa (ability 4)
                    put("son", "4_1"); // Son Of Skywalker (ability 5)
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("dantooine", "1_282");
                    put("destroyer", "1_302");
                    put("corridor", "5_171"); // Cloud City: Lower Corridor
                    put("vader", "1_168");
                    put("saber", "1_324"); // Vader's Lightsaber
                    put("closeCall", "4_138");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void RescueInTheCloudsStatsAreCorrect() {
        /**
         * Title: Rescue In The Clouds
         * Side: Light
         * Type: Interrupt
         * Subtype: USED_OR_LOST
         * Uniqueness: UNIQUE
         * Destiny: 5
         * Icons: Interrupt, Cloud City, Virtual Set 9
         * Set: Virtual Set 9
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("rescue").getBlueprint();

        assertEquals("Rescue In The Clouds", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.SET_9, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.CLOUD_CITY);
            add(Icon.VIRTUAL_SET_9);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("corridor"));
        scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
        scn.MoveCardsToLSHand(scn.GetLSCard("rescue"));
        return scn;
    }

    private int TotalDestinyAt(String location, String light, String dark, boolean play) {
        var scn = Start();
        var at = location == null ? scn.GetDSStartingLocation() : scn.GetDSCard(location);
        scn.MoveCardsToLocation(at, scn.GetLSCard(light), scn.GetDSCard(dark));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(at);
        assertEquals(play || location != null, scn.LSCardPlayAvailable(scn.GetLSCard("rescue"), "Draw battle destiny"));
        if (play) {
            scn.LSPlayCard(scn.GetLSCard("rescue"), "Draw battle destiny");
            scn.PassAllResponses();
            assertInZone(Zone.USED_PILE, scn.GetLSCard("rescue"));
        }
        for (int i = 0; i < 60 && !scn.IsReachedDamageSegment(); i++) {
            if (scn.GetDecidingPlayer().equals(VirtualTableScenario.LS)) scn.PrepareLSDestiny(3);
            Step(scn);
        }
        return scn.GetLSTotalDestiny();
    }

    @Test
    public void RescueInTheCloudsDrawsOneBattleDestinyIfUnableToOtherwiseAtSystemOrBespinLocation() {
        //test1: a system; test2: a Cloud City site; test3: nothing without it; test4: one, not two, when able to draw already
        assertEquals(3, TotalDestinyAt("dantooine", "corvette", "destroyer", true)); //test1
        assertEquals(3, TotalDestinyAt("corridor", "trooper", "vader", true)); //test2
        assertEquals(0, TotalDestinyAt("corridor", "trooper", "vader", false)); //test3
        assertEquals(3, TotalDestinyAt("corridor", "leia", "vader", true)); //test4
    }

    @Test
    public void RescueInTheCloudsDoesNotDrawBattleDestinyAtOtherSites() {
        assertEquals(0, TotalDestinyAt(null, "trooper", "vader", false));
    }

    private boolean MayCancelWeaponDestiny(String location, String target) {
        var scn = Start();
        var at = location == null ? scn.GetDSStartingLocation() : scn.GetDSCard(location);
        scn.MoveCardsToLocation(at, scn.GetLSCard(target), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("saber"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(at);
        scn.PrepareDSDestiny(0);
        scn.PrepareDSDestiny(5);
        scn.DSUseCardAction(scn.GetDSCard("saber"), "Fire");
        scn.DSChooseCard(scn.GetLSCard(target));
        for (int i = 0; i < 40 && !scn.AwaitingLSWeaponsSegmentActions(); i++) {
            if (Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("rescue"), "Cancel destiny")) {
                scn.LSPlayCard(scn.GetLSCard("rescue"), "Cancel destiny");
                for (int j = 0; j < 40 && !scn.AwaitingLSWeaponsSegmentActions(); j++) Step(scn);
                assertFalse(scn.GetLSCard(target).isHit()); //just the 0 is left
                assertInZone(Zone.USED_PILE, scn.GetLSCard("rescue"));
                return true;
            }
            Step(scn);
        }
        return false;
    }

    @Test
    public void RescueInTheCloudsCancelsDestinyTargetingYourCharacterOfAbilityLessThanFive() {
        //test1: ability 4 at a Cloud City site; test2: ability 5; test3: another site
        assertTrue(MayCancelWeaponDestiny("corridor", "leia")); //test1
        assertFalse(MayCancelWeaponDestiny("corridor", "son")); //test2
        assertFalse(MayCancelWeaponDestiny(null, "leia")); //test3
    }

    @Test
    public void RescueInTheCloudsCancelsCloseCall() {
        var scn = Start();
        scn.MoveCardsToDSHand(scn.GetDSCard("closeCall"));
        scn.MoveCardsToTopOfLSUsedPile(scn.GetLSCard("trooper"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.LSActivateForceCheat(2);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPlayCard(scn.GetDSCard("closeCall"));
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("rescue"), "Cancel");
        scn.LSPlayCard(scn.GetLSCard("rescue"), "Cancel");
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("rescue"));
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("closeCall"));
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
