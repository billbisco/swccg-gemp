package com.gempukku.swccgo.cards.set225.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_225_015_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("corvette", "1_140"); // Corellian Corvette (hyperspeed 3)
                    put("xwing", "1_146");
                    put("trooper", "1_28");
                    put("tibrin", "6_87"); // Tibrin (parsec 2)
                    put("chandrila", "8_67"); // Chandrila (parsec 4)
                }},
                new HashMap<>() {{
                    put("crait", "225_15");
                    put("plateau", "225_17"); // Crait: Salt Plateau
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                    put("storm", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void CraitStatsAreCorrect() {
        /**
         * Title: Crait
         * Side: Dark
         * Type: Location
         * Subtype: SYSTEM
         * Uniqueness: UNIQUE
         * Destiny: 0
         * Icons: Light Force, Dark Force, Episode Vii, Planet, Virtual Set 25
         * Set: Virtual Set 25
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("crait").getBlueprint();

        assertEquals("Crait", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.SYSTEM, card.getCardSubtype());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.SET_25, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.LIGHT_FORCE);
            add(Icon.DARK_FORCE);
            add(Icon.EPISODE_VII);
            add(Icon.PLANET);
            add(Icon.VIRTUAL_SET_25);
        }});
        assertEquals(1, scn.GetIconCount(scn.GetDSCard("crait"), Icon.LIGHT_FORCE));
        assertEquals(1, scn.GetIconCount(scn.GetDSCard("crait"), Icon.DARK_FORCE));
        assertEquals("Your capital starships here are armor +1 and are hyperspeed +1 when moving from here.", card.getLocationLightSideGameText());
        assertEquals("You shuttle from here for free. While you occupy, gains one [Dark Side] icon.", card.getLocationDarkSideGameText());
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void CraitGainsOneDarkSideIconWhileYouOccupy() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("crait"));
        assertEquals(1, scn.GetIconCount(scn.GetDSCard("crait"), Icon.DARK_FORCE));
        scn.MoveCardsToLocation(scn.GetDSCard("crait"), scn.GetLSCard("xwing"));
        assertEquals(1, scn.GetIconCount(scn.GetDSCard("crait"), Icon.DARK_FORCE));
        scn.MoveCardsToLocation(scn.GetDSCard("crait"), scn.GetDSCard("destroyer"));
        assertEquals(2, scn.GetIconCount(scn.GetDSCard("crait"), Icon.DARK_FORCE));
        assertEquals(1, scn.GetIconCount(scn.GetDSCard("crait"), Icon.LIGHT_FORCE));
    }

    private int ShuttleCost(boolean dark) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("crait"));
        scn.MoveLocationToTable(scn.GetDSCard("plateau"));
        var ship = dark ? scn.GetDSCard("destroyer") : scn.GetLSCard("corvette");
        var character = dark ? scn.GetDSCard("storm") : scn.GetLSCard("trooper");
        scn.MoveCardsToLocation(scn.GetDSCard("crait"), ship);
        scn.BoardAsPassenger(ship, character);
        StepTo(scn, dark ? VirtualTableScenario.DS : VirtualTableScenario.LS, Phase.MOVE);
        int force = dark ? scn.GetDSForcePileCount() : scn.GetLSForcePileCount();
        if (dark) scn.DSUseCardAction(character, "Shuttle");
        else scn.LSUseCardAction(character, "Shuttle");
        for (int i = 0; i < 10 && !scn.CardsAtLocation(scn.GetDSCard("plateau"), character); i++) {
            if (dark && DSMayChoose(scn, "plateau")) scn.DSChooseCard(scn.GetDSCard("plateau"));
            else if (!dark && mayChoose(scn, VirtualTableScenario.LS, scn.GetDSCard("plateau"))) scn.LSChooseCard(scn.GetDSCard("plateau"));
            else Step(scn);
        }
        assertAtLocation(scn.GetDSCard("plateau"), character);
        return force - (dark ? scn.GetDSForcePileCount() : scn.GetLSForcePileCount());
    }

    @Test
    public void CraitDarkSideShuttlesFromHereForFree() {
        assertEquals(0, ShuttleCost(true));
        assertEquals(1, ShuttleCost(false));
    }

    @Test
    public void CraitLightSideCapitalStarshipsHereAreArmorPlusOne() {
        //test1: here; test2: elsewhere; test3: a starfighter; test4: the opponent's
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("crait"));
        scn.MoveLocationToTable(scn.GetLSCard("tibrin"));
        scn.MoveCardsToLocation(scn.GetDSCard("crait"), scn.GetLSCard("corvette"), scn.GetLSCard("xwing"), scn.GetDSCard("destroyer"));
        assertEquals(4 + 1, scn.GetArmor(scn.GetLSCard("corvette"))); //test1
        assertEquals(4, scn.GetManeuver(scn.GetLSCard("xwing"))); //test3
        assertEquals(6, scn.GetArmor(scn.GetDSCard("destroyer"))); //test4
        scn.MoveCardsToLocation(scn.GetLSCard("tibrin"), scn.GetLSCard("corvette"));
        assertEquals(4, scn.GetArmor(scn.GetLSCard("corvette"))); //test2
    }

    private boolean MayMove(boolean dark, boolean capital, boolean fromCrait) {
        var scn = Start();
        var other = capital ? scn.GetLSCard("chandrila") : scn.GetLSCard("tibrin");
        scn.MoveLocationToTable(scn.GetDSCard("crait"));
        scn.MoveLocationToTable(other);
        scn.MoveCardsToLocation(fromCrait ? scn.GetDSCard("crait") : other, scn.GetLSCard("corvette"), scn.GetLSCard("xwing"), scn.GetDSCard("destroyer"));
        StepTo(scn, dark ? VirtualTableScenario.DS : VirtualTableScenario.LS, Phase.MOVE);
        return dark ? scn.DSMoveAvailable(scn.GetDSCard("destroyer")) : scn.LSMoveAvailable(capital ? scn.GetLSCard("corvette") : scn.GetLSCard("xwing"));
    }

    @Test
    public void CraitLightSideCapitalStarshipsAreHyperspeedPlusOneOnlyWhenMovingFromHere() {
        //test1: 4 parsecs with hyperspeed 3; test2: not to here; test3: not a starfighter (6 parsecs with hyperspeed 5); test4: not the opponent's
        assertTrue(MayMove(false, true, true)); //test1
        assertFalse(MayMove(false, true, false)); //test2
        assertFalse(MayMove(false, false, true)); //test3
        assertFalse(MayMove(true, true, true)); //test4
    }

    private boolean DSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card));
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
        else if (prompt.startsWith("Choose card to put on Lost Pile")) scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (scn.GetAwaitingDecisionParams(decider).containsKey("results")) scn.PlayerDecided(decider, "0");
        else if (scn.GetAwaitingDecisionParams(decider).containsKey("cardId") && scn.GetAwaitingDecisionParams(decider).containsKey("min")
                && !scn.GetADParam(decider, "min")[0].equals("0")) {
            var selectable = scn.GetAwaitingDecisionParams(decider).get("selectable");
            int first = selectable == null ? 0 : List.of(selectable).indexOf("true");
            scn.PlayerDecided(decider, scn.GetADParam(decider, "cardId")[first]);
        } else scn.PlayerPass(decider);
    }
}
