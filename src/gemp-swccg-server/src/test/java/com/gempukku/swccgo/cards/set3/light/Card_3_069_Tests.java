package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.ModelType;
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
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_3_069_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("speeder", "3_69");
                    put("pilot", "1_3");
                    put("trench", "3_63");
                    put("ridge", "3_62");
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("tk", "1_194");
                    put("eisley", "1_295");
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
    public void SnowspeederStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("speeder").getBlueprint();

        assertEquals("Snowspeeder", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.HOTH, card.getExpansionSet());
        assertEquals(Rarity.U2, card.getRarity());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(4, card.getManeuver(), scn.epsilon);
        assertEquals(4, card.getLandspeed(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.COMBAT, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.VEHICLE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VEHICLE);
            add(Icon.PILOT);
            add(Icon.HOTH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ENCLOSED);
            add(Keyword.SNOWSPEEDER);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.T_47);
        }});
    }

    @Test
    public void SnowspeederPermanentPilotProvidesAbilityOfOne() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("speeder"));
        assertEquals(1, scn.game().getModifiersQuerying().getAbility(scn.gameState(), scn.GetLSCard("speeder"), true), scn.epsilon);
        assertEquals(3, scn.GetPower(scn.GetLSCard("speeder")));
        scn.BoardAsPilot(scn.GetLSCard("speeder"), scn.GetLSCard("pilot"));
        assertTrue(scn.IsAboardAsPilot(scn.GetLSCard("speeder"), scn.GetLSCard("pilot")));
    }

    /** The Snowspeeder is next to the site where Dark Side initiates a battle; may it react there? */
    private boolean MayReact(boolean hoth) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("trench"));
        scn.MoveLocationToTable(scn.GetLSCard("ridge"));
        scn.MoveLocationToTable(scn.GetDSCard("eisley"));
        var battle = hoth ? scn.GetLSCard("trench") : scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(hoth ? scn.GetLSCard("ridge") : scn.GetDSCard("eisley"), scn.GetLSCard("speeder"));
        scn.MoveCardsToLocation(battle, scn.GetDSCard("tk"), scn.GetLSCard("rebel"));
        scn.EnsureLSForcePile(5);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(battle, "Initiate battle");
        scn.PassForceUseResponses();
        scn.LSExpectDecision("attle");
        if (!scn.LSCardActionAvailable(scn.GetLSCard("speeder"), "react"))
            return false;
        scn.LSUseCardAction(scn.GetLSCard("speeder"), "react");
        scn.LSChooseCard(battle);
        scn.PassAllResponses();
        assertAtLocation(battle, scn.GetLSCard("speeder"));
        return true;
    }

    @Test
    public void SnowspeederMayMoveAsReactOnlyToHothSites() {
        assertTrue(MayReact(true));
        assertFalse(MayReact(false));
    }
}
