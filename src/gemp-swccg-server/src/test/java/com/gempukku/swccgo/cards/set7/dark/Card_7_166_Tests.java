package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Barquin D'an */
public class Card_7_166_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("card", "7_166"); // Barquin D'an
                    put("fett", "1_168"); // Darth Vader
                    put("bounty", "5_99"); // Lando Calrissian
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void BarquinDanStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Barquin D'an", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.MUSICIAN);
            add(Keyword.GAMBLER);
        }});
        assertEquals(Species.BITH, card.getSpecies());
    }

    /** Each player draws two destiny for the wager: Dark Side 3 and 3 (plus 1 for Barquin), Light Side the given values. */
    private VirtualTableScenario Wager(int lightFirst, int lightSecond, boolean lando) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        if (lando)
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("bounty"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("fett"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSFiller(1));
        scn.PrepareDSDestiny(3);
        scn.PrepareDSDestiny(3);
        scn.PrepareLSDestiny(lightSecond);
        scn.PrepareLSDestiny(lightFirst);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("card"), "wager");
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetDSForcePileCount());
        return scn;
    }

    @Test
    public void BarquinDanAddsOneToYourTotalForEachOfYourGamblersAndWinnerMayRetrieveOneForce() {
        //test1: 3 + 3 + 1 beats 6; test2: once per control phase
        var scn = Wager(3, 3, false);
        scn.DSExpectDecision("retrieve");
        scn.DSChooseYes();
        scn.PassAllResponses();
        assertEquals(0, scn.GetDSLostPileCount()); //test1
        assertEquals(1, scn.GetLSLostPileCount());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card"))); //test2
    }

    @Test
    public void BarquinDanWagerMayBeWonByOpponentOrDeclinedByWinnerOrTied() {
        //test1: 7 loses to 8; test2: 7 ties 7; test3: a second gambler makes it 8 against 7, and the winner declines
        var scn = Wager(4, 4, false);
        scn.LSExpectDecision("retrieve");
        scn.LSChooseYes();
        scn.PassAllResponses();
        assertEquals(0, scn.GetLSLostPileCount()); //test1
        assertEquals(1, scn.GetDSLostPileCount());
        scn = Wager(4, 3, false);
        assertTrue(scn.AwaitingLSControlPhaseActions()); //test2
        assertEquals(1, scn.GetLSLostPileCount());
        assertEquals(1, scn.GetDSLostPileCount());
        scn = Wager(4, 3, true);
        scn.DSExpectDecision("retrieve");
        scn.DSChooseNo();
        scn.PassAllResponses();
        assertEquals(1, scn.GetDSLostPileCount()); //test3
    }
}
