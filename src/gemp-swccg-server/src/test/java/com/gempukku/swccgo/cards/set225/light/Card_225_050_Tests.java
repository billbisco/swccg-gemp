package com.gempukku.swccgo.cards.set225.light;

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

public class Card_225_050_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("saber", "225_50");
                    put("solo", "224_11"); // Ben Solo (ability 5)
                    put("rey", "214_22"); // Rey, All Of The Jedi (ability 6)
                    put("leia5", "200_9"); // Daughter Of Skywalker (ability 5)
                    put("leia", "1_17"); // Leia Organa (ability 3)
                    put("luke", "10_10"); // Luke Skywalker, Rebel Scout (ability 6)
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("veers", "3_87"); // General Veers (defense value 3)
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void LeiasLightsaberStatsAreCorrect() {
        /**
         * Title: Leia's Lightsaber
         * Side: Light
         * Type: Weapon
         * Subtype: CHARACTER
         * Uniqueness: UNIQUE
         * Destiny: 1
         * Icons: Weapon, Episode Vii, Virtual Set 25
         * Keywords: Lightsaber
         * Persona: Leias Lightsaber
         * Set: Virtual Set 25
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("saber").getBlueprint();

        assertEquals("Leia's Lightsaber", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertTrue(card.hasPersona(Persona.LEIAS_LIGHTSABER));
        assertEquals(ExpansionSet.SET_25, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
            add(Icon.EPISODE_VII);
            add(Icon.VIRTUAL_SET_25);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LIGHTSABER);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void LeiasLightsaberDeploysOnLeiaBenSoloOrReyOfAbilityMoreThanFour() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("solo"), scn.GetLSCard("rey"), scn.GetLSCard("leia"), scn.GetLSCard("luke"));
        scn.MoveCardsToLSHand(scn.GetLSCard("saber"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("saber"));
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetLSCard("solo"), scn.GetLSCard("rey")));
        assertTrue(scn.LSHasCardChoicesNotAvailable(scn.GetLSCard("leia"), scn.GetLSCard("luke")));
        scn.LSChooseCard(scn.GetLSCard("solo"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("solo"), scn.GetLSCard("saber")));
        scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("solo"), scn.GetLSCard("leia5"));
        scn.MoveCardsToLSHand(scn.GetLSCard("saber"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("saber"));
        scn.LSChooseCard(scn.GetLSCard("leia5"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("leia5"), scn.GetLSCard("saber")));
    }

    @Test
    public void LeiasLightsaberAddsOneToDefenseValueAndImmunityToAttrition() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("leia5"));
        int defense = scn.GetDefense(scn.GetLSCard("leia5"));
        float immunity = AttritionImmunity(scn, scn.GetLSCard("leia5"));
        assertTrue(immunity > 0);
        scn.AttachCardsTo(scn.GetLSCard("leia5"), scn.GetLSCard("saber"));
        assertEquals(defense + 1, scn.GetDefense(scn.GetLSCard("leia5")));
        assertEquals(immunity + 1, AttritionImmunity(scn, scn.GetLSCard("leia5")), scn.epsilon);
    }

    private VirtualTableScenario Drain(boolean present) {
        var scn = Start();
        scn.MoveCardsToLocation(present ? scn.GetLSStartingLocation() : scn.GetDSStartingLocation(), scn.GetLSCard("solo"));
        scn.AttachCardsTo(scn.GetLSCard("solo"), scn.GetLSCard("saber"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("leia"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(scn.GetLSStartingLocation());
        for (int i = 0; i < 8 && !Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("saber"), "Add 1") && !scn.AwaitingDSForceLossPayment(); i++) Step(scn);
        return scn;
    }

    @Test
    public void LeiasLightsaberMayAddOneToForceDrainWherePresent() {
        var scn = Drain(true);
        scn.LSUseCardAction(scn.GetLSCard("saber"), "Add 1");
        scn.PassAllResponses();
        assertEquals(2, scn.GetForceDrainTotal());
        scn = Drain(true);
        scn.LSPass();
        scn.PassAllResponses();
        assertEquals(1, scn.GetForceDrainTotal());
    }

    @Test
    public void LeiasLightsaberAddsNothingToForceDrainElsewhere() {
        var scn = Drain(false);
        assertTrue(scn.AwaitingDSForceLossPayment());
        assertEquals(1, scn.GetForceDrainTotal());
    }

    private VirtualTableScenario Swing(int first, int second) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("solo"), scn.GetDSCard("vader"), scn.GetDSCard("veers"));
        scn.AttachCardsTo(scn.GetLSCard("solo"), scn.GetLSCard("saber"));
        scn.EnsureDSForcePile(3);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.DSPass();
        scn.DrainLSForcePileTo(0);
        scn.LSUseCardAction(scn.GetLSCard("saber"));
        scn.PrepareLSDestiny(second);
        scn.PrepareLSDestiny(first);
        scn.LSChooseCard(scn.GetDSCard("vader"));
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void LeiasLightsaberDrawsTwoDestinyToHitForFreeAndMakesForfeitZero() {
        //test1: 3 + 4 > 6: hit and forfeit = 0; test2: 3 + 3 = 6 is not enough
        var scn = Swing(3, 4);
        assertTrue(scn.GetDSCard("vader").isHit()); //test1
        assertEquals(0, scn.GetForfeit(scn.GetDSCard("vader")));
        scn = Swing(3, 3);
        assertFalse(scn.GetDSCard("vader").isHit()); //test2
        assertEquals(8, scn.GetForfeit(scn.GetDSCard("vader")));
    }

    private float AttritionImmunity(VirtualTableScenario scn, PhysicalCardImpl card) {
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
        else if (prompt.startsWith("Choose card to p")) scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (scn.GetAwaitingDecisionParams(decider).containsKey("results")) scn.PlayerDecided(decider, "0");
        else scn.PlayerPass(decider);
    }

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }
}
