package com.gempukku.swccgo.cards.set210.dark;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.assertState;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.immunity;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.start;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Kylo Ren's TIE Silencer as first printed (210_35o): power 2, Kylo deploys -3 aboard, and it may 'spin'; no
 * reveal from hand, no other immunities.
 */
public class Card_210_035_TextStates_Tests {
    private static VirtualTableScenario atDantooine(String silencer) {
        var scn = start("xwing=1_146 corvette=1_140 leia=1_17", "silencer=" + silencer + " kylo=209_37 pilot=1_180 dantooine=1_282");
        scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
        return scn;
    }

    @Test
    public void KyloRensTIESilencerPrintedStats() {
        var scn = atDantooine("210_35o");
        var card = scn.GetDSCard("silencer").getBlueprint();
        assertState(card, "210_35", "Printed", LocalDate.of(2019, 1, 7), "May add 1 pilot. Kylo deploys -3 aboard. While Kylo piloting, immune to attrition < 5 and, unless Leia here, once per battle may lose immunity to attrition to 'spin': add maneuver to power.");
        assertEquals("Kylo Ren's TIE Silencer", card.getTitle());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(4, card.getManeuver(), scn.epsilon);
        assertEquals(3, card.getHyperspeed(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals(1, card.getPilotCapacity());
        assertEquals(0, card.getPassengerCapacity());
        scn.BlueprintIconCheck(card, new ArrayList<>(List.of(Icon.NAV_COMPUTER, Icon.FIRST_ORDER, Icon.EPISODE_VII, Icon.STARSHIP, Icon.VIRTUAL_SET_10)));
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        scn.BlueprintModelTypeCheck(card, new ArrayList<>(List.of(ModelType.TIE_VN)));
    }

    private static int kyloCostsAboard(String silencer) {
        var scn = atDantooine(silencer);
        scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), scn.GetDSCard("silencer"));
        scn.MoveCardsToDSHand(scn.GetDSCard("kylo"));
        scn.DSActivateForceCheat(6);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard("kylo"));
        scn.DSChooseCard(scn.GetDSCard("silencer"));
        scn.PassAllResponses();
        assertTrue(scn.IsAboardAsPilot(scn.GetDSCard("silencer"), scn.GetDSCard("kylo")));
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void KyloRensTIESilencerPrintedTextMakesKyloDeployAboardForThreeLess() {
        assertEquals(kyloCostsAboard("210_35") - 1, kyloCostsAboard("210_35o"));
    }

    @Test
    public void KyloRensTIESilencerPrintedTextIsNotRevealedFromHand() {
        for (String silencer : new String[]{"210_35", "210_35o"}) {
            var scn = atDantooine(silencer);
            scn.MoveCardsToDSHand(scn.GetDSCard("silencer"));
            scn.DSActivateForceCheat(8);
            scn.SkipToPhase(Phase.DEPLOY);
            assertEquals(silencer.equals("210_35"), scn.DSCardActionAvailable(scn.GetDSCard("silencer"), "Reveal"));
        }
    }

    private static VirtualTableScenario battle(String silencer, String pilot, boolean leiaHere) {
        var scn = atDantooine(silencer);
        var system = scn.GetDSCard("dantooine");
        scn.MoveCardsToLocation(system, scn.GetDSCard("silencer"), scn.GetLSCard("corvette"));
        scn.BoardAsPilot(scn.GetDSCard("silencer"), scn.GetDSCard(pilot));
        if (leiaHere)
            scn.BoardAsPassenger(scn.GetLSCard("corvette"), scn.GetLSCard("leia"));
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(system);
        return scn;
    }

    @Test
    public void KyloRensTIESilencerPrintedTextSpins() {
        //test1: loses immunity to attrition, adds maneuver to power; test2: once per battle; test3: Kylo himself is not immune
        var scn = battle("210_35o", "kylo", false);
        var silencer = scn.GetDSCard("silencer");
        assertEquals(5, immunity(scn, silencer), scn.epsilon);
        int power = scn.GetPower(silencer);
        float maneuver = scn.game().getModifiersQuerying().getManeuver(scn.gameState(), silencer);
        scn.DSUseCardAction(silencer, "'Spin'");
        scn.PassAllResponses();
        assertEquals(0, immunity(scn, silencer), scn.epsilon); //test1
        assertEquals(power + maneuver, scn.GetPower(silencer), scn.epsilon);
        if (scn.AwaitingLSWeaponsSegmentActions())
            scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(silencer, "'Spin'")); //test2
        assertEquals(0, immunity(scn, scn.GetDSCard("kylo")), scn.epsilon); //test3
    }

    @Test
    public void KyloRensTIESilencerPrintedTextSpinsOnlyWithKyloAndWithoutLeia() {
        for (String[] setup : new String[][]{{"210_35o", "kylo", "leia"}, {"210_35o", "pilot", ""}, {"210_35", "kylo", ""}}) {
            var scn = battle(setup[0], setup[1], setup[2].equals("leia"));
            assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("silencer"), "'Spin'"));
        }
    }
}
