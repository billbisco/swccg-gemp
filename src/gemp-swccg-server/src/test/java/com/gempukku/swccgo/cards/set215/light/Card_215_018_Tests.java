package com.gempukku.swccgo.cards.set215.light;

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

public class Card_215_018_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("malfunction", "215_18");
                    put("tk", "215_20"); // TK-422 (a Rebel stormtrooper)
                    put("chewie", "10_3"); // Chewbacca, Protector
                    put("luke", "1_19");
                    put("blaster", "1_152"); // Blaster
                    put("saber", "1_155"); // Jedi Lightsaber
                    put("other", "1_11");
                    put("trooper", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("trooper", "1_194");
                    put("rifle", "1_317"); // Imperial Blaster
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void SlightWeaponsMalfunctionStatsAreCorrect() {
        /**
         * Title: Slight Weapons Malfunction
         * Side: Light
         * Type: Interrupt
         * Subtype: USED
         * Uniqueness: UNIQUE
         * Destiny: 4
         * Icons: Interrupt, Special Edition, Virtual Set 15
         * Set: Virtual Set 15
         * Lore: Han was gifted in the art of understatement.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("malfunction").getBlueprint();

        assertEquals("Slight Weapons Malfunction", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals("Han was gifted in the art of understatement.", card.getLore());
        assertEquals(ExpansionSet.SET_15, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.SPECIAL_EDITION);
            add(Icon.VIRTUAL_SET_15);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void SlightWeaponsMalfunctionTakesRebelStormtrooperIntoHand() {
        var scn = Start();
        scn.MoveCardsToLSHand(scn.GetLSCard("malfunction"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("tk"), scn.GetLSCard("other"));
        scn.LSPlayCard(scn.GetLSCard("malfunction"), "Take Rebel stormtrooper");
        scn.PassAllResponses();
        assertTrue(LSMayChoose(scn, "tk"));
        assertTrue(LSOnlySees(scn, "other"));
        scn.LSChooseCard(scn.GetLSCard("tk"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("tk"));
        assertInZone(Zone.USED_PILE, scn.GetLSCard("malfunction"));
    }

    private VirtualTableScenario TrooperFiresAt(String target) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("trooper"), scn.GetDSCard("vader"), scn.GetLSCard(target), scn.GetLSCard("trooper"));
        scn.AttachCardsTo(scn.GetDSCard("trooper"), scn.GetDSCard("rifle"));
        scn.MoveCardsToLSHand(scn.GetLSCard("malfunction"));
        scn.EnsureDSForcePile(5);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.DSUseCardAction(scn.GetDSCard("rifle"), "Fire");
        scn.DSChooseCard(scn.GetLSCard(target));
        scn.PrepareDSDestiny(6);
        for (int i = 0; i < 40 && !Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("malfunction"), "Cancel weapon destiny") && !scn.LSDecisionAvailable("weapons segment action"); i++) Step(scn);
        return scn;
    }

    @Test
    public void SlightWeaponsMalfunctionCancelsWeaponDestinyTargetingStormtrooperOrChewie() {
        for (String target : new String[]{"tk", "chewie"}) {
            var scn = TrooperFiresAt(target);
            assertTrue(Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("malfunction"), "Cancel weapon destiny"));
            scn.LSPlayCard(scn.GetLSCard("malfunction"), "Cancel weapon destiny");
            for (int i = 0; i < 40 && !scn.LSDecisionAvailable("weapons segment action"); i++) Step(scn);
            assertFalse(scn.GetLSCard(target).isHit());
            assertInZone(Zone.USED_PILE, scn.GetLSCard("malfunction"));
        }
        var scn = TrooperFiresAt("luke");
        assertFalse(Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("malfunction"), "Cancel weapon destiny"));
        assertTrue(scn.GetLSCard("luke").isHit());
    }

    private VirtualTableScenario LightFires(String shooter, String weapon) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetDSCard("trooper"), scn.GetLSCard(shooter));
        scn.AttachCardsTo(scn.GetLSCard(shooter), scn.GetLSCard(weapon));
        scn.MoveCardsToLSHand(scn.GetLSCard("malfunction"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(3);
        scn.EnsureLSForcePile(5);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        scn.PassBattleStartResponses();
        scn.DSPass();
        scn.LSUseCardAction(scn.GetLSCard(weapon), "Fire");
        scn.LSChooseCard(scn.GetDSCard("trooper"));
        for (int i = 0; i < 40 && !Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("malfunction"), "Add one") && !scn.DSDecisionAvailable("weapons segment action"); i++) Step(scn);
        return scn;
    }

    @Test
    public void SlightWeaponsMalfunctionAddsOneBattleDestinyAfterStormtrooperFiredWeaponExceptLightsaber() {
        var scn = LightFires("tk", "blaster");
        int count = scn.GetLSBattleDestinyCount();
        scn.LSPlayCard(scn.GetLSCard("malfunction"), "Add one");
        scn.PassAllResponses();
        assertEquals(count + 1, scn.GetLSBattleDestinyCount());
        scn = LightFires("luke", "saber");
        assertFalse(Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("malfunction"), "Add one"));
        scn = LightFires("luke", "blaster");
        assertFalse(Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("malfunction"), "Add one"));
    }

    private boolean LSOnlySees(VirtualTableScenario scn, String card) {
        return !mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card))
                && scn.GetADParamAsList(VirtualTableScenario.LS, "blueprintId").contains(scn.GetLSCard(card).getBlueprintId(true));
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

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }
}
