package com.gempukku.swccgo.cards.set301.light;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.time.LocalDate;
import java.util.HashMap;

import static com.gempukku.swccgo.cards.textstates.TableStepper.assertTextState;
import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;

/** Ahsoka Tano With Lightsabers: 301_1o1 (the first alternate-image printing, 10 August 2021) and the current 301_1. */
public class Card_301_001_TextStates_Tests {
    private VirtualTableScenario GetScenario(String id) {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("ahsoka", id);
                    put("anakin", "15_2"); // Anakin Skywalker
                }},
                new HashMap<>(),
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, "anything_goes");
    }

    @Test
    public void AhsokaTanoWithLightsabersAlternateImageTextStateIsCorrect() {
        var card = GetScenario("301_1o1").GetLSCard("ahsoka").getBlueprint();
        assertEquals("Ahsoka Tano With Lightsabers", card.getTitle());
        assertEquals("Deploys +1 with Anakin. Permanent weapon is •Ahsoka's Lightsaber (may target a character for free, or target two characters using 1 Force; draw two destiny; target(s) hit and forfeit -2 if total destiny > total defense value).", card.getGameText());
        assertTextState(card, "301_1", "Printed ALT", LocalDate.of(2021, 8, 10), LocalDate.of(2022, 1, 15));
        assertEquals(1, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(5, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(4, card.getPower(), VirtualTableScenario.epsilon);
        assertEquals(5, card.getAbility(), VirtualTableScenario.epsilon);
        assertEquals(7, card.getForfeit(), VirtualTableScenario.epsilon);
    }

    /** Deploys Ahsoka where Anakin is (or is not); returns {Force used, her power there}. */
    private int[] Deploy(String id, boolean withAnakin) {
        var scn = GetScenario(id);
        var ahsoka = scn.GetLSCard("ahsoka");
        var here = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(withAnakin ? here : scn.GetDSStartingLocation(), scn.GetLSCard("anakin"));
        scn.MoveCardsToLSHand(ahsoka);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(10);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(ahsoka);
        scn.LSChooseCard(here);
        scn.PassAllResponses();
        assertAtLocation(here, ahsoka);
        return new int[]{force - scn.GetLSForcePileCount(), scn.GetPower(ahsoka)};
    }

    @Test
    public void AhsokaTanoWithLightsabersAlternateImageCostsOneMoreWithAnakinAndHasNoPowerBonus() {
        var with = Deploy("301_1o1", true);
        assertEquals(6, with[0]);
        assertEquals(4, with[1]);
        var without = Deploy("301_1o1", false);
        assertEquals(5, without[0]);
        assertEquals(4, without[1]);
    }

    @Test
    public void AhsokaTanoWithLightsabersCurrentTextIsPowerPlusOneWithAnakin() {
        var with = Deploy("301_1", true);
        assertEquals(5, with[0]);
        assertEquals(5, with[1]);
    }
}
