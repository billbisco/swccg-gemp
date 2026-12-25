package com.gempukku.swccgo.cards.set201.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_201_006_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("r2d2", "201_6");
                    put("xwing", "1_146");
                    put("corvette", "1_140"); // Corellian Corvette (capital starship)
                    put("tibrin", "6_87");
                    put("luke", "1_19");
                    put("saber", "1_155");
                    put("corridor", "1_123"); // Death Star: Detention Block Control Room (Scomp link)
                }},
                new HashMap<>() {{
                    put("core", "1_283"); // Death Star: Central Core
                    put("warroom", "1_287"); // Death Star: War Room
                    put("trench", "2_147");
                    put("cantina", "1_290"); // Tatooine: Cantina (interior, no Scomp link)
                    put("wastes", "1_293"); // Tatooine: Jundland Wastes (exterior)
                    put("st1", "1_194");
                    put("vader", "1_168");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DSStartingLocation("1_291"),
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void R2D2ArtooDetooStatsAreCorrect() {
        /**
         * Title: R2-D2 (Artoo-Detoo)
         * Side: Light
         * Type: Droid
         * Uniqueness: UNIQUE
         * Destiny: 2
         * Deploy: 2
         * Power: 1
         * Forfeit: 4
         * Icons: Droid, A New Hope, Nav Computer, Virtual Set 1
         * Keywords: Spy
         * Persona: R2D2
         * Set: Virtual Set 1
         * Lore: Feisty. Loyal. Heroic. Insecure. Rebel spy. Excels at trouble. Incorrigible counterpart of a mindless philosopher. Has picked up a slight flutter. A bit eccentric.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("r2d2").getBlueprint();

        assertEquals("R2-D2 (Artoo-Detoo)", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals("Feisty. Loyal. Heroic. Insecure. Rebel spy. Excels at trouble. Incorrigible counterpart of a mindless philosopher. Has picked up a slight flutter. A bit eccentric.", card.getLore());
        assertTrue(card.hasPersona(Persona.R2D2));
        assertEquals(ExpansionSet.SET_1, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DROID);
            add(Icon.A_NEW_HOPE);
            add(Icon.NAV_COMPUTER);
            add(Icon.VIRTUAL_SET_1);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SPY);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void R2D2HasTwoDestinies() {
        var scn = GetScenario();
        assertEquals(2, scn.GetLSCard("r2d2").getBlueprint().getDestiny(), scn.epsilon);
        assertEquals(5, scn.GetLSCard("r2d2").getBlueprint().getAlternateDestiny(), scn.epsilon);
    }

    @Test
    public void R2D2AboardStarfighterAddsTwoToPowerManeuverAndHyperspeed() {
        //test1: starfighter; test2: not a capital starship
        var scn = Start();
        var tibrin = scn.GetLSCard("tibrin");
        scn.MoveLocationToTable(tibrin);
        scn.MoveCardsToLocation(tibrin, scn.GetLSCard("xwing"), scn.GetLSCard("corvette"));
        var xwing = scn.GetLSCard("xwing");
        var corvette = scn.GetLSCard("corvette");
        int power = scn.GetPower(xwing);
        int maneuver = scn.GetManeuver(xwing);
        int hyperspeed = scn.GetHyperspeed(xwing);
        int corvettePower = scn.GetPower(corvette);
        int corvetteHyperspeed = scn.GetHyperspeed(corvette);
        scn.BoardAsPassenger(xwing, scn.GetLSCard("r2d2"));
        assertEquals(power + 2, scn.GetPower(xwing)); //test1
        assertEquals(maneuver + 2, scn.GetManeuver(xwing));
        assertEquals(hyperspeed + 2, scn.GetHyperspeed(xwing));
        assertEquals(corvettePower, scn.GetPower(corvette));
        scn.BoardAsPassenger(corvette, scn.GetLSCard("r2d2"));
        assertEquals(power, scn.GetPower(xwing));
        assertEquals(corvettePower, scn.GetPower(corvette)); //test2
        assertEquals(corvetteHyperspeed, scn.GetHyperspeed(corvette));
    }

    @Test
    public void R2D2PresentWithScompLinkAddsOneLightSideIconHere() {
        //test1: with a Scomp link; test2: without; test3: aboard a starship there that has a Scomp link itself
        var scn = Start();
        var bay = scn.GetDSStartingLocation();
        var cantina = scn.GetDSCard("cantina");
        scn.MoveLocationToTable(cantina);
        int bayIcons = scn.GetIconCount(bay, Icon.LIGHT_FORCE);
        int cantinaIcons = scn.GetIconCount(cantina, Icon.LIGHT_FORCE);
        scn.MoveCardsToLocation(bay, scn.GetLSCard("r2d2"));
        assertEquals(bayIcons + 1, scn.GetIconCount(bay, Icon.LIGHT_FORCE)); //test1
        assertEquals(cantinaIcons, scn.GetIconCount(cantina, Icon.LIGHT_FORCE));
        scn.MoveCardsToLocation(cantina, scn.GetLSCard("r2d2"));
        assertEquals(cantinaIcons, scn.GetIconCount(cantina, Icon.LIGHT_FORCE)); //test2
        scn.MoveCardsToLocation(bay, scn.GetLSCard("xwing"));
        scn.BoardAsPassenger(scn.GetLSCard("xwing"), scn.GetLSCard("r2d2"));
        assertEquals(bayIcons + 1, scn.GetIconCount(bay, Icon.LIGHT_FORCE)); //test3
    }

    private VirtualTableScenario Battle(PhysicalCardImpl[] sites, VirtualTableScenario scn) {
        scn.MoveCardsToLocation(sites[0], scn.GetLSCard("r2d2"));
        scn.MoveCardsToLocation(sites[1], scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(sites[1]);
        return scn;
    }

    private int TimesOffered(VirtualTableScenario scn, boolean use) {
        int offered = 0;
        for (int i = 0; i < 60 && scn.IsActiveBattle(); i++) {
            if (Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("r2d2"), "Subtract 1")) {
                offered++;
                if (use) {
                    scn.LSUseCardAction(scn.GetLSCard("r2d2"), "Subtract 1");
                    continue;
                }
            }
            Step(scn);
        }
        return offered;
    }

    @Test
    public void R2D2MaySubtractOneFromJustDrawnDestinyInBattleAtSameSite() {
        //test1: costs 1 Force and lowers the total by 1; test2: once per turn, although both players draw
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("core"));
        Battle(new PhysicalCardImpl[]{scn.GetDSCard("core"), scn.GetDSCard("core")}, scn);
        scn.PrepareDSDestiny(5);
        for (int i = 0; i < 20 && !(Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("r2d2"), "Subtract 1") && scn.GetDSBattleDestinyCount() > 0); i++) Step(scn);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("r2d2"), "Subtract 1");
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetLSForcePileCount()); //test1
        assertEquals(0, TimesOffered(scn, true)); //test2
    }

    @Test
    public void R2D2MaySubtractFromDestinyInBattleAtRelatedInteriorSite() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("core"));
        scn.MoveLocationToTable(scn.GetDSCard("warroom"));
        assertTrue(TimesOffered(Battle(new PhysicalCardImpl[]{scn.GetDSCard("core"), scn.GetDSCard("warroom")}, scn), false) > 0);
    }

    @Test
    public void R2D2MayNotSubtractInBattleAtRelatedExteriorOrUnrelatedSiteOrWithoutScompLink() {
        //test1: related exterior site; test2: unrelated interior site; test3: no Scomp link here
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("wastes"));
        assertEquals(0, TimesOffered(Battle(new PhysicalCardImpl[]{scn.GetDSStartingLocation(), scn.GetDSCard("wastes")}, scn), false)); //test1
        scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("core"));
        assertEquals(0, TimesOffered(Battle(new PhysicalCardImpl[]{scn.GetDSStartingLocation(), scn.GetDSCard("core")}, scn), false)); //test2
        scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("cantina"));
        assertEquals(0, TimesOffered(Battle(new PhysicalCardImpl[]{scn.GetDSCard("cantina"), scn.GetDSCard("cantina")}, scn), false)); //test3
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
