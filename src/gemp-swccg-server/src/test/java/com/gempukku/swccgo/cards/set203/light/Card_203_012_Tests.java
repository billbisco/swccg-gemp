package com.gempukku.swccgo.cards.set203.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.function.BooleanSupplier;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_203_012_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("toryn", "203_12");
                    put("luke", "1_19"); // (ability 4)
                    put("obiwan", "1_21");
                    put("trooper", "3_17"); // Rogue Gunner (Rebel of ability 1)
                    put("wuher", "6_21"); // Jess (alien of ability 2)
                    put("transport", "5_86"); // Bright Hope (transport)
                    put("corvette", "1_140");
                    put("tibrin", "6_87");
                    put("old", "1_27"); // Rebel Pilot
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("motti", "1_164");
                    put("tie", "1_304");
                    put("destroyer", "1_302");
                    put("storm", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void TorynFarrStatsAreCorrect() {
        /**
         * Title: Toryn Farr
         * Side: Light
         * Type: Rebel
         * Uniqueness: UNIQUE
         * Destiny: 4
         * Deploy: 2
         * Power: 1
         * Ability: 2
         * Forfeit: 3
         * Icons: Rebel, Hoth, Pilot, Virtual Set 3
         * Keywords: Female
         * Set: Virtual Set 3
         * Lore: Chief Controller at Echo Command. Responsible for communicating orders to the troops. Personally gives firing orders to Ion Cannon Control.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("toryn").getBlueprint();

        assertEquals("Toryn Farr", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals("Chief Controller at Echo Command. Responsible for communicating orders to the troops. Personally gives firing orders to Ion Cannon Control.", card.getLore());
        assertEquals(ExpansionSet.SET_3, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.HOTH);
            add(Icon.PILOT);
            add(Icon.VIRTUAL_SET_3);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private int Destiny(boolean here) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("obiwan"), scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(here ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation(), scn.GetLSCard("toryn"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(scn.GetDSStartingLocation());
        scn.SkipToPowerSegment();
        scn.PrepareLSDestiny(3);
        return BattleDestinyTotal(scn, VirtualTableScenario.LS);
    }

    @Test
    public void TorynFarrAddsOneToYourTotalBattleDestinyHere() {
        assertEquals(3 + 1, Destiny(true));
        assertEquals(3, Destiny(false));
    }

    private int SpaceDestiny(String ship) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("tibrin"));
        scn.MoveCardsToLocation(scn.GetLSCard("tibrin"), scn.GetLSCard(ship), scn.GetDSCard("destroyer"));
        scn.BoardAsPassenger(scn.GetLSCard(ship), scn.GetLSCard("obiwan"));
        scn.BoardAsPilot(scn.GetLSCard(ship), scn.GetLSCard("toryn"), scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(scn.GetLSCard("tibrin"));
        scn.SkipToPowerSegment();
        scn.PrepareLSDestiny(3);
        return BattleDestinyTotal(scn, VirtualTableScenario.LS);
    }

    @Test
    public void TorynFarrAddsTwoToYourTotalBattleDestinyWhilePilotingTransport() {
        assertEquals(3 + 2, SpaceDestiny("transport"));
        assertEquals(3 + 1, SpaceDestiny("corvette"));
    }

    @Test
    public void TorynFarrAddsTwoToPowerOfAnythingShePilots() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("tibrin"));
        scn.MoveCardsToLocation(scn.GetLSCard("tibrin"), scn.GetLSCard("corvette"));
        int before = scn.GetPower(scn.GetLSCard("corvette"));
        scn.BoardAsPilot(scn.GetLSCard("corvette"), scn.GetLSCard("toryn"));
        assertEquals(before + 2, scn.GetPower(scn.GetLSCard("corvette")));
    }

    private VirtualTableScenario Forfeited(String card, boolean torynHere) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard(card), card.equals("trooper") ? scn.GetDSCard("motti") : scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(torynHere ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation(), scn.GetLSCard("toryn"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("old"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        scn.PrepareDSDestiny(0);
        for (int i = 0; i < 60 && !scn.LSDecisionAvailable("Choose Force to lose or a card from battle") && !scn.LSDecisionAvailable("to forfeit"); i++) Step(scn);
        scn.LSChooseCard(scn.GetLSCard(card));
        return scn;
    }

    @Test
    public void TorynFarrRetrievesRebelOfAbilityLessThanThreeForfeitedHereWhenBattleJustEnded() {
        //test1: only the Rebel forfeited here; test2: retrieved
        var scn = Forfeited("trooper", true);
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("toryn"), "Retrieve");
        scn.LSUseCardAction(scn.GetLSCard("toryn"), "Retrieve");
        for (int i = 0; i < 20 && scn.GetLSLostPile().contains(scn.GetLSCard("trooper")); i++) {
            assertTrue(!LSMayChoose(scn, "old")); //test1
            if (LSMayChoose(scn, "trooper")) scn.LSChooseCard(scn.GetLSCard("trooper"));
            else Step(scn);
        }
        assertInZone(Zone.USED_PILE, scn.GetLSCard("trooper")); //test2
    }

    @Test
    public void TorynFarrDoesNotRetrieveAnotherCharacterOrFromAnotherLocation() {
        //test1: ability 4; test2: not a Rebel; test3: elsewhere
        assertFalse(RetrieveOffered(Forfeited("luke", true))); //test1
        assertFalse(RetrieveOffered(Forfeited("wuher", true))); //test2
        assertFalse(RetrieveOffered(Forfeited("trooper", false))); //test3
    }

    private boolean RetrieveOffered(VirtualTableScenario scn) {
        boolean offered = OfferedUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("toryn"), "Retrieve", scn::AwaitingLSBattlePhaseActions);
        assertEquals(Zone.AT_LOCATION, scn.GetLSCard("toryn").getZone());
        return offered;
    }

    private boolean LSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card));
    }

    private int BattleDestinyTotal(VirtualTableScenario scn, String player) {
        int best = 0;
        for (int i = 0; i < 60 && scn.IsActiveBattle() && !scn.IsReachedDamageSegment(); i++) {
            Step(scn);
            if (scn.IsActiveBattle()) best = Math.max(best, player.equals(VirtualTableScenario.LS) ? scn.GetLSTotalDestiny() : scn.GetDSTotalDestiny());
        }
        return best;
    }

    private boolean OfferedUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text, BooleanSupplier end) {
        for (int i = 0; i < 100 && !end.getAsBoolean(); i++) {
            if (Offered(scn, player, card, text)) return true;
            Step(scn);
        }
        assertTrue(end.getAsBoolean());
        return false;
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
