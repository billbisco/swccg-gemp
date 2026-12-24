package com.gempukku.swccgo.cards.set226.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_226_026_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("vos", "226_26");
                    put("xwing", "1_146");
                    put("tibrin", "6_87");
                    put("approach", "5_42"); // Dark Approach
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("dooku", "200_76");
                    put("ventress", "221_8");
                    put("grievous", "203_27");
                    put("vader", "1_168");
                    put("saber", "1_324"); // Dark Jedi Lightsaber
                    put("maul", "14_77"); // Darth Maul With Lightsaber
                    put("sniper", "2_139");
                    put("st1", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void QuinlanVosStatsAreCorrect() {
        /**
         * Title: Quinlan Vos
         * Side: Light
         * Type: Jedi Master
         * Uniqueness: UNIQUE
         * Destiny: 1
         * Deploy: 8
         * Power: 7
         * Ability: 7
         * Forfeit: 8
         * Icons: Jedi Master, Pilot, Warrior, Virtual Set 26
         * Keywords: Jedi Survivor
         * Set: Virtual Set 26
         * Lore: Jedi survivor.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("vos").getBlueprint();

        assertEquals("Quinlan Vos", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(8, card.getDeployCost(), scn.epsilon);
        assertEquals(7, card.getPower(), scn.epsilon);
        assertEquals(7, card.getAbility(), scn.epsilon);
        assertEquals(8, card.getForfeit(), scn.epsilon);
        assertEquals("Jedi survivor.", card.getLore());
        assertEquals(ExpansionSet.SET_26, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.JEDI_MASTER);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JEDI_MASTER);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_26);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.JEDI_SURVIVOR);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void QuinlanVosAddsTwoToPowerOfAnythingHePilots() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("tibrin"));
        scn.MoveCardsToLocation(scn.GetLSCard("tibrin"), scn.GetLSCard("xwing"));
        int power = scn.GetPower(scn.GetLSCard("xwing"));
        scn.BoardAsPilot(scn.GetLSCard("xwing"), scn.GetLSCard("vos"));
        assertEquals(power + 2, scn.GetPower(scn.GetLSCard("xwing")));
    }

    private int BattleDestinyDrawsWith(String enemy) {
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("vos"), scn.GetDSCard(enemy));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        return scn.GetLSBattleDestinyCount();
    }

    @Test
    public void QuinlanVosAddsOneBattleDestinyWithDookuGrievousOrVentress() {
        assertEquals(2, BattleDestinyDrawsWith("dooku"));
        assertEquals(2, BattleDestinyDrawsWith("grievous"));
        assertEquals(2, BattleDestinyDrawsWith("ventress"));
        assertEquals(1, BattleDestinyDrawsWith("vader"));
    }

    @Test
    public void QuinlanVosMayPeekAtTopCardOfAnyReserveDeckOncePerTurn() {
        //test1: either player's Reserve Deck; test2: once per turn
        var scn = Start();
        var vos = scn.GetLSCard("vos");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), vos);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("dooku"));
        scn.LSUseCardAction(vos, "Peek at top card");
        assertEquals(2, scn.LSGetCardChoices().size()); //test1
        scn.LSChooseCard(scn.GetDSCard("dooku"));
        scn.LSDismissRevealedCards();
        scn.PassAllResponses();
        scn.DSPass();
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertEquals(Zone.TOP_OF_RESERVE_DECK, scn.GetDSCard("dooku").getZone());
        assertFalse(scn.LSCardActionAvailable(vos, "Peek at top card")); //test2
    }

    private VirtualTableScenario WeaponFiredAtLuke(String shooter, boolean vosHere) {
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard(shooter));
        scn.MoveCardsToLocation(vosHere ? site : scn.GetLSStartingLocation(), scn.GetLSCard("vos"));
        if (shooter.equals("vader")) scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("saber"));
        scn.DSActivateForceCheat(5);
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.DSUseCardAction(scn.GetDSCard(shooter.equals("vader") ? "saber" : "maul"));
        scn.DSChooseCard(scn.GetLSCard("luke"));
        return scn;
    }

    @Test
    public void QuinlanVosMaySubtractOneFromWeaponDestinyHere() {
        //test1: offered after a weapon destiny draw here; test2: shares the once per turn with peeking
        var scn = WeaponFiredAtLuke("vader", true);
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("vos"), "Subtract 1"); //test1
        scn.LSUseCardAction(scn.GetLSCard("vos"), "Subtract 1");
        scn.PassAllResponses();
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("vos"), "Peek")); //test2
    }

    @Test
    public void QuinlanVosMaySubtractOneFromPermanentWeaponDestinyHere() {
        var scn = WeaponFiredAtLuke("maul", true);
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("vos"), "Subtract 1");
        assertTrue(scn.LSCardActionAvailable(scn.GetLSCard("vos"), "Subtract 1"));
    }

    @Test
    public void QuinlanVosMayNotSubtractFromWeaponDestinyElsewhere() {
        var scn = WeaponFiredAtLuke("vader", false);
        for (int i = 0; i < 40 && !scn.GetLSCard("luke").isHit() && !scn.AwaitingLSWeaponsSegmentActions(); i++) {
            assertFalse(Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("vos"), "Subtract 1"));
            Step(scn);
        }
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
    }

    private Zone DarkApproachPlayedGoesTo(boolean vosOnTable) {
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("st1"));
        if (vosOnTable) scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("vos"));
        scn.MoveCardsToLSHand(scn.GetLSCard("approach"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("approach"), "");
        scn.LSPlayCard(scn.GetLSCard("approach"));
        scn.PassAllResponses();
        return scn.GetLSCard("approach").getZone();
    }

    @Test
    public void QuinlanVosMakesDarkApproachAUsedInterrupt() {
        assertEquals(Zone.TOP_OF_USED_PILE, DarkApproachPlayedGoesTo(true));
        assertEquals(Zone.TOP_OF_LOST_PILE, DarkApproachPlayedGoesTo(false));
    }

    @Test
    public void QuinlanVosIsImmuneToSniper() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("vos"), scn.GetLSCard("luke"));
        assertTrue(ImmuneTo(scn, scn.GetLSCard("vos"), Title.Sniper));
        assertFalse(ImmuneTo(scn, scn.GetLSCard("luke"), Title.Sniper));
    }

    @Test
    public void QuinlanVosIsImmuneToAttritionLessThanSixOrEightIfAlone() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("vos"), scn.GetDSCard("st1"));
        assertEquals(8, AttritionImmunity(scn, scn.GetLSCard("vos")), scn.epsilon);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        assertEquals(6, AttritionImmunity(scn, scn.GetLSCard("vos")), scn.epsilon);
    }

    private boolean ImmuneTo(VirtualTableScenario scn, PhysicalCardImpl card, String title) {
        return scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), card, title);
    }

    private float AttritionImmunity(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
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
        else scn.PlayerPass(decider);
    }

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }

    private void PassUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        for (int i = 0; i < 40 && !Offered(scn, player, card, text); i++) {
            Step(scn);
        }
        assertTrue(Offered(scn, player, card, text));
    }
}
