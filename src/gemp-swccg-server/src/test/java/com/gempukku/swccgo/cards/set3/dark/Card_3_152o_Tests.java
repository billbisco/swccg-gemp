package com.gempukku.swccgo.cards.set3.dark;

import com.gempukku.swccgo.common.CardSubtype;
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

/** Stalker */
public class Card_3_152o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>(),
                new HashMap<>() {{
                    put("card", "3_152o");
                    put("probe", "3_90"); // Probe Droid
                    put("hoth", "3_143"); // Hoth
                    put("perimeter", "3_144"); // Defensive Perimeter
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                "anything_goes");
    }

    @Test
    public void StalkerPrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Stalker", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(8, card.getPower(), scn.epsilon);
        assertEquals(7, card.getArmor(), scn.epsilon);
        assertEquals(3, card.getHyperspeed(), scn.epsilon);
        assertEquals(8, card.getDeployCost(), scn.epsilon);
        assertEquals(9, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.CAPITAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.HOTH);
            add(Icon.NAV_COMPUTER);
            add(Icon.PILOT);
            add(Icon.SCOMP_LINK);
            add(Icon.STARSHIP);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEATH_SQUADRON);
            add(Keyword.SHIP_DOCKING_CAPABILITY);
        }});
        assertEquals(6, card.getPilotCapacity());
        assertEquals(8, card.getPassengerCapacity());
        assertEquals(2, card.getVehicleCapacity());
        assertEquals(4, card.getStarfighterOrTIECapacity());
    }

    private int GetForceUsedToDeployProbeDroid(boolean relatedSite) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("hoth"));
        scn.MoveLocationToTable(scn.GetDSCard("perimeter"));
        scn.MoveCardsToLocation(scn.GetDSCard("hoth"), scn.GetDSCard("card"));
        scn.MoveCardsToDSHand(scn.GetDSCard("probe"));
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(scn.GetDSCard("probe"), relatedSite ? scn.GetDSCard("perimeter") : scn.GetDSStartingLocation());
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void StalkerPrintedProbeDroidsDeployFreeToRelatedSitesAtSameSystem() {
        assertEquals(0, GetForceUsedToDeployProbeDroid(true));
        assertEquals(2, GetForceUsedToDeployProbeDroid(false));
    }

    @Test
    public void StalkerPrintedPermanentPilotProvidesAbilityOfOne() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("hoth"));
        scn.MoveCardsToLocation(scn.GetDSCard("hoth"), scn.GetDSCard("card"));
        assertEquals(1, scn.GetDSAbilityAtLocation(scn.GetDSCard("hoth")));
    }
}
