package com.gempukku.swccgo.cards.set601.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.function.BooleanSupplier;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_601_228_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("lobot", "601_228");
                    put("lando", "5_5");
                    put("momaw", "1_20");
                    put("boshek", "1_4");
                    put("trooper", "1_28");
                    put("construct", "5_13"); // Cyborg Construct
                    put("bay", "1_129"); // Docking Bay 94 (Scomp link)
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void LobotStatsAreCorrect() {
        /**
         * Title: Lobot
         * Side: Light
         * Type: Alien
         * Uniqueness: UNIQUE
         * Destiny: 1
         * Deploy: 2
         * Power: 2
         * Ability: 2
         * Forfeit: 5
         * Icons: Alien, Cloud City, Legacy Block 2
         * Persona: Lobot
         * Set: Virtual Block 2
         * Lore: Former criminal. Fitted with a cybernetic device. Now repays his debt to society by ensuring the smooth running of Cloud City. Becomes disoriented when not with a computer.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("lobot").getBlueprint();

        assertEquals("Lobot", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals("Former criminal. Fitted with a cybernetic device. Now repays his debt to society by ensuring the smooth running of Cloud City. Becomes disoriented when not with a computer.", card.getLore());
        assertTrue(card.hasPersona(Persona.LOBOT));
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.CLOUD_CITY);
            add(Icon.LEGACY_BLOCK_2);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private int DeployCostTo(String site) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("bay"));
        scn.MoveCardsToLSHand(scn.GetLSCard("lobot"));
        LSReady(scn, 6);
        return LSPays(scn, "lobot", site.equals("bay") ? scn.GetLSCard("bay") : site.equals("cloudcity") ? scn.GetLSStartingLocation() : scn.GetDSStartingLocation());
    }

    @Test
    public void LobotDeploysFreeToCloudCityOrSiteWithScompLink() {
        assertEquals(0, DeployCostTo("cloudcity"));
        assertEquals(0, DeployCostTo("bay"));
        assertEquals(2, DeployCostTo("marketplace"));
    }

    private VirtualTableScenario BattleAt(boolean lobotThere, int force) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("boshek"), scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(lobotThere ? scn.GetLSStartingLocation() : scn.GetDSStartingLocation(), scn.GetLSCard("lobot"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSActivateForceCheat(force);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("lando"), scn.GetLSCard("momaw"), scn.GetLSCard("trooper"));
        scn.DSInitiateBattle(scn.GetLSStartingLocation());
        return scn;
    }

    private void ReactWith(VirtualTableScenario scn, String alien) {
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("lobot"), "react");
        scn.LSUseCardAction(scn.GetLSCard("lobot"), "react");
        for (int i = 0; i < 10 && !LSMayChoose(scn, alien); i++) Step(scn);
        assertTrue(LSOnlySees(scn, "trooper"));
        scn.LSChooseCard(scn.GetLSCard(alien));
        for (int i = 0; i < 10 && scn.GetLSCard(alien).getZone() != Zone.AT_LOCATION; i++) Step(scn);
        assertAtLocation(scn.GetLSStartingLocation(), scn.GetLSCard(alien));
        assertTrue(scn.IsParticipatingInBattle(scn.GetLSCard(alien)));
    }

    @Test
    public void LobotDeploysAlienFromReserveDeckAsReactForItsDeployCost() {
        var scn = BattleAt(true, 5);
        int force = scn.GetLSForcePileCount();
        ReactWith(scn, "momaw");
        assertEquals(2, force - scn.GetLSForcePileCount());
    }

    @Test
    public void LobotDeploysLandoFromReserveDeckAsReactForFree() {
        var scn = BattleAt(true, 5);
        int force = scn.GetLSForcePileCount();
        ReactWith(scn, "lando");
        assertEquals(0, force - scn.GetLSForcePileCount());
    }

    @Test
    public void LobotDoesNotReactToBattleAtAnotherSite() {
        var scn = BattleAt(false, 5);
        assertFalse(OfferedUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("lobot"), "react", () -> scn.AwaitingLSWeaponsSegmentActions() || scn.AwaitingDSWeaponsSegmentActions() || !scn.IsActiveBattle()));
    }

    @Test
    public void LobotDeploysCyborgConstructFromReserveDeckOnHimselfDuringYourDeployPhase() {
        //test1: not in another phase; test2: on Lobot, not on another alien
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("lobot"), scn.GetLSCard("momaw"));
        scn.SkipToLSTurn();
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToBottomOfLSReserveDeck(scn.GetLSCard("construct"));
        scn.LSActivateForceCheat(2);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("lobot"), "Cyborg Construct")); //test1
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSUseCardAction(scn.GetLSCard("lobot"), "Cyborg Construct");
        for (int i = 0; i < 10 && scn.GetLSCard("construct").getZone() != Zone.ATTACHED; i++) {
            if (LSMayChoose(scn, "construct")) scn.LSChooseCard(scn.GetLSCard("construct"));
            else {
                assertTrue(!LSMayChoose(scn, "momaw"));
                Step(scn);
            }
        }
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("lobot"), scn.GetLSCard("construct"))); //test2
    }

    private boolean LSOnlySees(VirtualTableScenario scn, String card) {
        return !mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card))
                && scn.GetADParamAsList(VirtualTableScenario.LS, "blueprintId").contains(scn.GetLSCard(card).getBlueprintId(true));
    }

    private boolean LSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card));
    }

    private boolean OfferedUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text, BooleanSupplier end) {
        for (int i = 0; i < 100 && !end.getAsBoolean(); i++) {
            if (Offered(scn, player, card, text)) return true;
            Step(scn);
        }
        assertTrue(end.getAsBoolean());
        return false;
    }

    private void LSReady(VirtualTableScenario scn, int force) {
        scn.SkipToLSTurn();
        scn.SkipToPhase(Phase.CONTROL);
        scn.LSActivateForceCheat(force);
        scn.SkipToPhase(Phase.DEPLOY);
    }

    private int LSPays(VirtualTableScenario scn, String card, PhysicalCardImpl target) {
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard(card));
        scn.LSChooseCard(target);
        scn.PassAllResponses();
        return force - scn.GetLSForcePileCount();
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
