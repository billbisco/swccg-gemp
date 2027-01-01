package com.gempukku.swccgo.cards.set601.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_601_165_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("kiadi", "601_165");
                    put("cape", "1_57"); // Obi-Wan's Cape
                    put("journal", "10_15"); // Obi-Wan's Journal
                    put("saber", "601_166"); // [Virtual Block 5] Jedi Lightsaber
                    put("luke", "1_19");
                    put("momaw", "1_20");
                    put("jess", "6_21");
                    put("trooper", "1_28");
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("maul", "11_54");
                    put("vader", "1_168");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void KiAdiMundiStatsAreCorrect() {
        /**
         * Title: Ki-Adi-Mundi
         * Side: Light
         * Type: Republic
         * Uniqueness: UNIQUE
         * Destiny: 2
         * Deploy: 6
         * Power: 5
         * Ability: 6
         * Forfeit: 5
         * Icons: Republic, Coruscant, Episode I, Warrior, Legacy Block 5
         * Keywords: Jedi Council Member
         * Species: Cerean
         * Set: Virtual Block 5
         * Lore: Cerean Jedi trained by Yoda since the age of four. Only Jedi Council member who is a Jedi Knight. Freed his homeworld from a group of rogues without any bloodshed.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("kiadi").getBlueprint();

        assertEquals("Ki-Adi-Mundi", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(6, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getPower(), scn.epsilon);
        assertEquals(6, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals("Cerean Jedi trained by Yoda since the age of four. Only Jedi Council member who is a Jedi Knight. Freed his homeworld from a group of rogues without any bloodshed.", card.getLore());
        assertEquals(Species.CEREAN, card.getSpecies());
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REPUBLIC);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REPUBLIC);
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
            add(Icon.WARRIOR);
            add(Icon.LEGACY_BLOCK_5);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.JEDI_COUNCIL_MEMBER);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void KiAdiMundiIsHeroicWhileMaulPresent() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("kiadi"), scn.GetDSCard("vader"));
        assertFalse(scn.HasKeyword(scn.GetLSCard("kiadi"), Keyword.HEROIC));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("maul"));
        assertFalse(scn.HasKeyword(scn.GetLSCard("kiadi"), Keyword.HEROIC));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("maul"));
        assertTrue(scn.HasKeyword(scn.GetLSCard("kiadi"), Keyword.HEROIC));
    }

    @Test
    public void KiAdiMundiMayCarryObiWansCapeObiWansJournalAndJediLightsaber() {
        for (String card : List.of("cape", "journal", "saber")) {
            var scn = Start();
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("kiadi"));
            scn.MoveCardsToLSHand(scn.GetLSCard(card));
            LSReady(scn, 4);
            scn.LSDeployCard(scn.GetLSCard(card));
            for (int i = 0; i < 10 && scn.GetLSCard(card).getZone() != Zone.ATTACHED; i++) {
                if (LSMayChoose(scn, "kiadi")) scn.LSChooseCard(scn.GetLSCard("kiadi"));
                else Step(scn);
            }
            assertTrue(scn.IsAttachedTo(scn.GetLSCard("kiadi"), scn.GetLSCard(card)));
        }
    }

    @Test
    public void KiAdiMundiMayFireJediLightsaber() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("kiadi"), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetLSCard("kiadi"), scn.GetLSCard("saber"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        assertTrue(scn.LSCardActionAvailable(scn.GetLSCard("saber"), "Fire"));
    }

    private VirtualTableScenario Hand(int cards) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("kiadi"));
        scn.SkipToLSTurn();
        for (var card : new ArrayList<>(scn.GetLSHand())) scn.MoveCardsToBottomOfLSReserveDeck((PhysicalCardImpl) card);
        scn.MoveCardsToLSHand(scn.GetLSCard("momaw"));
        if (cards > 1) scn.MoveCardsToLSHand(scn.GetLSCard("jess"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("luke"), scn.GetLSCard("xwing"));
        scn.SkipToPhase(Phase.CONTROL);
        return scn;
    }

    @Test
    public void KiAdiMundiExchangesTwoCardsFromHandWithAnyCardInLostPileOncePerGame() {
        var scn = Hand(2);
        scn.LSUseCardAction(scn.GetLSCard("kiadi"), "Exchange");
        for (int i = 0; i < 20 && !scn.GetLSHand().contains(scn.GetLSCard("xwing")); i++) {
            if (LSMayChoose(scn, "xwing")) {
                assertTrue(LSMayChoose(scn, "luke"));
                scn.LSChooseCard(scn.GetLSCard("xwing"));
            } else if (LSMayChoose(scn, "momaw") && scn.LSGetChoiceMax() == 2) scn.LSChooseCards(scn.GetLSCard("momaw"), scn.GetLSCard("jess"));
            else if (LSMayChoose(scn, "momaw")) scn.LSChooseCard(scn.GetLSCard("momaw"));
            else Step(scn);
        }
        Settle(scn);
        assertInHand(scn.GetLSCard("xwing"));
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("momaw"), scn.GetLSCard("jess"), scn.GetLSCard("luke"));
        StepTo(scn, VirtualTableScenario.DS, Phase.CONTROL);
        scn.MoveCardsToLSHand(scn.GetLSCard("momaw"), scn.GetLSCard("jess"));
        StepTo(scn, VirtualTableScenario.LS, Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("kiadi"), "Exchange"));
    }

    @Test
    public void KiAdiMundiNeedsTwoCardsInHandToExchange() {
        var scn = Hand(1);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("kiadi"), "Exchange"));
    }

    private boolean LSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card));
    }

    private void Settle(VirtualTableScenario scn) {
        for (int i = 0; i < 60 && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("ction or Pass")
                && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("segment action"); i++) Step(scn);
    }

    private void LSReady(VirtualTableScenario scn, int force) {
        scn.SkipToLSTurn();
        scn.SkipToPhase(Phase.CONTROL);
        scn.LSActivateForceCheat(force);
        scn.SkipToPhase(Phase.DEPLOY);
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
        else if (scn.GetAwaitingDecisionParams(decider).containsKey("cardId") && scn.GetAwaitingDecisionParams(decider).containsKey("min")
                && !scn.GetADParam(decider, "min")[0].equals("0")) {
            var selectable = scn.GetAwaitingDecisionParams(decider).get("selectable");
            int first = selectable == null ? 0 : List.of(selectable).indexOf("true");
            scn.PlayerDecided(decider, scn.GetADParam(decider, "cardId")[first]);
        } else scn.PlayerPass(decider);
    }
}
