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

public class Card_601_199_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("ship", "1_146"); // X-wing (maneuver 4)
                    put("cannon", "1_158"); // Proton Torpedoes
                    put("jedi", "1_21");
                    put("saber", "1_157"); // Obi-Wan's Lightsaber
                }},
                new HashMap<>() {{
                    put("man", "601_199");
                    put("system", "1_282");
                    put("ship", "1_304"); // TIE Fighter (maneuver 3)
                    put("cannon", "2_158"); // Enhanced TIE Laser Cannon
                    put("soldier", "1_194");
                    put("big", "1_302");
                    put("pilot", "1_180"); // Imperial Pilot (ability 2)
                    put("tarkin", "1_179"); // (ability 4)
                    put("chiraneau", "9_97"); // (admiral, ability 2)
                    put("lirin", "2_94"); // (alien, ability 1)
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void ICantShakeHimStatsAreCorrect() {
        /**
         * Title: I Can't Shake Him!
         * Side: Dark
         * Type: Interrupt
         * Subtype: USED
         * Uniqueness: UNIQUE
         * Destiny: 5
         * Icons: Interrupt, Special Edition, Legacy Block 1
         * Set: Virtual Block 1
         * Lore: 'You've picked one up... watch it!'
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("man").getBlueprint();

        assertEquals("I Can't Shake Him!", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals("'You've picked one up... watch it!'", card.getLore());
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.SPECIAL_EDITION);
            add(Icon.LEGACY_BLOCK_1);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario Turn(boolean played) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("system"));
        scn.MoveCardsToLocation(scn.GetDSCard("system"), scn.GetDSCard("ship"), scn.GetLSCard("ship"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("soldier"), scn.GetLSCard("jedi"));
        scn.AttachCardsTo(scn.GetDSCard("ship"), scn.GetDSCard("cannon"));
        scn.AttachCardsTo(scn.GetLSCard("ship"), scn.GetLSCard("cannon"));
        scn.AttachCardsTo(scn.GetLSCard("jedi"), scn.GetLSCard("saber"));
        scn.MoveCardsToHand(scn.GetDSCard("man"));
        StepTo(scn, VirtualTableScenario.LS, Phase.CONTROL);
        if (played) {
            PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("man"), "Affect");
            scn.DSPlayCard(scn.GetDSCard("man"), "Affect");
            Settle(scn);
            assertInZone(Zone.USED_PILE, scn.GetDSCard("man"));
        }
        StepTo(scn, VirtualTableScenario.LS, Phase.BATTLE);
        scn.LSActivateForceCheat(3);
        return scn;
    }

    private void Fight(VirtualTableScenario scn, PhysicalCardImpl location) {
        scn.LSInitiateBattle(location);
        for (int i = 0; i < 20 && !scn.AwaitingLSWeaponsSegmentActions(); i++) Step(scn);
    }

    private int ForceUsedToFireSaber(VirtualTableScenario scn) {
        Fight(scn, scn.GetDSStartingLocation());
        int force = scn.GetLSForcePileCount();
        scn.PrepareLSDestiny(0);
        scn.LSUseCardAction(scn.GetLSCard("saber"), "Fire");
        Pick(scn, VirtualTableScenario.LS, scn.GetDSCard("soldier"));
        Settle(scn);
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void ICantShakeHimMakesOpponentFirstUseOneForceToFireWeapon() {
        assertEquals(0, ForceUsedToFireSaber(Turn(false)));
        assertEquals(1, ForceUsedToFireSaber(Turn(true)));
    }

    @Test
    public void ICantShakeHimStopsOpponentWithoutForceFromFiringWeapon() {
        for (boolean played : new boolean[]{true, false}) {
            var scn = Turn(played);
            scn.LSInitiateBattle(scn.GetDSStartingLocation());
            scn.DrainLSForcePileTo(0);
            for (int i = 0; i < 20 && !scn.AwaitingLSWeaponsSegmentActions(); i++) Step(scn);
            System.out.println("DBG LF " + scn.GetLSForcePileCount() + " " + scn.game().getModifiersQuerying().getExtraForceRequiredToFireWeapon(scn.gameState(), scn.GetLSCard("saber")) + scn.game().getModifiersQuerying().getForceAvailableToUse(scn.gameState(), VirtualTableScenario.LS));
            assertEquals(!played, scn.LSCardActionAvailable(scn.GetLSCard("saber"), "Fire"));
        }
    }

    private boolean Hit(VirtualTableScenario scn, String shooter) {
        scn.PrepareLSDestiny(4);
        scn.PrepareDSDestiny(5);
        if (shooter.equals(VirtualTableScenario.DS)) {
            if (scn.LSAnyDecisionsAvailable()) scn.LSPass();
            scn.DSUseCardAction(scn.GetDSCard("cannon"), "Fire");
            Pick(scn, VirtualTableScenario.DS, scn.GetLSCard("ship"));
        } else {
            scn.LSUseCardAction(scn.GetLSCard("cannon"), "Fire");
            Pick(scn, VirtualTableScenario.LS, scn.GetDSCard("ship"));
        }
        Settle(scn);
        return shooter.equals(VirtualTableScenario.DS) ? scn.GetLSCard("ship").isHit() : scn.GetDSCard("ship").isHit();
    }

    private boolean Shot(boolean played, String shooter) {
        var scn = Turn(played);
        scn.DSActivateForceCheat(3);
        Fight(scn, scn.GetDSCard("system"));
        return Hit(scn, shooter);
    }

    @Test
    public void ICantShakeHimSubtractsOneFromOpponentsStarshipWeaponDestiny() {
        assertTrue(Shot(false, VirtualTableScenario.LS));
        assertFalse(Shot(true, VirtualTableScenario.LS));
    }

    @Test
    public void ICantShakeHimDoesNotAffectYourOwnStarshipWeapon() {
        //test1: your destiny draw is unchanged; test2: you use no more Force
        for (boolean played : new boolean[]{false, true}) {
            var scn = Turn(played);
            scn.DSActivateForceCheat(3);
            Fight(scn, scn.GetDSCard("system"));
            int force = scn.GetDSForcePileCount();
            assertTrue(Hit(scn, VirtualTableScenario.DS)); //test1
            assertEquals(1, force - scn.GetDSForcePileCount()); //test2
        }
    }

    @Test
    public void ICantShakeHimLastsOnlyForRemainderOfTurn() {
        var scn = Turn(true);
        StepTo(scn, VirtualTableScenario.DS, Phase.CONTROL);
        StepTo(scn, VirtualTableScenario.LS, Phase.BATTLE);
        assertEquals(0, ForceUsedToFireSaber(scn));
    }

    private VirtualTableScenario DeployPhase(String turn, boolean shipOnTable) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("system"));
        scn.MoveCardsToLocation(scn.GetDSCard("system"), scn.GetLSCard("ship"));
        if (shipOnTable) scn.MoveCardsToLocation(scn.GetDSCard("system"), scn.GetDSCard("big"));
        scn.MoveCardsToHand(scn.GetDSCard("man"));
        StepTo(scn, turn, Phase.CONTROL);
        scn.DSActivateForceCheat(6);
        StepTo(scn, turn, Phase.DEPLOY);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetDSCard("pilot"), scn.GetDSCard("tarkin"), scn.GetDSCard("chiraneau"), scn.GetDSCard("lirin"));
        return scn;
    }

    @Test
    public void ICantShakeHimDeploysImperialAboardYourStarshipDuringOpponentsDeployPhase() {
        //test1: only an Imperial of ability less than 3 who is no admiral; test2: aboard your starship, for its deploy cost
        var scn = DeployPhase(VirtualTableScenario.LS, true);
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("man"), "Deploy");
        int force = scn.GetDSForcePileCount();
        scn.DSPlayCard(scn.GetDSCard("man"), "Deploy");
        for (int i = 0; i < 10 && !DSMayChoose(scn, "pilot"); i++) Step(scn);
        for (String other : List.of("tarkin", "chiraneau", "lirin")) assertTrue(DSOnlySees(scn, other)); //test1
        scn.DSChooseCard(scn.GetDSCard("pilot"));
        for (int i = 0; i < 20 && scn.GetDSCard("pilot").getZone() != Zone.ATTACHED; i++) {
            if (DSMayChoose(scn, "big")) scn.DSChooseCard(scn.GetDSCard("big"));
            else Step(scn);
        }
        assertTrue(scn.IsAboard(scn.GetDSCard("big"), scn.GetDSCard("pilot"))); //test2
        assertEquals(2, force - scn.GetDSForcePileCount());
    }

    @Test
    public void ICantShakeHimDoesNotDeployImperialDuringYourOwnDeployPhaseOrWithoutYourStarship() {
        var scn = DeployPhase(VirtualTableScenario.DS, true);
        assertTrue(scn.DSCardActionAvailable(scn.GetDSCard("man"), "Affect"));
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("man"), "Deploy"));
        scn = DeployPhase(VirtualTableScenario.LS, false);
        scn.LSPass();
        assertTrue(scn.DSCardActionAvailable(scn.GetDSCard("man"), "Affect"));
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("man"), "Deploy"));
    }

    private boolean DSOnlySees(VirtualTableScenario scn, String card) {
        return !mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card))
                && scn.GetADParamAsList(VirtualTableScenario.DS, "blueprintId").contains(scn.GetDSCard(card).getBlueprintId(true));
    }

    private boolean DSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card));
    }

    private void Pick(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        for (int i = 0; i < 40 && !mayChoose(scn, player, card); i++) Step(scn);
        if (player.equals(VirtualTableScenario.LS)) scn.LSChooseCard(card);
        else scn.DSChooseCard(card);
    }

    private void Settle(VirtualTableScenario scn) {
        for (int i = 0; i < 60 && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("ction or Pass")
                && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("segment action"); i++) Step(scn);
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

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }

    private void PassUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        for (int i = 0; i < 100 && !Offered(scn, player, card, text); i++) {
            Step(scn);
        }
        assertTrue(Offered(scn, player, card, text));
    }
}
