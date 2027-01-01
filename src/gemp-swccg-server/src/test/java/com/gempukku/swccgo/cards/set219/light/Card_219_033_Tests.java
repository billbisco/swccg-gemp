package com.gempukku.swccgo.cards.set219.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.decisions.AwaitingDecisionType;
import java.util.function.BooleanSupplier;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_219_033_Tests {
    private static final StartingSetup LS_START = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("objective", "219_48");
                put("lothal", "219_38"); // Lothal
                put("temple", "219_41"); // Lothal: Jedi Temple
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {

        }
    };

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("ezra", "219_33");
                    put("kanan", "203_6"); // Kanan Jarrus
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("maul13", "213_10"); // Maul ([Set 13])
                }},
                30, 30, LS_START, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void EzraHeroOfPhoenixSquadronStatsAreCorrect() {
        /**
         * Title: Ezra, Hero Of Phoenix Squadron
         * Side: Light
         * Type: Rebel
         * Uniqueness: UNIQUE
         * Destiny: 2
         * Deploy: 5
         * Power: 4
         * Ability: 5
         * Forfeit: 6
         * Icons: Rebel, Pilot, Warrior, Virtual Set 19
         * Keywords: Commander, Leader, Padawan, Phoenix Squadron
         * Persona: Ezra
         * Set: Virtual Set 19
         * Lore: Commander, leader, and Padawan.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("ezra").getBlueprint();

        assertEquals("Ezra, Hero Of Phoenix Squadron", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(5, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(5, card.getAbility(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        assertEquals("Commander, leader, and Padawan.", card.getLore());
        assertTrue(card.hasPersona(Persona.EZRA));
        assertEquals(ExpansionSet.SET_19, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_19);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.COMMANDER);
            add(Keyword.LEADER);
            add(Keyword.PADAWAN);
            add(Keyword.PHOENIX_SQUADRON);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void EzraHeroOfPhoenixSquadronStrengthensOtherPhoenixSquadronCharactersHere() {
        //test1: here; test2: elsewhere; test3: not himself; test4: not other characters
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        var kanan = scn.GetLSCard("kanan");
        scn.MoveCardsToLocation(scn.GetLSCard("temple"), kanan);
        scn.MoveCardsToLocation(site, scn.GetLSCard("ezra"), scn.GetLSCard("luke"));
        int forfeit = scn.GetForfeit(kanan);
        int defense = scn.GetDefense(kanan); //test2
        assertEquals(kanan.getBlueprint().getForfeit(), forfeit, scn.epsilon);
        scn.MoveCardsToLocation(site, kanan);
        assertEquals(forfeit + 2, scn.GetForfeit(kanan)); //test1
        assertEquals(defense + 2, scn.GetDefense(kanan));
        assertEquals(6, scn.GetForfeit(scn.GetLSCard("ezra"))); //test3
        assertEquals(5, scn.GetDefense(scn.GetLSCard("ezra")));
        assertEquals(scn.GetLSCard("luke").getBlueprint().getForfeit(), scn.GetForfeit(scn.GetLSCard("luke")), scn.epsilon); //test4
        assertEquals(4, scn.GetDefense(scn.GetLSCard("luke")));
    }

    @Test
    public void EzraHeroOfPhoenixSquadronRetrievesPhoenixSquadronCharacterIntoHandOncePerGame() {
        var scn = Start();
        var ezra = scn.GetLSCard("ezra");
        scn.MoveCardsToLocation(scn.GetLSCard("temple"), ezra);
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("kanan"), scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(ezra, "Retrieve");
        for (int i = 0; i < 12 && scn.GetLSCard("kanan").getZone() != Zone.HAND; i++) {
            assertFalse(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("luke")));
            if (mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("kanan"))) scn.LSChooseCard(scn.GetLSCard("kanan"));
            else Step(scn);
        }
        assertInHand(scn.GetLSCard("kanan"));
        scn.PassAllResponses();
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(ezra, "Retrieve"));
    }

    /** Maul in a battle; returns whether he may modify a just drawn battle destiny. */
    private boolean MaulMayModify(boolean ezraOnTable) {
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("maul13"), scn.GetLSCard("luke"));
        if (ezraOnTable) scn.MoveCardsToLocation(scn.GetLSCard("temple"), scn.GetLSCard("ezra"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        return OfferedUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("maul13"), "destiny", scn::IsReachedDamageSegment);
    }

    @Test
    public void EzraHeroOfPhoenixSquadronStopsSet13MaulModifyingDestinyDraws() {
        assertTrue(MaulMayModify(false));
        assertFalse(MaulMayModify(true));
    }

    @Test
    public void EzraHeroOfPhoenixSquadronImmuneToAttritionLessThanFour() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetLSCard("temple"), scn.GetLSCard("ezra"));
        assertEquals(4, ImmunityOf(scn, scn.GetLSCard("ezra")), scn.epsilon);
    }

    private float ImmunityOf(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }

    private boolean OfferedUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text, BooleanSupplier end) {
        for (int i = 0; i < 40 && !end.getAsBoolean(); i++) {
            if (Offered(scn, player, card, text)) return true;
            Step(scn);
        }
        assertTrue(end.getAsBoolean());
        return false;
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
        else if (scn.GetAwaitingDecision(decider).getDecisionType() == AwaitingDecisionType.CARD_SELECTION && !scn.GetADParamAsList(decider, "min").getFirst().equals("0"))
            scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (scn.GetAwaitingDecision(decider).getDecisionType() == AwaitingDecisionType.ARBITRARY_CARDS && !scn.GetADParamAsList(decider, "min").getFirst().equals("0"))
            scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").get(scn.GetADParamAsList(decider, "selectable").indexOf("true")));
        else scn.PlayerPass(decider);
    }

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }
}
