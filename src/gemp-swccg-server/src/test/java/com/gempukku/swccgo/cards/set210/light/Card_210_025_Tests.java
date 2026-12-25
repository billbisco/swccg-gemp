package com.gempukku.swccgo.cards.set210.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_210_025_Tests {
    private static final StartingSetup HyperdriveObjective = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("objective", "210_25");
                put("junkyard", "12_87"); // Tatooine: Watto's Junkyard
                put("outskirts", "11_42"); // Tatooine: City Outskirts
                put("credits", "12_42"); // Credits Will Do Fine
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
            for (int i = 0; i < 4 && scn.LSAnyDecisionsAvailable(); i++) {
                if (scn.LSDecisionAvailable("On which side")) scn.LSChoose("Left");
                else if (scn.LSDecisionAvailable("Choose a location")) scn.LSChooseCard(scn.GetLSCard("junkyard"));
            }
        }
    };

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("quigon", "11_10");
                    put("speeder", "3_69");
                }},
                new HashMap<>() {{
                    put("maul", "11_54");
                }},
                20, 20, HyperdriveObjective, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void TheHyperdriveGeneratorsGoneMakesMaulImmuneToAttritionUnlessPresentWithQuiGon() {
        var scn = GetScenario();
        var maul = scn.GetDSCard("maul");
        var quigon = scn.GetLSCard("quigon");
        var speeder = scn.GetLSCard("speeder");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), maul, speeder);
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("objective"));
        assertFalse(scn.GetLSCard("objective").isFlipped());
        assertTrue(scn.IsImmuneToAttrition(maul));
        scn.BoardAsPassenger(speeder, quigon);
        assertTrue(scn.IsImmuneToAttrition(maul));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), quigon);
        assertFalse(scn.IsImmuneToAttrition(maul));
    }
}
