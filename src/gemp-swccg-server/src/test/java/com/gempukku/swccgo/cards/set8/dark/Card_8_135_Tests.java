package com.gempukku.swccgo.cards.set8.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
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

/** Always Thinking With Your Stomach */
public class Card_8_135_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("one", "1_28"); // Rebel Trooper
                    put("two", "1_28"); // Rebel Trooper
                    put("speeder", "3_69"); // Snowspeeder
                }},
                new HashMap<>() {{
                    put("card", "8_135"); // Always Thinking With Your Stomach
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void AlwaysThinkingWithYourStomachStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Always Thinking With Your Stomach", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.ENDOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Opponent Force drains with two characters at Marketplace (or at Chasm Walkway, which is not an exterior planet site). */
    private VirtualTableScenario GetForceDrain(boolean exterior, boolean vehicle) {
        var scn = GetScenario();
        scn.StartGame();
        var site = exterior ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("one"), scn.GetLSCard("two"));
        if (vehicle) scn.MoveCardsToLocation(site, scn.GetLSCard("speeder"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(site);
        return scn;
    }

    private boolean IsOffered(VirtualTableScenario scn) {
        for (int i = 0; i < 20 && scn.GetCurrentDecision().getText().contains("esponses"); i++) {
            if (scn.DSDecisionAvailable("esponses") && scn.DSCardPlayAvailable(scn.GetDSCard("card"), "Cancel Force drain")) return true;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }
    @Test
    public void AlwaysThinkingWithYourStomachCancelsForceDrainAndMakesChosenCharacterMissingWhenDestinyExceedsNumberOfCharacters() {
        var scn = GetForceDrain(true, false);
        scn.PrepareDSDestiny(3);
        int lost = scn.GetDSLostPileCount();
        assertTrue(IsOffered(scn));
        scn.DSPlayCard(scn.GetDSCard("card"), "Cancel Force drain");
        scn.PassAllResponses();
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetLSCard("one"), scn.GetLSCard("two")));
        scn.DSChooseCard(scn.GetLSCard("two"));
        scn.PassAllResponses();
        assertTrue(scn.GetLSCard("two").isMissing());
        assertFalse(scn.GetLSCard("one").isMissing());
        assertFalse(scn.IsActiveForceDrain());
        assertEquals(lost + 1, scn.GetDSLostPileCount());
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("card"));
    }
    @Test
    public void AlwaysThinkingWithYourStomachOnlyCancelsForceDrainWhenDestinyEqualsNumberOfCharacters() {
        var scn = GetForceDrain(true, false);
        scn.PrepareDSDestiny(2);
        assertTrue(IsOffered(scn));
        scn.DSPlayCard(scn.GetDSCard("card"), "Cancel Force drain");
        scn.PassAllResponses();
        assertFalse(scn.IsActiveForceDrain());
        assertFalse(scn.GetLSCard("one").isMissing());
        assertFalse(scn.GetLSCard("two").isMissing());
    }
    @Test
    public void AlwaysThinkingWithYourStomachMayNotBePlayedWhereOpponentHasVehicleOrAtInteriorSite() {
        assertFalse(IsOffered(GetForceDrain(true, true)));
        assertFalse(IsOffered(GetForceDrain(false, false)));
    }
}
