package com.gempukku.swccgo.cards.set219.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** The Emperor, Relentless */
public class Card_219_019_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("rebel", "1_28"); // Rebel Trooper
                    put("fire", "7_60"); // Draw Their Fire
                    put("market", "12_85"); // Tatooine: Marketplace
                    put("mosEisley", "1_133"); // Tatooine: Mos Eisley
                }},
                new HashMap<>() {{
                    put("card", "219_19"); // The Emperor, Relentless
                    put("trooper", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                AGENTS_OF_BLACK_SUN,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void TheEmperorRelentlessStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("The Emperor, Relentless", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(ExpansionSet.SET_19, card.getExpansionSet());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals(5, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(7, card.getAbility(), scn.epsilon);
        assertEquals(9, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DARK_JEDI_MASTER);
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_JEDI_MASTER);
            add(Icon.IMPERIAL);
            add(Icon.VIRTUAL_SET_19);
            add(Icon.REFLECTIONS_II);
            add(Icon.DEATH_STAR_II);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
        }});
        assertTrue(card.hasPersona(Persona.SIDIOUS));
    }

    @Test
    public void TheEmperorRelentlessDeploysOnlyToSiteNotOccupiedByOpponentAndIsImmuneToAttrition() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var luke = scn.GetLSCard("luke");
        var market = scn.GetLSCard("market");

        var city = scn.GetDSCard("city");
        scn.StartGame();
        scn.MoveLocationToTable(market);
        scn.MoveCardsToLocation(market, luke);
        scn.MoveCardsToDSHand(card);
        scn.EnsureDSForcePile(6);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(card);
        assertTrue(scn.DSHasCardChoiceNotAvailable(market));
        scn.DSChooseCard(city);
        scn.PassAllResponses();
        assertAtLocation(city, card);
        assertTrue(scn.IsImmuneToAttrition(card));
    }

    @Test
    public void TheEmperorRelentlessDoesNotMoveToSiteOpponentOccupies() {
        var scn = GetScenario();


        assertFalse(EmperorMayMoveToMosEisley(scn, true));
    }

    @Test
    public void TheEmperorRelentlessMovesToSiteOpponentDoesNotOccupy() {
        var scn = GetScenario();


        assertTrue(EmperorMayMoveToMosEisley(scn, false));
    }

    @Test
    public void TheEmperorRelentlessStopsPlayersFromRetrievingForceForInitiatingBattle() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var luke = scn.GetLSCard("luke");
        var rebel = scn.GetLSCard("rebel");
        var fire = scn.GetLSCard("fire");
        var market = scn.GetLSCard("market");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        scn.MoveLocationToTable(market);
        scn.MoveCardsToLSSideOfTable(fire);
        scn.MoveCardsToLocation(scn.GetDSCard("city"), card);
        scn.MoveCardsToLocation(market, luke, trooper);
        scn.MoveCardsToTopOfLSLostPile(rebel);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(market);
        scn.PassAllResponses();
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, rebel);
    }

    @Test
    public void TheEmperorRelentlessAddsOneToTotalBattleDestinyWhereBlackSunAgentIs() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var luke = scn.GetLSCard("luke");
        var market = scn.GetLSCard("market");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        scn.MoveLocationToTable(market);
        scn.MoveCardsToLocation(scn.GetDSCard("city"), card);
        scn.MoveCardsToLocation(market, scn.GetDSCard("xizor"), trooper, luke);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(market);
        scn.PrepareDSDestiny(3);
        scn.SkipToDamageSegment(true);
        assertEquals(3 + 1, scn.GetDSTotalDestiny());
    }

    private boolean EmperorMayMoveToMosEisley(VirtualTableScenario scn, boolean opponentOccupies) {
        var card = scn.GetDSCard("card");
        var market = scn.GetLSCard("market");
        var mosEisley = scn.GetLSCard("mosEisley");
        scn.StartGame();
        scn.MoveLocationToTable(mosEisley);
        scn.MoveLocationToTable(market);
        scn.MoveCardsToLocation(market, card);
        if (opponentOccupies)
            scn.MoveCardsToLocation(mosEisley, scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.MOVE);
        return scn.DSMoveAvailable(card);
    }

    /** The Objective, and the cards that it deploys at the start of the game. */
    private static final StartingSetup AGENTS_OF_BLACK_SUN = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("objective", "10_29"); // Agents Of Black Sun
                put("city", "7_277"); // Coruscant: Imperial City
                put("xizor", "10_45"); // Prince Xizor
                put("coruscant", "7_275"); // Coruscant
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
        }
    };
}
