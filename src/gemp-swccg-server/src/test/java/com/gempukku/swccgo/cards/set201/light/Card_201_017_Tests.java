package com.gempukku.swccgo.cards.set201.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/** Naboo: Theed Palace Hallway */
public class Card_201_017_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "201_17"); // Naboo: Theed Palace Hallway
                    put("guns", "201_11"); // Ascension Guns
                    put("guns0", "14_40"); // Ascension Guns
                    put("throne", "12_83"); // Naboo: Theed Palace Throne Room
                    put("rebel", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                OutsideOfDeck(), StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    /** Cards that are outside the deck when the game starts. */
    private static StartingSetup OutsideOfDeck() {
        return new StartingSetup() {
            @Override
            public HashMap<String, String> Cards() {
                return new HashMap<>() {{
                    put("plan", "14_52"); // We Have A Plan
                }};
            }

            @Override
            public void Setup(VirtualTableScenario scn) {
            }
        };
    }

    @Test
    public void NabooTheedPalaceHallwayStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Naboo: Theed Palace Hallway", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.LIGHT_FORCE);
            add(Icon.INTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.DARK_FORCE);
            add(Icon.VIRTUAL_SET_1);
            add(Icon.THEED_PALACE);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.THEED_PALACE_SITE);
        }});
        assertEquals(1, scn.GetLSIconsOnLocation(scn.GetLSCard("card")));
        assertEquals(1, scn.GetDSIconsOnLocation(scn.GetLSCard("card")));
    }

    @Test
    public void NabooTheedPalaceHallwayLightSideTakesSet1AscensionGunsIntoHandFromReserveDeckOncePerGame() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetLSCard("guns0"), scn.GetLSCard("guns"));
        scn.LSUseCardAction(scn.GetLSCard("card"), "Take Ascension Guns");
        scn.PassAllResponses();
        assertEquals(1, scn.LSGetSelectableCount());
        scn.LSChooseCard(scn.GetLSCard("guns"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("guns"));
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
    }

    @Test
    public void NabooTheedPalaceHallwayLightSideMovesHereUsingLandspeedForFree() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("throne"));
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetLSCard("throne"), scn.GetLSCard("rebel"));
        scn.EnsureLSForcePile(2);
        scn.SkipToLSTurn(Phase.MOVE);
        int force = scn.GetLSForcePileCount();
        scn.LSMoveCard(scn.GetLSCard("rebel"), scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("card"), scn.GetLSCard("rebel"));
        assertEquals(force, scn.GetLSForcePileCount());
    }

    @Test
    public void NabooTheedPalaceHallwayDarkSideForceIconsHereAreCanceledWhileWeHaveAPlanOnTable() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        assertEquals(1, scn.GetIconCount(scn.GetLSCard("card"), Icon.DARK_FORCE));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("plan"));
        assertEquals(0, scn.GetIconCount(scn.GetLSCard("card"), Icon.DARK_FORCE));
        assertEquals(1, scn.GetIconCount(scn.GetLSCard("card"), Icon.LIGHT_FORCE));
    }
}
