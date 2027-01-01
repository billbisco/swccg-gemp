package com.gempukku.swccgo.cards.set221.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.decisions.AwaitingDecisionType;
import java.util.function.BooleanSupplier;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_221_062_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("geonosis", "221_62");
                    put("clone", "215_1"); // Odd Ball's Torrent Starfighter ([Clone Army])
                    put("xwing", "1_146");
                    put("field1", "4_81"); // Asteroid Field
                    put("field2", "4_81");
                    put("oddball", "208_3"); // CC-2237 (pilot)
                }},
                new HashMap<>() {{
                    put("hand", "211_23"); // Invisible Hand ([Separatist])
                    put("tie", "1_304");
                    put("fett", "5_91"); // Boba Fett
                    put("destroyer", "1_302");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void GeonosisStatsAreCorrect() {
        /**
         * Title: Geonosis
         * Side: Light
         * Type: Location
         * Subtype: System
         * Uniqueness: UNIQUE
         * Parsec: 7
         * Dark Side icons: 1
         * Light Side icons: 2
         * Icons: Planet, Clone Army, Episode I, Virtual Set 21
         * Set: Virtual Set 21
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("geonosis").getBlueprint();

        assertEquals("Geonosis", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.SYSTEM, card.getCardSubtype());
        assertEquals(7, card.getParsec());
        assertEquals(ExpansionSet.SET_21, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.LIGHT_FORCE);
            add(Icon.LIGHT_FORCE);
            add(Icon.PLANET);
            add(Icon.CLONE_ARMY);
            add(Icon.EPISODE_I);
            add(Icon.VIRTUAL_SET_21);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("geonosis"));
        for (String name : List.of("field1", "field2")) {
            var field = scn.GetLSCard(name);
            var placements = scn.gameState().getLocationPlacement(scn.game(), field, Title.Geonosis, null);
            scn.MoveLocationToTable(field, placements.getLast());
        }
        return scn;
    }

    @Test
    public void GeonosisHasOneDarkSideAndTwoLightSideForceIcons() {
        var scn = Start();
        assertEquals(1, scn.GetDSIconsOnLocation(scn.GetLSCard("geonosis")));
        assertEquals(2, scn.GetLSIconsOnLocation(scn.GetLSCard("geonosis")));
    }

    @Test
    public void GeonosisAddsPowerToYourCloneArmyStarshipsHere() {
        //test1: here; test2: not a [Clone Army] starship; test3: elsewhere
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetLSCard("field1"), scn.GetLSCard("clone"));
        scn.BoardAsPilot(scn.GetLSCard("clone"), scn.GetLSCard("oddball"));
        int power = scn.GetPower(scn.GetLSCard("clone")); //test3
        scn.MoveCardsToLocation(scn.GetLSCard("geonosis"), scn.GetLSCard("clone"), scn.GetLSCard("xwing"));
        assertEquals(power + 1, scn.GetPower(scn.GetLSCard("clone"))); //test1
        assertEquals(3, scn.GetPower(scn.GetLSCard("xwing"))); //test2
    }

    private float Drain(VirtualTableScenario scn, String player) {
        return scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetLSCard("geonosis"), player);
    }

    @Test
    public void GeonosisReducesDarkSideForceDrainUnlessFettOrSeparatistStarshipHereOrAtRelatedAsteroidSector() {
        //test1: neither; test2: [Separatist] starship here, at a sector, or elsewhere; test3: Fett; test4: Light Side drains are not reduced
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetLSCard("geonosis"), scn.GetDSCard("tie"));
        assertEquals(1, Drain(scn, VirtualTableScenario.DS), scn.epsilon); //test1
        scn.MoveCardsToLocation(scn.GetLSCard("field2"), scn.GetDSCard("hand"));
        assertEquals(2, Drain(scn, VirtualTableScenario.DS), scn.epsilon); //test2
        scn.MoveCardsToLocation(scn.GetLSCard("geonosis"), scn.GetDSCard("hand"));
        assertEquals(2, Drain(scn, VirtualTableScenario.DS), scn.epsilon);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("fett"));
        scn.MoveCardsToDSHand(scn.GetDSCard("hand"));
        assertEquals(1, Drain(scn, VirtualTableScenario.DS), scn.epsilon);
        for (String place : List.of("geonosis", "field1")) {
            scn = Start();
            scn.MoveCardsToLocation(scn.GetLSCard("geonosis"), scn.GetDSCard("tie"));
            scn.MoveCardsToLocation(scn.GetLSCard(place), scn.GetDSCard("destroyer"));
            assertEquals(1, Drain(scn, VirtualTableScenario.DS), scn.epsilon);
            scn.BoardAsPassenger(scn.GetDSCard("destroyer"), scn.GetDSCard("fett"));
            assertEquals(2, Drain(scn, VirtualTableScenario.DS), scn.epsilon); //test3
        }
        scn = Start();
        scn.MoveCardsToLocation(scn.GetLSCard("geonosis"), scn.GetLSCard("xwing"));
        assertEquals(1, Drain(scn, VirtualTableScenario.LS), scn.epsilon); //test4
    }

    private boolean ReactOffered(String from, String to) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetLSCard(to), scn.GetDSCard("tie"), scn.GetLSCard("clone"));
        scn.BoardAsPilot(scn.GetLSCard("clone"), scn.GetLSCard("oddball"));
        scn.MoveCardsToLocation(scn.GetLSCard(from), scn.GetLSCard("xwing"));
        scn.LSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetLSCard(to));
        return OfferedUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("geonosis"), "react",
                () -> scn.AwaitingDSWeaponsSegmentActions() || scn.AwaitingLSWeaponsSegmentActions());
    }

    @Test
    public void GeonosisLetsYourStarshipsAtNearestAsteroidSectorReactHere() {
        var scn = Start();
        String near = Filters.nearestRelatedAsteroidSector(scn.GetLSCard("geonosis")).accepts(scn.game(), scn.GetLSCard("field1")) ? "field1" : "field2";
        String far = near.equals("field1") ? "field2" : "field1";
        assertTrue(ReactOffered(near, "geonosis"));
        assertFalse(ReactOffered(far, "geonosis"));
    }

    @Test
    public void GeonosisReactMovesStarshipHere() {
        var scn = Start();
        String near = Filters.nearestRelatedAsteroidSector(scn.GetLSCard("geonosis")).accepts(scn.game(), scn.GetLSCard("field1")) ? "field1" : "field2";
        var geonosis = scn.GetLSCard("geonosis");
        scn.MoveCardsToLocation(geonosis, scn.GetDSCard("tie"));
        scn.MoveCardsToLocation(scn.GetLSCard(near), scn.GetLSCard("xwing"));
        scn.LSActivateForceCheat(4);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(geonosis);
        PassUntil(scn, VirtualTableScenario.LS, geonosis, "react");
        scn.LSUseCardAction(geonosis, "react");
        for (int i = 0; i < 10 && !scn.CardsAtLocation(geonosis, scn.GetLSCard("xwing")); i++) {
            if (mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("xwing"))) scn.LSChooseCard(scn.GetLSCard("xwing"));
            else if (mayChoose(scn, VirtualTableScenario.LS, geonosis)) scn.LSChooseCard(geonosis);
            else Step(scn);
        }
        assertAtLocation(geonosis, scn.GetLSCard("xwing"));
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
