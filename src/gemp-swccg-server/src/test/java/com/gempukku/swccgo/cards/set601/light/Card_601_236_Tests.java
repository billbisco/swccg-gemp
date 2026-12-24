package com.gempukku.swccgo.cards.set601.light;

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

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_601_236_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("speak", "601_236");
                    put("chewie", "2_3");
                    put("lando", "5_5");
                    put("leia", "1_17");
                    put("luke", "1_19");
                    put("han", "1_11");
                    put("trooper", "1_28");
                    put("farm", "205_6"); // Tatooine: Lars' Moisture Farm
                    put("dunes", "1_130"); // Tatooine: Dune Sea
                    put("antechamber", "112_2"); // Jabba's Palace: Antechamber
                    put("card1", "1_72");
                    put("card2", "1_146");
                }},
                new HashMap<>() {{
                    put("none", "6_157"); // None Shall Pass
                    put("vader", "1_168");
                    put("alterDS", "1_234");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void IMustBeAllowedToSpeakStatsAreCorrect() {
        /**
         * Title: I Must Be Allowed To Speak
         * Side: Light
         * Type: Effect
         * Subtype: NORMAL
         * Uniqueness: UNIQUE
         * Destiny: 4
         * Icons: Effect, Jabbas Palace, Legacy Block 3
         * Set: Legacy
         * Lore: 'Jedi mod spienko eek.'
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("speak").getBlueprint();

        assertEquals("I Must Be Allowed To Speak", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals("'Jedi mod spienko eek.'", card.getLore());
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.JABBAS_PALACE);
            add(Icon.LEGACY_BLOCK_3);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("speak"));
        return scn;
    }

    /** Light Side deploys the character; returns whether the Effect offers a card from Used Pile. */
    private boolean Deploy(VirtualTableScenario scn, String character, boolean toTatooine) {
        scn.MoveCardsToLSHand(scn.GetLSCard(character));
        scn.SkipToLSTurn();
        scn.LSActivateForceCheat(8);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfLSUsedPile(scn.GetLSCard("card1"), scn.GetLSCard("card2"));
        scn.LSDeployCard(scn.GetLSCard(character));
        scn.LSChooseCard(toTatooine ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation());
        return OfferedUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("speak"), "Used Pile", scn::AwaitingDSDeployPhaseActions);
    }

    @Test
    public void IMustBeAllowedToSpeakOffersCardWhenNamedCharacterDeploysToTatooineSite() {
        for (String character : List.of("chewie", "lando", "leia", "luke")) assertTrue(Deploy(Start(), character, true));
        assertFalse(Deploy(Start(), "han", true));
        assertFalse(Deploy(Start(), "luke", false));
    }

    @Test
    public void IMustBeAllowedToSpeakTakesAnyCardFromUsedPileOncePerCharacter() {
        //test1: any one card; test2: not again for the same character; test3: but for another
        var scn = Start();
        assertTrue(Deploy(scn, "luke", true));
        scn.LSUseCardAction(scn.GetLSCard("speak"), "Used Pile");
        scn.PassAllResponses();
        assertTrue(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("card2")));
        scn.LSChooseCard(scn.GetLSCard("card1"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("card1")); //test1
        assertFalse(Deploy(scn, "luke", true)); //test2
        assertTrue(Deploy(scn, "leia", true)); //test3
    }

    private boolean NoneShallPassOffered(boolean hanFrozen, boolean effectOnTable) {
        var scn = GetScenario();
        scn.StartGame();
        if (effectOnTable) scn.MoveCardsToLSSideOfTable(scn.GetLSCard("speak"));
        scn.MoveLocationToTable(scn.GetLSCard("antechamber"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("han"));
        if (hanFrozen) scn.FreezeCard(scn.GetLSCard("han"));
        scn.MoveCardsToDSHand(scn.GetDSCard("none"));
        scn.MoveCardsToLSHand(scn.GetLSCard("trooper"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("trooper"));
        scn.LSChooseCard(scn.GetLSCard("antechamber"));
        return OfferedUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("none"), "", scn::AwaitingDSDeployPhaseActions);
    }

    @Test
    public void IMustBeAllowedToSpeakMakesRebelsImmuneToNoneShallPassWhileHanIsFrozen() {
        assertFalse(NoneShallPassOffered(true, true));
        assertTrue(NoneShallPassOffered(false, true));
        assertTrue(NoneShallPassOffered(true, false));
    }

    @Test
    public void IMustBeAllowedToSpeakDeploysFarmOncePerGame() {
        var scn = Start();
        var speak = scn.GetLSCard("speak");
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("farm"), scn.GetLSCard("dunes"));
        scn.LSUseCardAction(speak, "Deploy a farm");
        for (int i = 0; i < 8 && scn.GetLSCard("farm").getZone() != Zone.LOCATIONS; i++) {
            assertFalse(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("dunes")));
            if (mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("farm"))) scn.LSChooseCard(scn.GetLSCard("farm"));
            else if (mayChoose(scn, VirtualTableScenario.LS, scn.GetDSStartingLocation())) scn.LSChooseCard(scn.GetDSStartingLocation());
            else Step(scn);
        }
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, scn.GetLSCard("farm"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardActionAvailable(speak, "Deploy a farm"));
    }

    @Test
    public void IMustBeAllowedToSpeakIsImmuneToAlter() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("vader"));
        scn.MoveCardsToDSHand(scn.GetDSCard("alterDS"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("alterDS")));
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
        else scn.PlayerPass(decider);
    }

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }
}
