package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static org.junit.Assert.assertEquals;

/** Hoth: Echo Med Lab */
public class Card_3_060o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "3_60o"); // Hoth: Echo Med Lab
                    put("medic", "3_1"); // 2-1B (Too-Onebee)
                    put("fx7", "3_9"); // FX-7 (Effex-Seven)
                    put("threepio", "1_5"); // C-3PO (See-Threepio)
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                    put("fett", "15_157"); // Boba Fett
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void HothEchoMedLabPrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Hoth: Echo Med Lab", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.UNDERGROUND);
            add(Icon.INTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.SCOMP_LINK);
            add(Icon.LIGHT_FORCE);
            add(Icon.HOTH);
        }});
        assertEquals(List.of(0, 1), List.of(card.getIconCount(Icon.DARK_FORCE), card.getIconCount(Icon.LIGHT_FORCE)));
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void HothEchoMedLabPrintedMakesOneMedicalDroidPerTurnDeployForTwoLess() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.MoveCardsToLSHand(scn.GetLSCard("medic"), scn.GetLSCard("fx7"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(6);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(scn.GetLSCard("medic"), scn.GetLSCard("card"));
        scn.DSPass();
        assertEquals(force, scn.GetLSForcePileCount());
        scn.LSDeployCardAndPassResponses(scn.GetLSCard("fx7"), scn.GetLSCard("card"));
        assertEquals(force - 2, scn.GetLSForcePileCount());
    }

    private int GetDrain(String character) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetDSCard(character));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(scn.GetLSCard("card"));
        scn.PassAllResponsesUntil("Choose Force to lose");
        return scn.GetForceDrainTotal();
    }

    @Test
    public void HothEchoMedLabPrintedAddsOneToDarkSideForceDrainWithImperialPresent() {
        assertEquals(1 + 1, GetDrain("vader"));
        assertEquals(1, GetDrain("fett"));
    }
}
