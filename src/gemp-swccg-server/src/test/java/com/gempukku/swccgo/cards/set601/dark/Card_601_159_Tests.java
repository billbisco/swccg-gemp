package com.gempukku.swccgo.cards.set601.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_601_159_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("ket", "601_159");
                    put("vigo", "200_91"); // Vigo (Black Sun agent)
                    put("ponda", "1_190");
                    put("emperor", "9_109"); // Emperor Palpatine
                    put("greedo", "2_89"); // Greedo
                    put("dannik", "2_84"); // Dannik Jerriko
                    put("hem", "2_90"); // Hem Dazon
                    put("reegesk", "2_102"); // Reegesk
                    put("bay", "1_291"); // Docking Bay 94
                    put("storm", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void KetMalissStatsAreCorrect() {
        /**
         * Title: Ket Maliss
         * Side: Dark
         * Type: Effect
         * Subtype: NORMAL
         * Uniqueness: UNRESTRICTED
         * Destiny: 4
         * Icons: Effect, Legacy Block 1
         * Set: Virtual Block 1
         * Lore: Assassins are highly valued by Jabba the Hutt and other gangsters. Ket Maliss, Prince Xizor's 'shadow killer,' has unknown but undoubtedly lethal business in Mos Eisley.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("ket").getBlueprint();

        assertEquals("Ket Maliss", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals("Assassins are highly valued by Jabba the Hutt and other gangsters. Ket Maliss, Prince Xizor's 'shadow killer,' has unknown but undoubtedly lethal business in Mos Eisley.", card.getLore());
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.LEGACY_BLOCK_1);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario Table() {
        var scn = Start();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("ket"));
        return scn;
    }

    @Test
    public void KetMalissMakesBlackSunAgentsDefenseValuePlusOneAndForfeitPlusTwoUnlessEmperorPalpatineOnTable() {
        //test1: Black Sun agents only; test2: not with Emperor Palpatine on table
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vigo"), scn.GetDSCard("ponda"));
        int defense = scn.GetDefense(scn.GetDSCard("vigo"));
        int forfeit = scn.GetForfeit(scn.GetDSCard("vigo"));
        int other = scn.GetForfeit(scn.GetDSCard("ponda"));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("ket"));
        assertEquals(defense + 1, scn.GetDefense(scn.GetDSCard("vigo"))); //test1
        assertEquals(forfeit + 2, scn.GetForfeit(scn.GetDSCard("vigo")));
        assertEquals(other, scn.GetForfeit(scn.GetDSCard("ponda")));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("emperor"));
        assertEquals(defense, scn.GetDefense(scn.GetDSCard("vigo"))); //test2
        assertEquals(forfeit, scn.GetForfeit(scn.GetDSCard("vigo")));
    }

    @Test
    public void KetMalissUsesOneForceToDeployCardFromReserveDeckOncePerTurn() {
        //test1: the named cards and docking bays only; test2: 1 Force and the deploy cost; test3: once per turn
        var scn = Table();
        DSReady(scn, 6);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("greedo"), scn.GetDSCard("dannik"), scn.GetDSCard("hem"), scn.GetDSCard("reegesk"), scn.GetDSCard("bay"), scn.GetDSCard("storm"));
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("ket"), "Reserve Deck");
        for (int i = 0; i < 10 && !DSMayChoose(scn, "greedo"); i++) Step(scn);
        for (String name : List.of("dannik", "hem", "reegesk", "bay")) assertTrue(DSMayChoose(scn, name)); //test1
        assertTrue(DSOnlySees(scn, "storm"));
        scn.DSChooseCard(scn.GetDSCard("greedo"));
        for (int i = 0; i < 10 && scn.GetDSCard("greedo").getZone() != Zone.AT_LOCATION; i++) Step(scn);
        assertInZone(Zone.AT_LOCATION, scn.GetDSCard("greedo"));
        assertEquals(1 + 1, force - scn.GetDSForcePileCount()); //test2
        Settle(scn);
        StepTo(scn, VirtualTableScenario.DS, Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("ket"), "Reserve Deck")); //test3
        StepTo(scn, VirtualTableScenario.LS, Phase.CONTROL);
        StepTo(scn, VirtualTableScenario.DS, Phase.DEPLOY);
        assertTrue(scn.DSCardActionAvailable(scn.GetDSCard("ket"), "Reserve Deck"));
    }

    @Test
    public void KetMalissDoesNotDeployCardWithoutForceToUse() {
        var scn = Table();
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.DSCardActionAvailable(scn.GetDSCard("ket"), "Reserve Deck"));
        scn.DSUseForceCheat(scn.GetDSForcePileCount());
        StepTo(scn, VirtualTableScenario.DS, Phase.DEPLOY);
        scn.DSPass();
        scn.LSPass();
        assertEquals(0, scn.GetDSForcePileCount());
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("ket"), "Reserve Deck"));
    }

    @Test
    public void KetMalissIsImmuneToAlter() {
        var scn = Table();
        assertTrue(ImmuneTo(scn, scn.GetDSCard("ket"), Title.Alter));
    }

    private boolean DSOnlySees(VirtualTableScenario scn, String card) {
        return !mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card))
                && scn.GetADParamAsList(VirtualTableScenario.DS, "blueprintId").contains(scn.GetDSCard(card).getBlueprintId(true));
    }

    private boolean ImmuneTo(VirtualTableScenario scn, PhysicalCardImpl card, String title) {
        return scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), card, title);
    }

    private boolean DSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card));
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
