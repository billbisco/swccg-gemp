package com.gempukku.swccgo.cards.set203.light;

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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_203_009_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("admiral", "203_9");
                    put("corvette", "1_140");
                    put("falcon", "1_143");
                    put("yavin", "1_135");
                    put("xwing", "1_146");
                    put("lady", "224_12");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("tatooine", "1_289");
                    put("vader", "1_168");
                    put("destroyer", "1_302");
                    put("tarkin", "1_179");
                }},
                20,
                20,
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
    public void MonCalamariAdmiralStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("admiral").getBlueprint();

        assertEquals("Mon Calamari Admiral", card.getTitle());
        assertEquals(Uniqueness.RESTRICTED_2, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_3);
            add(Icon.REBEL);
            add(Icon.PILOT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
            add(Keyword.ADMIRAL);
        }});
        assertEquals(Species.MON_CALAMARI, card.getSpecies());
    }

    @Test
    public void MonCalamariAdmiralAddsTwoToPowerOfCapitalStarshipOnly() {
        var scn = GetScenario();
        var admiral = scn.GetLSCard("admiral");
        var corvette = scn.GetLSCard("corvette");
        var falcon = scn.GetLSCard("falcon");
        var yavin = scn.GetLSCard("yavin");

        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveCardsToLocation(yavin, corvette, falcon);
        scn.BoardAsPilot(falcon, admiral);
        assertEquals(3, scn.GetPower(falcon));

        scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("yavin"));
        scn.MoveCardsToLocation(scn.GetLSCard("yavin"), scn.GetLSCard("corvette"));
        scn.BoardAsPilot(scn.GetLSCard("corvette"), scn.GetLSCard("admiral"));
        assertEquals(5 + 2, scn.GetPower(scn.GetLSCard("corvette")));
    }

    private int MoveCostToYavin(String ship, boolean admiralAtYavin) {
        var scn = GetScenario();
        var yavin = scn.GetLSCard("yavin");
        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToLocation(yavin, scn.GetLSCard("corvette"));
        if (admiralAtYavin) {
            scn.BoardAsPilot(scn.GetLSCard("corvette"), scn.GetLSCard("admiral"));
        }
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetLSCard(ship));
        scn.SkipToLSTurn(Phase.MOVE);
        int force = scn.GetLSForcePileCount();
        scn.LSMoveCard(scn.GetLSCard(ship), yavin);
        scn.PassAllResponses();
        assertAtLocation(yavin, scn.GetLSCard(ship));
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void MonCalamariAdmiralYourRebelStarshipsMoveHereForFree() {
        //test1: without the Admiral; test2: with; test3: [Independent] starship
        assertEquals(1, MoveCostToYavin("xwing", false)); //test1
        assertEquals(0, MoveCostToYavin("xwing", true)); //test2
        assertEquals(1, MoveCostToYavin("lady", true)); //test3
    }

    private boolean TarkinMayCancelDestiny(boolean admiralPiloting) {
        var scn = GetScenario();
        var yavin = scn.GetLSCard("yavin");
        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveCardsToLocation(yavin, scn.GetLSCard("corvette"), scn.GetDSCard("destroyer"));
        scn.BoardAsPilot(scn.GetLSCard("corvette"), scn.GetLSCard(admiralPiloting ? "admiral" : "luke"));
        scn.BoardAsPilot(scn.GetDSCard("destroyer"), scn.GetDSCard("vader"), scn.GetDSCard("tarkin"));
        if (admiralPiloting) {
            scn.BoardAsPilot(scn.GetLSCard("corvette"), scn.GetLSCard("luke"));
        }
        scn.LSStartBattleAndSkipToWeaponsSegment(yavin);
        scn.SkipToPowerSegment();
        scn.LSChooseYes();
        scn.PassResponses("COST_TO_DRAW");
        scn.PassResponses("ABOUT_TO_DRAW");
        scn.LSPass();
        return scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(scn.GetDSCard("tarkin"));
    }

    @Test
    public void MonCalamariAdmiralOpponentMayNotCancelYourBattleDestinyWhilePilotingRebelCapitalStarship() {
        assertTrue(TarkinMayCancelDestiny(false));
        assertFalse(TarkinMayCancelDestiny(true));
    }
}
