package com.gempukku.swccgo.cards.set1105.dark;

import org.junit.Test;

import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.scenario;
import static org.junit.Assert.assertEquals;

/** Hound's Tooth (V), printed text of the slip: power and immunity by the number of sites you occupy. */
public class Card_1105_039_TextStates_Tests {
    @Test
    public void HoundsToothPrintedTextPowerAndImmunityFollowTheSitesYouOccupyWhileBosskPiloting() {
        for (boolean bosskPiloting : new boolean[]{true, false}) {
            for (String id : new String[]{"1105_39o", "1105_39"}) {
                var scn = scenario("D:tooth=" + id, "D:bossk=1105_29", "D:other=1220_19", "D:t1=1_194", "D:t2=1_194", "D:tatooine=1_289", "L:x=1_28");
                var tooth = scn.GetDSCard("tooth");
                scn.StartGame();
                scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
                scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), tooth);
                scn.BoardAsPilot(tooth, scn.GetDSCard(bosskPiloting ? "bossk" : "other"));
                boolean original = id.endsWith("o");
                assertEquals(original ? 0 : 1, tooth.getBlueprint().getVehicleCapacity());
                var mq = scn.game().getModifiersQuerying();
                int power = scn.GetPower(tooth);
                assertEquals(id, original || !bosskPiloting ? 0 : 4, mq.getImmunityToAttritionLessThan(scn.gameState(), tooth), 0.001);
                scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("t1"));
                scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("t2"));
                assertEquals(id, power + (original && bosskPiloting ? 2 : 0), scn.GetPower(tooth));
                assertEquals(id, !bosskPiloting ? 0 : original ? 2 : 4, mq.getImmunityToAttritionLessThan(scn.gameState(), tooth), 0.001);
            }
        }
    }
}
