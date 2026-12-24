package com.gempukku.swccgo.cards.set601.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.decisions.AwaitingDecisionType;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_601_009_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("blaster", "1_152");
                    put("clash", "5_38"); // Clash Of Sabers
                    put("saber", "1_155");
                    put("dodo", "1_30"); // Shistavanen Wolfman (alien)
                }},
                new HashMap<>() {{
                    put("jabba", "601_9");
                    put("bib", "225_1"); // Bib Fortuna (alien leader)
                    put("trevagg", "1_176"); // Feltipern Trevagg
                    put("fett", "13_59"); // Boba Fett, Bounty Hunter ([Maintenance])
                    put("st1", "1_194");
                    put("scum", "6_149"); // Scum And Villainy
                    put("other", "1_228");
                    put("chamber", "6_162"); // Jabba's Palace: Audience Chamber
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void JabbaTheHuttStatsAreCorrect() {
        /**
         * Title: Jabba The Hutt
         * Side: Dark
         * Type: Alien
         * Uniqueness: UNIQUE
         * Destiny: 1
         * Deploy: 4
         * Power: 3
         * Ability: 4
         * Forfeit: 7
         * Icons: Alien, Jabbas Palace, Legacy Block 3
         * Keywords: Gangster, Leader
         * Species: Hutt
         * Persona: Jabba
         * Set: Legacy
         * Lore: Jabba Desilijic Tiure. Male heir to Zorba the Hutt. Gangster. Leader of one of the largest criminal organizations in the galaxy. Over six hundred years old.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("jabba").getBlueprint();

        assertEquals("Jabba The Hutt", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(4, card.getAbility(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        assertEquals("Jabba Desilijic Tiure. Male heir to Zorba the Hutt. Gangster. Leader of one of the largest criminal organizations in the galaxy. Over six hundred years old.", card.getLore());
        assertEquals(Species.HUTT, card.getSpecies());
        assertTrue(card.hasPersona(Persona.JABBA));
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.JABBAS_PALACE);
            add(Icon.LEGACY_BLOCK_3);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GANGSTER);
            add(Keyword.LEADER);
        }});
    }

    private VirtualTableScenario Start(String... companions) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("jabba"));
        for (String name : companions) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard(name));
        return scn;
    }

    @Test
    public void JabbaTheHuttIsImmuneToAttritionWithYourAlienLeader() {
        assertFalse(FullyImmune(Start(), Start().GetDSCard("jabba")));
        var scn = Start("trevagg");
        assertFalse(FullyImmune(scn, scn.GetDSCard("jabba")));
        scn = Start("bib");
        assertTrue(FullyImmune(scn, scn.GetDSCard("jabba")));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("bib"));
        assertFalse(FullyImmune(scn, scn.GetDSCard("jabba")));
    }

    private boolean WeaponMayTarget(String companion) {
        var scn = Start(companion);
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("blaster"));
        scn.LSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("blaster"), "Fire");
        scn.LSUseCardAction(scn.GetLSCard("blaster"), "Fire");
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetDSCard(companion)));
        return scn.LSHasCardChoiceAvailable(scn.GetDSCard("jabba"));
    }

    @Test
    public void JabbaTheHuttMayNotBeTargetedByWeaponsWithYourAlienLeader() {
        assertTrue(WeaponMayTarget("trevagg"));
        assertFalse(WeaponMayTarget("bib"));
    }

    private boolean InterruptMayTarget(String companion) {
        var scn = Start(companion, "st1");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("saber"));
        scn.MoveCardsToLSHand(scn.GetLSCard("clash"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(scn.GetLSCard("clash"));
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetDSCard("st1")));
        return scn.LSHasCardChoiceAvailable(scn.GetDSCard("jabba"));
    }

    @Test
    public void JabbaTheHuttMayNotBeTargetedByInterruptsWithYourAlienLeader() {
        assertTrue(InterruptMayTarget("trevagg"));
        assertFalse(InterruptMayTarget("bib"));
    }

    @Test
    public void JabbaTheHuttDeploysScumAndVillainy() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("chamber"));
        var jabba = scn.GetDSCard("jabba");
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(6);
        assertFalse(scn.DSCardActionAvailable(jabba, "Scum And Villainy"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("scum"), scn.GetDSCard("other"));
        scn.DSUseCardAction(jabba, "Scum And Villainy");
        for (int i = 0; i < 8 && !scn.IsAttachedTo(scn.GetDSCard("chamber"), scn.GetDSCard("scum")); i++) {
            assertFalse(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("other")));
            if (mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("scum"))) scn.DSChooseCard(scn.GetDSCard("scum"));
            else if (mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("chamber"))) scn.DSChooseCard(scn.GetDSCard("chamber"));
            else Step(scn);
        }
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("chamber"), scn.GetDSCard("scum")));
    }

    @Test
    public void JabbaTheHuttDoublesPowerOfOneOtherAlienPresentDuringBattle() {
        //test1: any other alien without [Maintenance] present; test2: costs 1 Force; test3: once per battle; test4: only for the battle
        var scn = Start("trevagg", "fett", "st1");
        var site = scn.GetDSStartingLocation();
        var jabba = scn.GetDSCard("jabba");
        scn.MoveCardsToLocation(site, scn.GetLSCard("dodo"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(6);
        assertFalse(scn.DSCardActionAvailable(jabba, "Double"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        PassUntil(scn, VirtualTableScenario.DS, jabba, "Double");
        int pile = scn.GetDSForcePileCount();
        int power = scn.GetPower(scn.GetDSCard("trevagg"));
        scn.DSUseCardAction(jabba, "Double");
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetDSCard("trevagg"), scn.GetLSCard("dodo"))); //test1
        assertFalse(scn.DSHasCardChoiceAvailable(jabba));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("fett")));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("st1")));
        scn.DSChooseCard(scn.GetDSCard("trevagg"));
        scn.PassAllResponses();
        assertEquals(power * 2, scn.GetPower(scn.GetDSCard("trevagg")));
        assertEquals(pile - 1, scn.GetDSForcePileCount()); //test2
        for (int i = 0; i < 60 && scn.IsActiveBattle() && !scn.IsReachedDamageSegment(); i++) {
            assertFalse(Offered(scn, VirtualTableScenario.DS, jabba, "Double")); //test3
            Step(scn);
        }
        var trevagg = scn.GetDSCard("trevagg");
        FinishBattle(scn);
        if (trevagg.getZone() == Zone.AT_LOCATION) assertEquals(power, scn.GetPower(trevagg)); //test4
    }

    private boolean FullyImmune(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card) == Float.MAX_VALUE;
    }

    private void FinishBattle(VirtualTableScenario scn) {
        for (int i = 0; i < 60 && scn.IsActiveBattle(); i++) Step(scn);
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
        else if (scn.GetAwaitingDecision(decider).getDecisionType() == AwaitingDecisionType.MULTIPLE_CHOICE) scn.PlayerDecided(decider, "0");
        else scn.PlayerPass(decider);
    }

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }

    private void PassUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        for (int i = 0; i < 40 && !Offered(scn, player, card, text); i++) {
            Step(scn);
        }
        assertTrue(Offered(scn, player, card, text));
    }
}
