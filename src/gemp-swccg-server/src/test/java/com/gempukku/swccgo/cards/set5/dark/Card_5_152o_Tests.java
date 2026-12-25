package com.gempukku.swccgo.cards.set5.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_5_152o_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("chewie", "2_3");
                }},
                new HashMap<>() {{
                    put("hope", "5_152o");
                    put("vader", "1_168");
                    put("tarkin", "1_179");
                    put("dining", "5_168");
                    put("vane", "5_127");
                    put("bossk", "4_92");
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
    public void ShatteredHopePrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("hope").getBlueprint();

        assertEquals("Shattered Hope", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(Rarity.U, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private boolean DSOffered(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(card);
    }

    private void winBattle(VirtualTableScenario scn, PhysicalCardImpl site, PhysicalCardImpl winner) {
        var hope = scn.GetDSCard("hope");
        var dining = scn.GetDSCard("dining");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        scn.MoveLocationToTable(dining);
        scn.MoveCardsToLocation(site, winner, luke);
        scn.MoveCardsToDSHand(hope);
        scn.LSActivateForceCheat(1);
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.DS, site);
        scn.SkipToDamageSegment(false);
        if (scn.GetUnpaidLSBattleDamage() > 0) {
            scn.LSPayRemainingBattleDamageFromReserveDeck();
        }
        scn.PassDamageSegmentActions();
    }

    @Test
    public void ShatteredHopePrintedRelocatesOpponentsCharacterToAdjacentSiteAfterYouWin() {
        var scn = GetScenario();
        var hope = scn.GetDSCard("hope");
        var vader = scn.GetDSCard("vader");
        var dining = scn.GetDSCard("dining");
        var luke = scn.GetLSCard("luke");
        var site = scn.GetLSStartingLocation();

        winBattle(scn, site, vader);
        assertTrue(scn.DSCardPlayAvailable(hope, "adjacent site"));
        assertFalse(scn.DSCardPlayAvailable(hope, "Weather Vane"));
        scn.DSPlayCard(hope, "adjacent site");
        scn.DSChooseCard(luke);
        scn.DSChooseCard(dining);
        scn.PassAllResponses();
        assertAtLocation(dining, luke);
        assertAtLocation(site, vader);
        assertInZone(Zone.LOST_PILE, hope);
    }

    @Test
    public void ShatteredHopePrintedMayRelocateThatCharacterToWeatherVaneOnCloudCity() {
        var scn = GetScenario();
        var hope = scn.GetDSCard("hope");
        var vader = scn.GetDSCard("vader");
        var vane = scn.GetDSCard("vane");
        var luke = scn.GetLSCard("luke");

        scn.MoveCardsToDSSideOfTable(vane);
        winBattle(scn, scn.GetLSStartingLocation(), vader);
        scn.DSPlayCard(hope, "Weather Vane");
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(vane, luke));
    }

    @Test
    public void ShatteredHopePrintedRequiresYourCharacterOfAbilityMoreThanThree() {
        var scn = GetScenario();
        var hope = scn.GetDSCard("hope");
        var tarkin = scn.GetDSCard("tarkin");

        //test1: Tarkin (ability 3) wins the battle
        winBattle(scn, scn.GetLSStartingLocation(), tarkin);
        assertFalse(scn.IsActiveBattle());
        assertFalse(DSOffered(scn, hope)); //test1
    }

    @Test
    public void ShatteredHopePrintedMayNotBePlayedAfterBattleAtExteriorSite() {
        var scn = GetScenario();
        var hope = scn.GetDSCard("hope");
        var vader = scn.GetDSCard("vader");

        winBattle(scn, scn.GetDSStartingLocation(), vader);
        assertFalse(DSOffered(scn, hope));
    }
}
