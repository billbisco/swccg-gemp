package com.gempukku.swccgo.cards.set208.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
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

public class Card_208_048_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("yavin", "1_135");
                }},
                new HashMap<>() {{
                    put("warRoom", "208_48");
                    put("krennic", "207_20");
                    put("deathStar", "2_143");
                    put("superlaser", "2_161");
                    put("ignition", "2_130");
                    put("corridor", "1_284");
                    put("bay", "1_285");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                new StartingSetup() {
                    @Override
                    public HashMap<String, String> Cards() {
                        return new HashMap<>() {{
                            put("objective", "10_26");
                        }};
                    }

                    @Override
                    public void Setup(VirtualTableScenario scn) {
                    }
                },
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void DeathStarWarRoomStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("warRoom").getBlueprint();

        assertEquals("Death Star: War Room", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_8, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(2, scn.GetDSIconsOnLocation(scn.GetDSCard("warRoom")));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_8);
            add(Icon.INTERIOR_SITE);
            add(Icon.MOBILE);
            add(Icon.SCOMP_LINK);
            add(Icon.DARK_FORCE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.WAR_ROOM);
        }});
    }

    @Test
    public void DeathStarWarRoomKrennicDeploysFreeHere() {
        var scn = GetScenario();
        var warRoom = scn.GetDSCard("warRoom");
        var krennic = scn.GetDSCard("krennic");

        scn.StartGame();
        scn.MoveLocationToTable(warRoom);
        scn.MoveCardsToDSHand(krennic);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(krennic, warRoom);
        assertAtLocation(warRoom, krennic);
        assertEquals(force, scn.GetDSForcePileCount());
    }

    @Test
    public void DeathStarWarRoomKeepsOpponentFromLimitingForceGenerationAtDeathStarLocations() {
        var scn = GetScenario();
        var warRoom = scn.GetDSCard("warRoom");
        var corridor = scn.GetDSCard("corridor");
        var objective = scn.GetLSCard("objective");

        scn.StartGame();
        scn.MoveLocationToTable(warRoom);
        scn.MoveLocationToTable(corridor);
        scn.MoveCardsToLSSideOfTable(objective);
        assertEquals(2, scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), warRoom, scn.DS), scn.epsilon);
        scn.gameState().flipCard(scn.game(), objective, true);
        assertEquals(2, scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), warRoom, scn.DS), scn.epsilon);
    }

    private int LossWhenYavin4IsBlownAway(boolean warRoomOnTable) {
        var scn = GetScenario();
        var deathStar = scn.GetDSCard("deathStar");
        var yavin = scn.GetLSCard("yavin");
        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveLocationToTable(deathStar);
        scn.MoveLocationToTable(scn.GetDSCard("corridor"));
        scn.MoveLocationToTable(scn.GetDSCard("bay"));
        if (warRoomOnTable)
            scn.MoveLocationToTable(scn.GetDSCard("warRoom"));
        scn.AttachCardsTo(deathStar, scn.GetDSCard("superlaser"));
        deathStar.setSystemOrbited("Yavin 4");
        scn.MoveCardsToDSHand(scn.GetDSCard("ignition"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.PrepareDSDestiny(7);
        scn.DSPlayCard(scn.GetDSCard("ignition"));
        scn.PassAllResponses();
        int lost = scn.GetLSLostPileCount();
        while (!yavin.isBlownAway()) {
            scn.LSPayRemainingForceLossFromReserveDeck();
            scn.PassAllResponses();
        }
        assertTrue(yavin.isBlownAway());
        return scn.GetLSLostPileCount() - lost;
    }

    @Test
    public void DeathStarWarRoomMakesLightSideLoseThreeForceWhenASystemIsBlownAwayBySuperlaser() {
        assertEquals(LossWhenYavin4IsBlownAway(false) + 3, LossWhenYavin4IsBlownAway(true));
    }
}
