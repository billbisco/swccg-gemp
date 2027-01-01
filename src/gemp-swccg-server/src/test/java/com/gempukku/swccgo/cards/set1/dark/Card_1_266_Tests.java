package com.gempukku.swccgo.cards.set1.dark;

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

/** Scanning Crew */
public class Card_1_266_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("kabe", "1_14"); // Kabe
                    put("saber", "1_155"); // Jedi Lightsaber
                }},
                new HashMap<>() {{
                    put("card", "1_266"); // Scanning Crew
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ScanningCrewStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Scanning Crew", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }
    /** Dark Side has used 1 Force and looked at Light Side's hand, which holds Luke among others. */
    private VirtualTableScenario GetPeeked() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("luke"), scn.GetLSCard("kabe"), scn.GetLSCard("saber"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(1);
        int force = scn.GetDSForcePileCount();
        int hand = scn.GetLSHandCount();
        scn.DSPlayCard(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetDSForcePileCount());
        assertEquals(hand, scn.DSGetCardChoiceCount());
        scn.DSDismissRevealedCards();
        return scn;
    }

    @Test
    public void ScanningCrewMayPlaceOneRebelFromOpponentsHandInUsedPile() {
        var scn = GetPeeked();
        scn.DSChooseYes();
        assertEquals(scn.GetLSHandCount() - 2, scn.DSGetSelectableCount());
        scn.DSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetLSCard("luke"));
    }

    @Test
    public void ScanningCrewMayLeaveOpponentsHandAlone() {
        var scn = GetPeeked();
        int hand = scn.GetLSHandCount();
        scn.DSChooseNo();
        scn.PassAllResponses();
        assertEquals(hand, scn.GetLSHandCount());
    }
}
