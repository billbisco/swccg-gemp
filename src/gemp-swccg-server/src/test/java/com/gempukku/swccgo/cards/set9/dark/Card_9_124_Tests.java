package com.gempukku.swccgo.cards.set9.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_9_124_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                    put("xwing2", "1_146");
                    put("endorls", "8_68");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("bunker", "8_160");
                    put("endor", "8_157");
                    put("ds2", "9_142");
                    put("tagge", "1_178");
                    put("card", "9_124");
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
    public void EndorShieldStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();
        assertEquals("Endor Shield", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.DEATH_STAR_II);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_SITE);
        }});
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
    }


    private VirtualTableScenario shieldOnBunker(boolean controlled) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("endor"));
        scn.MoveLocationToTable(scn.GetDSCard("bunker"));
        scn.MoveLocationToTable(scn.GetDSCard("ds2"));
        scn.GetDSCard("ds2").setSystemOrbited("Endor");
        scn.AttachCardsTo(scn.GetDSCard("bunker"), scn.GetDSCard("card"));
        if (controlled) {
    scn.MoveCardsToLocation(scn.GetDSCard("bunker"), scn.GetDSCard("tagge"));
}
        return scn;
    }

    @Test
    public void EndorShieldDeploysOnBunker() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("bunker"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("card"));
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetDSStartingLocation()));
        scn.DSChooseCard(scn.GetDSCard("bunker"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("bunker"), scn.GetDSCard("card")));
    }

    @Test
    public void EndorShieldImperialsDeployMinus1ToBunkerOnly() {
        var scn = GetScenario();
        scn = shieldOnBunker(false);
        scn.MoveCardsToDSHand(scn.GetDSCard("tagge"));
        scn.DSActivateForceCheat(4);
        scn.SkipToDSTurn(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(scn.GetDSCard("tagge"), scn.GetDSCard("bunker"));
        assertEquals(force - 2, scn.GetDSForcePileCount());
    }

    private boolean lightMayDeployToDeathStar2(boolean controlled) {
        var scn = shieldOnBunker(controlled);
        scn.MoveCardsToLocation(scn.GetDSCard("ds2"), scn.GetLSCard("xwing2"));
        scn.MoveCardsToLSHand(scn.GetLSCard("xwing"));
        scn.LSActivateForceCheat(6);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("xwing"));
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetDSCard("endor")));
        return scn.LSHasCardChoiceAvailable(scn.GetDSCard("ds2"));
    }

    @Test
    public void EndorShieldOpponentMayNotDeployToDeathStar2SystemWhileYouControlBunker() {
        var scn = GetScenario();
        assertFalse(lightMayDeployToDeathStar2(true));
        assertTrue(lightMayDeployToDeathStar2(false));
    }

    private int forceUsedToMoveToDeathStar2(boolean controlled) {
        var scn = shieldOnBunker(controlled);
        scn.MoveCardsToLocation(scn.GetDSCard("endor"), scn.GetLSCard("xwing"));
        scn.LSActivateForceCheat(8);
        scn.SkipToLSTurn(Phase.MOVE);
        int force = scn.GetLSForcePileCount();
        scn.LSMoveCard(scn.GetLSCard("xwing"), scn.GetDSCard("ds2"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("ds2"), scn.GetLSCard("xwing"));
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void EndorShieldOpponentUses3MoreForceToMoveToDeathStar2WhileYouControlBunker() {
        var scn = GetScenario();
        assertEquals(forceUsedToMoveToDeathStar2(false) + 3, forceUsedToMoveToDeathStar2(true));
    }
}
