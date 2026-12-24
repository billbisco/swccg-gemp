package com.gempukku.swccgo.cards.set207.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.decisions.AwaitingDecisionType;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_207_005_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("leia", "207_5");
                    put("poe", "204_8"); // Poe Dameron (Resistance character)
                    put("luke", "1_19");
                    put("warRoom", "1_139"); // Yavin 4: Massassi War Room (not a battleground)
                }},
                new HashMap<>() {{
                    put("order", "9_92"); // Battle Deployment (Admiral's Order)
                    put("st1", "1_194");
                    put("fo", "204_40"); // First Order Stormtrooper
                    put("eisley", "1_295");
                    put("plains", "3_148"); // Hoth: Ice Plains (not a battleground)
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void GeneralLeiaOrganaStatsAreCorrect() {
        /**
         * Title: General Leia Organa
         * Side: Light
         * Type: Resistance
         * Uniqueness: UNIQUE
         * Destiny: 1
         * Deploy: 4
         * Power: 4
         * Ability: 5
         * Forfeit: 8
         * Icons: Resistance, Warrior, Episode Vii, Virtual Set 7
         * Keywords: General, Female, Leader
         * Persona: Leia
         * Set: Virtual Set 7
         * Lore: Female leader.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("leia").getBlueprint();

        assertEquals("General Leia Organa", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(5, card.getAbility(), scn.epsilon);
        assertEquals(8, card.getForfeit(), scn.epsilon);
        assertEquals("Female leader.", card.getLore());
        assertTrue(card.hasPersona(Persona.LEIA));
        assertEquals(ExpansionSet.SET_7, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.RESISTANCE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.RESISTANCE);
            add(Icon.WARRIOR);
            add(Icon.EPISODE_VII);
            add(Icon.VIRTUAL_SET_7);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GENERAL);
            add(Keyword.FEMALE);
            add(Keyword.LEADER);
        }});
    }

    private VirtualTableScenario Start(String leiaAt) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("warRoom"));
        scn.MoveLocationToTable(scn.GetDSCard("plains"));
        scn.MoveLocationToTable(scn.GetDSCard("eisley"));
        var site = switch (leiaAt) {
            case "warRoom" -> scn.GetLSCard("warRoom");
            case "plains" -> scn.GetDSCard("plains");
            default -> scn.GetDSCard("eisley");
        };
        scn.MoveCardsToLocation(site, scn.GetLSCard("leia"));
        return scn;
    }

    private boolean OrderCanceled(String leiaAt) {
        var scn = Start(leiaAt);
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("order"));
        scn.SkipToPhase(Phase.DEPLOY);
        return scn.GetDSCard("order").isGameTextCanceled();
    }

    @Test
    public void GeneralLeiaOrganaCancelsAdmiralsOrdersAtWarRoomOrBattleground() {
        assertTrue(OrderCanceled("warRoom"));
        assertTrue(OrderCanceled("eisley"));
        assertFalse(OrderCanceled("plains"));
    }

    /** A battle at Dark Side's starting location; returns the Force retrieved by Light Side. */
    private int Retrieved(String leiaAt, boolean lightInitiates, String fighter, String opponent) {
        var scn = Start(leiaAt);
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard(fighter), scn.GetDSCard(opponent));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSFiller(1), scn.GetLSFiller(2), scn.GetLSFiller(3));
        if (lightInitiates) scn.SkipToLSTurn(Phase.BATTLE); else scn.SkipToPhase(Phase.BATTLE);
        if (lightInitiates) scn.LSInitiateBattle(site); else scn.DSInitiateBattle(site);
        for (int i = 0; i < 20 && !scn.AwaitingLSWeaponsSegmentActions() && !scn.AwaitingDSWeaponsSegmentActions(); i++) Step(scn);
        return 3 - scn.GetLSLostPileCount();
    }

    @Test
    public void GeneralLeiaOrganaRetrievesForceWhenYouInitiateBattleWithResistanceCharacter() {
        //test1: 1 Force; test2: 2 against a First Order character; test3: at a war room; test4: opponent initiates; test5: no Resistance character; test6: Leia elsewhere
        assertEquals(1, Retrieved("eisley", true, "poe", "st1")); //test1
        assertEquals(2, Retrieved("eisley", true, "poe", "fo")); //test2
        assertEquals(1, Retrieved("warRoom", true, "poe", "st1")); //test3
        assertEquals(0, Retrieved("eisley", false, "poe", "st1")); //test4
        assertEquals(0, Retrieved("eisley", true, "luke", "st1")); //test5
        assertEquals(0, Retrieved("plains", true, "poe", "st1")); //test6
    }

    @Test
    public void GeneralLeiaOrganaImmuneToAttritionLessThanFour() {
        var scn = Start("eisley");
        assertEquals(4, ImmunityOf(scn, scn.GetLSCard("leia")), scn.epsilon);
    }

    private float ImmunityOf(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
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
        else if (scn.GetAwaitingDecision(decider).getDecisionType() == AwaitingDecisionType.MULTIPLE_CHOICE) scn.PlayerDecided(decider, "0");
        else scn.PlayerPass(decider);
    }
}
