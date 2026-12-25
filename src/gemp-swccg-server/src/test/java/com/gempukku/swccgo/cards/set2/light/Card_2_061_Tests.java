package com.gempukku.swccgo.cards.set2.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/** Corellia */
public class Card_2_061_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "2_61"); // Corellia
                    put("falcon", "1_143"); // Millennium Falcon
                    put("han", "1_11"); // Han Solo
                    put("corvette", "1_140"); // Corellian Corvette
                    put("xwing", "1_146"); // X-wing
                    put("xwing2", "1_146"); // X-wing
                }},
                new HashMap<>() {{
                    put("tie", "1_304"); // TIE Fighter
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void CorelliaStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Corellia", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(CardSubtype.SYSTEM, card.getCardSubtype());
        assertEquals(1, scn.GetLSIconsOnLocation(scn.GetLSCard("card")));
        assertEquals(1, scn.GetDSIconsOnLocation(scn.GetLSCard("card")));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.LIGHT_FORCE);
            add(Icon.PLANET);
            add(Icon.DARK_FORCE);
            add(Icon.A_NEW_HOPE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** The Dark Side initiates a battle at Corellia with an X-wing there and the given starship in Light Side's hand. */
    private void BattleAtCorellia(VirtualTableScenario scn, PhysicalCardImpl starship) {
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetLSCard("xwing"), scn.GetDSCard("tie"));
        scn.MoveCardsToLSHand(starship, scn.GetLSCard("han"));
        scn.EnsureLSForcePile(8);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(scn.GetLSCard("card"), "Initiate battle");
        scn.PassForceUseResponses();
    }

    @Test
    public void CorelliaLetsCorellianCorvetteDeployHereAsReact() {
        var scn = GetScenario();
        scn.StartGame();
        BattleAtCorellia(scn, scn.GetLSCard("corvette"));
        scn.LSUseCardAction(scn.GetLSCard("card"), "Deploy Falcon or Corellian corvette as a 'react'");
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("card"), scn.GetLSCard("corvette"));
    }

    @Test
    public void CorelliaLetsFalconDeployHereAsReact() {
        var scn = GetScenario();
        scn.StartGame();
        BattleAtCorellia(scn, scn.GetLSCard("falcon"));
        scn.LSUseCardAction(scn.GetLSCard("card"), "Deploy Falcon or Corellian corvette as a 'react'");
    }

    @Test
    public void CorelliaDoesNotLetOtherStarfighterDeployHereAsReact() {
        var scn = GetScenario();
        scn.StartGame();
        BattleAtCorellia(scn, scn.GetLSCard("xwing2"));
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
    }

    @Test
    public void CorelliaAddsOneToHyperspeedOfOnlyDarkSidesStarshipsMovingFromHere() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetDSCard("destroyer"), scn.GetLSCard("corvette"));
        assertEquals(3 + 1, scn.game().getModifiersQuerying().getHyperspeed(scn.gameState(), scn.GetDSCard("destroyer"), scn.GetLSCard("card"), null), scn.epsilon);
        assertEquals(3, scn.game().getModifiersQuerying().getHyperspeed(scn.gameState(), scn.GetLSCard("corvette"), scn.GetLSCard("card"), null), scn.epsilon);
    }
}
