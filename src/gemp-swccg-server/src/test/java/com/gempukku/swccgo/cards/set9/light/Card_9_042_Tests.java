package com.gempukku.swccgo.cards.set9.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Strikeforce */
public class Card_9_042_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "9_42"); // Strikeforce
                    put("homeOne", "9_74"); // Home One
                    put("red5", "2_71"); // Red 5
                    put("xwing", "1_146"); // X-wing
                    put("frigate", "9_80"); // Nebulon-B Frigate
                    put("luke", "1_19"); // Luke Skywalker
                    put("mosEisley", "1_133"); // Tatooine: Mos Eisley
                }},
                new HashMap<>() {{
                    put("control", "4_139"); // Control
                    put("defender", "7_308"); // TIE Defender Mark I
                    put("devastator", "1_301"); // Devastator
                    put("vader", "1_168"); // Darth Vader
                    put("tatooine", "1_289"); // Tatooine
                    put("yularen", "1_166"); // Colonel Wullf Yularen
                }},
                20, 20,
                StartingSetup.LSStartingLocation("6_87"), StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void StrikeforceStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Strikeforce", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Light Side drains at Tibrin with this starship, with Strikeforce on table, and Luke or nobody at Marketplace. */
    private VirtualTableScenario GetDrainScenario(String starship, boolean controlSite) {
        var scn = GetScenario();
        var system = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(system, scn.GetLSCard(starship));
        if (starship.equals("red5"))
            scn.BoardAsPilot(scn.GetLSCard("red5"), scn.GetLSCard("luke"));
        if (controlSite)
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSFiller(1));
        scn.MoveCardsToDSHand(scn.GetDSCard("control"), scn.GetDSCard("defender"));
        scn.SkipToLSTurn();
        scn.EnsureDSForcePile(5);
        scn.SkipToPhase(Phase.CONTROL);
        scn.LSForceDrainAt(system);
        scn.PassForceUseResponses();
        return scn;
    }

    private boolean ControlMayCancelDrain(String starship, boolean controlSite) {
        var scn = GetDrainScenario(starship, controlSite);
        scn.DSExpectDecision("Force drain");
        return scn.DSCardPlayAvailable(scn.GetDSCard("control"));
    }

    @Test
    public void StrikeforceForceDrainAtSystemWithYourStarCruiserMayNotBeCanceled() {
        assertFalse(ControlMayCancelDrain("homeOne", true));
    }

    @Test
    public void StrikeforceForceDrainAtSystemWithYourUniqueStarfighterMayNotBeCanceled() {
        assertFalse(ControlMayCancelDrain("red5", true));
    }

    @Test
    public void StrikeforceDoesNotProtectForceDrainWithOtherStarships() {
        assertTrue(ControlMayCancelDrain("xwing", true));
        assertTrue(ControlMayCancelDrain("frigate", true));
    }

    @Test
    public void StrikeforceDoesNotProtectForceDrainUnlessYouControlABattlegroundSite() {
        assertTrue(ControlMayCancelDrain("homeOne", false));
    }

    /** The Force drain by Home One at Tatooine, reduced by Empire's Sinister Agents, with Strikeforce on table or not. */
    private int GetDrainTotalAgainstEmpiresSinisterAgents(boolean withStrikeforce) {
        var scn = GetScenario();
        var tatooine = scn.GetDSCard("tatooine");
        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveLocationToTable(scn.GetLSCard("mosEisley"));
        var objective = (PhysicalCardImpl) scn.gameState().createPhysicalCard(VirtualTableScenario.DS, VirtualTableScenario._cardLibrary, "7_299"); // ISB Operations / Empire's Sinister Agents
        scn.gameState().addCardToZone(objective, Zone.HAND, VirtualTableScenario.DS, true, false, false);
        scn.MoveCardsToDSSideOfTable(objective);
        objective.setObjectiveDeploymentComplete(true);
        scn.gameState().flipCard(scn.game(), objective, true);
        if (withStrikeforce)
            scn.MoveCardsToLSSideOfTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("yularen"));
        scn.MoveCardsToLocation(scn.GetLSCard("mosEisley"), scn.GetLSFiller(1));
        scn.MoveCardsToLocation(tatooine, scn.GetLSCard("homeOne"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(tatooine);
        scn.PassForceDrainStartResponses();
        return scn.GetForceDrainTotal();
    }

    @Test
    public void StrikeforceForceDrainAtSystemWithYourStarCruiserMayNotBeModifiedByOpponent() {
        assertEquals(2 - 1, GetDrainTotalAgainstEmpiresSinisterAgents(false));
        assertEquals(2, GetDrainTotalAgainstEmpiresSinisterAgents(true));
    }

    @Test
    public void StrikeforceForceDrainMayStillBeCanceledByAReact() {
        var scn = GetDrainScenario("homeOne", true);
        scn.DSUseCardAction(scn.GetDSCard("defender"));
        scn.DSChooseCard(scn.GetLSStartingLocation());
        int lost = scn.GetDSLostPileCount();
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSStartingLocation(), scn.GetDSCard("defender"));
        assertTrue(scn.AwaitingLSControlPhaseActions() || scn.AwaitingDSControlPhaseActions());
        assertEquals(lost, scn.GetDSLostPileCount());
    }

    /** Each side battles at Tibrin or at Marketplace with starships or characters of these powers. */
    private Zone GetZoneAfterBattle(boolean atSystem, boolean youLose) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("card"));
        var location = atSystem ? scn.GetLSStartingLocation() : scn.GetDSStartingLocation();
        if (atSystem)
            scn.MoveCardsToLocation(location, youLose ? scn.GetLSCard("xwing") : scn.GetLSCard("homeOne"), scn.GetDSCard("defender"));
        else
            scn.MoveCardsToLocation(location, scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        if (atSystem && youLose)
            scn.MoveCardsToLocation(location, scn.GetDSCard("devastator"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(location);
        scn.SkipToEndOfPowerSegment(false);
        scn.PassResponses("INITIAL_ATTRITION_CALCULATED");
        scn.PassAllResponses();
        assertEquals(youLose, scn.DSWonBattle());
        return scn.GetLSCard("card").getZone();
    }

    @Test
    public void StrikeforceIsPlacedInUsedPileIfYouLoseABattleAtASystem() {
        assertEquals(Zone.TOP_OF_USED_PILE, GetZoneAfterBattle(true, true));
    }

    @Test
    public void StrikeforceStaysOnTableIfYouWinABattleAtASystemOrLoseABattleAtASite() {
        assertEquals(Zone.SIDE_OF_TABLE, GetZoneAfterBattle(true, false));
        assertEquals(Zone.SIDE_OF_TABLE, GetZoneAfterBattle(false, true));
    }
}
