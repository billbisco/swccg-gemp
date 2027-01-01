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

public class Card_12_018_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("murr", "12_18");
                    put("blaster", "1_152");
                    put("device", "1_35");
                    put("luke", "1_19");
                    put("chewie", "2_3");
                    put("corellian", "2_6");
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
    public void MurrDanodStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("murr").getBlueprint();

        assertEquals("Murr Danod", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(Species.ITHORIAN, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SMUGGLER);
        }});
    }

    /** Deploys the card on the character. Returns the Force used. */
    private int DeployOn(VirtualTableScenario scn, String card, String character) {
        scn.MoveCardsToLSHand(scn.GetLSCard(card));
        scn.EnsureLSForcePile(4);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard(card));
        scn.LSChooseCard(scn.GetLSCard(character));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard(character), scn.GetLSCard(card)));
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void MurrDanodLetsYourWeaponsDeployForOneLessAtSameSite() {
        var scn = GetScenario();
        //test1: Blaster ("Use 1 Force to deploy") costs 0
        var murr = scn.GetLSCard("murr");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), murr, luke);
        assertEquals(0, DeployOn(scn, "blaster", "luke")); //test1
    }

    @Test
    public void MurrDanodLetsYourDevicesDeployForOneLessAtSameSite() {
        var scn = GetScenario();
        var murr = scn.GetLSCard("murr");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), murr, luke);
        assertEquals(CostWithoutMurr("device") - 1, DeployOn(scn, "device", "luke"));
    }

    /** Deploy cost of the card with Murr on another planet. */
    private int CostWithoutMurr(String card) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("murr"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        return DeployOn(scn, card, "luke");
    }

    @Test
    public void MurrDanodDoesNotReduceDeployCostAtAnotherSite() {
        var scn = GetScenario();

        assertEquals(1, CostWithoutMurr("blaster"));
    }

    /** Dark Side draws a battle destiny of 5 (Darth Vader adds 1) in a battle against Murr and the given character. */
    private int OpponentsTotalDestiny(VirtualTableScenario scn, PhysicalCardImpl site, String character) {
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("murr"), scn.GetLSCard(character), scn.GetDSCard("vader"));
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareDSDestiny(5);
        scn.PrepareLSDestiny(3);
        scn.SkipToEndOfPowerSegment(true);
        return scn.GetDSTotalDestiny();
    }

    @Test
    public void MurrDanodSubtractsOneFromOpponentsTotalBattleDestinyForEachLightSideIconWhileWithYourUniqueSmugglerAtExteriorSite() {
        var scn = GetScenario();
        //test1: Marketplace has 1 Light Side icon

        int total = OpponentsTotalDestiny(scn, scn.GetDSStartingLocation(), "chewie");
        assertEquals(1, scn.GetLSIconsOnLocation(scn.GetDSStartingLocation())); //test1
        assertEquals(6 - 1, total);
        assertEquals(3, scn.GetLSTotalDestiny());
    }

    @Test
    public void MurrDanodDoesNotSubtractFromTotalBattleDestinyWithNonSmuggler() {
        var scn = GetScenario();

        assertEquals(6, OpponentsTotalDestiny(scn, scn.GetDSStartingLocation(), "luke"));
    }

    @Test
    public void MurrDanodDoesNotSubtractFromTotalBattleDestinyWithNonUniqueSmuggler() {
        var scn = GetScenario();

        assertEquals(6, OpponentsTotalDestiny(scn, scn.GetDSStartingLocation(), "corellian"));
    }

    @Test
    public void MurrDanodDoesNotSubtractFromTotalBattleDestinyAtInteriorSite() {
        var scn = GetScenario();

        assertEquals(6, OpponentsTotalDestiny(scn, scn.GetLSStartingLocation(), "chewie"));
    }
}
