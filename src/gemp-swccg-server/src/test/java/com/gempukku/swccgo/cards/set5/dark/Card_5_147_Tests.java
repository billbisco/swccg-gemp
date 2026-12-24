package com.gempukku.swccgo.cards.set5.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.TargetId;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_5_147_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("demotion", "1_47");
                    put("restricted", "1_61");
                    put("delay", "2_34");
                    put("dantooineEffect", "2_39");
                    put("sanctuary", "4_17");
                    put("scramble", "4_37");
                    put("engage", "4_30");
                    put("noDis", "4_28");
                    put("asteroids", "4_18");
                    put("report", "4_34");
                    put("bidding", "4_42");
                    put("asteroid", "4_81");
                    put("recharging", "2_31");
                    put("traffic", "1_65");
                    put("dantooine", "1_122");
                }},
                new HashMap<>() {{
                    put("pointMan", "5_147");
                    put("tarkin", "1_179");
                    put("vader", "1_168");
                    put("superlaser", "2_161");
                    put("destroyer", "1_302");
                    put("deathStar", "2_143");
                    put("bodyguard", "1_180");
                    put("bay", "1_291");
                }},
                10,
                10,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void PointManStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("pointMan").getBlueprint();

        assertEquals("Point Man", card.getTitle());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.CLOUD_CITY);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
    }

    private void Target(PhysicalCardImpl utinni, PhysicalCardImpl target) {
        utinni.setTargetedCard(TargetId.UTINNI_EFFECT_TARGET_1, null, target, Filters.sameCardId(target));
    }

    @Test
    public void PointManCancelsEachListedCardOnTable() {
        var scn = GetScenario();
        var restricted = scn.GetLSCard("restricted");
        var delay = scn.GetLSCard("delay");
        var scramble = scn.GetLSCard("scramble");
        var engage = scn.GetLSCard("engage");
        var noDis = scn.GetLSCard("noDis");
        var demotion = scn.GetLSCard("demotion");
        var sanctuary = scn.GetLSCard("sanctuary");
        var dantooineEffect = scn.GetLSCard("dantooineEffect");
        var asteroids = scn.GetLSCard("asteroids");
        var report = scn.GetLSCard("report");
        var bidding = scn.GetLSCard("bidding");
        var asteroid = scn.GetLSCard("asteroid");
        var recharging = scn.GetLSCard("recharging");
        var traffic = scn.GetLSCard("traffic");
        var pointMan = scn.GetDSCard("pointMan");
        var tarkin = scn.GetDSCard("tarkin");
        var vader = scn.GetDSCard("vader");
        var superlaser = scn.GetDSCard("superlaser");
        var deathStar = scn.GetDSCard("deathStar");
        var destroyer = scn.GetDSCard("destroyer");
        var bodyguard = scn.GetDSCard("bodyguard");
        var bay = scn.GetDSCard("bay");

        var site = scn.GetDSStartingLocation();
        var system = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToDSHand(pointMan);
        scn.MoveCardsToLocation(site, tarkin, vader);
        scn.MoveLocationToTable(deathStar);
        scn.MoveLocationToTable(asteroid);
        scn.MoveLocationToTable(bay);
        scn.AttachCardsTo(deathStar, superlaser);
        scn.MoveCardsToDSSideOfTable(restricted, delay, scramble, engage);
        scn.MoveCardsToLSSideOfTable(noDis, traffic);
        scn.AttachCardsTo(tarkin, demotion);
        scn.AttachCardsTo(superlaser, recharging);
        scn.AttachCardsTo(asteroid, sanctuary, asteroids);
        scn.AttachCardsTo(system, dantooineEffect, bidding);
        scn.AttachCardsTo(vader, report);
        Target(asteroids, destroyer);
        Target(dantooineEffect, deathStar);
        Target(bidding, vader);
        Target(report, bodyguard);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), destroyer);
        scn.MoveCardsToLocation(bay, bodyguard);
        scn.SkipToPhase(Phase.CONTROL);

        for (var title : List.of("Demotion", "Restricted Deployment", "Commence Recharging", "Logistical Delay", "They're On Dantooine",
                "Asteroid Sanctuary", "Scramble", "Order To Engage", "No Disintegrations!", "Asteroids Do Not Concern Me",
                "Report To Lord Vader", "What Is Thy Bidding, My Master?")) {
            assertTrue(scn.DSCardPlayAvailable(pointMan, title));
        }
        assertEquals(12, scn.GetDSAvailableActions().stream().filter(x -> x.startsWith("Cancel ")).count());
        scn.DSPlayCard(pointMan, "Cancel Demotion");
        scn.DSChooseCard(demotion);
        scn.PassAllResponses();
        assertTrue(scn.GetLSLostPile().contains(demotion));
        assertTrue(scn.GetDSLostPile().contains(pointMan));
        assertTrue(scn.IsAttachedTo(vader, report));
    }

    @Test
    public void PointManCancelsDemotionAsItIsPlayed() {
        var scn = GetScenario();
        var demotion = scn.GetLSCard("demotion");
        var pointMan = scn.GetDSCard("pointMan");
        var tarkin = scn.GetDSCard("tarkin");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), tarkin);
        scn.MoveCardsToDSHand(pointMan);
        scn.MoveCardsToLSHand(demotion);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPlayCard(demotion);
        scn.LSChooseCard(tarkin);
        scn.PassForceUseResponses();
        assertTrue(scn.DSCardPlayAvailable(pointMan));
        scn.DSPlayCard(pointMan);
        scn.PassAllResponses();

        assertTrue(scn.GetLSLostPile().contains(demotion));
        assertTrue(scn.GetDSLostPile().contains(pointMan));
        assertEquals(4, scn.GetPower(tarkin));
    }

    @Test
    public void PointManNotPlayableWithoutListedCardOnTable() {
        var scn = GetScenario();
        var traffic = scn.GetLSCard("traffic");
        var pointMan = scn.GetDSCard("pointMan");

        scn.StartGame();
        scn.MoveCardsToDSHand(pointMan);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.MoveCardsToLSSideOfTable(traffic);

        assertFalse(scn.DSCardPlayAvailable(pointMan));
    }
}
