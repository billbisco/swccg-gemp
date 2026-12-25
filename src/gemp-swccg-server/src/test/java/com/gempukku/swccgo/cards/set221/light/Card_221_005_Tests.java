package com.gempukku.swccgo.cards.set221.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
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

/** I Can't Believe He's Gone */
public class Card_221_005_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "221_5"); // I Cant Believe Hes Gone
                    put("communing", "216_24"); // Communing
                    put("kenobi", "216_36"); // Master Kenobi
                    put("luke", "1_19"); // Luke Skywalker
                    put("boshek", "1_4"); // BoShek
                    put("ben", "1_100"); // Old Ben
                }},
                new HashMap<>() {{
                    put("trooper", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ICantBelieveHesGoneStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("I Can't Believe He's Gone", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.TATOOINE);
            add(Icon.VIRTUAL_SET_21);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
    }

    private VirtualTableScenario GetSetUp(boolean communing) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("communing"));
        if (communing)
            scn.StackCardsOn(scn.GetLSCard("communing"), scn.GetLSCard("kenobi"));
        return scn;
    }

    @Test
    public void ICantBelieveHesGoneDeploysOnTableOnlyIfObiWanCommuning() {
        var scn = GetSetUp(true);
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPlayCard(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("card"));
        scn = GetSetUp(false);
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSDeployAvailable(scn.GetLSCard("card")));
    }

    private VirtualTableScenario GetBattle(String character) {
        var scn = GetSetUp(true);
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard(character), scn.GetDSCard("trooper"));
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.LS, scn.GetDSStartingLocation());
        return scn;
    }

    @Test
    public void ICantBelieveHesGoneOncePerBattleInvolvingRebelMayActivateOneForceOrAddOneToBattleDestiny() {
        var scn = GetBattle("luke");
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("card"), "Activate 1 Force");
        scn.PassAllResponses();
        assertEquals(force + 1, scn.GetLSForcePileCount());
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card"), "Activate 1 Force"));
        scn = GetBattle("luke");
        scn.PrepareLSDestiny(4);
        scn.PrepareDSDestiny(0);
        scn.PassWeaponsSegmentActions();
        scn.PassResponses("BEFORE_BATTLE_DESTINY_DRAWS");
        scn.LSChooseYes();
        while (!(scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(scn.GetLSCard("card"), "Add 1")))
            scn.PlayerPass(scn.GetDecidingPlayer());
        scn.LSUseCardAction(scn.GetLSCard("card"), "Add 1");
        scn.PassAllResponses();
        assertEquals(4 + 1, scn.GetLSTotalDestiny());
        scn = GetBattle("boshek");
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card"), "Activate 1 Force"));
    }

    @Test
    public void ICantBelieveHesGoneOncePerGameMayTakeOldBenIntoHandOrRetrieveIt() {
        var scn = GetSetUp(true);
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("ben"));
        scn.LSUseCardAction(scn.GetLSCard("card"), "Upload Old Ben");
        scn.LSChooseCard(scn.GetLSCard("ben"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("ben"));
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card"), "Old Ben"));
        scn = GetSetUp(true);
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("card"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("ben"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(scn.GetLSCard("card"), "Retrieve Old Ben");
        scn.PassAllResponses();
        scn.LSChooseCard(scn.GetLSCard("ben"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetLSCard("ben"));
    }
}
