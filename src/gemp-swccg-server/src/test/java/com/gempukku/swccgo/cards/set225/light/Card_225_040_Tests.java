package com.gempukku.swccgo.cards.set225.light;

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

public class Card_225_040_Tests {
    private static final StartingSetup DS_START = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("hunt", "7_297"); // Hunt Down And Destroy The Jedi
                put("theatre", "4_161"); // Executor: Holotheatre
                put("visage", "4_135"); // Visage Of The Emperor
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {

        }
    };

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("corridor", "225_40");
                    put("rebel", "201_5"); // Princess Leia (V) ([Cloud City] Rebel)
                    put("han", "1_11"); // Han Solo (Rebel without [Cloud City])
                    put("trooper", "1_28");
                    put("path", "5_62"); // Path Of Least Resistance
                    put("quarters", "5_80"); // Cloud City: Guest Quarters
                }},
                new HashMap<>() {{
                    put("storm", "1_194");
                    put("vader", "1_168");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, DS_START,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void BeldonsCorridorStatsAreCorrect() {
        /**
         * Title: Cloud City: Beldon's Corridor
         * Side: Light
         * Type: Location
         * Subtype: Site
         * Uniqueness: Unique
         * Destiny: 0
         * Icons: Dark Force 1, Light Force 2, Cloud City, Interior Site, Mobile, Scomp Link, Virtual Set 25
         * Set: Virtual Set 25
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("corridor").getBlueprint();
        assertEquals("Cloud City: Beldon's Corridor", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.SET_25, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(1, scn.GetDSIconsOnLocation(scn.GetLSCard("corridor")));
        assertEquals(2, scn.GetLSIconsOnLocation(scn.GetLSCard("corridor")));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.LIGHT_FORCE);
            add(Icon.CLOUD_CITY);
            add(Icon.INTERIOR_SITE);
            add(Icon.MOBILE);
            add(Icon.SCOMP_LINK);
            add(Icon.VIRTUAL_SET_25);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.CLOUD_CITY_LOCATION);
        }});
    }

    @Test
    public void BeldonsCorridorAddsOneToDefenseValueOfDarkSidesTroopersHere() {
        //test1: a Dark Side trooper here; test2: not another character; test3: not a Light Side trooper; test4: only here
        var scn = Start();
        var corridor = scn.GetLSCard("corridor");
        scn.MoveLocationToTable(corridor);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("storm"), scn.GetDSCard("vader"), scn.GetLSCard("trooper"));
        int storm = scn.GetDefense(scn.GetDSCard("storm")); //test4
        int vader = scn.GetDefense(scn.GetDSCard("vader"));
        int trooper = scn.GetDefense(scn.GetLSCard("trooper"));
        assertEquals(1, storm);
        scn.MoveCardsToLocation(corridor, scn.GetDSCard("storm"), scn.GetDSCard("vader"), scn.GetLSCard("trooper"));
        assertEquals(storm + 1, scn.GetDefense(scn.GetDSCard("storm"))); //test1
        assertEquals(vader, scn.GetDefense(scn.GetDSCard("vader"))); //test2
        assertEquals(trooper, scn.GetDefense(scn.GetLSCard("trooper"))); //test3
    }

    private boolean PathOfLeastResistanceMovesTrooper(boolean darkOccupies) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("corridor"));
        scn.MoveLocationToTable(scn.GetLSCard("quarters"));
        scn.MoveCardsToLocation(scn.GetLSCard("quarters"), scn.GetLSCard("trooper"));
        scn.MoveCardsToLocation(darkOccupies ? scn.GetLSCard("corridor") : scn.GetLSStartingLocation(), scn.GetDSCard("storm"));
        scn.MoveCardsToLSHand(scn.GetLSCard("path"));
        StepTo(scn, VirtualTableScenario.LS, Phase.CONTROL);
        scn.LSPlayCard(scn.GetLSCard("path"));
        ChooseWhenAsked(scn, VirtualTableScenario.LS, scn.GetLSCard("trooper"));
        ChooseWhenAsked(scn, VirtualTableScenario.LS, scn.GetLSCard("corridor"));
        for (int i = 0; i < 20 && scn.GetLSCard("path").getZone() != Zone.TOP_OF_LOST_PILE; i++) {
            Step(scn);
        }
        return scn.CardsAtLocation(scn.GetLSCard("corridor"), scn.GetLSCard("trooper"));
    }

    @Test
    public void BeldonsCorridorCancelsPathOfLeastResistanceWhileDarkSideOccupies() {
        assertFalse(PathOfLeastResistanceMovesTrooper(true));
        assertTrue(PathOfLeastResistanceMovesTrooper(false));
    }

    private VirtualTableScenario HuntDownFlipped(String visitor) {
        var scn = Start();
        var corridor = scn.GetLSCard("corridor");
        scn.MoveLocationToTable(corridor);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("vader"));
        StepTo(scn, VirtualTableScenario.LS, Phase.CONTROL);
        assertTrue(scn.GetDSCard("hunt").isFlipped());
        scn.MoveCardsToLocation(corridor, scn.GetLSCard(visitor));
        StepTo(scn, VirtualTableScenario.LS, Phase.DEPLOY);
        return scn;
    }

    @Test
    public void BeldonsCorridorFlipsTheirFireHasGoneOutOfTheUniverseWithCloudCityRebelHere() {
        //test1: flips to the front; test2: stays on the front in Dark Side's turn
        var scn = HuntDownFlipped("rebel");
        assertFalse(scn.GetDSCard("hunt").isFlipped()); //test1
        StepTo(scn, VirtualTableScenario.DS, Phase.DEPLOY);
        assertFalse(scn.GetDSCard("hunt").isFlipped()); //test2
    }

    @Test
    public void BeldonsCorridorNeedsCloudCityIconOnRebel() {
        assertTrue(HuntDownFlipped("han").GetDSCard("hunt").isFlipped());
    }

    private void StepTo(VirtualTableScenario scn, String player, Phase phase) {
        for (int i = 0; i < 300 && !(scn.GetCurrentPlayer().equals(player) && scn.GetCurrentPhase() == phase
                && player.equals(scn.GetDecidingPlayer()) && scn.DecisionAvailable(player, " action or Pass")); i++) Step(scn);
        assertEquals(player, scn.GetCurrentPlayer());
        assertEquals(phase, scn.GetCurrentPhase());
    }

    private void ChooseWhenAsked(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        for (int i = 0; i < 20 && !scn.HasCardChoiceAvailable(player, card); i++) Step(scn);
        scn.ChooseCards(player, card);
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
}
