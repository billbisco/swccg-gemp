package com.gempukku.swccgo.cards.set14.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_14_002_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("left", "14_2");
                    put("cruiser", "12_93");
                    put("xwing", "1_146");
                    put("torpedoes", "1_158");
                    put("corvette", "1_140");
                    put("quad", "1_159");
                    put("luke", "1_19");
                    put("leia", "1_17");
                    put("tatooine", "1_127");
                }},
                new HashMap<>() {{
                    put("destroyer", "1_302");
                    put("dantooine", "1_282");
                    put("tie", "1_304");
                    put("tielaser", "2_158");
                    put("vader", "1_168");
                    put("tarkin", "1_179");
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
    public void LetsGoLeftStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("left").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(ExpansionSet.THEED_PALACE, card.getExpansionSet());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ADMIRALS_ORDER);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.THEED_PALACE);
            add(Icon.EPISODE_I);
            add(Icon.ADMIRALS_ORDER);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void LetsGoLeftSubtractsFourFromForfeitOfNonPilotCharactersAboardStarships() {
        var scn = GetScenario();
        //test1: either player's non-pilot character aboard a starship
        //test2: a pilot character aboard, and a non-pilot character at a site, are unchanged
        var left = scn.GetLSCard("left");
        var corvette = scn.GetLSCard("corvette");
        var luke = scn.GetLSCard("luke");
        var leia = scn.GetLSCard("leia");
        var dantooine = scn.GetDSCard("dantooine");
        var destroyer = scn.GetDSCard("destroyer");
        var vader = scn.GetDSCard("vader");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToLSSideOfTable(left);
        scn.MoveCardsToLocation(dantooine, corvette, destroyer);
        scn.BoardAsPassenger(corvette, luke, leia);
        scn.BoardAsPassenger(destroyer, vader, trooper);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertEquals(2, scn.GetForfeit(leia)); //test1
        assertEquals(0, scn.GetForfeit(trooper));
        assertEquals(7, scn.GetForfeit(luke)); //test2
        assertEquals(8, scn.GetForfeit(vader));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), leia);
        assertEquals(6, scn.GetForfeit(leia)); //test2
    }

        private void Hit(VirtualTableScenario scn, PhysicalCardImpl weapon, PhysicalCardImpl target) {
            boolean light = weapon.getOwner().equals(scn.LS);
            scn.LSActivateForceCheat(4);
            scn.DSActivateForceCheat(4);
            scn.StartBattleAndSkipToWeaponsSegment(weapon.getOwner(), scn.GetDSCard("dantooine"));
            scn.PrepareLSDestiny(7);
            scn.PrepareDSDestiny(7);
            if (light) {
                scn.LSUseCardAction(weapon);
                scn.LSChooseCard(target);
            } else {
                scn.DSUseCardAction(weapon);
                scn.DSChooseCard(target);
            }
            scn.PassAllResponses();
            assertTrue(target.isHit());
        }

    @Test
    public void LetsGoLeftMakesOpponentLoseTwoForceWhenTheirStarshipIsHitByProtonTorpedoes() {
        var scn = GetScenario();
        var left = scn.GetLSCard("left");
        var xwing = scn.GetLSCard("xwing");
        var torpedoes = scn.GetLSCard("torpedoes");
        var dantooine = scn.GetDSCard("dantooine");
        var destroyer = scn.GetDSCard("destroyer");

        scn.StartGame();
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToLSSideOfTable(left);
        scn.MoveCardsToLocation(dantooine, xwing, destroyer);
        scn.AttachCardsTo(xwing, torpedoes);
        Hit(scn, torpedoes, destroyer);

        assertTrue(scn.AwaitingDSForceLossPayment());
        scn.DSPayRemainingForceLossFromReserveDeck();
        assertEquals(2, scn.GetDSLostPileCount());
        assertEquals(0, scn.GetLSLostPileCount());
    }

    @Test
    public void LetsGoLeftMakesOpponentLoseOneForceWhenTheirStarshipIsHitByAnotherWeapon() {
        var scn = GetScenario();
        var left = scn.GetLSCard("left");
        var corvette = scn.GetLSCard("corvette");
        var quad = scn.GetLSCard("quad");
        var dantooine = scn.GetDSCard("dantooine");
        var tie = scn.GetDSCard("tie");

        scn.StartGame();
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToLSSideOfTable(left);
        scn.MoveCardsToLocation(dantooine, corvette, tie);
        scn.AttachCardsTo(corvette, quad);
        Hit(scn, quad, tie);

        scn.DSPayRemainingForceLossFromReserveDeck();
        assertEquals(1, scn.GetDSLostPileCount());
    }

    @Test
    public void LetsGoLeftMakesYouLoseOneForceWhenYourStarshipIsHit() {
        var scn = GetScenario();
        var left = scn.GetLSCard("left");
        var xwing = scn.GetLSCard("xwing");
        var dantooine = scn.GetDSCard("dantooine");
        var tie = scn.GetDSCard("tie");
        var tielaser = scn.GetDSCard("tielaser");

        scn.StartGame();
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToLSSideOfTable(left);
        scn.MoveCardsToLocation(dantooine, xwing, tie);
        scn.AttachCardsTo(tie, tielaser);
        Hit(scn, tielaser, xwing);

        assertTrue(scn.AwaitingLSForceLossPayment());
        scn.LSPayRemainingForceLossFromReserveDeck();
        assertEquals(1, scn.GetLSLostPileCount());
        assertEquals(0, scn.GetDSLostPileCount());
    }

        private float ImmunityLessThan(VirtualTableScenario scn, PhysicalCardImpl card) {
            return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
        }

    @Test
    public void LetsGoLeftGivesRepublicStarshipsImmunityToAttritionLessThanFourWhereTheyAreYourOnlyStarships() {
        var scn = GetScenario();
        //test1: your only starships at the system are Republic starships
        //test2: another of your starships there removes the immunity
        //test3: only at the system where that starship is
        var left = scn.GetLSCard("left");
        var cruiser = scn.GetLSCard("cruiser");
        var xwing = scn.GetLSCard("xwing");
        var tatooine = scn.GetLSCard("tatooine");
        var dantooine = scn.GetDSCard("dantooine");
        var destroyer = scn.GetDSCard("destroyer");

        scn.StartGame();
        scn.MoveLocationToTable(dantooine);
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLSSideOfTable(left);
        scn.MoveCardsToLocation(dantooine, cruiser, destroyer);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertEquals(4, ImmunityLessThan(scn, cruiser), scn.epsilon); //test1
        scn.MoveCardsToLocation(dantooine, xwing);
        assertEquals(0, ImmunityLessThan(scn, cruiser), scn.epsilon); //test2
        assertEquals(0, ImmunityLessThan(scn, xwing), scn.epsilon);
        scn.MoveCardsToLocation(tatooine, xwing);
        assertEquals(4, ImmunityLessThan(scn, cruiser), scn.epsilon); //test3
        assertEquals(0, ImmunityLessThan(scn, xwing), scn.epsilon);
    }

        /** Luke draws battle destiny against Vader and Tarkin, who may cancel an opponent's destiny just drawn. */
        private void LSDrawsBattleDestinyAgainstTarkin(VirtualTableScenario scn) {
            var site = scn.GetDSStartingLocation();
            scn.MoveCardsToLSSideOfTable(scn.GetLSCard("left"));
            scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("vader"), scn.GetDSCard("tarkin"));
            scn.LSStartBattleAndSkipToWeaponsSegment(site);
            scn.PrepareLSDestiny(4);
            scn.SkipToEndOfPowerSegment(true);
        }

    @Test
    public void LetsGoLeftPreventsOpponentFromCancelingYourBattleDestinyAtSitesRelatedToSystemYouOccupy() {
        var scn = GetScenario();
        var left = scn.GetLSCard("left");
        var xwing = scn.GetLSCard("xwing");
        var tatooine = scn.GetLSCard("tatooine");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, xwing);
        LSDrawsBattleDestinyAgainstTarkin(scn);

        assertFalse(scn.DSDecisionAvailable("Just drew"));
        assertEquals(4, scn.GetLSTotalDestiny());
    }

    @Test
    public void LetsGoLeftDoesNotProtectBattleDestinyWhenYouDoNotOccupyTheRelatedSystem() {
        var scn = GetScenario();
        var left = scn.GetLSCard("left");
        var xwing = scn.GetLSCard("xwing");
        var tatooine = scn.GetLSCard("tatooine");
        var dantooine = scn.GetDSCard("dantooine");
        var tarkin = scn.GetDSCard("tarkin");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToLocation(dantooine, xwing);
        LSDrawsBattleDestinyAgainstTarkin(scn);

        assertTrue(scn.DSCardActionAvailable(tarkin, "Cancel"));
    }
}
