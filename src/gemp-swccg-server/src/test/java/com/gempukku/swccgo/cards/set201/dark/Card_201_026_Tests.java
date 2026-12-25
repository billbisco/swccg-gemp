package com.gempukku.swccgo.cards.set201.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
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

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_201_026_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("tatooine", "1_127");
                }},
                new HashMap<>() {{
                    put("treidum", "201_26");
                    put("vandolay", "201_23");
                    put("yularen", "201_22");
                    put("kallus", "203_22");
                    put("black3", "1_300");
                    put("stormtrooper", "1_194");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                IsbOperations(),
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void LtPolTreidumStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("treidum").getBlueprint();

        assertEquals("Lt. Pol Treidum", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_1, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertTrue(card.hasVirtualSuffix());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_1);
            add(Icon.IMPERIAL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.A_NEW_HOPE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private static StartingSetup IsbOperations() {
        return new StartingSetup() {
            @Override
            public HashMap<String, String> Cards() {
                return new HashMap<>() {{
                    put("objective", "7_299"); // ISB Operations
                    put("coruscant", "12_166"); // Coruscant: Docking Bay
                }};
            }

            @Override
            public void Setup(VirtualTableScenario scn) {
            }
        };
    }

    @Test
    public void LtPolTreidumDrawsTopCardOfReserveDeckOrUsedPileWhenDeployed() {
        var scn = GetScenario();
        var treidum = scn.GetDSCard("treidum");
        var coruscant = scn.GetDSCard("coruscant");
        scn.StartGame();
        scn.MoveCardsToDSHand(treidum);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(treidum);
        scn.DSChooseCard(coruscant);
        scn.PassForceUseResponses();
        scn.LSPass();
        var top = scn.GetTopOfDSUsedPile();
        scn.DSUseCardAction(treidum, "Draw top card");
        scn.PassAllResponses();
        scn.DSChooseCard(top);
        scn.PassAllResponses();
        assertInHand(top);
    }

    /** Attrition against Dark Side after Luke draws 6, with Treidum (an ISB agent by ISB Operations) and the others in the battle. */
    private int Attrition(String...companions) {
        var scn = GetScenario();
        var treidum = scn.GetDSCard("treidum");
        var coruscant = scn.GetDSCard("coruscant");
        var luke = scn.GetLSCard("luke");
        scn.StartGame();
        scn.MoveCardsToLocation(coruscant, treidum, luke);
        for (var name : companions) scn.MoveCardsToLocation(coruscant, scn.GetDSCard(name));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(coruscant);
        scn.PassAllResponses();
        scn.PrepareLSDestiny(6);
        scn.SkipToPowerSegment();
        scn.LSChooseYes();
        scn.PassAllResponses();
        if (scn.GetDSBattleDestinyCount() > 0) scn.DSChooseNo();
        scn.PassAllResponses();
        return scn.GetUnpaidDSAttrition();
    }

    @Test
    public void LtPolTreidumReducesAttritionByOneForEachISBAgentHereUpToThree() {
        assertEquals(5, Attrition("stormtrooper"));
        assertEquals(4, Attrition("vandolay"));
        assertEquals(3, Attrition("vandolay", "yularen", "kallus"));
    }

    @Test
    public void LtPolTreidumAddsOneToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        var treidum = scn.GetDSCard("treidum");
        var black3 = scn.GetDSCard("black3");
        var tatooine = scn.GetLSCard("tatooine");
        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, black3);
        scn.BoardAsPilot(black3, treidum);
        assertEquals(2, scn.GetPower(black3));
    }
}
