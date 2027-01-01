package com.gempukku.swccgo.cards.set7.light;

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

/** Nick Of Time */
public class Card_7_072_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("mine", "1_17"); // Leia Organa
                    put("copy", "1_17"); // Leia Organa
                    put("other", "1_19"); // Luke Skywalker
                    put("card", "7_72"); // Nick Of Time
                }},
                new HashMap<>() {{
                    put("theirs", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void NickOfTimeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Nick Of Time", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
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
    public void NickOfTimeReducesAttritionByTheForfeitOfACopyPlacedOutOfPlay() {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("mine"), scn.GetDSCard("theirs"));
        scn.MoveCardsToLSHand(scn.GetLSCard("other"), scn.GetLSCard("copy"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        scn.PassWeaponsSegmentActions();
        scn.PrepareDSDestiny(7);
        scn.SkipToEndOfPowerSegment(true);
        ResponseSteps.passUntilOffered(scn, scn.GetLSCard("card"));
        int forfeit = scn.GetForfeit(scn.GetLSCard("mine"));
        int attrition = scn.GetUnpaidLSAttrition();
        scn.LSUseCardAction(scn.GetLSCard("card"));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard("other")));
        scn.LSChooseCard(scn.GetLSCard("copy"));
        scn.PassAllResponses();
        assertEquals(Zone.OUT_OF_PLAY, scn.GetLSCard("copy").getZone());
        assertInHand(scn.GetLSCard("other"));
        assertTrue(attrition > forfeit);
        assertEquals(attrition - forfeit, scn.GetUnpaidLSAttrition());
    }
}
