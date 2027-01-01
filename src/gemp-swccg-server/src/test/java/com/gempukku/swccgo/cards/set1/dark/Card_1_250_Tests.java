package com.gempukku.swccgo.cards.set1.dark;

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
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1_250_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("access", "1_108");
                    put("garbage", "1_89");
                    put("artoo", "1_24");
                    put("compactor", "1_125");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("cylinder", "1_250");
                    put("tarkin", "1_179");
                    put("warroom", "1_287");
                    put("corridor", "1_284");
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
    public void ImperialCodeCylinderStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("cylinder").getBlueprint();

        assertEquals("Imperial Code Cylinder", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(Rarity.C2, card.getRarity());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private static final String LOOK = "Look at Reserve Deck";

    private VirtualTableScenario leaderAt(String site, boolean leader) {
        var scn = GetScenario();
        scn.MoveCardsToDSHand(scn.GetDSCard("cylinder"));
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("warroom"));
        scn.MoveLocationToTable(scn.GetDSCard("corridor"));
        scn.MoveCardsToLocation(site.equals("cloudCity") ? scn.GetLSStartingLocation()
                : site.equals("tatooine") ? scn.GetDSStartingLocation() : scn.GetDSCard(site), leader ? scn.GetDSCard("tarkin") : scn.GetDSFiller(1));
        scn.SkipToPhase(Phase.CONTROL);
        return scn;
    }

    @Test
    public void ImperialCodeCylinderLooksAtOpponentsReserveDeckWithImperialLeaderAtScompLink() {
        var scn = leaderAt("cloudCity", true);
        scn.DSPlayCard(scn.GetDSCard("cylinder"), LOOK);
        scn.DSChooseCard(scn.GetTopOfLSReserveDeck());
        scn.PassAllResponses();
        scn.DSExpectDecision("Light Side Player's Reserve Deck");
        scn.DSDismissRevealedCards();
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetDSCard("cylinder"));
    }

    @Test
    public void ImperialCodeCylinderNeedsImperialLeaderAndScompLink() {
        var noScompLink = leaderAt("tatooine", true);
        assertFalse(noScompLink.DSCardPlayAvailable(noScompLink.GetDSCard("cylinder")));
        var noLeader = leaderAt("cloudCity", false);
        assertFalse(noLeader.DSCardPlayAvailable(noLeader.GetDSCard("cylinder")));
    }

    private VirtualTableScenario lightPlaysScompLinkAccess(String leaderSite) {
        var scn = GetScenario();
        scn.MoveCardsToDSHand(scn.GetDSCard("cylinder"));
        scn.MoveCardsToLSHand(scn.GetLSCard("access"));
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("warroom"));
        scn.MoveCardsToLocation(leaderSite.equals("warroom") ? scn.GetDSCard("warroom") : scn.GetLSStartingLocation(), scn.GetDSCard("tarkin"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("artoo"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(scn.GetLSCard("access"));
        scn.LSChooseCard(scn.GetTopOfDSReserveDeck());
        return scn;
    }

    @Test
    public void ImperialCodeCylinderCancelsScompLinkAccessWithLeaderAtDeathStarSite() {
        var scn = lightPlaysScompLinkAccess("warroom");
        scn.DSPlayCardAndPassResponses(scn.GetDSCard("cylinder"), "Cancel");
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("access"));
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetDSCard("cylinder"));
    }

    @Test
    public void ImperialCodeCylinderMayNotCancelWithLeaderAtScompLinkElsewhere() {
        var scn = lightPlaysScompLinkAccess("cloudCity");
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("cylinder")));
    }

    @Test
    public void ImperialCodeCylinderCancelsIntoTheGarbageChuteFlyboy() {
        var scn = GetScenario();
        var warRoom = scn.GetDSCard("warroom");
        scn.MoveCardsToDSHand(scn.GetDSCard("cylinder"));
        scn.MoveCardsToLSHand(scn.GetLSCard("garbage"));
        scn.StartGame();
        scn.MoveLocationToTable(warRoom);
        scn.MoveLocationToTable(scn.GetLSCard("compactor"));
        scn.MoveCardsToLocation(warRoom, scn.GetDSCard("tarkin"), scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(warRoom);
        scn.LSPlayCard(scn.GetLSCard("garbage"));
        scn.DSPlayCardAndPassResponses(scn.GetDSCard("cylinder"), "Cancel");
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("garbage"));
        assertAtLocation(warRoom, scn.GetLSCard("luke"));
        assertTrue(scn.IsActiveBattle());
    }
}
