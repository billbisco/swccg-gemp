package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_7_243_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("leia", "1_17");
                    put("r2", "2_14");
                    put("luke", "1_19");
                    put("rebel", "1_28");
                    put("commander", "3_3");
                }},
                new HashMap<>() {{
                    put("bounty", "7_243");
                    put("vader", "1_168");
                    put("corridor", "1_284");
                    put("bossk", "4_92");
                    put("room", "7_280");
                    put("trooper", "1_194");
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
    public void TarkinsBountyStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("bounty").getBlueprint();

        assertEquals("Tarkin's Bounty", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BOUNTY);
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
    }

    @Test
    public void TarkinsBountyDeploysOnOpponentsSpyOrRebelLeader() {
        var scn = GetScenario();
        var bounty = scn.GetDSCard("bounty");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("r2"), scn.GetLSCard("commander"), scn.GetLSCard("rebel"), scn.GetDSCard("vader"));
        scn.MoveCardsToDSHand(bounty);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(bounty);
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetLSCard("r2"), scn.GetLSCard("commander")));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetLSCard("rebel")));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("vader")));
        scn.DSChooseCard(scn.GetLSCard("r2"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("r2"), bounty));
    }

    /** Vader seizes the character with the bounty at the Detention Block Corridor and imprisons them in the move phase; says what was retrieved. */
    private int ForceRetrievedFor(String name) {
        var scn = GetScenario();
        var bounty = scn.GetDSCard("bounty");
        var captive = scn.GetLSCard(name);
        var vader = scn.GetDSCard("vader");
        var corridor = scn.GetDSCard("corridor");
        scn.StartGame();
        scn.MoveLocationToTable(corridor);
        scn.MoveCardsToLocation(corridor, vader, captive);
        scn.AttachCardsTo(captive, bounty);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSFiller(1), scn.GetDSFiller(2), scn.GetDSFiller(3), scn.GetDSFiller(4), scn.GetDSFiller(5), scn.GetDSFiller(6), scn.GetDSFiller(7), scn.GetDSFiller(8), scn.GetDSFiller(9), scn.GetDSFiller(10), scn.GetDSFiller(11), scn.GetDSFiller(12));
        scn.DSExecuteAdHocEffect(vader, new com.gempukku.swccgo.logic.effects.CaptureWithSeizureEffect(null, captive, vader));
        scn.PassAllResponses();
        scn.SkipToPhase(Phase.MOVE);
        int lost = scn.GetDSLostPileCount();
        scn.DSUseCardAction(vader, "Deliver");
        scn.PassAllResponses();
        assertTrue(scn.GetDSLostPile().contains(bounty));
        return lost + 1 - scn.GetDSLostPileCount();
    }

    @Test
    public void TarkinsBountyRetrievesForfeitValueWhenCapturedCharacterIsDeliveredToDetentionBlockCorridor() {
        //test1: R2-D2 forfeit 4; test2: Leia 6 + 4
        assertEquals(4, ForceRetrievedFor("r2")); //test1
        assertEquals(6 + 4, ForceRetrievedFor("leia")); //test2
    }
}
