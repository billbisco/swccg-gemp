package com.gempukku.swccgo.cards.set2.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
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

public class Card_2_040_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("undercover", "2_40");
                    put("leia", "1_17");
                    put("han", "1_11");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                }},
                20,
                20,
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
    public void UndercoverStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("undercover").getBlueprint();

        assertEquals("Undercover", card.getTitle());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.A_NEW_HOPE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
        assertTrue(card.isImmuneToCardTitle("Alter"));
    }

    @Test
    public void UndercoverPutsYourSpyUndercoverOnOpponentsSideAndMayBreakCover() {
        var scn = GetScenario();
        var undercover = scn.GetLSCard("undercover");
        var leia = scn.GetLSCard("leia");
        var han = scn.GetLSCard("han");
        var trooper = scn.GetDSCard("trooper");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        //test1: only a spy; test2: on opponent's side and Undercover; test3: broken voluntarily, the Effect is lost
        scn.MoveCardsToLocation(dsSite, leia, han, trooper);
        scn.MoveCardsToLSHand(undercover);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(undercover);
        assertFalse(scn.LSHasCardChoiceAvailable(han)); //test1
        scn.LSChooseCard(leia);
        scn.PassAllResponses();
        assertTrue(leia.isUndercover()); //test2
        assertEquals(scn.DS, leia.getZoneOwner()); //test2
        scn.DSPass();
        scn.LSUseCardAction(leia, "Break cover");
        System.out.println("DBG " + scn.GetDecidingPlayer() + scn.GetCurrentDecision().getText() + (scn.GetCurrentDecision().getDecisionParameters().get("actionText") != null ? java.util.Arrays.toString(scn.GetCurrentDecision().getDecisionParameters().get("actionText")) : ""));
        scn.PassAllResponses();
        assertFalse(leia.isUndercover()); //test3
        assertEquals(scn.LS, leia.getZoneOwner()); //test3
        assertInZone(Zone.TOP_OF_LOST_PILE, undercover); //test3
    }

    @Test
    public void UndercoverSpyMayNotBreakCoverVoluntarilyOutsideYourDeployPhase() {
        var scn = GetScenario();
        var undercover = scn.GetLSCard("undercover");
        var leia = scn.GetLSCard("leia");
        var trooper = scn.GetDSCard("trooper");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, leia, trooper);
        scn.MoveCardsToLSHand(undercover);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(undercover);
        scn.LSChooseCard(leia);
        scn.PassAllResponses();
        scn.SkipToPhase(Phase.MOVE);
        assertFalse(scn.LSCardActionAvailable(leia, "Break cover"));
    }
}
