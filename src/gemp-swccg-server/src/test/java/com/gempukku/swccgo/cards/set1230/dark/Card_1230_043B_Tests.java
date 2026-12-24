package com.gempukku.swccgo.cards.set1230.dark;

import com.gempukku.swccgo.common.CardSubtype;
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
import com.gempukku.swccgo.logic.modifiers.querying.Deploy;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1230_043B_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("leia", "1_17");
                    put("audience", "6_81");
                    put("xwing", "1_147");
                }},
                new HashMap<>() {{
                    put("none", "1230_43");
                    put("guard", "1_194");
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
    public void StatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("none").getBlueprint();
        assertEquals("None Shall Pass", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{ add(CardType.INTERRUPT); }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.INTERRUPT);
            add(Icon.LEGACY_BLOCK_3);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_3, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void CardStaysInHandUntilPlayed() {
        var scn = GetScenario();
        var card = scn.GetDSCard("none");
        scn.StartGame();
        scn.MoveCardsToDSHand(card);
        scn.SkipToDSTurn();
        assertEquals(Zone.HAND, card.getZone());
        assertEquals(5, scn.GetDestiny(card), scn.epsilon);
    }

    private VirtualTableScenario Deploy(String card, boolean toPalace, int force) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("audience"));
        scn.MoveCardsToDSHand(scn.GetDSCard("none"));
        scn.MoveCardsToLSHand(scn.GetLSCard(card));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSActivateForceCheat(5);
        scn.EnsureDSForcePile(1);
        scn.DrainDSForcePileTo(force);
        scn.LSDeployCard(scn.GetLSCard(card));
        scn.LSChooseCard(toPalace ? scn.GetLSCard("audience") : scn.GetLSStartingLocation());
        return scn;
    }

    private boolean Offered(VirtualTableScenario scn) {
        for (int i = 0; i < 20 && scn.GetCurrentDecision().getText().toLowerCase().contains("optional response"); i++) {
            if (scn.GetDecidingPlayer().equals(scn.DS) && scn.DSCardPlayAvailable(scn.GetDSCard("none")))
                return true;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }

    private VirtualTableScenario Bounced() {
        var scn = Deploy("luke", true, 1);
        assertTrue(Offered(scn));
        scn.DSPlayCard(scn.GetDSCard("none"));
        scn.PassAllResponses();
        assertEquals(0, scn.GetDSForcePileCount());
        assertEquals(scn.GetLSCard("luke"), scn.gameState().getForcePile(scn.LS).getLast());
        return scn;
    }

    @Test
    public void NoneShallPassPlacesCharacterOnBottomOfForcePileAndOpponentDrawsTwo() {
        var scn = Bounced();
        int hand = scn.GetLSHandCount();
        int reserve = scn.GetLSReserveDeckCount();
        scn.LSChooseYes();
        scn.PassAllResponses();
        assertEquals(hand + 2, scn.GetLSHandCount());
        assertEquals(reserve - 2, scn.GetLSReserveDeckCount());
        assertInZone(Zone.USED_PILE, scn.GetDSCard("none"));
    }

    @Test
    public void NoneShallPassLetsOpponentDeclineToDraw() {
        var scn = Bounced();
        int hand = scn.GetLSHandCount();
        scn.LSChooseNo();
        scn.PassAllResponses();
        assertEquals(hand, scn.GetLSHandCount());
        assertInZone(Zone.USED_PILE, scn.GetDSCard("none"));
    }

    @Test
    public void NoneShallPassDoesNotAffectLeia() {
        assertFalse(Offered(Deploy("leia", true, 1)));
    }

    @Test
    public void NoneShallPassDoesNotAffectCharacterDeployedElsewhere() {
        assertFalse(Offered(Deploy("luke", false, 1)));
    }

    @Test
    public void NoneShallPassNeedsOneForce() {
        assertFalse(Offered(Deploy("luke", true, 0)));
    }
}
