package com.gempukku.swccgo.cards.set601.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_601_053_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("hand", "601_53");
                    put("luke", "9_24"); // Luke Skywalker, Jedi Knight
                    put("han", "1_11");
                    put("give", "1_155"); // Jedi Lightsaber
                    put("interrupt", "1_109"); // Sense
                    put("xwing", "1_146");
                    put("throne", "1_138"); // Yavin 4: Massassi Throne Room (not a battleground)
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("disarm", "1_214"); // Disarmed
                    put("trooper", "1_194");
                    put("saber", "1_324"); // Vader's Lightsaber
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void LukesBionicHandStatsAreCorrect() {
        /**
         * Title: Luke's Bionic Hand
         * Side: Light
         * Type: Device
         * Uniqueness: UNIQUE
         * Destiny: 7
         * Icons: Device, Cloud City, Legacy Block 2
         * Keywords: Deploys On Characters
         * Set: Virtual Block 2
         * Lore: Uses state-of-the-art digital processors. Although Luke had lost his hand, the Alliance could rebuild it. They had the technology. They could make it better, stronger, faster.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("hand").getBlueprint();

        assertEquals("Luke's Bionic Hand", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(7, card.getDestiny(), scn.epsilon);
        assertEquals("Uses state-of-the-art digital processors. Although Luke had lost his hand, the Alliance could rebuild it. They had the technology. They could make it better, stronger, faster.", card.getLore());
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEVICE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEVICE);
            add(Icon.CLOUD_CITY);
            add(Icon.LEGACY_BLOCK_2);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void LukesBionicHandDeploysOnLukeOnly() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetLSCard("han"));
        scn.MoveCardsToLSHand(scn.GetLSCard("hand"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("hand"));
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetLSCard("luke")));
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetLSCard("han")));
    }

    @Test
    public void LukesBionicHandAddsTwoToPowerAndImmunityToAttrition() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        int power = scn.GetPower(scn.GetLSCard("luke"));
        float immunity = AttritionImmunity(scn, scn.GetLSCard("luke"));
        assertTrue(immunity > 0);
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("hand"));
        assertEquals(power + 2, scn.GetPower(scn.GetLSCard("luke")));
        assertEquals(immunity + 2, AttritionImmunity(scn, scn.GetLSCard("luke")), scn.epsilon);
    }

    private VirtualTableScenario Battle(boolean battleground, boolean lukeThere) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("throne"));
        var site = battleground ? scn.GetDSStartingLocation() : scn.GetLSCard("throne");
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetDSCard("trooper"), scn.GetLSCard("han"));
        scn.MoveCardsToLocation(lukeThere ? site : scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("hand"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("interrupt"), scn.GetLSCard("xwing"));
        scn.MoveCardsToLSHand(scn.GetLSCard("give"));
        scn.EnsureDSForcePile(3);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.DSPass();
        return scn;
    }

    @Test
    public void LukesBionicHandExchangesCardInHandWithInterruptInLostPileDuringBattleAtBattleground() {
        var scn = Battle(true, true);
        scn.LSUseCardAction(scn.GetLSCard("hand"), "Exchange");
        for (int i = 0; i < 12 && scn.GetLSCard("interrupt").getZone() != Zone.HAND; i++) {
            if (LSMayChoose(scn, "give")) scn.LSChooseCard(scn.GetLSCard("give"));
            else if (LSMayChoose(scn, "interrupt")) {
                assertTrue(LSOnlySees(scn, "xwing"));
                scn.LSChooseCard(scn.GetLSCard("interrupt"));
            }
            else Step(scn);
        }
        assertInHand(scn.GetLSCard("interrupt"));
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("give"));
    }

    @Test
    public void LukesBionicHandDoesNotExchangeOutsideLukesBattleAtBattleground() {
        var scn = Battle(false, true);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("hand"), "Exchange"));
        scn = Battle(true, false);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("hand"), "Exchange"));
        scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("hand"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("interrupt"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("hand"), "Exchange"));
    }

    @Test
    public void LukesBionicHandIsLostIfLukeDisarmed() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("hand"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("give"));
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("saber"));
        scn.MoveCardsToDSHand(scn.GetDSCard("disarm"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(5);
        scn.DSDeployCard(scn.GetDSCard("disarm"));
        scn.DSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("hand"));
    }

    private boolean LSOnlySees(VirtualTableScenario scn, String card) {
        return !mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card))
                && scn.GetADParamAsList(VirtualTableScenario.LS, "blueprintId").contains(scn.GetLSCard(card).getBlueprintId(true));
    }

    private float AttritionImmunity(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }

    private boolean LSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card));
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
}
