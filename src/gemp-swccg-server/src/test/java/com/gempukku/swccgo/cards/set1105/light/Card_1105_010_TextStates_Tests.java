package com.gempukku.swccgo.cards.set1105.light;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.modifiers.ForfeitModifier;
import com.gempukku.swccgo.logic.modifiers.querying.Cards;
import org.junit.Test;

import java.util.HashMap;

import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.stepUntil;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.again;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.selectable;
import static org.junit.Assert.assertEquals;

/** Ineffective Maneuver (V), printed text and erratum of the slip: 2 Force for each Defensive Shield, up to 5 cards. */
public class Card_1105_010_TextStates_Tests {
    /** Stacks only two of the "up to 5" cards. */
    private static final StartingSetup TWO_SHIELDS = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("s1", "13_15");
                put("s2", "13_16");
                put("s3", "13_30");
                put("s4", "13_6");
                put("s5", "13_35");
                put("s6", "13_4");
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
            scn.LSExpectDecision("to stack");
            assertEquals(0, scn.LSGetChoiceMin());
            assertEquals(5, scn.LSGetChoiceMax());
            scn.LSChooseCards(scn.GetLSCard("s1"), scn.GetLSCard("s2"));
        }
    };

    private static VirtualTableScenario start(String id) {
        var scn = new VirtualTableScenario(
                new HashMap<>() {{
                    put("maneuver", id);
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("boba", "108_5");
                }},
                20, 20, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                TWO_SHIELDS, StartingSetup.NoDSShields, VirtualTableScenario.Open);
        scn.StartGame();
        return scn;
    }

    @Test
    public void IneffectiveManeuverOlderTextsStackUpToFiveCardsAndLoseTwoForceForEachShield() {
        for (String id : new String[]{"1105_10o", "1105_10o1"}) {
            var scn = start(id);
            var maneuver = scn.GetLSCard("maneuver");
            assertEquals(id, 2, scn.GetStackedCards(maneuver).size());
            scn.SkipToLSTurn(Phase.DEPLOY);
            for (String shield : new String[]{"s1", "s2"}) {
                int life = scn.GetLSLifeForceRemaining();
                scn.LSUseCardAction(maneuver, "Play a Defensive Shield");
                if (shield.equals("s1")) // the last one is taken without asking
                    scn.LSChooseCard(scn.GetLSCard(shield));
                again(scn, scn.LS);
                assertEquals(Zone.SIDE_OF_TABLE, scn.GetLSCard(shield).getZone());
                assertEquals(id, life - 2, scn.GetLSLifeForceRemaining());
            }
        }
    }

    @Test
    public void IneffectiveManeuverCharacterHitByPermanentWeaponPrintedTextSubtractsErratumResets() {
        for (String id : new String[]{"1105_10o", "1105_10o1"}) {
            var scn = start(id);
            var luke = scn.GetLSCard("luke");
            var boba = scn.GetDSCard("boba");
            var site = scn.GetLSStartingLocation();
            scn.MoveCardsToLocation(site, luke, boba);
            scn.ApplyAdHocModifier(new ForfeitModifier(site, luke, 2));
            assertEquals(9, scn.GetForfeit(luke));
            scn.DSStartBattleAndSkipToWeaponsSegment(site);
            scn.PrepareDSDestiny(7);
            scn.DSUseCardAction(boba, "Fire");
            stepUntil(scn, () -> selectable(scn, scn.DS, luke));
            scn.DSChooseCard(luke);
            stepUntil(scn, luke::isHit);
            stepUntil(scn, () -> scn.AwaitingLSWeaponsSegmentActions());
            // printed text: forfeit -3; erratum: printed forfeit -3
            assertEquals(id, id.equals("1105_10o") ? 9 - 3 : 7 - 3, scn.GetForfeit(luke));
        }
    }
}
