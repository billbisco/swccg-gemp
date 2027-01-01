package com.gempukku.swccgo.cards.set12.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

public class Card_12_097_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("card", "12_97");
                    put("senate", "12_167");
                    put("isd", "1_302");
                    put("tie", "1_304");
                    put("tatooine", "1_289");
                    put("trooper", "1_194");
                    put("kessel", "1_288");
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
    public void AksMoeStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Aks Moe", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REPUBLIC);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EPISODE_I);
            add(Icon.REPUBLIC);
            add(Icon.CORUSCANT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SENATOR);
        }});
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
    }

    private int drain(VirtualTableScenario scn, PhysicalCardImpl aksMoeAt, PhysicalCardImpl system) {
        var senate = scn.GetDSCard("senate");
        var tatooine = scn.GetDSCard("tatooine");
        var kessel = scn.GetDSCard("kessel");
        var card = scn.GetDSCard("card");
        var dsite = scn.GetDSStartingLocation();
        var trooper = scn.GetDSCard("trooper");
        var isd = scn.GetDSCard("isd");
        scn.StartGame();
        scn.MoveLocationToTable(senate);
        scn.MoveLocationToTable(tatooine);
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(aksMoeAt, card);
        scn.MoveCardsToLocation(dsite, trooper);
        scn.MoveCardsToLocation(system, isd);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(system);
        scn.PassForceDrainStartResponses();
        return scn.GetForceDrainTotal();
    }

    @Test
    public void AksMoeInSenateMajorityAddsOneToForceDrainAtBattlegroundSystemWhereYouOccupyARelatedSite() {
        var scn = GetScenario();
        var tatooine = scn.GetDSCard("tatooine");
        var senate = scn.GetDSCard("senate");

        assertEquals(scn.GetLSIconsOnLocation(tatooine) + 1, drain(scn, senate, tatooine));
    }

    @Test
    public void AksMoeAddsNothingAtASystemWithoutARelatedSiteYouOccupy() {
        var scn = GetScenario();
        var kessel = scn.GetDSCard("kessel");
        var senate = scn.GetDSCard("senate");

        assertEquals(scn.GetLSIconsOnLocation(kessel), drain(scn, senate, kessel));
    }

    @Test
    public void AksMoeAddsNothingWhileNotInASenateMajority() {
        var scn = GetScenario();
        var tatooine = scn.GetDSCard("tatooine");
        var lsite = scn.GetLSStartingLocation();

        assertEquals(scn.GetLSIconsOnLocation(tatooine), drain(scn, lsite, tatooine));
    }

    @Test
    public void AksMoeInSenateMajorityYourCapitalStarshipsArePowerPlusTwo() {
        var scn = GetScenario();
        var senate = scn.GetDSCard("senate");
        var kessel = scn.GetDSCard("kessel");
        var isd = scn.GetDSCard("isd");
        var tie = scn.GetDSCard("tie");
        var lsite = scn.GetLSStartingLocation();
        var card = scn.GetDSCard("card");

        scn.StartGame();
        scn.MoveLocationToTable(senate);
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, isd, tie);
        scn.MoveCardsToLocation(lsite, card);
        int isdPower = scn.GetPower(isd);
        int tiePower = scn.GetPower(tie);
        scn.MoveCardsToLocation(senate, card);
        assertEquals(isdPower + 2, scn.GetPower(isd));
        assertEquals(tiePower, scn.GetPower(tie));
    }
}
