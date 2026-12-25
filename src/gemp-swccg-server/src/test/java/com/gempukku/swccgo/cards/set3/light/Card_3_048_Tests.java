package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_3_048_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("scan", "3_48");
                }},
                new HashMap<>() {{
                    put("telemetry", "3_132");
                    put("probe", "3_90");
                    put("mine", "3_160");
                    put("trooper", "1_194");
                    put("trooper2", "1_194");
                    put("facedown", "1_194");
                    put("droid", "2_99");
                }},
                20, 20,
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
    public void PerimeterScanStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("scan").getBlueprint();

        assertEquals("Perimeter Scan", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.HOTH, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.HOTH);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** Is the card offered in the pending Light Side choice from a card pile, and may it be chosen? */
    private boolean LSMayChoose(VirtualTableScenario scn, PhysicalCardImpl card) {
        var shown = scn.LSGetADParamAsList("blueprintId");
        var selectable = scn.LSGetADParamAsList("selectable");
        for (int i = 0; i < shown.size(); ++i) {
            if (shown.get(i).equals(card.getBlueprintId(true)) && selectable.get(i).equals("true"))
            return true;
        }
        return false;
    }

    private VirtualTableScenario ScanInHand() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("scan"));
        return scn;
    }

    @Test
    public void PerimeterScanGlancesAtOpponentsHandAndMayMoveDroidSpiesAndInfantryMinesToUsedPile() {
        var scn = ScanInHand();
        //test1: only the droid spy and the mine may be moved, not another droid
        //test2: costs 1 Force
        var probe = scn.GetDSCard("probe");
        var mine = scn.GetDSCard("mine");
        scn.MoveCardsToDSHand(probe, mine, scn.GetDSCard("trooper"), scn.GetDSCard("droid"));
        scn.SkipToLSTurn(Phase.CONTROL);
        int force = scn.GetLSForcePileCount();
        int used = scn.GetDSUsedPileCount();
        scn.LSPlayCard(scn.GetLSCard("scan"), "opponent's hand");
        scn.PassAllResponses();
        scn.LSDismissRevealedCards();
        assertTrue(LSMayChoose(scn, probe)); //test1
        assertTrue(LSMayChoose(scn, mine));
        assertFalse(LSMayChoose(scn, scn.GetDSCard("trooper")));
        assertFalse(LSMayChoose(scn, scn.GetDSCard("droid")));
        assertEquals(0, scn.LSGetChoiceMin());
        scn.LSChooseCard(probe);
        scn.PassAllResponses();
        scn.LSChooseCard(mine);
        scn.PassAllResponses();
        assertEquals(used + 2, scn.GetDSUsedPileCount());
        assertTrue(scn.GetDSUsedPile().contains(probe));
        assertTrue(scn.GetDSUsedPile().contains(mine));
        assertEquals(force - 1, scn.GetLSForcePileCount()); //test2
    }

    @Test
    public void PerimeterScanGlancesAtFaceDownCardAtLocation() {
        var scn = ScanInHand();
        var facedown = scn.GetDSCard("facedown");
        scn.SkipToLSTurn();
        scn.StackCardsFaceDownOn(scn.GetDSStartingLocation(), facedown);
        scn.SkipToPhase(Phase.CONTROL);
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(scn.GetLSCard("scan"), "face-down card");
        scn.LSChooseCard(facedown);
        scn.PassAllResponses();
        assertTrue(scn.LSGetBPChoices().contains(facedown.getBlueprintId(true)));
        scn.LSDismissRevealedCards();
        assertTrue(scn.IsStackedOn(scn.GetDSStartingLocation(), facedown));
        assertEquals(force - 1, scn.GetLSForcePileCount());
    }

    @Test
    public void PerimeterScanCancelsProbeTelemetry() {
        var scn = ScanInHand();
        var telemetry = scn.GetDSCard("telemetry");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("probe"));
        scn.MoveCardsToDSHand(telemetry);
        scn.MoveCardsToTopOfOwnLostPile(scn.GetDSCard("trooper"), scn.GetDSCard("trooper2"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(telemetry);
        for (int i = 0; i < 6 && !(scn.LSAnyDecisionsAvailable() && scn.LSCardPlayAvailable(scn.GetLSCard("scan"))); i++) scn.PlayerPass(scn.GetDecidingPlayer());
        scn.LSPlayCard(scn.GetLSCard("scan"));
        scn.PassAllResponses();
        assertTrue(scn.GetDSLostPile().contains(telemetry));
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetLSCard("scan"));
    }
}
