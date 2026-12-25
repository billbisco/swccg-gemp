package com.gempukku.swccgo.cards.set200.dark;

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
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_200_123_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("foe", "1_28");
                }},
                new HashMap<>() {{
                    put("card", "200_123");
                    put("vader", "1_168");
                    put("lost", "5_91");
                    put("saber", "1_324");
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
    public void SithFuryStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Sith Fury", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_0, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.VIRTUAL_SET_0);
            add(Icon.TATOOINE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** The given card is drawn for battle destiny, with a destiny 5 card below it, until the interrupt can be played. */
    private VirtualTableScenario Draw(boolean character) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetLSCard("foe"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.PrepareDSDestiny(5);
        if (character)
            scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("lost"));
        else
            scn.PrepareDSDestiny(3);
        scn.PassWeaponsSegmentActions();
        scn.PassResponses("BEFORE_BATTLE_DESTINY_DRAWS");
        scn.DSChooseYes();
        for (int i = 0; i < 10 && scn.GetCurrentDecision().getText().contains("ptional response") && !(scn.GetDecidingPlayer().equals(scn.DS) && scn.DSAnyActionsAvailable()); ++i)
            scn.PlayerPass(scn.GetDecidingPlayer());
        return scn;
    }

    @Test
    public void SithFuryUsedTakesCharacterJustDrawnForDestinyIntoHand() {
        var scn = Draw(true);
        scn.DSPlayCard(scn.GetDSCard("card"), "into hand");
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("lost"));
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetDSCard("card"));
    }

    @Test
    public void SithFuryUsedCancelsAndRedrawsThatDestiny() {
        var scn = Draw(true);
        scn.DSPlayCard(scn.GetDSCard("card"), "ancel");
        scn.PassAllResponses();
        assertEquals(5 + 1, scn.GetDSTotalDestiny());
    }

    @Test
    public void SithFuryUsedRequiresCharacterDrawn() {
        var scn = Draw(false);
        assertInHand(scn.GetDSCard("card"));
        assertFalse(scn.GetDecidingPlayer().equals(scn.DS) && scn.DSAnyActionsAvailable() && scn.DSCardPlayAvailable(scn.GetDSCard("card")));
    }

    @Test
    public void SithFuryLostTakesCharacterIntoHandFromLostPileForFourForce() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.EnsureDSForcePile(4);
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("lost"), scn.GetDSCard("saber"));
        scn.SkipToPhase(Phase.CONTROL);
        int force = scn.GetDSForcePileCount();
        scn.DSPlayCard(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertEquals(1, scn.DSGetSelectableCount());
        scn.DSChooseCard(scn.GetDSCard("lost"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("lost"));
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("card"));
        assertEquals(force - 4, scn.GetDSForcePileCount());
    }
}
