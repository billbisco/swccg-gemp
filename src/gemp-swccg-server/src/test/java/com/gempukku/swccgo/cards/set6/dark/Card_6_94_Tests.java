package com.gempukku.swccgo.cards.set6.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_6_94_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("incinerator", "5_81");
                    put("lower", "5_82");
                    put("upper", "5_84");
                    put("bespin", "5_76");
                    put("xwing", "1_146");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("aqualish", "6_94");
                    put("aqualish2", "6_94");
                    put("baba", "1_190");
                    put("audience", "6_162");
                    put("deal", "5_115");
                    put("sector", "5_165");
                    put("warrior", "1_194");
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
    public void AqualishStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("aqualish").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.RESTRICTED_3, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        assertEquals(Species.AQUALISH, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.WARRIOR);
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void AqualishIsPowerPlusTwoAndForfeitPlusOneWhilePondaBabaAtAudienceChamber() {
        var scn = GetScenario();
        //test1: not while Ponda Baba is at another site
        //test2: wherever the Aqualish is
        var aqualish = scn.GetDSCard("aqualish");
        var baba = scn.GetDSCard("baba");
        var audience = scn.GetDSCard("audience");

        scn.StartGame();
        scn.MoveLocationToTable(audience);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), aqualish, baba);
        assertEquals(2, scn.GetPower(aqualish)); //test1
        assertEquals(2, scn.GetForfeit(aqualish));
        scn.MoveCardsToLocation(audience, baba);
        assertEquals(2 + 2, scn.GetPower(aqualish)); //test2
        assertEquals(2 + 1, scn.GetForfeit(aqualish));
    }

    private void CheckBattleWithoutForce(VirtualTableScenario scn, boolean allowed) {
        scn.SkipToPhase(Phase.CONTROL);
        scn.DrainDSForcePileTo(0);
        scn.SkipToPhase(Phase.BATTLE);
        assertTrue(scn.AwaitingDSBattlePhaseActions());
        assertEquals(allowed, scn.DSCanInitiateBattle(scn.GetDSStartingLocation()));
    }

    @Test
    public void AqualishMayInitiateBattleForFreeWherePresent() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var aqualish = scn.GetDSCard("aqualish");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), aqualish, luke);
        CheckBattleWithoutForce(scn, true);
    }

    @Test
    public void AqualishDoesNotMakeBattleFreeWhereNotPresent() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var aqualish = scn.GetDSCard("aqualish");
        var warrior = scn.GetDSCard("warrior");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), warrior, luke);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), aqualish);
        CheckBattleWithoutForce(scn, false);
    }

    /** Light Side occupies four Cloud City sites while Dark Deal is on table, and Dark Side's cards stand at two of them. */
    private void LSOccupiesFourSites(VirtualTableScenario scn, PhysicalCardImpl first, PhysicalCardImpl second) {
        var incinerator = scn.GetLSCard("incinerator");
        var lower = scn.GetLSCard("lower");
        var upper = scn.GetLSCard("upper");
        var bespin = scn.GetLSCard("bespin");
        var deal = scn.GetDSCard("deal");
        var sector = scn.GetDSCard("sector");
        scn.MoveLocationToTable(incinerator);
        scn.MoveLocationToTable(lower);
        scn.MoveLocationToTable(upper);
        scn.MoveLocationToTable(bespin);
        scn.MoveLocationToTable(sector);
        scn.AttachCardsTo(sector, deal);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), first);
        scn.MoveCardsToLocation(incinerator, second);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSFiller(1));
        scn.MoveCardsToLocation(incinerator, scn.GetLSFiller(2));
        scn.MoveCardsToLocation(lower, scn.GetLSFiller(3));
        scn.MoveCardsToLocation(upper, scn.GetLSFiller(4));
    }

    @Test
    public void AqualishAtCloudCitySiteMakesFiveBespinLocationsNeededToCancelDarkDeal() {
        var scn = GetScenario();
        //test1: four are not enough
        //test2: five are
        var bespin = scn.GetLSCard("bespin");
        var xwing = scn.GetLSCard("xwing");
        var aqualish = scn.GetDSCard("aqualish");
        var deal = scn.GetDSCard("deal");
        var sector = scn.GetDSCard("sector");
        var warrior = scn.GetDSCard("warrior");

        scn.StartGame();
        LSOccupiesFourSites(scn, aqualish, warrior);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.IsAttachedTo(sector, deal)); //test1
        scn.MoveCardsToLocation(bespin, xwing);
        scn.SkipToPhase(Phase.DEPLOY);
        assertInZone(Zone.LOST_PILE, deal); //test2
    }

    @Test
    public void AqualishCumulativelyMakesSixBespinLocationsNeededToCancelDarkDeal() {
        var scn = GetScenario();
        //test1: five are not enough against two Aqualish
        var bespin = scn.GetLSCard("bespin");
        var xwing = scn.GetLSCard("xwing");
        var aqualish = scn.GetDSCard("aqualish");
        var aqualish2 = scn.GetDSCard("aqualish2");
        var deal = scn.GetDSCard("deal");
        var sector = scn.GetDSCard("sector");

        scn.StartGame();
        LSOccupiesFourSites(scn, aqualish, aqualish2);
        scn.MoveCardsToLocation(bespin, xwing);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.IsAttachedTo(sector, deal)); //test1
    }

    @Test
    public void AqualishAwayFromCloudCityDoesNotProtectDarkDeal() {
        var scn = GetScenario();
        var aqualish = scn.GetDSCard("aqualish");
        var baba = scn.GetDSCard("baba");
        var deal = scn.GetDSCard("deal");
        var warrior = scn.GetDSCard("warrior");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), aqualish);
        LSOccupiesFourSites(scn, warrior, baba);
        scn.SkipToPhase(Phase.CONTROL);
        assertInZone(Zone.LOST_PILE, deal);
    }
}
