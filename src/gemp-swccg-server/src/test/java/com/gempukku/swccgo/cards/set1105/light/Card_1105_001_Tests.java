package com.gempukku.swccgo.cards.set1105.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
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

public class Card_1105_001_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("asteroids", "1105_1");
                    put("sanctuary", "4_17");
                    put("field", "4_81");
                    put("sys2", "1_126");
                    put("sys3", "1_127");
                    put("sys4", "1_135");
                    put("field2", "4_81");
                    put("field3", "4_81");
                    put("field4", "4_81");
                    put("wing1", "9_65"); // B-wing Attack Squadron: permanent pilots
                    put("wing2", "9_65");
                    put("wing3", "9_65");
                    put("wing4", "9_65");
                    put("hoth", "3_55");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                }},
                10, 10,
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
    public void AsteroidsDoNotConcernMeStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("asteroids").getBlueprint();

        assertEquals("Asteroids Do Not Concern Me", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.EFFECT);        }});
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_5, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void AsteroidsDoNotConcernMeCancelsAsteroidSanctuaryOnTable() {
        var scn = GetScenario();
        var asteroids = scn.GetLSCard("asteroids");
        var sanctuary = scn.GetLSCard("sanctuary");
        var field = scn.GetLSCard("field");
        var hoth = scn.GetLSCard("hoth");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        scn.MoveLocationToTable(hoth);
        scn.MoveCardsToLSHand(asteroids);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveLocationToTable(field);
        scn.MoveCardsToLocation(field, luke);
        scn.AttachCardsTo(field, sanctuary);
        assertTrue(scn.LSDeployAvailable(asteroids) || scn.LSCardPlayAvailable(asteroids));
        scn.LSDeployCard(asteroids);
        scn.PassAllResponses();
        assertTrue(sanctuary.getZone() == Zone.LOST_PILE || sanctuary.getZone() == Zone.TOP_OF_LOST_PILE);
    }

    @Test
    public void AsteroidsDoNotConcernMeDeploysAsteroidSectorFromReserveDeck() {
        var scn = GetScenario();
        var asteroids = scn.GetLSCard("asteroids");
        var field = scn.GetLSCard("field");
        var hoth = scn.GetLSCard("hoth");

        scn.StartGame();
        scn.MoveLocationToTable(hoth);
        scn.MoveCardsToLSSideOfTable(asteroids);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfLSReserveDeck(field);
        assertTrue(scn.LSCardActionAvailable(asteroids, "Deploy Rycar's Run or asteroid sector"));
        scn.LSUseCardAction(asteroids, "Deploy Rycar's Run or asteroid sector");
        scn.PassAllResponses();
        scn.LSChooseCard(field);
        scn.PassAllResponses();
        assertEquals(Zone.LOCATIONS, field.getZone());
    }

    @Test
    public void AsteroidsDoNotConcernMeDeploysOnlyOneCardEachDeployPhase() {
        var scn = GetScenario();
        var asteroids = scn.GetLSCard("asteroids");
        var field = scn.GetLSCard("field");
        var hoth = scn.GetLSCard("hoth");

        scn.StartGame();
        scn.MoveLocationToTable(hoth);
        scn.MoveCardsToLSSideOfTable(asteroids);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfLSReserveDeck(field);
        assertTrue(scn.LSCardActionAvailable(asteroids, "Deploy Rycar's Run or asteroid sector"));
        scn.LSUseCardAction(asteroids, "Deploy Rycar's Run or asteroid sector");
        scn.PassAllResponses();
        scn.LSChooseCard(field);
        scn.PassAllResponses();
        assertEquals(Zone.LOCATIONS, field.getZone());
        scn.DSPass();
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSCardActionAvailable(asteroids, "Deploy Rycar"));
    }

    @Test
    public void AsteroidsDoNotConcernMeOpponentLosesOneForceForEachAsteroidFieldYouControlUpToThree() {
        for (int controlled : new int[]{0, 1, 4}) {
            var scn = GetScenario();
            var asteroids = scn.GetLSCard("asteroids");
            scn.StartGame();
            scn.MoveCardsToLSSideOfTable(asteroids);
            scn.MoveLocationToTable(scn.GetLSCard("hoth"));
            for (int i = 1; i <= 4; i++) {
                if (i > 1) scn.MoveLocationToTable(scn.GetLSCard("sys" + i));
                var field = scn.GetLSCard(i == 1 ? "field" : "field" + i);
                scn.MoveLocationToTable(field);
                if (i <= controlled) {
                    scn.MoveCardsToLocation(field, scn.GetLSCard("wing" + i));
                }
            }
            scn.SkipToLSTurn(Phase.CONTROL);
            assertEquals(controlled > 0, scn.LSCardActionAvailable(asteroids, "Make opponent lose"));
            if (controlled == 0) continue;
            int lost = scn.GetDSLostPileCount();
            scn.LSUseCardAction(asteroids, "Make opponent lose");
            scn.PassAllResponses();
            scn.DSPayRemainingForceLossFromReserveDeck();
            scn.PassAllResponses();
            assertEquals(lost + Math.min(3, controlled), scn.GetDSLostPileCount());
        }
    }
}
