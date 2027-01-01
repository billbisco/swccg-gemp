package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_7_216_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>(),
                new HashMap<>() {{
                    put("refinery", "7_216");
                    put("refinery2", "7_216");
                    put("bespin", "5_164");
                    put("clouds", "5_174");
                    put("cloudCity", "5_165");
                    put("miner", "5_102");
                    put("vader", "1_168");
                    put("evazan", "1_172");
                    put("trooper", "1_194");
                }}
        );
    }

    @Test
    public void FloatingRefineryStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("refinery").getBlueprint();

        assertEquals("Floating Refinery", card.getTitle());
        assertEquals(Uniqueness.RESTRICTED_2, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEVICE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEVICE);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.REFINERY);
            add(Keyword.DEPLOYS_ON_LOCATION);
        }});
    }

    @Test
    public void FloatingRefineryDrawsActivatedForceIntoHandOncePerTurn() {
        var scn = GetScenario();
        var refinery = scn.GetDSCard("refinery");
        var bespin = scn.GetDSCard("bespin");
        var clouds = scn.GetDSCard("clouds");
        var miner = scn.GetDSCard("miner");
        var vader = scn.GetDSCard("vader");
        var evazan = scn.GetDSCard("evazan");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        //test1: activated card may be drawn into hand
        //test2: only once per turn for the refinery
        //test3: a card that is no cloud sector or gas miner retrieves nothing
        scn.MoveLocationToTable(bespin);
        scn.MoveLocationToTable(clouds);
        scn.AttachCardsTo(clouds, refinery);
        scn.MoveCardsToTopOfOwnLostPile(vader);
        scn.MoveCardsToTopOfOwnReserveDeck(evazan);
        scn.DSChooseAction("Activate Force");
        scn.DSDecided(1);
        scn.DSUseCardAction(refinery);
        scn.PassAllResponses();
        assertInHand(evazan); //test1
        assertInZone(Zone.TOP_OF_LOST_PILE, vader); //test3
        scn.LSPass();

        scn.MoveCardsToTopOfOwnReserveDeck(trooper);
        scn.DSChooseAction("Activate Force");
        scn.DSDecided(1);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_FORCE_PILE, trooper); //test2
    }

    @Test
    public void FloatingRefineryRevealsDrawnGasMinerToRetrieveOneForce() {
        var scn = GetScenario();
        var refinery = scn.GetDSCard("refinery");
        var bespin = scn.GetDSCard("bespin");
        var clouds = scn.GetDSCard("clouds");
        var miner = scn.GetDSCard("miner");
        var vader = scn.GetDSCard("vader");
        var evazan = scn.GetDSCard("evazan");

        scn.StartGame();
        scn.MoveLocationToTable(bespin);
        scn.MoveLocationToTable(clouds);
        scn.AttachCardsTo(clouds, refinery);
        scn.MoveCardsToTopOfOwnLostPile(vader, evazan);
        scn.MoveCardsToTopOfOwnReserveDeck(miner);
        scn.DSChooseAction("Activate Force");
        scn.DSDecided(1);
        scn.DSUseCardAction(refinery);
        scn.PassAllResponses();
        scn.DSChooseYes();
        scn.LSDismissRevealedCards();
        scn.PassAllResponses();
        assertInHand(miner);
        assertEquals(1, scn.GetDSLostPileCount());
    }

    @Test
    public void FloatingRefineryDeploysOnlyOnACloudSectorWithoutAnotherRefinery() {
        var scn = GetScenario();
        var refinery = scn.GetDSCard("refinery");
        var refinery2 = scn.GetDSCard("refinery2");
        var bespin = scn.GetDSCard("bespin");
        var clouds = scn.GetDSCard("clouds");
        var cloudCity = scn.GetDSCard("cloudCity");

        scn.StartGame();
        scn.MoveLocationToTable(bespin);
        scn.MoveLocationToTable(clouds);
        scn.MoveLocationToTable(cloudCity);
        scn.MoveCardsToDSHand(refinery);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.AttachCardsTo(clouds, refinery2);
        scn.DSDeployCard(refinery);
        scn.DSChooseCard(cloudCity);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(cloudCity, refinery));
    }
}
