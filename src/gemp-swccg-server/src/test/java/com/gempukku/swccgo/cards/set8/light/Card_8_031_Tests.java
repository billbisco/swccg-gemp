package com.gempukku.swccgo.cards.set8.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_8_031_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("threepio", "8_31");
                    put("graak", "8_16");
                    put("kazak", "8_17");
                    put("luke", "1_19");
                    put("dense", "8_72");
                    put("great", "8_74");
                    put("rebel", "1_28");
                    put("lando", "5_5");
                    put("cantina", "1_128");
                    put("skreej", "6_42");
                    put("solo", "8_15");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("feeling", "4_116");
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
    public void ThreepioStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("threepio").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.DROID);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.C3PO);
        }});
    }

    /** Light Side deploys Threepio there for exactly this much Force. */
    private void LSDeploysThreepio(VirtualTableScenario scn, PhysicalCardImpl where, int cost) {
        var threepio = scn.GetLSCard("threepio");
        scn.MoveCardsToLSHand(threepio);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(5);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(threepio, where);
        assertEquals(force - cost, scn.GetLSForcePileCount());
    }

    @Test
    public void ThreepioDeploysForTwoLessOnEndor() {
        var scn = GetScenario();
        var dense = scn.GetLSCard("dense");

        scn.StartGame();
        scn.MoveLocationToTable(dense);
        LSDeploysThreepio(scn, dense, 2);
    }

    @Test
    public void ThreepioDeploysForFullCostElsewhere() {
        var scn = GetScenario();
        var dense = scn.GetLSCard("dense");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(dense);
        LSDeploysThreepio(scn, site, 4);
    }

    /** Luke battles Vader at the Dense Forest and draws 3; Dark Side has to face this attrition. */
    private void LSBattles(VirtualTableScenario scn, int attrition) {
        var luke = scn.GetLSCard("luke");
        var dense = scn.GetLSCard("dense");
        var vader = scn.GetDSCard("vader");
        scn.MoveCardsToLocation(dense, luke, vader);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(dense);
        scn.PrepareLSDestiny(3);
        scn.SkipToPowerSegment();
        scn.LSChooseYes();
        for (int i = 0; i < 40 && !scn.DSDecisionAvailable("Do you want to draw"); i++)
        scn.PlayerPass(scn.GetDecidingPlayer());
        scn.DSChooseNo();
        for (int i = 0; i < 40 && !scn.IsReachedDamageSegment(); i++)
        scn.PlayerPass(scn.GetDecidingPlayer());
        assertEquals(attrition, scn.GetUnpaidDSAttrition());
    }

    @Test
    public void ThreepioAddsOneToAttritionForEachEwokInBattleAtSameSite() {
        var scn = GetScenario();
        //test1: two Ewoks, 3 + 2
        var threepio = scn.GetLSCard("threepio");
        var graak = scn.GetLSCard("graak");
        var kazak = scn.GetLSCard("kazak");
        var dense = scn.GetLSCard("dense");

        scn.StartGame();
        scn.MoveLocationToTable(dense);
        scn.MoveCardsToLocation(dense, threepio, graak, kazak);
        LSBattles(scn, 5); //test1
    }

    @Test
    public void ThreepioAddsNothingToAttritionWithoutEwoksInBattle() {
        var scn = GetScenario();
        var threepio = scn.GetLSCard("threepio");
        var graak = scn.GetLSCard("graak");
        var dense = scn.GetLSCard("dense");
        var great = scn.GetLSCard("great");

        scn.StartGame();
        scn.MoveLocationToTable(dense);
        scn.MoveLocationToTable(great);
        scn.MoveCardsToLocation(great, graak);
        scn.MoveCardsToLocation(dense, threepio);
        LSBattles(scn, 3);
    }

    /** Vader battles a Rebel trooper and Threepio, and Light Side forfeits Threepio. */
    private void ThreepioIsForfeited(VirtualTableScenario scn) {
        var threepio = scn.GetLSCard("threepio");
        var rebel = scn.GetLSCard("rebel");
        var vader = scn.GetDSCard("vader");
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, threepio, rebel, vader);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.SkipToDamageSegment(false);
        scn.LSChooseCard(threepio);
    }

    @Test
    public void ThreepioMayGoToUsedPileWhenLostDuringBattle() {
        var scn = GetScenario();
        var threepio = scn.GetLSCard("threepio");

        scn.StartGame();
        ThreepioIsForfeited(scn);
        for (int i = 0; i < 20 && !(scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(threepio)); i++)
        scn.PlayerPass(scn.GetDecidingPlayer());
        scn.LSUseCardAction(threepio);
        scn.PassAllResponsesUntil("");
        assertInZone(Zone.USED_PILE, threepio);
    }

    @Test
    public void ThreepioMayStayInLostPileWhenLostDuringBattle() {
        var scn = GetScenario();
        var threepio = scn.GetLSCard("threepio");

        scn.StartGame();
        ThreepioIsForfeited(scn);
        scn.PassAllResponsesUntil("");
        assertInZone(Zone.LOST_PILE, threepio);
    }

    /** Bad Feeling Have I is on table and Light Side deploys the card there in their first turn; returns the Force used. */
    private int DeployCostWithBadFeeling(VirtualTableScenario scn, PhysicalCardImpl card, PhysicalCardImpl where) {
        var feeling = scn.GetDSCard("feeling");
        scn.MoveCardsToDSSideOfTable(feeling);
        scn.MoveCardsToLSHand(card);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(8);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(card, where);
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void ThreepioMakesCloudCityIconCharactersAtSameSiteImmuneToBadFeelingHaveI() {
        var scn = GetScenario();
        //test1: Lando (deploy 3) would cost 5
        var threepio = scn.GetLSCard("threepio");
        var lando = scn.GetLSCard("lando");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, threepio);
        assertEquals(3, DeployCostWithBadFeeling(scn, lando, site)); //test1
    }

    @Test
    public void ThreepioMakesCloudCityIconCharactersAtRelatedSiteImmuneToBadFeelingHaveI() {
        var scn = GetScenario();
        var threepio = scn.GetLSCard("threepio");
        var lando = scn.GetLSCard("lando");
        var cantina = scn.GetLSCard("cantina");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(cantina, threepio);
        assertEquals(3, DeployCostWithBadFeeling(scn, lando, site));
    }

    @Test
    public void ThreepioMakesJabbasPalaceIconCharactersImmuneToBadFeelingHaveI() {
        var scn = GetScenario();
        //test1: Tamtel Skreej is Lando (deploy 4)
        var threepio = scn.GetLSCard("threepio");
        var skreej = scn.GetLSCard("skreej");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, threepio);
        assertEquals(4, DeployCostWithBadFeeling(scn, skreej, site)); //test1
    }

    @Test
    public void ThreepioMakesEndorIconCharactersImmuneToBadFeelingHaveI() {
        var scn = GetScenario();
        var threepio = scn.GetLSCard("threepio");
        var solo = scn.GetLSCard("solo");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, threepio);
        assertEquals(6, DeployCostWithBadFeeling(scn, solo, site));
    }

    @Test
    public void ThreepioDoesNotHelpCharactersWithoutTheIcons() {
        var scn = GetScenario();
        //test1: Luke of Premiere (deploy 3) costs 5
        var threepio = scn.GetLSCard("threepio");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, threepio);
        assertEquals(5, DeployCostWithBadFeeling(scn, luke, site)); //test1
    }

    @Test
    public void ThreepioDoesNotHelpCharactersAtUnrelatedSites() {
        var scn = GetScenario();
        var threepio = scn.GetLSCard("threepio");
        var lando = scn.GetLSCard("lando");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        var chasm = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(chasm, threepio);
        assertEquals(5, DeployCostWithBadFeeling(scn, lando, site));
    }
}
