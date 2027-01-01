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

public class Card_7_210_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("urrur", "7_210");
                    put("canyon", "106_18");
                    put("raider", "1_196");
                    put("leader", "2_108");
                    put("djas", "1_171");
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
    public void UrRurStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("urrur").getBlueprint();

        assertEquals("Ur'Ru'r", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        assertEquals(Species.TUSKEN_RAIDER, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.SPECIAL_EDITION);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private int BattleDestinyTotal(VirtualTableScenario scn, PhysicalCardImpl site) {
        var luke = scn.GetLSCard("luke");
        var djas = scn.GetDSCard("djas");
        scn.MoveCardsToLocation(site, djas, luke);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareDSDestiny(1);
        scn.PrepareLSDestiny(1);
        scn.SkipToEndOfPowerSegment(true);
        assertEquals(1, scn.GetLSTotalDestiny());
        return scn.GetDSTotalDestiny();
    }

    @Test
    public void UrRurDeploysOnlyOnTatooine() {
        var scn = GetScenario();
        var urrur = scn.GetDSCard("urrur");

        scn.StartGame();
        scn.MoveCardsToDSHand(urrur);
        scn.DSActivateForceCheat(5);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(urrur);
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetDSStartingLocation()));
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetLSStartingLocation()));
    }

    @Test
    public void UrRurAddsTwoToYourBattleDestinyDrawsAtTuskenCanyon() {
        var scn = GetScenario();
        var urrur = scn.GetDSCard("urrur");
        var canyon = scn.GetDSCard("canyon");

        scn.StartGame();
        scn.MoveLocationToTable(canyon);
        scn.MoveCardsToLocation(canyon, urrur);
        assertEquals(3, BattleDestinyTotal(scn, canyon));
    }

    @Test
    public void UrRurAddsTwoAtOtherTatooineSiteWhereYouHaveTuskenRaider() {
        var scn = GetScenario();
        var urrur = scn.GetDSCard("urrur");
        var canyon = scn.GetDSCard("canyon");
        var raider = scn.GetDSCard("raider");

        scn.StartGame();
        scn.MoveLocationToTable(canyon);
        scn.MoveCardsToLocation(canyon, urrur);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), raider);
        assertEquals(3, BattleDestinyTotal(scn, scn.GetDSStartingLocation()));
    }

    @Test
    public void UrRurAddsNothingAtTatooineSiteWithoutYourTuskenRaider() {
        var scn = GetScenario();
        var urrur = scn.GetDSCard("urrur");
        var canyon = scn.GetDSCard("canyon");

        scn.StartGame();
        scn.MoveLocationToTable(canyon);
        scn.MoveCardsToLocation(canyon, urrur);
        assertEquals(1, BattleDestinyTotal(scn, scn.GetDSStartingLocation()));
    }

    @Test
    public void UrRurAddsNothingAtSiteOfAnotherPlanet() {
        var scn = GetScenario();
        var urrur = scn.GetDSCard("urrur");
        var canyon = scn.GetDSCard("canyon");
        var raider = scn.GetDSCard("raider");

        scn.StartGame();
        scn.MoveLocationToTable(canyon);
        scn.MoveCardsToLocation(canyon, urrur);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), raider);
        assertEquals(1, BattleDestinyTotal(scn, scn.GetLSStartingLocation()));
    }

    @Test
    public void UrRurAddsTwoWhileAtSameTatooineSiteAsURoRRuRRR() {
        var scn = GetScenario();
        var urrur = scn.GetDSCard("urrur");
        var leader = scn.GetDSCard("leader");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), urrur, leader);
        assertEquals(3, BattleDestinyTotal(scn, scn.GetDSStartingLocation()));
    }

    @Test
    public void UrRurAddsNothingAtAnotherTatooineSiteWithoutURoRRuRRR() {
        var scn = GetScenario();
        var urrur = scn.GetDSCard("urrur");
        var raider = scn.GetDSCard("raider");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), urrur, raider);
        assertEquals(1, BattleDestinyTotal(scn, scn.GetDSStartingLocation()));
    }
}
