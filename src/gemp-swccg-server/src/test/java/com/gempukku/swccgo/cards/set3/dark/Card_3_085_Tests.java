package com.gempukku.swccgo.cards.set3.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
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

public class Card_3_085_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("tibrin", "6_87");
                }},
                new HashMap<>() {{
                    put("piett", "3_85");
                    put("vader", "1_168");
                    put("executor", "4_167");
                    put("devastator", "1_302");
                    put("probe", "3_90");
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
    public void CaptainPiettStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("piett").getBlueprint();

        assertEquals("Captain Piett", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.HOTH, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.HOTH);
            add(Icon.IMPERIAL);
            add(Icon.PILOT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.CAPTAIN);
        }});
    }

    @Test
    public void CaptainPiettIsPowerPlusOneAtSameSiteAsVaderOnly() {
        var scn = GetScenario();
        var piett = scn.GetDSCard("piett");
        var vader = scn.GetDSCard("vader");
        var site = scn.GetDSStartingLocation();
        var elsewhere = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, piett);
        scn.MoveCardsToLocation(elsewhere, vader);
        assertEquals(2, scn.GetPower(piett));
        scn.MoveCardsToLocation(site, vader);
        assertEquals(3, scn.GetPower(piett));
    }

    /** What Piett adds to the starship's power when he pilots it. */
    private int PowerAdded(String starship) {
        var scn = GetScenario();
        var piett = scn.GetDSCard("piett");
        var tibrin = scn.GetLSCard("tibrin");
        var ship = scn.GetDSCard(starship);
        scn.StartGame();
        scn.MoveLocationToTable(tibrin);
        scn.MoveCardsToLocation(tibrin, ship);
        int power = scn.GetPower(ship);
        scn.BoardAsPilot(ship, piett);
        return scn.GetPower(ship) - power;
    }

    @Test
    public void CaptainPiettAddsTwoToPowerOfAnythingHePilotsAndThreeToExecutor() {
        assertEquals(2, PowerAdded("devastator"));
        assertEquals(3, PowerAdded("executor"));
    }

    @Test
    public void CaptainPiettTakesProbeDroidIntoHandForOneForce() {
        var scn = GetScenario();
        var piett = scn.GetDSCard("piett");
        var probe = scn.GetDSCard("probe");
        var vader = scn.GetDSCard("vader");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, piett);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(probe, vader);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(piett, "Take card into hand");
        scn.PassAllResponses();
        assertEquals(1, scn.DSGetSelectableCount());
        scn.DSChooseCard(probe);
        scn.PassAllResponses();
        assertInHand(probe);
        assertEquals(force - 1, scn.GetDSForcePileCount());
    }
}
