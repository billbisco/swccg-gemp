package com.gempukku.swccgo.cards.set214.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/** Din Djarin */
public class Card_214_018_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "214_18"); // Din Djarin
                    put("grogu", "216_29"); // Grogu
                    put("luke", "1_19"); // Luke Skywalker
                    put("xwing", "1_143"); // Millennium Falcon
                    put("tatooine", "1_127"); // Tatooine
                    put("lost1", "1_146"); // X-wing
                    put("lost2", "2_3"); // Chewbacca
                }},
                new HashMap<>() {{
                    put("trooper", "1_194"); // Stormtrooper
                    put("trooper2", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void DinDjarinStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Din Djarin", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getArmor(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.PILOT);
            add(Icon.VIRTUAL_SET_14);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertEquals(Species.MANDALORIAN, card.getSpecies());
    }

    @Test
    public void DinDjarinAddsTwoToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("xwing"));
        scn.BoardAsPilot(scn.GetLSCard("xwing"), scn.GetLSCard("card"));
        assertEquals(3 + 2, scn.GetPower(scn.GetLSCard("xwing")));
    }

    private int GetBattleDestinyCount(String companion) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"), scn.GetLSCard(companion), scn.GetDSCard("trooper"));
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.LS, scn.GetDSStartingLocation());
        return scn.GetLSBattleDestinyCount();
    }

    @Test
    public void DinDjarinAddsOneBattleDestinyWhileWithAlien() {
        assertEquals(1, GetBattleDestinyCount("luke"));
        assertEquals(2, GetBattleDestinyCount("grogu"));
    }

    private VirtualTableScenario GetTargetLost() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"), scn.GetLSCard("luke"), scn.GetDSCard("trooper"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("lost1"), scn.GetLSCard("lost2"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(scn.GetLSCard("card"), "Target character");
        scn.LSChooseCard(scn.GetDSCard("trooper"));
        scn.PassAllResponses();
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card"), "Target character"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSInitiateBattle(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        scn.PrepareLSDestiny(0);
        scn.SkipToDamageSegment(true);
        scn.DSChooseCard(scn.GetDSCard("trooper"));
        while (!scn.LSDecisionAvailable("Used Pile"))
            scn.PlayerPass(scn.GetDecidingPlayer());
        return scn;
    }

    @Test
    public void DinDjarinIfTargetLostThisTurnRetrievesOneForceOrPlacesTargetInUsedPileToRetrieveTwo() {
        var scn = GetTargetLost();
        int lost = scn.GetLSLostPileCount();
        scn.LSChooseNo();
        scn.PassAllResponses();
        assertEquals(lost - 1, scn.GetLSLostPileCount());
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("trooper"));
        scn = GetTargetLost();
        scn.LSChooseYes();
        scn.PassAllResponses();
        assertEquals(lost - 2, scn.GetLSLostPileCount());
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetDSCard("trooper"));
    }
}
