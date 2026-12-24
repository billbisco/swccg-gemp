package com.gempukku.swccgo.cards.set213.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_213_016_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("watch", "10_26"); // Watch Your Step (its back limits Force generation)
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("card", "213_16");
                    put("castle", "209_50"); // Mustafar: Vader's Castle
                    put("saber", "1_324"); // Vader's Lightsaber
                    put("blaster", "1_317"); // Imperial Blaster
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void VisageOfTheEmperorStatsAreCorrect() {
        /**
         * Title: Visage Of The Emperor
         * Side: Dark
         * Type: Effect
         * Subtype: NORMAL
         * Uniqueness: UNIQUE
         * Destiny: 7
         * Icons: Effect, Dagobah, Virtual Set 13
         * Keywords: Hologram, Deploys On Site
         * Set: Virtual Set 13
         * Lore: Palpatine's hologram. Imposing. Ominous. Intimidating. Instrument for the evil Emperor's sinister reach across the galaxy. Used on a secret frequency of the Imperial HoloNet.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Visage Of The Emperor", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertEquals(7, card.getDestiny(), scn.epsilon);
        assertEquals("Palpatine's hologram. Imposing. Ominous. Intimidating. Instrument for the evil Emperor's sinister reach across the galaxy. Used on a secret frequency of the Imperial HoloNet.", card.getLore());
        assertEquals(ExpansionSet.SET_13, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.DAGOBAH);
            add(Icon.VIRTUAL_SET_13);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.HOLOGRAM);
            add(Keyword.DEPLOYS_ON_SITE);
        }});
    }

    private VirtualTableScenario Table(boolean castle, boolean visage) {
        var scn = GetScenario();
        scn.MoveOutOfPlay(scn.GetLSCard("watch"));
        scn.StartGame();
        if (castle) scn.MoveLocationToTable(scn.GetDSCard("castle"));
        if (visage) scn.AttachCardsTo(scn.GetDSCard("castle"), scn.GetDSCard("card"));
        return scn;
    }

    @Test
    public void VisageOfTheEmperorDeploysOnlyOnVadersCastleForTheLossOfTwoForce() {
        //test1: no other site; test2: two Force lost, by you
        var scn = Table(false, false);
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        DSReady(scn, 2);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("card"))); //test1

        scn = Table(true, false);
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        DSReady(scn, 2);
        int lost = scn.GetDSLostPileCount();
        int opponents = scn.GetLSLostPileCount();
        scn.DSDeployCard(scn.GetDSCard("card"));
        assertFalse(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSStartingLocation())); //test1
        if (mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("castle"))) scn.DSChooseCard(scn.GetDSCard("castle"));
        Settle(scn);
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("castle"), scn.GetDSCard("card")));
        assertEquals(lost + 2, scn.GetDSLostPileCount()); //test2
        assertEquals(opponents, scn.GetLSLostPileCount());
    }

    @Test
    public void VisageOfTheEmperorMakesEachPlayerLoseOneForceAtEndOfTheirOwnTurn() {
        //test1: you at the end of your turn, not the opponent; test2: the opponent at the end of theirs, not you
        var scn = Table(true, true);
        scn.SkipToPhase(Phase.DRAW);
        int dark = scn.GetDSLostPileCount();
        int light = scn.GetLSLostPileCount();
        StepTo(scn, VirtualTableScenario.LS, Phase.CONTROL);
        assertEquals(dark + 1, scn.GetDSLostPileCount()); //test1
        assertEquals(light, scn.GetLSLostPileCount());
        StepTo(scn, VirtualTableScenario.DS, Phase.CONTROL);
        assertEquals(dark + 1, scn.GetDSLostPileCount()); //test2
        assertEquals(light + 1, scn.GetLSLostPileCount());
    }

    @Test
    public void VisageOfTheEmperorTakesLightsaberIntoHandOncePerGame() {
        //test1: a lightsaber, no other weapon; test2: once per game
        var scn = Table(true, true);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("saber"), scn.GetDSCard("blaster"));
        scn.DSUseCardAction(scn.GetDSCard("card"), "lightsaber");
        for (int i = 0; i < 10 && !DSMayChoose(scn, "saber"); i++) Step(scn);
        assertFalse(DSMayChoose(scn, "blaster")); //test1
        scn.DSChooseCard(scn.GetDSCard("saber"));
        Settle(scn);
        assertInHand(scn.GetDSCard("saber"));
        FreshDSTurn(scn, Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card"), "lightsaber")); //test2
    }

    private float GenerationAtCastle(boolean visage, boolean limited) {
        var scn = Table(true, visage);
        if (limited) {
            scn.GetLSCard("watch").setObjectiveDeploymentComplete(true);
            scn.MoveCardsToSideOfTable(scn.GetLSCard("watch"));
            scn.gameState().flipCard(scn.game(), scn.GetLSCard("watch"), true);
        }
        return scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), scn.GetDSCard("castle"), VirtualTableScenario.DS);
    }

    @Test
    public void VisageOfTheEmperorKeepsYourForceGenerationHereFromBeingLimited() {
        //test1: the opponent's card limits you to 1 at a non-battleground; test2: not with this Effect here; test3: which adds nothing itself
        assertEquals(1, GenerationAtCastle(false, true), 0.001); //test1
        assertEquals(2, GenerationAtCastle(true, true), 0.001); //test2
        assertEquals(2, GenerationAtCastle(true, false), 0.001); //test3
    }

    @Test
    public void VisageOfTheEmperorIsImmuneToAlter() {
        var scn = Table(true, true);
        assertTrue(ImmuneTo(scn, scn.GetDSCard("card"), Title.Alter));
    }

    private boolean DSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card));
    }

    private boolean ImmuneTo(VirtualTableScenario scn, PhysicalCardImpl card, String title) {
        return scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), card, title);
    }

    private void Settle(VirtualTableScenario scn) {
        for (int i = 0; i < 60 && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("ction or Pass")
                && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("segment action"); i++) Step(scn);
    }

    private void DSReady(VirtualTableScenario scn, int force) {
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(force);
        scn.SkipToPhase(Phase.DEPLOY);
    }

    private void FreshDSTurn(VirtualTableScenario scn, Phase phase) {
        StepTo(scn, VirtualTableScenario.LS, phase);
        StepTo(scn, VirtualTableScenario.DS, phase);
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
