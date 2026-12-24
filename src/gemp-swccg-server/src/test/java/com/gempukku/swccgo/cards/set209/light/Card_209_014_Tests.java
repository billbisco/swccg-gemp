package com.gempukku.swccgo.cards.set209.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_209_014_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("yoxgit", "209_14");
                    put("lobot", "5_6"); // Lobot (an alien)
                    put("dash", "10_6"); // Dash Rendar (an alien)
                    put("falcon", "106_9"); // Z-95 Headhunter ([Independent] starship)
                    put("xwing", "1_146"); // X-wing
                    put("castle", "211_38"); // Takodana: Maz's Castle
                    put("ben", "15_9");
                    put("han", "1_11"); // Han Solo
                }},
                new HashMap<>() {{
                    put("palace", "6_162"); // Jabba's Palace: Audience Chamber
                    put("vader", "1_168");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void YoxgitStatsAreCorrect() {
        /**
         * Title: Yoxgit
         * Side: Light
         * Type: Alien
         * Uniqueness: UNIQUE
         * Destiny: 3
         * Deploy: 2
         * Power: 1
         * Ability: 2
         * Forfeit: 3
         * Icons: Alien, Jabbas Palace, Virtual Set 9
         * Species: Ugnaught
         * Set: Virtual Set 9
         * Lore: Male Ugnaught. Left Cloud City after the Empire took control. Works for Hermi Odle, helping to supply him with various weaponry. Hopes to someday return to Cloud City.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("yoxgit").getBlueprint();

        assertEquals("Yoxgit", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals("Male Ugnaught. Left Cloud City after the Empire took control. Works for Hermi Odle, helping to supply him with various weaponry. Hopes to someday return to Cloud City.", card.getLore());
        assertEquals(Species.UGNAUGHT, card.getSpecies());
        assertEquals(ExpansionSet.SET_9, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.JABBAS_PALACE);
            add(Icon.VIRTUAL_SET_9);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void YoxgitDeploysFreeToAndIsPowerPlusTwoAtCloudCityJabbasPalaceAndMazsCastle() {
        for (int i = 0; i < 4; i++) {
            var scn = Start();
            scn.MoveLocationToTable(scn.GetLSCard("castle"));
            scn.MoveLocationToTable(scn.GetDSCard("palace"));
            var site = List.of(scn.GetLSStartingLocation(), scn.GetDSCard("palace"), scn.GetLSCard("castle"), scn.GetDSStartingLocation()).get(i);
            scn.MoveCardsToLSHand(scn.GetLSCard("yoxgit"));
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.EnsureLSForcePile(5);
            scn.SkipToPhase(Phase.DEPLOY);
            int pile = scn.GetLSForcePileCount();
            scn.LSDeployCardAndPassResponses(scn.GetLSCard("yoxgit"), site);
            assertAtLocation(site, scn.GetLSCard("yoxgit"));
            assertEquals(i < 3 ? 0 : 2, pile - scn.GetLSForcePileCount());
            assertEquals(i < 3 ? 3 : 1, scn.GetPower(scn.GetLSCard("yoxgit")));
        }
    }

    private VirtualTableScenario BattleDestinyDrawn(String destiny) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("yoxgit"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("ben"), scn.GetDSCard("vader"));
        scn.EnsureDSForcePile(3);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.SkipToPowerSegment();
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("dash"), scn.GetLSCard(destiny));
        for (int i = 0; i < 60 && !Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("yoxgit"), "Take destiny") && !scn.IsReachedDamageSegment(); i++) Step(scn);
        return scn;
    }

    @Test
    public void YoxgitTakesJustDrawnAlienOrIndependentStarshipIntoHandAndRedrawsOncePerTurn() {
        //test1: into hand and redraw; test2: once per turn, though the second draw is an alien too
        for (String card : new String[]{"lobot", "falcon"}) {
            var scn = BattleDestinyDrawn(card);
            scn.LSUseCardAction(scn.GetLSCard("yoxgit"), "Take destiny");
            for (int i = 0; i < 30 && !scn.IsReachedDamageSegment(); i++) {
                assertFalse(Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("yoxgit"), "Take destiny")); //test2
                Step(scn);
            }
            assertInHand(scn.GetLSCard(card)); //test1
            assertInZone(Zone.USED_PILE, scn.GetLSCard("dash"));
            assertEquals(scn.GetLSCard("dash").getBlueprint().getDestiny(), scn.GetLSTotalDestiny(), scn.epsilon);
        }
    }

    @Test
    public void YoxgitDoesNotTakeOtherDestinyCards() {
        for (String card : new String[]{"xwing", "han"}) {
            var scn = BattleDestinyDrawn(card);
            assertTrue(scn.IsReachedDamageSegment());
            assertInZone(Zone.USED_PILE, scn.GetLSCard(card));
        }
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

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }
}
