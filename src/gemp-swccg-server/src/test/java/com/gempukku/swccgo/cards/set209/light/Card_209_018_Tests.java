package com.gempukku.swccgo.cards.set209.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_209_018_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("stardust", "209_18");
                    put("vault", "209_25"); // Scarif: Data Vault
                    put("leia", "1_17"); // Leia Organa (a spy)
                    put("momaw", "1_20"); // Momaw Nadon (a spy)
                    put("luke", "1_19");
                    put("dunes", "1_130");
                }},
                new HashMap<>() {{
                    put("spyDS", "1_163"); // 5D6-RA-7 (a spy)
                    put("vader", "1_168");
                    put("alter", "1_234");
                    put("core", "1_283"); // Death Star: Central Core
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void StardustStatsAreCorrect() {
        /**
         * Title: Stardust
         * Side: Light
         * Type: Effect
         * Subtype: NORMAL
         * Uniqueness: UNIQUE
         * Destiny: 6
         * Icons: Effect, Virtual Set 9
         * Set: Virtual Set 9
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("stardust").getBlueprint();

        assertEquals("Stardust", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.SET_9, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.VIRTUAL_SET_9);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_SITE);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("vault"));
        scn.MoveLocationToTable(scn.GetLSCard("dunes"));
        return scn;
    }

    private VirtualTableScenario StartWithStardustOnSpyAt(PhysicalCardImpl site, VirtualTableScenario scn) {
        scn.MoveCardsToLocation(site, scn.GetLSCard("leia"));
        scn.AttachCardsTo(scn.GetLSCard("leia"), scn.GetLSCard("stardust"));
        return scn;
    }

    @Test
    public void StardustDeploysOnDataVault() {
        var scn = Start();
        scn.MoveCardsToLSHand(scn.GetLSCard("stardust"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("stardust"));
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetLSCard("dunes")));
        scn.LSChooseCard(scn.GetLSCard("vault"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("vault"), scn.GetLSCard("stardust")));
    }

    @Test
    public void StardustMayRelocateToYourSpyPresentAtAnyTime() {
        //test1: during opponent's turn, to your spy only; test2: from spy to spy; test3: to an undercover spy
        var scn = Start();
        var stardust = scn.GetLSCard("stardust");
        scn.AttachCardsTo(scn.GetLSCard("vault"), stardust);
        scn.MoveCardsToLocation(scn.GetLSCard("vault"), scn.GetLSCard("leia"), scn.GetLSCard("luke"), scn.GetDSCard("spyDS"));
        scn.MoveCardsToLocation(scn.GetLSCard("dunes"), scn.GetLSCard("momaw"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPass();
        scn.LSUseCardAction(stardust, "Relocate to your spy");
        assertTrue(scn.LSHasCardChoicesNotAvailable(scn.GetLSCard("luke"), scn.GetLSCard("momaw"), scn.GetDSCard("spyDS")));
        scn.LSChooseCard(scn.GetLSCard("leia"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("leia"), stardust)); //test1
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(stardust, "Relocate"));
        scn.MoveCardsToLocation(scn.GetLSCard("vault"), scn.GetLSCard("momaw"));
        scn.MakeCardGoUndercover(scn.GetLSCard("momaw"));
        StepTo(scn, VirtualTableScenario.LS, Phase.DEPLOY);
        scn.LSUseCardAction(stardust, "Relocate to your spy");
        scn.LSChooseCard(scn.GetLSCard("momaw"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("momaw"), stardust)); //test2 test3
    }

    private boolean MakesOpponentLoseForce(PhysicalCardImpl site, VirtualTableScenario scn) {
        scn.SkipToLSTurn(Phase.CONTROL);
        var stardust = scn.GetLSCard("stardust");
        if (!scn.LSCardActionAvailable(stardust, "Make opponent lose")) {
            int before = scn.GetDSLostPileCount();
            StepTo(scn, VirtualTableScenario.LS, Phase.DEPLOY);
            assertEquals(before, scn.GetDSLostPileCount());
            return false;
        }
        int lost = scn.GetDSLostPileCount();
        scn.LSUseCardAction(stardust, "Make opponent lose 1 Force");
        scn.PassAllResponses();
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(lost + 1, scn.GetDSLostPileCount());
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(stardust, "Make opponent lose"));
        StepTo(scn, VirtualTableScenario.LS, Phase.DEPLOY);
        assertEquals(lost + 1, scn.GetDSLostPileCount());
        return true;
    }

    @Test
    public void StardustOnYourSpyAtBattlegroundYouOccupyMakesOpponentLoseForce() {
        //test1: on your spy at a battleground; test2: at a non-battleground; test3: not on a spy; test4: undercover spy alone does not occupy
        var scn = Start();
        assertTrue(MakesOpponentLoseForce(scn.GetLSCard("dunes"), StartWithStardustOnSpyAt(scn.GetLSCard("dunes"), scn))); //test1
        scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("core"));
        assertFalse(MakesOpponentLoseForce(scn.GetDSCard("core"), StartWithStardustOnSpyAt(scn.GetDSCard("core"), scn))); //test2
        scn = Start();
        scn.AttachCardsTo(scn.GetLSCard("vault"), scn.GetLSCard("stardust"));
        scn.MoveCardsToLocation(scn.GetLSCard("vault"), scn.GetLSCard("leia"));
        assertFalse(MakesOpponentLoseForce(scn.GetLSCard("vault"), scn)); //test3
        scn = Start();
        StartWithStardustOnSpyAt(scn.GetLSCard("dunes"), scn);
        scn.MakeCardGoUndercover(scn.GetLSCard("leia"));
        assertFalse(MakesOpponentLoseForce(scn.GetLSCard("dunes"), scn)); //test4
    }

    @Test
    public void StardustUndercoverSpyWithYourCharacterMakesOpponentLoseForce() {
        var scn = Start();
        StartWithStardustOnSpyAt(scn.GetLSCard("dunes"), scn);
        scn.MakeCardGoUndercover(scn.GetLSCard("leia"));
        scn.MoveCardsToLocation(scn.GetLSCard("dunes"), scn.GetLSCard("luke"));
        assertTrue(MakesOpponentLoseForce(scn.GetLSCard("dunes"), scn));
    }

    @Test
    public void StardustRelocatesToDataVaultWhenItsCarrierIsLost() {
        var scn = Start();
        StartWithStardustOnSpyAt(scn.GetLSCard("dunes"), scn);
        scn.MoveCardsToLocation(scn.GetLSCard("dunes"), scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetLSCard("dunes"));
        for (int i = 0; i < 60 && !scn.AwaitingLSBattleDamagePayment(); i++) Step(scn);
        scn.LSChooseCard(scn.GetLSCard("leia"));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("leia"));
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("vault"), scn.GetLSCard("stardust")));
    }

    @Test
    public void StardustIsImmuneToAlter() {
        var scn = Start();
        scn.AttachCardsTo(scn.GetLSCard("vault"), scn.GetLSCard("stardust"));
        scn.MoveCardsToLocation(scn.GetLSCard("dunes"), scn.GetDSCard("vader"));
        scn.MoveCardsToDSHand(scn.GetDSCard("alter"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("alter")));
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
        else scn.PlayerPass(decider);
    }
}
