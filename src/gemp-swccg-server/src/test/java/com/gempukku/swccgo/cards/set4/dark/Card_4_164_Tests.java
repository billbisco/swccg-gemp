package com.gempukku.swccgo.cards.set4.dark;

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

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;

/** Raithal */
public class Card_4_164_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146"); // X-wing
                    put("rebel", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("card", "4_164"); // Raithal
                    put("tie", "1_304"); // TIE Fighter
                    put("support", "3_136"); // Tactical Support
                    put("trooper", "1_170"); // Death Star Trooper
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void RaithalStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Raithal", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SYSTEM, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.DARK_FORCE);
            add(Icon.LIGHT_FORCE);
            add(Icon.PLANET);
        }});
        assertEquals(1, card.getIconCount(Icon.LIGHT_FORCE));
        assertEquals(2, card.getIconCount(Icon.DARK_FORCE));
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void RaithalAddsOneToDestinyOfYourTroopersOrTwoIfYouControl() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("trooper"));
        assertEquals(3 + 1, scn.GetDestiny(scn.GetDSCard("trooper")));
        assertEquals(1, scn.GetDestiny(scn.GetDSCard("vader")));
        assertEquals(1, scn.GetDestiny(scn.GetLSCard("rebel")));
        scn.MoveCardsToLocation(scn.GetDSCard("card"), scn.GetDSCard("tie"));
        assertEquals(3 + 2, scn.GetDestiny(scn.GetDSCard("trooper")));
    }

    @Test
    public void RaithalDarkSideGameTextIsCanceledWhileLightSideOccupies() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("trooper"));
        scn.MoveCardsToLocation(scn.GetDSCard("card"), scn.GetLSCard("xwing"));
        scn.SkipToPhase(Phase.CONTROL);
        assertEquals(3, scn.GetDestiny(scn.GetDSCard("trooper")));
    }

    @Test
    public void RaithalMakesTacticalSupportUsedInterrupt() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        scn.MoveCardsToDSHand(scn.GetDSCard("support"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToBottomOfDSReserveDeck(scn.GetDSCard("trooper"));
        scn.DSPlayCard(scn.GetDSCard("support"));
        scn.PassAllResponses();
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSCard("trooper"));
        scn.PassAllResponses();
        scn.DSPass();
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("trooper"));
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetDSCard("support"));
    }
}
