package com.gempukku.swccgo.cards.set3.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_3_092_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("officer", "3_92");
                    put("snowtrooper", "3_91");
                    put("trooper", "1_194");
                    put("snowtrooper2", "3_91");
                    put("eisley", "1_295");
                    put("plains", "3_148");
                    put("ridge", "3_149");
                    put("vader", "1_168");
                }},
                20,
                20,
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
    public void SnowtrooperOfficerStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("officer").getBlueprint();

        assertEquals("Snowtrooper Officer", card.getTitle());
        assertEquals(Uniqueness.RESTRICTED_3, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.HOTH);
            add(Icon.IMPERIAL);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SNOWTROOPER);
        }});
    }

    @Test
    public void SnowtrooperOfficerDeploysOnlyOnHothButMayMoveElsewhere() {
        var scn = GetScenario();
        var officer = scn.GetDSCard("officer");
        var plains = scn.GetDSCard("plains");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(plains);
        scn.MoveCardsToDSHand(officer);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(5);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(officer);
        assertTrue(scn.DSHasCardChoiceAvailable(plains));
        assertTrue(scn.DSHasCardChoiceNotAvailable(dsSite));
        scn.DSChooseCard(plains);
        scn.PassAllResponses();
        assertAtLocation(plains, officer);
    }

    @Test
    public void SnowtrooperOfficerSnowtroopersDeployMinusOneToSameSite() {
        var scn = GetScenario();
        var officer = scn.GetDSCard("officer");
        var snowtrooper = scn.GetDSCard("snowtrooper");
        var trooper = scn.GetDSCard("trooper");
        var snowtrooper2 = scn.GetDSCard("snowtrooper2");
        var plains = scn.GetDSCard("plains");
        var ridge = scn.GetDSCard("ridge");

        //test1: snowtrooper to another Hoth site; test2: snowtrooper to same site; test3: other trooper to same site
        scn.StartGame();
        scn.MoveLocationToTable(plains);
        scn.MoveLocationToTable(ridge);
        scn.MoveCardsToLocation(plains, officer);
        scn.MoveCardsToDSHand(snowtrooper, snowtrooper2, trooper);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(8);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(snowtrooper, ridge);
        assertEquals(force - 2, scn.GetDSForcePileCount()); //test1
        scn.LSPass();
        scn.DSDeployCardAndPassResponses(snowtrooper2, plains);
        assertEquals(force - 3, scn.GetDSForcePileCount()); //test2
        scn.LSPass();
        scn.DSDeployCardAndPassResponses(trooper, plains);
        assertEquals(force - 4, scn.GetDSForcePileCount()); //test3
    }

    private VirtualTableScenario LightSideBattlesOfficer(boolean onHoth) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("plains"));
        scn.MoveLocationToTable(scn.GetDSCard("ridge"));
        scn.MoveLocationToTable(scn.GetDSCard("eisley"));
        var battleSite = scn.GetDSCard(onHoth ? "plains" : "eisley");
        var fromSite = onHoth ? scn.GetDSCard("ridge") : scn.GetDSStartingLocation();
        assertTrue(scn.IsAdjacentTo(battleSite, fromSite));
        scn.MoveCardsToLocation(battleSite, scn.GetDSCard("officer"), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(fromSite, scn.GetDSCard("trooper"), scn.GetDSCard("vader"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureDSForcePile(3);
        scn.LSInitiateBattle(battleSite);
        scn.PassForceUseResponses();
        return scn;
    }

    @Test
    public void SnowtrooperOfficerAllowsYourTroopersToMoveAsReactToSameHothSite() {
        //test1: only troopers; test2: moves into the battle
        var scn = LightSideBattlesOfficer(true);
        var officer = scn.GetDSCard("officer");
        var trooper = scn.GetDSCard("trooper");
        var plains = scn.GetDSCard("plains");
        scn.DSUseCardAction(officer);
        scn.DSChooseCard(trooper);
        scn.PassAllResponses();
        assertAtLocation(plains, trooper); //test2
    }

    @Test
    public void SnowtrooperOfficerDoesNotAllowReactToSiteThatIsNotOnHoth() {
        var scn = LightSideBattlesOfficer(false);
        var trooper = scn.GetDSCard("trooper");
        var dsSite = scn.GetDSStartingLocation();
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertAtLocation(dsSite, trooper);
    }
}
