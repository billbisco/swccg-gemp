package com.gempukku.swccgo.cards.set6.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_6_045_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("vul", "6_45"); // Vul Tazaene
                    put("corvette", "1_140"); // Corellian Corvette
                    put("xwing", "1_146");
                    put("xwing2", "1_146");
                    put("tibrin", "6_87"); // Tibrin
                }},
                new HashMap<>() {{
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                    put("vader", "1_168");
                    put("battery", "1_323"); // Turbolaser Battery
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void VulTazaeneStatsAreCorrect() {
        /**
         * Title: Vul Tazaene
         * Side: Light
         * Type: Alien
         * Uniqueness: UNIQUE
         * Destiny: 2
         * Deploy: 2
         * Power: 2
         * Ability: 2
         * Forfeit: 2
         * Icons: Alien, Jabbas Palace, Pilot
         * Persona: Vul
         * Set: Jabba's Palace
         * Lore: Security officer from Kiffex searching for the Tonnika sisters. In love with one of them, he's not sure which.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("vul").getBlueprint();

        assertEquals("Vul Tazaene", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        assertEquals("Security officer from Kiffex searching for the Tonnika sisters. In love with one of them, he's not sure which.", card.getLore());
        assertTrue(card.hasPersona(Persona.VUL));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.JABBAS_PALACE);
            add(Icon.PILOT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void VulTazaeneMayAddTwoToDestinyOfTwoOnlyTwiceDuringBattle() {
        //three destinies of 2: a weapon destiny and a battle destiny of each player
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("tibrin"));
        scn.MoveCardsToLocation(scn.GetLSCard("tibrin"), scn.GetLSCard("corvette"), scn.GetLSCard("xwing"), scn.GetLSCard("xwing2"), scn.GetDSCard("destroyer"));
        scn.BoardAsPilot(scn.GetLSCard("corvette"), scn.GetLSCard("vul"));
        scn.BoardAsPilot(scn.GetDSCard("destroyer"), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetDSCard("destroyer"), scn.GetDSCard("battery"));
        scn.EnsureDSForcePile(8);
        scn.EnsureLSForcePile(8);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetLSCard("tibrin"));
        for (int i = 0; i < 4; i++) {
            scn.PrepareDSDestiny(2);
            scn.PrepareLSDestiny(2);
        }
        scn.DSUseCardAction(scn.GetDSCard("battery"));
        scn.DSChooseCard(scn.GetLSCard("xwing2"));
        int offers = 0;
        for (int i = 0; i < 120 && !scn.IsReachedDamageSegment(); i++) {
            if (Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("vul"), "Add 2")) {
                offers++;
                scn.LSUseCardAction(scn.GetLSCard("vul"), "Add 2");
            } else Step(scn);
        }
        assertTrue(scn.IsReachedDamageSegment());
        assertEquals(2, offers);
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
