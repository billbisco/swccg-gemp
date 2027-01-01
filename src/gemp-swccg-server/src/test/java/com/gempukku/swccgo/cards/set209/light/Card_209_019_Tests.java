package com.gempukku.swccgo.cards.set209.light;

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
import static org.junit.Assert.assertTrue;

public class Card_209_019_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "209_19");
                    put("rebel", "1_28");
                    put("effect", "1_55");
                    put("xwing", "1_146");
                    put("obi", "1_21");
                }},
                new HashMap<>() {{
                    put("concentration", "4_118");
                    put("reserves", "7_242");
                    put("tk", "1_194");
                    put("vader", "1_168");
                    put("limited", "1_255");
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
    public void EffectiveRepairsStarshipLevitationStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Effective Repairs & Starship Levitation", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.SET_9, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.VIRTUAL_SET_9);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void EffectiveRepairsAndStarshipLevitationCancelsBrokenConcentration() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToSideOfTable(scn.GetDSCard("concentration"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(scn.GetLSCard("card"));
        scn.LSChooseCard(scn.GetDSCard("concentration"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("concentration"));
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetLSCard("card"));
    }

    @Test
    public void EffectiveRepairsAndStarshipLevitationPlacesCardJustStackedOnStrategicReservesInLostPile() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToSideOfTable(scn.GetDSCard("reserves"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("rebel"));
        scn.MoveCardsToDSHand(scn.GetDSCard("tk"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(scn.GetDSStartingLocation());
        scn.DSUseCardAction(scn.GetDSCard("reserves"));
        scn.LSPlayCard(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("tk"));
    }

    @Test
    public void EffectiveRepairsAndStarshipLevitationTakesStarshipJustDrawnForDestinyIntoHand() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("obi"), scn.GetDSCard("tk"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.PrepareLSDestiny(5);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("xwing"));
        scn.PassWeaponsSegmentActions();
        scn.PassResponses("BEFORE_BATTLE_DESTINY_DRAWS");
        scn.LSChooseYes();
        for (int i = 0; i < 10 && scn.GetCurrentDecision().getText().contains("ptional response") && !(scn.GetDecidingPlayer().equals(scn.LS) && scn.LSAnyActionsAvailable()); ++i)
            scn.PlayerPass(scn.GetDecidingPlayer());
        scn.LSPlayCard(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("xwing"));
    }

    @Test
    public void EffectiveRepairsAndStarshipLevitationRetrievesEffectOrStarshipIntoHandForThreeForce() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.EnsureLSForcePile(5);
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("effect"), scn.GetLSCard("xwing"), scn.GetLSCard("rebel"));
        scn.SkipToLSTurn(Phase.CONTROL);
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertEquals(force - 3, scn.GetLSForcePileCount());
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetLSCard("effect"), scn.GetLSCard("xwing")));
        assertEquals(2, scn.LSGetSelectableCount());
        scn.LSChooseCard(scn.GetLSCard("xwing"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("xwing"));
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("card"));
    }
}
