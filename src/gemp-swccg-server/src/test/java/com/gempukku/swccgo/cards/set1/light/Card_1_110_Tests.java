package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1_110_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("skywalkers", "1_110");
                    put("luke", "1_19");
                    put("leia", "1_17");
                    put("han", "1_11");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                    put("barrier", "1_249");
                    put("wrongturn", "1_232");
                    put("bridge", "2_138");
                    put("core", "1_283");
                    put("corridor", "1_284");
                }},
                10, 10,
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
    public void SkywalkersStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("skywalkers").getBlueprint();

        assertEquals("Skywalkers", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals("Luke and Leia escaped to an unused portion of the Death Star, evading security checkpoints. At a retracted bridge, they swung across on a grappling line through enemy fire.", card.getLore());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(Rarity.R1, card.getRarity());
    }

    private VirtualTableScenario battleWith(String... rebels) {
        var scn = GetScenario();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("skywalkers"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("trooper"), scn.GetDSFiller(1));
        for(String rebel : rebels)
            scn.MoveCardsToLocation(site, scn.GetLSCard(rebel));
        scn.LSActivateForceCheat(3);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        return scn;
    }

    @Test
    public void SkywalkersAddsTwoBattleDestinyWithLukeAndLeiaInBattle() {
        var scn = battleWith("luke", "leia");
        int draws = scn.GetLSBattleDestinyCount();
        scn.LSPlayCardAndPassResponses(scn.GetLSCard("skywalkers"), "Add two battle destiny");
        assertEquals(draws + 2, scn.GetLSBattleDestinyCount());
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("skywalkers"));
    }

    @Test
    public void SkywalkersNeedsBothLukeAndLeiaInBattle() {
        var scn = battleWith("luke", "han");
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("skywalkers")));
    }

    @Test
    public void SkywalkersCancelsImperialBarrier() {
        var scn = GetScenario();
        var barrier = scn.GetDSCard("barrier");
        var luke = scn.GetLSCard("luke");
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("skywalkers"), luke);
        scn.MoveCardsToDSHand(barrier);
        scn.MoveCardsToLocation(site, scn.GetDSCard("trooper"));
        scn.LSActivateForceCheat(5);
        scn.DSActivateForceCheat(3);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(luke);
        scn.LSChooseCard(site);
        scn.PassForceUseResponses();
        scn.DSPlayCard(barrier);
        scn.PassForceUseResponses();
        scn.LSPlayCard(scn.GetLSCard("skywalkers"));
        scn.PassAllResponses();
        scn.SkipToPhase(Phase.BATTLE);
        assertTrue(scn.LSCanInitiateBattle(site));
    }

    @Test
    public void SkywalkersCancelsWrongTurnOnTable() {
        var scn = GetScenario();
        var wrongTurn = scn.GetDSCard("wrongturn");
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("skywalkers"));
        scn.MoveCardsToLSSideOfTable(wrongTurn);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(scn.GetLSCard("skywalkers"), "Cancel");
        scn.LSChooseCard(wrongTurn);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, wrongTurn);
    }

    @Test
    public void SkywalkersCancelsRetractTheBridge() {
        var scn = GetScenario();
        var bridge = scn.GetDSCard("bridge");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("core"));
        scn.MoveLocationToTable(scn.GetDSCard("corridor"));
        scn.MoveCardsToLSHand(scn.GetLSCard("skywalkers"));
        scn.MoveCardsToDSHand(bridge);
        scn.DSActivateForceCheat(6);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPlayCard(bridge);
        scn.PassForceUseResponses();
        assertTrue(scn.LSCardPlayAvailable(scn.GetLSCard("skywalkers")));
        scn.LSPlayCard(scn.GetLSCard("skywalkers"));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, bridge, scn.GetLSCard("skywalkers"));
        assertTrue(scn.AwaitingLSDeployPhaseActions());
    }
}
