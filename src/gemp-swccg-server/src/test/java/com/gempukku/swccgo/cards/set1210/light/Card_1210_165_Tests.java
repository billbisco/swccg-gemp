package com.gempukku.swccgo.cards.set1210.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_1210_165_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("gold1", "1210_165");
                }},
                new HashMap<>() {{
                    put("ship", "1_301");
                    put("pilot", "1_165");
                    put("dantooine", "1_282");
                }},
                40, 40,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @org.junit.Test
    public void GoldLeaderInGold1HasTheLatestText() {
        var scn = new com.gempukku.swccgo.framework.VirtualTableScenario(
                new java.util.HashMap<String, String>() {{ put("latest", "1210_165"); }},
                new java.util.HashMap<String, String>() {{  }},
                10, 10,
                com.gempukku.swccgo.framework.StartingSetup.DefaultLSGroundLocation,
                com.gempukku.swccgo.framework.StartingSetup.DefaultDSGroundLocation,
                com.gempukku.swccgo.framework.StartingSetup.NoLSStartingInterrupts,
                com.gempukku.swccgo.framework.StartingSetup.NoDSStartingInterrupts,
                com.gempukku.swccgo.framework.StartingSetup.NoLSShields,
                com.gempukku.swccgo.framework.StartingSetup.NoDSShields,
                com.gempukku.swccgo.framework.VirtualTableScenario.Open);
        var card = scn.GetLSCard("latest").getBlueprint();
        org.junit.Assert.assertEquals("May add 1 pilot or passenger. Permanent pilot is •Dutch, who provides ability of 2. Opponent may not 'react' to here and must first use 1 Force to draw a card for battle destiny here.",
                card.getGameText());
        org.junit.Assert.assertNull(card.getLegacyVersion());
        org.junit.Assert.assertFalse(card.getGameText().contains("pilot aboard is"));
    }

    @Test
    public void GoldLeaderInGold1StatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("gold1").getBlueprint();

        assertEquals("Gold Leader In Gold 1", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(3, card.getManeuver(), scn.epsilon);
        assertEquals(4, card.getHyperspeed(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
            add(Icon.PREMIUM);
            add(Icon.LEGACY_BLOCK_1);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GOLD_SQUADRON);
        }});
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    private void battleAtDantooine(VirtualTableScenario scn, int darkForce) {
        var dantooine = scn.GetDSCard("dantooine");
        scn.StartGame();
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToLocation(dantooine, scn.GetLSCard("gold1"), scn.GetDSCard("ship"));
        scn.BoardAsPilot(scn.GetDSCard("ship"), scn.GetDSCard("pilot"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(dantooine);
        scn.DrainDSForcePileTo(darkForce);
        scn.PrepareDSDestiny(4);
        scn.SkipToPowerSegment();
        scn.PassAllResponses();
        scn.DSChooseYes();
        scn.PassAllResponses();
    }


    @Test
    public void GoldLeaderInGold1PermanentPilotProvidesAbilityOfTwo() {
        var scn = GetScenario();
        var gold1 = scn.GetLSCard("gold1");
        var dantooine = scn.GetDSCard("dantooine");

        scn.StartGame();
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToLocation(dantooine, gold1);
        assertEquals(2, scn.GetLSAbilityAtLocation(dantooine));
        assertTrue(gold1.getBlueprint().hasPersona(Persona.GOLD_1));
    }

    @Test
    public void GoldLeaderInGold1MakesOpponentUseOneForceToDrawBattleDestinyHere() {
        var scn = GetScenario();
        battleAtDantooine(scn, 2);
        int force = scn.GetDSForcePileCount();
        scn.DSExpectDecision("use 1 Force to draw a card for battle destiny");
        scn.DSChooseYes();
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetDSForcePileCount());
        assertEquals(4, scn.GetDSTotalDestiny());
    }

    @Test
    public void GoldLeaderInGold1OpponentWhoDeclinesToUseForceDrawsNoBattleDestiny() {
        var scn = GetScenario();
        battleAtDantooine(scn, 2);
        int force = scn.GetDSForcePileCount();
        scn.DSExpectDecision("use 1 Force to draw a card for battle destiny");
        scn.DSChooseNo();
        scn.PassAllResponses();
        assertEquals(force, scn.GetDSForcePileCount());
        assertEquals(0, scn.GetDSTotalDestiny());
    }

    @Test
    public void GoldLeaderInGold1OpponentWithoutForceDrawsNoBattleDestiny() {
        var scn = GetScenario();
        battleAtDantooine(scn, 0);
        assertEquals(0, scn.GetDSTotalDestiny());
    }
}
