package com.gempukku.swccgo.cards.set1113.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_1113_001_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("alderaan", "1113_1");
                    put("cruiser", "9_79");
                }},
                new HashMap<>(),
                20,
                20,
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
    public void AlderaanBlownAwayStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("alderaan").getBlueprint();
        assertEquals("Alderaan (Blown Away)", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getParsec());
        assertEquals(CardSubtype.SYSTEM, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPACE);
            add(Icon.SPECIAL_EDITION);
            add(Icon.DAGOBAH);
            add(Icon.LIGHT_FORCE);
        }});
        assertEquals(2, card.getIconCount(Icon.LIGHT_FORCE));
        assertEquals(0, card.getIconCount(Icon.DARK_FORCE));
        assertEquals("May not be deployed if an Alderaan site (or sector) on table. Star Cruisers ignore location deployment restrictions in their game text.", card.getLocationLightSideGameText());
        assertEquals("When deployed, you choose: flip Set Your Course For Alderaan immediately or at the end of your next turn.", card.getLocationDarkSideGameText());
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_13, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void AlderaanBlownAwayLetsStarCruiserDeployDespiteItsLocationRestriction() {
        var scn = GetScenario();
        var alderaan = scn.GetLSCard("alderaan");
        var cruiser = scn.GetLSCard("cruiser");
        scn.StartGame();
        scn.MoveCardsToLSHand(cruiser);
        scn.SkipToLSTurn(Phase.ACTIVATE);
        scn.MoveLocationToTable(alderaan);
        scn.LSActivateForceCheat(10);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(cruiser);
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetLSStartingLocation()));
        scn.LSChooseCard(alderaan);
        scn.PassAllResponses();
        assertAtLocation(alderaan, cruiser);
    }

    @Test
    public void AlderaanBlownAwayAbsentLeavesStarCruiserRestricted() {
        var scn = GetScenario();
        var cruiser = scn.GetLSCard("cruiser");
        scn.StartGame();
        scn.MoveCardsToLSHand(cruiser);
        scn.LSActivateForceCheat(10);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSDeployAvailable(cruiser));
    }

    static final StartingSetup SetYourCourse = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("sycfa", "111_6");
                // Deployed by Set Your Course For Alderaan at the start of the game
                put("deathstar", "2_143");
                put("alderaanSys", "1_281");
                put("db327", "1_285");
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
        }
    };

    private VirtualTableScenario Deployed() {
        var scn = new VirtualTableScenario(
                new HashMap<>() {{
                    put("alderaan", "1113_1");
                }},
                new HashMap<>(),
                10, 10,
                StartingSetup.DefaultLSSpaceSystem,
                SetYourCourse,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
        var alderaan = scn.GetLSCard("alderaan");
        scn.StartGame();
        scn.MoveCardsToLSHand(alderaan);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployLocation(alderaan);
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, alderaan);
        scn.DSExpectDecision("Flip Set Your Course For Alderaan");
        return scn;
    }

    @Test
    public void AlderaanBlownAwayDarkMayFlipSetYourCourseImmediately() {
        var scn = Deployed();
        scn.DSChooseOption("Immediately");
        scn.PassAllResponses();
        assertEquals(Title.The_Ultimate_Power_In_The_Universe, scn.GetDSCard("sycfa").getTitle());
    }

    @Test
    public void AlderaanBlownAwayDarkMayFlipSetYourCourseAtEndOfDarksNextTurn() {
        var scn = Deployed();
        scn.DSChooseOption("At the end of your next turn");
        scn.PassAllResponses();
        assertEquals(Title.Set_Your_Course_For_Alderaan, scn.GetDSCard("sycfa").getTitle());
        scn.SkipToDSTurn(Phase.DRAW);
        assertEquals(Title.Set_Your_Course_For_Alderaan, scn.GetDSCard("sycfa").getTitle());
        scn.PassDrawActions();
        scn.PassAllResponses();
        assertEquals(Title.The_Ultimate_Power_In_The_Universe, scn.GetDSCard("sycfa").getTitle());
    }
}
