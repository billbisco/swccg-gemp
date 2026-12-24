package com.gempukku.swccgo.cards.set6.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_6_047_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("yoxgit", "6_47");
                    put("chamber", "6_81");
                    put("blaster", "1_152");
                    put("device", "1_35");
                    put("luke", "1_19");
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
    public void YoxgitStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("yoxgit").getBlueprint();

        assertEquals("Yoxgit", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(Species.UGNAUGHT, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Force used to deploy Yoxgit to the site. */
    private int DeployTo(VirtualTableScenario scn, PhysicalCardImpl site) {
        var yoxgit = scn.GetLSCard("yoxgit");
        var chamber = scn.GetLSCard("chamber");
        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLSHand(yoxgit);
        scn.EnsureLSForcePile(4);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(yoxgit, site);
        assertAtLocation(site, yoxgit);
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void YoxgitDeploysFreeToCloudCityOrJabbasPalaceSite() {
        var scn = GetScenario();
        //test1: Cloud City
        //test2: Jabba's Palace
        //test3: another Tatooine site
        assertEquals(0, DeployTo(scn, scn.GetLSStartingLocation())); //test1
        var other = GetScenario();
        assertEquals(0, DeployTo(other, other.GetLSCard("chamber"))); //test2
        other = GetScenario();
        assertEquals(2, DeployTo(other, other.GetDSStartingLocation())); //test3
    }

    @Test
    public void YoxgitPowerIsPlusTwoOnCloudCity() {
        var scn = GetScenario();
        var yoxgit = scn.GetLSCard("yoxgit");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), yoxgit);
        assertEquals(1, scn.GetPower(yoxgit));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), yoxgit);
        assertEquals(1 + 2, scn.GetPower(yoxgit));
    }

    @Test
    public void YoxgitTakesWeaponOrDeviceIntoHandFromLostPileForThreeForceOncePerControlPhase() {
        var scn = GetScenario();
        var yoxgit = scn.GetLSCard("yoxgit");
        var blaster = scn.GetLSCard("blaster");
        var device = scn.GetLSCard("device");
        var luke = scn.GetLSCard("luke");
        //test1: only a weapon or device
        //test2: 3 Force
        //test3: once per control phase
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), yoxgit);
        scn.MoveCardsToTopOfLSLostPile(blaster, device, luke);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(6);
        scn.SkipToLSTurn(Phase.CONTROL);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(yoxgit, "Take card into hand from Lost Pile");
        scn.PassAllResponses();
        assertTrue(Selectable(scn, VirtualTableScenario.LS, blaster));
        assertTrue(Selectable(scn, VirtualTableScenario.LS, device));
        assertEquals(2, scn.LSGetSelectableCount()); //test1
        scn.LSChooseCard(device);
        scn.PassAllResponses();
        assertInHand(device);
        assertEquals(3, force - scn.GetLSForcePileCount()); //test2
        scn.DSPass();
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardActionAvailable(yoxgit)); //test3
    }

    /** Whether the card is among those the player may choose from the cards shown. */
    private boolean Selectable(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        String[] shown = scn.GetADParam(player, "blueprintId");
        String[] selectable = scn.GetADParam(player, "selectable");
        for (int i = 0; i < shown.length; ++i) {
            if (shown[i].equals(card.getBlueprintId(true)) && selectable[i].equals("true"))
                return true;
        }
        return false;
    }
}
