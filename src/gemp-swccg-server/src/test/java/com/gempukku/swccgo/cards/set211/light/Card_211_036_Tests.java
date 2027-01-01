package com.gempukku.swccgo.cards.set211.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_211_036_Tests {
    private static final StartingSetup LS_START = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("objective", "211_36");
                put("saddle", "210_1"); // Ahch-To: Saddle
                put("niima", "204_27"); // Jakku: Niima Outpost Shipyard
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
            scn.LSChooseCard(scn.GetLSCard("niima"));
        }
    };

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("hut", "211_44"); // Ahch-To: Luke's Hut
                    put("tuanul", "204_31"); // Jakku: Tuanul Village
                    put("dunes", "1_130"); // Tatooine: Dune Sea
                    put("espa", "11_43"); // Tatooine: Mos Espa ([Episode I])
                    put("luke", "1_19");
                    put("jediLuke", "210_20"); // Luke Skywalker, The Last Jedi
                    put("obiwan", "1_21");
                    put("finn", "204_6");
                    put("poe", "204_8");
                    put("rey", "204_9");
                    put("villager1", "204_13"); // Tuanul Villager
                    put("cliffs", "211_47"); // Ahch-To: Cliffs
                    put("encampment", "204_29"); // Jakku: Rey's Encampment (no Dark Side Force icon)
                    put("trooper1", "1_28");
                    put("han", "1_11");
                    put("card1", "1_72");
                    put("card2", "1_143");
                    put("blaster", "1_152");
                }},
                new HashMap<>() {{
                    put("snoke", "209_39"); // Supreme Leader Snoke (immune to attrition < 8)
                    put("vader", "1_168");
                    put("maul", "14_77"); // Darth Maul With Lightsaber
                    put("st1", "1_194");
                    put("st2", "1_194");
                    put("rifle", "1_312"); // Blaster Rifle
                }},
                30, 30, LS_START, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private boolean LSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card));
    }

    private VirtualTableScenario BattleAtNiima(String... lightCards) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetLSCard("saddle"), scn.GetLSCard("jediLuke"));
        for (String card : lightCards) scn.MoveCardsToLocation(scn.GetLSCard("niima"), scn.GetLSCard(card));
        scn.MoveCardsToLocation(scn.GetLSCard("niima"), scn.GetDSCard("vader"), scn.GetDSCard("st1"));
        return scn;
    }

    private VirtualTableScenario BattleAtNiimaAndFlip(String... lightCards) {
        var scn = BattleAtNiima(lightCards);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(scn.GetLSCard("niima"));
        scn.PassResponses("Force - Optional");
        scn.LSUseCardAction(scn.GetLSCard("objective"), "Flip");
        return scn;
    }

    @Test
    public void TheGalaxyMayNeedALegendStatsAreCorrect() {
        /**
         * Title: The Galaxy May Need A Legend / We Need Luke Skywalker
         * Side: Light
         * Type: Objective
         * Destiny: 0 / 7
         * Icons: Episode VII, Virtual Set 11
         * Set: Virtual Set 11
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("objective").getBlueprint();
        assertEquals("The Galaxy May Need A Legend", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.SET_11, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.OBJECTIVE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.OBJECTIVE);
            add(Icon.EPISODE_VII);
            add(Icon.VIRTUAL_SET_11);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void TheGalaxyMayNeedALegendDeploysSaddleAndEpisodeVIIBattleground() {
        var scn = Start();
        assertInZone(Zone.LOCATIONS, scn.GetLSCard("saddle"), scn.GetLSCard("niima"));
    }

    @Test
    public void TheGalaxyMayNeedALegendLukeDeploysOnlyToAhchTo() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("dunes"));
        scn.MoveCardsToLSHand(scn.GetLSCard("jediLuke"), scn.GetLSCard("han"));
        scn.SkipToLSTurn();
        scn.LSActivateForceCheat(8);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("han"));
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetLSCard("dunes"), scn.GetLSCard("niima")));
        scn.LSChooseCard(scn.GetLSCard("dunes"));
        scn.PassAllResponses();
        scn.DSPass();
        scn.LSDeployCard(scn.GetLSCard("jediLuke"));
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetLSCard("saddle")));
        assertTrue(scn.LSHasCardChoicesNotAvailable(scn.GetLSCard("dunes"), scn.GetLSCard("niima")));
    }

    @Test
    public void TheGalaxyMayNeedALegendYouMayNotForceDrainOnAhchTo() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("cliffs"));
        scn.MoveCardsToLocation(scn.GetLSCard("cliffs"), scn.GetLSCard("trooper1"));
        scn.MoveCardsToLocation(scn.GetLSCard("niima"), scn.GetLSCard("han"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSForceDrainAvailable(scn.GetLSCard("cliffs")));
        assertTrue(scn.LSForceDrainAvailable(scn.GetLSCard("niima")));
    }

    @Test
    public void TheGalaxyMayNeedALegendLimitsWhatYouMayDeploy() {
        //test1: no [Episode I] location, no non-[Episode VII] character of ability > 4
        //test2: [Episode VII] character of ability 5, other characters and locations may deploy
        //test3: opponent's ability 6 character may deploy
        var scn = Start();
        scn.MoveCardsToDSHand(scn.GetDSCard("vader"));
        scn.DSActivateForceCheat(6);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.DSDeployAvailable(scn.GetDSCard("vader"))); //test3
        scn.MoveCardsToLSHand(scn.GetLSCard("espa"), scn.GetLSCard("obiwan"), scn.GetLSCard("jediLuke"), scn.GetLSCard("han"), scn.GetLSCard("dunes"));
        scn.SkipToLSTurn();
        scn.LSActivateForceCheat(8);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("espa"))); //test1
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("obiwan")));
        assertTrue(scn.LSDeployAvailable(scn.GetLSCard("jediLuke"))); //test2
        assertTrue(scn.LSDeployAvailable(scn.GetLSCard("han")));
        assertTrue(scn.LSDeployAvailable(scn.GetLSCard("dunes")));
    }

    @Test
    public void TheGalaxyMayNeedALegendTakesAnyCardFromForcePileOncePerGame() {
        var scn = Start();
        var objective = scn.GetLSCard("objective");
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSForcePile(scn.GetLSCard("card1"), scn.GetLSCard("card2"));
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(objective, "Take card into hand from Force Pile");
        scn.PassAllResponses();
        assertTrue(LSMayChoose(scn, "card1"));
        assertTrue(LSMayChoose(scn, "card2"));
        scn.LSChooseCard(scn.GetLSCard("card1"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("card1"));
        assertEquals(force - 1, scn.GetLSForcePileCount());
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(objective, "Take card into hand"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(objective, "Take card into hand"));
    }

    @Test
    public void TheGalaxyMayNeedALegendDeploysAhchToOrEpisodeVIIBattlegroundOncePerTurn() {
        var scn = Start();
        var objective = scn.GetLSCard("objective");
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("hut"), scn.GetLSCard("tuanul"), scn.GetLSCard("dunes"), scn.GetLSCard("encampment"));
        scn.LSUseCardAction(objective, "Deploy location");
        assertTrue(LSMayChoose(scn, "hut"));
        assertTrue(LSMayChoose(scn, "tuanul"));
        assertFalse(LSMayChoose(scn, "dunes"));
        assertFalse(LSMayChoose(scn, "encampment"));
        scn.LSChooseCard(scn.GetLSCard("hut"));
        scn.LSChoose("Left");
        scn.PassAllResponses();
        scn.DSPass();
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSCardActionAvailable(objective, "Deploy location"));
    }

    @Test
    public void TheGalaxyMayNeedALegendMayFlipWhenResistanceCharacterIsInBattle() {
        //test1: offered in a battle opponent initiated as well; declined: stays, Luke stays
        var scn = BattleAtNiima("finn");
        var objective = scn.GetLSCard("objective");
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetLSCard("niima"));
        PassUntil(scn, VirtualTableScenario.LS, objective, "Flip");
        scn.LSPass();
        scn.PassAllResponses();
        assertFalse(objective.isFlipped());
        assertAtLocation(scn.GetLSCard("saddle"), scn.GetLSCard("jediLuke"));
    }

    private boolean FlipOfferedWhen(String fighter, String lukeSite) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("dunes"));
        scn.MoveCardsToLocation(scn.GetLSCard(lukeSite), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(scn.GetLSCard("niima"), scn.GetLSCard(fighter), scn.GetDSCard("st1"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(scn.GetLSCard("niima"));
        boolean offered = false;
        for (int i = 0; i < 6 && !scn.AwaitingLSWeaponsSegmentActions(); i++) {
            offered |= Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("objective"), "Flip");
            Step(scn);
        }
        return offered;
    }

    @Test
    public void TheGalaxyMayNeedALegendFlipNeedsLukeOnAhchToAndResistanceCharacterInBattle() {
        assertTrue(FlipOfferedWhen("finn", "saddle"));
        assertFalse(FlipOfferedWhen("trooper1", "saddle"));
        assertFalse(FlipOfferedWhen("finn", "dunes"));
    }

    @Test
    public void WeNeedLukeSkywalkerPlacesLukeOutOfPlayAndStopsWeaponsForTheBattle() {
        //test1: Luke is placed out of play
        //test2: neither player may fire a weapon, not even a permanent one
        //test3: weapons may be fired in the next battle
        var scn = BattleAtNiima("finn", "rey");
        scn.AttachCardsTo(scn.GetLSCard("finn"), scn.GetLSCard("blaster"));
        scn.AttachCardsTo(scn.GetDSCard("st1"), scn.GetDSCard("rifle"));
        scn.MoveCardsToLocation(scn.GetLSCard("niima"), scn.GetDSCard("maul"));
        scn.SkipToLSTurn();
        scn.LSActivateForceCheat(5);
        scn.DSActivateForceCheat(5);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSInitiateBattle(scn.GetLSCard("niima"));
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("objective"), "Flip");
        scn.LSUseCardAction(scn.GetLSCard("objective"), "Flip");
        scn.PassAllResponses();
        assertTrue(scn.GetLSCard("objective").isFlipped());
        assertInZone(Zone.OUT_OF_PLAY, scn.GetLSCard("jediLuke")); //test1
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("blaster"), "Fire")); //test2
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("rifle"), "Fire"));
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("maul"), "Fire"));
        for (int i = 0; i < 60 && scn.IsActiveBattle(); i++) Step(scn);
        assertFalse(scn.IsActiveBattle());
        scn.PassAllResponses();scn.SkipToPhase(Phase.MOVE);scn.SkipToPhase(Phase.DRAW);scn.PassDrawActions();scn.SkipToPhase(Phase.CONTROL);
        scn.SkipToDSTurn();
        scn.DSActivateForceCheat(5);
        scn.MoveCardsToLocation(scn.GetLSCard("niima"), scn.GetLSCard("han"), scn.GetDSCard("st2"), scn.GetDSCard("maul"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetLSCard("niima"));
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("maul"), "Fire"); //test3
    }

    private float ImmunityOf(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }

    @Test
    public void WeNeedLukeSkywalkerLimitsOpponentsImmunityToAttrition() {
        //test1: opponent's immunity < 8 becomes < 6; test2: lower immunity stays; test3: yours is not limited
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetLSCard("saddle"), scn.GetLSCard("jediLuke"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("snoke"));
        assertEquals(8, ImmunityOf(scn, scn.GetDSCard("snoke")), scn.epsilon);
        scn.MoveCardsToLocation(scn.GetLSCard("niima"), scn.GetLSCard("finn"), scn.GetDSCard("vader"));
        float vader = ImmunityOf(scn, scn.GetDSCard("vader"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(scn.GetLSCard("niima"));
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("objective"), "Flip");
        scn.LSUseCardAction(scn.GetLSCard("objective"), "Flip");
        assertEquals(6, ImmunityOf(scn, scn.GetDSCard("snoke")), scn.epsilon); //test1
        assertEquals(vader, ImmunityOf(scn, scn.GetDSCard("vader")), scn.epsilon); //test2
        assertTrue(vader < 6);
    }

    private VirtualTableScenario FlippedOnDSTurn(String... atNiima) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("tuanul"));
        scn.MoveCardsToLocation(scn.GetLSCard("saddle"), scn.GetLSCard("jediLuke"));
        scn.MoveCardsToLocation(scn.GetLSCard("tuanul"), scn.GetLSCard("poe"), scn.GetDSCard("st1"));
        for (String card : atNiima) scn.MoveCardsToLocation(scn.GetLSCard("niima"), scn.GetLSCard(card));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetLSCard("tuanul"));
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("objective"), "Flip");
        scn.LSUseCardAction(scn.GetLSCard("objective"), "Flip");
        for (int i = 0; i < 60 && scn.IsActiveBattle(); i++) Step(scn);
        assertFalse(scn.IsActiveBattle());
        assertTrue(scn.GetLSCard("objective").isFlipped());
        return scn;
    }

    @Test
    public void WeNeedLukeSkywalkerPeeksAtForcePileAndReserveDeckOncePerTurn() {
        //test1: not during opponent's turn; test2: both cards go on one pile; test3: once per turn
        var scn = FlippedOnDSTurn();
        var objective = scn.GetLSCard("objective");
        scn.DSPass();
        assertFalse(Offered(scn, VirtualTableScenario.LS, objective, "Peek")); //test1
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSForcePile(scn.GetLSCard("card1"));
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("card2"));
        int force = scn.GetLSForcePileCount();
        int reserve = scn.GetLSReserveDeckCount();
        scn.LSUseCardAction(objective, "Peek");
        scn.LSDismissRevealedCards();
        scn.LSChoose("Force Pile");
        scn.LSExpectDecision("Choose card to place in Force Pile");
        scn.PlayerDecided(VirtualTableScenario.LS, scn.LSGetADParamAsList("cardId").getFirst());
        scn.PassAllResponses();
        assertInZone(Zone.FORCE_PILE, scn.GetLSCard("card1"), scn.GetLSCard("card2")); //test2
        assertEquals(force + 1, scn.GetLSForcePileCount());
        assertEquals(reserve - 1, scn.GetLSReserveDeckCount());
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(objective, "Peek")); //test3
    }

    @Test
    public void WeNeedLukeSkywalkerAddsToForceDrainsWithTwoUniqueResistanceCharacters() {
        //test1: two unique Resistance characters: +1
        //test2: one unique and one non-unique: no bonus
        var scn = FlippedOnDSTurn("finn", "rey");
        scn.SkipToLSTurn(Phase.CONTROL);
        assertEquals(2, LSDrain(scn, scn.GetLSCard("niima"))); //test1
        var other = FlippedOnDSTurn("finn", "han");
        other.SkipToLSTurn(Phase.CONTROL);
        assertEquals(1, LSDrain(other, other.GetLSCard("niima"))); //test2
    }

    private boolean RedrawOffered(String first, String second) {
        var scn = FlippedOnDSTurn(first, second);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.MoveCardsToLocation(scn.GetLSCard("niima"), scn.GetDSCard("vader"));
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetLSCard("niima"));
        boolean offered = false;
        for (int i = 0; i < 40 && !scn.IsReachedDamageSegment(); i++) {
            offered |= Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("objective"), "Cancel destiny");
            Step(scn);
        }
        return offered;
    }

    @Test
    public void WeNeedLukeSkywalkerCancelsOpponentsDestinyWhereYouHaveTwoUniqueResistanceCharacters() {
        assertTrue(RedrawOffered("finn", "rey"));
        assertFalse(RedrawOffered("finn", "han"));
        assertFalse(RedrawOffered("finn", "villager1"));
    }

    @Test
    public void WeNeedLukeSkywalkerCausesRedrawOncePerTurn() {
        var scn = FlippedOnDSTurn("finn", "rey");
        var objective = scn.GetLSCard("objective");
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.MoveCardsToLocation(scn.GetLSCard("niima"), scn.GetDSCard("vader"));
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetLSCard("niima"));
        scn.PassWeaponsSegmentActions();
        scn.PrepareDSDestiny(3);
        scn.PrepareDSDestiny(6);
        PassUntil(scn, VirtualTableScenario.LS, objective, "Cancel destiny");
        assertTrue(scn.LSDecisionAvailable("battle destiny"));
        scn.LSUseCardAction(objective, "Cancel destiny");
        for (int i = 0; i < 40 && !scn.IsReachedDamageSegment(); i++) {
            assertFalse(Offered(scn, VirtualTableScenario.LS, objective, "Cancel destiny"));
            Step(scn);
        }
        assertEquals(4, scn.GetDSTotalDestiny()); // the redrawn 3, and Vader adds 1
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
