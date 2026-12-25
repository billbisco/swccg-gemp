package com.gempukku.swccgo.cards.set5.dark;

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

public class Card_5_130_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("han", "1_11");
                    put("trooper", "1_28");
                    put("luke", "1_19");
                    put("obiwan", "1_21");
                }},
                new HashMap<>() {{
                    put("scream", "5_130");
                    put("prison", "1_284");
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
    public void AiiiiAaaAggggggggggStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("scream").getBlueprint();

        assertEquals("Aiiii! Aaa! Agggggggggg!", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
        assertEquals(4, card.getDestiny(), scn.epsilon);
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

    private void captiveAtPrison(VirtualTableScenario scn, PhysicalCardImpl captive) {
        var scream = scn.GetDSCard("scream");
        var prison = scn.GetDSCard("prison");
        var bossk = scn.GetDSCard("bossk");
        var luke = scn.GetLSCard("luke");
        var obiwan = scn.GetLSCard("obiwan");

        scn.StartGame();
        scn.MoveLocationToTable(prison);
        scn.MoveCardsToLocation(prison, bossk, captive);
        scn.CaptureCardWith(bossk, captive);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), luke, obiwan);
        scn.MoveCardsToDSHand(scream);
        scn.SkipToDSTurn(Phase.CONTROL);
    }

    @Test
    public void AiiiiAaaAggggggggggMakesOpponentLoseOneForceForEachCharacterOfAbilityMoreThanTwo() {
        var scn = GetScenario();
        var scream = scn.GetDSCard("scream");
        var han = scn.GetLSCard("han");
        var trooper = scn.GetLSCard("trooper");

        //Luke and Obi-Wan count; a Rebel Trooper does not
        captiveAtPrison(scn, han);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), trooper);
        int lost = scn.GetLSLostPileCount();
        scn.DSPlayCard(scream);
        scn.DSChooseCard(han);
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(lost + 2, scn.GetLSLostPileCount());
        assertInZone(Zone.LOST_PILE, scream);
    }

    @Test
    public void AiiiiAaaAggggggggggRequiresCaptiveOfAbilityMoreThanOne() {
        var scn = GetScenario();
        var scream = scn.GetDSCard("scream");
        var trooper = scn.GetLSCard("trooper");

        captiveAtPrison(scn, trooper);
        assertFalse(scn.DSCardPlayAvailable(scream));
    }
}
