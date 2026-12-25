package com.gempukku.swccgo.cards.set204.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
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

/** Escape Pod & We're Doomed */
public class Card_204_018_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "204_18"); // Escape Pod & We're Doomed
                    put("houjix", "2_50"); // Houjix
                    put("rebel", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("tatooine", "1_289"); // Tatooine
                    put("eisley", "1_295"); // Tatooine: Mos Eisley
                    put("occupation", "7_244"); // Tatooine Occupation
                    put("t1", "1_194"); // Stormtrooper
                    put("t2", "1_194"); // Stormtrooper
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void EscapePodWereDoomedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Escape Pod & We're Doomed", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.VIRTUAL_SET_4);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void EscapePodWereDoomedUsesOneForceToTakeDejarikIntoHandFromReserveDeck() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.EnsureLSForcePile(2);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetLSCard("rebel"), scn.GetLSCard("houjix"));
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(scn.GetLSCard("card"), "Take a dejarik");
        scn.PassAllResponses();
        assertEquals(1, scn.LSGetSelectableCount());
        scn.LSChooseCard(scn.GetLSCard("houjix"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("houjix"));
        assertEquals(force - 1, scn.GetLSForcePileCount());
    }

    /** Force Light Side loses to Tatooine Occupation (two battleground sites occupied) in a control phase. */
    private int GetForceLostToOccupation(boolean interrupt) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveLocationToTable(scn.GetDSCard("eisley"));
        scn.AttachCardsTo(scn.GetDSCard("tatooine"), scn.GetDSCard("occupation"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("t1"));
        scn.MoveCardsToLocation(scn.GetDSCard("eisley"), scn.GetDSCard("t2"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        int life = scn.GetLSLifeForceRemaining();
        if (interrupt) {
            scn.DSPass();
            scn.LSPlayCard(scn.GetLSCard("card"), "Prevent Force loss");
            scn.PassAllResponses();
            life = scn.GetLSLifeForceRemaining();
        }
        scn.DSUseCardAction(scn.GetDSCard("occupation"));
        scn.PassAllResponses();
        if (!interrupt) {
            scn.LSPayRemainingForceLossFromReserveDeck();
            scn.PassAllResponses();
        }
        assertFalse(scn.AwaitingLSForceLossPayment());
        return life - scn.GetLSLifeForceRemaining();
    }

    @Test
    public void EscapePodWereDoomedPreventsForceLossToTatooineOccupationForRemainderOfTurn() {
        assertEquals(2, GetForceLostToOccupation(false));
        assertEquals(0, GetForceLostToOccupation(true));
    }
}
