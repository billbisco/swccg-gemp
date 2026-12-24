package com.gempukku.swccgo.cards.set601.light;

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

public class Card_601_134_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("man", "601_134");
                    put("system", "6_87");
                    put("ship", "1_146"); // X-wing (maneuver 4)
                    put("cannon", "1_158"); // Proton Torpedoes
                    put("soldier", "1_28");
                    put("big", "1_143");
                    put("pilot", "1_27"); // Rebel Pilot (ability 2)
                    put("han", "1_11"); // (ability 3)
                    put("figrin", "1_9"); // (alien, ability 1)
                }},
                new HashMap<>() {{
                    put("ship", "1_304"); // TIE Fighter (maneuver 3)
                    put("cannon", "2_158"); // Enhanced TIE Laser Cannon
                    put("jedi", "1_168");
                    put("saber", "1_324");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void AntillesManeuverStatsAreCorrect() {
        /**
         * Title: Antilles Maneuver
         * Side: Light
         * Type: Interrupt
         * Subtype: USED
         * Uniqueness: UNIQUE
         * Destiny: 5
         * Icons: Interrupt, Special Edition, Legacy Block 1
         * Set: Virtual Block 1
         * Lore: As their war with the Empire continued, Rebel pilots learned ways to counter standard Imperial tactics such as the Tallon Roll.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("man").getBlueprint();

        assertEquals("Antilles Maneuver", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals("As their war with the Empire continued, Rebel pilots learned ways to counter standard Imperial tactics such as the Tallon Roll.", card.getLore());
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
        scn.MoveLocationToTable(scn.GetLSCard("system"));
        scn.MoveCardsToLocation(scn.GetLSCard("system"), scn.GetLSCard("ship"), scn.GetDSCard("ship"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("soldier"), scn.GetDSCard("jedi"));
        scn.AttachCardsTo(scn.GetLSCard("ship"), scn.GetLSCard("cannon"));
        scn.AttachCardsTo(scn.GetDSCard("ship"), scn.GetDSCard("cannon"));
        scn.AttachCardsTo(scn.GetDSCard("jedi"), scn.GetDSCard("saber"));
        scn.MoveCardsToHand(scn.GetLSCard("man"));
        StepTo(scn, VirtualTableScenario.DS, Phase.CONTROL);
        if (played) {
            PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("man"), "Affect");
            scn.LSPlayCard(scn.GetLSCard("man"), "Affect");
            Settle(scn);
            assertInZone(Zone.USED_PILE, scn.GetLSCard("man"));
        }
        StepTo(scn, VirtualTableScenario.DS, Phase.BATTLE);
        scn.DSActivateForceCheat(3);
        return scn;
    }

    private void Fight(VirtualTableScenario scn, PhysicalCardImpl location) {
        scn.DSInitiateBattle(location);
        for (int i = 0; i < 20 && !scn.AwaitingDSWeaponsSegmentActions(); i++) Step(scn);
    }

    private int ForceUsedToFireSaber(VirtualTableScenario scn) {
        Fight(scn, scn.GetLSStartingLocation());
        int force = scn.GetDSForcePileCount();
        scn.PrepareDSDestiny(0);
        scn.DSUseCardAction(scn.GetDSCard("saber"), "Fire");
        Pick(scn, VirtualTableScenario.DS, scn.GetLSCard("soldier"));
        Settle(scn);
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void AntillesManeuverMakesOpponentFirstUseOneForceToFireWeapon() {
        assertEquals(0, ForceUsedToFireSaber(Turn(false)));
        assertEquals(1, ForceUsedToFireSaber(Turn(true)));
    }

    @Test
    public void AntillesManeuverStopsOpponentWithoutForceFromFiringWeapon() {
        for (boolean played : new boolean[]{true, false}) {
            var scn = Turn(played);
            scn.DSInitiateBattle(scn.GetLSStartingLocation());
            scn.DrainDSForcePileTo(0);
            for (int i = 0; i < 20 && !scn.AwaitingDSWeaponsSegmentActions(); i++) Step(scn);
            System.out.println("DBG LF " + scn.GetDSForcePileCount() + " " + scn.game().getModifiersQuerying().getExtraForceRequiredToFireWeapon(scn.gameState(), scn.GetDSCard("saber")) + scn.game().getModifiersQuerying().getForceAvailableToUse(scn.gameState(), VirtualTableScenario.DS));
            assertEquals(!played, scn.DSCardActionAvailable(scn.GetDSCard("saber"), "Fire"));
        }
    }

    private boolean Hit(VirtualTableScenario scn, String shooter) {
        scn.PrepareDSDestiny(5);
        scn.PrepareLSDestiny(4);
        if (shooter.equals(VirtualTableScenario.LS)) {
            if (scn.DSAnyDecisionsAvailable()) scn.DSPass();
            scn.LSUseCardAction(scn.GetLSCard("cannon"), "Fire");
            Pick(scn, VirtualTableScenario.LS, scn.GetDSCard("ship"));
        } else {
            scn.DSUseCardAction(scn.GetDSCard("cannon"), "Fire");
            Pick(scn, VirtualTableScenario.DS, scn.GetLSCard("ship"));
        }
        Settle(scn);
        return shooter.equals(VirtualTableScenario.LS) ? scn.GetDSCard("ship").isHit() : scn.GetLSCard("ship").isHit();
    }

    private boolean Shot(boolean played, String shooter) {
        var scn = Turn(played);
        scn.LSActivateForceCheat(3);
        Fight(scn, scn.GetLSCard("system"));
        return Hit(scn, shooter);
    }

    @Test
    public void AntillesManeuverSubtractsOneFromOpponentsStarshipWeaponDestiny() {
        assertTrue(Shot(false, VirtualTableScenario.DS));
        assertFalse(Shot(true, VirtualTableScenario.DS));
    }

    @Test
    public void AntillesManeuverDoesNotAffectYourOwnStarshipWeapon() {
        //test1: your destiny draw is unchanged; test2: you use no more Force
        for (boolean played : new boolean[]{false, true}) {
            var scn = Turn(played);
            scn.LSActivateForceCheat(3);
            Fight(scn, scn.GetLSCard("system"));
            int force = scn.GetLSForcePileCount();
            assertTrue(Hit(scn, VirtualTableScenario.LS)); //test1
            assertEquals(1, force - scn.GetLSForcePileCount()); //test2
        }
    }

    @Test
    public void AntillesManeuverLastsOnlyForRemainderOfTurn() {
        var scn = Turn(true);
        StepTo(scn, VirtualTableScenario.LS, Phase.CONTROL);
        StepTo(scn, VirtualTableScenario.DS, Phase.BATTLE);
        assertEquals(0, ForceUsedToFireSaber(scn));
    }

    private VirtualTableScenario DeployPhase(String turn, boolean shipOnTable) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("system"));
        scn.MoveCardsToLocation(scn.GetLSCard("system"), scn.GetDSCard("ship"));
        if (shipOnTable) scn.MoveCardsToLocation(scn.GetLSCard("system"), scn.GetLSCard("big"));
        scn.MoveCardsToHand(scn.GetLSCard("man"));
        StepTo(scn, turn, Phase.CONTROL);
        scn.LSActivateForceCheat(6);
        StepTo(scn, turn, Phase.DEPLOY);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetLSCard("pilot"), scn.GetLSCard("han"), scn.GetLSCard("figrin"));
        return scn;
    }

    @Test
    public void AntillesManeuverDeploysRebelAboardYourStarshipDuringOpponentsDeployPhase() {
        //test1: only a Rebel of ability less than 3; test2: aboard your starship, for its deploy cost
        var scn = DeployPhase(VirtualTableScenario.DS, true);
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("man"), "Deploy");
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(scn.GetLSCard("man"), "Deploy");
        for (int i = 0; i < 10 && !LSMayChoose(scn, "pilot"); i++) Step(scn);
        assertTrue(LSOnlySees(scn, "han")); //test1
        assertTrue(LSOnlySees(scn, "figrin"));
        scn.LSChooseCard(scn.GetLSCard("pilot"));
        for (int i = 0; i < 20 && scn.GetLSCard("pilot").getZone() != Zone.ATTACHED; i++) {
            if (LSMayChoose(scn, "big")) scn.LSChooseCard(scn.GetLSCard("big"));
            else Step(scn);
        }
        assertTrue(scn.IsAboard(scn.GetLSCard("big"), scn.GetLSCard("pilot"))); //test2
        assertEquals(2, force - scn.GetLSForcePileCount());
    }

    @Test
    public void AntillesManeuverDoesNotDeployRebelDuringYourOwnDeployPhaseOrWithoutYourStarship() {
        var scn = DeployPhase(VirtualTableScenario.LS, true);
        assertTrue(scn.LSCardActionAvailable(scn.GetLSCard("man"), "Affect"));
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("man"), "Deploy"));
        scn = DeployPhase(VirtualTableScenario.DS, false);
        scn.DSPass();
        assertTrue(scn.LSCardActionAvailable(scn.GetLSCard("man"), "Affect"));
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("man"), "Deploy"));
    }

    private boolean LSOnlySees(VirtualTableScenario scn, String card) {
        return !mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card))
                && scn.GetADParamAsList(VirtualTableScenario.LS, "blueprintId").contains(scn.GetLSCard(card).getBlueprintId(true));
    }

    private boolean LSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card));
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
