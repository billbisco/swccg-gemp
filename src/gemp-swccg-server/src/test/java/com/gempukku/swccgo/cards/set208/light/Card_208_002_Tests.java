package com.gempukku.swccgo.cards.set208.light;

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

public class Card_208_002_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("chopper", "208_2");
                    put("falcon", "1_143"); // Millennium Falcon
                    put("corvette", "1_140");
                    put("tibrin", "6_87");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("motti", "1_164"); // (ability 3)
                    put("vader", "1_168"); // (ability 6)
                    put("djas", "1_171"); // (ability 4)
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void C110PChopperStatsAreCorrect() {
        /**
         * Title: C1-10P (Chopper)
         * Side: Light
         * Type: Droid
         * Uniqueness: UNIQUE
         * Destiny: 3
         * Deploy: 2
         * Power: 2
         * Forfeit: 3
         * Icons: Droid, Nav Computer, Permanent Weapon, Virtual Set 8
         * Keywords: Information Broker, Spy
         * Persona: Chopper
         * Set: Virtual Set 8
         * Lore: Information broker and spy.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("chopper").getBlueprint();

        assertEquals("C1-10P (Chopper)", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals("Information broker and spy.", card.getLore());
        assertTrue(card.hasPersona(Persona.CHOPPER));
        assertEquals(ExpansionSet.SET_8, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DROID);
            add(Icon.NAV_COMPUTER);
            add(Icon.PERMANENT_WEAPON);
            add(Icon.VIRTUAL_SET_8);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.ASTROMECH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.INFORMATION_BROKER);
            add(Keyword.SPY);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void ChopperAddsTwoToPowerAndDefenseValueOfStarshipHeIsAboard() {
        //test1: +2 each and immune to Lateral Damage; test2: not another starship
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("tibrin"));
        scn.MoveCardsToLocation(scn.GetLSCard("tibrin"), scn.GetLSCard("falcon"), scn.GetLSCard("corvette"));
        int power = scn.GetPower(scn.GetLSCard("corvette"));
        int defense = scn.GetDefense(scn.GetLSCard("corvette"));
        int other = scn.GetDefense(scn.GetLSCard("falcon"));
        assertFalse(ImmuneTo(scn, scn.GetLSCard("corvette"), Title.Lateral_Damage));
        scn.BoardAsPassenger(scn.GetLSCard("corvette"), scn.GetLSCard("chopper"));
        assertEquals(power + 2, scn.GetPower(scn.GetLSCard("corvette"))); //test1
        assertEquals(defense + 2, scn.GetDefense(scn.GetLSCard("corvette")));
        assertTrue(ImmuneTo(scn, scn.GetLSCard("corvette"), Title.Lateral_Damage));
        assertEquals(other, scn.GetDefense(scn.GetLSCard("falcon"))); //test2
        assertFalse(ImmuneTo(scn, scn.GetLSCard("falcon"), Title.Lateral_Damage));
    }

    @Test
    public void ChopperHasLandspeedTwo() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("chopper"));
        assertEquals(2, scn.GetLandspeed(scn.GetLSCard("chopper")));
    }

    @Test
    public void ChopperElectroshockProdCancelsGameTextOfCharacterOfAbilityLessThanFourForRemainderOfTurn() {
        //test1: only ability less than 4; test2: for free, game text canceled; test3: back next turn
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("chopper"), scn.GetLSCard("luke"), scn.GetDSCard("motti"), scn.GetDSCard("vader"), scn.GetDSCard("djas"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("chopper"), "Fire");
        for (int i = 0; i < 10 && !mayChoose(scn, VirtualTableScenario.LS, scn.GetDSCard("motti")); i++) Step(scn);
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetDSCard("vader"))); //test1
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetDSCard("djas")));
        scn.LSChooseCard(scn.GetDSCard("motti"));
        Settle(scn);
        assertTrue(scn.game().getModifiersQuerying().isGameTextCanceled(scn.gameState(), scn.GetDSCard("motti"))); //test2
        assertEquals(force, scn.GetLSForcePileCount());
        assertFalse(scn.GetDSCard("motti").isHit());
        for (int i = 0; i < 200 && scn.GetCurrentPlayer().equals(VirtualTableScenario.LS); i++) Step(scn);
        assertFalse(scn.game().getModifiersQuerying().isGameTextCanceled(scn.gameState(), scn.GetDSCard("motti"))); //test3
    }

    private boolean ImmuneTo(VirtualTableScenario scn, PhysicalCardImpl card, String title) {
        return scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), card, title);
    }

    private void Settle(VirtualTableScenario scn) {
        for (int i = 0; i < 60 && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("ction or Pass")
                && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("segment action"); i++) Step(scn);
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
}
