package com.gempukku.swccgo.cards.set7.dark;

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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Dodo Bodonawieedo */
public class Card_7_176_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("jawa", "1_12"); // Jawa
                    put("luke", "1_19"); // Luke Skywalker
                    put("mos", "1_133"); // Tatooine: Mos Eisley
                }},
                new HashMap<>() {{
                    put("m1", "7_208"); // Sy Snootles
                    put("m2", "7_200"); // Rystall
                    put("jawa", "1_182"); // Jawa
                    put("boba", "5_91"); // Boba Fett
                    put("card", "7_176"); // Dodo Bodonawieedo
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void DodoBodonawieedoStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Dodo Bodonawieedo", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getPower(), VirtualTableScenario.epsilon);
        assertEquals(1, card.getAbility(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getForfeit(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.SPECIAL_EDITION);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.INFORMATION_BROKER);
            add(Keyword.MUSICIAN);
        }});
    }

    @Test
    public void DodoBodonawieedoIsPowerPlusTwoAtMosEisleyAndOpponentsJawasArePowerMinusOneHere() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("mos"));
        var dodo = scn.GetDSCard("card");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), dodo);
        assertEquals(2, scn.GetPower(dodo));
        scn.MoveCardsToLocation(scn.GetLSCard("mos"), scn.GetLSCard("jawa"), scn.GetDSCard("jawa"));
        int light = scn.GetPower(scn.GetLSCard("jawa")), dark = scn.GetPower(scn.GetDSCard("jawa"));
        scn.MoveCardsToLocation(scn.GetLSCard("mos"), dodo);
        assertEquals(4, scn.GetPower(dodo));
        assertEquals(light - 1, scn.GetPower(scn.GetLSCard("jawa")));
        assertEquals(dark, scn.GetPower(scn.GetDSCard("jawa")));
    }

    @Test
    public void DodoBodonawieedoPeeksAtACardOfYourForcePileForEachOtherMusician() {
        for (int musicians = 0; musicians <= 2; musicians += 2) {
            var scn = GetScenario();
            scn.StartGame();
            var site = scn.GetDSStartingLocation();
            scn.MoveCardsToLocation(site, scn.GetDSCard("card"), scn.GetDSCard("boba"));
            if (musicians == 2)
                scn.MoveCardsToLocation(site, scn.GetDSCard("m1"), scn.GetDSCard("m2"));
            scn.SkipToPhase(Phase.CONTROL);
            assertEquals(musicians == 2, scn.DSCardActionAvailable(scn.GetDSCard("card")));
            if (musicians == 2) {
                var second = scn.gameState().getForcePile(scn.DS).get(1);
                int force = scn.GetDSForcePileCount();
                scn.DSUseCardAction(scn.GetDSCard("card"));
                scn.PassAllResponses();
                assertEquals(2, scn.DSGetBPChoices().size());
                assertEquals(force, scn.GetDSForcePileCount());
                assertTrue(second.getZone().name().contains("FORCE_PILE"));
            }
        }
    }
}
