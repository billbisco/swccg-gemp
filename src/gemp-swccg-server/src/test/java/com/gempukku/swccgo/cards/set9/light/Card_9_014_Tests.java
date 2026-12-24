package com.gempukku.swccgo.cards.set9.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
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

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;

/** General Walex Blissex */
public class Card_9_014_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "9_14"); // General Walex Blissex
                    put("home", "9_74"); // Home One
                    put("warroom", "9_58"); // Home One: War Room
                    put("ackbar", "9_6"); // Admiral Ackbar
                    put("falcon", "1_143"); // Millennium Falcon
                    put("awing", "9_62"); // A-wing
                    put("awing2", "9_62"); // A-wing
                    put("xwing", "1_146"); // X-wing
                    put("bespin", "5_76"); // Bespin
                    put("yavin", "1_135"); // Yavin 4
                }},
                new HashMap<>() {{
                    put("motti", "1_164"); // Admiral Motti
                }},
                30, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void GeneralWalexBlissexStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("General Walex Blissex", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(1, card.getPower(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getAbility(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getForfeit(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.DEATH_STAR_II);
            add(Icon.PILOT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GENERAL);
        }});
    }

    private VirtualTableScenario GetDeployScenario() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("bespin"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        return scn;
    }

    /** The Force you use to deploy the General to the target. */
    private int GetForceUsedToDeploy(VirtualTableScenario scn, PhysicalCardImpl target, boolean aboard) {
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(4);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard("card"));
        scn.LSChooseCard(target);
        if (aboard)
            scn.LSChoose("Passenger");
        scn.PassAllResponses();
        assertInZone(aboard ? Zone.ATTACHED : Zone.AT_LOCATION, scn.GetLSCard("card"));
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void GeneralWalexBlissexDeploysForTwoLessAboardYourStarCruiser() {
        var scn = GetDeployScenario();
        scn.MoveCardsToLocation(scn.GetLSCard("bespin"), scn.GetLSCard("home"));
        assertEquals(0, GetForceUsedToDeploy(scn, scn.GetLSCard("home"), true));
    }

    @Test
    public void GeneralWalexBlissexDeploysForTwoLessToSiteOfYourStarCruiser() {
        var scn = GetDeployScenario();
        scn.MoveCardsToLocation(scn.GetLSCard("bespin"), scn.GetLSCard("home"));
        scn.MoveLocationToTable(scn.GetLSCard("warroom"));
        assertEquals(0, GetForceUsedToDeploy(scn, scn.GetLSCard("warroom"), false));
    }

    @Test
    public void GeneralWalexBlissexDeploysForFullCostAboardOtherStarship() {
        var scn = GetDeployScenario();
        scn.MoveCardsToLocation(scn.GetLSCard("bespin"), scn.GetLSCard("falcon"));
        assertEquals(2, GetForceUsedToDeploy(scn, scn.GetLSCard("falcon"), true));
    }

    @Test
    public void GeneralWalexBlissexDeploysForTwoLessToSameSiteAsYourAdmiral() {
        var scn = GetDeployScenario();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("ackbar"));
        assertEquals(0, GetForceUsedToDeploy(scn, scn.GetLSStartingLocation(), false));
    }

    @Test
    public void GeneralWalexBlissexDeploysForTwoLessAboardStarshipAtSameLocationAsYourAdmiral() {
        var scn = GetDeployScenario();
        scn.MoveCardsToLocation(scn.GetLSCard("bespin"), scn.GetLSCard("falcon"), scn.GetLSCard("xwing"));
        scn.BoardAsPassenger(scn.GetLSCard("falcon"), scn.GetLSCard("ackbar"));
        assertEquals(0, GetForceUsedToDeploy(scn, scn.GetLSCard("falcon"), true));
    }

    @Test
    public void GeneralWalexBlissexDeploysForFullCostToSiteWithOpponentsAdmiralOnly() {
        var scn = GetDeployScenario();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("motti"));
        assertEquals(2, GetForceUsedToDeploy(scn, scn.GetLSStartingLocation(), false));
    }

    @Test
    public void GeneralWalexBlissexDeploysForFullCostToSiteWithoutAdmiral() {
        var scn = GetDeployScenario();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("ackbar"));
        assertEquals(2, GetForceUsedToDeploy(scn, scn.GetLSStartingLocation(), false));
    }

    @Test
    public void GeneralWalexBlissexDoesNotAddToPowerOfStarshipWhereHeIsPassenger() {
        var scn = GetDeployScenario();
        var falcon = scn.GetLSCard("falcon");
        scn.MoveCardsToLocation(scn.GetLSCard("bespin"), falcon);
        scn.BoardAsPilot(falcon, scn.GetLSCard("ackbar"));
        assertEquals(3, scn.GetPower(falcon));
        scn.BoardAsPassenger(falcon, scn.GetLSCard("card"));
        assertEquals(3, scn.GetPower(falcon));
    }

    @Test
    public void GeneralWalexBlissexAddsOneToPowerAndForfeitOfEachOfYourAWingsAtSameSystem() {
        var scn = GetDeployScenario();
        scn.MoveCardsToLocation(scn.GetLSCard("bespin"), scn.GetLSCard("awing"), scn.GetLSCard("awing2"), scn.GetLSCard("home"));
        int homePower = scn.GetPower(scn.GetLSCard("home"));
        scn.BoardAsPassenger(scn.GetLSCard("home"), scn.GetLSCard("card"));
        for (String name : new String[] {"awing", "awing2"}) {
            assertEquals(3 + 1, scn.GetPower(scn.GetLSCard(name)));
            assertEquals(3 + 1, scn.GetForfeit(scn.GetLSCard(name)));
        }
        assertEquals(homePower, scn.GetPower(scn.GetLSCard("home")));
    }

    @Test
    public void GeneralWalexBlissexAddsToAWingAtRelatedSystemButNotAtUnrelatedSystem() {
        var scn = GetDeployScenario();
        scn.MoveLocationToTable(scn.GetLSCard("yavin"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetLSCard("bespin"), scn.GetLSCard("awing"), scn.GetLSCard("xwing"));
        scn.MoveCardsToLocation(scn.GetLSCard("yavin"), scn.GetLSCard("awing2"));
        assertEquals(4, scn.GetPower(scn.GetLSCard("awing")));
        assertEquals(4, scn.GetForfeit(scn.GetLSCard("awing")));
        assertEquals(3, scn.GetPower(scn.GetLSCard("awing2")));
        assertEquals(3, scn.GetForfeit(scn.GetLSCard("awing2")));
        assertEquals(4, scn.GetForfeit(scn.GetLSCard("xwing")));
    }

    @Test
    public void GeneralWalexBlissexAddsOneToPowerOfStarshipHePilots() {
        var scn = GetDeployScenario();
        var falcon = scn.GetLSCard("falcon");
        scn.MoveCardsToLocation(scn.GetLSCard("bespin"), falcon);
        scn.BoardAsPilot(falcon, scn.GetLSCard("card"));
        assertEquals(3 + 1, scn.GetPower(falcon));
    }
}
