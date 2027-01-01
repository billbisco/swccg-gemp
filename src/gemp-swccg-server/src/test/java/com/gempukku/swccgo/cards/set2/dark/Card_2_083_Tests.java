package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/** Captain Khurgee */
public class Card_2_083_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("card", "2_83");
                    put("crew", "1_266");
                    put("vader", "1_168");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void CaptainKhurgeeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Captain Khurgee", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.A_NEW_HOPE, card.getExpansionSet());
        assertEquals(Rarity.U1, card.getRarity());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.A_NEW_HOPE);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
            add(Keyword.CAPTAIN);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.KHURGEE);
        }});
    }

    @Test
    public void CaptainKhurgeeTakesScanningCrewIntoHandForTwoForceOncePerControlPhase() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToBottomOfOwnReserveDeck(scn.GetDSCard("crew"), scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        scn.EnsureDSForcePile(5);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetDSCard("crew"), scn.GetDSCard("vader"));
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertEquals(1, scn.DSGetSelectableCount());
        scn.DSChooseCard(scn.GetDSCard("crew"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("crew"));
        assertEquals(force - 2, scn.GetDSForcePileCount());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }
}
