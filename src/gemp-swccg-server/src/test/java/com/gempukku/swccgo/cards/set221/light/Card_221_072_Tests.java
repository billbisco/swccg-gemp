package com.gempukku.swccgo.cards.set221.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_221_072_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("techs", "221_72");
                    put("luke", "1_19");
                    put("trooper", "1_28");
                    put("leia", "1_17");
                }},
                new HashMap<>() {{
                    put("counter", "1_238"); // Counter Assault (cancels a Force drain)
                    put("image", "200_107"); // Image Of The Dark Lord (Force drains -1)
                    put("cantina", "1_290"); // Tatooine: Cantina
                    put("eisley", "1_295"); // Tatooine: Mos Eisley (smugglers forfeit +1)
                    put("evazan", "1_172"); // Dr. Evazan (smuggler)
                    put("core", "1_283"); // Death Star: Central Core (no Light Side icons)
                    put("torent", "7_206"); // Sergeant Torent (adds to total battle destiny)
                    put("deathTrooper", "1_170");
                    put("vader", "1_168");
                    put("st1", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void ScannerTechsStatsAreCorrect() {
        /**
         * Title: Scanner Techs
         * Side: Light
         * Type: Effect
         * Subtype: NORMAL
         * Uniqueness: UNRESTRICTED
         * Destiny: 5
         * Icons: Effect, A New Hope, Virtual Set 21
         * Keywords: Deploys On Location
         * Set: Virtual Set 21
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("techs").getBlueprint();

        assertEquals("Scanner Techs", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.SET_21, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.A_NEW_HOPE);
            add(Icon.VIRTUAL_SET_21);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_LOCATION);
        }});
    }

    private VirtualTableScenario Start(String techsAt) {
        var scn = GetScenario();
        scn.StartGame();
        for (String site : new String[]{"cantina", "eisley", "core"}) scn.MoveLocationToTable(scn.GetDSCard(site));
        if (techsAt != null) scn.AttachCardsTo(scn.GetDSCard(techsAt), scn.GetLSCard("techs"));
        return scn;
    }

    @Test
    public void ScannerTechsDeploysOnAnyLocation() {
        var scn = Start(null);
        scn.MoveCardsToLSHand(scn.GetLSCard("techs"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPlayCard(scn.GetLSCard("techs"));
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetDSCard("cantina"), scn.GetDSCard("core"), scn.GetLSStartingLocation()));
        scn.LSChooseCard(scn.GetDSCard("cantina"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("cantina"), scn.GetLSCard("techs")));
    }

    private boolean DrainMayBeCanceled(String techsAt) {
        var scn = Start(techsAt);
        scn.MoveCardsToLocation(scn.GetDSCard("cantina"), scn.GetLSCard("trooper"));
        scn.MoveCardsToDSHand(scn.GetDSCard("counter"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.DSActivateForceCheat(3);
        scn.LSForceDrainAt(scn.GetDSCard("cantina"));
        for (int i = 0; i < 8 && !scn.AwaitingDSForceLossPayment(); i++) {
            if (Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("counter"), "")) return true;
            Step(scn);
        }
        return false;
    }

    @Test
    public void ScannerTechsKeepsOpponentFromCancelingYourForceDrainHere() {
        assertTrue(DrainMayBeCanceled(null));
        assertTrue(DrainMayBeCanceled("eisley"));
        assertFalse(DrainMayBeCanceled("cantina"));
    }

    private int DrainWithImageOfTheDarkLord(String techsAt) {
        var scn = Start(techsAt);
        scn.MoveCardsToLocation(scn.GetDSCard("cantina"), scn.GetLSCard("trooper"));
        scn.AttachCardsTo(scn.GetDSCard("cantina"), scn.GetDSCard("image"));
        scn.SkipToLSTurn(Phase.CONTROL);
        return LSDrain(scn, scn.GetDSCard("cantina"));
    }

    @Test
    public void ScannerTechsKeepsOpponentFromReducingYourForceDrainHere() {
        int reduced = DrainWithImageOfTheDarkLord(null);
        assertEquals(reduced + 1, DrainWithImageOfTheDarkLord("cantina"));
    }

    private int CostOfBattle(String techsAt, boolean lightInitiates) {
        var scn = Start(techsAt);
        scn.MoveCardsToLocation(scn.GetDSCard("cantina"), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        if (!lightInitiates) {
            scn.SkipToPhase(Phase.BATTLE);
            int force = scn.GetDSForcePileCount();
            scn.DSInitiateBattle(scn.GetDSCard("cantina"));
            return force - scn.GetDSForcePileCount();
        }
        scn.SkipToLSTurn(Phase.BATTLE);
        int force = scn.GetLSForcePileCount();
        scn.LSInitiateBattle(scn.GetDSCard("cantina"));
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void ScannerTechsLetsYouInitiateBattlesHereForFree() {
        assertEquals(0, CostOfBattle("cantina", true));
        assertEquals(1, CostOfBattle("eisley", true));
        assertEquals(1, CostOfBattle("cantina", false));
    }

    @Test
    public void ScannerTechsMayDrawTopCardOfReserveDeckAfterYouInitiateBattleHere() {
        var scn = Start("cantina");
        scn.MoveCardsToLocation(scn.GetDSCard("cantina"), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("leia"));
        scn.LSInitiateBattle(scn.GetDSCard("cantina"));
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("techs"), "Draw");
        scn.LSUseCardAction(scn.GetLSCard("techs"), "Draw");
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("leia"));
    }

    @Test
    public void ScannerTechsDoesNotDrawWhenOpponentInitiates() {
        var scn = Start("cantina");
        scn.MoveCardsToLocation(scn.GetDSCard("cantina"), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSCard("cantina"));
        for (int i = 0; i < 20 && !scn.AwaitingDSWeaponsSegmentActions(); i++) {
            assertFalse(Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("techs"), "Draw"));
            Step(scn);
        }
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
    }

    @Test
    public void ScannerTechsKeepsForfeitValuesFromIncreasingHere() {
        var scn = Start(null);
        scn.MoveCardsToLocation(scn.GetDSCard("eisley"), scn.GetDSCard("evazan"));
        assertEquals(4, scn.GetForfeit(scn.GetDSCard("evazan")), scn.epsilon);
        scn.AttachCardsTo(scn.GetDSCard("eisley"), scn.GetLSCard("techs"));
        assertEquals(3, scn.GetForfeit(scn.GetDSCard("evazan")), scn.epsilon);
    }

    private int TotalDestinyWithTorent(String techsAt) {
        var scn = Start(techsAt);
        scn.MoveCardsToLocation(scn.GetDSCard("cantina"), scn.GetLSCard("luke"), scn.GetDSCard("torent"), scn.GetDSCard("deathTrooper"), scn.GetDSCard("st1"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSCard("cantina"));
        scn.PrepareDSDestiny(3);
        for (int i = 0; i < 60 && !scn.IsReachedDamageSegment(); i++) Step(scn);
        return scn.GetDSTotalDestiny();
    }

    @Test
    public void ScannerTechsKeepsTotalBattleDestinyFromIncreasingHere() {
        assertEquals(TotalDestinyWithTorent("cantina") + 1, TotalDestinyWithTorent("eisley"));
    }

    private int LSDrain(VirtualTableScenario scn, PhysicalCardImpl location) {
        scn.LSForceDrainAt(location);
        scn.PassResponses("FORCE_DRAIN_INITIATED");
        int amount = scn.GetForceDrainTotal();
        scn.PassAllResponses();
        while (scn.AwaitingDSForceLossPayment()) {
            scn.DSPayForceLossFromReserveDeck();
            scn.PassAllResponses();
        }
        return amount;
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
