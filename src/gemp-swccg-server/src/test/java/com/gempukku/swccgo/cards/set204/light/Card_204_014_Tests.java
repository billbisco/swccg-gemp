package com.gempukku.swccgo.cards.set204.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.LoseCardFromTableEffect;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.function.BooleanSupplier;

import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_204_014_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "204_14");
                    put("village", "204_31"); // Jakku: Tuanul Village
                    put("jakku", "204_26"); // Jakku
                    put("bike", "8_83"); // Speeder Bike
                    put("xwing", "1_146"); // X-wing
                    put("trooper", "1_28"); // Rebel Trooper
                    put("rey", "204_9"); // Rey (a scavenger)
                }},
                new HashMap<>() {{
                    put("dsbike", "8_169"); // Speeder Bike
                    put("storm", "1_194"); // Stormtrooper
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void GraveyardOfGiantsStatsAreCorrect() {
        /**
         * Title: Graveyard Of Giants
         * Side: Light
         * Type: Effect
         * Subtype: NORMAL
         * Uniqueness: UNIQUE
         * Destiny: 6
         * Icons: Effect, Episode VII, Virtual Set 4
         * Set: Virtual Set 4
         * Lore: High-speed collisions are a constant danger during chaotic starfighter dogfights. Scanners can be jammed. Pilots rely on vision, increasing the chances of such accidents.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Graveyard Of Giants", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals("High-speed collisions are a constant danger during chaotic starfighter dogfights. Scanners can be jammed. Pilots rely on vision, increasing the chances of such accidents.", card.getLore());
        assertEquals(ExpansionSet.SET_4, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.EPISODE_VII);
            add(Icon.VIRTUAL_SET_4);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Table() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("jakku"));
        scn.MoveLocationToTable(scn.GetLSCard("village"));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("card"));
        return scn;
    }

    private void Lose(VirtualTableScenario scn, PhysicalCardImpl card) {
        var action = new TopLevelGameTextAction(card, card.getCardId());
        scn.ExecuteAdHocEffect(scn.GetDecidingPlayer(), card, new LoseCardFromTableEffect(action, card));
        for (int i = 0; i < 20 && !scn.DecisionAvailable(scn.GetDecidingPlayer(), "ontrol action or Pass"); i++) Step(scn);
    }

    @Test
    public void GraveyardOfGiantsStacksStarshipsAndVehiclesJustLostFromJakkuLocationsFaceDown() {
        //test1: of both players, from site and system; test2: not a character; test3: not from another planet
        var scn = Table();
        scn.MoveCardsToLocation(scn.GetLSCard("village"), scn.GetLSCard("bike"), scn.GetDSCard("dsbike"), scn.GetLSCard("trooper"));
        scn.MoveCardsToLocation(scn.GetLSCard("jakku"), scn.GetLSCard("xwing"));
        scn.SkipToPhase(Phase.CONTROL);
        for (var card : List.of(scn.GetLSCard("bike"), scn.GetDSCard("dsbike"), scn.GetLSCard("xwing"))) {
            Lose(scn, card);
            assertTrue(scn.IsStackedOn(scn.GetLSCard("card"), card)); //test1
            assertEquals(Zone.STACKED_FACE_DOWN, card.getZone());
        }
        Lose(scn, scn.GetLSCard("trooper"));
        assertTrue(scn.GetLSLostPile().contains(scn.GetLSCard("trooper"))); //test2
    }

    @Test
    public void GraveyardOfGiantsStacksNothingLostFromAnotherPlanet() {
        var scn = Table();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("dsbike"));
        scn.SkipToPhase(Phase.CONTROL);
        Lose(scn, scn.GetDSCard("dsbike"));
        assertTrue(scn.GetDSLostPile().contains(scn.GetDSCard("dsbike")));
    }

    private VirtualTableScenario Drain(String player, String drainer, boolean stacked, boolean onJakku) {
        var scn = Table();
        boolean light = player.equals(VirtualTableScenario.LS);
        var site = onJakku ? scn.GetLSCard("village") : light ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, light ? scn.GetLSCard(drainer) : scn.GetDSCard(drainer));
        if (stacked) scn.StackCardsFaceDownOn(scn.GetLSCard("card"), scn.GetDSCard("dsbike"), scn.GetLSCard("xwing"));
        if (light) {
            scn.MoveCardsToTopOfLSLostPile(scn.GetLSFiller(1), scn.GetLSFiller(2));
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.LSForceDrainAt(site);
        } else {
            scn.MoveCardsToTopOfDSLostPile(scn.GetDSFiller(1), scn.GetDSFiller(2));
            scn.SkipToPhase(Phase.CONTROL);
            scn.DSForceDrainAt(site);
        }
        return scn;
    }

    private boolean MayRetrieve(String player, String drainer, boolean stacked, boolean onJakku) {
        var scn = Drain(player, drainer, stacked, onJakku);
        Step(scn);
        return OfferedUntil(scn, player, scn.GetLSCard("card"), "Retrieve", () -> scn.DecisionAvailable(scn.GetDecidingPlayer(), "Choose Control action"));
    }

    @Test
    public void GraveyardOfGiantsIsOfferedToPlayerWhoForceDrainedOnJakkuOnlyWithCardsHere() {
        //test1: either player; test2: not without cards here; test3: not elsewhere
        assertTrue(MayRetrieve(VirtualTableScenario.LS, "trooper", true, true)); //test1
        assertTrue(MayRetrieve(VirtualTableScenario.DS, "storm", true, true));
        assertFalse(MayRetrieve(VirtualTableScenario.LS, "trooper", false, true)); //test2
        assertFalse(MayRetrieve(VirtualTableScenario.LS, "trooper", true, false)); //test3
    }

    @Test
    public void GraveyardOfGiantsRetrievesOneForceThenPlacesOneStackedCardInOwnersLostPile() {
        //test1: 1 Force; test2: the chosen card, in its owner's Lost Pile; test3: the other one stays
        var scn = Drain(VirtualTableScenario.LS, "trooper", true, true);
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("card"), "Retrieve");
        int lost = scn.GetLSLostPileCount();
        scn.LSUseCardAction(scn.GetLSCard("card"), "Retrieve");
        for (int i = 0; i < 20 && !mayChoose(scn, VirtualTableScenario.LS, scn.GetDSCard("dsbike")); i++) {
            assertFalse(scn.LSDecisionAvailable("randomly"));
            Step(scn);
        }
        assertEquals(lost - 1, scn.GetLSLostPileCount()); //test1
        assertTrue(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("xwing")));
        scn.LSChooseCard(scn.GetDSCard("dsbike"));
        Settle(scn);
        assertTrue(scn.GetDSLostPile().contains(scn.GetDSCard("dsbike"))); //test2
        assertTrue(scn.IsStackedOn(scn.GetLSCard("card"), scn.GetLSCard("xwing"))); //test3
    }

    @Test
    public void GraveyardOfGiantsMayRetrieveRandomlyIfForceDrainedWithScavenger() {
        for (boolean randomly : new boolean[]{true, false}) {
            var scn = Drain(VirtualTableScenario.LS, "rey", true, true);
            PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("card"), "Retrieve");
            int lost = scn.GetLSLostPileCount();
            scn.LSUseCardAction(scn.GetLSCard("card"), "Retrieve");
            for (int i = 0; i < 20 && !scn.LSDecisionAvailable("randomly"); i++) Step(scn);
            if (randomly) scn.LSChooseYes();
            else scn.LSChooseNo();
            for (int i = 0; i < 20 && !mayChoose(scn, VirtualTableScenario.LS, scn.GetDSCard("dsbike")); i++) Step(scn);
            assertEquals(lost - 1, scn.GetLSLostPileCount());
        }
    }

    @Test
    public void GraveyardOfGiantsIsImmuneToAlter() {
        var scn = Table();
        assertTrue(ImmuneTo(scn, scn.GetLSCard("card"), Title.Alter));
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private boolean ImmuneTo(VirtualTableScenario scn, PhysicalCardImpl card, String title) {
        return scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), card, title);
    }

    private void Settle(VirtualTableScenario scn) {
        for (int i = 0; i < 60 && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("ction or Pass")
                && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("segment action"); i++) Step(scn);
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
