package com.gempukku.swccgo.cards.set216.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_216_048_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("warrior", "216_48");
                    put("kachirho", "215_14"); // Kashyyyk: Kachirho
                    put("trooper", "1_28");
                    put("transport", "1_151"); // SoroSuub V-35 Landspeeder (enclosed)
                    put("wookiee", "7_50"); // Wookiee
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("saber", "1_324"); // Vader's Lightsaber
                    put("waters", "200_107"); // Image Of The Dark Lord
                    put("control", "4_139"); // Control
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void WookieeWarriorStatsAreCorrect() {
        /**
         * Title: Wookiee Warrior
         * Side: Light
         * Type: Alien
         * Uniqueness: RESTRICTED_3
         * Destiny: 2
         * Deploy: 4
         * Power: 4
         * Ability: 2
         * Forfeit: 4
         * Icons: Alien, Warrior, Episode I, Virtual Set 16
         * Species: Wookiee
         * Set: Virtual Set 16
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("warrior").getBlueprint();

        assertEquals("Wookiee Warrior", card.getTitle());
        assertEquals(Uniqueness.RESTRICTED_3, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals(Species.WOOKIEE, card.getSpecies());
        assertEquals(ExpansionSet.SET_16, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.WARRIOR);
            add(Icon.EPISODE_I);
            add(Icon.VIRTUAL_SET_16);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void WookieeWarriorRoarIsFour() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("warrior"));
        assertEquals(4, scn.GetDefense(scn.GetLSCard("warrior")));
    }

    @Test
    public void WookieeWarriorIsPowerPlusOneAtKashyyykSite() {
        //test1: elsewhere; test2: at a Kashyyyk site; test3: also in a vehicle there
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("kachirho"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("warrior"));
        assertEquals(4, scn.GetPower(scn.GetLSCard("warrior"))); //test1
        scn.MoveCardsToLocation(scn.GetLSCard("kachirho"), scn.GetLSCard("warrior"));
        assertEquals(5, scn.GetPower(scn.GetLSCard("warrior"))); //test2
        scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("kachirho"));
        scn.MoveCardsToLocation(scn.GetLSCard("kachirho"), scn.GetLSCard("transport"));
        scn.BoardAsPassenger(scn.GetLSCard("transport"), scn.GetLSCard("warrior"));
        assertEquals(5, scn.GetPower(scn.GetLSCard("warrior"))); //test3
    }

    private VirtualTableScenario Drain(boolean kashyyyk, String character) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("kachirho"));
        var site = kashyyyk ? scn.GetLSCard("kachirho") : scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard(character));
        scn.AttachCardsTo(site, scn.GetDSCard("waters"));
        scn.MoveCardsToDSHand(scn.GetDSCard("control"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(3);
        scn.LSForceDrainAt(site);
        return scn;
    }

    private int Amount(VirtualTableScenario scn) {
        scn.PassResponses("FORCE_DRAIN_INITIATED");
        return scn.GetForceDrainTotal();
    }

    @Test
    public void WookieeWarriorPresentAtKashyyykSiteStopsOpponentModifyingYourForceDrains() {
        assertEquals(1, Amount(Drain(true, "warrior")));
        assertEquals(0, Amount(Drain(false, "warrior")));
        assertEquals(0, Amount(Drain(true, "trooper")));
    }

    @Test
    public void WookieeWarriorPresentAtKashyyykSiteStopsOpponentCancelingYourForceDrains() {
        for (String name : List.of("warrior", "trooper")) {
            var scn = Drain(true, name);
            boolean offered = false;
            for (int i = 0; i < 12 && !scn.AwaitingDSControlPhaseActions() && !offered; i++) {
                offered = Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("control"), "");
                if (!offered) Step(scn);
            }
            assertEquals(name.equals("trooper"), offered);
        }
    }

    /** Vader hits one of your characters; stops in the damage segment when you may respond. */
    private VirtualTableScenario Battle(String hit) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("warrior"), scn.GetLSCard("wookiee"), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("saber"));
        scn.EnsureDSForcePile(3);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.DSUseCardAction(scn.GetDSCard("saber"));
        scn.PrepareDSDestiny(6);
        scn.PrepareDSDestiny(6);
        scn.DSChooseCard(scn.GetLSCard(hit));
        scn.PassAllResponses();
        assertTrue(scn.GetLSCard(hit).isHit());
        for (int i = 0; i < 60 && scn.IsActiveBattle() && !Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("warrior"), "restore"); i++) Step(scn);
        return scn;
    }

    @Test
    public void WookieeWarriorMayBeForfeitedInPlaceOfYourOtherHitCharacter() {
        var scn = Battle("wookiee");
        scn.LSUseCardAction(scn.GetLSCard("warrior"), "restore");
        scn.LSChooseCard(scn.GetLSCard("wookiee"));
        scn.PassAllResponses();
        assertFalse(scn.GetLSCard("wookiee").isHit());
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("warrior"));
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("wookiee"));
    }

    @Test
    public void WookieeWarriorMayNotDoSoWhenHitHimself() {
        var scn = Battle("warrior");
        assertFalse(scn.IsActiveBattle());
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
