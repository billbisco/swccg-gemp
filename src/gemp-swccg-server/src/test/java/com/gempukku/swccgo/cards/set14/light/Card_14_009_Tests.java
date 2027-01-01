package com.gempukku.swccgo.cards.set14.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_14_009_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("dams", "14_9");
                    put("kaadu", "14_61");
                    put("fambaa", "14_59");
                    put("eopie", "11_48");
                    put("bantha", "2_76");
                    put("luke", "1_19");
                    put("swamp", "12_80");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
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
    public void DamsDennaStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("dams").getBlueprint();

        assertEquals("Dams Denna", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.THEED_PALACE, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getManeuver(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.THEED_PALACE);
            add(Icon.ALIEN);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void DamsDennaDeploysKaaduFambaaOrEopieToSameSiteFromReserveDeckOnceDuringYourDeployPhase() {
        var scn = GetScenario();
        //test1: these three and no other creature vehicle
        //test2: to his site; once this phase
        //test3: again next turn
        var dams = scn.GetLSCard("dams");
        var kaadu = scn.GetLSCard("kaadu");
        var fambaa = scn.GetLSCard("fambaa");
        var eopie = scn.GetLSCard("eopie");
        var bantha = scn.GetLSCard("bantha");
        var swamp = scn.GetLSCard("swamp");

        scn.StartGame();
        scn.MoveLocationToTable(swamp);
        scn.MoveCardsToLocation(swamp, dams);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(6);
        scn.MoveCardsToTopOfLSReserveDeck(kaadu, fambaa, eopie, bantha);
        scn.LSUseCardAction(dams, "Deploy card from Reserve Deck");
        assertEquals(3, scn.LSGetSelectableCount()); //test1
        scn.LSChooseCard(kaadu);
        scn.PassAllResponses();
        assertAtLocation(swamp, kaadu); //test2
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(dams));
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.LSCardActionAvailable(dams)); //test3
    }

    /** The creature vehicle is forfeited from a battle at the Marketplace. */
    private void LoseCreatureVehicle(VirtualTableScenario scn, PhysicalCardImpl creature) {
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(dsLocation, creature, luke, vader);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(dsLocation);
        scn.SkipToDamageSegment(false);
        scn.LSChooseCard(creature);
        scn.DSPass();
    }

    @Test
    public void DamsDennaMayPlaceCreatureVehicleJustLostFromSameSiteInUsedPile() {
        var scn = GetScenario();
        var dams = scn.GetLSCard("dams");
        var eopie = scn.GetLSCard("eopie");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(dsLocation, dams);
        LoseCreatureVehicle(scn, eopie);
        scn.LSUseCardAction(dams);
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, eopie);
    }

    @Test
    public void DamsDennaMayDeclineToPlaceCreatureVehicleInUsedPile() {
        var scn = GetScenario();
        var dams = scn.GetLSCard("dams");
        var eopie = scn.GetLSCard("eopie");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(dsLocation, dams);
        LoseCreatureVehicle(scn, eopie);
        scn.LSPass();
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, eopie);
    }

    @Test
    public void DamsDennaMayNotPlaceCreatureVehicleLostFromAnotherSiteInUsedPile() {
        var scn = GetScenario();
        var dams = scn.GetLSCard("dams");
        var eopie = scn.GetLSCard("eopie");

        scn.StartGame();
        var lsLocation = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(lsLocation, dams);
        LoseCreatureVehicle(scn, eopie);
        assertInZone(Zone.LOST_PILE, eopie);
    }
}
