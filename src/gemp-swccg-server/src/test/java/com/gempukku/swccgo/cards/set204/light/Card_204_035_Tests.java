package com.gempukku.swccgo.cards.set204.light;

import com.gempukku.swccgo.common.CardSubtype;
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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

public class Card_204_035_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("falcon", "204_35");
                    put("rey", "204_9");
                    put("han", "204_11");
                    put("finn", "204_6");
                    put("pilot", "1_13");
                }},
                new HashMap<>() {{
                    put("devastator", "1_302");
                    put("vader", "1_168");
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void TheFalconJunkyardGarbageStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("falcon").getBlueprint();

        assertEquals("The Falcon, Junkyard Garbage", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_4, card.getExpansionSet());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(0, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(4, card.getManeuver(), scn.epsilon);
        assertEquals(6, card.getHyperspeed(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        assertEquals(2, card.getPilotCapacity());
        assertEquals(2, card.getPassengerCapacity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_4);
            add(Icon.STARSHIP);
            add(Icon.NAV_COMPUTER);
            add(Icon.RESISTANCE);
            add(Icon.SCOMP_LINK);
            add(Icon.EPISODE_VII);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SHIP_DOCKING_CAPABILITY);
        }});
    }

    private float Immunity(VirtualTableScenario scn) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSCard("falcon"));
    }

    @Test
    public void TheFalconJunkyardGarbageGainsManeuverAndImmunityToAttritionWithEpisodeVIIHanOrReyPiloting() {
        var scn = GetScenario();
        var falcon = scn.GetLSCard("falcon");
        var rey = scn.GetLSCard("rey");
        var han = scn.GetLSCard("han");
        var pilot = scn.GetLSCard("pilot");
        var system = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(system, falcon);
        scn.BoardAsPilot(falcon, pilot);
        assertEquals(4, scn.GetManeuver(falcon));
        assertEquals(0, Immunity(scn), 0);
        scn.MoveCardsToLSHand(pilot);

        scn.BoardAsPilot(falcon, rey);
        assertEquals(6, scn.GetManeuver(falcon));
        assertEquals(4, Immunity(scn), 0);

        scn.BoardAsPilot(falcon, han);
        assertEquals(6, scn.GetManeuver(falcon));
        assertEquals(6, Immunity(scn), 0);
    }

    @Test
    public void TheFalconJunkyardGarbageFlipsAtSiteDuringOwnMovePhaseEvenIfUnpiloted() {
        var scn = GetScenario();
        var falcon = scn.GetLSCard("falcon");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, falcon);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(falcon, "Flip"));
        scn.SkipToPhase(Phase.MOVE);
        scn.LSUseCardAction(falcon, "Flip");
        scn.PassAllResponses();
        assertEquals(CardSubtype.COMBAT, falcon.getBlueprint().getCardSubtype());
        assertAtLocation(site, falcon);

        // the vehicle side flips only if piloted
        scn.SkipToLSTurn(Phase.MOVE);
        assertFalse(scn.LSCardActionAvailable(falcon, "Flip"));
    }

    @Test
    public void TheFalconJunkyardGarbageMayNotFlipAtSystem() {
        var scn = GetScenario();
        var falcon = scn.GetLSCard("falcon");
        var rey = scn.GetLSCard("rey");
        var system = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(system, falcon);
        scn.BoardAsPilot(falcon, rey);
        scn.SkipToLSTurn(Phase.MOVE);
        assertFalse(scn.LSCardActionAvailable(falcon, "Flip"));
    }

    @Test
    public void TheFalconJunkyardGarbageVehicleSideIsImmuneToAttritionWithFinnOrReyAboardAndFlipsWhenPiloted() {
        var scn = GetScenario();
        var falcon = scn.GetLSCard("falcon");
        var rey = scn.GetLSCard("rey");
        var finn = scn.GetLSCard("finn");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, falcon);
        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSUseCardAction(falcon, "Flip");
        scn.PassAllResponses();
        assertEquals(0, Immunity(scn), 0);
        scn.BoardAsPassenger(falcon, finn);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.BoardAsPilot(falcon, rey);
        assertEquals(6, Immunity(scn), 0);

        scn.SkipToPhase(Phase.MOVE);
        scn.LSUseCardAction(falcon, "Flip");
        scn.PassAllResponses();
        assertEquals(CardSubtype.STARFIGHTER, falcon.getBlueprint().getCardSubtype());
    }

    @Test
    public void TheFalconJunkyardGarbageIsPlacedOutOfPlayWhenAboutToLeaveTable() {
        var scn = GetScenario();
        var falcon = scn.GetLSCard("falcon");
        var rey = scn.GetLSCard("rey");
        var devastator = scn.GetDSCard("devastator");
        var vader = scn.GetDSCard("vader");
        var system = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(system, falcon, devastator);
        scn.BoardAsPilot(falcon, rey);
        scn.BoardAsPilot(devastator, vader);
        scn.DSStartBattleAndSkipToWeaponsSegment(system);
        scn.SkipToDamageSegment(false);
        scn.LSChooseCard(falcon);
        scn.LSChooseYes();
        scn.PassAllResponses();
        assertInZone(Zone.OUT_OF_PLAY, falcon);
    }
}
