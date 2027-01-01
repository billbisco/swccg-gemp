package com.gempukku.swccgo.cards.set8.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_8_081_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("atst", "8_81");
                    put("chewie", "2_3");
                    put("rebel", "1_28");
                    put("wedge", "2_23");
                    put("landing", "8_76");
                    put("rebel2", "1_28");
                }},
                new HashMap<>() {{
                    put("scout", "8_171");
                    put("wastes", "1_293");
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
    public void ChewiesATSTStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("atst").getBlueprint();

        assertEquals("Chewie's AT-ST", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(4, card.getArmor(), scn.epsilon);
        assertEquals(3, card.getLandspeed(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.COMBAT, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.VEHICLE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.VEHICLE);
            add(Icon.SCOMP_LINK);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ENCLOSED);
        }});
    }

    @Test
    public void ChewiesATSTDeploysOnlyToEndorOrSameSiteAsChewieOrOpponentsATST() {
        var scn = GetScenario();
        //test1: an Endor site
        //test2: not another site
        //test3: Chewie's site
        //test4: the site of the opponent's AT-ST
        var atst = scn.GetLSCard("atst");
        var landing = scn.GetLSCard("landing");
        scn.StartGame();
        scn.MoveLocationToTable(landing);
        scn.MoveCardsToLSHand(atst);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(atst);
        assertTrue(scn.LSHasCardChoiceAvailable(landing)); //test1
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetDSStartingLocation())); //test2
        scn = GetScenario();
        var atst2 = scn.GetLSCard("atst");
        scn.StartGame();
        var wastes = scn.GetDSCard("wastes");
        scn.MoveLocationToTable(wastes);
        scn.MoveCardsToLocation(wastes, scn.GetLSCard("chewie"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("scout"));
        scn.MoveCardsToLSHand(atst2);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(atst2);
        assertTrue(scn.LSHasCardChoiceAvailable(wastes)); //test3
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetDSStartingLocation())); //test4
    }

    @Test
    public void ChewiesATSTCarriesTwoPilotsOrPassengers() {
        var scn = GetScenario();
        var atst = scn.GetLSCard("atst");
        var chewie = scn.GetLSCard("chewie");
        var rebel = scn.GetLSCard("rebel");
        var rebel2 = scn.GetLSCard("rebel2");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), atst);
        scn.BoardAsPilot(atst, chewie);
        scn.MoveCardsToLSHand(rebel, rebel2);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(4);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(rebel);
        scn.LSChooseCard(atst);
        scn.PassAllResponses();
        assertTrue(scn.IsAboard(atst, rebel));
        scn.DSPass();
        scn.LSDeployCard(rebel2);
        assertFalse(scn.LSHasCardChoiceAvailable(atst));
    }

    @Test
    public void ChewiesATSTSubtractsOneFromPowerOfOtherATSTsAtSameSite() {
        var scn = GetScenario();
        var atst = scn.GetLSCard("atst");
        var chewie = scn.GetLSCard("chewie");
        var scout = scn.GetDSCard("scout");
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scout);
        scn.MoveCardsToLocation(site, atst);
        scn.BoardAsPilot(atst, chewie);
        int power = scn.GetPower(atst);
        assertEquals(3, scn.GetPower(scout));
        scn.MoveCardsToLocation(site, scout);
        assertEquals(2, scn.GetPower(scout));
        assertEquals(power, scn.GetPower(atst));
    }

    @Test
    public void ChewiesATSTIsImmuneToAttritionLessThanFourWhenChewiePiloting() {
        var scn = GetScenario();
        //test1: with Chewie
        //test2: with another pilot
        var atst = scn.GetLSCard("atst");
        var chewie = scn.GetLSCard("chewie");
        var wedge = scn.GetLSCard("wedge");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), atst);
        scn.BoardAsPilot(atst, chewie);
        assertEquals(4, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), atst), scn.epsilon); //test1
        scn.MoveOutOfPlay(chewie);
        scn.BoardAsPilot(atst, wedge);
        assertEquals(0, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), atst), scn.epsilon); //test2
    }
}
