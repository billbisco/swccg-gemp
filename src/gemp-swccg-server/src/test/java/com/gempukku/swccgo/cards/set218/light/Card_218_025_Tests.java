package com.gempukku.swccgo.cards.set218.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_218_025_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "218_25");
                    put("saber", "1_155"); // Jedi Lightsaber
                    put("saber2", "1_157"); // Obi-Wan's Lightsaber
                    put("blaster", "1_152"); // Blaster
                    put("han", "1_11");
                }},
                new HashMap<>() {{
                    put("thrawn", "10_40"); // Grand Admiral Thrawn (ability 4)
                    put("vigo", "10_45"); // Prince Xizor (ability 3)
                    put("bossk", "10_53"); // Vigo (an alien)
                    put("trooper", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void MasterLukeStatsAreCorrect() {
        /**
         * Title: Master Luke
         * Side: Light
         * Type: Rebel
         * Uniqueness: UNIQUE
         * Destiny: 1
         * Deploy: 5
         * Power: 5
         * Ability: 5
         * Forfeit: 8
         * Icons: Rebel, Premium, Pilot, Warrior, Virtual Set 18
         * Persona: Luke
         * Set: Virtual Set 18
         * Lore: Until being reunited with Yoda, Luke suspected that he had completed his training. Has a strong influence on the weak minded.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("luke").getBlueprint();

        assertEquals("Master Luke", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(5, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getPower(), scn.epsilon);
        assertEquals(5, card.getAbility(), scn.epsilon);
        assertEquals(8, card.getForfeit(), scn.epsilon);
        assertEquals("Until being reunited with Yoda, Luke suspected that he had completed his training. Has a strong influence on the weak minded.", card.getLore());
        assertTrue(card.hasPersona(Persona.LUKE));
        assertEquals(ExpansionSet.SET_18, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.PREMIUM);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_18);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario Battle(String enemy, boolean alone) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard(enemy), scn.GetDSCard("trooper"));
        if (!alone) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("han"));
        scn.EnsureDSForcePile(3);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.SkipToPowerSegment();
        scn.PrepareDSDestiny(5);
        for (int i = 0; i < 30 && !scn.IsReachedDamageSegment(); i++) Step(scn);
        return scn;
    }

    @Test
    public void MasterLukeAloneResetsOpponentsTotalBattleDestinyToZeroUnlessCharacterOfAbilityMoreThanThreeHere() {
        //test1: alone against ability 3; test2: ability 4; test3: not alone
        assertEquals(0, Battle("vigo", true).GetDSTotalDestiny()); //test1
        assertEquals(5, Battle("thrawn", true).GetDSTotalDestiny()); //test2
        assertEquals(5, Battle("vigo", false).GetDSTotalDestiny()); //test3
    }

    @Test
    public void MasterLukeDeploysLightsaberOnHimselfFromLostPileOncePerGame() {
        //test1: a lightsaber; test2: not a blaster; test3: once per game
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("saber"), scn.GetLSCard("blaster"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(5);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSUseCardAction(scn.GetLSCard("luke"), "Deploy lightsaber");
        assertTrue(LSMayChoose(scn, "saber")); //test1
        assertTrue(LSOnlySees(scn, "blaster")); //test2
        scn.LSChooseCard(scn.GetLSCard("saber"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("luke"), scn.GetLSCard("saber"))); //test1
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("saber2"));
        scn.SkipToDSTurn();
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("luke"), "Deploy lightsaber")); //test3
    }

    @Test
    public void MasterLukeMakesOpponentsAliensDeployPlusOneToSameSite() {
        for (boolean here : new boolean[]{true, false}) {
            for (String card : new String[]{"bossk", "trooper"}) {
                var scn = Start();
                scn.MoveCardsToLocation(here ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
                scn.MoveCardsToDSHand(scn.GetDSCard(card));
                int cost = card.equals("bossk") ? 3 : 1;
                scn.SkipToPhase(Phase.CONTROL);
                scn.EnsureDSForcePile(6);
                scn.SkipToPhase(Phase.DEPLOY);
                int pile = scn.GetDSForcePileCount();
                scn.DSDeployCardAndPassResponses(scn.GetDSCard(card), scn.GetDSStartingLocation());
                assertEquals(here && card.equals("bossk") ? cost + 1 : cost, pile - scn.GetDSForcePileCount());
            }
        }
    }

    @Test
    public void MasterLukeIsImmuneToAttritionLessThanFour() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        assertEquals(4, AttritionImmunity(scn, scn.GetLSCard("luke")), scn.epsilon);
    }

    private boolean LSOnlySees(VirtualTableScenario scn, String card) {
        return !mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card))
                && scn.GetADParamAsList(VirtualTableScenario.LS, "blueprintId").contains(scn.GetLSCard(card).getBlueprintId(true));
    }

    private float AttritionImmunity(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }

    private boolean LSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card));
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
        else if (prompt.startsWith("Choose card to put on Lost Pile") || prompt.startsWith("Choose card to be lost")) scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (scn.GetAwaitingDecisionParams(decider).containsKey("results")) scn.PlayerDecided(decider, "0");
        else scn.PlayerPass(decider);
    }
}
