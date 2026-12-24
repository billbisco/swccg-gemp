package com.gempukku.swccgo.cards.set217.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_217_004_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("snowspeeder", "3_69");
                }},
                new HashMap<>() {{
                    put("blizzard1", "217_4");
                    put("veers", "1110_14"); // Veers
                    put("pilot", "1_180"); // Imperial Pilot
                    put("cannon", "1104_27"); // AT-AT Cannon
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void Blizzard1StatsAreCorrect() {
        /**
         * Title: Blizzard 1
         * Side: Dark
         * Type: Vehicle
         * Subtype: COMBAT
         * Uniqueness: UNIQUE
         * Destiny: 2
         * Deploy: 6
         * Power: 7
         * Armor: 7
         * Forfeit: 7
         * Icons: Vehicle, Hoth, Scomp Link, Virtual Set 17
         * Keywords: Enclosed
         * Persona: Blizzard 1
         * Set: Virtual Set 17
         * Lore: General Veers' AT-AT. Enclosed. Equipped with highly sophisticated communications gear. Employs an experimental targeting system.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("blizzard1").getBlueprint();

        assertEquals("Blizzard 1", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.COMBAT, card.getCardSubtype());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(6, card.getDeployCost(), scn.epsilon);
        assertEquals(7, card.getPower(), scn.epsilon);
        assertEquals(7, card.getArmor(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        assertEquals("General Veers' AT-AT. Enclosed. Equipped with highly sophisticated communications gear. Employs an experimental targeting system.", card.getLore());
        assertTrue(card.hasPersona(Persona.BLIZZARD_1));
        assertEquals(ExpansionSet.SET_17, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.VEHICLE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VEHICLE);
            add(Icon.HOTH);
            add(Icon.SCOMP_LINK);
            add(Icon.VIRTUAL_SET_17);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.AT_AT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ENCLOSED);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario Piloted(String pilot) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("blizzard1"));
        scn.BoardAsPilot(scn.GetDSCard("blizzard1"), scn.GetDSCard(pilot));
        return scn;
    }

    @Test
    public void Blizzard1ArmorPlusOneWhileVeersPiloting() {
        assertEquals(8, Armor("veers"));
        assertEquals(7, Armor("pilot"));
    }

    private int Armor(String pilot) {
        var scn = Piloted(pilot);
        return scn.GetArmor(scn.GetDSCard("blizzard1"));
    }

    private int BattleDestinies(String pilot) {
        var scn = Piloted(pilot);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        scn.EnsureDSForcePile(3);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        return scn.GetDSBattleDestinyCount();
    }

    @Test
    public void Blizzard1DrawsOneBattleDestinyIfUnableToOtherwiseWhileVeersPiloting() {
        assertEquals(1, BattleDestinies("veers"));
        assertEquals(0, BattleDestinies("pilot"));
    }

    private int ForfeitOfHitTarget(String pilot) {
        var scn = Piloted(pilot);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("snowspeeder"), scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetDSCard("blizzard1"), scn.GetDSCard("cannon"));
        scn.EnsureDSForcePile(6);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.PrepareDSDestiny(7);
        scn.PrepareDSDestiny(7);
        scn.DSUseCardAction(scn.GetDSCard("cannon"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("snowspeeder"));
        for (int i = 0; i < 30 && !scn.AwaitingLSWeaponsSegmentActions(); i++) Step(scn);
        assertTrue(scn.GetLSCard("snowspeeder").isHit());
        return scn.GetForfeit(scn.GetLSCard("snowspeeder"));
    }

    @Test
    public void Blizzard1ResetsForfeitOfTargetsItHitsHereWhileVeersPiloting() {
        assertEquals(0, ForfeitOfHitTarget("veers"));
        assertEquals(4, ForfeitOfHitTarget("pilot"));
    }

    @Test
    public void Blizzard1ImmuneToUnderAttackAndAttritionLessThanFour() {
        var scn = Piloted("pilot");
        assertTrue(ImmuneTo(scn, scn.GetDSCard("blizzard1"), Title.Under_Attack));
        assertEquals(4, AttritionImmunity(scn, scn.GetDSCard("blizzard1")), 0.001);
    }

    @Test
    public void Blizzard1MayAddTwoPilotsAndEightPassengers() {
        var scn = Piloted("pilot");
        assertEquals(8, scn.GetPassengerCapacity(scn.GetDSCard("blizzard1")));
        scn.MoveCardsToDSHand(scn.GetDSCard("veers"));
        DSReady(scn, 6);
        scn.DSDeployCard(scn.GetDSCard("veers"));
        scn.DSChooseCard(scn.GetDSCard("blizzard1"));
        scn.DSExpectDecision("Choose capacity slot");
    }

    private boolean ImmuneTo(VirtualTableScenario scn, PhysicalCardImpl card, String title) {
        return scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), card, title);
    }

    private float AttritionImmunity(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }

    private void DSReady(VirtualTableScenario scn, int force) {
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(force);
        scn.SkipToPhase(Phase.DEPLOY);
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
}
