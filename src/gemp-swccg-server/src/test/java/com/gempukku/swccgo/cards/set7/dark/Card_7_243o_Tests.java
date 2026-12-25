package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.CardType;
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
import static org.junit.Assert.assertTrue;

/** Tarkin's Bounty */
public class Card_7_243o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("leia", "1_17"); // Leia Organa
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("card", "7_243o"); // Tarkin's Bounty
                    put("vader", "1_168"); // Darth Vader
                    put("corridor", "1_284"); // Death Star: Detention Block Corridor
                    put("smooch", "6_155"); // Hutt Smooch
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void TarkinsBountyPrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Tarkin's Bounty", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BOUNTY);
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
    }

    @Test
    public void TarkinsBountyPrintedDeploysOnOpponentsSpyOrRebelLeader() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("leia"), scn.GetLSCard("luke"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("card"));
        assertEquals(1, scn.DSGetCardChoiceCount());
        scn.DSChooseCard(scn.GetLSCard("leia"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("leia"), scn.GetDSCard("card")));
    }

    @Test
    public void TarkinsBountyPrintedRetrievesForfeitPlusFourWhenLeiaIsTransferredToDetentionBlockCorridor() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("corridor"));
        scn.MoveCardsToLocation(scn.GetDSCard("corridor"), scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(scn.GetDSCard("corridor"), scn.GetLSCard("leia"));
        scn.MakeCardGoUndercover(scn.GetLSCard("leia"));
        for (int i = 1; i <= 12; ++i) scn.MoveCardsToTopOfDSLostPile(scn.GetDSFiller(i));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"), scn.GetDSCard("smooch"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("card"));
        scn.DSChooseCard(scn.GetLSCard("leia"));
        scn.PassAllResponses();
        scn.LSPass();
        scn.DSPlayCard(scn.GetDSCard("smooch"));
        scn.DSChooseCard(scn.GetLSCard("leia"));
        scn.PassAllResponses();
        scn.DSChooseSeizeCaptive();
        scn.PassAllResponses();
        scn.SkipToPhase(Phase.MOVE);
        int lost = scn.GetDSLostPileCount();
        scn.DSUseCardAction(scn.GetDSCard("vader"), "prison");
        scn.PassAllResponses();
        assertEquals(lost - 10 + 1, scn.GetDSLostPileCount());
    }
}
