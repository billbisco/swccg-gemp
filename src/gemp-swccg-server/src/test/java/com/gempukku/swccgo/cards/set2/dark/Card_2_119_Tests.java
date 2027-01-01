package com.gempukku.swccgo.cards.set2.dark;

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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Dark Waters */
public class Card_2_119_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("alter", "12_54"); // Alter
                    put("luke", "1_19"); // Luke Skywalker
                    put("hoth", "3_62"); // Hoth: North Ridge (4th Marker)
                }},
                new HashMap<>() {{
                    put("card", "2_119"); // Dark Waters
                    put("vader", "1_168"); // Darth Vader
                    put("barge", "6_172"); // Jabba's Sail Barge
                    put("deck", "6_167"); // Jabba's Sail Barge: Passenger Deck
                    put("snake", "4_109"); // Dragonsnake
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void DarkWatersStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Dark Waters", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.A_NEW_HOPE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_SITE);
        }});
    }

    @Test
    public void DarkWatersDeploysOnExteriorPlanetSitesExceptHothAndInteriorVehicleSites() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("hoth"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("barge"));
        scn.MoveLocationToTable(scn.GetDSCard("deck"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("card"));
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetDSStartingLocation(), scn.GetDSCard("deck")));
        assertTrue(scn.DSHasCardChoicesNotAvailable(scn.GetLSCard("hoth"), scn.GetLSStartingLocation()));
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSStartingLocation(), scn.GetDSCard("card")));
    }

    @Test
    public void DarkWatersReducesOnlyOpponentsForceDrainsHere() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        float drain = scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetDSStartingLocation(), scn.LS);
        float elsewhere = scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetLSStartingLocation(), scn.LS);
        float own = scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetDSStartingLocation(), scn.DS);
        scn.AttachCardsTo(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        assertEquals(1, drain, scn.epsilon);
        assertEquals(0, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetDSStartingLocation(), scn.LS), scn.epsilon);
        assertEquals(elsewhere, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetLSStartingLocation(), scn.LS), scn.epsilon);
        assertEquals(own, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetDSStartingLocation(), scn.DS), scn.epsilon);
    }

    @Test
    public void DarkWatersImmuneToAlterOnlyWhenSwampCreaturePresent() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        scn.MoveCardsToLSHand(scn.GetLSCard("alter"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.LSCardPlayAvailable(scn.GetLSCard("alter")));
        scn.LSPass();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("snake"));
        scn.DSPass();
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("alter")));
    }
}
