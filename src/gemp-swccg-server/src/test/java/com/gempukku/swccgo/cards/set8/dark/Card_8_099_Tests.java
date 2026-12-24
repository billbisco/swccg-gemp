package com.gempukku.swccgo.cards.set8.dark;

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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_8_099_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("oberk", "8_99");
                    put("bike", "8_169");
                    put("blaster", "1_317");
                    put("camp", "1_292");
                    put("blizzardScout", "3_156");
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
    public void CorporalOberkStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("oberk").getBlueprint();

        assertEquals("Corporal Oberk", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.ENDOR);
            add(Icon.IMPERIAL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BIKER_SCOUT);
        }});
    }

    @Test
    public void CorporalOberkAddsThreeToPowerOfSpeederBikeHePilots() {
        for (String vehicle : new String[]{"bike", "blizzardScout"}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard(vehicle));
            scn.BoardAsPilot(scn.GetDSCard(vehicle), scn.GetDSCard("oberk"));
            assertEquals(vehicle.equals("bike") ? 4 : 3, scn.game().getModifiersQuerying().getPower(scn.gameState(), scn.GetDSCard(vehicle)), scn.epsilon);
        }
    }

    /** Oberk searches for Luke (ability 4), who is missing at the same site. */
    private VirtualTableScenario Search(int destiny, boolean armed) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("oberk"), scn.GetLSCard("luke"));
        scn.MakeCardGoMissing(scn.GetLSCard("luke"));
        if (armed)
            scn.AttachCardsTo(scn.GetDSCard("oberk"), scn.GetDSCard("blaster"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(scn.GetDSCard("oberk"));
        scn.DSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void CorporalOberkCapturesMissingCharacterIfTotalDestinyGreaterThanAbility() {
        //test1: 5 > 4
        //test2: 4 is not greater
        //test3: 3 + 2 with a blaster
        var captured = Search(5, false);
        captured.DSChooseSeizeCaptive();
        captured.PassAllResponses();
        assertTrue(captured.GetLSCard("luke").isCaptive()); //test1
        var failed = Search(4, false);
        assertFalse(failed.DSCaptureDecisionAvailable());
        assertTrue(failed.GetLSCard("luke").isMissing()); //test2
        failed.LSPass();
        assertTrue(failed.AwaitingDSControlPhaseActions());
        assertFalse(failed.DSCardActionAvailable(failed.GetDSCard("oberk")));
        assertTrue(Search(3, true).DSCaptureDecisionAvailable()); //test3
        assertFalse(Search(2, true).DSCaptureDecisionAvailable());
    }

    @Test
    public void CorporalOberkSearchesOnlyForMissingCharacterAtSameSite() {
        var present = GetScenario();
        present.StartGame();
        present.MoveCardsToLocation(present.GetDSStartingLocation(), present.GetDSCard("oberk"), present.GetLSCard("luke"));
        present.SkipToPhase(Phase.CONTROL);
        assertFalse(present.DSCardActionAvailable(present.GetDSCard("oberk")));
        var elsewhere = GetScenario();
        elsewhere.StartGame();
        elsewhere.MoveLocationToTable(elsewhere.GetDSCard("camp"));
        elsewhere.MoveCardsToLocation(elsewhere.GetDSCard("camp"), elsewhere.GetLSCard("luke"));
        elsewhere.MakeCardGoMissing(elsewhere.GetLSCard("luke"));
        elsewhere.MoveCardsToLocation(elsewhere.GetDSStartingLocation(), elsewhere.GetDSCard("oberk"));
        elsewhere.SkipToPhase(Phase.CONTROL);
        assertTrue(elsewhere.AwaitingDSControlPhaseActions());
        assertFalse(elsewhere.DSCardActionAvailable(elsewhere.GetDSCard("oberk")));
    }
}
