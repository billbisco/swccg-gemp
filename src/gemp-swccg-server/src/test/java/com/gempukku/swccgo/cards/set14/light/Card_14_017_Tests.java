package com.gempukku.swccgo.cards.set14.light;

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

public class Card_14_017_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rya", "14_17");
                    put("bravo", "14_56");
                    put("otherBravo", "14_53");
                    put("tatooine", "1_127");
                    put("ywing", "1_147");
                }},
                new HashMap<>() {{
                    put("droid", "12_181");
                    put("tie", "1_304");
                    put("rendili", "7_287");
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
    public void LieutenantRyaKirschStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("rya").getBlueprint();

        assertEquals("Lieutenant Rya Kirsch", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.THEED_PALACE, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REPUBLIC);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.PILOT);
            add(Icon.EPISODE_I);
            add(Icon.THEED_PALACE);
            add(Icon.REPUBLIC);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BRAVO_SQUADRON);
            add(Keyword.GUARD);
        }});
    }

    /** Rya piloting a starship in a battle at Tatooine. */
    private VirtualTableScenario GetPilotingScenario(String starship) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveLocationToTable(scn.GetDSCard("rendili"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard(starship));
        scn.BoardAsPilot(scn.GetLSCard(starship), scn.GetLSCard("rya"));
        return scn;
    }

    @Test
    public void LieutenantRyaKirschAddsTwoToPowerAndDrawsBattleDestinyInBravoFour() {
        for (String starship : new String[]{"bravo", "otherBravo"}) {
            var scn = GetPilotingScenario(starship);
            scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetDSCard("tie"));
            scn.SkipToPhase(Phase.BATTLE);
            scn.DSInitiateBattle(scn.GetLSCard("tatooine"));
            scn.PassAllResponses();
            assertEquals(4, scn.game().getModifiersQuerying().getPower(scn.gameState(), scn.GetLSCard(starship)), scn.epsilon);
            assertEquals(starship.equals("bravo") ? 1 : 0, scn.GetLSBattleDestinyCount());
        }
    }

    private int ForceUsedToDeploy(String ryaIn, String card, boolean sameSystem) {
        var scn = GetPilotingScenario(ryaIn);
        var system = sameSystem ? scn.GetLSCard("tatooine") : scn.GetDSCard("rendili");
        scn.MoveCardsToDSHand(scn.GetDSCard(card));
        scn.EnsureDSForcePile(6);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(scn.GetDSCard(card), system);
        assertAtLocation(system, scn.GetDSCard(card));
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void LieutenantRyaKirschMakesDroidStarfightersDeployPlusTwoToSameSystem() {
        assertEquals(4, ForceUsedToDeploy("bravo", "droid", true));
        assertEquals(2, ForceUsedToDeploy("bravo", "droid", false));
        assertEquals(1, ForceUsedToDeploy("bravo", "tie", true));
        assertEquals(2, ForceUsedToDeploy("otherBravo", "droid", true));
    }
}
