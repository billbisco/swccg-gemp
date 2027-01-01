package com.gempukku.swccgo.cards.set3.dark;

import com.gempukku.swccgo.cards.ResponseSteps;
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

/** Admiral Ozzel */
public class Card_3_082_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("comlink", "5_14"); // Lando's Wrist Comlink
                    put("trooper", "5_3"); // Cloud City Trooper
                }},
                new HashMap<>() {{
                    put("isd", "1_302"); // Imperial-Class Star Destroyer
                    put("isd2", "1_302"); // Imperial-Class Star Destroyer
                    put("vader", "1_168"); // Darth Vader
                    put("motti", "1_164"); // Admiral Motti
                    put("tie", "1_304"); // TIE Fighter
                    put("card", "3_82"); // Admiral Ozzel
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void AdmiralOzzelStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Admiral Ozzel", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getPower(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getAbility(), VirtualTableScenario.epsilon);
        assertEquals(0, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(4, card.getForfeit(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.HOTH);
            add(Icon.IMPERIAL);
            add(Icon.PILOT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ADMIRAL);
            add(Keyword.DEATH_SQUADRON);
            add(Keyword.LEADER);
        }});
    }

    @Test
    public void AdmiralOzzelCapitalStarshipsDeployForOneLessToHisSystem() {
        for (boolean ozzel : new boolean[]{true, false}) {
            var scn = GetScenario();
            scn.StartGame();
            var system = scn.GetDSStartingLocation();
            scn.MoveCardsToLocation(system, scn.GetDSCard("isd"));
            scn.BoardAsPilot(scn.GetDSCard("isd"), scn.GetDSCard(ozzel ? "card" : "motti"));
            scn.MoveCardsToDSHand(scn.GetDSCard("isd2"));
            scn.SkipToPhase(Phase.CONTROL);
            scn.EnsureDSForcePile(9);
            scn.SkipToPhase(Phase.DEPLOY);
            int force = scn.GetDSForcePileCount();
            scn.DSDeployCardAndPassResponses(scn.GetDSCard("isd2"), system);
            assertEquals(force - (ozzel ? 7 : 8), scn.GetDSForcePileCount());
        }
    }

    /** Light Side deploys a Cloud City Trooper as a 'react' to the battle at the Chasm Walkway. */
    @Test
    public void AdmiralOzzelIsLostIfOpponentReactsToHisLocationWithVaderOnTable() {
        for (boolean vader : new boolean[]{true, false}) {
            var scn = GetScenario();
            scn.StartGame();
            var site = scn.GetLSStartingLocation();
            scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("card"), scn.GetDSCard("motti"));
            scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("comlink"));
            if (vader)
                scn.MoveCardsToLocation(site, scn.GetDSCard("vader"));
            scn.MoveCardsToLSHand(scn.GetLSCard("trooper"));
            scn.SkipToDSTurn(Phase.CONTROL);
            scn.EnsureLSForcePile(5);
            scn.SkipToPhase(Phase.BATTLE);
            scn.DSInitiateBattle(site);
            ResponseSteps.passUntilOffered(scn, scn.GetLSCard("comlink"));
            scn.LSUseCardAction(scn.GetLSCard("comlink"));
            scn.PassAllResponses();
            assertAtLocation(site, scn.GetLSCard("trooper"));
            assertEquals(!vader, scn.GetDSCard("card").getZone().isInPlay());
        }
    }
}
