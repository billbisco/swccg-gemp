package com.gempukku.swccgo.cards.set223.light;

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

public class Card_223_039_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("chance", "223_39");
                    put("han", "1_11");
                    put("luke", "1_19");
                    put("leia", "13_29"); // Leia, Rebel Princess (no immunity of her own)
                    put("chewie", "2_3");
                    put("artoo", "2_14");
                    put("pistol", "5_90"); // Luke's Blaster Pistol (unique)
                    put("blaster", "1_152"); // (not unique)
                    put("momaw", "1_20");
                    put("jess", "6_21");
                }},
                new HashMap<>() {{
                    put("storm", "1_194");
                    put("vader", "1_168");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void JabbasLastChanceStatsAreCorrect() {
        /**
         * Title: Jabba's Last Chance
         * Side: Light
         * Type: Effect
         * Subtype: NORMAL
         * Uniqueness: UNIQUE
         * Destiny: 4
         * Icons: Effect, Virtual Set 23
         * Set: Virtual Set 23
         * Lore: 'Jabba! This is your last chance. Free us or die.'
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("chance").getBlueprint();

        assertEquals("Jabba's Last Chance", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals("'Jabba! This is your last chance. Free us or die.'", card.getLore());
        assertEquals(ExpansionSet.SET_23, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.VIRTUAL_SET_23);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private boolean MayDeploy(Boolean frozen) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetLSCard("han"));
        if (frozen != null) scn.CaptureCardWith(scn.GetDSCard("vader"), scn.GetLSCard("han"));
        if (frozen == Boolean.TRUE) scn.FreezeCard(scn.GetLSCard("han"));
        scn.MoveCardsToLSHand(scn.GetLSCard("chance"));
        LSReady(scn, 4);
        boolean available = scn.LSDeployAvailable(scn.GetLSCard("chance"));
        if (available) {
            scn.LSDeployCard(scn.GetLSCard("chance"));
            Settle(scn);
            assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("chance"));
        }
        return available;
    }

    @Test
    public void JabbasLastChanceDeploysOnTableOnlyIfHanIsFrozen() {
        assertTrue(MayDeploy(true));
        assertFalse(MayDeploy(false));
        assertFalse(MayDeploy(null));
    }

    @Test
    public void JabbasLastChanceMakesChewieLandoAndLeiaImmuneToAttritionLessThanFour() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("chewie"), scn.GetLSCard("leia"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("han"));
        assertEquals(0, AttritionImmunity(scn, scn.GetLSCard("leia")), scn.epsilon);
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("chance"));
        assertEquals(4, AttritionImmunity(scn, scn.GetLSCard("leia")), scn.epsilon);
        assertEquals(4, AttritionImmunity(scn, scn.GetLSCard("chewie")), scn.epsilon);
        assertEquals(0, AttritionImmunity(scn, scn.GetLSCard("han")), scn.epsilon);
    }

    @Test
    public void JabbasLastChanceDeploysUniqueCharacterWeaponFromReserveDeckOncePerTurn() {
        //test1: only a unique one; test2: once per turn
        var scn = Start();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("chance"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        LSReady(scn, 4);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("pistol"), scn.GetLSCard("blaster"));
        scn.LSUseCardAction(scn.GetLSCard("chance"), "Deploy");
        for (int i = 0; i < 10 && !LSMayChoose(scn, "pistol"); i++) Step(scn);
        assertTrue(LSOnlySees(scn, "blaster")); //test1
        scn.LSChooseCard(scn.GetLSCard("pistol"));
        for (int i = 0; i < 20 && scn.GetLSCard("pistol").getZone() != Zone.ATTACHED; i++) {
            if (LSMayChoose(scn, "luke")) scn.LSChooseCard(scn.GetLSCard("luke"));
            else Step(scn);
        }
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("luke"), scn.GetLSCard("pistol")));
        Settle(scn);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("chance"), "Deploy")); //test2
    }

    private VirtualTableScenario Battle(String companion) {
        var scn = Start();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("chance"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetLSCard(companion), scn.GetDSCard("storm"));
        scn.MoveCardsToLSHand(scn.GetLSCard("momaw"), scn.GetLSCard("jess"));
        scn.SkipToLSTurn(Phase.BATTLE);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("chance"), "Exchange"));
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("blaster"));
        return scn;
    }

    @Test
    public void JabbasLastChanceExchangesCardInHandWithAnyCardInReserveDeckOncePerGameIfR2D2InBattle() {
        var scn = Battle("artoo");
        scn.LSUseCardAction(scn.GetLSCard("chance"), "Exchange");
        for (int i = 0; i < 20 && !scn.GetLSHand().contains(scn.GetLSCard("blaster")); i++) {
            if (LSMayChoose(scn, "momaw")) scn.LSChooseCard(scn.GetLSCard("momaw"));
            else if (LSMayChoose(scn, "blaster")) scn.LSChooseCard(scn.GetLSCard("blaster"));
            else Step(scn);
        }
        Settle(scn);
        assertInHand(scn.GetLSCard("blaster"));
        assertInZone(Zone.RESERVE_DECK, scn.GetLSCard("momaw"));
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("chance"), "Exchange"));
    }

    @Test
    public void JabbasLastChanceDoesNotExchangeWithoutR2D2InBattle() {
        var scn = Battle("chewie");
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("chance"), "Exchange"));
    }

    @Test
    public void JabbasLastChanceIsImmuneToAlter() {
        var scn = Start();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("chance"));
        assertTrue(ImmuneTo(scn, scn.GetLSCard("chance"), Title.Alter));
    }

    private boolean LSOnlySees(VirtualTableScenario scn, String card) {
        return !mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card))
                && scn.GetADParamAsList(VirtualTableScenario.LS, "blueprintId").contains(scn.GetLSCard(card).getBlueprintId(true));
    }

    private boolean ImmuneTo(VirtualTableScenario scn, PhysicalCardImpl card, String title) {
        return scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), card, title);
    }

    private float AttritionImmunity(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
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
