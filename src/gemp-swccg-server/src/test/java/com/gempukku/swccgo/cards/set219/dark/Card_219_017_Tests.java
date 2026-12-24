package com.gempukku.swccgo.cards.set219.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_219_017_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper", "1_28");
                    put("luke", "1_19");
                    put("blaster", "1_152");
                    put("walkway2", "5_80"); // Cloud City: Guest Quarters (interior)
                    put("wolfman", "1_30"); // Shistavanen Wolfman (moves as a 'react' to an adjacent site)
                }},
                new HashMap<>() {{
                    put("holocam", "219_17");
                    put("core", "1_283"); // Death Star: Central Core (interior)
                    put("detention", "1_284"); // Death Star: Detention Block Corridor (interior)
                    put("corridor", "1_286"); // Death Star: Level 4 Military Corridor (interior)
                    put("jundland", "1_293"); // Tatooine: Jundland Wastes (exterior)
                    put("vader", "1_168");
                    put("tagge", "1_178");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void ObservationHolocamStatsAreCorrect() {
        /**
         * Title: Observation Holocam
         * Side: Dark
         * Type: Device
         * Uniqueness: UNRESTRICTED
         * Destiny: 3
         * Icons: Device, Virtual Set 19
         * Keywords: Deploys On Location, Deploys On Site
         * Set: Virtual Set 19
         * Lore: Remote surveillance viewers with droid controllers supplement security. Can activate alarms and automated weapons when needed, bringing help to endangered locations.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("holocam").getBlueprint();

        assertEquals("Observation Holocam", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals("Remote surveillance viewers with droid controllers supplement security. Can activate alarms and automated weapons when needed, bringing help to endangered locations.", card.getLore());
        assertEquals(ExpansionSet.SET_19, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEVICE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEVICE);
            add(Icon.VIRTUAL_SET_19);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_LOCATION);
            add(Keyword.DEPLOYS_ON_SITE);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        for (String site : List.of("core", "detention", "corridor", "jundland")) scn.MoveLocationToTable(scn.GetDSCard(site));
        scn.MoveLocationToTable(scn.GetLSCard("walkway2"));
        return scn;
    }

    @Test
    public void ObservationHolocamDeploysOnYourInteriorSite() {
        var scn = Start();
        scn.MoveCardsToDSHand(scn.GetDSCard("holocam"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("holocam"));
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetDSCard("core"), scn.GetDSCard("detention")));
        assertTrue(scn.DSHasCardChoicesNotAvailable(scn.GetDSCard("jundland"), scn.GetLSCard("walkway2")));
        scn.DSChooseCard(scn.GetDSCard("core"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("core"), scn.GetDSCard("holocam")));
    }

    private VirtualTableScenario OpponentDeploys(String card, String site) {
        var scn = Start();
        scn.AttachCardsTo(scn.GetDSCard("detention"), scn.GetDSCard("holocam"));
        assertTrue(scn.IsAdjacentTo(scn.GetDSCard("core"), scn.GetDSCard("detention")));
        scn.MoveCardsToLocation(scn.GetDSCard("core"), scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(scn.GetDSCard("jundland"), scn.GetDSCard("tagge"));
        scn.MoveCardsToLocation(scn.GetDSCard("detention"), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(scn.GetDSCard("corridor"), scn.GetLSCard("wolfman"));
        scn.MoveCardsToLSHand(scn.GetLSCard(card));
        scn.SkipToLSTurn();
        scn.LSActivateForceCheat(5);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard(card));
        scn.LSChooseCard(card.equals("blaster") ? scn.GetLSCard("luke") : scn.GetDSCard(site));
        return scn;
    }

    private boolean MoveOffered(VirtualTableScenario scn) {
        for (int i = 0; i < 12 && !scn.AwaitingDSDeployPhaseActions(); i++) {
            if (Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("holocam"), "Move a character to here")) return true;
            Step(scn);
        }
        return false;
    }

    @Test
    public void ObservationHolocamMovesYourCharacterHereWhenOpponentDeploysHere() {
        //test1: a character next door, not one too far away; test2: loses 1 Force and uses 1 to move
        var scn = OpponentDeploys("trooper", "detention");
        assertTrue(MoveOffered(scn));
        int force = scn.GetDSForcePileCount();
        int lost = scn.GetDSLostPileCount();
        scn.DSUseCardAction(scn.GetDSCard("holocam"), "Move a character to here");
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetDSCard("tagge"))); //test1
        if (scn.DSHasCardChoiceAvailable(scn.GetDSCard("vader"))) scn.DSChooseCard(scn.GetDSCard("vader"));
        for (int i = 0; i < 20 && !scn.AwaitingDSDeployPhaseActions(); i++) Step(scn);
        assertAtLocation(scn.GetDSCard("detention"), scn.GetDSCard("vader"));
        assertEquals(lost + 1, scn.GetDSLostPileCount()); //test2
        assertEquals(force - 1, scn.GetDSForcePileCount());
    }

    @Test
    public void ObservationHolocamDoesNotReactToOtherDeployments() {
        //test1: to another site; test2: a weapon
        assertFalse(MoveOffered(OpponentDeploys("trooper", "corridor"))); //test1
        assertFalse(MoveOffered(OpponentDeploys("blaster", null))); //test2
    }

    private boolean ReactOffered(boolean holocam) {
        var scn = Start();
        var detention = scn.GetDSCard("detention");
        if (holocam) scn.AttachCardsTo(detention, scn.GetDSCard("holocam"));
        scn.MoveCardsToLocation(detention, scn.GetDSCard("vader"), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(scn.GetDSCard("core"), scn.GetLSCard("wolfman"));
        scn.SkipToLSTurn();
        scn.LSActivateForceCheat(3);
        StepTo(scn, VirtualTableScenario.DS, Phase.BATTLE);
        scn.DSInitiateBattle(detention);
        for (int i = 0; i < 12 && !scn.AwaitingDSWeaponsSegmentActions(); i++) {
            if (Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("wolfman"), "react")) return true;
            Step(scn);
        }
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        return false;
    }

    @Test
    public void ObservationHolocamStopsOpponentFromReactingToHere() {
        assertFalse(ReactOffered(true));
        assertTrue(ReactOffered(false));
    }

    @Test
    public void ObservationHolocamMayBePlacedOutOfPlayToDrawCard() {
        var scn = Start();
        var holocam = scn.GetDSCard("holocam");
        scn.AttachCardsTo(scn.GetDSCard("detention"), holocam);
        scn.SkipToPhase(Phase.CONTROL);
        int hand = scn.GetDSHandCount();
        var top = scn.GetTopOfDSReserveDeck();
        scn.DSUseCardAction(holocam, "Draw top card");
        scn.PassAllResponses();
        assertInZone(Zone.OUT_OF_PLAY, holocam);
        assertInHand(top);
        assertEquals(hand + 1, scn.GetDSHandCount());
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
        if (prompt.contains("battle destiny?") || prompt.contains("still want to forfeit")) scn.PlayerChooseYes(decider);
        else if (prompt.startsWith("Choose Activate action") && dark) scn.DSActivateMaxForceAndPass();
        else if (prompt.startsWith("Choose Activate action")) scn.LSActivateMaxForceAndPass();
        else if (prompt.contains("Required responses")) scn.PlayerDecided(decider, "0");
        else if (prompt.startsWith("Choose Force to lose or a card from battle") && dark) scn.DSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose or a card from battle")) scn.LSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose") && dark) scn.DSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose")) scn.LSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose a card from battle to forfeit") && !prompt.contains("if desired"))
            scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (MustChooseCard(scn, decider)) scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (scn.GetAwaitingDecision(decider).getDecisionParameters().containsKey("results")) scn.PlayerDecided(decider, "0");
        else scn.PlayerPass(decider);
    }

    private boolean MustChooseCard(VirtualTableScenario scn, String decider) {
        var parameters = scn.GetAwaitingDecision(decider).getDecisionParameters();
        return parameters.containsKey("cardId") && parameters.containsKey("min") && !parameters.get("min")[0].equals("0");
    }

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }
}
