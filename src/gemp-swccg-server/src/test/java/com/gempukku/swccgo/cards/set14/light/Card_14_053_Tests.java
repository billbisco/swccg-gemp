package com.gempukku.swccgo.cards.set14.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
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

/** Bravo 1 */
public class Card_14_053_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "14_53"); // Bravo 1
                    put("ric", "12_24"); // Ric Olie
                    put("biggs", "1_3"); // Biggs Darklighter
                    put("naboobay", "12_82"); // Naboo: Theed Palace Docking Bay
                    put("bay", "1_129"); // Tatooine: Docking Bay 94
                }},
                new HashMap<>() {{
                    put("tie", "1_304"); // TIE Fighter
                    put("dantooine", "1_282"); // Dantooine
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void Bravo1StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Bravo 1", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(4, card.getManeuver(), scn.epsilon);
        assertEquals(3, card.getHyperspeed(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.REPUBLIC);
            add(Icon.NAV_COMPUTER);
            add(Icon.EPISODE_I);
            add(Icon.THEED_PALACE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BRAVO_SQUADRON);
        }});
    }

    private int GetDeployForce(String site) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard(site));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(scn.GetLSCard("card"), scn.GetLSCard(site));
        assertAtLocation(scn.GetLSCard(site), scn.GetLSCard("card"));
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void Bravo1DeploysForOneLessToNaboo() {
        assertEquals(0, GetDeployForce("naboobay"));
        assertEquals(1, GetDeployForce("bay"));
    }

    private VirtualTableScenario GetBattle(String pilot) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), scn.GetLSCard("card"), scn.GetDSCard("tie"));
        scn.BoardAsPilot(scn.GetLSCard("card"), scn.GetLSCard(pilot));
        assertEquals(1, scn.GetLSCard("card").getBlueprint().getPilotCapacity());
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSCard("dantooine"));
        return scn;
    }

    @Test
    public void Bravo1IsImmuneToAttritionLessThanFourAndDrawsBattleDestinyWithRicPiloting() {
        var scn = GetBattle("ric");
        assertEquals(4, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSCard("card")), scn.epsilon);
        assertEquals(1, scn.GetLSBattleDestinyCount());
    }

    @Test
    public void Bravo1HasNoImmunityOrExtraBattleDestinyWithAnotherPilot() {
        var scn = GetBattle("biggs");
        assertEquals(0, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSCard("card")), scn.epsilon);
        assertEquals(0, scn.GetLSBattleDestinyCount());
    }
}
