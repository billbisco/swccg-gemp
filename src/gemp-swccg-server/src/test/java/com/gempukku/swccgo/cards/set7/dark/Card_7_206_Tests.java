package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_7_206_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("eisley", "1_133");
                    put("tatooine", "1_127");
                }},
                new HashMap<>() {{
                    put("warroom", "1_287");
                    put("trooper1", "1_170");
                    put("trooper2", "1_170");
                    put("tagge", "1_178");
                    put("deathstar", "2_143");
                    put("card", "7_206");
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
    public void SergeantTorentStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();
        assertEquals("Sergeant Torent", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.SPECIAL_EDITION);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEATH_STAR_TROOPER);
        }});
    }


    private int forceUsedToDeploy(VirtualTableScenario scn, PhysicalCardImpl site) {
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.DSActivateForceCheat(4);
        scn.SkipToDSTurn(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(scn.GetDSCard("card"), site);
        assertAtLocation(site, scn.GetDSCard("card"));
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void SergeantTorentDeploysMinus2OnDeathStar() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("warroom"));
        assertEquals(0, forceUsedToDeploy(scn, scn.GetDSCard("warroom")));
    }

    @Test
    public void SergeantTorentDeploysForUsualCostElsewhere() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("warroom"));
        assertEquals(2, forceUsedToDeploy(scn, scn.GetDSStartingLocation()));
    }

    private int totalBattleDestinyWith(String... names) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("card"), scn.GetDSCard("tagge"), scn.GetLSCard("luke"));
        for (String name : names) {
    scn.MoveCardsToLocation(site, scn.GetDSCard(name));
}
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PrepareDSDestiny(3);
        scn.SkipToEndOfPowerSegment(true);
        return scn.GetDSTotalDestiny();
    }

    @Test
    public void SergeantTorentAdds1ToTotalBattleDestinyForEachOtherDeathStarTrooperPresent() {
        var scn = GetScenario();
        assertEquals(3, totalBattleDestinyWith());
        assertEquals(4, totalBattleDestinyWith("trooper1"));
        assertEquals(5, totalBattleDestinyWith("trooper1", "trooper2"));
    }

    private int forceDrainAtMosEisley(boolean torentOnDeathStar, String orbited) {
        var scn = GetScenario();
        var market = scn.GetLSCard("eisley");
        scn.StartGame();
        scn.MoveLocationToTable(market);
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveLocationToTable(scn.GetDSCard("deathstar"));
        scn.MoveLocationToTable(scn.GetDSCard("warroom"));
        scn.GetDSCard("deathstar").setSystemOrbited(orbited);
        scn.MoveCardsToLocation(market, scn.GetDSCard("tagge"));
        scn.MoveCardsToLocation(torentOnDeathStar ? scn.GetDSCard("warroom") : market, scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSForceDrainAt(market);
        scn.PassForceDrainStartResponses();
        return scn.GetForceDrainTotal();
    }

    @Test
    public void SergeantTorentWhileOnDeathStarAdds1ToForceDrainAtBattlegroundRelatedToOrbitedSystem() {
        var scn = GetScenario();
        int usual = forceDrainAtMosEisley(false, "Tatooine");
        assertEquals(usual + 1, forceDrainAtMosEisley(true, "Tatooine"));
        assertEquals(usual, forceDrainAtMosEisley(true, "Yavin 4"));
    }
}
