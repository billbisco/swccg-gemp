package com.gempukku.swccgo.cards.set221.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.decisions.AwaitingDecisionType;
import java.util.function.BooleanSupplier;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_221_003_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("gift", "221_3");
                    put("r2", "1_25"); // R4-E1 (droid)
                    put("luke", "1_19");
                    put("han", "1_11");
                    put("chewie", "2_3");
                    put("lando", "5_5");
                    put("leia", "1_17");
                    put("chamber", "6_81"); // Jabba's Palace: Audience Chamber
                    put("otherSite", "112_2"); // Jabba's Palace: Antechamber
                    put("alternatives", "2_44"); // Alternatives To Fighting
                    put("xwing", "1_146");
                    put("tibrin", "6_87");
                    put("descent", "4_20"); // Descent Into The Dark (Immediate Effect)
                }},
                new HashMap<>() {{
                    put("controlDS", "12_146"); // Control
                    put("st1", "1_194");
                    put("st2", "1_194");
                    put("rifle", "1_312"); // Blaster Rifle
                    put("rifle2", "1_312");
                    put("tie", "1_304");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void AGiftStatsAreCorrect() {
        /**
         * Title: A Gift
         * Side: Light
         * Type: Effect
         * Subtype: IMMEDIATE
         * Uniqueness: UNIQUE
         * Destiny: 4
         * Icons: Effect, Jabbas Palace, Virtual Set 21
         * Set: Virtual Set 21
         * Lore: 'As a token of my good will, I present to you a gift: these two droids. Both are hardworking and will serve you well.'
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("gift").getBlueprint();

        assertEquals("A Gift", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.IMMEDIATE, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals("'As a token of my good will, I present to you a gift: these two droids. Both are hardworking and will serve you well.'", card.getLore());
        assertEquals(ExpansionSet.SET_21, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.JABBAS_PALACE);
            add(Icon.VIRTUAL_SET_21);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start(boolean effectOnTable) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("chamber"));
        scn.MoveLocationToTable(scn.GetLSCard("otherSite"));
        if (effectOnTable) scn.MoveCardsToLSSideOfTable(scn.GetLSCard("gift"));
        return scn;
    }

    private boolean DeployOffered(VirtualTableScenario scn, String mover, PhysicalCardImpl from, PhysicalCardImpl to) {
        scn.MoveCardsToLocation(from, scn.GetLSCard(mover));
        scn.MoveCardsToLSHand(scn.GetLSCard("gift"));
        scn.SkipToLSTurn();
        scn.LSActivateForceCheat(4);
        scn.SkipToPhase(Phase.MOVE);
        scn.LSMoveCard(scn.GetLSCard(mover), to);
        return OfferedUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("gift"), "", scn::AwaitingDSMovePhaseActions);
    }

    @Test
    public void AGiftDeploysOnTableWhenYouJustMovedDroidToAudienceChamber() {
        //test1: a droid to Audience Chamber; test2: another character; test3: a droid to another site
        var scn = Start(false);
        assertTrue(DeployOffered(scn, "r2", scn.GetLSCard("otherSite"), scn.GetLSCard("chamber")));
        scn.LSPlayCard(scn.GetLSCard("gift"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("gift")); //test1
        scn = Start(false);
        assertFalse(DeployOffered(scn, "luke", scn.GetLSCard("otherSite"), scn.GetLSCard("chamber"))); //test2
        scn = Start(false);
        assertFalse(DeployOffered(scn, "r2", scn.GetLSCard("chamber"), scn.GetLSCard("otherSite"))); //test3
    }

    private boolean BattleCanceled(boolean effectOnTable) {
        var scn = Start(effectOnTable);
        var site = scn.GetLSCard("tibrin");
        scn.MoveLocationToTable(site);
        scn.MoveCardsToLocation(site, scn.GetLSCard("xwing"), scn.GetDSCard("tie"));
        scn.MoveCardsToLSHand(scn.GetLSCard("alternatives"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.LSActivateForceCheat(5);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        for (int i = 0; i < 12 && scn.IsActiveBattle() && !scn.AwaitingDSWeaponsSegmentActions() && !scn.AwaitingLSWeaponsSegmentActions(); i++) {
            if (Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("alternatives"), "")) scn.LSPlayCard(scn.GetLSCard("alternatives"));
            else Step(scn);
        }
        return !scn.IsActiveBattle();
    }

    @Test
    public void AGiftStopsYouCancelingBattles() {
        assertTrue(BattleCanceled(false));
        assertFalse(BattleCanceled(true));
    }

    /** Dark Side's armed trooper battles Han and a friend; returns whether Han may be targeted. */
    private boolean HanMayBeTargeted(boolean effectOnTable, String friend, boolean friendHere) {
        var scn = Start(effectOnTable);
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("han"), scn.GetLSCard("leia"), scn.GetDSCard("st1"));
        if (friend != null) scn.MoveCardsToLocation(friendHere ? site : scn.GetLSStartingLocation(), scn.GetLSCard(friend));
        scn.AttachCardsTo(scn.GetDSCard("st1"), scn.GetDSCard("rifle"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(5);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("rifle"), "Fire");
        scn.DSUseCardAction(scn.GetDSCard("rifle"), "Fire");
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetLSCard("leia")));
        return scn.DSHasCardChoiceAvailable(scn.GetLSCard("han"));
    }

    @Test
    public void AGiftProtectsHanFromWeaponsWithChewieLandoOrLuke() {
        for (String friend : List.of("chewie", "lando", "luke")) assertFalse(HanMayBeTargeted(true, friend, true));
        assertTrue(HanMayBeTargeted(true, null, true));
        assertTrue(HanMayBeTargeted(true, "luke", false));
        assertTrue(HanMayBeTargeted(false, "luke", true));
    }

    @Test
    public void AGiftDoesNotProtectHanWhileHisOnlyFriendIsHit() {
        var scn = Start(true);
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("han"), scn.GetLSCard("luke"), scn.GetDSCard("st1"), scn.GetDSCard("st2"));
        scn.AttachCardsTo(scn.GetDSCard("st1"), scn.GetDSCard("rifle"));
        scn.AttachCardsTo(scn.GetDSCard("st2"), scn.GetDSCard("rifle2"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(8);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("rifle"), "Fire");
        scn.PrepareDSDestiny(7);
        scn.DSUseCardAction(scn.GetDSCard("rifle"), "Fire");
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetLSCard("han")));
        scn.DSChooseCard(scn.GetLSCard("luke"));
        for (int i = 0; i < 40 && !scn.AwaitingLSWeaponsSegmentActions(); i++) Step(scn);
        assertTrue(scn.GetLSCard("luke").isHit());
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("rifle2"), "Fire");
        scn.DSUseCardAction(scn.GetDSCard("rifle2"), "Fire");
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetLSCard("han")));
    }

    private boolean ControlMayCancel(String immediateEffect) {
        var scn = Start(false);
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard(immediateEffect));
        scn.MoveCardsToDSHand(scn.GetDSCard("controlDS"));
        scn.SkipToPhase(Phase.CONTROL);
        return scn.DSCardPlayAvailable(scn.GetDSCard("controlDS"));
    }

    @Test
    public void AGiftIsImmuneToControl() {
        assertFalse(ControlMayCancel("gift"));
        assertTrue(ControlMayCancel("descent"));
    }

    private VirtualTableScenario GetObjectiveScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("gift", "221_3");
                    put("luke", "1_19");
                    put("leia", "1_17");
                    put("chewie", "2_3");
                    put("lando", "5_5");
                    put("eisley", "1_133"); // Tatooine: Mos Eisley
                    put("dunes", "1_130"); // Tatooine: Dune Sea
                }},
                new HashMap<>() {{
                    put("decree", "200_108"); // Imperial Decree ([Set 0])
                    put("st1", "1_194");
                }},
                30, 30, StartingSetup.ProfitObjective, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    /** Light Side occupies four battlegrounds with named characters; Dark Side has Imperial Decree and one battleground. */
    private int LostToOrBeDestroyed(boolean effectOnTable, boolean decree, int battlegrounds) {
        var scn = GetObjectiveScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSCard("chamber"), scn.GetLSCard("leia"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSChooseAction("Release an unattended frozen captive");
        scn.LSChooseCard(scn.GetLSCard("han"));
        scn.PassAllResponses();
        assertTrue(scn.GetLSCard("profit").isFlipped());
        scn.MoveLocationToTable(scn.GetLSCard("eisley"));
        scn.MoveLocationToTable(scn.GetLSCard("dunes"));
        if (battlegrounds > 1) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        if (battlegrounds > 2) scn.MoveCardsToLocation(scn.GetLSCard("eisley"), scn.GetLSCard("chewie"));
        if (battlegrounds > 3) scn.MoveCardsToLocation(scn.GetLSCard("dunes"), scn.GetLSCard("lando"));
        if (effectOnTable) scn.MoveCardsToLSSideOfTable(scn.GetLSCard("gift"));
        if (decree) {
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("decree"));
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("st1"));
        }
        scn.SkipToDSTurn();
        scn.SkipToLSTurn(Phase.CONTROL);
        int before = scn.GetDSLostPileCount();
        scn.LSUseCardAction(scn.GetLSCard("profit"), "Make opponent lose");
        for (int i = 0; i < 40 && !scn.AwaitingDSControlPhaseActions(); i++) {
            if (Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("decree"), "")) scn.DSUseCardAction(scn.GetDSCard("decree"), "");
            else Step(scn);
        }
        return scn.GetDSLostPileCount() - before;
    }

    @Test
    public void AGiftLimitsForceLossFromOrBeDestroyedToThree() {
        assertEquals(4, LostToOrBeDestroyed(false, false, 4));
        assertEquals(3, LostToOrBeDestroyed(true, false, 4));
        assertEquals(2, LostToOrBeDestroyed(true, false, 2));
    }

    @Test
    public void AGiftStopsForceLossFromOrBeDestroyedBeingReduced() {
        assertEquals(1, LostToOrBeDestroyed(false, true, 2));
        assertEquals(2, LostToOrBeDestroyed(true, true, 2));
    }

    private boolean OfferedUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text, BooleanSupplier end) {
        for (int i = 0; i < 40 && !end.getAsBoolean(); i++) {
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
        else if (scn.GetAwaitingDecision(decider).getDecisionType() == AwaitingDecisionType.MULTIPLE_CHOICE) scn.PlayerDecided(decider, "0");
        else if (scn.GetAwaitingDecision(decider).getDecisionType() == AwaitingDecisionType.CARD_SELECTION && !scn.GetADParamAsList(decider, "min").getFirst().equals("0"))
            scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (scn.GetAwaitingDecision(decider).getDecisionType() == AwaitingDecisionType.ARBITRARY_CARDS && !scn.GetADParamAsList(decider, "min").getFirst().equals("0"))
            scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").get(scn.GetADParamAsList(decider, "selectable").indexOf("true")));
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
