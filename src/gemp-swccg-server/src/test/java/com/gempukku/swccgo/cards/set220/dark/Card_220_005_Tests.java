package com.gempukku.swccgo.cards.set220.dark;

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

public class Card_220_005_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("obiwan", "1_21");
                    put("xwing", "1_146");
                    put("blaster", "1_152");
                    put("five", "1_76"); // Don't Get Cocky (destiny 5)
                }},
                new HashMap<>() {{
                    put("zuckuss", "220_5");
                    put("hunter", "5_177"); // Slave I ([Independent] starship)
                    put("destroyer", "1_302");
                    put("storm", "1_194");
                    put("gun", "1_317");
                    put("vader", "1_168");
                    put("saber", "1_324"); // Vader's Lightsaber (draws two destiny)
                    put("dantooine", "1_282");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void ZuckussStatsAreCorrect() {
        /**
         * Title: Zuckuss
         * Side: Dark
         * Type: Alien
         * Uniqueness: UNIQUE
         * Destiny: 1
         * Deploy: 3
         * Power: 3
         * Ability: 4
         * Forfeit: 4
         * Icons: Alien, Pilot, Warrior, Dagobah, Virtual Set 20
         * Keywords: Bounty Hunter, Scout
         * Species: Gand
         * Persona: Zuckuss
         * Set: Virtual Set 20
         * Lore: Male Gand. Practitioner of ancient religious findsman vocation. Bounty hunter and scout. Gains surprisingly accurate information through mystical visions during meditation.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("zuckuss").getBlueprint();

        assertEquals("Zuckuss", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(4, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals("Male Gand. Practitioner of ancient religious findsman vocation. Bounty hunter and scout. Gains surprisingly accurate information through mystical visions during meditation.", card.getLore());
        assertEquals(Species.GAND, card.getSpecies());
        assertTrue(card.hasPersona(Persona.ZUCKUSS));
        assertEquals(ExpansionSet.SET_20, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.DAGOBAH);
            add(Icon.VIRTUAL_SET_20);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BOUNTY_HUNTER);
            add(Keyword.SCOUT);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void ZuckussAddsTwoToPowerOfAnythingHePilots() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), scn.GetDSCard("destroyer"));
        scn.BoardAsPilot(scn.GetDSCard("destroyer"), scn.GetDSCard("zuckuss"));
        assertEquals(8 + 2, scn.GetPower(scn.GetDSCard("destroyer")));
    }

    private VirtualTableScenario Drawing(String ship, boolean here) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
        var at = ship == null ? scn.GetDSStartingLocation() : scn.GetDSCard("dantooine");
        if (ship == null) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("storm"), scn.GetLSCard("obiwan"));
        else scn.MoveCardsToLocation(at, scn.GetDSCard(ship), scn.GetLSCard("xwing"));
        if (ship != null) scn.BoardAsPilot(scn.GetDSCard(ship), scn.GetDSCard("zuckuss"));
        else scn.MoveCardsToLocation(here ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation(), scn.GetDSCard("zuckuss"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("five"));
        scn.DSInitiateBattle(at);
        scn.PrepareLSDestiny(2);
        scn.PrepareDSDestiny(2);
        return scn;
    }

    private boolean MayReset(String ship, boolean here) {
        var scn = Drawing(ship, here);
        return OfferedUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("zuckuss"), "Reset destiny", () -> scn.IsReachedDamageSegment() || !scn.IsActiveBattle());
    }

    @Test
    public void ZuckussResetsJustDrawnDestinyIfPresentOrPilotingIndependentStarship() {
        //test1: present; test2: piloting an [Independent] starship; test3: another starship, or not in the battle
        assertTrue(MayReset(null, true)); //test1
        assertTrue(MayReset("hunter", true)); //test2
        assertFalse(MayReset("destroyer", true)); //test3
        assertFalse(MayReset(null, false));
    }

    @Test
    public void ZuckussMakesJustDrawnDestinyEqualToPrintedDestinyOfTopCardOfOpponentsLostPileOrDeclines() {
        int[] total = new int[2];
        for (int use = 0; use < 2; use++) {
            var scn = Drawing(null, true);
            PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("zuckuss"), "Reset destiny");
            boolean opponents = scn.gameState().getTopDrawDestinyState().getDrawDestinyEffect().getPlayerDrawingDestiny().equals(VirtualTableScenario.LS);
            if (use == 1) scn.DSUseCardAction(scn.GetDSCard("zuckuss"), "Reset destiny");
            total[use] = BattleDestinyTotal(scn, opponents ? VirtualTableScenario.LS : VirtualTableScenario.DS);
        }
        assertEquals(2, total[0]);
        assertEquals(5, total[1]);
    }

    private VirtualTableScenario WithShots(int shots) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("zuckuss"), scn.GetDSCard("storm"), scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("blaster"));
        scn.AttachCardsTo(scn.GetDSCard("storm"), scn.GetDSCard("gun"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.LSActivateForceCheat(4);
        scn.DSActivateForceCheat(4);
        assertEquals(2, AttritionImmunity(scn, scn.GetDSCard("zuckuss")), scn.epsilon);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        if (shots > 0) {
            PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("gun"), "Fire");
            scn.PrepareDSDestiny(0);
            scn.DSUseCardAction(scn.GetDSCard("gun"), "Fire");
            Pick(scn, VirtualTableScenario.DS, scn.GetLSCard("luke"));
            Settle(scn);
        }
        if (shots > 1) {
            PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("blaster"), "Fire");
            scn.PrepareLSDestiny(0);
            scn.LSUseCardAction(scn.GetLSCard("blaster"), "Fire");
            Pick(scn, VirtualTableScenario.LS, scn.GetDSCard("storm"));
            Settle(scn);
        }
        assertTrue(scn.IsActiveBattle());
        return scn;
    }

    @Test
    public void ZuckussImmunityToAttritionGrowsWithWeaponDestinyDrawsCompletedThisBattle() {
        //test1: none, one, two draws of either player; test2: only for this battle
        for (int shots = 0; shots < 3; shots++) {
            var scn = WithShots(shots);
            assertEquals(2 + shots, AttritionImmunity(scn, scn.GetDSCard("zuckuss")), scn.epsilon); //test1
        }
        var later = WithShots(1);
        later.PrepareLSDestiny(0);
        for (int i = 0; i < 100 && later.IsActiveBattle(); i++) Step(later);
        assertAtLocation(later.GetDSStartingLocation(), later.GetDSCard("zuckuss"));
        assertEquals(2, AttritionImmunity(later, later.GetDSCard("zuckuss")), later.epsilon); //test2
    }

    @Test
    public void ZuckussImmunityToAttritionGrowsByTwoWhenOneWeaponDrawsTwoDestiny() {
        var scn = Start();
        var zuckuss = scn.GetDSCard("zuckuss");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), zuckuss, scn.GetDSCard("vader"), scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("saber"));
        scn.EnsureDSForcePile(4);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        assertEquals(2, AttritionImmunity(scn, zuckuss), scn.epsilon);
        scn.PrepareDSDestiny(0);
        scn.PrepareDSDestiny(1);
        scn.DSUseCardAction(scn.GetDSCard("saber"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertEquals(2 + 2, AttritionImmunity(scn, zuckuss), scn.epsilon);
    }

    private float AttritionImmunity(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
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
