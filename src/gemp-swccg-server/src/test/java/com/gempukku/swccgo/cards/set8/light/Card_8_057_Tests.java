package com.gempukku.swccgo.cards.set8.light;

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

/** Lost In The Wilderness */
public class Card_8_057_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "8_57"); // Lost In The Wilderness
                }},
                new HashMap<>() {{
                    put("one", "1_194"); // Stormtrooper
                    put("two", "1_194"); // Stormtrooper
                    put("speeder", "3_156"); // Blizzard Scout 1
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void LostInTheWildernessStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Lost In The Wilderness", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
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
        scn.MoveCardsToLocation(site, scn.GetDSCard("one"), scn.GetDSCard("two"));
        if (vehicle) scn.MoveCardsToLocation(site, scn.GetDSCard("speeder"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(site);
        return scn;
    }

    private boolean IsOffered(VirtualTableScenario scn) {
        for (int i = 0; i < 20 && scn.GetCurrentDecision().getText().contains("esponses"); i++) {
            if (scn.LSDecisionAvailable("esponses") && scn.LSCardPlayAvailable(scn.GetLSCard("card"), "Cancel Force drain")) return true;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }
    @Test
    public void LostInTheWildernessCancelsForceDrainAndMakesChosenCharacterMissingWhenDestinyExceedsNumberOfCharacters() {
        var scn = GetForceDrain(true, false);
        scn.PrepareLSDestiny(3);
        int lost = scn.GetLSLostPileCount();
        assertTrue(IsOffered(scn));
        scn.LSPlayCard(scn.GetLSCard("card"), "Cancel Force drain");
        scn.PassAllResponses();
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetDSCard("one"), scn.GetDSCard("two")));
        scn.LSChooseCard(scn.GetDSCard("two"));
        scn.PassAllResponses();
        assertTrue(scn.GetDSCard("two").isMissing());
        assertFalse(scn.GetDSCard("one").isMissing());
        assertFalse(scn.IsActiveForceDrain());
        assertEquals(lost + 1, scn.GetLSLostPileCount());
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("card"));
    }
    @Test
    public void LostInTheWildernessOnlyCancelsForceDrainWhenDestinyEqualsNumberOfCharacters() {
        var scn = GetForceDrain(true, false);
        scn.PrepareLSDestiny(2);
        assertTrue(IsOffered(scn));
        scn.LSPlayCard(scn.GetLSCard("card"), "Cancel Force drain");
        scn.PassAllResponses();
        assertFalse(scn.IsActiveForceDrain());
        assertFalse(scn.GetDSCard("one").isMissing());
        assertFalse(scn.GetDSCard("two").isMissing());
    }
    @Test
    public void LostInTheWildernessMayNotBePlayedWhereOpponentHasVehicleOrAtInteriorSite() {
        assertFalse(IsOffered(GetForceDrain(true, true)));
        assertFalse(IsOffered(GetForceDrain(false, false)));
    }
}
