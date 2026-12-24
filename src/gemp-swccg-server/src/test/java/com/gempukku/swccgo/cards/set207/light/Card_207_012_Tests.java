package com.gempukku.swccgo.cards.set207.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.decisions.AwaitingDecisionType;
import java.util.function.BooleanSupplier;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_207_012_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("help", "207_12");
                    put("obiwan", "1_21");
                    put("luke", "1_19");
                    put("leia", "207_5"); // General Leia Organa (Resistance character)
                    put("alien", "1_30"); // Shistavanen Wolfman
                    put("panaka", "11_8");
                }},
                new HashMap<>() {{
                    put("st1", "1_194");
                    put("st2", "1_194");
                    put("tanbris", "1_185"); // Lieutenant Tanbris (ability 2)
                    put("bike", "8_169"); // Speeder Bike (may 'react')
                    put("scout", "8_92");
                    put("eisley", "1_295");
                    put("plains", "3_148"); // Hoth: Ice Plains (not a battleground)
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void HelpMeObiWanKenobiStatsAreCorrect() {
        /**
         * Title: Help Me Obi-Wan Kenobi
         * Side: Light
         * Type: Interrupt
         * Subtype: LOST
         * Uniqueness: UNRESTRICTED
         * Destiny: 3
         * Icons: Interrupt, Virtual Set 7
         * Keywords: Hologram
         * Set: Virtual Set 7
         * Lore: Leia sent a hologram plea, 'General Kenobi, years ago you served my father in the Clone Wars. Now he begs you to help him in his struggle against the Empire.'
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("help").getBlueprint();

        assertEquals("Help Me Obi-Wan Kenobi", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals("Leia sent a hologram plea, 'General Kenobi, years ago you served my father in the Clone Wars. Now he begs you to help him in his struggle against the Empire.'", card.getLore());
        assertEquals(ExpansionSet.SET_7, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.VIRTUAL_SET_7);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.HOLOGRAM);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("help"));
        return scn;
    }

    private boolean ExcludeOffered(String jedi, String target) {
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard(jedi), scn.GetDSCard(target));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        return OfferedUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("help"), "Exclude", scn::IsReachedPowerSegment);
    }

    @Test
    public void HelpMeObiWanKenobiExcludesWeakCharacterPresentWithYourJedi() {
        //test1: target is out of the battle; test2: a character of ability 2 may not be chosen; test3: Lost Interrupt
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("obiwan"), scn.GetDSCard("st1"), scn.GetDSCard("st2"), scn.GetDSCard("tanbris"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("help"), "Exclude");
        scn.LSPlayCard(scn.GetLSCard("help"), "Exclude");
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetDSCard("st1"), scn.GetDSCard("st2")));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetDSCard("tanbris"))); //test2
        scn.LSChooseCard(scn.GetDSCard("st1"));
        scn.PassAllResponses();
        assertFalse(scn.IsParticipatingInBattle(scn.GetDSCard("st1"))); //test1
        assertTrue(scn.IsParticipatingInBattle(scn.GetDSCard("tanbris"), scn.GetDSCard("st2"), scn.GetLSCard("obiwan")));
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("help")); //test3
    }

    @Test
    public void HelpMeObiWanKenobiExcludesOnlyAbilityBelowTwoAndNeedsJedi() {
        assertTrue(ExcludeOffered("obiwan", "st1"));
        assertFalse(ExcludeOffered("obiwan", "tanbris"));
        assertFalse(ExcludeOffered("luke", "st1"));
    }

    @Test
    public void HelpMeObiWanKenobiCancelsReact() {
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(scn.GetDSCard("eisley"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("st1"));
        scn.MoveCardsToLocation(scn.GetDSCard("eisley"), scn.GetDSCard("bike"));
        scn.BoardAsPilot(scn.GetDSCard("bike"), scn.GetDSCard("scout"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.DSActivateForceCheat(4);
        scn.LSInitiateBattle(site);
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("bike"), "react");
        scn.DSUseCardAction(scn.GetDSCard("bike"), "react");
        for (int i = 0; i < 8 && !Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("help"), "Cancel"); i++) {
            if (mayChoose(scn, VirtualTableScenario.DS, site)) scn.DSChooseCard(site);
            else Step(scn);
        }
        scn.LSPlayCard(scn.GetLSCard("help"), "Cancel");
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("eisley"), scn.GetDSCard("bike"));
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("help"));
    }

    private boolean DestinyOffered(String fighter, String obiwanAt) {
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(scn.GetDSCard("plains"));
        scn.MoveLocationToTable(scn.GetDSCard("eisley"));
        scn.MoveCardsToLocation(site, scn.GetLSCard(fighter), scn.GetDSCard("st1"));
        if (obiwanAt != null) scn.MoveCardsToLocation(obiwanAt.equals("battle") ? site : scn.GetDSCard(obiwanAt), scn.GetLSCard("obiwan"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        return OfferedUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("help"), "Add one battle destiny", scn::IsReachedPowerSegment);
    }

    @Test
    public void HelpMeObiWanKenobiAddsBattleDestinyOnlyWhileObiWanAtAnotherBattlegroundSite() {
        assertTrue(DestinyOffered("luke", "eisley"));
        assertFalse(DestinyOffered("luke", "battle"));
        assertFalse(DestinyOffered("luke", "plains"));
        assertFalse(DestinyOffered("luke", null));
    }

    @Test
    public void HelpMeObiWanKenobiAddsBattleDestinyForRebelRepublicCharacterOrLeia() {
        assertTrue(DestinyOffered("panaka", "eisley"));
        assertTrue(DestinyOffered("leia", "eisley"));
        assertFalse(DestinyOffered("alien", "eisley"));
    }

    @Test
    public void HelpMeObiWanKenobiAddsOneBattleDestiny() {
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(scn.GetDSCard("eisley"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("st1"));
        scn.MoveCardsToLocation(scn.GetDSCard("eisley"), scn.GetLSCard("obiwan"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("help"), "Add one battle destiny");
        int before = scn.GetLSBattleDestinyCount();
        scn.LSPlayCard(scn.GetLSCard("help"), "Add one battle destiny");
        scn.PassAllResponses();
        assertEquals(before + 1, scn.GetLSBattleDestinyCount());
    }

    private boolean OfferedUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text, BooleanSupplier end) {
        for (int i = 0; i < 40 && !end.getAsBoolean(); i++) {
            if (Offered(scn, player, card, text)) return true;
            Step(scn);
        }
        assertTrue(end.getAsBoolean());
        return false;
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
