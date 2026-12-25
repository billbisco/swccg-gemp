package com.gempukku.swccgo.cards.set215.light;

import com.gempukku.swccgo.common.*;
import org.junit.Test;

import java.time.LocalDate;
import java.util.List;

import static com.gempukku.swccgo.cards.textstates.ModernTextStateSupport.*;
import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Older Players Committee texts of 215_11 against the current card. */
public class Card_215_011_TextStates_Tests {
    @Test
    public void HanSoloOptimisticGeneralPrintedTextStateInfoAndStats() {
        var scn = unstarted(cards("card", "215_11o"), cards());
        var card = scn.GetLSCard("card").getBlueprint();
        assertTextState(card, "215_11", "Printed", LocalDate.of(2021, 6, 22),
                "May be targeted instead of a Resistance character by I Want That Map. [Pilot] 3. [Endor] scouts are destiny +1. Cancels Kylo's game text here. During battle with Chewie or [Endor] Leia, may add one destiny to total power.");
        assertEquals(1, card.getDestiny(), 0.01);
        assertEquals(4, card.getDeployCost(), 0.01);
        assertEquals(4, card.getPower(), 0.01);
        assertEquals(3, card.getAbility(), 0.01);
        assertEquals(6, card.getForfeit(), 0.01);
        scn.BlueprintIconCheck(card, List.of(Icon.REBEL, Icon.WARRIOR, Icon.PILOT, Icon.ENDOR, Icon.VIRTUAL_SET_15));
    }

    @Test
    public void HanSoloOptimisticGeneralFirstErrataTextStateInfoAndStats() {
        var scn = unstarted(cards("card", "215_11o1"), cards());
        var card = scn.GetLSCard("card").getBlueprint();
        assertTextState(card, "215_11", "PC-E1", LocalDate.of(2021, 11, 27),
                "May be targeted instead of a Resistance character by I Want That Map. [Pilot] 3. Your [Endor] scouts are destiny +1. Cancels Kylo's game text here. During battle with Chewie or [Endor] Leia, may add one destiny to total power.");
        assertEquals(1, card.getDestiny(), 0.01);
        assertEquals(4, card.getDeployCost(), 0.01);
        assertEquals(4, card.getPower(), 0.01);
        assertEquals(3, card.getAbility(), 0.01);
        assertEquals(6, card.getForfeit(), 0.01);
        scn.BlueprintIconCheck(card, List.of(Icon.REBEL, Icon.WARRIOR, Icon.PILOT, Icon.ENDOR, Icon.VIRTUAL_SET_15));
    }

    @Test
    public void HanSoloOptimisticGeneralSecondErrataTextStateInfoAndStats() {
        var scn = unstarted(cards("card", "215_11o2"), cards());
        var card = scn.GetLSCard("card").getBlueprint();
        assertTextState(card, "215_11", "PC-E2", LocalDate.of(2022, 6, 29),
                "[Pilot] 3. Cancels Kylo's game text here. When deployed, may reveal the top two cards of your Reserve Deck; take one into hand. During battle with Chewie or [Endor] Leia, may add one destiny to total power.");
        assertEquals(1, card.getDestiny(), 0.01);
        assertEquals(4, card.getDeployCost(), 0.01);
        assertEquals(4, card.getPower(), 0.01);
        assertEquals(3, card.getAbility(), 0.01);
        assertEquals(6, card.getForfeit(), 0.01);
        scn.BlueprintIconCheck(card, List.of(Icon.REBEL, Icon.WARRIOR, Icon.PILOT, Icon.ENDOR, Icon.VIRTUAL_SET_15));
    }

    @Test
    public void HanSoloOptimisticGeneralOlderTextsScoutDestiny() {
        //printed: scouts of both players; PC-E1: only yours; later texts: none
        for (String id : new String[]{"215_11o", "215_11o1", "215_11o2", "215_11"}) {
            var scn = started(cards("han", id, "solo", "200_13", "trooper", "1_28"), cards("oberk", "221_16"));
            float yours = scn.GetLSCard("solo").getBlueprint().getDestiny();
            float theirs = scn.GetDSCard("oberk").getBlueprint().getDestiny();
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("han"));
            var modifiers = scn.game().getModifiersQuerying();
            assertEquals(yours + (id.equals("215_11o") || id.equals("215_11o1") ? 1 : 0), modifiers.getDestiny(scn.gameState(), scn.GetLSCard("solo")), 0.01);
            assertEquals(theirs + (id.equals("215_11o") ? 1 : 0), modifiers.getDestiny(scn.gameState(), scn.GetDSCard("oberk")), 0.01);
        }
    }

    @Test
    public void HanSoloOptimisticGeneralFirstTwoTextsDoNotRevealCardsWhenDeployed() {
        for (String id : new String[]{"215_11o", "215_11o1", "215_11o2", "215_11"}) {
            var scn = started(cards("han", id), cards());
            var han = scn.GetLSCard("han");
            scn.MoveCardsToHand(han);
            ready(scn, LS, 6, Phase.DEPLOY);
            scn.LSDeployCard(han);
            choose(scn, LS, scn.GetLSStartingLocation());
            boolean reveals = id.equals("215_11o2") || id.equals("215_11");
            assertEquals(reveals, offeredUntil(scn, LS, han, "Reveal", () -> scn.LSDecisionAvailable("Choose Deploy action") || scn.DSDecisionAvailable("Choose Deploy action")));
        }
    }

    @Test
    public void HanSoloOptimisticGeneralOlderTextsDrawNoBattleDestinyWithAbilityThreeAlone() {
        for (String id : new String[]{"215_11o", "215_11o1", "215_11o2", "215_11"}) {
            var scn = started(cards("han", id), cards("trooper", "1_194"));
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("han"), scn.GetDSCard("trooper"));
            battle(scn, LS, scn.GetDSStartingLocation());
            scn.SkipToPowerSegment();
            assertEquals(id.equals("215_11") ? 1 : 0, scn.GetLSBattleDestinyCount());
        }
    }

    @Test
    public void HanSoloOptimisticGeneralFirstTwoTextsMayBeTheResistanceAgent() {
        for (String id : new String[]{"215_11o", "215_11o1", "215_11o2"}) {
            var scn = started(cards("han", id), cards());
            assertEquals(!id.equals("215_11o2"), scn.game().getModifiersQuerying().mayBeRevealedAsResistanceAgent(scn.gameState(), scn.GetLSCard("han")));
        }
    }
}
