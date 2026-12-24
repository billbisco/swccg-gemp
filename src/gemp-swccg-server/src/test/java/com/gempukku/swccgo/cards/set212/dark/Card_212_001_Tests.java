package com.gempukku.swccgo.cards.set212.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_212_001_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("obiwan", "1_21");
                    put("luke", "1_19");
                    put("chamber", "12_76"); // Coruscant: Jedi Council Chamber
                    put("alterLS", "1_71");
                    put("tibrin", "6_87");
                }},
                new HashMap<>() {{
                    put("evil", "212_1");
                    put("vader", "1_168");
                    put("trevagg", "1_176");
                    put("maul", "11_54");
                    put("dooku", "200_76"); // Count Dooku ([Episode I] Dark Jedi Master)
                    put("hallway", "13_57"); // Blockade Flagship: Hallway (mobile)
                    put("still", "14_112"); // Naboo: Theed Palace Hallway (not mobile)
                    put("saberI", "11_99"); // Maul's Lightsaber
                    put("saber", "1_324");
                    put("core", "1_283");
                    put("flagship", "14_114"); // Blockade Flagship
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void EvilIsEverywhereStatsAreCorrect() {
        /**
         * Title: Evil Is Everywhere
         * Side: Dark
         * Type: Effect
         * Subtype: NORMAL
         * Uniqueness: UNIQUE
         * Destiny: 4
         * Icons: Effect, Episode I, Virtual Set 12
         * Set: Virtual Set 12
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("evil").getBlueprint();

        assertEquals("Evil Is Everywhere", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.SET_12, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.EPISODE_I);
            add(Icon.VIRTUAL_SET_12);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start(boolean effectOnTable) {
        var scn = GetScenario();
        scn.StartGame();
        if (effectOnTable) scn.MoveCardsToDSSideOfTable(scn.GetDSCard("evil"));
        return scn;
    }

    @Test
    public void EvilIsEverywhereMakesNonEpisodeIDarkJediLost() {
        var scn = Start(false);
        var site = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetDSCard("trevagg"), scn.GetDSCard("maul"), scn.GetLSCard("luke"));
        scn.MoveCardsToDSHand(scn.GetDSCard("evil"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertAtLocation(site, scn.GetDSCard("vader"));
        scn.DSDeployCard(scn.GetDSCard("evil"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("evil"));
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("vader"));
        assertAtLocation(site, scn.GetDSCard("trevagg"), scn.GetDSCard("maul"), scn.GetLSCard("luke"));
    }

    @Test
    public void EvilIsEverywhereMakesDookuImmuneUnlessWithObiWan() {
        var scn = Start(true);
        var site = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("dooku"), scn.GetDSCard("maul"), scn.GetLSCard("luke"));
        assertTrue(FullyImmune(scn, scn.GetDSCard("dooku")));
        assertFalse(FullyImmune(scn, scn.GetDSCard("maul")));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("obiwan"));
        assertTrue(FullyImmune(scn, scn.GetDSCard("dooku")));
        scn.MoveCardsToLocation(site, scn.GetLSCard("obiwan"));
        assertFalse(FullyImmune(scn, scn.GetDSCard("dooku")));
    }

    @Test
    public void EvilIsEverywhereCancelsOnlyYourTextOnJediCouncilChamber() {
        var scn = Start(false);
        var chamber = scn.GetLSCard("chamber");
        scn.MoveLocationToTable(chamber);
        var query = scn.game().getModifiersQuerying();
        assertFalse(query.isLocationGameTextCanceledForPlayer(scn.gameState(), chamber, VirtualTableScenario.DS));
        scn.MoveCardsToDSHand(scn.GetDSCard("evil"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("evil"));
        scn.PassAllResponses();
        assertTrue(query.isLocationGameTextCanceledForPlayer(scn.gameState(), chamber, VirtualTableScenario.DS));
        assertFalse(query.isLocationGameTextCanceledForPlayer(scn.gameState(), chamber, VirtualTableScenario.LS));
    }

    @Test
    public void EvilIsEverywhereDeploysMobileHallwayOrEpisodeILightsaberOncePerTurn() {
        //test1: hallway and [Episode I] lightsaber only; test2: once per turn; test3: again next turn; test4: only in your deploy phase
        var scn = Start(true);
        var evil = scn.GetDSCard("evil");
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("maul"));
        scn.MoveLocationToTable(scn.GetLSCard("tibrin"));
        scn.MoveCardsToLocation(scn.GetLSCard("tibrin"), scn.GetDSCard("flagship"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(evil)); //test4
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("hallway"), scn.GetDSCard("saberI"), scn.GetDSCard("saber"), scn.GetDSCard("core"), scn.GetDSCard("still"));
        scn.DSUseCardAction(evil, "Deploy card");
        assertTrue(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("hallway"))); //test1
        assertTrue(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("saberI")));
        assertFalse(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("saber")));
        assertFalse(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("core")));
        assertFalse(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("still")));
        scn.DSChooseCard(scn.GetDSCard("saberI"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("maul"), scn.GetDSCard("saberI")));
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(evil)); //test2
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertTrue(scn.DSCardActionAvailable(evil, "Deploy card")); //test3
    }

    @Test
    public void EvilIsEverywhereIsImmuneToAlter() {
        var scn = Start(true);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("obiwan"));
        scn.MoveCardsToLSHand(scn.GetLSCard("alterLS"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("alterLS")));
    }

    private boolean FullyImmune(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card) == Float.MAX_VALUE;
    }
}
