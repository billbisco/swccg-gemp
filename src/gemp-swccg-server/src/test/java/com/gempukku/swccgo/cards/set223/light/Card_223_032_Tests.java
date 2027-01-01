package com.gempukku.swccgo.cards.set223.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_223_032_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("boushh", "223_32");
                    put("han", "1_11");
                    put("trooper", "1_28");
                    put("chewie", "10_3"); // Chewbacca, Protector
                    put("luke", "1_19");
                    put("loves", "6_75"); // Someone Who Loves You
                    put("card1", "1_72");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void BoushhStatsAreCorrect() {
        /**
         * Title: Boushh
         * Side: Light
         * Type: Rebel
         * Uniqueness: UNIQUE
         * Destiny: 1
         * Deploy: 4
         * Power: 4
         * Ability: 4
         * Armor: 5
         * Forfeit: 6
         * Icons: Rebel, Premium, Jabbas Palace, Pilot, Warrior, Virtual Set 23
         * Keywords: Spy, Female
         * Species: Alderaanian
         * Persona: Leia
         * Set: Virtual Set 23
         * Lore: Leia obtained the armor of a notorious mercenary to sneak onto Coruscant. She later assumed the same role to spy on Jabba. Fearless and inventive. Jabba's kind of scum.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("boushh").getBlueprint();

        assertEquals("Boushh", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(4, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getArmor(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        assertEquals("Leia obtained the armor of a notorious mercenary to sneak onto Coruscant. She later assumed the same role to spy on Jabba. Fearless and inventive. Jabba's kind of scum.", card.getLore());
        assertEquals(Species.ALDERAANIAN, card.getSpecies());
        assertTrue(card.hasPersona(Persona.LEIA));
        assertEquals(ExpansionSet.SET_23, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.PREMIUM);
            add(Icon.JABBAS_PALACE);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_23);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SPY);
            add(Keyword.FEMALE);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario DeployBoushh(boolean frozenHanHere) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(frozenHanHere ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation(), scn.GetLSCard("han"));
        scn.FreezeCard(scn.GetLSCard("han"));
        scn.MoveCardsToLSHand(scn.GetLSCard("boushh"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(8);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("boushh"));
        scn.LSChooseCard(scn.GetDSStartingLocation());
        for (int i = 0; i < 12 && !scn.AwaitingDSDeployPhaseActions(); i++) Step(scn);
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("boushh"));
        return scn;
    }

    @Test
    public void BoushhDeployedToSiteOfFrozenHanMayNotBattleUntilYourNextTurn() {
        //test1: neither player may start a battle with her; test2: from your next turn on you may
        var scn = DeployBoushh(true);
        scn.SkipToPhase(Phase.BATTLE);
        assertFalse(scn.LSCanInitiateBattle(scn.GetDSStartingLocation())); //test1
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        assertFalse(scn.DSCanInitiateBattle(scn.GetDSStartingLocation()));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        assertTrue(scn.LSCanInitiateBattle(scn.GetDSStartingLocation())); //test2
    }

    @Test
    public void BoushhMayBattleIfFrozenHanIsElsewhere() {
        var scn = DeployBoushh(false);
        scn.SkipToPhase(Phase.BATTLE);
        assertTrue(scn.LSCanInitiateBattle(scn.GetDSStartingLocation()));
    }

    @Test
    public void BoushhMakesYourCharactersHereImmuneToImperialBarrier() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("boushh"), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("trooper"));
        assertTrue(ImmuneTo(scn, scn.GetLSCard("boushh"), "Imperial Barrier"));
        assertTrue(ImmuneTo(scn, scn.GetLSCard("luke"), "Imperial Barrier"));
        assertFalse(ImmuneTo(scn, scn.GetLSCard("trooper"), "Imperial Barrier"));
        assertFalse(ImmuneTo(scn, scn.GetDSCard("vader"), "Imperial Barrier"));
    }

    private VirtualTableScenario Battle(String companion) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("boushh"), scn.GetLSCard(companion), scn.GetDSCard("vader"));
        scn.EnsureDSForcePile(3);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.DSPass();
        return scn;
    }

    @Test
    public void BoushhInBattleWithChewieMayAddOneDestinyToAttritionOncePerBattle() {
        //test1: one destiny; test2: once
        var scn = Battle("chewie");
        scn.LSUseCardAction(scn.GetLSCard("boushh"), "attrition");
        scn.PassAllResponses();
        assertEquals(1, scn.game().getModifiersQuerying().getNumDestinyDrawsToAttritionOnly(scn.gameState(), VirtualTableScenario.LS, false, false)); //test1
        scn.DSPass();
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("boushh"), "attrition")); //test2
    }

    @Test
    public void BoushhAddsNoDestinyToAttritionWithoutChewie() {
        var scn = Battle("luke");
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("boushh"), "attrition"));
    }

    @Test
    public void BoushhTakesSomeoneWhoLovesYouIntoHandOncePerGame() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("boushh"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("loves"), scn.GetLSCard("card1"));
        scn.LSUseCardAction(scn.GetLSCard("boushh"), "Take Someone");
        scn.PassAllResponses();
        assertTrue(LSMayChoose(scn, "loves"));
        assertTrue(LSOnlySees(scn, "card1"));
        scn.LSChooseCard(scn.GetLSCard("loves"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("loves"));
        scn.SkipToDSTurn();
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("boushh"), "Take Someone"));
    }

    private boolean LSOnlySees(VirtualTableScenario scn, String card) {
        return !mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card))
                && scn.GetADParamAsList(VirtualTableScenario.LS, "blueprintId").contains(scn.GetLSCard(card).getBlueprintId(true));
    }

    private boolean ImmuneTo(VirtualTableScenario scn, PhysicalCardImpl card, String title) {
        return scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), card, title);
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
        else if (prompt.startsWith("Choose card to p")) scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (scn.GetAwaitingDecisionParams(decider).containsKey("results")) scn.PlayerDecided(decider, "0");
        else scn.PlayerPass(decider);
    }
}
