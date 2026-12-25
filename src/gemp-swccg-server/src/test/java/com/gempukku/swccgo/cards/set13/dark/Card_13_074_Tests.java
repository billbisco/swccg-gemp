package com.gempukku.swccgo.cards.set13.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_13_074_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("quigon", "11_10");
                    put("obi", "1_21");
                    put("clash", "5_38");
                    put("disarmed", "1_48");
                    put("saber", "1_155");
                }},
                new HashMap<>() {{
                    put("maul", "13_74");
                    put("naboo", "12_171");
                    put("saber", "11_99");
                    put("hallway", "12_174");
                    put("vader", "1_168");
                    put("darksaber", "1_314");
                }},
                10, 10,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void LordMaulStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("maul").getBlueprint();

        assertEquals("Lord Maul", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(8, card.getDeployCost(), scn.epsilon);
        assertEquals(7, card.getPower(), scn.epsilon);
        assertEquals(6, card.getAbility(), scn.epsilon);
        assertEquals(8, card.getForfeit(), scn.epsilon);
        assertEquals("Sent by Darth Sidious to Naboo in order to assist the Trade Federation in their blockade there. His confrontation with Obi-Wan and Qui-Gon would impact history forever.", card.getLore());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.SITH);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SITH);
            add(Icon.REFLECTIONS_III);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.MAUL);
        }});
        assertEquals(ExpansionSet.REFLECTIONS_III, card.getExpansionSet());
        assertEquals(Rarity.PM, card.getRarity());
    }

    @Test
    public void LordMaulDeploysMinusTwoToNaboo() {
        var scn = GetScenario();
        var maul = scn.GetDSCard("maul");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("naboo"));
        scn.MoveCardsToDSHand(maul);
        scn.DSActivateForceCheat(10);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(maul, scn.GetDSCard("naboo"));
        assertEquals(force - 6, scn.GetDSForcePileCount());
    }

    @Test
    public void LordMaulDeploysForFullCostElsewhere() {
        var scn = GetScenario();
        var maul = scn.GetDSCard("maul");
        scn.StartGame();
        scn.MoveCardsToDSHand(maul);
        scn.DSActivateForceCheat(10);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(maul, scn.GetDSStartingLocation());
        assertEquals(force - 8, scn.GetDSForcePileCount());
    }

    private int battleDestinyAgainst(String jedi) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("maul"), scn.GetLSCard(jedi));
        scn.DSActivateForceCheat(3);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareDSDestiny(3);
        scn.SkipToPowerSegment();
        scn.DSChooseYes();
        scn.PassDestinyDrawResponses();
        return scn.GetDSTotalDestiny();
    }

    @Test
    public void LordMaulAddsOneToYourBattleDestinyOnlyWhileWithQuiGon() {
        assertEquals(4, battleDestinyAgainst("quigon"));
        assertEquals(3, battleDestinyAgainst("obi"));
    }

    @Test
    public void LordMaulIsImmuneToAttritionLessThanFiveOrSixWithLightsaber() {
        var scn = GetScenario();
        var maul = scn.GetDSCard("maul");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), maul);
        assertEquals(5, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), maul), scn.epsilon);
        scn.AttachCardsTo(maul, scn.GetDSCard("saber"));
        assertEquals(6, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), maul), scn.epsilon);
    }

    @Test
    public void LordMaulMayNotBeTargetedByClashOfSabersOrDisarmed() {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("maul"), scn.GetLSCard("obi"));
        scn.AttachCardsTo(scn.GetDSCard("maul"), scn.GetDSCard("saber"));
        scn.AttachCardsTo(scn.GetLSCard("obi"), scn.GetLSCard("saber"));
        scn.MoveCardsToLSHand(scn.GetLSCard("clash"), scn.GetLSCard("disarmed"));
        scn.LSActivateForceCheat(4);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("clash"), "Prevent character"));
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("disarmed")));
        // the same cards may target another armed Dark Side warrior there
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("darksaber"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.LSCardPlayAvailable(scn.GetLSCard("clash"), "Prevent character"));
        assertTrue(scn.LSCardPlayAvailable(scn.GetLSCard("disarmed")));
    }

    @Test
    public void LordMaulAddsTwoToForceLostWhenWinningLightsaberCombat() {
        var scn = GetScenario();
        scn.StartGame();
        var objective = (PhysicalCardImpl) scn.gameState().createPhysicalCard(scn.DS, VirtualTableScenario._cardLibrary, "13_73");
        scn.gameState().addCardToZone(objective, Zone.HAND, scn.DS, true, false, false);
        scn.MoveCardsToDSSideOfTable(objective);
        objective.setObjectiveDeploymentComplete(true);
        scn.gameState().flipCard(scn.game(), objective, true);
        var site = scn.GetDSCard("hallway");
        scn.MoveLocationToTable(site);
        scn.MoveCardsToLocation(site, scn.GetDSCard("maul"), scn.GetLSCard("quigon"));
        scn.SkipToPhase(Phase.MOVE);
        scn.PrepareDSDestiny(3);
        scn.PrepareDSDestiny(3);
        scn.PrepareLSDestiny(1);
        scn.PrepareLSDestiny(2);
        int lifeForce = scn.GetLSLifeForceRemaining();
        scn.DSUseCardAction(objective, "Initiate lightsaber combat");
        scn.DSChooseCard(scn.GetDSCard("maul"));
        scn.DSChooseCard(scn.GetLSCard("quigon"));
        scn.PassAllResponsesUntil("Choose Force to lose");
        for(int i = 0; i < 4; ++i) {
            assertTrue(scn.AwaitingLSForceLossPayment());
            scn.LSPayForceLossFromReserveDeck();
            scn.PassAllResponses();
        }
        assertFalse(scn.AwaitingLSForceLossPayment());
        assertEquals(lifeForce - 4, scn.GetLSLifeForceRemaining());
    }
}
