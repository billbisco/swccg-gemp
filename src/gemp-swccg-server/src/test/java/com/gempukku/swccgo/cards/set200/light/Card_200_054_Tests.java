package com.gempukku.swccgo.cards.set200.light;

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

public class Card_200_054_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "200_54");
                    put("luke", "1_19");
                    put("lost", "1_17");
                    put("pistol", "5_90");
                }},
                new HashMap<>() {{
                    put("foe", "1_194");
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
    public void JediLevitationStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Jedi Levitation", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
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
            add(Icon.DAGOBAH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** The given card is drawn for battle destiny, with a destiny 5 card below it, until the interrupt can be played. */
    private VirtualTableScenario Draw(boolean character) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("foe"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.PrepareLSDestiny(5);
        if (character)
            scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("lost"));
        else
            scn.PrepareLSDestiny(3);
        scn.PassWeaponsSegmentActions();
        scn.PassResponses("BEFORE_BATTLE_DESTINY_DRAWS");
        scn.LSChooseYes();
        for (int i = 0; i < 10 && scn.GetCurrentDecision().getText().contains("ptional response") && !(scn.GetDecidingPlayer().equals(scn.LS) && scn.LSAnyActionsAvailable()); ++i)
            scn.PlayerPass(scn.GetDecidingPlayer());
        return scn;
    }

    @Test
    public void JediLevitationUsedTakesCharacterJustDrawnForDestinyIntoHand() {
        var scn = Draw(true);
        scn.LSPlayCard(scn.GetLSCard("card"), "into hand");
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("lost"));
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetLSCard("card"));
    }

    @Test
    public void JediLevitationUsedCancelsAndRedrawsThatDestiny() {
        var scn = Draw(true);
        scn.LSPlayCard(scn.GetLSCard("card"), "ancel");
        scn.PassAllResponses();
        assertEquals(5, scn.GetLSTotalDestiny());
    }

    @Test
    public void JediLevitationUsedRequiresCharacterDrawn() {
        var scn = Draw(false);
        assertInHand(scn.GetLSCard("card"));
        assertFalse(scn.GetDecidingPlayer().equals(scn.LS) && scn.LSAnyActionsAvailable() && scn.LSCardPlayAvailable(scn.GetLSCard("card")));
    }

    @Test
    public void JediLevitationLostTakesCharacterIntoHandFromLostPileForFourForce() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.EnsureLSForcePile(4);
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("lost"), scn.GetLSCard("pistol"));
        scn.SkipToLSTurn(Phase.CONTROL);
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertEquals(1, scn.LSGetSelectableCount());
        scn.LSChooseCard(scn.GetLSCard("lost"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("lost"));
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("card"));
        assertEquals(force - 4, scn.GetLSForcePileCount());
    }
}
