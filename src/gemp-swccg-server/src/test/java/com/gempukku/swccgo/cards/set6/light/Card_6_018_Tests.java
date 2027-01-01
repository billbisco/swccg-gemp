package com.gempukku.swccgo.cards.set6.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static org.junit.Assert.assertEquals;

/** H'nemthe */
public class Card_6_018_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "6_18"); // H'nemthe
                    put("red3", "1_145"); // Red 3
                    put("tatooine", "1_127"); // Tatooine
                }},
                new HashMap<>() {{
                    put("yularen", "1_166"); // Yularen
                    put("bossk", "4_92"); // Bossk
                    put("camp", "1_292"); // Jawa Camp
                    put("cantina", "1_290"); // Cantina
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void HnemtheStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("H'nemthe", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.JABBAS_PALACE);
            add(Icon.PILOT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
        }});
        assertEquals(Species.HNEMTHE, card.getSpecies());
    }

    @Test
    public void HnemtheAddsTwoToPowerOfAnythingShePilots() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("red3"));
        scn.BoardAsPilot(scn.GetLSCard("red3"), scn.GetLSCard("card"));
        assertEquals(3 + 2, scn.GetPower(scn.GetLSCard("red3")));
    }

    private int GetForceUsedToDeploy(String character, int sitesAway) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("camp"));
        scn.MoveLocationToTable(scn.GetDSCard("cantina"));
        var sites = new ArrayList<>(List.of(scn.GetDSStartingLocation(), scn.GetDSCard("camp"), scn.GetDSCard("cantina")));
        sites.sort((a, b) -> Integer.compare(a.getLocationZoneIndex(), b.getLocationZoneIndex()));
        scn.MoveCardsToLocation(sites.get(0), scn.GetLSCard("card"));
        scn.MoveCardsToDSHand(scn.GetDSCard(character));
        scn.DSActivateForceCheat(8);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(scn.GetDSCard(character), sites.get(sitesAway));
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void HnemtheAddsTwoToDeployCostOfOpponentsMaleImperialsToSameAndAdjacentSites() {
        int printed = GetForceUsedToDeploy("yularen", 2);
        assertEquals(printed + 2, GetForceUsedToDeploy("yularen", 0));
        assertEquals(printed + 2, GetForceUsedToDeploy("yularen", 1));
        assertEquals(4, GetForceUsedToDeploy("bossk", 0));
    }
}
