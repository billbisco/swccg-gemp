package com.gempukku.swccgo.cards.set13.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_13_002_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("planet", "13_2");
                    put("padme", "11_8");
                    put("luke", "1_19");
                    put("cantina", "1_128");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("alter", "12_145");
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
    public void ARemotePlanetStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("planet").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.REFLECTIONS_III, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REFLECTIONS_III);
            add(Icon.EFFECT);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** The amount of this player's next Force drain at the site. */
    private int DrainTotal(VirtualTableScenario scn, boolean light, PhysicalCardImpl site) {
        if (light) {
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.LSForceDrainAt(site);
        } else {
            scn.SkipToDSTurn(Phase.CONTROL);
            scn.DSForceDrainAt(site);
        }
        scn.PassForceDrainStartResponses();
        return scn.GetForceDrainTotal();
    }

    @Test
    public void ARemotePlanetAddsOneToYourForceDrainsAtEpisodeOneTatooineBattlegroundSites() {
        var scn = GetScenario();
        //test1: 1 + 1 at the [Episode I] Marketplace
        var planet = scn.GetLSCard("planet");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLSSideOfTable(planet);
        scn.MoveCardsToLocation(site, luke);
        assertEquals(2, DrainTotal(scn, true, site)); //test1
    }

    @Test
    public void ARemotePlanetDoesNotAddToYourForceDrainsAtOtherTatooineSites() {
        var scn = GetScenario();
        //test1: the Premiere Cantina, whose drain is 2
        var planet = scn.GetLSCard("planet");
        var luke = scn.GetLSCard("luke");
        var cantina = scn.GetLSCard("cantina");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(planet);
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(cantina, luke);
        assertEquals(2, DrainTotal(scn, true, cantina)); //test1
    }

    @Test
    public void ARemotePlanetDoesNotAddToOpponentsForceDrains() {
        var scn = GetScenario();
        var planet = scn.GetLSCard("planet");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLSSideOfTable(planet);
        scn.MoveCardsToLocation(site, vader);
        assertEquals(1, DrainTotal(scn, false, site));
    }

    /** Dark Side deploys Vader (deploy 6) to the site for exactly this much Force. */
    private void DSDeploysVader(VirtualTableScenario scn, PhysicalCardImpl site, int cost) {
        var planet = scn.GetLSCard("planet");
        var vader = scn.GetDSCard("vader");
        scn.MoveCardsToLSSideOfTable(planet);
        scn.MoveCardsToDSHand(vader);
        scn.EnsureDSForcePile(8);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(vader, site);
        assertEquals(force - cost, scn.GetDSForcePileCount());
    }

    @Test
    public void ARemotePlanetOpponentsCardsWithAbilityDeployForOneLessToEpisodeOneTatooineBattlegroundSites() {
        var scn = GetScenario();

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        DSDeploysVader(scn, site, 5);
    }

    @Test
    public void ARemotePlanetOpponentsCardsWithAbilityDeployForFullCostToOtherTatooineSites() {
        var scn = GetScenario();
        var cantina = scn.GetLSCard("cantina");

        scn.StartGame();
        scn.MoveLocationToTable(cantina);
        DSDeploysVader(scn, cantina, 6);
    }

    @Test
    public void ARemotePlanetYourOwnCardsDeployForFullCost() {
        var scn = GetScenario();
        var planet = scn.GetLSCard("planet");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLSSideOfTable(planet);
        scn.MoveCardsToLSHand(luke);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(5);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(luke, site);
        assertEquals(force - 3, scn.GetLSForcePileCount());
    }

    @Test
    public void ARemotePlanetPadmeAtTatooineBattlegroundSiteReducesOpponentsForceDrainsAtRelatedSites() {
        var scn = GetScenario();
        //test1: any related site, not only an [Episode I] one: 2 - 1 at the Premiere Cantina
        var planet = scn.GetLSCard("planet");
        var padme = scn.GetLSCard("padme");
        var cantina = scn.GetLSCard("cantina");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLSSideOfTable(planet);
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(site, padme);
        scn.MoveCardsToLocation(cantina, vader);
        assertEquals(1, DrainTotal(scn, false, cantina)); //test1
    }

    @Test
    public void ARemotePlanetPadmeElsewhereDoesNotReduceOpponentsForceDrains() {
        var scn = GetScenario();
        //test1: Padme at the Chasm Walkway
        var planet = scn.GetLSCard("planet");
        var padme = scn.GetLSCard("padme");
        var cantina = scn.GetLSCard("cantina");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var chasm = scn.GetLSStartingLocation();
        scn.MoveCardsToLSSideOfTable(planet);
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(chasm, padme);
        scn.MoveCardsToLocation(cantina, vader);
        assertEquals(2, DrainTotal(scn, false, cantina)); //test1
    }

    @Test
    public void ARemotePlanetGoesToUsedPileIfCanceled() {
        var scn = GetScenario();
        //test1: Dark Side draws 1 against Vader's ability of 6
        var planet = scn.GetLSCard("planet");
        var vader = scn.GetDSCard("vader");
        var alter = scn.GetDSCard("alter");

        scn.StartGame();
        var chasm = scn.GetLSStartingLocation();
        scn.MoveCardsToLSSideOfTable(planet);
        scn.MoveCardsToLocation(chasm, vader);
        scn.MoveCardsToDSHand(alter);
        scn.SkipToPhase(Phase.CONTROL);
        scn.PrepareDSDestiny(1);
        scn.DSPlayCard(alter);
        scn.DSChooseCard(planet);
        scn.DSChooseCard(vader);
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, planet); //test1
    }
}
