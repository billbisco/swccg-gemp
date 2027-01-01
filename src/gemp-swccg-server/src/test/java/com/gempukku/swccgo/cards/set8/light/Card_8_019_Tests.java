package com.gempukku.swccgo.cards.set8.light;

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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

public class Card_8_019_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "8_19");
                    put("derlin", "3_13");
                    put("cracken", "9_8");
                    put("madine", "8_14");
                    put("yarkora", "6_46");
                    put("yarkora2", "6_46");
                    put("rebelscout", "8_10");
                    put("landing", "8_77");
                    put("forest", "8_72");
                    put("rebel", "1_28");
                    put("falcon", "1_143");
                    put("kessel", "1_126");
                    put("desert", "6_85");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                    put("vader", "1_168");
                    put("scout", "8_92");
                    put("scout2", "8_92");
                    put("tie", "1_304");
                }},
                60, 60,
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
    public void LieutenantPageStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Lieutenant Page", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WARRIOR);
            add(Icon.REBEL);
            add(Icon.ENDOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SCOUT);
        }});
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
    }

    private int drawBattleDestiny(VirtualTableScenario scn, PhysicalCardImpl site, PhysicalCardImpl... others) {
        var card = scn.GetLSCard("card");
        var trooper = scn.GetDSCard("trooper");
        var rebel = scn.GetLSCard("rebel");
        scn.StartGame();
        if (site.getZone() != Zone.LOCATIONS) scn.MoveLocationToTable(site);
        scn.MoveCardsToLocation(site, card, trooper, rebel);
        scn.MoveCardsToLocation(site, others);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareLSDestiny(3);
        scn.SkipToPowerSegment();
        scn.LSChooseYes();
        scn.PassDestinyDrawResponses();
        return scn.GetLSTotalDestiny();
    }

    @Test
    public void LieutenantPageAddsOneToBattleDestinyWithMadineAtASite() {
        var scn = GetScenario();
        var lsite = scn.GetLSStartingLocation();
        var madine = scn.GetLSCard("madine");

        assertEquals(4, drawBattleDestiny(scn, lsite, madine));
    }

    @Test
    public void LieutenantPageAddsOneToBattleDestinyWithTwoOfYourOtherScoutsAtAnExteriorPlanetSite() {
        var scn = GetScenario();
        var dsite = scn.GetDSStartingLocation();
        var yarkora = scn.GetLSCard("yarkora");
        var yarkora2 = scn.GetLSCard("yarkora2");

        assertEquals(4, drawBattleDestiny(scn, dsite, yarkora, yarkora2));
    }

    @Test
    public void LieutenantPageAddsNothingWithOnlyOneOtherScout() {
        var scn = GetScenario();
        var dsite = scn.GetDSStartingLocation();
        var yarkora = scn.GetLSCard("yarkora");
        var lsf1 = scn.GetLSFiller(1);

        assertEquals(3, drawBattleDestiny(scn, dsite, yarkora, lsf1));
    }

    @Test
    public void LieutenantPageAddsNothingWithScoutsAtASiteThatIsNotAnExteriorPlanetSite() {
        var scn = GetScenario();
        var lsite = scn.GetLSStartingLocation();
        var yarkora = scn.GetLSCard("yarkora");
        var yarkora2 = scn.GetLSCard("yarkora2");

        assertEquals(3, drawBattleDestiny(scn, lsite, yarkora, yarkora2));
    }

    @Test
    public void LieutenantPageAddsNothingWithOpponentsScouts() {
        var scn = GetScenario();
        var dsite = scn.GetDSStartingLocation();
        var scout = scn.GetDSCard("scout");
        var scout2 = scn.GetDSCard("scout2");
        var lsf1 = scn.GetLSFiller(1);

        assertEquals(3, drawBattleDestiny(scn, dsite, scout, scout2, lsf1));
    }

    @Test
    public void LieutenantPageAddsNothingWithMadineAboardAStarship() {
        var scn = GetScenario();
        var kessel = scn.GetLSCard("kessel");
        var falcon = scn.GetLSCard("falcon");
        var tie = scn.GetDSCard("tie");
        var cracken = scn.GetLSCard("cracken");
        var card = scn.GetLSCard("card");
        var madine = scn.GetLSCard("madine");

        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, falcon, tie);
        scn.BoardAsPilot(falcon, cracken);
        scn.BoardAsPassenger(falcon, card, madine);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(kessel);
        scn.PrepareLSDestiny(3);
        scn.SkipToPowerSegment();
    }

    private int costOfScoutAt(VirtualTableScenario scn, PhysicalCardImpl site) {
        var card = scn.GetLSCard("card");
        var rebelscout = scn.GetLSCard("rebelscout");
        scn.StartGame();
        scn.MoveLocationToTable(site);
        scn.MoveCardsToLocation(site, card);
        scn.MoveCardsToLSHand(rebelscout);
        scn.LSActivateForceCheat(5);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(rebelscout, site);
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void LieutenantPageMakesYourRebelScoutsDeployOneLessToSameExteriorSite() {
        var scn = GetScenario();
        var rebelscout = scn.GetLSCard("rebelscout");
        var forest = scn.GetLSCard("forest");

        assertEquals(rebelscout.getBlueprint().getDeployCost().intValue() - 1, costOfScoutAt(scn, forest));
    }

    @Test
    public void LieutenantPageDoesNotReduceDeployCostAtRebelLandingSite() {
        var scn = GetScenario();
        var landing = scn.GetLSCard("landing");

        assertEquals(1, costOfScoutAt(scn, landing)); //2, less the site's own reduction
    }
}
