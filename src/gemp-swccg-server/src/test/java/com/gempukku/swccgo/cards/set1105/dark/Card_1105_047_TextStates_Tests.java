package com.gempukku.swccgo.cards.set1105.dark;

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

/** Sudden Impact (V), printed text and erratum of the slip: 2 Force for each Defensive Shield, up to 5 cards. */
public class Card_1105_047_TextStates_Tests {
    /** Stacks only two of the "up to 5" cards. */
    private static final StartingSetup TWO_SHIELDS = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("s1", "13_52");
                put("s2", "13_54");
                put("s3", "13_61");
                put("s4", "13_63");
                put("s5", "13_51");
                put("s6", "13_81");
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
            scn.DSExpectDecision("to stack");
            assertEquals(0, scn.DSGetChoiceMin());
            assertEquals(5, scn.DSGetChoiceMax());
            scn.DSChooseCards(scn.GetDSCard("s1"), scn.GetDSCard("s2"));
        }
    };

    private static VirtualTableScenario start(String id) {
        var scn = new VirtualTableScenario(
                new HashMap<>() {{
                    put("leia", "108_2");
                }},
                new HashMap<>() {{
                    put("impact", id);
                    put("vader", "1_168");
                }},
                20, 20, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, TWO_SHIELDS, VirtualTableScenario.Open);
        scn.StartGame();
        return scn;
    }

    @Test
    public void SuddenImpactOlderTextsStackUpToFiveCardsAndLoseTwoForceForEachShield() {
        for (String id : new String[]{"1105_47o", "1105_47o1"}) {
            var scn = start(id);
            var impact = scn.GetDSCard("impact");
            assertEquals(id, 2, scn.GetStackedCards(impact).size());
            scn.SkipToPhase(Phase.DEPLOY);
            for (String shield : new String[]{"s1", "s2"}) {
                int life = scn.GetDSLifeForceRemaining();
                scn.DSUseCardAction(impact, "Play a Defensive Shield");
                if (shield.equals("s1")) // the last one is taken without asking
                    scn.DSChooseCard(scn.GetDSCard(shield));
                again(scn, scn.DS);
                assertEquals(Zone.SIDE_OF_TABLE, scn.GetDSCard(shield).getZone());
                assertEquals(id, life - 2, scn.GetDSLifeForceRemaining());
            }
        }
    }

    @Test
    public void SuddenImpactCharacterHitByPermanentWeaponPrintedTextSubtractsErratumResets() {
        for (String id : new String[]{"1105_47o", "1105_47o1"}) {
            var scn = start(id);
            var vader = scn.GetDSCard("vader");
            var leia = scn.GetLSCard("leia");
            var site = scn.GetLSStartingLocation();
            scn.MoveCardsToLocation(site, vader, leia);
            scn.ApplyAdHocModifier(new ForfeitModifier(site, vader, 2));
            int printed = Math.round(vader.getBlueprint().getForfeit());
            assertEquals(printed + 2, scn.GetForfeit(vader));
            scn.SkipToLSTurn(Phase.BATTLE);
            scn.LSInitiateBattle(site);
            stepUntil(scn, () -> scn.AwaitingLSWeaponsSegmentActions());
            scn.PrepareLSDestiny(7);
            scn.PrepareLSDestiny(7);
            scn.LSUseCardAction(leia, "Fire");
            stepUntil(scn, () -> selectable(scn, scn.LS, vader));
            scn.LSChooseCard(vader);
            stepUntil(scn, vader::isHit);
            stepUntil(scn, () -> scn.AwaitingDSWeaponsSegmentActions());
            assertEquals(id, id.equals("1105_47o") ? printed + 2 - 3 : printed - 3, scn.GetForfeit(vader));
        }
    }
}
