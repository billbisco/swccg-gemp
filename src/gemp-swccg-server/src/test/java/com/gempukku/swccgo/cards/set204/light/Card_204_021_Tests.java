package com.gempukku.swccgo.cards.set204.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_204_021_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("mindful", "204_21");
                    put("quigon", "11_10"); // Qui-Gon Jinn
                    put("quigonSaber", "14_27"); // Qui-Gon Jinn With Lightsaber
                    put("padawan", "11_6"); // Obi-Wan Kenobi, Padawan Learner
                    put("obiwan", "1_21"); // Obi-Wan Kenobi
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("maul", "11_54"); // Darth Maul
                    put("saber", "11_99"); // Maul's Lightsaber
                    put("maulSaber", "14_77"); // Darth Maul With Lightsaber
                    put("vader", "1_168");
                    put("vaderSaber", "1_324"); // Vader's Lightsaber
                    put("st1", "1_194");
                    put("strikes", "12_153"); // Maul Strikes
                    put("menace", "12_139"); // The Phantom Menace
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void MindfulOfTheFutureStatsAreCorrect() {
        /**
         * Title: Mindful Of The Future
         * Side: Light
         * Type: Interrupt
         * Subtype: USED_OR_LOST
         * Uniqueness: UNIQUE
         * Destiny: 5
         * Icons: Interrupt, Coruscant, Episode I, Virtual Set 4
         * Set: Virtual Set 4
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("mindful").getBlueprint();

        assertEquals("Mindful Of The Future", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.SET_4, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
            add(Icon.VIRTUAL_SET_4);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("mindful"));
        return scn;
    }

    private VirtualTableScenario AtWeaponsSegment(String light, String dark, String weapon) {
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard(light), scn.GetLSCard("trooper"), scn.GetDSCard(dark), scn.GetDSCard("st1"));
        if (weapon != null) scn.AttachCardsTo(scn.GetDSCard(dark), scn.GetDSCard(weapon));
        scn.MoveCardsToDSHand(scn.GetDSCard("strikes"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSActivateForceCheat(8);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        return scn;
    }

    private VirtualTableScenario AfterSwing(String dark, String weapon) {
        var scn = AtWeaponsSegment("quigon", dark, weapon);
        scn.PrepareDSDestiny(0);
        scn.PrepareDSDestiny(0);
        scn.DSUseCardAction(scn.GetDSCard(weapon == null ? dark : weapon), "Fire");

        scn.DSChooseCard(scn.GetLSCard("trooper"));
        for (int i = 0; i < 30 && !scn.AwaitingLSWeaponsSegmentActions() && !Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("mindful"), "Prevent"); i++) Step(scn);
        return scn;
    }

    @Test
    public void MindfulOfTheFutureStopsMaulsLightsaberFromTargetingAgainThisBattle() {
        for (String[] pair : new String[][]{{"maul", "saber"}, {"maulSaber", null}}) {
            var scn = AfterSwing(pair[0], pair[1]);
            var weapon = scn.GetDSCard(pair[1] == null ? pair[0] : pair[1]);
            scn.LSPlayCard(scn.GetLSCard("mindful"), "Prevent");
            scn.PassAllResponses();
            assertInZone(Zone.USED_PILE, scn.GetLSCard("mindful"));
            if (scn.AwaitingLSWeaponsSegmentActions()) scn.LSPass();
            assertTrue(scn.AwaitingDSWeaponsSegmentActions());
            assertFalse(scn.DSCardActionAvailable(weapon, "Fire"));
        }
    }

    @Test
    public void MindfulOfTheFutureMaulMaySwingTwiceWhenItIsNotPlayed() {
        var scn = AfterSwing("maulSaber", null);
        for (int i = 0; i < 10 && !scn.AwaitingLSWeaponsSegmentActions(); i++) Step(scn);
        scn.LSPass();
        assertTrue(scn.DSCardActionAvailable(scn.GetDSCard("maulSaber"), "Fire"));
    }

    @Test
    public void MindfulOfTheFutureDoesNotRespondToVadersLightsaber() {
        var scn = AfterSwing("vader", "vaderSaber");
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("mindful"), "Prevent"));
    }

    private boolean MayAddDestiny(String light, String dark) {
        var scn = AtWeaponsSegment(light, dark, null);
        scn.DSPass();
        return scn.LSCardPlayAvailable(scn.GetLSCard("mindful"), "Add one battle destiny");
    }

    @Test
    public void MindfulOfTheFutureAddsBattleDestinyForEpisodeIObiWanOrQuiGonAgainstDarkJedi() {
        //test1: right combinations; test2: not Episode I, [Permanent Weapon], or no Dark Jedi
        assertTrue(MayAddDestiny("padawan", "vader")); //test1
        assertTrue(MayAddDestiny("quigon", "maul"));
        assertFalse(MayAddDestiny("obiwan", "vader")); //test2
        assertFalse(MayAddDestiny("quigonSaber", "vader"));
        assertFalse(MayAddDestiny("padawan", "st1"));
        var scn = AtWeaponsSegment("padawan", "vader", null);
        scn.DSPass();
        int draws = scn.GetLSBattleDestinyCount();
        scn.LSPlayCard(scn.GetLSCard("mindful"), "Add one battle destiny");
        scn.PassAllResponses();
        assertEquals(draws + 1, scn.GetLSBattleDestinyCount());
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("mindful"));
    }

    @Test
    public void MindfulOfTheFutureCancelsThePhantomMenaceOnTableOrBeingPlayed() {
        var scn = Start();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("menace"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(scn.GetLSCard("mindful"), "Cancel The Phantom Menace");
        scn.LSChooseCard(scn.GetDSCard("menace"));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("menace"), scn.GetLSCard("mindful"));

        scn = Start();
        scn.MoveCardsToDSHand(scn.GetDSCard("menace"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSActivateForceCheat(5);
        scn.DSDeployCard(scn.GetDSCard("menace"));
        scn.LSPlayCard(scn.GetLSCard("mindful"), "Cancel");
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("menace"), scn.GetLSCard("mindful"));
    }

    @Test
    public void MindfulOfTheFutureCancelsMaulStrikes() {
        var scn = AtWeaponsSegment("quigon", "maul", null);
        scn.DSPlayCard(scn.GetDSCard("strikes"), "battle destiny");
        scn.LSPlayCard(scn.GetLSCard("mindful"), "Cancel");
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("strikes"), scn.GetLSCard("mindful"));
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

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }
}
