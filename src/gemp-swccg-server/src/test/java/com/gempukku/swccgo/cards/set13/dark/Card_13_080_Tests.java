package com.gempukku.swccgo.cards.set13.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_13_080_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("sando", "13_41");
                    put("luke", "1_19");
                    put("trooper", "1_28");
                    put("trooper2", "1_28");
                }},
                new HashMap<>() {{
                    put("opee", "13_80");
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
    public void OpeeSeaKillerStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("opee").getBlueprint();

        assertEquals("Opee Sea Killer", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.REFLECTIONS_III, card.getExpansionSet());
        assertEquals(Rarity.PM, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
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

    @Test
    public void OpeeSeaKillerCancelsSandoAquaMonsterOnTableAndAsItIsPlayed() {
        var scn = GetScenario();
        var opee = scn.GetDSCard("opee");
        var sando = scn.GetLSCard("sando");

        scn.StartGame();
        scn.MoveCardsToLSHand(sando);
        scn.MoveCardsToDSSideOfTable(opee);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(sando);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, sando);

        var scn2 = GetScenario();
        var sando2 = scn2.GetLSCard("sando");
        var opee2 = scn2.GetDSCard("opee");
        scn2.StartGame();
        scn2.MoveCardsToLSSideOfTable(sando2);
        scn2.MoveCardsToDSHand(opee2);
        scn2.SkipToDSTurn(Phase.DEPLOY);
        scn2.DSDeployCard(opee2);
        scn2.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, opee2);
        assertInZone(Zone.LOST_PILE, sando2);
    }

    private void opponentDrawsBattleDestiny(VirtualTableScenario scn, PhysicalCardImpl drawn) {
        var opee = scn.GetDSCard("opee");
        var vader = scn.GetDSCard("vader");
        var luke = scn.GetLSCard("luke");
        var site = scn.GetLSStartingLocation();

        scn.MoveCardsToDSSideOfTable(opee);
        scn.MoveCardsToLocation(site, vader, luke);
        scn.LSActivateForceCheat(1);
        scn.StartBattleAndSkipToWeaponsSegment(site);
        scn.SkipToPowerSegment();
        scn.MoveCardsToTopOfLSReserveDeck(drawn);
        scn.PassResponses("BEFORE_BATTLE_DESTINY_DRAWS");
        scn.LSChooseYes();
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
    }

    @Test
    public void OpeeSeaKillerMayPlaceOpponentsBattleDestinyHere() {
        var scn = GetScenario();
        var opee = scn.GetDSCard("opee");
        var trooper = scn.GetLSCard("trooper");

        scn.StartGame();
        opponentDrawsBattleDestiny(scn, trooper);
        scn.DSUseCardAction(opee, "Stack");
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(opee, trooper));
    }

    @Test
    public void OpeeSeaKillerPlacesBothCardsInLostPileWhenOpponentDrawsTheSameTitle() {
        var scn = GetScenario();
        var opee = scn.GetDSCard("opee");
        var trooper = scn.GetLSCard("trooper");
        var trooper2 = scn.GetLSCard("trooper2");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(opee);
        scn.StackCardsOn(opee, trooper2);
        opponentDrawsBattleDestiny(scn, trooper);
        scn.DSChooseCard(trooper);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, trooper, trooper2);
    }
}
