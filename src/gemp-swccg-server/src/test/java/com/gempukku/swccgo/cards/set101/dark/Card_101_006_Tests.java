package com.gempukku.swccgo.cards.set101.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;

public class Card_101_006_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("obsession", "101_6");
                    put("vader", "1_168");
                    put("dining", "5_168");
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
    public void VadersObsessionStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("obsession").getBlueprint();

        assertEquals("Vader's Obsession", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE_INTRO_TWO_PLAYER, card.getExpansionSet());
        assertEquals(Rarity.PM, card.getRarity());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void VadersObsessionDuelsLukeAndLoserLosesDifferenceAndCharacter() {
        var scn = GetScenario();
        var obsession = scn.GetDSCard("obsession");
        var vader = scn.GetDSCard("vader");
        var dining = scn.GetDSCard("dining");
        var luke = scn.GetLSCard("luke");
        var walkway = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(dining);
        scn.MoveCardsToLocation(walkway, luke);
        scn.MoveCardsToLocation(dining, vader);
        scn.MoveCardsToDSHand(obsession);
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSFiller(1), scn.GetDSFiller(2), scn.GetDSFiller(3), scn.GetDSFiller(4), scn.GetDSFiller(5), scn.GetDSFiller(6));
        scn.SkipToDSTurn(Phase.MOVE);
        scn.DSMoveCard(vader, walkway);
        scn.PassForceUseResponses();
        scn.PassResponses("MOVING");
        scn.LSPass();
        //Vader 6 + 2 + 2 = 10, Luke 3 + 3 + 1 = 7: a difference of 3
        scn.PrepareDSDestiny(2);
        scn.PrepareDSDestiny(2);
        scn.PrepareLSDestiny(3);
        scn.PrepareLSDestiny(1);
        scn.DSPlayCard(obsession);
        scn.DSChooseCard(luke);
        scn.DSChooseCard(vader);
        scn.PassAllResponses();
        scn.PassAllResponses();
        int lost = scn.GetLSLostPileCount();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        //the interrupt itself went to the Lost Pile after the retrieval
        assertEquals(6 - 3 + 1, scn.GetDSLostPileCount());
        assertEquals(lost + 3 + 1, scn.GetLSLostPileCount());
        assertInZone(Zone.LOST_PILE, luke);
        assertAtLocation(walkway, vader);
    }
}
