package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_7_236_Tests {
    /** The printing under test; other printings that play the same run these tests too. */
    protected String CardId() {
        return "7_236";
    }

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                    put("cruiser", "9_74");
                }},
                new HashMap<>() {{
                    put("card", CardId());
                    put("vader", "1_168");
                    put("tie", "1_304");
                    put("interceptor", "9_175");
                    put("isd", "1_302");
                    put("kessel", "1_288");
                }},
                60, 60,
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
    public void PrideOfTheEmpireStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Pride Of The Empire", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(CardId().equals("7_236o") ? Uniqueness.UNRESTRICTED : Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        assertEquals(CardSubtype.IMMEDIATE, card.getCardSubtype());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(Rarity.C, card.getRarity());
    }

    private void loseXwingTo(VirtualTableScenario scn, PhysicalCardImpl starfighter) {
        var kessel = scn.GetDSCard("kessel");
        var isd = scn.GetDSCard("isd");
        var xwing = scn.GetLSCard("xwing");
        var card = scn.GetDSCard("card");
        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, starfighter, isd, xwing);
        scn.MoveCardsToDSHand(card);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(kessel);
        scn.SkipToDamageSegment(false);
        scn.LSChooseCard(xwing);
    }

    @Test
    public void PrideOfTheEmpireDeploysOnParticipatingStarfighterAndDrainsTwoIfTieLn() {
        var scn = GetScenario();
        var tie = scn.GetDSCard("tie");
        var card = scn.GetDSCard("card");
        var isd = scn.GetDSCard("isd");

        loseXwingTo(scn, tie);
        int power = scn.GetPower(tie);
        scn.DSPlayCard(card);
        assertFalse(scn.DSHasCardChoiceAvailable(isd));
        scn.DSChooseCard(tie);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(tie, card));
        assertEquals(power + 2, scn.GetPower(tie));
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSPass();
        int lost = scn.GetLSLostPileCount();
        scn.DSUseCardAction(card, "lose 2 Force");
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        assertEquals(lost + 2, scn.GetLSLostPileCount());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(card));
    }

    @Test
    public void PrideOfTheEmpireCostsOneForceOnAnotherStarfighterAtEndOfOpponentsMovePhase() {
        var scn = GetScenario();
        var interceptor = scn.GetDSCard("interceptor");
        var card = scn.GetDSCard("card");

        loseXwingTo(scn, interceptor);
        scn.DSPlayCard(card);
        scn.DSChooseCard(interceptor);
        scn.PassAllResponses();
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.SkipToLSTurn(Phase.MOVE);
        int lost = scn.GetLSLostPileCount();
        scn.PassMoveActions();
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        assertEquals(lost + 1, scn.GetLSLostPileCount());
    }

    @Test
    public void PrideOfTheEmpireMayNotDeployWhenYouLostTheBattle() {
        var scn = GetScenario();
        var kessel = scn.GetDSCard("kessel");
        var tie = scn.GetDSCard("tie");
        var interceptor = scn.GetDSCard("interceptor");
        var cruiser = scn.GetLSCard("cruiser");
        var xwing = scn.GetLSCard("xwing");
        var vader = scn.GetDSCard("vader");
        var card = scn.GetDSCard("card");

        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, tie, interceptor, cruiser, xwing);
        scn.BoardAsPilot(interceptor, vader);
        scn.MoveCardsToDSHand(card);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(kessel);
        scn.PrepareDSDestiny(3);
        scn.SkipToDamageSegment(true);
        scn.LSChooseCard(xwing);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, xwing);
        assertInHand(card);
    }
}
