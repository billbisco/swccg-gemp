package com.gempukku.swccgo.cards.set223.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.game.state.WhileInPlayData;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_223_004_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("ahsoka", "223_4");
                    put("family", "217_50"); // The Force Is Strong In My Family ([Skywalker] Epic Event)
                    put("mundi", "12_10"); // Ki-Adi-Mundi (Jedi)
                    put("gun", "1_152"); // Blaster
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("walker", "104_5"); // Imperial Walker
                    put("trample", "3_138"); // Trample
                    put("rifle", "200_141"); // Blaster Rifle (V)
                    put("storm", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void AhsokaFriendOfTheFamilyStatsAreCorrect() {
        /**
         * Title: Ahsoka, Friend Of The Family
         * Side: Light
         * Type: Alien
         * Uniqueness: UNIQUE
         * Destiny: 1
         * Deploy: 5
         * Power: 5
         * Ability: 6
         * Forfeit: 7
         * Icons: Alien, Pilot, Warrior, Virtual Set 23
         * Keywords: Female
         * Species: Togruta
         * Persona: Ahsoka
         * Set: Virtual Set 23
         * Lore: Female Togruta.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("ahsoka").getBlueprint();

        assertEquals("Ahsoka, Friend Of The Family", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(5, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getPower(), scn.epsilon);
        assertEquals(6, card.getAbility(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        assertEquals("Female Togruta.", card.getLore());
        assertEquals(Species.TOGRUTA, card.getSpecies());
        assertTrue(card.hasPersona(Persona.AHSOKA));
        assertEquals(ExpansionSet.SET_23, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_23);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario Table(boolean event) {
        var scn = Start();
        if (event) {
            scn.MoveCardsToLSSideOfTable(scn.GetLSCard("family"));
            scn.GetLSCard("family").setWhileInPlayData(new WhileInPlayData("I Have It"));
        }
        return scn;
    }

    @Test
    public void AhsokaFriendOfTheFamilyIgnoresDeploymentRestrictionsOfYourSkywalkerEpicEvent() {
        //the event says: you may not deploy Jedi except a few
        var scn = Table(true);
        scn.MoveCardsToLSHand(scn.GetLSCard("ahsoka"), scn.GetLSCard("mundi"));
        LSReady(scn, 10);
        assertTrue(scn.LSDeployAvailable(scn.GetLSCard("ahsoka")));
        assertFalse(scn.LSDeployAvailable(scn.GetLSCard("mundi")));
    }

    private boolean Trampled(boolean event, boolean use, int destiny) {
        var scn = Table(event);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("walker"), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("ahsoka"));
        scn.MoveCardsToDSHand(scn.GetDSCard("trample"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(scn.GetDSCard("trample"));
        if (scn.DSDecisionAvailable("Choose")) scn.DSChooseCard(scn.GetLSCard("luke"));
        scn.PrepareDSDestiny(destiny);
        boolean offered = false;
        for (int i = 0; i < 20 && !scn.AwaitingLSControlPhaseActions(); i++) {
            if (Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("ahsoka"), "")) {
                offered = true;
                if (use) {
                    scn.LSUseCardAction(scn.GetLSCard("ahsoka"));
                    continue;
                }
            }
            Step(scn);
        }
        assertEquals(event, offered);
        return scn.GetLSLostPile().contains(scn.GetLSCard("luke"));
    }

    @Test
    public void AhsokaFriendOfTheFamilySubtractsOneFromNonWeaponDestinyTargetingAbility() {
        //Trample: lost if destiny > ability 4. test1: 5 - 1 = 4; test2: declined; test3: 6 - 1; test4: no Epic Event
        assertFalse(Trampled(true, true, 5)); //test1
        assertTrue(Trampled(true, false, 5)); //test2
        assertTrue(Trampled(true, true, 6)); //test3
        assertTrue(Trampled(false, true, 5)); //test4
    }

    @Test
    public void AhsokaFriendOfTheFamilyDoesNotChangeWeaponDestiny() {
        var scn = Table(true);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("storm"), scn.GetLSCard("luke"), scn.GetLSCard("ahsoka"));
        scn.AttachCardsTo(scn.GetDSCard("storm"), scn.GetDSCard("rifle"));
        scn.EnsureDSForcePile(4);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.PrepareDSDestiny(4);
        scn.DSUseCardAction(scn.GetDSCard("rifle"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("luke"));
        for (int i = 0; i < 20 && !scn.AwaitingLSWeaponsSegmentActions(); i++) {
            assertFalse(Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("ahsoka"), ""));
            Step(scn);
        }
        assertTrue(scn.GetLSCard("luke").isHit());
    }

    private int ForfeitOfHitBy(String shooter) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("ahsoka"), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetLSCard(shooter), scn.GetLSCard("gun"));
        scn.EnsureDSForcePile(2);
        scn.EnsureLSForcePile(4);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.DSPass();
        scn.PrepareLSDestiny(7);
        scn.LSUseCardAction(scn.GetLSCard("gun"), "Fire");
        scn.LSChooseCard(scn.GetDSCard("vader"));
        for (int i = 0; i < 30 && !scn.AwaitingDSWeaponsSegmentActions(); i++) Step(scn);
        assertTrue(scn.GetDSCard("vader").isHit());
        return scn.GetForfeit(scn.GetDSCard("vader"));
    }

    @Test
    public void AhsokaFriendOfTheFamilyMakesCharactersSheHitsForfeitZero() {
        assertEquals(0, ForfeitOfHitBy("ahsoka"));
        assertEquals(8, ForfeitOfHitBy("luke"));
    }

    @Test
    public void AhsokaFriendOfTheFamilyImmuneToAttritionLessThanFive() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("ahsoka"));
        assertEquals(5, AttritionImmunity(scn, scn.GetLSCard("ahsoka")), 0.001);
    }

    private float AttritionImmunity(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }

    private void LSReady(VirtualTableScenario scn, int force) {
        scn.SkipToLSTurn();
        scn.SkipToPhase(Phase.CONTROL);
        scn.LSActivateForceCheat(force);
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

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }
}
