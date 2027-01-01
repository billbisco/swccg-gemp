package com.gempukku.swccgo.cards.set216.light;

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

public class Card_216_044_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("fun", "216_44");
                    put("naboo", "12_90"); // Naboo Defense Fighter ([Republic] starfighter)
                    put("corvette", "1115_26"); // Republic Corvette ([Republic] capital starship)
                    put("xwing", "1_146"); // X-wing (not [Republic])
                    put("elsewhere", "12_90"); // Naboo Defense Fighter
                    put("obiwan", "15_9");
                    put("anakin", "200_2"); // Anakin Skywalker, Padawan Learner
                    put("luke", "1_19");
                    put("gun", "1_152"); // Blaster
                }},
                new HashMap<>() {{
                    put("tie", "1_304");
                    put("dantooine", "1_282"); // Dantooine
                    put("tatooine", "1_289");
                    put("vader", "1_168");
                    put("storm", "1_194");
                    put("rifle", "200_141"); // Blaster Rifle (V)
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void ThisIsWhereTheFunBeginsStatsAreCorrect() {
        /**
         * Title: This Is Where The Fun Begins
         * Side: Light
         * Type: Interrupt
         * Subtype: USED
         * Uniqueness: UNIQUE
         * Destiny: 4
         * Icons: Interrupt, Episode I, Virtual Set 16
         * Set: Virtual Set 16
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("fun").getBlueprint();

        assertEquals("This Is Where The Fun Begins", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.SET_16, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.EPISODE_I);
            add(Icon.VIRTUAL_SET_16);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario SpaceBattle(String... light) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToLSHand(scn.GetLSCard("fun"));
        scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), scn.GetDSCard("tie"));
        for (String name : light) scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), scn.GetLSCard(name));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetLSCard("elsewhere"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSCard("dantooine"));
        for (int i = 0; i < 4 && !scn.LSDecisionAvailable("initiated"); i++) Step(scn);
        return scn;
    }

    @Test
    public void ThisIsWhereTheFunBeginsMakesYourRepublicStarfightersPresentPowerPlusOneAndImmune() {
        //test1: each [Republic] starfighter present; test2: not another starship or starfighter; test3: for remainder of turn
        var scn = SpaceBattle("naboo", "corvette", "xwing");
        int corvette = scn.GetPower(scn.GetLSCard("corvette"));
        int xwing = scn.GetPower(scn.GetLSCard("xwing"));
        scn.LSPlayCard(scn.GetLSCard("fun"), "power");
        scn.PassAllResponses();
        assertEquals(3, scn.GetPower(scn.GetLSCard("naboo"))); //test1
        assertTrue(scn.game().getModifiersQuerying().hasAnyImmunityToAttrition(scn.gameState(), scn.GetLSCard("naboo")));
        assertEquals(corvette, scn.GetPower(scn.GetLSCard("corvette"))); //test2
        assertEquals(xwing, scn.GetPower(scn.GetLSCard("xwing")));
        assertEquals(2, scn.GetPower(scn.GetLSCard("elsewhere")));
        assertFalse(scn.game().getModifiersQuerying().hasAnyImmunityToAttrition(scn.gameState(), scn.GetLSCard("xwing")));
        assertInZone(Zone.USED_PILE, scn.GetLSCard("fun"));
        for (int i = 0; i < 80 && scn.GetCurrentPlayer().equals(VirtualTableScenario.DS); i++) Step(scn);
        assertEquals(2, scn.GetPower(scn.GetLSCard("elsewhere")));
        assertFalse(scn.game().getModifiersQuerying().hasAnyImmunityToAttrition(scn.gameState(), scn.GetLSCard("naboo"))); //test3
    }

    @Test
    public void ThisIsWhereTheFunBeginsNeedsRepublicStarfighterInBattle() {
        var scn = SpaceBattle("xwing", "corvette");
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("fun")));
    }

    private VirtualTableScenario WeaponDestiny(boolean darkFires, String... light) {
        var scn = Start();
        scn.MoveCardsToLSHand(scn.GetLSCard("fun"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("storm"), scn.GetDSCard("vader"));
        for (String name : light) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard(name));
        scn.AttachCardsTo(scn.GetDSCard("storm"), scn.GetDSCard("rifle"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("gun"));
        scn.EnsureLSForcePile(4);
        scn.EnsureDSForcePile(4);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        if (darkFires) {
            scn.PrepareDSDestiny(6);
            scn.DSUseCardAction(scn.GetDSCard("rifle"), "Fire");
            scn.DSChooseCard(scn.GetLSCard("luke"));
        } else {
            scn.DSPass();
            scn.PrepareLSDestiny(6);
            scn.LSUseCardAction(scn.GetLSCard("gun"), "Fire");
            scn.LSChooseCard(scn.GetDSCard("storm"));
        }
        for (int i = 0; i < 12 && !scn.DecisionAvailable(VirtualTableScenario.LS, "Just drew") && !scn.DecisionAvailable(VirtualTableScenario.LS, "DESTINY_DRAWN"); i++) Step(scn);
        assertTrue(scn.DecisionAvailable(VirtualTableScenario.LS, "Just drew") || scn.DecisionAvailable(VirtualTableScenario.LS, "DESTINY_DRAWN"));
        return scn;
    }

    @Test
    public void ThisIsWhereTheFunBeginsCancelsOpponentsDestinyIfAnakinAndObiWanInBattleTogether() {
        var scn = WeaponDestiny(true, "luke", "obiwan", "anakin");
        scn.LSPlayCard(scn.GetLSCard("fun"), "Cancel destiny");
        for (int i = 0; i < 12 && !scn.AwaitingLSWeaponsSegmentActions(); i++) Step(scn);
        assertFalse(scn.GetLSCard("luke").isHit());
        assertInZone(Zone.USED_PILE, scn.GetLSCard("fun"));
    }

    @Test
    public void ThisIsWhereTheFunBeginsDoesNotCancelYourOwnDestiny() {
        var scn = WeaponDestiny(false, "luke", "obiwan", "anakin");
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("fun")));
    }

    @Test
    public void ThisIsWhereTheFunBeginsNeedsBothAnakinAndObiWanInBattle() {
        var scn = WeaponDestiny(true, "luke", "obiwan");
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("fun")));
        scn = WeaponDestiny(true, "luke", "anakin");
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("fun")));
    }

    @Test
    public void ThisIsWhereTheFunBeginsDoesNotCancelBattleDestiny() {
        var scn = Start();
        scn.MoveCardsToLSHand(scn.GetLSCard("fun"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetLSCard("obiwan"), scn.GetLSCard("anakin"));
        scn.EnsureDSForcePile(4);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.SkipToPowerSegment();
        boolean drawn = false;
        for (int i = 0; i < 40 && !scn.IsReachedDamageSegment(); i++) {
            drawn |= scn.GetDSTotalDestiny() > 0 || scn.DecisionAvailable(VirtualTableScenario.LS, "Just drew battle destiny");
            assertFalse(Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("fun"), ""));
            Step(scn);
        }
        assertTrue(drawn);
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
