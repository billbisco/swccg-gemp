package com.gempukku.swccgo.cards.set224.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_224_017_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("jaxxon", "224_17");
                    put("blaster", "1_152");
                    put("scoutBlaster", "8_85"); // BlasTech E-11B Blaster Rifle (deploys on a scout warrior)
                    put("saber", "1_155"); // Jedi Lightsaber
                    put("luke", "1_19");
                    put("cloudcity", "5_80"); // Cloud City: Guest Quarters
                }},
                new HashMap<>() {{
                    put("enforcement", "201_30"); // Imperial Enforcement (V)
                    put("rifle", "1_312"); // Blaster Rifle
                    put("dsaber", "1_324"); // Dark Jedi Lightsaber
                    put("trooper", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void JaxxonTTumperakkiStatsAreCorrect() {
        /**
         * Title: Jaxxon T. Tumperakki
         * Side: Light
         * Type: Alien
         * Uniqueness: UNIQUE
         * Destiny: 3
         * Deploy: 3
         * Power: 3
         * Ability: 3
         * Forfeit: 5
         * Icons: Alien, Pilot, Warrior, Virtual Set 24
         * Keywords: Gambler, Smuggler, Thief, Mercenary
         * Species: Lepi
         * Persona: Jaxxon
         * Set: Virtual Set 24
         * Lore: Lepi gambler, smuggler, and thief. Star-Hopper mercenary.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("jaxxon").getBlueprint();

        assertEquals("Jaxxon T. Tumperakki", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals("Lepi gambler, smuggler, and thief. Star-Hopper mercenary.", card.getLore());
        assertEquals(Species.LEPI, card.getSpecies());
        assertTrue(card.hasPersona(Persona.JAXXON));
        assertEquals(ExpansionSet.SET_24, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_24);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GAMBLER);
            add(Keyword.SMUGGLER);
            add(Keyword.THIEF);
            add(Keyword.MERCENARY);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void JaxxonTTumperakkiHasTwoWarriorIcons() {
        var scn = GetScenario();
        assertEquals(2, scn.GetIconCount(scn.GetLSCard("jaxxon"), Icon.WARRIOR));
        assertEquals(1, scn.GetIconCount(scn.GetLSCard("jaxxon"), Icon.PILOT));
    }

    @Test
    public void JaxxonTTumperakkiDeploysMinusOneToCloudCity() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("cloudcity"));
        scn.MoveCardsToLSHand(scn.GetLSCard("jaxxon"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.DrainLSForcePileTo(0);
        scn.LSActivateForceCheat(2);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("jaxxon"));
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetDSStartingLocation()));
        scn.LSChooseCard(scn.GetLSCard("cloudcity"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("cloudcity"), scn.GetLSCard("jaxxon"));
        assertEquals(0, scn.GetLSForcePileCount());
    }

    @Test
    public void JaxxonTTumperakkiMayCarryAndFireAnyBlaster() {
        //test1: a blaster for scouts only may deploy on Jaxxon, not on Luke; test2: he may fire it
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("jaxxon"), scn.GetLSCard("luke"), scn.GetDSCard("trooper"));
        scn.MoveCardsToLSHand(scn.GetLSCard("scoutBlaster"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSActivateForceCheat(4);
        scn.LSDeployCard(scn.GetLSCard("scoutBlaster"));
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetLSCard("luke")));
        scn.LSChooseCard(scn.GetLSCard("jaxxon"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("jaxxon"), scn.GetLSCard("scoutBlaster"))); //test1
        StepTo(scn, VirtualTableScenario.LS, Phase.BATTLE);
        scn.LSInitiateBattle(site);
        scn.PassAllResponses();
        assertTrue(scn.LSCardActionAvailable(scn.GetLSCard("scoutBlaster"), "Fire")); //test2
    }

    private VirtualTableScenario WithBlastersInLostPiles() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("jaxxon"), scn.GetLSCard("luke"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("blaster"), scn.GetLSCard("saber"));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("rifle"), scn.GetDSCard("dsaber"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSActivateForceCheat(4);
        return scn;
    }

    @Test
    public void JaxxonTTumperakkiDeploysBlasterFromLostPileOncePerGame() {
        //test1: a blaster, not a lightsaber; test2: at its cost; test3: once per game
        var scn = WithBlastersInLostPiles();
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("jaxxon"), "Search Lost Pile");
        scn.LSChooseCard(scn.GetTopOfLSLostPile());
        scn.PassAllResponses();
        assertTrue(LSOnlySees(scn, "saber")); //test1
        scn.LSChooseCard(scn.GetLSCard("blaster"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("jaxxon"), scn.GetLSCard("blaster")));
        assertEquals(force - 1, scn.GetLSForcePileCount()); //test2
        scn.SkipToDSTurn();
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("jaxxon"), "Search Lost Pile")); //test3
    }

    @Test
    public void JaxxonTTumperakkiMayStealBlasterFromOpponentsLostPile() {
        var scn = WithBlastersInLostPiles();
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("jaxxon"), "Search Lost Pile");
        scn.LSChooseCard(scn.GetTopOfDSLostPile());
        scn.PassAllResponses();
        scn.LSChooseCard(scn.GetDSCard("rifle"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("jaxxon"), scn.GetDSCard("rifle")));
        assertEquals(VirtualTableScenario.LS, scn.GetDSCard("rifle").getOwner());
        assertEquals(force, scn.GetLSForcePileCount());
    }

    @Test
    public void JaxxonTTumperakkiSuspendsImperialEnforcementAtOpponentsBattleground() {
        //test1: at opponent's battleground site; test2: not at your own
        var scn = Start();
        scn.MoveCardsToSideOfTable(scn.GetDSCard("enforcement"));
        assertFalse(scn.GetDSCard("enforcement").isSuspended());
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("jaxxon"));
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.GetDSCard("enforcement").isSuspended()); //test1
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("jaxxon"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.GetDSCard("enforcement").isSuspended()); //test2
    }

    private boolean LSOnlySees(VirtualTableScenario scn, String card) {
        return !mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card))
                && scn.GetADParamAsList(VirtualTableScenario.LS, "blueprintId").contains(scn.GetLSCard(card).getBlueprintId(true));
    }

    private void StepTo(VirtualTableScenario scn, String player, Phase phase) {
        for (int i = 0; i < 300 && !(scn.GetCurrentPlayer().equals(player) && scn.GetCurrentPhase() == phase
                && player.equals(scn.GetDecidingPlayer()) && scn.DecisionAvailable(player, " action or Pass")); i++) Step(scn);
        assertEquals(player, scn.GetCurrentPlayer());
        assertEquals(phase, scn.GetCurrentPhase());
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
