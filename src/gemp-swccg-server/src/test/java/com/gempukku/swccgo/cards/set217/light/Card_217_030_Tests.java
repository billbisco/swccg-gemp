package com.gempukku.swccgo.cards.set217.light;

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

public class Card_217_030_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("bokatan", "217_30");
                    put("mandalorian", "216_30"); // Heavy Infantry Mandalorian
                    put("han", "1_11");
                    put("rifle", "1_152"); // Blaster
                    put("rifle2", "1_152");
                }},
                new HashMap<>() {{
                    put("tagge", "1_178"); // General Tagge (forfeit +1 for each Imperial trooper here)
                    put("st1", "1_194");
                    put("hunter", "1_317");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void BoKatanStatsAreCorrect() {
        /**
         * Title: Bo-Katan
         * Side: Light
         * Type: Alien
         * Uniqueness: UNIQUE
         * Destiny: 2
         * Deploy: 3
         * Power: 3
         * Ability: 3
         * Armor: 5
         * Forfeit: 5
         * Icons: Alien, Pilot, Warrior, Virtual Set 17
         * Keywords: Female, Leader, Scout
         * Species: Mandalorian
         * Persona: Bo Katan
         * Set: Virtual Set 17
         * Lore: Female Mandalorian leader and scout.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("bokatan").getBlueprint();

        assertEquals("Bo-Katan", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getArmor(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals("Female Mandalorian leader and scout.", card.getLore());
        assertEquals(Species.MANDALORIAN, card.getSpecies());
        assertTrue(card.hasPersona(Persona.BO_KATAN));
        assertEquals(ExpansionSet.SET_17, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_17);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
            add(Keyword.LEADER);
            add(Keyword.SCOUT);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private boolean Immune(VirtualTableScenario scn, PhysicalCardImpl card, String title) {
        return scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), card, title);
    }

    @Test
    public void BoKatanMakesYourMandaloriansHereImmuneToImperialBarrierAndStunningLeader() {
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("bokatan"), scn.GetLSCard("mandalorian"), scn.GetLSCard("han"));
        for (String title : new String[]{Title.Imperial_Barrier, Title.Stunning_Leader}) {
            assertTrue(Immune(scn, scn.GetLSCard("bokatan"), title));
            assertTrue(Immune(scn, scn.GetLSCard("mandalorian"), title));
            assertFalse(Immune(scn, scn.GetLSCard("han"), title));
        }
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("mandalorian"));
        assertFalse(Immune(scn, scn.GetLSCard("mandalorian"), Title.Imperial_Barrier));
    }

    @Test
    public void BoKatanBlastersDeployAndFireForFreeOnHer() {
        //test1: a Blaster Rifle deploys for free on her, but not on Han; test2: it fires for free
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("bokatan"), scn.GetLSCard("han"), scn.GetDSCard("st1"));
        scn.MoveCardsToLSHand(scn.GetLSCard("rifle"), scn.GetLSCard("rifle2"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.DrainLSForcePileTo(0);
        scn.LSActivateForceCheat(6);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard("rifle"));
        scn.LSChooseCard(scn.GetLSCard("bokatan"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("bokatan"), scn.GetLSCard("rifle")));
        assertEquals(force, scn.GetLSForcePileCount()); //test1
        scn.DSPass();
        scn.LSDeployCard(scn.GetLSCard("rifle2"));
        scn.LSChooseCard(scn.GetLSCard("han"));
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetLSForcePileCount());
        StepTo(scn, VirtualTableScenario.LS, Phase.BATTLE);
        scn.LSInitiateBattle(site);
        scn.PassAllResponses();
        force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("rifle"));
        scn.LSChooseCard(scn.GetDSCard("st1"));
        scn.PassAllResponses();
        assertEquals(force, scn.GetLSForcePileCount()); //test2
    }

    private boolean ForfeitMayBeIncreased(String... companions) {
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("bokatan"), scn.GetDSCard("tagge"), scn.GetDSCard("st1"));
        for (String companion : companions) {
            if (companion.equals("rifle")) scn.AttachCardsTo(scn.GetLSCard("bokatan"), scn.GetLSCard("rifle"));
            else if (companion.equals("hunter")) scn.AttachCardsTo(scn.GetDSCard("st1"), scn.GetDSCard("hunter"));
            else scn.MoveCardsToLocation(site, scn.GetLSCard(companion));
        }
        int forfeit = scn.GetForfeit(scn.GetDSCard("tagge"));
        assertTrue(forfeit == 4 || forfeit == 5);
        return forfeit == 5;
    }

    @Test
    public void BoKatanStopsForfeitIncreasesOfOpponentsCharactersHereWithMandalorianOrYourWeapon() {
        assertTrue(ForfeitMayBeIncreased());
        assertTrue(ForfeitMayBeIncreased("han"));
        assertTrue(ForfeitMayBeIncreased("hunter"));
        assertFalse(ForfeitMayBeIncreased("mandalorian"));
        assertFalse(ForfeitMayBeIncreased("rifle"));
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
        else scn.PlayerPass(decider);
    }
}
