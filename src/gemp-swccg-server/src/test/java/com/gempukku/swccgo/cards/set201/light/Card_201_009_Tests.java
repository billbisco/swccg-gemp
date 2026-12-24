package com.gempukku.swccgo.cards.set201.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_201_009_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("audience", "201_9");
                    put("han", "1_11"); // Han Solo
                    put("threepio", "1_5");
                    put("artoo", "2_14"); // R2-D2
                    put("tamtel", "6_42"); // Tamtel Skreej ([Jabba's Palace] Lando)
                    put("leia", "223_32"); // Boushh, a Leia ([Jabba's Palace])
                    put("lando", "5_5"); // Lando Calrissian ([Cloud City])
                    put("chewie", "2_3"); // Chewbacca
                    put("cavern", "6_82"); // Jabba's Palace: Entrance Cavern
                }},
                new HashMap<>() {{
                    put("boba", "5_91");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void SeekingAnAudienceStatsAreCorrect() {
        /**
         * Title: Seeking An Audience
         * Side: Light
         * Type: Effect
         * Subtype: NORMAL
         * Uniqueness: UNIQUE
         * Destiny: 4
         * Icons: Effect, Premium, Jabbas Palace, Virtual Set 1
         * Set: Virtual Set 1
         * Lore: 'With your wisdom, I'm sure that we can work out an arrangement which will be mutually beneficial and enable us to avoid any unpleasant confrontation.'
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("audience").getBlueprint();

        assertEquals("Seeking An Audience", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals("'With your wisdom, I'm sure that we can work out an arrangement which will be mutually beneficial and enable us to avoid any unpleasant confrontation.'", card.getLore());
        assertEquals(ExpansionSet.SET_1, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.PREMIUM);
            add(Icon.JABBAS_PALACE);
            add(Icon.VIRTUAL_SET_1);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private boolean MayDeploy(boolean frozen, boolean onTable) {
        var scn = Start();
        if (onTable) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("han"), scn.GetDSCard("boba"));
        if (frozen) {
            scn.CaptureCardWith(scn.GetDSCard("boba"), scn.GetLSCard("han"));
            scn.FreezeCard(scn.GetLSCard("han"));
        }
        scn.MoveCardsToLSHand(scn.GetLSCard("audience"));
        LSReady(scn, 2);
        return scn.LSCardPlayAvailable(scn.GetLSCard("audience"));
    }

    @Test
    public void SeekingAnAudienceDeploysOnlyIfHanIsFrozen() {
        assertTrue(MayDeploy(true, true));
        assertFalse(MayDeploy(false, true));
        assertFalse(MayDeploy(false, false));
    }

    private VirtualTableScenario Table() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("cavern"));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("audience"));
        return scn;
    }

    @Test
    public void SeekingAnAudienceMakesYourPersonalForceGenerationTwo() {
        for (String player : List.of(VirtualTableScenario.LS, VirtualTableScenario.DS)) {
            var plain = Start();
            plain.MoveLocationToTable(plain.GetLSCard("cavern"));
            var scn = Table();
            float without = plain.game().getModifiersQuerying().getTotalForceGeneration(plain.gameState(), player);
            float with = scn.game().getModifiersQuerying().getTotalForceGeneration(scn.gameState(), player);
            assertEquals(player.equals(VirtualTableScenario.LS) ? 1 : 0, with - without, scn.epsilon);
        }
    }

    @Test
    public void SeekingAnAudienceDeploysNamedCharacterToJabbasPalaceSiteFromReserveDeckOncePerTurn() {
        //test1: C-3PO, R2-D2, [Jabba's Palace] Lando or Leia; test2: only to a Jabba's Palace site; test3: once per turn
        var scn = Table();
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(6);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("threepio"), scn.GetLSCard("artoo"), scn.GetLSCard("tamtel"), scn.GetLSCard("leia"), scn.GetLSCard("lando"), scn.GetLSCard("chewie"));
        scn.LSUseCardAction(scn.GetLSCard("audience"), "Reserve Deck");
        for (int i = 0; i < 10 && !LSMayChoose(scn, "threepio"); i++) Step(scn);
        assertTrue(LSMayChoose(scn, "artoo")); //test1
        assertTrue(LSMayChoose(scn, "tamtel"));
        assertTrue(LSMayChoose(scn, "leia"));
        assertTrue(LSOnlySees(scn, "lando"));
        assertTrue(LSOnlySees(scn, "chewie"));
        scn.LSChooseCard(scn.GetLSCard("threepio"));
        for (int i = 0; i < 10 && scn.GetLSCard("threepio").getZone() != Zone.AT_LOCATION; i++) {
            assertTrue(!mayChoose(scn, VirtualTableScenario.LS, scn.GetLSStartingLocation()));
            Step(scn);
        }
        assertAtLocation(scn.GetLSCard("cavern"), scn.GetLSCard("threepio")); //test2
        Settle(scn);
        StepTo(scn, VirtualTableScenario.LS, Phase.DEPLOY);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("audience"), "Reserve Deck")); //test3
    }

    @Test
    public void SeekingAnAudienceIsNotOfferedWhileAllNamedCharactersOnTable() {
        for (boolean leia : new boolean[]{false, true}) {
            var scn = Table();
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("threepio"), scn.GetLSCard("artoo"), scn.GetLSCard("lando"));
            if (leia) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("leia"));
            scn.SkipToLSTurn(Phase.DEPLOY);
            assertEquals(!leia, scn.LSCardActionAvailable(scn.GetLSCard("audience"), "Reserve Deck"));
        }
    }

    @Test
    public void SeekingAnAudienceRetrievesR2D2OncePerGame() {
        //test1: R2-D2 and no other card; test2: once per game
        var scn = Table();
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("artoo"), scn.GetLSCard("threepio"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(scn.GetLSCard("audience"), "Retrieve R2-D2");
        for (int i = 0; i < 20 && scn.GetLSCard("artoo").getZone() != Zone.USED_PILE && scn.GetLSCard("artoo").getZone() != Zone.TOP_OF_USED_PILE; i++) {
            assertTrue(!LSMayChoose(scn, "threepio"));
            if (LSMayChoose(scn, "artoo")) scn.LSChooseCard(scn.GetLSCard("artoo"));
            else Step(scn);
        }
        assertInZone(Zone.USED_PILE, scn.GetLSCard("artoo")); //test1
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("threepio"));
        Settle(scn);
        StepTo(scn, VirtualTableScenario.DS, Phase.CONTROL);
        StepTo(scn, VirtualTableScenario.LS, Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("audience"), "Retrieve R2-D2")); //test2
    }

    @Test
    public void SeekingAnAudienceIsImmuneToAlter() {
        var scn = Table();
        assertTrue(ImmuneTo(scn, scn.GetLSCard("audience"), Title.Alter));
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
