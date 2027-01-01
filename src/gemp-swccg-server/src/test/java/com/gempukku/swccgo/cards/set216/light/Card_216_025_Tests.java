package com.gempukku.swccgo.cards.set216.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Coruscant: Jedi Temple Meditation Room */
public class Card_216_025_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("jedi", "216_37"); // Master Qui-Gon Jinn, An Old Friend
                    put("communing", "216_24"); // Communing
                    put("generator", "13_31"); // Naboo: Theed Palace Generator
                    put("swamp", "12_80"); // Naboo: Swamp
                    put("card", "216_25"); // Coruscant: Jedi Temple Meditation Room
                }},
                new HashMap<>() {{
                    put("storm", "1_194"); // Stormtrooper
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
    public void CoruscantJediTempleMeditationRoomStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Coruscant: Jedi Temple Meditation Room", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_16, card.getExpansionSet());
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(2, scn.GetIconCount(scn.GetLSCard("card"), Icon.LIGHT_FORCE));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EPISODE_I);
            add(Icon.INTERIOR_SITE);
            add(Icon.LIGHT_FORCE);
            add(Icon.PLANET);
            add(Icon.VIRTUAL_SET_16);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }
    private VirtualTableScenario Communing(boolean communing) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        if (communing) {
            scn.MoveCardsToLSSideOfTable(scn.GetLSCard("communing"));
            scn.StackCardsOn(scn.GetLSCard("communing"), scn.GetLSCard("jedi"));
        }
        return scn;
    }
    private boolean DarkSideMayForceDrain(boolean communing) {
        var scn = Communing(communing);
        scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetDSCard("storm"));
        scn.SkipToPhase(Phase.CONTROL);
        return scn.DSForceDrainAvailable(scn.GetLSCard("card"));
    }
    @Test
    public void CoruscantJediTempleMeditationRoomPreventsForceDrainHereWhileQuiGonCommuning() {
        assertTrue(DarkSideMayForceDrain(false));
        assertFalse(DarkSideMayForceDrain(true));
    }

    @Test
    public void CoruscantJediTempleMeditationRoomDeploysTheedPalaceGeneratorWhileQuiGonCommuning() {
        var scn = Communing(true);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetLSCard("generator"), scn.GetLSCard("swamp"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSUseCardAction(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertEquals(1, scn.LSGetSelectableCount());
        scn.LSChooseCard(scn.GetLSCard("generator"));
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, scn.GetLSCard("generator"));
        scn = Communing(false);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
    }
}
