package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.cards.ResponseSteps;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Blown Clear */
public class Card_7_222_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("theirs", "1_21"); // Obi-Wan Kenobi
                }},
                new HashMap<>() {{
                    put("mine", "1_164"); // Admiral Motti
                    put("copy", "1_164"); // Admiral Motti
                    put("other", "1_168"); // Darth Vader
                    put("card", "7_222"); // Blown Clear
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void BlownClearStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Blown Clear", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
        }});
    }

    @Test
    public void BlownClearReducesAttritionByTheForfeitOfACopyPlacedOutOfPlay() {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetLSStartingLocation();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("mine"), scn.GetLSCard("theirs"));
        scn.MoveCardsToDSHand(scn.GetDSCard("other"), scn.GetDSCard("copy"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        scn.PassAllResponses();
        scn.PassWeaponsSegmentActions();
        scn.PrepareLSDestiny(7);
        scn.SkipToEndOfPowerSegment(true);
        ResponseSteps.passUntilOffered(scn, scn.GetDSCard("card"));
        int forfeit = scn.GetForfeit(scn.GetDSCard("mine"));
        int attrition = scn.GetUnpaidDSAttrition();
        scn.DSUseCardAction(scn.GetDSCard("card"));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("other")));
        scn.DSChooseCard(scn.GetDSCard("copy"));
        scn.PassAllResponses();
        assertEquals(Zone.OUT_OF_PLAY, scn.GetDSCard("copy").getZone());
        assertInHand(scn.GetDSCard("other"));
        assertTrue(attrition > forfeit);
        assertEquals(attrition - forfeit, scn.GetUnpaidDSAttrition());
    }
}
