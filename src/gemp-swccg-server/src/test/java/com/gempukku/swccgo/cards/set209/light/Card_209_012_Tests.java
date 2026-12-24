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

public class Card_209_012_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("saw", "209_12");
                    put("trooper", "1_28");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("st1", "1_194");
                    put("st2", "1_194");
                    put("st3", "1_194");
                    put("assault", "5_159"); // Trooper Assault
                    put("waters", "200_107"); // Image Of The Dark Lord
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void SawGerreraStatsAreCorrect() {
        /**
         * Title: Saw Gerrera
         * Side: Light
         * Type: Rebel
         * Uniqueness: UNIQUE
         * Destiny: 2
         * Deploy: 4
         * Power: 4
         * Ability: 3
         * Forfeit: 6
         * Icons: Rebel, Warrior, Virtual Set 9
         * Keywords: Leader
         * Set: Virtual Set 9
         * Lore: Leader.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("saw").getBlueprint();

        assertEquals("Saw Gerrera", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        assertEquals("Leader.", card.getLore());
        assertEquals(ExpansionSet.SET_9, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_9);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private int AttritionAgainstOpponent(int destiny, String... dark) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("saw"), scn.GetLSCard("luke"));
        for (String name : dark) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard(name));
        scn.EnsureDSForcePile(3);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.SkipToPowerSegment();
        scn.PrepareLSDestiny(destiny);
        for (int i = 0; i < 40 && !scn.IsReachedDamageSegment(); i++) Step(scn);
        return scn.GetUnpaidDSAttrition();
    }

    @Test
    public void SawGerreraAddsOneToAttritionAgainstOpponentForEachOfTheirCharactersPresent() {
        assertEquals(4 + 1, AttritionAgainstOpponent(4, "st1"));
        assertEquals(4 + 3, AttritionAgainstOpponent(4, "st1", "st2", "st3"));
    }

    private int Drain(String character) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard(character));
        scn.AttachCardsTo(scn.GetDSStartingLocation(), scn.GetDSCard("waters"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(scn.GetDSStartingLocation());
        scn.PassResponses("FORCE_DRAIN_INITIATED");
        return scn.GetForceDrainTotal();
    }

    @Test
    public void SawGerreraStopsOpponentReducingYourForceDrainsHere() {
        assertEquals(1, Drain("saw"));
        assertEquals(0, Drain("trooper"));
    }

    private VirtualTableScenario TrooperAssault(boolean sawHere) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("st1"), scn.GetDSCard("vader"), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(sawHere ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation(), scn.GetLSCard("saw"));
        scn.MoveCardsToDSHand(scn.GetDSCard("assault"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        for (int i = 0; i < 6 && !Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("assault"), ""); i++) Step(scn);
        scn.DSPlayCard(scn.GetDSCard("assault"));
        for (int i = 0; i < 12 && !scn.AwaitingDSWeaponsSegmentActions(); i++) Step(scn);
        return scn;
    }

    @Test
    public void SawGerreraCancelsTrooperAssaultHere() {
        var scn = TrooperAssault(true);
        assertEquals(1, scn.GetPower(scn.GetDSCard("st1")));
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("assault"));
        scn = TrooperAssault(false);
        assertEquals(3, scn.GetPower(scn.GetDSCard("st1")));
        assertInZone(Zone.USED_PILE, scn.GetDSCard("assault"));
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
