package com.gempukku.swccgo.cards.set217.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** My Parents Were Strong */
public class Card_217_041_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "217_41"); // My Parents Were Strong
                    put("course", "217_27"); // Ajan Kloss: Training Course
                    put("falcon", "204_35");
                    put("tatooine", "1_127");
                    put("rey", "204_9"); // Rey
                    put("luke", "1_19"); // Luke Skywalker
                    put("destiny", "1_146"); // X-wing
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void MyParentsWereStrongStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("My Parents Were Strong", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.EPISODE_VII);
            add(Icon.VIRTUAL_SET_17);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_SITE);
        }});
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
    }

    @Test
    public void MyParentsWereStrongFalconStackedHereFromOutsideDeckMayDeployAsIfFromHand() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveLocationToTable(scn.GetLSCard("course"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"), scn.GetLSCard("rey"));
        scn.SkipToLSTurn();
        scn.LSActivateForceCheat(10);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardToZone(VirtualTableScenario.LS, scn.GetLSCard("falcon"), Zone.OUTSIDE_OF_DECK);
        scn.LSDeployCard(scn.GetLSCard("card"));
        scn.LSChooseCard(scn.GetLSCard("course"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("course"), scn.GetLSCard("card")));
        assertTrue(scn.IsStackedOn(scn.GetLSCard("card"), scn.GetLSCard("falcon")));
        scn.DSPass();
        assertTrue(scn.LSDeployAvailable(scn.GetLSCard("falcon")));
    }

    @Test
    public void MyParentsWereStrongReyIsASkywalker() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("course"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("rey"));
        assertFalse(Filters.Skywalker.accepts(scn.game(), scn.GetLSCard("rey")));
        scn.AttachCardsTo(scn.GetLSCard("course"), scn.GetLSCard("card"));
        assertTrue(Filters.Skywalker.accepts(scn.game(), scn.GetLSCard("rey")));
    }

    private VirtualTableScenario GetBattle(String character) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("course"));
        scn.AttachCardsTo(scn.GetLSCard("course"), scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard(character), scn.GetDSCard("vader"));
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.LS, scn.GetDSStartingLocation());
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("destiny"));
        scn.PassWeaponsSegmentActions();
        return scn;
    }

    @Test
    public void MyParentsWereStrongOncePerBattleInvolvingReyMayTakeJustDrawnDestinyIntoHand() {
        var scn = GetBattle("rey");
        scn.PassResponses("BEFORE_BATTLE_DESTINY_DRAWS");
        scn.LSChooseYes();
        while (!(scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(scn.GetLSCard("card"))))
            scn.PlayerPass(scn.GetDecidingPlayer());
        scn.LSUseCardAction(scn.GetLSCard("card"), "Take destiny card into hand");
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("destiny"));
        scn = GetBattle("luke");
        scn.SkipBattleDestinyDraws(true);
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetLSCard("destiny"));
    }
}
