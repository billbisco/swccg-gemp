package com.gempukku.swccgo.cards.set209.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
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
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Shadows Of The Empire */
public class Card_209_043_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("card", "209_43"); // Shadows Of The Empire
                    put("square", "7_278"); // Coruscant: Imperial Square
                    put("emperor", "9_109"); // Emperor Palpatine
                    put("trooper", "1_194"); // Stormtrooper
                    put("snowtrooper", "3_91"); // Snowtrooper
                    put("stormtrooper", "1_170"); // Death Star Trooper
                    put("market", "1_295"); // Tatooine: Mos Eisley
                    put("espa", "11_93"); // Tatooine: Mos Espa
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                AGENTS_OF_BLACK_SUN,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void ShadowsOfTheEmpireStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Shadows Of The Empire", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(ExpansionSet.SET_9, card.getExpansionSet());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.VIRTUAL_SET_9);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void ShadowsOfTheEmpireDeploysOnTableWithAgentsOfBlackSunAndDeploysImperialSquareForOneForce() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var square = scn.GetDSCard("square");

        scn.StartGame();
        scn.MoveCardsToDSHand(card);
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(card);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, card);
        scn.LSPass();
        scn.MoveCardsToTopOfOwnReserveDeck(square);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(card, "Imperial Square");
        scn.PassAllResponses();
        scn.DSChooseCard(square);
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetDSForcePileCount());
    }

    @Test
    public void ShadowsOfTheEmpireDrawsTopCardOfForcePileOncePerTurnWithEmperorOnCoruscant() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var emperor = scn.GetDSCard("emperor");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(card);
        scn.MoveCardsToLocation(scn.GetDSCard("city"), emperor);
        scn.SkipToPhase(Phase.CONTROL);
        int hand = scn.GetDSHandCount();
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(card, "Draw top card of Force Pile");
        scn.PassAllResponses();
        assertEquals(hand + 1, scn.GetDSHandCount());
        assertEquals(force - 1, scn.GetDSForcePileCount());
        assertFalse(scn.AwaitingLSForceLossPayment());
        scn.LSPass();
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardActionAvailable(card, "Draw top card of Force Pile"));
    }

    @Test
    public void ShadowsOfTheEmpireOpponentLosesOneForceWhileYouOccupyThreeBattlegrounds() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var emperor = scn.GetDSCard("emperor");
        var trooper = scn.GetDSCard("trooper");
        var snowtrooper = scn.GetDSCard("snowtrooper");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var market = scn.GetDSCard("market");
        var espa = scn.GetDSCard("espa");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(market);
        scn.MoveLocationToTable(espa);
        scn.MoveCardsToDSSideOfTable(card);
        scn.MoveCardsToLocation(scn.GetDSCard("city"), emperor);
        scn.MoveCardsToLocation(market, trooper);
        scn.MoveCardsToLocation(espa, snowtrooper);
        scn.MoveCardsToLocation(lsSite, stormtrooper);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(card, "Draw top card of Force Pile");
        scn.PassAllResponses();
        assertTrue(scn.AwaitingLSForceLossPayment());
    }

    /** The Objective, and the cards that it deploys at the start of the game. */
    private static final StartingSetup AGENTS_OF_BLACK_SUN = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("objective", "10_29"); // Agents Of Black Sun
                put("city", "7_277"); // Coruscant: Imperial City
                put("xizor", "10_45"); // Prince Xizor
                put("coruscant", "7_275"); // Coruscant
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
        }
    };
}
