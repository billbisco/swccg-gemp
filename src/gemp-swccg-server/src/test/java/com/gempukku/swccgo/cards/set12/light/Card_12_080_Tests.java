package com.gempukku.swccgo.cards.set12.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_12_080_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("swamp", "12_80");
                    put("warrior1", "12_7");
                    put("warrior2", "12_7");
                    put("rennek", "6_35");
                }},
                new HashMap<>() {{
                    put("droid", "12_118");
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
    public void NabooSwampStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("swamp").getBlueprint();

        assertEquals("Naboo: Swamp", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.LIGHT_FORCE);
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SWAMP);
        }});
    }

    @Test
    public void NabooSwampHasOneDarkAndOneLightForceIcons() {
        var scn = GetScenario();
        var swamp = scn.GetLSCard("swamp");

        scn.StartGame();
        scn.MoveLocationToTable(swamp);
        assertEquals(1, scn.GetDSIconsOnLocation(swamp));
        assertEquals(1, scn.GetLSIconsOnLocation(swamp));
    }

    @Test
    public void NabooSwampAddsOneToPowerOfYourGungansHere() {
        var scn = GetScenario();
        //test1: a Gungan here, not another alien here
        //test2: not a Gungan at another site
        var swamp = scn.GetLSCard("swamp");
        var warrior1 = scn.GetLSCard("warrior1");
        var warrior2 = scn.GetLSCard("warrior2");
        var rennek = scn.GetLSCard("rennek");

        scn.StartGame();
        scn.MoveLocationToTable(swamp);
        scn.MoveCardsToLocation(swamp, warrior1, rennek);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), warrior2);
        assertEquals(3, scn.GetPower(warrior1)); //test1
        assertEquals(1, scn.GetPower(rennek));
        assertEquals(2, scn.GetPower(warrior2)); //test2
    }

    /** Light Side deploys the card to the given site. Returns the Force used. */
    private int DeployTo(VirtualTableScenario scn, String card, PhysicalCardImpl site) {
        scn.MoveCardsToLSHand(scn.GetLSCard(card));
        scn.EnsureLSForcePile(6);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard(card));
        scn.LSChooseCard(site);
        scn.PassAllResponses();
        assertAtLocation(site, scn.GetLSCard(card));
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void NabooSwampLetsYourGunganDeployForOneLessHere() {
        var scn = GetScenario();
        var swamp = scn.GetLSCard("swamp");

        scn.StartGame();
        scn.MoveLocationToTable(swamp);
        assertEquals(1, DeployTo(scn, "warrior1", swamp));
    }

    @Test
    public void NabooSwampDoesNotReduceDeployCostOfGunganToAnotherSite() {
        var scn = GetScenario();
        var swamp = scn.GetLSCard("swamp");

        scn.StartGame();
        scn.MoveLocationToTable(swamp);
        assertEquals(2, DeployTo(scn, "warrior1", scn.GetLSStartingLocation()));
    }

    @Test
    public void NabooSwampDoesNotReduceDeployCostOfAnotherAlienHere() {
        var scn = GetScenario();
        var swamp = scn.GetLSCard("swamp");

        scn.StartGame();
        scn.MoveLocationToTable(swamp);
        assertEquals(2, DeployTo(scn, "rennek", swamp));
    }

    /** Dark Side's Force drain amount at Swamp. */
    private int DarkForceDrain(VirtualTableScenario scn, String character) {
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("swamp"));
        scn.MoveCardsToLocation(scn.GetLSCard("swamp"), scn.GetDSCard(character));
        return (int) scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetLSCard("swamp"), scn.DS);
    }

    @Test
    public void NabooSwampSubtractsOneFromDarkSideForceDrainWithoutBattleDroidPresent() {
        var scn = GetScenario();

        assertEquals(0, DarkForceDrain(scn, "vader"));
    }

    @Test
    public void NabooSwampDoesNotSubtractFromDarkSideForceDrainWithBattleDroidPresent() {
        var scn = GetScenario();

        assertEquals(1, DarkForceDrain(scn, "droid"));
    }

    @Test
    public void NabooSwampDoesNotSubtractFromLightSideForceDrain() {
        var scn = GetScenario();
        var swamp = scn.GetLSCard("swamp");
        var rennek = scn.GetLSCard("rennek");

        scn.StartGame();
        scn.MoveLocationToTable(swamp);
        scn.MoveCardsToLocation(swamp, rennek);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(swamp);
        scn.PassAllResponses();
        assertEquals(1, scn.GetForceDrainTotal());
    }
}
