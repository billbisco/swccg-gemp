package com.gempukku.swccgo.cards.set6.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_6_120_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper", "1_28");
                    put("luke", "1_19");
                    put("generators", "3_61");
                    put("corridor", "3_58");
                }},
                new HashMap<>() {{
                    put("quarren", "6_120");
                    put("snowtrooper", "3_91");
                    put("bib", "6_98");
                    put("stormtrooper", "1_194");
                    put("warroom", "1_287");
                    put("support", "3_136");
                    put("reinforcements", "1_251");
                    put("alert", "1_246");
                    put("stun", "1_268");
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
    public void QuarrenStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("quarren").getBlueprint();

        assertEquals("Quarren", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        assertEquals(Species.QUARREN, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void QuarrenLetsYourImperialDeployWhereHeIsPresentRegardlessOfLocationDeploymentRestrictions() {
        var scn = GetScenario();
        //test1: Snowtrooper ("Deploys only on Hoth") may deploy to Quarren's site
        //test2: but not to another site
        var quarren = scn.GetDSCard("quarren");
        var snowtrooper = scn.GetDSCard("snowtrooper");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, quarren);
        scn.MoveCardsToDSHand(snowtrooper);
        scn.EnsureDSForcePile(5);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(snowtrooper);
        assertTrue(scn.DSHasCardChoiceAvailable(site)); //test1
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetLSStartingLocation())); //test2
        scn.DSChooseCard(site);
        scn.PassAllResponses();
        assertAtLocation(site, snowtrooper);
    }

    @Test
    public void QuarrenDoesNotHelpImperialDeployWithoutHim() {
        var scn = GetScenario();
        var snowtrooper = scn.GetDSCard("snowtrooper");

        scn.StartGame();
        scn.MoveCardsToDSHand(snowtrooper);
        scn.EnsureDSForcePile(5);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSDeployAvailable(snowtrooper));
    }

    @Test
    public void QuarrenDoesNotHelpAlienIgnoreLocationDeploymentRestrictions() {
        var scn = GetScenario();
        //test1: Bib Fortuna ("Deploys only on Tatooine") may not deploy to Quarren's Cloud City site
        var quarren = scn.GetDSCard("quarren");
        var bib = scn.GetDSCard("bib");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), quarren);
        scn.MoveCardsToDSHand(bib);
        scn.EnsureDSForcePile(5);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(bib);
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetDSStartingLocation()));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetLSStartingLocation())); //test1
    }

    @Test
    public void QuarrenDoesNotHelpImperialDeployToShieldedSite() {
        var scn = GetScenario();
        var generators = scn.GetLSCard("generators");
        var corridor = scn.GetLSCard("corridor");
        var quarren = scn.GetDSCard("quarren");
        var stormtrooper = scn.GetDSCard("stormtrooper");

        scn.StartGame();
        scn.MoveLocationToTable(generators);
        scn.MoveLocationToTable(corridor);
        scn.MoveCardsToLocation(corridor, quarren);
        scn.MoveCardsToDSHand(stormtrooper);
        scn.EnsureDSForcePile(5);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(stormtrooper);
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetDSStartingLocation()));
        assertFalse(scn.DSHasCardChoiceAvailable(corridor));
    }

    @Test
    public void QuarrenMakesTacticalSupportUsedInterruptWhileAtPlanetSite() {
        var scn = GetScenario();
        var quarren = scn.GetDSCard("quarren");
        var snowtrooper = scn.GetDSCard("snowtrooper");
        var support = scn.GetDSCard("support");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), quarren);
        scn.MoveCardsToDSHand(support);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(support);
        scn.PassAllResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        scn.DSChooseCard(snowtrooper);
        scn.PassAllResponses();
        assertInHand(snowtrooper);
        scn.DSPass();
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_USED_PILE, support);
    }

    @Test
    public void QuarrenMakesImperialReinforcementsUsedInterruptWhileAtPlanetSite() {
        var scn = GetScenario();
        var trooper = scn.GetLSCard("trooper");
        var luke = scn.GetLSCard("luke");
        var quarren = scn.GetDSCard("quarren");
        var reinforcements = scn.GetDSCard("reinforcements");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), quarren, trooper, luke);
        scn.MoveCardsToDSHand(reinforcements);
        scn.EnsureDSForcePile(5);
        scn.SkipToPhase(Phase.CONTROL);
        scn.PrepareDSDestiny(0);
        scn.DSPlayCard(reinforcements);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_USED_PILE, reinforcements);
    }

    @Test
    public void QuarrenMakesFullScaleAlertUsedInterruptWhileAtPlanetSite() {
        var scn = GetScenario();
        var quarren = scn.GetDSCard("quarren");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var alert = scn.GetDSCard("alert");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), quarren, stormtrooper);
        scn.MoveCardsToDSHand(alert);
        scn.EnsureDSForcePile(5);
        scn.SkipToPhase(Phase.CONTROL);
        scn.PrepareDSDestiny(0);
        scn.DSPlayCard(alert);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_USED_PILE, alert);
    }

    @Test
    public void QuarrenDoesNotMakeAnotherLostInterruptUsed() {
        var scn = GetScenario();
        var trooper = scn.GetLSCard("trooper");
        var quarren = scn.GetDSCard("quarren");
        var stun = scn.GetDSCard("stun");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), quarren, trooper);
        scn.MoveCardsToDSHand(stun);
        scn.EnsureDSForcePile(5);
        scn.SkipToPhase(Phase.CONTROL);
        scn.PrepareDSDestiny(0);
        scn.DSPlayCard(stun);
        scn.DSChooseCard(trooper);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, stun);
    }

    @Test
    public void QuarrenDoesNotMakeInterruptsUsedWhileNotAtPlanetSite() {
        var scn = GetScenario();
        var quarren = scn.GetDSCard("quarren");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var warroom = scn.GetDSCard("warroom");
        var alert = scn.GetDSCard("alert");

        scn.StartGame();
        scn.MoveLocationToTable(warroom);
        scn.MoveCardsToLocation(warroom, quarren, stormtrooper);
        scn.MoveCardsToDSHand(alert);
        scn.EnsureDSForcePile(5);
        scn.SkipToPhase(Phase.CONTROL);
        scn.PrepareDSDestiny(0);
        scn.DSPlayCard(alert);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, alert);
    }
}
