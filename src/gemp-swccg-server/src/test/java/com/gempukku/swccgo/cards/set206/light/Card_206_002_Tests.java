package com.gempukku.swccgo.cards.set206.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_206_002_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("cal", "206_2");
                    put("leia", "1_17"); // Leia Organa (Rebel leader)
                    put("luke", "1_19");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("storm", "1_194");
                    put("gun", "1_317"); // Imperial Blaster (fires for 1 Force)
                    put("helrot", "1_243"); // Elis Helrot
                    put("cantina", "1_290");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void CalAlderStatsAreCorrect() {
        /**
         * Title: Cal Alder
         * Side: Light
         * Type: Rebel
         * Uniqueness: UNIQUE
         * Destiny: 2
         * Deploy: 2
         * Power: 2
         * Ability: 1
         * Forfeit: 4
         * Icons: Rebel, Hoth, Warrior, Virtual Set 6
         * Keywords: Scout
         * Persona: Cal
         * Set: Virtual Set 6
         * Lore: An expert Scout originally from Kai'Shebbol in the Kathol sector. Served with Bren Derlin for many years. Patrols the outer perimeter of Echo Base.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("cal").getBlueprint();

        assertEquals("Cal Alder", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals("An expert Scout originally from Kai'Shebbol in the Kathol sector. Served with Bren Derlin for many years. Patrols the outer perimeter of Echo Base.", card.getLore());
        assertTrue(card.hasPersona(Persona.CAL));
        assertEquals(ExpansionSet.SET_6, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.HOTH);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_6);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SCOUT);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void CalAlderMayDeployAsReact() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("trooper"), scn.GetDSCard("storm"));
        scn.MoveCardsToLSHand(scn.GetLSCard("cal"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.LSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("cal"), "react");
        scn.LSUseCardAction(scn.GetLSCard("cal"), "react");
        for (int i = 0; i < 10 && scn.GetLSCard("cal").getZone() != Zone.AT_LOCATION; i++) {
            if (mayChoose(scn, VirtualTableScenario.LS, scn.GetDSStartingLocation())) scn.LSChooseCard(scn.GetDSStartingLocation());
            else Step(scn);
        }
        assertTrue(scn.IsParticipatingInBattle(scn.GetLSCard("cal")));
    }

    private int Cost(String companion, boolean sameSite) {
        var scn = Start();
        scn.MoveCardsToLocation(sameSite ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation(), scn.GetLSCard(companion));
        scn.MoveCardsToLSHand(scn.GetLSCard("cal"));
        LSReady(scn, 4);
        return LSPays(scn, "cal", scn.GetDSStartingLocation());
    }

    @Test
    public void CalAlderDeploysForOneLessToSameSiteAsRebelLeader() {
        assertEquals(2 - 1, Cost("leia", true));
        assertEquals(2, Cost("leia", false));
        assertEquals(2, Cost("luke", true));
    }

    private int CostToFire(boolean calHere, String companion) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard(companion), scn.GetDSCard("storm"));
        scn.MoveCardsToLocation(calHere ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation(), scn.GetLSCard("cal"));
        scn.AttachCardsTo(scn.GetDSCard("storm"), scn.GetDSCard("gun"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("gun"), "Fire");
        Pick(scn, VirtualTableScenario.DS, scn.GetLSCard(companion));
        Settle(scn);
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void CalAlderMakesOpponentUseOneMoreForceToFireWeaponAtSameSiteUnlessWithLuke() {
        assertEquals(1 + 1, CostToFire(true, "trooper"));
        assertEquals(1, CostToFire(true, "luke"));
        assertEquals(1, CostToFire(false, "trooper"));
    }

    private boolean HelrotAvailable(boolean calHere) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("storm"));
        if (calHere) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("cal"));
        scn.MoveCardsToDSHand(scn.GetDSCard("helrot"));
        scn.SkipToPhase(Phase.CONTROL);
        return scn.DSCardPlayAvailable(scn.GetDSCard("helrot"));
    }

    @Test
    public void CalAlderStopsElisHelrotFromTransportingCharactersFromHere() {
        assertFalse(HelrotAvailable(true));
        assertTrue(HelrotAvailable(false));
    }

    @Test
    public void CalAlderStopsElisHelrotFromTransportingCharactersToHere() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("cantina"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("storm"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("cal"));
        scn.MoveCardsToDSHand(scn.GetDSCard("helrot"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(scn.GetDSCard("helrot"));
        for (int i = 0; i < 10 && !DSMayChoose(scn, "cantina"); i++) {
            assertTrue(!mayChoose(scn, VirtualTableScenario.DS, scn.GetDSStartingLocation()));
            if (DSMayChoose(scn, "storm")) scn.DSChooseCard(scn.GetDSCard("storm"));
            else if (mayChoose(scn, VirtualTableScenario.DS, scn.GetLSStartingLocation())) scn.DSChooseCard(scn.GetLSStartingLocation());
            else Step(scn);
        }
        assertTrue(DSMayChoose(scn, "cantina"));
        assertTrue(!mayChoose(scn, VirtualTableScenario.DS, scn.GetDSStartingLocation()));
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
