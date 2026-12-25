package com.gempukku.swccgo.cards.set14.light;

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

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/** Naboo: Theed Palace Hallway */
public class Card_14_051_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "14_51"); // Naboo: Theed Palace Hallway
                    put("guns", "14_40"); // Ascension Guns
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("droid", "14_72"); // 3B3-888
                    put("trooper", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void TheedPalaceHallwayStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Naboo: Theed Palace Hallway", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(1, scn.GetLSIconsOnLocation(scn.GetLSCard("card")));
        assertEquals(1, scn.GetDSIconsOnLocation(scn.GetLSCard("card")));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.LIGHT_FORCE);
            add(Icon.DARK_FORCE);
            add(Icon.THEED_PALACE);
            add(Icon.EPISODE_I);
            add(Icon.INTERIOR_SITE);
            add(Icon.PLANET);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.THEED_PALACE_SITE);
        }});
    }

    @Test
    public void TheedPalaceHallwayTakesAscensionGunsIntoHandOncePerGame() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.SkipToLSTurn();
        scn.MoveCardsToBottomOfLSReserveDeck(scn.GetLSCard("guns"), scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.LSUseCardAction(scn.GetLSCard("card"), "Take Ascension Guns into hand");
        scn.PassAllResponses();
        assertEquals(1, scn.LSGetSelectableCount());
        scn.LSChooseCard(scn.GetLSCard("guns"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("guns"));
        scn.SkipToLSTurn();
        scn.MoveCardsToBottomOfLSReserveDeck(scn.GetLSCard("guns"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card"), "Take Ascension Guns"));
    }

    @Test
    public void TheedPalaceHallwayAddsOneToDarkSideForceDrainWithBattleDroidPresent() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetDSCard("trooper"));
        assertEquals(1, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetLSCard("card"), scn.DS), scn.epsilon);
        scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetDSCard("droid"));
        assertEquals(2, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetLSCard("card"), scn.DS), scn.epsilon);
        assertEquals(1, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetLSCard("card"), scn.LS), scn.epsilon);
    }
}
