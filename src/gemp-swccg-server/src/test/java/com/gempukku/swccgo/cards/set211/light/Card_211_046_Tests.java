package com.gempukku.swccgo.cards.set211.light;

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

/** Ahch-To: Jedi Temple */
public class Card_211_046_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "211_46"); // Ahch-To: Jedi Temple
                    put("luke", "1_19"); // Luke Skywalker
                    put("rebel", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("eisley", "1_295"); // Tatooine: Mos Eisley
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DSStartingLocation("1_284"),
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void AhchToJediTempleStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Ahch-To: Jedi Temple", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.LIGHT_FORCE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.INTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.EPISODE_VII);
            add(Icon.DARK_FORCE);
            add(Icon.VIRTUAL_SET_11);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertEquals(2, scn.GetLSIconsOnLocation(scn.GetLSCard("card")));
        assertEquals(1, scn.GetDSIconsOnLocation(scn.GetLSCard("card")));
    }

    @Test
    public void AhchToJediTempleLightSideMayDrawTopCardOfForcePileOncePerTurnIfLukeAloneHere() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetLSCard("luke"));
        scn.EnsureLSForcePile(3);
        scn.SkipToLSTurn(Phase.CONTROL);
        var top = scn.GetTopOfLSForcePile();
        scn.LSUseCardAction(scn.GetLSCard("card"), "Draw top card");
        scn.PassAllResponses();
        assertInHand(top);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card"), "Draw top card"));
    }

    @Test
    public void AhchToJediTempleLightSideMayNotDrawIfLukeIsNotAloneHere() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetLSCard("luke"), scn.GetLSCard("rebel"));
        scn.EnsureLSForcePile(3);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card"), "Draw top card"));
    }

    @Test
    public void AhchToJediTempleDarkSideGeneratesNoForceHereUnlessItsBattlegroundIsOnTable() {
        var scn = GetScenario();
        scn.StartGame();
        var query = scn.game().getModifiersQuerying();
        float before = query.getTotalForceGeneration(scn.gameState(), scn.DS);
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        assertEquals(before, query.getTotalForceGeneration(scn.gameState(), scn.DS), scn.epsilon);
        scn.MoveLocationToTable(scn.GetDSCard("eisley"));
        assertEquals(before + 1 + 2, query.getTotalForceGeneration(scn.gameState(), scn.DS), scn.epsilon);
    }
}
