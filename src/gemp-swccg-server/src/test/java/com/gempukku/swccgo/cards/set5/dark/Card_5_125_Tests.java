package com.gempukku.swccgo.cards.set5.dark;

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
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_5_125_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("rebel", "1_28");
                    put("leia", "1_17");
                    put("han", "1_11");
                }},
                new HashMap<>() {{
                    put("bounty", "5_125");
                    put("vader", "1_168");
                    put("ig88", "109_11");
                    put("tower", "5_172");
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
    public void VadersBountyStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("bounty").getBlueprint();

        assertEquals("Vader's Bounty", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.CLOUD_CITY);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BOUNTY);
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
        assertTrue(card.isImmuneToCardTitle("Alter"));
    }

    @Test
    public void VadersBountyDeploysOnRebelOfAbilityMoreThanTwo() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var rebel = scn.GetLSCard("rebel");
        var bounty = scn.GetDSCard("bounty");
        var trooper = scn.GetDSCard("trooper");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, luke, rebel, trooper);
        scn.MoveCardsToDSHand(bounty);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(bounty);
        assertFalse(scn.DSHasCardChoiceAvailable(rebel));
        assertFalse(scn.DSHasCardChoiceAvailable(trooper));
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        assertEquals(luke, bounty.getAttachedTo());
    }

    private VirtualTableScenario BountyHunterDelivers(String captive, boolean vaderPresent) {
        var scn = GetScenario();
        var bounty = scn.GetDSCard("bounty");
        var vader = scn.GetDSCard("vader");
        var ig88 = scn.GetDSCard("ig88");
        var tower = scn.GetDSCard("tower");
        var target = scn.GetLSCard(captive);
        scn.StartGame();
        scn.MoveLocationToTable(tower);
        scn.MoveCardsToLocation(tower, ig88, target);
        scn.AttachCardsTo(target, bounty);
        scn.DSStartBattleAndSkipToWeaponsSegment(tower);
        scn.PrepareDSDestiny(7);
        scn.PrepareDSDestiny(7);
        scn.DSUseCardAction(ig88, "Fire");
        scn.DSChooseCard(target);
        scn.PassAllResponses();
        scn.DSChoose("Seize");
        scn.PassAllResponses();
        assertEquals(ig88, target.getEscort());
        if (vaderPresent)
            scn.MoveCardsToLocation(tower, vader);
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSFillerRange(12).toArray(new PhysicalCardImpl[0]));
        scn.SkipToPhase(Phase.MOVE);
        System.out.println("DBG " + scn.GetDecidingPlayer() + scn.GetCurrentDecision().getText() + (scn.GetCurrentDecision().getDecisionParameters().get("actionText") != null ? java.util.Arrays.toString(scn.GetCurrentDecision().getDecisionParameters().get("actionText")) : ""));
        scn.DSChooseAction("Deliver captive to prison");
        scn.PassAllResponses();
        System.out.println("DBG " + scn.GetDecidingPlayer() + scn.GetCurrentDecision().getText() + (scn.GetCurrentDecision().getDecisionParameters().get("actionText") != null ? java.util.Arrays.toString(scn.GetCurrentDecision().getDecisionParameters().get("actionText")) : ""));
        return scn;
    }

    @Test
    public void VadersBountyRetrievesForfeitPlusFourForLukeDeliveredByBountyHunterWhereVaderIsPresent() {
        //test1: 7 + 4 retrieved; test2: Effect is lost
        var scn = BountyHunterDelivers("luke", true);
        var bounty = scn.GetDSCard("bounty");
        assertEquals(12 - 11 + 1, scn.GetDSLostPileCount()); //test1
        assertInZone(Zone.TOP_OF_LOST_PILE, bounty); //test2
    }

    @Test
    public void VadersBountyRetrievesForfeitOfOtherRebel() {
        var scn = BountyHunterDelivers("leia", true);
        assertEquals(12 - 6 + 1, scn.GetDSLostPileCount());
    }

    @Test
    public void VadersBountyRetrievesNothingWithoutVaderPresent() {
        var scn = BountyHunterDelivers("luke", false);
        var luke = scn.GetLSCard("luke");
        var bounty = scn.GetDSCard("bounty");
        assertEquals(12, scn.GetDSLostPileCount());
        assertEquals(luke, bounty.getAttachedTo());
    }
}
