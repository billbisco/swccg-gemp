package com.gempukku.swccgo.cards.set1220.dark;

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

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1220_060_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("corridor", "5_82");
                }},
                new HashMap<>() {{
                    put("hes", "1220_60");
                    put("boba", "5_91");
                }},
                10, 10,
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
    public void HesAllYoursBountyHunterStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("hes").getBlueprint();

        assertEquals("He's All Yours, Bounty Hunter", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.INTERRUPT);
            add(Icon.LEGACY_BLOCK_2);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_2, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void HesAllYoursBountyHunterGrantsTwoAdditionalMovesToEscortingBountyHunter() {
        var scn = GetScenario();
        var hes = scn.GetDSCard("hes");
        var boba = scn.GetDSCard("boba");
        var luke = scn.GetLSCard("luke");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, boba, luke);
        scn.CaptureCardWith(boba, luke);
        scn.MoveCardsToDSHand(hes);
        scn.SkipToDSTurn(Phase.MOVE);
        assertTrue(scn.DSCardPlayAvailable(hes, "Grant two additional moves"));
        scn.DSPlayCard(hes, "Grant two additional moves");
        scn.DSChooseCard(scn.GetDSCard("boba"));
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, hes);
        assertTrue(scn.game().getModifiersQuerying().hasUnusedGrantedAdditionalMoves(scn.gameState(), boba));
    }

    @Test
    public void HesAllYoursGrantedMovesAreNotConsumedByTheRegularLandspeedMove() {
        // Engine check: a landspeed move records the regular move once, so the two granted moves stay available
        // for a second and third move, and a fourth move is not allowed.
        var scn = GetScenario();
        var hes = scn.GetDSCard("hes");
        var boba = scn.GetDSCard("boba");
        var luke = scn.GetLSCard("luke");
        var from = scn.GetLSStartingLocation();
        var to = scn.GetLSCard("corridor");

        scn.StartGame();
        scn.MoveLocationToTable(to);
        scn.MoveCardsToLocation(from, boba, luke);
        scn.CaptureCardWith(boba, luke);
        scn.MoveCardsToDSHand(hes);
        scn.DSActivateForceCheat(4);
        scn.SkipToDSTurn(Phase.MOVE);
        scn.DSPlayCard(hes, "Grant two additional moves");
        scn.DSChooseCard(scn.GetDSCard("boba"));
        scn.PassAllResponses();
        scn.LSPass();

        scn.DSMoveCard(boba, to);
        scn.PassAllResponses();
        scn.LSPass();
        assertEquals(to, boba.getAtLocation());
        assertEquals(0, scn.game().getModifiersQuerying().getGrantedAdditionalMovesUsedThisTurn(boba));

        scn.DSMoveCard(boba, from);
        scn.PassAllResponses();
        scn.LSPass();
        assertEquals(from, boba.getAtLocation());
        assertEquals(1, scn.game().getModifiersQuerying().getGrantedAdditionalMovesUsedThisTurn(boba));

        scn.DSMoveCard(boba, to);
        scn.PassAllResponses();
        scn.LSPass();
        assertEquals(to, boba.getAtLocation());
        assertEquals(2, scn.game().getModifiersQuerying().getGrantedAdditionalMovesUsedThisTurn(boba));
        assertFalse(scn.DSCardActionAvailable(boba, "Move"));
    }
}
