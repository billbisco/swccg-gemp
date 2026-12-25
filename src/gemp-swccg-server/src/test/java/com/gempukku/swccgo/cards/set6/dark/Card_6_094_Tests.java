package com.gempukku.swccgo.cards.set6.dark;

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
import static org.junit.Assert.assertTrue;

public class Card_6_094_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("trooper", "1_28");
                    put("xwing", "1_146");
                    put("xwing2", "1_146");
                }},
                new HashMap<>() {{
                    put("aqualish", "6_94");
                    put("ponda", "1_190");
                    put("chamber", "6_162");
                    put("deal", "5_115");
                    put("sector", "5_165");
                    put("bespin", "5_164");
                    put("dining", "5_168");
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

        assertEquals("Aqualish", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.RESTRICTED_3, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(Rarity.C, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.ALIEN);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private float Forfeit(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getForfeit(scn.gameState(), card);
    }

    @Test
    public void AqualishIsPowerPlusTwoAndForfeitPlusOneWhilePondaBabaAtAudienceChamber() {
        var scn = GetScenario();
        var aqualish = scn.GetDSCard("aqualish");
        var ponda = scn.GetDSCard("ponda");
        var chamber = scn.GetDSCard("chamber");

        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), aqualish, ponda);
        assertEquals(2, scn.GetPower(aqualish));
        assertEquals(2, Forfeit(scn, aqualish), scn.epsilon);
        scn.MoveCardsToLocation(chamber, ponda);
        assertEquals(4, scn.GetPower(aqualish));
        assertEquals(3, Forfeit(scn, aqualish), scn.epsilon);
    }

    @Test
    public void AqualishMayInitiateBattleForFreeWherePresent() {
        var scn = GetScenario();
        var aqualish = scn.GetDSCard("aqualish");
        var luke = scn.GetLSCard("luke");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, aqualish, luke);
        scn.SkipToDSTurn(Phase.BATTLE);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(site, "Initiate battle for free");
        scn.PassAllResponses();
        assertTrue(scn.IsActiveBattle());
        assertEquals(force, scn.GetDSForcePileCount());
    }

    @Test
    public void AqualishAtCloudCitySiteMakesDarkDealNeedOneMoreBespinLocationToCancel() {
        var scn = GetScenario();
        var aqualish = scn.GetDSCard("aqualish");
        var deal = scn.GetDSCard("deal");
        var sector = scn.GetDSCard("sector");
        var bespin = scn.GetDSCard("bespin");
        var dining = scn.GetDSCard("dining");
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetLSCard("trooper");
        var xwing = scn.GetLSCard("xwing");
        var xwing2 = scn.GetLSCard("xwing2");
        var walkway = scn.GetLSStartingLocation();

        //test1: the opponent occupies four Bespin locations
        scn.StartGame();
        scn.MoveLocationToTable(bespin);
        scn.MoveLocationToTable(sector);
        scn.MoveLocationToTable(dining);
        scn.AttachCardsTo(sector, deal);
        scn.MoveCardsToLocation(walkway, aqualish, trooper);
        scn.MoveCardsToLocation(dining, luke);
        scn.MoveCardsToLocation(bespin, xwing);
        scn.MoveCardsToLocation(sector, xwing2);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.IsAttachedTo(sector, deal)); //test1

        //test2: Aqualish leaves Cloud City
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), aqualish);
        scn.SkipToPhase(Phase.DEPLOY);
        assertInZone(Zone.LOST_PILE, deal); //test2
    }
}
