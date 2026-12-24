package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_7_237_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("ruins", "2_68");
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("occupation", "7_237");
                    put("yavin", "1_296");
                    put("jungle", "1_298");
                    put("dock", "1_297");
                    put("tatooine", "1_289");
                    put("trooper", "1_194");
                    put("trooper2", "1_194");
                    put("trooper3", "1_194");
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
    public void RebelBaseOccupationStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("occupation").getBlueprint();

        assertEquals("Rebel Base Occupation", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_LOCATION);
        }});
    }

    private VirtualTableScenario DSOccupies(int sites) {
        var scn = GetScenario();
        scn.StartGame();
        for (String name : new String[]{"yavin", "jungle", "dock", "tatooine"})
        scn.MoveLocationToTable(scn.GetDSCard(name));
        scn.MoveCardsToLocation(scn.GetDSCard("jungle"), scn.GetDSCard("trooper"));
        if (sites > 1)
        scn.MoveCardsToLocation(scn.GetDSCard("dock"), scn.GetDSCard("trooper2"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("trooper3"));
        return scn;
    }

    @Test
    public void RebelBaseOccupationDeploysOnRebelBaseSystemIfYouOccupyTwoRelatedBattlegroundSites() {
        //test1: Yavin 4 only; test2: not with a single related site
        var scn = DSOccupies(2);
        var occupation = scn.GetDSCard("occupation");
        scn.MoveCardsToDSHand(occupation);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(occupation);
        assertEquals(1, scn.DSGetCardChoiceCount());
        scn.DSChooseCard(scn.GetDSCard("yavin"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("yavin"), occupation)); //test1
        scn = DSOccupies(1);
        scn.MoveCardsToDSHand(scn.GetDSCard("occupation"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSDeployAvailable(scn.GetDSCard("occupation"))); //test2
    }

    @Test
    public void RebelBaseOccupationMakesOpponentLoseOneForceForEachRelatedBattlegroundSiteYouOccupy() {
        var scn = DSOccupies(2);
        //test1: two Yavin 4 sites, not the Tatooine site; once per control phase
        var occupation = scn.GetDSCard("occupation");
        scn.AttachCardsTo(scn.GetDSCard("yavin"), occupation);
        scn.SkipToPhase(Phase.CONTROL);
        int lost = scn.GetLSLostPileCount();
        scn.DSUseCardAction(occupation);
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(lost + 2, scn.GetLSLostPileCount()); //test1
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(occupation));
    }

    @Test
    public void RebelBaseOccupationIsCanceledIfOpponentControlsThatSystem() {
        var scn = DSOccupies(2);
        var occupation = scn.GetDSCard("occupation");
        var xwing = scn.GetLSCard("xwing");
        scn.MoveCardsToLSHand(xwing);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.AttachCardsTo(scn.GetDSCard("yavin"), occupation);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("yavin"), occupation));
        scn.LSDeployCardAndPassResponses(xwing, scn.GetDSCard("yavin"));
        assertInZone(Zone.TOP_OF_LOST_PILE, occupation);
    }
}
