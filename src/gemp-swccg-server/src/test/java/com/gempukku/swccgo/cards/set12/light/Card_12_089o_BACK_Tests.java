package com.gempukku.swccgo.cards.set12.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** We'll Need A New One (printed) */
public class Card_12_089o_BACK_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("amidala", "12_23"); // Queen Amidala, Ruler Of Naboo
                    put("yarua", "12_34"); // Yarua
                    put("luke", "1_19"); // Luke Skywalker
                    put("royal", "12_91"); // Queen's Royal Starship
                    put("naboo", "12_78"); // Naboo
                    put("lost2", "1_11"); // Han Solo
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                    put("storm", "1_194"); // Stormtrooper
                    put("lars", "1_294"); // Tatooine: Lars' Moisture Farm
                }},
                20, 20,
                OBJECTIVE, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }
    private static final StartingSetup OBJECTIVE = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                    put("objective", "12_89o"); // The Hyperdrive Generator's Gone
                    put("junkyard", "12_87"); // Tatooine: Watto's Junkyard
                    put("outskirts", "11_42"); // Tatooine: City Outskirts
                    put("credits", "12_42"); // Credits Will Do Fine
                }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
            scn.LSExpectDecision("On which side");
            scn.LSChoose("Left");
            scn.LSExpectDecision("next to");
            scn.LSChooseCard(scn.GetDSStartingLocation());
            scn.LSChoose("Left");
        }
    };

    /** The game with the Objective on its 7 side. */
    private VirtualTableScenario GetFlipped() {
        var scn = GetScenario();
        scn.StartGame();
        scn.StackCardsFaceDownOn(scn.GetLSCard("credits"), scn.GetLSFillerRange(17, 20));
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.GetLSCard("objective").isFlipped());
        return scn;
    }

    @Test
    public void WellNeedANewOnePrintedStatsAreCorrect() {
        var scn = GetFlipped();
        var card = scn.GetLSCard("objective").getBlueprint();

        assertEquals("We'll Need A New One", card.getTitle());
        assertEquals(7, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
                add(CardType.OBJECTIVE);
            }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
                add(Icon.OBJECTIVE);
                add(Icon.CORUSCANT);
                add(Icon.EPISODE_I);
            }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void WellNeedANewOnePrintedMakesOwnUniqueRepublicCharactersPowerPlusOneAndForfeitPlusTwo() {
        var scn = GetFlipped();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("amidala"), scn.GetLSCard("luke"));
        assertEquals(3, scn.GetPower(scn.GetLSCard("amidala")));
        assertEquals(8, scn.GetForfeit(scn.GetLSCard("amidala")));
        assertEquals(3, scn.GetPower(scn.GetLSCard("luke")));
        assertEquals(7, scn.GetForfeit(scn.GetLSCard("luke")));
    }

    @Test
    public void WellNeedANewOnePrintedMakesImperialsDeployPlusOneToTatooineSites() {
        var scn = GetFlipped();
        scn.MoveCardsToDSHand(scn.GetDSCard("storm"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.EnsureDSForcePile(3);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(scn.GetDSCard("storm"), scn.GetDSStartingLocation());
        assertEquals(force - 2, scn.GetDSForcePileCount());
    }

    /** Light Side has just drawn a battle destiny with one card in its Lost Pile. */
    private VirtualTableScenario GetDrawn() {
        var scn = GetFlipped();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("amidala"), scn.GetDSCard("vader"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("lost2"));
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.SkipToPowerSegment();
        scn.PrepareLSDestiny(3);
        scn.LSChooseYes();
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
        scn.DSPass();
        return scn;
    }

    @Test
    public void WellNeedANewOnePrintedMayRetrieveOneForceWhenBattleDestinyDrawn() {
        var scn = GetDrawn();
        scn.LSUseCardAction(scn.GetLSCard("objective"), "Retrieve 1 Force");
        scn.PassAllResponses();
        scn.LSDecided(0);
        scn.PassAllResponses();
        assertEquals(0, scn.GetLSLostPileCount());
    }

    @Test
    public void WellNeedANewOnePrintedRetrievalMayBeDeclined() {
        var scn = GetDrawn();
        scn.PassAllResponses();
        assertEquals(1, scn.GetLSLostPileCount());
    }

    @Test
    public void WellNeedANewOnePrintedActivatesUpToTwoForceDuringOpponentsControlPhaseWithQueensRoyalStarshipAtPlanetSystem() {
        var scn = GetFlipped();
        scn.MoveLocationToTable(scn.GetLSCard("naboo"));
        scn.MoveCardsToLocation(scn.GetLSCard("naboo"), scn.GetLSCard("royal"));
        scn.SkipToDSTurn(Phase.CONTROL);
        int force = scn.GetLSForcePileCount();
        scn.DSPass();
        scn.LSUseCardAction(scn.GetLSCard("objective"), "Activate up to 2 Force");
        scn.LSDecided(2);
        scn.PassAllResponses();
        assertEquals(force + 2, scn.GetLSForcePileCount());
    }

    @Test
    public void WellNeedANewOnePrintedMakesOpponentLoseOneForceForEachBattlegroundSiteOccupiedWithSenator() {
        var scn = GetFlipped();
        scn.MoveLocationToTable(scn.GetDSCard("lars"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("yarua"));
        scn.MoveCardsToLocation(scn.GetDSCard("lars"), scn.GetLSCard("amidala"));
        scn.SkipToLSTurn(Phase.CONTROL);
        int life = scn.GetDSLifeForceRemaining();
        scn.LSUseCardAction(scn.GetLSCard("objective"), "Make opponent lose 1 Force");
        scn.PassAllResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        assertEquals(life - 1, scn.GetDSLifeForceRemaining());
    }
}
