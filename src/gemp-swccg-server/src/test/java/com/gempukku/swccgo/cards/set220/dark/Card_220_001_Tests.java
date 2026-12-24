package com.gempukku.swccgo.cards.set220.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_220_001_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("ben", "15_9"); // Old Ben Kenobi
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("bib", "220_1");
                    put("jabba", "112_14"); // Mighty Jabba
                    put("chamber", "6_162"); // Jabba's Palace: Audience Chamber
                    put("cantina", "1_290"); // Tatooine: Cantina
                    put("bay", "12_166"); // Coruscant: Docking Bay
                    put("ponda", "1_190"); // Ponda Baba (alien)
                    put("evazan", "1_172"); // Dr. Evazan (alien)
                    put("puhr", "1_171"); // Djas Puhr (alien)
                    put("storm", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void BibFortunaHeirToThePalaceStatsAreCorrect() {
        /**
         * Title: Bib Fortuna, Heir To The Palace
         * Side: Dark
         * Type: Alien
         * Uniqueness: UNIQUE
         * Destiny: 1
         * Deploy: 4
         * Power: 2
         * Ability: 1
         * Forfeit: 3
         * Icons: Alien, Virtual Set 20
         * Keywords: Leader, Gangster
         * Species: Twilek
         * Persona: Bib
         * Set: Virtual Set 20
         * Lore: Twi'lek gangster. Leader. Plotted to kill Jabba.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("bib").getBlueprint();

        assertEquals("Bib Fortuna, Heir To The Palace", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals("Twi'lek gangster. Leader. Plotted to kill Jabba.", card.getLore());
        assertEquals(Species.TWILEK, card.getSpecies());
        assertTrue(card.hasPersona(Persona.BIB));
        assertEquals(ExpansionSet.SET_20, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.VIRTUAL_SET_20);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
            add(Keyword.GANGSTER);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void BibFortunaHeirToThePalaceCancelsJabbasGameText() {
        for (boolean bib : new boolean[]{true, false}) {
            var scn = Start();
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("jabba"));
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("storm"));
            if (bib) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("bib"));
            scn.SkipToPhase(Phase.CONTROL);
            assertEquals(bib, scn.GetDSCard("jabba").isGameTextCanceled());
        }
    }

    private int DestinyToAttrition(String... companions) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("bib"), scn.GetLSCard("ben"));
        for (String name : companions) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard(name));
        scn.EnsureDSForcePile(3);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        return scn.game().getModifiersQuerying().getNumDestinyDrawsToAttritionOnly(scn.gameState(), VirtualTableScenario.DS, false, false);
    }

    @Test
    public void BibFortunaHeirToThePalaceAddsOneDestinyToAttritionWithTwoAliens() {
        assertEquals(1, DestinyToAttrition("ponda", "evazan"));
        assertEquals(1, DestinyToAttrition("ponda", "evazan", "puhr"));
        assertEquals(0, DestinyToAttrition("ponda", "storm"));
    }

    private int Drain(boolean atChamber, String site) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("chamber"));
        scn.MoveLocationToTable(scn.GetDSCard("cantina"));
        scn.MoveLocationToTable(scn.GetDSCard("bay"));
        scn.MoveCardsToLocation(atChamber ? scn.GetDSCard("chamber") : scn.GetLSStartingLocation(), scn.GetDSCard("bib"));
        if (!site.equals("chamber")) scn.MoveCardsToLocation(scn.GetDSCard(site), scn.GetDSCard("storm"));
        scn.SkipToPhase(Phase.CONTROL);
        return DSDrain(scn, scn.GetDSCard(site));
    }

    @Test
    public void BibFortunaHeirToThePalaceAtAudienceChamberAddsOneToYourForceDrainsAtOtherTatooineBattlegrounds() {
        //test1: at another Tatooine battleground; test2: not here; test3: not elsewhere
        assertEquals(Drain(false, "cantina") + 1, Drain(true, "cantina")); //test1
        assertEquals(1, Drain(true, "chamber")); //test2
        assertEquals(1, Drain(true, "bay")); //test3
    }

    private VirtualTableScenario OpponentDeploys(boolean atChamber, String character, boolean here) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("chamber"));
        scn.MoveCardsToLocation(scn.GetDSCard("chamber"), atChamber ? scn.GetDSCard("bib") : scn.GetDSCard("storm"));
        scn.MoveCardsToLocation(scn.GetDSCard("chamber"), scn.GetLSCard("ben"));
        if (!atChamber) scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("bib"));
        scn.MoveCardsToLSHand(scn.GetLSCard(character));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(4);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard(character));
        scn.LSChooseCard(here ? scn.GetDSCard("chamber") : scn.GetLSStartingLocation());
        for (int i = 0; i < 12 && !scn.AwaitingDSDeployPhaseActions() && !Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("bib"), "Activate 1 Force"); i++) Step(scn);
        return scn;
    }

    @Test
    public void BibFortunaHeirToThePalaceAtAudienceChamberMayActivateOneForceWhenOpponentDeploysCharacterHere() {
        var scn = OpponentDeploys(true, "trooper", true);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("bib"), "Activate 1 Force");
        scn.PassAllResponses();
        assertEquals(force + 1, scn.GetDSForcePileCount());
    }

    @Test
    public void BibFortunaHeirToThePalaceActivatesNothingForCharacterDeployedElsewhere() {
        assertTrue(OpponentDeploys(true, "trooper", false).AwaitingDSDeployPhaseActions());
        assertTrue(OpponentDeploys(false, "trooper", false).AwaitingDSDeployPhaseActions());
    }

    private int DSDrain(VirtualTableScenario scn, PhysicalCardImpl location) {
        scn.DSForceDrainAt(location);
        scn.PassResponses("FORCE_DRAIN_INITIATED");
        int amount = scn.GetForceDrainTotal();
        scn.PassAllResponses();
        while (scn.AwaitingLSForceLossPayment()) {
            scn.LSPayForceLossFromReserveDeck();
            scn.PassAllResponses();
        }
        return amount;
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
