package com.gempukku.swccgo.cards.set601.dark;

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

public class Card_601_154_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker (defense value 4)
                    put("ben", "15_9"); // Old Ben Kenobi (Jedi)
                }},
                new HashMap<>() {{
                    put("saber", "601_154");
                    put("aurra", "11_51"); // Aurra Sing
                    put("sidious", "1116_46"); // Lord Sidious
                    put("vader", "1_168");
                    put("bay", "12_166"); // Coruscant: Docking Bay ([Episode I])
                    put("cantina", "1_290"); // Tatooine: Cantina (not [Episode I])
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void DarkJediLightsaberStatsAreCorrect() {
        /**
         * Title: Dark Jedi Lightsaber
         * Side: Dark
         * Type: Weapon
         * Subtype: CHARACTER
         * Uniqueness: UNRESTRICTED
         * Destiny: 2
         * Icons: Weapon, Legacy Block 5
         * Keywords: Lightsaber
         * Set: Virtual Block 5
         * Lore: Multifaceted jewels focus light into a deadly blade. Projects a meter-long beam of pure energy. A lightsaber is constructed personally by a Jedi as a part of training.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("saber").getBlueprint();

        assertEquals("Dark Jedi Lightsaber", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals("Multifaceted jewels focus light into a deadly blade. Projects a meter-long beam of pure energy. A lightsaber is constructed personally by a Jedi as a part of training.", card.getLore());
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
            add(Icon.LEGACY_BLOCK_5);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LIGHTSABER);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void DarkJediLightsaberDeploysOnAurraSingOrSidious() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("aurra"), scn.GetDSCard("sidious"), scn.GetDSCard("vader"));
        scn.MoveCardsToDSHand(scn.GetDSCard("saber"));
        DSReady(scn, 5);
        scn.DSDeployCard(scn.GetDSCard("saber"));
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetDSCard("aurra"), scn.GetDSCard("sidious")));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("vader")));
    }

    private VirtualTableScenario Drain(String site) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("bay"));
        scn.MoveLocationToTable(scn.GetDSCard("cantina"));
        scn.MoveCardsToLocation(scn.GetDSCard(site), scn.GetDSCard("aurra"));
        scn.AttachCardsTo(scn.GetDSCard("aurra"), scn.GetDSCard("saber"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(scn.GetDSCard(site));
        return scn;
    }

    @Test
    public void DarkJediLightsaberMayAddOneToForceDrainAtEpisodeISite() {
        //test1: +1 at an [Episode I] site; test2: optional; test3: not at another site
        var scn = Drain("bay");
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("saber"), "Add 1");
        scn.DSUseCardAction(scn.GetDSCard("saber"), "Add 1");
        scn.PassAllResponses();
        assertEquals(1 + 1, scn.GetForceDrainTotal()); //test1
        scn = Drain("bay");
        for (int i = 0; i < 10 && !scn.AwaitingLSForceLossPayment(); i++) Step(scn);
        assertEquals(1, scn.GetForceDrainTotal()); //test2
        scn = Drain("cantina");
        for (int i = 0; i < 10 && !scn.AwaitingLSForceLossPayment(); i++) {
            assertFalse(Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("saber"), "Add 1")); //test3
            Step(scn);
        }
        assertTrue(scn.AwaitingLSForceLossPayment());
    }

    private VirtualTableScenario Fire(int first, int second, boolean jedi) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("aurra"), scn.GetLSCard("luke"));
        if (jedi) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("ben"));
        scn.AttachCardsTo(scn.GetDSCard("aurra"), scn.GetDSCard("saber"));
        scn.EnsureDSForcePile(2);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.DrainDSForcePileTo(0);
        scn.PrepareDSDestiny(second);
        scn.PrepareDSDestiny(first);
        scn.DSUseCardAction(scn.GetDSCard("saber"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("luke"));
        for (int i = 0; i < 40 && !scn.AwaitingLSWeaponsSegmentActions(); i++) Step(scn);
        return scn;
    }

    @Test
    public void DarkJediLightsaberDrawsTwoDestinyForFreeAndResetsForfeitOfHitTarget() {
        //defense value 4; test1: 2 + 3 hits; test2: 2 + 2 misses
        var scn = Fire(2, 3, false);
        assertTrue(scn.GetLSCard("luke").isHit()); //test1
        assertEquals(0, scn.GetForfeit(scn.GetLSCard("luke")));
        assertFalse(Fire(2, 2, false).GetLSCard("luke").isHit()); //test2
    }

    @Test
    public void DarkJediLightsaberAddsNumberOfJediPresent() {
        assertTrue(Fire(2, 2, true).GetLSCard("luke").isHit());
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
