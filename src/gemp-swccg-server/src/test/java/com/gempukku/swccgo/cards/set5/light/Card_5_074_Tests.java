package com.gempukku.swccgo.cards.set5.light;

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

public class Card_5_074_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("find", "5_74");
                    put("han", "1_11");
                    put("chewie", "2_3");
                    put("lando", "5_5");
                    put("rebel", "1_28");
                    put("dagobah", "4_89");
                }},
                new HashMap<>() {{
                    put("choice", "5_119");
                    put("darkLando", "5_99");
                    put("tarkin", "1_179");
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
    public void WellFindHanStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("find").getBlueprint();

        assertEquals("We'll Find Han", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private static final String DEPLOY_HAN = "Deploy Han";

    private static final String REDUCE = "Reduce attrition by 3";

    private VirtualTableScenario hanInHandWith(String companion) {
        var scn = GetScenario();
        scn.MoveCardsToLSHand(scn.GetLSCard("find"), scn.GetLSCard("han"));
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), companion.equals("darkLando") ? scn.GetDSCard(companion) : scn.GetLSCard(companion));
        scn.LSActivateForceCheat(5);
        scn.SkipToLSTurn(Phase.CONTROL);
        return scn;
    }

    @Test
    public void WellFindHanDeploysHanToSameSiteAsChewieOrYourLando() {
        for (var companion : new String[]{"chewie", "lando"}) {
            var scn = hanInHandWith(companion);
            int force = scn.GetLSForcePileCount();
            scn.LSPlayCard(scn.GetLSCard("find"), DEPLOY_HAN);
            scn.PassAllResponses();
            assertAtLocation(scn.GetLSStartingLocation(), scn.GetLSCard("han"));
            assertEquals(force - 3, scn.GetLSForcePileCount());
            assertInZone(Zone.TOP_OF_USED_PILE, scn.GetLSCard("find"));
        }
    }

    @Test
    public void WellFindHanMayNotDeployHanToOpponentsLandoOrOtherRebel() {
        var opponentsLando = hanInHandWith("darkLando");
        assertFalse(opponentsLando.LSCardPlayAvailable(opponentsLando.GetLSCard("find")));
        var rebel = hanInHandWith("rebel");
        assertFalse(rebel.LSCardPlayAvailable(rebel.GetLSCard("find")));
    }

    /** Dark Side draws the given battle destiny against Chewie and, maybe, Lando. */
    private VirtualTableScenario attritionAgainstLight(boolean withLando, int destiny) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLSHand(scn.GetLSCard("find"));
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("chewie"), scn.GetDSCard("tarkin"), scn.GetDSFiller(1));
        scn.MoveCardsToLocation(withLando ? site : scn.GetLSStartingLocation(), scn.GetLSCard("lando"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.SkipToPowerSegment();
        scn.PrepareDSDestiny(destiny);
        scn.PrepareLSDestiny(1);
        scn.SkipBattleDestinyDraws(true);
        assertEquals(destiny, scn.GetUnpaidLSAttrition());
        if (!scn.GetDecidingPlayer().equals(scn.LS)) {
            scn.DSPass();
        }
        return scn;
    }

    @Test
    public void WellFindHanSubtractsThreeFromAttritionWithChewieAndLandoInBattle() {
        var scn = attritionAgainstLight(true, 5);
        scn.LSPlayCard(scn.GetLSCard("find"), REDUCE);
        scn.PassAllResponses();
        assertEquals(2, scn.GetUnpaidLSAttrition());
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetLSCard("find"));
    }

    @Test
    public void WellFindHanAttritionDoesNotFallBelowZero() {
        var scn = attritionAgainstLight(true, 2);
        scn.LSPlayCard(scn.GetLSCard("find"), REDUCE);
        scn.PassAllResponses();
        assertEquals(0, scn.GetUnpaidLSAttrition());
    }

    @Test
    public void WellFindHanMayNotReduceAttritionIfLandoIsNotInTheBattle() {
        var scn = attritionAgainstLight(false, 5);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("find")));
    }

    @Test
    public void WellFindHanDeploysHanRegardlessOfLocationDeploymentRestrictions() {
        var scn = GetScenario();
        var han = scn.GetLSCard("han");
        var jungle = scn.GetLSCard("dagobah");
        scn.MoveCardsToLSHand(scn.GetLSCard("find"), han);
        scn.StartGame();
        scn.MoveLocationToTable(jungle);
        scn.MoveCardsToLocation(jungle, scn.GetLSCard("chewie"));
        scn.LSActivateForceCheat(5);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(han);
        assertFalse(scn.LSHasCardChoiceAvailable(jungle));
        scn.LSPass();
        scn.LSPlayCard(scn.GetLSCard("find"), DEPLOY_HAN);
        scn.PassAllResponses();
        assertAtLocation(jungle, han);
    }

    @Test
    public void WellFindHanCancelsIHadNoChoice() {
        var scn = GetScenario();
        var choice = scn.GetDSCard("choice");
        scn.MoveCardsToLSHand(scn.GetLSCard("find"));
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("lando"));
        scn.AttachCardsTo(scn.GetLSCard("lando"), choice);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(scn.GetLSCard("find"), "Cancel");
        scn.LSChooseCard(choice);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, choice);
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetLSCard("find"));
    }

    protected VirtualTableScenario GetScenarioWithOtherCards() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("findHan", "5_074"); // We'll Find Han
                    put("han", "1_011");
                    put("chewie", "2_003"); // Chewbacca
                }},
                new HashMap<>() {{
                    put("warRoom", "1_287"); // Death Star: War Room (no Light Side Force icon)
                }},
                10,
                10,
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
    public void WellFindHanDeploysHanWithChewieAtSiteWithoutForceIcons() {
        var scn = GetScenarioWithOtherCards();
        var findHan = scn.GetLSCard("findHan");
        var han = scn.GetLSCard("han");
        var chewie = scn.GetLSCard("chewie");
        var warRoom = scn.GetDSCard("warRoom");

        scn.StartGame();
        scn.MoveLocationToTable(warRoom);
        scn.MoveCardsToLocation(warRoom, chewie);
        scn.MoveCardsToLSHand(findHan, han);
        scn.LSActivateForceCheat(6);
        scn.SkipToLSTurn(Phase.DEPLOY);

        assertTrue(scn.LSCardPlayAvailable(findHan, "Deploy Han"));
        scn.LSPlayCard(findHan, "Deploy Han");
        scn.PassAllResponses();

        assertAtLocation(warRoom, han, chewie);
    }
}
