package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1_195_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("han", "1_11");
                    put("rifle1", "1_153");
                    put("rifle2", "1_153");
                    put("binoculars", "1_35");
                }},
                new HashMap<>() {{
                    put("sisters", "1_195");
                }}
        );
    }

    @Test
    public void TonnikaSistersStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("sisters").getBlueprint();

        assertEquals("Tonnika Sisters", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SPY);
            add(Keyword.THIEF);
            add(Keyword.FEMALE);
        }});
    }

    @Test
    public void TonnikaSistersStealOrDestroyWeaponsWithADestinyOfTwo() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var han = scn.GetLSCard("han");
        var rifle1 = scn.GetLSCard("rifle1");
        var rifle2 = scn.GetLSCard("rifle2");
        var binoculars = scn.GetLSCard("binoculars");
        var sisters = scn.GetDSCard("sisters");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, sisters, luke, han);
        scn.AttachCardsTo(luke, rifle1);
        scn.AttachCardsTo(han, rifle2, binoculars);
        scn.DSActivateForceCheat(8);
        scn.SkipToPhase(Phase.CONTROL);
        int force = scn.GetDSForcePileCount();

        scn.PrepareDSDestiny(5);
        scn.PrepareDSDestiny(2);
        scn.DSUseCardAction(sisters);
        scn.PassAllResponses();
        assertEquals(force - 2, scn.GetDSForcePileCount());
        scn.DSChoose("weapons");
        scn.PassAllResponses();
        scn.DSChooseCards(rifle1, rifle2);
        scn.DSChooseCard(rifle1);
        scn.DSChoose("Steal");
        scn.PassAllResponses();
        scn.DSChoose("lost");
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(sisters, rifle1));
        assertInZone(Zone.TOP_OF_LOST_PILE, rifle2);
        assertTrue(scn.IsAttachedTo(han, binoculars));
    }

    @Test
    public void TonnikaSistersDestinyOfTwoMayBeTheSecondDraw() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var han = scn.GetLSCard("han");
        var rifle1 = scn.GetLSCard("rifle1");
        var rifle2 = scn.GetLSCard("rifle2");
        var binoculars = scn.GetLSCard("binoculars");
        var sisters = scn.GetDSCard("sisters");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, sisters, luke, han);
        scn.AttachCardsTo(luke, rifle1);
        scn.AttachCardsTo(han, rifle2, binoculars);
        scn.DSActivateForceCheat(8);
        scn.SkipToPhase(Phase.CONTROL);
        int force = scn.GetDSForcePileCount();

        scn.PrepareDSDestiny(2);
        scn.PrepareDSDestiny(5);
        scn.DSUseCardAction(sisters);
        scn.PassAllResponses();
        scn.DSChoose("devices");
        scn.PassAllResponses();
        scn.DSChoose("Steal");
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(sisters, binoculars));
        assertTrue(scn.IsAttachedTo(luke, rifle1));
    }

    @Test
    public void TonnikaSistersDoNothingWithoutADestinyOfTwo() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var han = scn.GetLSCard("han");
        var rifle1 = scn.GetLSCard("rifle1");
        var rifle2 = scn.GetLSCard("rifle2");
        var binoculars = scn.GetLSCard("binoculars");
        var sisters = scn.GetDSCard("sisters");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, sisters, luke, han);
        scn.AttachCardsTo(luke, rifle1);
        scn.AttachCardsTo(han, rifle2, binoculars);
        scn.DSActivateForceCheat(8);
        scn.SkipToPhase(Phase.CONTROL);
        int force = scn.GetDSForcePileCount();

        scn.PrepareDSDestiny(1);
        scn.PrepareDSDestiny(3);
        scn.DSUseCardAction(sisters);
        scn.PassAllResponses();
        assertEquals(force - 2, scn.GetDSForcePileCount());
        assertTrue(scn.IsAttachedTo(luke, rifle1));
        assertTrue(scn.IsAttachedTo(han, rifle2));
        assertTrue(scn.AwaitingLSControlPhaseActions());
    }

    @Test
    public void TonnikaSistersMayTryTwiceDuringEachOfYourControlPhases() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var han = scn.GetLSCard("han");
        var rifle1 = scn.GetLSCard("rifle1");
        var rifle2 = scn.GetLSCard("rifle2");
        var binoculars = scn.GetLSCard("binoculars");
        var sisters = scn.GetDSCard("sisters");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, sisters, luke, han);
        scn.AttachCardsTo(luke, rifle1);
        scn.AttachCardsTo(han, rifle2, binoculars);
        scn.DSActivateForceCheat(8);
        scn.SkipToPhase(Phase.CONTROL);
        int force = scn.GetDSForcePileCount();

        scn.PrepareDSDestiny(1);
        scn.PrepareDSDestiny(3);
        scn.DSUseCardAction(sisters);
        scn.PassAllResponses();
        scn.LSPass();
        scn.PrepareDSDestiny(1);
        scn.PrepareDSDestiny(3);
        scn.DSUseCardAction(sisters);
        scn.PassAllResponses();
        assertEquals(force - 4, scn.GetDSForcePileCount());
        scn.LSPass();
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardActionAvailable(sisters));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(sisters));
    }
}
