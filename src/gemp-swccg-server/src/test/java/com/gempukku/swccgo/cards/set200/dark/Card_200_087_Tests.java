package com.gempukku.swccgo.cards.set200.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_200_087_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("master", "110_2"); // Master Luke
                    put("jedi", "9_24"); // Luke Skywalker, Jedi Knight
                    put("obiwan", "1_21");
                    put("saber", "1_155"); // Jedi Lightsaber
                    put("han", "1_11"); // Han Solo (smuggler)
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("ponda", "200_87");
                    put("evazan", "1_172"); // Dr. Evazan (smuggler, alien)
                    put("abyssin", "6_91"); // Abyssin (alien)
                    put("st1", "1_194");
                    put("tie", "1_304"); // TIE Fighter
                    put("kessel", "1_288");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void PondaBabaStatsAreCorrect() {
        /**
         * Title: Ponda Baba
         * Side: Dark
         * Type: Alien
         * Uniqueness: UNIQUE
         * Destiny: 3
         * Deploy: 2
         * Power: 2
         * Ability: 2
         * Forfeit: 3
         * Icons: Alien, Pilot, Warrior, Virtual Set 0
         * Keywords: Smuggler
         * Species: Aqualish
         * Set: Virtual Set 0
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("ponda").getBlueprint();

        assertEquals("Ponda Baba", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(Species.AQUALISH, card.getSpecies());
        assertEquals(ExpansionSet.SET_0, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_0);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SMUGGLER);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void PondaBabaAddsTwoToPowerOfAnythingHePilots() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("kessel"));
        scn.MoveCardsToLocation(scn.GetDSCard("kessel"), scn.GetDSCard("tie"));
        float before = scn.GetPower(scn.GetDSCard("tie"));
        scn.BoardAsPilot(scn.GetDSCard("tie"), scn.GetDSCard("ponda"));
        assertEquals(before + 2, scn.GetPower(scn.GetDSCard("tie")), scn.epsilon);
    }

    private VirtualTableScenario AtLightWeapons(boolean pondaThere, String light) {
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard(light), scn.GetDSCard("abyssin"), scn.GetDSCard("st1"));
        if (pondaThere) scn.MoveCardsToLocation(site, scn.GetDSCard("ponda"));
        scn.AttachCardsTo(scn.GetLSCard(light), scn.GetLSCard("saber"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(4);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        return scn;
    }

    private boolean SaberMayTargetAlien(boolean pondaThere, String light) {
        var scn = AtLightWeapons(pondaThere, light);
        scn.LSUseCardAction(scn.GetLSCard("saber"), "Fire");
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetDSCard("st1")));
        return !scn.LSHasCardChoiceNotAvailable(scn.GetDSCard("abyssin"));
    }

    @Test
    public void PondaBabaKeepsNonJediLukeFromSwingingLightsaberAtAliens() {
        //test1: Luke; test2: without Ponda Baba; test3: Luke who is a Jedi, and Obi-Wan
        assertFalse(SaberMayTargetAlien(true, "luke")); //test1
        assertTrue(SaberMayTargetAlien(false, "luke")); //test2
        assertTrue(SaberMayTargetAlien(true, "jedi")); //test3
        assertTrue(SaberMayTargetAlien(true, "obiwan"));
    }

    @Test
    public void PondaBabaKeepsMasterLukeFromReturningAliensToHand() {
        //test1: without Ponda Baba; test2: with him
        var scn = AtLightWeapons(false, "master");
        assertTrue(scn.LSCardActionAvailable(scn.GetLSCard("master"), "hand")); //test1
        scn = AtLightWeapons(true, "master");
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("master"), "hand")); //test2
    }

    private VirtualTableScenario AtDarkWeapons(String light, String companion) {
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard(light), scn.GetDSCard("ponda"), scn.GetDSCard(companion));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        return scn;
    }

    @Test
    public void PondaBabaAddsOneDestinyToAttritionWithASmuggler() {
        var scn = AtDarkWeapons("trooper", "evazan");
        scn.DSUseCardAction(scn.GetDSCard("ponda"), "destiny to attrition");
        scn.PassAllResponses();
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("ponda"), "forfeit")); //either, not both
        for (int i = 0; i < 60 && !scn.IsReachedDamageSegment(); i++) {
            if (scn.GetDecidingPlayer().equals(VirtualTableScenario.DS)) scn.PrepareDSDestiny(3);
            Step(scn);
        }
        assertEquals(6, scn.GetUnpaidLSAttrition()); //a battle destiny of 3 and a destiny of 3
    }

    @Test
    public void PondaBabaMayMakeSmugglerForfeitZero() {
        var scn = AtDarkWeapons("han", "evazan");
        scn.DSUseCardAction(scn.GetDSCard("ponda"), "forfeit");
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetLSCard("han"), scn.GetDSCard("evazan")));
        scn.DSChooseCard(scn.GetLSCard("han"));
        scn.PassAllResponses();
        assertEquals(0, scn.GetForfeit(scn.GetLSCard("han")), scn.epsilon);
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("ponda"), "attrition"));
    }

    @Test
    public void PondaBabaNeedsAnotherSmuggler() {
        var scn = AtDarkWeapons("trooper", "st1");
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("ponda")));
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
        else scn.PlayerPass(decider);
    }
}
