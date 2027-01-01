package com.gempukku.swccgo.cards.set214.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_214_012_Tests {
    private static final StartingSetup DS_OUTSIDE_DECK = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("map", "208_57"); // I Want That Map
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {

        }
    };

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rey", "204_9"); // Rey
                    put("lando", "216_35"); // Lando, Hero of the Rebellion (a Resistance Agent)
                    put("han", "1_11");
                    put("alter", "1_71"); // Alter
                    put("ben", "15_9"); // Old Ben Kenobi
                }},
                new HashMap<>() {{
                    put("beginning", "214_12");
                    put("troop", "204_40"); // First Order Stormtrooper (non-unique [Episode VII] trooper)
                    put("phasma", "204_38"); // Captain Phasma (a unique trooper)
                    put("trooper", "1_194"); // Stormtrooper (not [Episode VII])
                    put("village", "204_53"); // Jakku: Tuanul Village
                    put("jakku", "204_51"); // Jakku
                    put("dantooine", "1_282"); // Dantooine
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, DS_OUTSIDE_DECK, VirtualTableScenario.Open);
    }

    @Test
    public void TheFirstOrderWasJustTheBeginningStatsAreCorrect() {
        /**
         * Title: The First Order Was Just The Beginning
         * Side: Dark
         * Type: Effect
         * Subtype: NORMAL
         * Uniqueness: UNIQUE
         * Destiny: 4
         * Icons: Effect, Episode Vii, Virtual Set 14
         * Set: Virtual Set 14
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("beginning").getBlueprint();

        assertEquals("The First Order Was Just The Beginning", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.SET_14, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.EPISODE_VII);
            add(Icon.VIRTUAL_SET_14);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario Table(boolean effect) {
        var scn = Start();
        scn.GetDSCard("map").setObjectiveDeploymentComplete(true);
        scn.MoveCardsToSideOfTable(scn.GetDSCard("map"));
        if (effect) scn.MoveCardsToDSSideOfTable(scn.GetDSCard("beginning"));
        return scn;
    }

    @Test
    public void TheFirstOrderWasJustTheBeginningDeploysOnlyIfIWantThatMapOnTable() {
        for (boolean map : new boolean[]{true, false}) {
            var scn = map ? Table(false) : Start();
            scn.MoveCardsToDSHand(scn.GetDSCard("beginning"));
            scn.SkipToPhase(Phase.DEPLOY);
            assertEquals(map, scn.DSDeployAvailable(scn.GetDSCard("beginning")));
            if (map) {
                scn.DSDeployCard(scn.GetDSCard("beginning"));
                scn.PassAllResponses();
                assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("beginning"));
            }
        }
    }

    @Test
    public void TheFirstOrderWasJustTheBeginningGivesEpisodeVIIIconWhereReyOrResistanceAgentIs() {
        var scn = Table(true);
        assertEquals(0, scn.GetIconCount(scn.GetDSStartingLocation(), Icon.EPISODE_VII));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("han"));
        assertEquals(0, scn.GetIconCount(scn.GetDSStartingLocation(), Icon.EPISODE_VII));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("rey"));
        assertEquals(1, scn.GetIconCount(scn.GetDSStartingLocation(), Icon.EPISODE_VII));
        assertEquals(0, scn.GetIconCount(scn.GetLSStartingLocation(), Icon.EPISODE_VII));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("lando"));
        assertEquals(1, scn.GetIconCount(scn.GetLSStartingLocation(), Icon.EPISODE_VII));
    }

    @Test
    public void TheFirstOrderWasJustTheBeginningDeploysJakkuBattlegroundOncePerTurn() {
        var scn = Table(true);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("jakku"), scn.GetDSCard("village"), scn.GetDSCard("dantooine"));
        scn.DSUseCardAction(scn.GetDSCard("beginning"), "Deploy location");
        assertTrue(DSMayChoose(scn, "jakku"));
        assertTrue(DSMayChoose(scn, "village"));
        assertTrue(DSOnlySees(scn, "dantooine"));
        scn.DSChooseCard(scn.GetDSCard("jakku"));
        scn.PassAllResponses();
        assertTrue(scn.GetDSCard("jakku").getZone().isInPlay());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("beginning"), "Deploy location"));
    }

    @Test
    public void TheFirstOrderWasJustTheBeginningAddsOneToForfeitOfNonUniqueEpisodeVIITroopers() {
        for (boolean effect : new boolean[]{true, false}) {
            var scn = Table(effect);
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("troop"), scn.GetDSCard("phasma"), scn.GetDSCard("trooper"));
            assertEquals(scn.GetDSCard("troop").getBlueprint().getForfeit() + (effect ? 1 : 0), scn.GetForfeit(scn.GetDSCard("troop")), scn.epsilon);
            assertEquals(scn.GetDSCard("phasma").getBlueprint().getForfeit(), scn.GetForfeit(scn.GetDSCard("phasma")), scn.epsilon);
            assertEquals(scn.GetDSCard("trooper").getBlueprint().getForfeit(), scn.GetForfeit(scn.GetDSCard("trooper")), scn.epsilon);
        }
    }

    @Test
    public void TheFirstOrderWasJustTheBeginningIsImmuneToAlter() {
        var scn = Table(true);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("ben"));
        scn.MoveCardsToLSHand(scn.GetLSCard("alter"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPass();
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("alter")));
    }

    private boolean DSOnlySees(VirtualTableScenario scn, String card) {
        return !mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card))
                && scn.GetADParamAsList(VirtualTableScenario.DS, "blueprintId").contains(scn.GetDSCard(card).getBlueprintId(true));
    }

    private boolean DSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card));
    }
}
