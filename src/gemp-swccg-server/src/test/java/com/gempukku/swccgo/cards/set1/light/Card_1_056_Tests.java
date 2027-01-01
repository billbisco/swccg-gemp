package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.decisions.MultipleChoiceAwaitingDecision;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_1_056_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "1_56");
                    put("luke", "1_19");
                    put("leia", "1_17");
                    put("trooper", "1_28");
                    put("chasm", "5_79");
                }},
                new HashMap<>() {{
                    put("tatooine", "1_289");
                    put("garindan", "1_177");
                    put("stormtrooper", "1_194");
                }},
                15, 15,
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
    public void NightfallStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_LOCATION);
        }});
    }

    /** Deploys the card, passes the opponent's action, and returns how much Force that used. The target is null for a card that deploys on table. */
    private int DSForceSpentToDeploy(VirtualTableScenario scn, PhysicalCardImpl card, PhysicalCardImpl target) {
        int before = scn.GetDSForcePileCount();
        scn.DSDeployCard(card);
        if (target != null) {
            scn.DSChooseCard(target);
        }
        scn.PassAllResponses();
        scn.LSPass();
        return before - scn.GetDSForcePileCount();
    }

    @Test
    public void NightfallDeploysOnPlanetSystemAndCausesNighttimeAtRelatedSites() {
        var scn = GetScenario();
        //test1: not on a site
        //test2: related sites only
        var card = scn.GetLSCard("card");
        var tatooine = scn.GetDSCard("tatooine");
        var chasm = scn.GetLSCard("chasm");
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(tatooine);
        scn.MoveLocationToTable(chasm);
        scn.MoveCardsToLSHand(card);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.IsNighttimeAt(site));
        scn.LSDeployCard(card);
        assertFalse(scn.LSHasCardChoiceAvailable(site)); //test1
        scn.LSChooseCard(tatooine);
        scn.PassAllResponses();
        assertTrue(scn.IsNighttimeAt(site)); //test2
        assertFalse(scn.IsNighttimeAt(chasm)); //test2
    }

    @Test
    public void NightfallLetsSpiesOfBothSidesDeployFreeThere() {
        var scn = GetScenario();
        //test1: Garindan costs 2 without it, nothing with it
        //test2: so does Leia Organa, also a spy
        //test3: Luke pays his 3 in full
        var garindan = scn.GetDSCard("garindan");
        var leia = scn.GetLSCard("leia");
        var luke = scn.GetLSCard("luke");
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToDSHand(garindan);
        scn.EnsureDSForcePile(4);
        scn.SkipToPhase(Phase.DEPLOY);
        assertEquals(2, DSForceSpentToDeploy(scn, garindan, site)); //test1
        scn.AttachCardsTo(scn.GetDSCard("tatooine"), scn.GetLSCard("card"));
        scn.MoveCardsToLSHand(leia, luke);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(5);
        int before = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(leia, site);
        assertEquals(before, scn.GetLSForcePileCount()); //test2
        scn.DSPass();
        scn.LSDeployCardAndPassResponses(luke, site);
        assertEquals(before - 3, scn.GetLSForcePileCount()); //test3
        scn.MoveCardsToDSHand(garindan);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertEquals(0, DSForceSpentToDeploy(scn, garindan, site)); //test1
    }

    @Test
    public void NightfallAddsOneDestinyToPowerForBothSides() {
        var scn = GetScenario();
        //test1: neither trooper (power 1) could draw battle destiny; Dark Side draws 4, Light Side draws 3
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.AttachCardsTo(scn.GetDSCard("tatooine"), scn.GetLSCard("card"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("stormtrooper"), scn.GetLSCard("trooper"));
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.PrepareDSDestiny(4);
        scn.PrepareLSDestiny(3);
        scn.DSInitiateBattle(site);
        scn.PassBattleStartResponses();
        scn.PassWeaponsSegmentActions();
        for (int i = 0; i < 60 && !scn.IsAttritionCalculated(); ++i) {
            if (scn.GetCurrentDecision() instanceof MultipleChoiceAwaitingDecision) {
                scn.PlayerChooseYes(scn.GetDecidingPlayer());
            } else {
                scn.PlayerPass(scn.GetDecidingPlayer());
            }
        }
        assertEquals(1 + 4, scn.GetDSTotalPower()); //test1
        assertEquals(1 + 3, scn.GetLSTotalPower());
    }
}
