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

public class Card_6_024_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("klatooinian", "6_24");
                    put("luke", "1_19");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("chamber", "6_162");
                    put("entrance", "6_165");
                    put("jabba", "6_109");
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
    public void KlatooinianRevolutionaryStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("klatooinian").getBlueprint();

        assertEquals("Klatooinian Revolutionary", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(Species.KLATOOINIAN, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.JABBAS_PALACE);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private void BattleInitiatedAtChamber(VirtualTableScenario scn, PhysicalCardImpl character) {
        var klatooinian = scn.GetLSCard("klatooinian");
        var luke = scn.GetLSCard("luke");
        var chamber = scn.GetDSCard("chamber");
        var entrance = scn.GetDSCard("entrance");
        scn.StartGame();
        scn.MoveCardsToLSHand(klatooinian);
        scn.MoveLocationToTable(entrance);
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLocation(chamber, character, luke);
        scn.LSActivateForceCheat(6);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(chamber, "Initiate battle");
        scn.PassForceUseResponses();
    }

    @Test
    public void KlatooinianRevolutionaryPowerIsPlusTwoAtJabbasPalaceSite() {
        var scn = GetScenario();
        var klatooinian = scn.GetLSCard("klatooinian");
        var chamber = scn.GetDSCard("chamber");

        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLocation(chamber, klatooinian);
        assertEquals(5, scn.GetPower(klatooinian));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), klatooinian);
        assertEquals(3, scn.GetPower(klatooinian));
    }

    @Test
    public void KlatooinianRevolutionaryMayDeployAsReactToSameSiteAsHutt() {
        var scn = GetScenario();
        var klatooinian = scn.GetLSCard("klatooinian");
        var chamber = scn.GetDSCard("chamber");
        var jabba = scn.GetDSCard("jabba");

        BattleInitiatedAtChamber(scn, jabba);
        scn.LSPlayCard(klatooinian);
        scn.LSChooseCard(chamber);
        scn.PassAllResponses();
        assertAtLocation(chamber, klatooinian);
        assertTrue(scn.IsParticipatingInBattle(klatooinian));
    }

    @Test
    public void KlatooinianRevolutionaryMayMoveAsReactToSameSiteAsHutt() {
        var scn = GetScenario();
        var klatooinian = scn.GetLSCard("klatooinian");
        var luke = scn.GetLSCard("luke");
        var chamber = scn.GetDSCard("chamber");
        var entrance = scn.GetDSCard("entrance");
        var jabba = scn.GetDSCard("jabba");

        scn.StartGame();
        scn.MoveLocationToTable(entrance);
        scn.MoveLocationToTable(chamber);
        assertTrue(scn.IsAdjacentTo(entrance, chamber));
        scn.MoveCardsToLocation(chamber, jabba, luke);
        scn.MoveCardsToLocation(entrance, klatooinian);
        scn.LSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(chamber, "Initiate battle");
        scn.PassForceUseResponses();
        scn.LSUseCardAction(klatooinian);
        scn.LSChooseCard(chamber);
        scn.PassAllResponses();
        assertAtLocation(chamber, klatooinian);
        assertTrue(scn.IsParticipatingInBattle(klatooinian));
    }

    @Test
    public void KlatooinianRevolutionaryMayNotDeployAsReactToSiteWithoutHutt() {
        var scn = GetScenario();
        var klatooinian = scn.GetLSCard("klatooinian");
        var vader = scn.GetDSCard("vader");

        BattleInitiatedAtChamber(scn, vader);
        scn.LSExpectDecision("BATTLE_INITIATED");
        assertFalse(scn.LSCardActionAvailable(klatooinian));
    }
}
