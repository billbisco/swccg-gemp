package com.gempukku.swccgo.cards.set207.dark;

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

public class Card_207_020_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("spy", "3_11"); // Jeroen Webb (spy)
                    put("han", "5_1"); // Captain Han Solo (cancels a destiny)
                    put("shmi", "11_12"); // Shmi Skywalker (subtracts from battle destiny)
                    put("xwing", "1_146");
                    put("luke", "1_19");
                    put("tibrin", "6_87"); // Tibrin
                }},
                new HashMap<>() {{
                    put("krennic", "207_20");
                    put("vader", "1_168");
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                    put("storm", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void DirectorOrsonKrennicStatsAreCorrect() {
        /**
         * Title: Director Orson Krennic
         * Side: Dark
         * Type: Imperial
         * Uniqueness: UNIQUE
         * Destiny: 2
         * Deploy: 3
         * Power: 3
         * Ability: 3
         * Forfeit: 5
         * Icons: Imperial, Pilot, Warrior, Virtual Set 7
         * Keywords: Commander, Leader
         * Persona: Krennic
         * Set: Virtual Set 7
         * Lore: Commander. Leader.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("krennic").getBlueprint();

        assertEquals("Director Orson Krennic", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals("Commander. Leader.", card.getLore());
        assertTrue(card.hasPersona(Persona.KRENNIC));
        assertEquals(ExpansionSet.SET_7, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_7);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.COMMANDER);
            add(Keyword.LEADER);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void DirectorOrsonKrennicAddsTwoToPowerOfAnythingHePilots() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("tibrin"));
        scn.MoveCardsToLocation(scn.GetLSCard("tibrin"), scn.GetDSCard("destroyer"));
        int power = scn.GetPower(scn.GetDSCard("destroyer"));
        scn.BoardAsPilot(scn.GetDSCard("destroyer"), scn.GetDSCard("krennic"));
        assertEquals(power + 2, scn.GetPower(scn.GetDSCard("destroyer")));
    }

    private VirtualTableScenario WithSpy(boolean undercover, boolean here) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("krennic"));
        scn.MoveCardsToLocation(here ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation(), scn.GetLSCard("spy"));
        if (undercover) scn.MakeCardGoUndercover(scn.GetLSCard("spy"));
        scn.SkipToPhase(Phase.CONTROL);
        return scn;
    }

    private int ForceLost(VirtualTableScenario scn) {
        int before = scn.GetLSLifeForceRemaining();
        for (int i = 0; i < 30 && !scn.AwaitingDSDeployPhaseActions(); i++) Step(scn);
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        return before - scn.GetLSLifeForceRemaining();
    }

    @Test
    public void DirectorOrsonKrennicMakesOpponentLoseTwoForceDuringYourControlPhaseIfWithUndercoverSpy() {
        //test1: 2 Force; test2: once
        var scn = WithSpy(true, true);
        scn.DSUseCardAction(scn.GetDSCard("krennic"), "lose 2 Force");
        for (int i = 0; i < 10 && !scn.AwaitingDSControlPhaseActions(); i++) {
            Step(scn);
            if (scn.AwaitingLSControlPhaseActions()) scn.LSPass();
        }
        assertEquals(2, scn.GetLSLostPileCount()); //test1
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("krennic"), "lose 2 Force")); //test2
        assertEquals(0, ForceLost(scn));
    }

    @Test
    public void DirectorOrsonKrennicForceLossHappensAtEndOfControlPhaseIfNotDoneEarlier() {
        assertEquals(2, ForceLost(WithSpy(true, true)));
    }

    @Test
    public void DirectorOrsonKrennicCausesNoLossWithoutUndercoverSpyHere() {
        for (boolean undercover : new boolean[]{true, false}) {
            var scn = WithSpy(undercover, !undercover);
            assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("krennic"), "lose 2 Force"));
            assertEquals(0, ForceLost(scn));
        }
    }

    private VirtualTableScenario BattleDestinyDrawn(String companion, String opponent) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetDSCard(companion), scn.GetLSCard(opponent), scn.GetLSCard("luke"));
        scn.EnsureDSForcePile(4);
        scn.EnsureLSForcePile(4);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.SkipToPowerSegment();
        scn.PrepareDSDestiny(4);
        scn.DSChooseYes();
        for (int i = 0; i < 12 && !Offered(scn, VirtualTableScenario.LS, scn.GetLSCard(opponent), "Cancel") && scn.GetDSTotalDestiny() == 0; i++) Step(scn);
        return scn;
    }

    @Test
    public void DirectorOrsonKrennicAtSiteStopsOpponentFromCancelingYourBattleDestinyDraws() {
        var scn = BattleDestinyDrawn("storm", "han");
        assertTrue(Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("han"), "Cancel"));
        scn = BattleDestinyDrawn("krennic", "han");
        assertFalse(Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("han"), "Cancel"));
        assertEquals(5, scn.GetDSTotalDestiny());
    }

    @Test
    public void DirectorOrsonKrennicAtSiteStopsOpponentFromModifyingYourBattleDestinyDraws() {
        //Vader adds 1 to your own draws in both battles
        assertEquals(4, BattleDestinyDrawn("storm", "shmi").GetDSTotalDestiny());
        assertEquals(5, BattleDestinyDrawn("krennic", "shmi").GetDSTotalDestiny());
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
        else if (prompt.startsWith("Choose card to p")) scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (scn.GetAwaitingDecisionParams(decider).containsKey("results")) scn.PlayerDecided(decider, "0");
        else scn.PlayerPass(decider);
    }

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }
}
