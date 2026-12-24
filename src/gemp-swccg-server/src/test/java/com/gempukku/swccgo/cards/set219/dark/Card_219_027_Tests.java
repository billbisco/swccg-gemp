package com.gempukku.swccgo.cards.set219.dark;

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

public class Card_219_027_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("ben", "1_21"); // Obi-Wan Kenobi
                    put("padawan", "200_23"); // Obi-Wan Kenobi, Padawan Learner
                    put("kanan", "203_6"); // Kanan Jarrus (a Padawan)
                    put("luke", "1_19");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("saber", "219_27");
                    put("vaderI", "216_6"); // Darth Vader, Betrayer Of The Jedi ([Episode I])
                    put("vader", "1_168"); // Darth Vader (not [Episode I])
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void VadersLightsaberStatsAreCorrect() {
        /**
         * Title: Vader's Lightsaber
         * Side: Dark
         * Type: Weapon
         * Subtype: CHARACTER
         * Uniqueness: UNIQUE
         * Destiny: 1
         * Icons: Weapon, Episode I, Virtual Set 19
         * Keywords: Lightsaber
         * Persona: Vaders Lightsaber
         * Set: Virtual Set 19
         * Lore: Custom-built by Darth Vader. After the Clone Wars, he wielded this weapon while hunting down the last of the Jedi. Cuts through almost anything except another lightsaber blade.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("saber").getBlueprint();

        assertEquals("Vader's Lightsaber", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals("Custom-built by Darth Vader. After the Clone Wars, he wielded this weapon while hunting down the last of the Jedi. Cuts through almost anything except another lightsaber blade.", card.getLore());
        assertTrue(card.hasPersona(Persona.VADERS_LIGHTSABER));
        assertEquals(ExpansionSet.SET_19, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
            add(Icon.EPISODE_I);
            add(Icon.VIRTUAL_SET_19);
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
    public void VadersLightsaberDeploysOnlyOnEpisodeIVader() {
        for (boolean episodeI : new boolean[]{true, false}) {
            var scn = Start();
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), episodeI ? scn.GetDSCard("vaderI") : scn.GetDSCard("vader"));
            scn.MoveCardsToDSHand(scn.GetDSCard("saber"));
            scn.SkipToPhase(Phase.DEPLOY);
            assertEquals(episodeI, scn.DSDeployAvailable(scn.GetDSCard("saber")));
        }
    }

    private VirtualTableScenario Armed(String... light) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vaderI"));
        for (String card : light) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard(card));
        scn.AttachCardsTo(scn.GetDSCard("vaderI"), scn.GetDSCard("saber"));
        return scn;
    }

    @Test
    public void VadersLightsaberMayAddOneToForceDrainWherePresent() {
        for (boolean add : new boolean[]{true, false}) {
            var scn = Armed();
            scn.SkipToPhase(Phase.CONTROL);
            scn.DSForceDrainAt(scn.GetDSStartingLocation());
            PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("saber"), "Add 1");
            if (add) scn.DSUseCardAction(scn.GetDSCard("saber"), "Add 1");
            else scn.DSPass();
            scn.PassAllResponses();
            assertEquals(add ? 2 : 1, scn.GetForceDrainTotal());
        }
    }

    private boolean Hits(String target, int destiny) {
        var scn = Armed(target);
        int force = 0;
        scn.EnsureDSForcePile(3);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        force = scn.GetDSForcePileCount();
        int forfeit = scn.GetForfeit(scn.GetLSCard(target));
        scn.DSUseCardAction(scn.GetDSCard("saber"), "Fire");
        scn.DSChooseCard(scn.GetLSCard(target));
        assertEquals(force, scn.GetDSForcePileCount());
        scn.PrepareDSDestiny(1);
        scn.PrepareDSDestiny(destiny - 1);
        for (int i = 0; i < 40 && !scn.LSDecisionAvailable("weapons segment action"); i++) Step(scn);
        boolean hit = scn.GetLSCard(target).isHit();
        assertEquals(hit ? 0 : forfeit, scn.GetForfeit(scn.GetLSCard(target)));
        return hit;
    }

    @Test
    public void VadersLightsaberHitsForFreeIfTwoDestinyTotalMoreThanDefenseValue() {
        assertTrue(Hits("luke", 5));
        assertFalse(Hits("luke", 4));
    }

    @Test
    public void VadersLightsaberSubtractsOneIfTargetingObiWan() {
        assertTrue(Hits("ben", 8));
        assertFalse(Hits("ben", 7));
    }

    @Test
    public void VadersLightsaberAddsOneIfTargetingPadawan() {
        assertTrue(Hits("kanan", 5));
        assertFalse(Hits("kanan", 4));
    }

    @Test
    public void VadersLightsaberMayNotBeUsedByAnotherVader() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("saber"));
        scn.EnsureDSForcePile(3);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("saber"), "Fire"));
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
        else if (prompt.startsWith("Choose card to put on Lost Pile") || prompt.startsWith("Choose card to be lost")) scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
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
