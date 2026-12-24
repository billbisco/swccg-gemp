package com.gempukku.swccgo.cards.set11.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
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
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_11_069_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("engage", "4_30");
                    put("scramble", "4_37");
                    put("areas", "9_40");
                    put("alter", "1_71");
                    put("obi", "1_21");
                    put("tatooine", "1_127");
                    put("corvette", "1_140");
                }},
                new HashMap<>() {{
                    put("fanfare", "11_69");
                    put("immediate", "3_108");
                    put("normal", "7_238");
                    put("vader", "1_168");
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
    public void FanfareStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("fanfare").getBlueprint();

        assertEquals("Fanfare", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.TATOOINE, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EPISODE_I);
            add(Icon.TATOOINE);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void FanfareDeploysOnTableAndIsImmuneToAlter() {
        var scn = GetScenario();
        var fanfare = scn.GetDSCard("fanfare");
        scn.StartGame();
        scn.MoveCardsToDSHand(fanfare);
        scn.MoveCardsToLSHand(scn.GetLSCard("alter"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("obi"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(fanfare);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, fanfare);
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("alter")));
    }

    /** The card on table; Light Side deploys the Effect for free of any other obstacle. */
    private VirtualTableScenario DeployOpponentsEffect(String effect, boolean fanfare) {
        var scn = GetScenario();
        scn.StartGame();
        if (fanfare)
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("fanfare"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        scn.MoveCardsToLSHand(scn.GetLSCard(effect));
        scn.EnsureLSForcePile(4);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard(effect));
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void FanfareCancelsOrderToEngageAndScramble() {
        for (String effect : new String[]{"engage", "scramble"}) {
            assertInZone(Zone.TOP_OF_LOST_PILE, DeployOpponentsEffect(effect, true).GetLSCard(effect));
            assertInZone(Zone.SIDE_OF_TABLE, DeployOpponentsEffect(effect, false).GetLSCard(effect));
        }
    }

    @Test
    public void FanfareCancelsOrderToEngageAndScrambleAlreadyOnTable() {
        for (String effect : new String[]{"engage", "scramble"}) {
            var scn = DeployOpponentsEffect(effect, false);
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("fanfare"));
            scn.SkipToPhase(Phase.BATTLE);
            scn.PassAllResponses();
            assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard(effect));
        }
    }

    @Test
    public void FanfareTakesImmediateEffectIntoHandOncePerGame() {
        var scn = GetScenario();
        var fanfare = scn.GetDSCard("fanfare");
        var immediate = scn.GetDSCard("immediate");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(fanfare);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(immediate, scn.GetDSCard("normal"));
        scn.DSUseCardAction(fanfare, "Take Immediate Effect");
        assertEquals(1, scn.DSGetSelectableCount());
        scn.DSChooseCard(immediate);
        scn.PassAllResponses();
        assertInHand(immediate);
        scn.SkipToDSTurn(Phase.CONTROL);
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardActionAvailable(fanfare));
    }

    @Test
    public void FanfareSuspendsStagingAreasWhileOpponentOccupiesNoBattlegroundSystem() {
        for (boolean occupied : new boolean[]{false, true}) {
            var scn = GetScenario();
            var areas = scn.GetLSCard("areas");
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
            scn.MoveCardsToLSSideOfTable(areas);
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("fanfare"));
            if (occupied)
                scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("corvette"));
            scn.SkipToPhase(Phase.CONTROL);
            assertEquals(!occupied, areas.isSuspended());
        }
    }
}
