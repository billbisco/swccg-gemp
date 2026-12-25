package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_1_286_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("corridor", "1_286");
                    put("warRoom", "1_287");
                    put("imperial", "1_194");
                    put("alien", "6_126");
                    put("bay", "1_285");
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
    public void Level4MilitaryCorridorStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("corridor").getBlueprint();

        assertEquals("Death Star: Level 4 Military Corridor", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(Rarity.U1, card.getRarity());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(1, scn.GetDSIconsOnLocation(scn.GetDSCard("corridor")));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERIOR_SITE);
            add(Icon.MOBILE);
            add(Icon.SCOMP_LINK);
            add(Icon.DARK_FORCE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void Level4MilitaryCorridorMovesImperialsFreeToAnyDeathStarSite() {
        var scn = GetScenario();
        var corridor = scn.GetDSCard("corridor");
        var warRoom = scn.GetDSCard("warRoom");
        var imperial = scn.GetDSCard("imperial");
        var alien = scn.GetDSCard("alien");
        var bay = scn.GetDSCard("bay");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(corridor);
        scn.MoveLocationToTable(warRoom);
        scn.MoveLocationToTable(bay);
        scn.MoveCardsToLocation(corridor, imperial, alien);
        scn.SkipToPhase(Phase.MOVE);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(corridor, "Move from here");
        scn.DSChooseCard(corridor);
        assertTrue(scn.DSHasCardChoicesAvailable(warRoom, bay));
        assertTrue(scn.DSHasCardChoiceNotAvailable(dsSite));
        scn.DSChooseCard(warRoom);
        assertTrue(scn.DSHasCardChoiceNotAvailable(alien));
        scn.DSChooseCard(imperial);
        scn.PassAllResponses();
        assertAtLocation(warRoom, imperial);
        assertEquals(force, scn.GetDSForcePileCount());
    }

    @Test
    public void Level4MilitaryCorridorLightSideForceDrainIsPlusOne() {
        var scn = GetScenario();
        var trooper = scn.GetLSCard("trooper");
        var corridor = scn.GetDSCard("corridor");

        scn.StartGame();
        scn.MoveLocationToTable(corridor);
        scn.MoveCardsToLocation(corridor, trooper);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(corridor);
        scn.PassForceDrainStartResponses();
        assertEquals(2, scn.GetForceDrainTotal());
    }
}
