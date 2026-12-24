package com.gempukku.swccgo.cards.set208.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_208_019_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("feeling", "208_19"); // I've Got A Bad Feeling About...
                    put("k2so", "206_5"); // K-2SO
                    put("serper", "3_26"); // Wyron Serper, a spy
                    put("wedge", "15_16"); // Wedge
                }},
                new HashMap<>() {{
                    put("yalnal", "1_261"); // Nevar Yalnal
                    put("fett", "15_157"); // Boba Fett
                    put("garindan", "1_177"); // Garindan, a spy
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void IveGotABadFeelingAboutStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("feeling").getBlueprint();
        assertEquals("I've Got A Bad Feeling About...", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.VIRTUAL_SET_8);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** May the pending Light Side choice from a card pile be made with this card? */
    private boolean LSMayChoose(VirtualTableScenario scn, PhysicalCardImpl card) {
        var shown = scn.LSGetADParamAsList("blueprintId");
        var selectable = scn.LSGetADParamAsList("selectable");
        for (int i = 0; i < shown.size(); ++i) {
            if (shown.get(i).equals(card.getBlueprintId(true)) && selectable.get(i).equals("true"))
                return true;
        }
        return false;
    }

    @Test
    public void IveGotABadFeelingAboutTakesSecurityDroidIntoHandFromReserveDeck() {
        var scn = GetScenario();
        var feeling = scn.GetLSCard("feeling");
        var k2so = scn.GetLSCard("k2so");
        scn.StartGame();
        scn.MoveCardsToLSHand(feeling);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToBottomOfLSReserveDeck(k2so, scn.GetLSCard("wedge"));
        scn.LSPlayCard(feeling, "Take security droid into hand");
        scn.PassAllResponses();
        assertTrue(LSMayChoose(scn, k2so));
        assertFalse(LSMayChoose(scn, scn.GetLSCard("wedge")));
        scn.LSChooseCard(k2so);
        scn.PassAllResponses();
        assertInHand(k2so);
        assertInZone(Zone.USED_PILE, feeling);
    }

    /** May the card make opponent lose 1 Force with K-2SO at this site in the given phase of your turn? */
    private boolean MayMakeOpponentLoseForce(VirtualTableScenario scn, PhysicalCardImpl site, Phase phase) {
        scn.MoveCardsToLSHand(scn.GetLSCard("feeling"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("k2so"));
        scn.SkipToLSTurn(phase);
        return scn.LSCardPlayAvailable(scn.GetLSCard("feeling"), "Make opponent lose 1 Force");
    }

    @Test
    public void IveGotABadFeelingAboutMakesOpponentLoseForceWhenK2SOControlsOpponentsSiteDuringYourControlPhase() {
        var scn = GetScenario();
        scn.StartGame();
        assertTrue(MayMakeOpponentLoseForce(scn, scn.GetDSStartingLocation(), Phase.CONTROL));
        int lost = scn.GetDSLostPileCount();
        scn.LSPlayCard(scn.GetLSCard("feeling"), "Make opponent lose 1 Force");
        scn.PassAllResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        assertEquals(lost + 1, scn.GetDSLostPileCount());
    }

    @Test
    public void IveGotABadFeelingAboutForceLossNeedsOpponentsSiteControlAndControlPhase() {
        var yours = GetScenario();
        yours.StartGame();
        assertFalse(MayMakeOpponentLoseForce(yours, yours.GetLSStartingLocation(), Phase.CONTROL));

        var occupied = GetScenario();
        occupied.StartGame();
        occupied.MoveCardsToLocation(occupied.GetDSStartingLocation(), occupied.GetDSCard("fett"));
        assertFalse(MayMakeOpponentLoseForce(occupied, occupied.GetDSStartingLocation(), Phase.CONTROL));

        var deploy = GetScenario();
        deploy.StartGame();
        assertFalse(MayMakeOpponentLoseForce(deploy, deploy.GetDSStartingLocation(), Phase.DEPLOY));
    }

    /** Dark Side battles K-2SO and this character; may Light Side respond with the card? */
    private boolean MayCancelBattle(VirtualTableScenario scn, String companion) {
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("feeling"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("k2so"), scn.GetLSCard(companion), scn.GetDSCard("fett"), scn.GetDSCard("garindan"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(site, "Initiate battle");
        scn.PassForceUseResponses();
        for (int i = 0; i < 3 && !scn.LSAnyDecisionsAvailable(); ++i)
            scn.DSPass();
        return scn.LSCardPlayAvailable(scn.GetLSCard("feeling"));
    }

    @Test
    public void IveGotABadFeelingAboutCancelsBattleByLosingK2SOWhoIsWithYourSpy() {
        var scn = GetScenario();
        assertTrue(MayCancelBattle(scn, "serper"));
        scn.LSPlayCard(scn.GetLSCard("feeling"));
        scn.PassAllResponses();
        if (scn.LSAnyDecisionsAvailable() && scn.LSHasCardChoiceAvailable(scn.GetLSCard("serper")))
            scn.LSChooseCard(scn.GetLSCard("serper"));
        for (int i = 0; i < 8 && scn.IsActiveBattle(); ++i)
            scn.PassResponses("optional");
        assertFalse(scn.IsActiveBattle());
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("k2so"));
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("serper"));
    }

    @Test
    public void IveGotABadFeelingAboutDoesNotCancelBattleWithoutYourSpyWithK2SO() {
        assertFalse(MayCancelBattle(GetScenario(), "wedge"));
    }

    @Test
    public void IveGotABadFeelingAboutCancelsNevarYalnal() {
        var scn = GetScenario();
        var yalnal = scn.GetDSCard("yalnal");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("feeling"));
        scn.MoveCardsToDSHand(yalnal);
        scn.MoveCardsToLocation(site, scn.GetLSCard("serper"), scn.GetDSCard("garindan"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.PrepareDSDestiny(7);
        scn.DSPlayCard(yalnal);
        for (int i = 0; i < 3 && scn.DSAnyDecisionsAvailable(); ++i) {
            if (scn.DSHasCardChoiceAvailable(scn.GetLSCard("serper")))
                scn.DSChooseCard(scn.GetLSCard("serper"));
            else if (scn.DSHasCardChoiceAvailable(scn.GetDSCard("garindan")))
                scn.DSChooseCard(scn.GetDSCard("garindan"));
            else
                scn.DSPass();
        }
        scn.LSPlayCard(scn.GetLSCard("feeling"));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, yalnal);
        assertAtLocation(site, scn.GetLSCard("serper"));
        assertInZone(Zone.USED_PILE, scn.GetLSCard("feeling"));
    }
}
