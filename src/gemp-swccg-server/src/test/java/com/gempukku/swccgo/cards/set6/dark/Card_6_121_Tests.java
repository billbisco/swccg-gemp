package com.gempukku.swccgo.cards.set6.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_6_121_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("ben", "15_9"); // Old Ben Kenobi
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("yees", "6_121"); // Ree-Yees
                    put("tarkin", "200_82"); // Grand Moff Tarkin (may add one battle destiny)
                    put("motti", "1_164"); // Admiral Motti
                    put("collaboration", "1_239"); // Dark Collaboration (adds two battle destiny)
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void ReeYeesStatsAreCorrect() {
        /**
         * Title: Ree-Yees
         * Side: Dark
         * Type: Alien
         * Uniqueness: UNIQUE
         * Destiny: 3
         * Deploy: 3
         * Power: 3
         * Ability: 3
         * Forfeit: 3
         * Icons: Alien, Jabbas Palace, Warrior
         * Keywords: Smuggler, Bounty Hunter
         * Species: Gran
         * Set: Jabba's Palace
         * Lore: Gran convicted of murder. Exiled from his homeworld. Smuggler and bounty hunter. Slowly going insane. Fond of making things explode. Plotting to kill Jabba.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("yees").getBlueprint();

        assertEquals("Ree-Yees", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals("Gran convicted of murder. Exiled from his homeworld. Smuggler and bounty hunter. Slowly going insane. Fond of making things explode. Plotting to kill Jabba.", card.getLore());
        assertEquals(Species.GRAN, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.JABBAS_PALACE);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SMUGGLER);
            add(Keyword.BOUNTY_HUNTER);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void ReeYeesMayAddThreeToBattleDestinyOfThreeOnlyThricePerBattle() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("yees"), scn.GetDSCard("tarkin"), scn.GetDSCard("motti"), scn.GetLSCard("ben"), scn.GetLSCard("luke"));
        scn.MoveCardsToDSHand(scn.GetDSCard("collaboration"));
        scn.EnsureDSForcePile(14);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.DSPlayCard(scn.GetDSCard("collaboration"));
        scn.PassAllResponses();
        scn.LSPass();
        scn.DSUseCardAction(scn.GetDSCard("tarkin"), "Add one battle destiny");
        scn.PassAllResponses();
        assertEquals(4, scn.GetDSBattleDestinyCount());
        scn.LSPass();
        scn.DSPass();
        scn.LSPass();
        scn.PassResponses("BEFORE_BATTLE_DESTINY_DRAWS");
        for (int i = 0; i < 4; i++) scn.PrepareDSDestiny(3);
        int offers = 0;
        for (int i = 0; i < 80 && !scn.LSDecisionAvailable("battle destiny?") && !scn.IsReachedDamageSegment(); i++) {
            if (Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("yees"), "Add 3")) {
                offers++;
                scn.DSUseCardAction(scn.GetDSCard("yees"), "Add 3");
            } else Step(scn);
        }
        assertEquals(3, offers);
        assertTrue(scn.GetDSForcePileCount() >= 3);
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
