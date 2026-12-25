package com.gempukku.swccgo.cards.set2.light;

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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;

/** Ralltiir */
public class Card_2_065_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "2_65"); // Ralltiir
                    put("yavin", "1_135"); // Yavin 4
                    put("xwing", "1_146"); // X-wing
                    put("corvette", "1_140"); // Corellian Corvette
                }},
                new HashMap<>() {{
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                    put("kessel", "1_288"); // Kessel
                    put("tie", "1_303"); // TIE Advanced x1
                    put("interceptor", "9_175"); // TIE Interceptor
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void RalltiirStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Ralltiir", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SYSTEM, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.A_NEW_HOPE);
            add(Icon.LIGHT_FORCE);
            add(Icon.PLANET);
            add(Icon.DARK_FORCE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertEquals(1, scn.GetLSIconsOnLocation(scn.GetLSCard("card")));
        assertEquals(1, scn.GetDSIconsOnLocation(scn.GetLSCard("card")));
        assertEquals(3, card.getParsec(), scn.epsilon);
    }

    /** Force used to deploy the given Dark Side starship to the given system. */
    private int GetForceUsedToDeploy(String ship, boolean toRalltiir) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.MoveLocationToTable(scn.GetDSCard("kessel"));
        var system = toRalltiir ? scn.GetLSCard("card") : scn.GetDSCard("kessel");
        scn.MoveCardsToDSHand(scn.GetDSCard(ship));
        scn.EnsureDSForcePile(9);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(scn.GetDSCard(ship), system);
        assertAtLocation(system, scn.GetDSCard(ship));
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void RalltiirDarkSideCapitalStarshipsDeployMinusTwoHere() {
        assertEquals(8 - 2, GetForceUsedToDeploy("destroyer", true));
        assertEquals(8 - 1, GetForceUsedToDeploy("destroyer", false));
        assertEquals(2, GetForceUsedToDeploy("tie", true));
    }

    @Test

    public void RalltiirLightSideStarshipsMayMoveHereAsReact() {

        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.MoveLocationToTable(scn.GetLSCard("yavin"));
        scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetLSCard("corvette"), scn.GetDSCard("tie"));
        scn.MoveCardsToLocation(scn.GetLSCard("yavin"), scn.GetLSCard("xwing"));
        scn.EnsureLSForcePile(3);
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetLSCard("card"));
        scn.PassForceUseResponses();
        scn.LSUseCardAction(scn.GetLSCard("card"), "Move starship as a 'react'");
        scn.LSChooseCard(scn.GetLSCard("xwing"));
        scn.PassAllResponsesUntil("weapons segment");
        assertAtLocation(scn.GetLSCard("card"), scn.GetLSCard("xwing"));
    }
}
