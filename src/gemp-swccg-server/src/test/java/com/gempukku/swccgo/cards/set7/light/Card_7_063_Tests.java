package com.gempukku.swccgo.cards.set7.light;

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
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_7_063_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("sacrifice", "7_63");
                    put("sacrifice2", "7_63");
                    put("leia", "1_17");
                    put("luke", "1_19");
                    put("trooper", "1_28");
                    put("biggs", "1_3");
                    put("jungle", "4_86");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("tarkin", "1_179");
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
    public void HeroicSacrificeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("sacrifice").getBlueprint();

        assertEquals("Heroic Sacrifice", card.getTitle());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        assertEquals(CardSubtype.IMMEDIATE, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(Rarity.U, card.getRarity());
    }

    /** Light Side loses a battle at the site and forfeits the given character. */
    private void ForfeitFromLostBattle(VirtualTableScenario scn, PhysicalCardImpl site, String expectedResponse, PhysicalCardImpl forfeited, PhysicalCardImpl... rebels) {
        scn.MoveCardsToLocation(site, rebels);
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetDSCard("tarkin"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSFillerRange(1, 6));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        scn.SkipToDamageSegment(false);
        scn.LSChooseCard(forfeited);
        scn.DSPass();
        scn.LSExpectDecision(expectedResponse);
    }

    @Test
    public void HeroicSacrificePlacesForfeitedRebelOutOfPlayAndRetrievesTwoForce() {
        var scn = GetScenario();
        var sacrifice = scn.GetLSCard("sacrifice");
        var leia = scn.GetLSCard("leia");
        var luke = scn.GetLSCard("luke");

        //test1: deploys on the battle location
        //test2: the Rebel goes out of play
        //test3: retrieves 2 Force
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLSHand(sacrifice);
        ForfeitFromLostBattle(scn, site, "Just forfeited", leia, leia, luke);
        int lost = scn.GetLSLostPileCount();
        assertTrue(scn.LSCardPlayAvailable(sacrifice));
        scn.LSPlayCard(sacrifice);
        scn.LSChooseCard(site);
        scn.PassAllResponses();
        scn.LSChooseCard(leia);
        scn.PassAllResponses();

        assertTrue(scn.IsAttachedTo(site, sacrifice)); //test1
        assertInZone(Zone.OUT_OF_PLAY, leia); //test2
        assertEquals(lost - 1 - 2, scn.GetLSLostPileCount()); //test3
    }

    @Test
    public void HeroicSacrificeRetrievesTwoForceForEachHeroicSacrificeOnTable() {
        var scn = GetScenario();
        var sacrifice = scn.GetLSCard("sacrifice");
        var sacrifice2 = scn.GetLSCard("sacrifice2");
        var leia = scn.GetLSCard("leia");
        var luke = scn.GetLSCard("luke");

        var site = scn.GetDSStartingLocation();
        var otherSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.AttachCardsTo(otherSite, sacrifice2);
        scn.MoveCardsToLSHand(sacrifice);
        ForfeitFromLostBattle(scn, site, "Just forfeited", leia, leia, luke);
        int lost = scn.GetLSLostPileCount();
        scn.LSPlayCard(sacrifice);
        scn.LSChooseCard(site);
        scn.PassAllResponses();
        scn.LSChooseCard(leia);
        scn.PassAllResponses();

        assertEquals(lost - 1 - 4, scn.GetLSLostPileCount());
    }

    @Test
    public void HeroicSacrificeMayNotBeDeployedForRebelOfAbilityTwo() {
        var scn = GetScenario();
        var sacrifice = scn.GetLSCard("sacrifice");
        var biggs = scn.GetLSCard("biggs");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        scn.MoveCardsToLSHand(sacrifice);
        ForfeitFromLostBattle(scn, scn.GetDSStartingLocation(), "FORFEITED_TO_LOST_PILE_FROM_TABLE", biggs, biggs, luke);
        assertInZone(Zone.TOP_OF_LOST_PILE, biggs);

        assertFalse(scn.LSCardPlayAvailable(sacrifice));
    }

    @Test
    public void HeroicSacrificeMayNotBeDeployedAtNonBattleground() {
        var scn = GetScenario();
        var sacrifice = scn.GetLSCard("sacrifice");
        var leia = scn.GetLSCard("leia");
        var luke = scn.GetLSCard("luke");
        var jungle = scn.GetLSCard("jungle");

        scn.StartGame();
        scn.MoveLocationToTable(jungle);
        scn.MoveCardsToLSHand(sacrifice);
        ForfeitFromLostBattle(scn, jungle, "FORFEITED_TO_LOST_PILE_FROM_TABLE", leia, leia, luke);

        assertFalse(scn.LSCardPlayAvailable(sacrifice));
    }

    @Test
    public void HeroicSacrificeCanceledWhenOpponentControlsLocation() {
        var scn = GetScenario();
        var sacrifice = scn.GetLSCard("sacrifice");
        var leia = scn.GetLSCard("leia");

        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLSHand(sacrifice);
        ForfeitFromLostBattle(scn, site, "Just forfeited", leia, leia);
        scn.LSPlayCard(sacrifice);
        scn.LSChooseCard(site);
        scn.PassAllResponses();
        scn.LSChooseAction("Place Rebel out of play");
        scn.PassAllResponses();
        scn.LSChooseCard(leia);
        scn.PassAllResponses();

        assertInZone(Zone.OUT_OF_PLAY, leia);
        assertFalse(scn.IsAttachedTo(site, sacrifice));
        assertTrue(scn.GetLSLostPile().contains(sacrifice));
    }
}
