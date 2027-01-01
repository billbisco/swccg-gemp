package com.gempukku.swccgo.cards.set601.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_601_007_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker (not a Jedi)
                    put("ben", "15_9"); // Old Ben Kenobi (Jedi)
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("bounty", "601_7");
                    put("jabba", "112_14"); // Mighty Jabba
                    put("storm", "1_194");
                    put("vader", "1_168");
                    put("cantina", "1_290"); // Tatooine: Cantina (related to Marketplace)
                    put("top", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void HuttBountyStatsAreCorrect() {
        /**
         * Title: Hutt Bounty
         * Side: Dark
         * Type: Effect
         * Subtype: NORMAL
         * Uniqueness: UNIQUE
         * Destiny: 5
         * Icons: Effect, Jabbas Palace, Legacy Block 3
         * Keywords: Bounty, Deploys On Characters
         * Set: Virtual Block 3
         * Lore: 'Chissaa, picha gawanki Chewbacca. Yupon cogorato kama walpa kyess kashung kawa Wookiee.'
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("bounty").getBlueprint();

        assertEquals("Hutt Bounty", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals("'Chissaa, picha gawanki Chewbacca. Yupon cogorato kama walpa kyess kashung kawa Wookiee.'", card.getLore());
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.JABBAS_PALACE);
            add(Icon.LEGACY_BLOCK_3);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BOUNTY);
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario WithBounty(boolean bounty) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("cantina"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("jabba"));
        if (bounty) scn.AttachCardsTo(scn.GetDSCard("jabba"), scn.GetDSCard("bounty"));
        return scn;
    }

    @Test
    public void HuttBountyDeploysOnJabbaOnly() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("jabba"), scn.GetDSCard("vader"), scn.GetLSCard("luke"));
        scn.MoveCardsToDSHand(scn.GetDSCard("bounty"));
        DSReady(scn, 3);
        scn.DSDeployCard(scn.GetDSCard("bounty"));
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetDSCard("jabba")));
        assertTrue(scn.DSHasCardChoicesNotAvailable(scn.GetDSCard("vader"), scn.GetLSCard("luke")));
        scn.DSChooseCard(scn.GetDSCard("jabba"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("jabba"), scn.GetDSCard("bounty")));
    }

    private int BattleDestiny(boolean bounty) {
        var scn = WithBounty(bounty);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("storm"), scn.GetDSCard("top"), scn.GetDSCard("vader"), scn.GetLSCard("trooper"));
        scn.EnsureDSForcePile(2);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetLSStartingLocation());
        scn.SkipToPowerSegment();
        scn.PrepareDSDestiny(3);
        for (int i = 0; i < 40 && scn.GetDSTotalDestiny() == 0; i++) Step(scn);
        return scn.GetDSTotalDestiny();
    }

    @Test
    public void HuttBountyAddsOneToYourBattleDestinyDrawsAnywhere() {
        assertEquals(3 + 1, BattleDestiny(false)); // Vader adds 1 himself
        assertEquals(3 + 1 + 1, BattleDestiny(true));
    }

    private int Generation(boolean bounty, boolean atRelatedSite, boolean contested) {
        var scn = WithBounty(bounty);
        scn.MoveCardsToLocation(atRelatedSite ? scn.GetDSCard("cantina") : scn.GetLSStartingLocation(), scn.GetDSCard("storm"));
        if (contested) scn.MoveCardsToLocation(scn.GetDSCard("cantina"), scn.GetLSCard("trooper"));
        return (int) scn.game().getModifiersQuerying().getTotalForceGeneration(scn.gameState(), VirtualTableScenario.DS);
    }

    @Test
    public void HuttBountyAddsOneForceGenerationAtRelatedSitesYouControl() {
        //test1: a related site you control; test2: same site and an unrelated site do not count; test3: occupied but not controlled
        assertEquals(Generation(false, true, false) + 1, Generation(true, true, false)); //test1
        assertEquals(Generation(false, false, false), Generation(true, false, false)); //test2
        assertEquals(Generation(false, true, true), Generation(true, true, true)); //test3
    }

    private VirtualTableScenario Battle(boolean here) {
        var scn = WithBounty(true);
        scn.MoveCardsToLocation(here ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation(), scn.GetLSCard("luke"), scn.GetLSCard("ben"), scn.GetDSCard("storm"));
        scn.EnsureDSForcePile(3);
        scn.DSStartBattleAndSkipToWeaponsSegment(here ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation());
        return scn;
    }

    @Test
    public void HuttBountyMakesNonJediCharacterPresentWithJabbaPowerZeroDuringBattleHere() {
        //test1: not a Jedi; test2: power = 0; test3: once per battle; test4: until the end of the battle
        var scn = Battle(true);
        scn.DSUseCardAction(scn.GetDSCard("bounty"), "power 0");
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetLSCard("luke"), scn.GetDSCard("storm")));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetLSCard("ben"))); //test1
        scn.DSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        assertEquals(0, scn.GetPower(scn.GetLSCard("luke"))); //test2
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("bounty"), "power 0")); //test3
        for (int i = 0; i < 60 && scn.GetCurrentPhase() == Phase.BATTLE && !scn.LSDecisionAvailable("Choose Battle action"); i++) {
            assertEquals(0, scn.GetPower(scn.GetLSCard("luke")));
            if (scn.DescribeDecision(VirtualTableScenario.DS).contains("battle destiny?")) scn.DSChooseNo(); // no attrition against Luke
            else Step(scn);
        }
        assertEquals(scn.GetLSCard("luke").getBlueprint().getPower(), scn.GetPower(scn.GetLSCard("luke")), scn.epsilon); //test4
    }

    @Test
    public void HuttBountyDoesNothingInBattleElsewhere() {
        var scn = Battle(false);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("bounty"), "power 0"));
    }

    private void DSReady(VirtualTableScenario scn, int force) {
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(force);
        scn.SkipToPhase(Phase.DEPLOY);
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
