package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Tauntaun Bones */
public class Card_3_038_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "3_38"); // Tauntaun Bones
                    put("leia", "1_17"); // Leia Organa
                }},
                new HashMap<>() {{
                    put("motti", "1_164"); // Admiral Motti
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void TauntaunBonesStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Tauntaun Bones", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.HOTH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void TauntaunBonesDeploysOnTableForOneForce() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("card"));
        assertEquals(force - 1, scn.GetLSForcePileCount());
    }

    /** Dark Side draws the given battle destiny; Light Side has a card in Used and Lost Pile and Leia in hand. */
    private VirtualTableScenario GetOpponentsDestiny(int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("motti"), scn.GetDSFiller(1), scn.GetLSFiller(1));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.MoveCardsToLSHand(scn.GetLSCard("leia"));
        scn.MoveCardsToTopOfLSUsedPile(scn.GetLSFiller(2));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSFiller(3));
        scn.PrepareDSDestiny(destiny);
        scn.PassWeaponsSegmentActions();
        scn.PassResponses("BEFORE_BATTLE_DESTINY_DRAWS");
        scn.DSChooseYes();
        scn.PassAllResponses();
        return scn;
    }
    @Test
    public void TauntaunBonesPutsTopCardOfUsedPileInHandOnZero() {
        var scn = GetOpponentsDestiny(0);
        assertInHand(scn.GetLSFiller(2));
    }
    @Test
    public void TauntaunBonesLosesOneForceOnOne() {
        var scn = GetOpponentsDestiny(1);
        assertTrue(scn.AwaitingLSForceLossPayment());
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(1 + 1, scn.GetLSLostPileCount());
    }
    @Test
    public void TauntaunBonesActivatesOneForceOnTwo() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("motti"), scn.GetDSFiller(1), scn.GetLSFiller(1));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.PrepareDSDestiny(2);
        int force = scn.GetLSForcePileCount();
        scn.PassWeaponsSegmentActions();
        scn.PassResponses("BEFORE_BATTLE_DESTINY_DRAWS");
        scn.DSChooseYes();
        scn.PassAllResponses();
        assertEquals(force + 1, scn.GetLSForcePileCount());
    }
    @Test
    public void TauntaunBonesIsLostOnThree() {
        var scn = GetOpponentsDestiny(3);
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("card"));
    }
    @Test
    public void TauntaunBonesRetrievesTopLostCardOnFour() {
        var scn = GetOpponentsDestiny(4);
        assertEquals(0, scn.GetLSLostPileCount());
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetLSFiller(3));
    }
    @Test
    public void TauntaunBonesDeploysCharacterForFreeOnFive() {
        var scn = GetOpponentsDestiny(5);
        int force = scn.GetLSForcePileCount();
        scn.LSExpectDecision("Choose where to deploy");
        scn.LSChooseCard(scn.GetLSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSStartingLocation(), scn.GetLSCard("leia"));
        assertEquals(force, scn.GetLSForcePileCount());
    }
    @Test
    public void TauntaunBonesDoesNothingOnSix() {
        var scn = GetOpponentsDestiny(6);
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("card"));
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetLSFiller(2));
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSFiller(3));
        assertInHand(scn.GetLSCard("leia"));
    }
}
