package com.gempukku.swccgo.cards.set11.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;

/** Eopie */
public class Card_11_048_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "11_48"); // Eopie
                    put("amidala", "14_25"); // Queen Amidala
                    put("luke", "1_19"); // Luke Skywalker
                    put("mosEisley", "1_133"); // Tatooine: Mos Eisley
                }},
                new HashMap<>() {{
                    put("trooper", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void EopieStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Eopie", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(ExpansionSet.TATOOINE, card.getExpansionSet());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(2, card.getManeuver(), scn.epsilon);
        assertEquals(2, card.getLandspeed(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.CREATURE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.VEHICLE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VEHICLE);
            add(Icon.TATOOINE);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.EOPIE);
        }});
    }

    @Test
    public void EopieHasAbilityOfOneQuarterAndRoomForTwoRidersAndMovesForFree() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var mosEisley = scn.GetLSCard("mosEisley");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(mosEisley);
        scn.MoveCardsToLocation(dsSite, card);
        assertEquals(0.25f, scn.game().getModifiersQuerying().getAbility(scn.gameState(), card), scn.epsilon);
        assertEquals(2, scn.GetPassengerCapacity(card));
        scn.SkipToLSTurn(Phase.MOVE);
        int force = scn.GetLSForcePileCount();
        scn.LSMoveCard(card, mosEisley);
        scn.PassAllResponses();
        assertAtLocation(mosEisley, card);
        assertEquals(force, scn.GetLSForcePileCount());
    }

    @Test
    public void EopieAddsBattleDestinyWhileRiddenByAmidala() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var amidala = scn.GetLSCard("amidala");
        var trooper = scn.GetDSCard("trooper");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, card, trooper);
        scn.BoardAsPassenger(card, amidala);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(dsSite);
        assertEquals(1 + 1, scn.GetLSBattleDestinyCount());
    }

    @Test
    public void EopieAddsNoBattleDestinyWhileRiddenByLuke() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetDSCard("trooper");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, card, trooper);
        scn.BoardAsPassenger(card, luke);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(dsSite);
        assertEquals(1, scn.GetLSBattleDestinyCount());
    }
}
