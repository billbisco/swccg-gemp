package com.gempukku.swccgo.cards.set8.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Endor 8_151 Pitiful Little Band (swccg-guild/work#1668).
 *
 * Game text: "If your scout is battling opponent's scout, spy or operative, add one battle destiny. OR If you have a
 * spy or scout at Bunker or any prison, place out of play one captured spy of ability < 3 or captured operative
 * there. Retrieve Force equal to double that captive's forfeit."
 */
public class Card_8_151_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>()
                {{
                    put("leia", "1_17");          // spy, ability 3 (not < 3)
                    put("bothanspy", "7_5");      // spy, ability 2, forfeit 3
                    put("alderaanop", "7_1");     // operative, ability 1, forfeit 3
                    put("rebelscout", "3_16");    // scout only
                    put("tanus", "6_43");         // spy, ability 1 (elsewhere)
                }},
                new HashMap<>()
                {{
                    put("band", "8_151");
                    put("garindan", "1_177");     // DS spy
                    put("prison", "1_284");       // Death Star: Detention Block Corridor (prison)
                    put("cantina", "1_285");      // Death Star: Docking Bay 327 (not a prison)
                }},
                20,
                20,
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
    public void PitifulLittleBandStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("band").getBlueprint();

        assertEquals("Pitiful Little Band", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.ENDOR);
        }});
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(Rarity.C, card.getRarity());
    }

    private VirtualTableScenario setUpCaptives() {
        var scn = GetScenario();
        var band = scn.GetDSCard("band");
        var garindan = scn.GetDSCard("garindan");
        var prison = scn.GetDSCard("prison");
        var cantina = scn.GetDSCard("cantina");
        var escort1 = scn.GetDSFiller(1);
        var escort2 = scn.GetDSFiller(2);
        var escort3 = scn.GetDSFiller(3);
        var escort4 = scn.GetDSFiller(4);
        var escort5 = scn.GetDSFiller(5);

        scn.StartGame();
        scn.MoveCardsToDSHand(band);
        scn.MoveLocationToTable(prison);
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(prison, garindan, escort1, escort2, escort3, escort4);
        scn.MoveCardsToLocation(cantina, escort5);

        scn.CaptureCardWith(escort1, scn.GetLSCard("leia"));
        scn.CaptureCardWith(escort2, scn.GetLSCard("bothanspy"));
        scn.CaptureCardWith(escort3, scn.GetLSCard("alderaanop"));
        scn.CaptureCardWith(escort4, scn.GetLSCard("rebelscout"));
        scn.CaptureCardWith(escort5, scn.GetLSCard("tanus"));

        scn.SkipToDSTurn(Phase.DEPLOY);
        return scn;
    }

    @Test
    public void OnlyCapturedSpiesOfAbilityUnder3OrCapturedOperativesThereAreValidTargets() {
        var scn = setUpCaptives();
        var band = scn.GetDSCard("band");

        assertTrue(scn.GetLSCard("leia").isCaptive());
        assertTrue(scn.DSCardPlayAvailable(band));
        scn.DSPlayCard(band);

        assertTrue("captured spy of ability 2 at the prison is valid",
                scn.DSHasCardChoiceAvailable(scn.GetLSCard("bothanspy")));
        assertTrue("captured operative at the prison is valid",
                scn.DSHasCardChoiceAvailable(scn.GetLSCard("alderaanop")));
        assertTrue("captured spy of ability 3 (Leia) is not < 3",
                scn.DSHasCardChoiceNotAvailable(scn.GetLSCard("leia")));
        assertTrue("captured scout is neither spy nor operative",
                scn.DSHasCardChoiceNotAvailable(scn.GetLSCard("rebelscout")));
        assertTrue("captured spy at a site that is not where your spy/scout is",
                scn.DSHasCardChoiceNotAvailable(scn.GetLSCard("tanus")));
        assertTrue("your own spy is not a captive",
                scn.DSHasCardChoiceNotAvailable(scn.GetDSCard("garindan")));
        assertEquals(2, scn.DSGetCardChoiceCount());
    }

    @Test
    public void PlacesCaptiveOutOfPlayAndRetrievesDoubleItsForfeit() {
        var scn = setUpCaptives();
        var band = scn.GetDSCard("band");
        var bothan = scn.GetLSCard("bothanspy");

                // put some cards in Lost Pile so there is something to retrieve
        for (int i = 6; i <= 14; i++) {
            scn.MoveCardsToTopOfDSLostPile(scn.GetDSFiller(i));
        }
        int lostBefore = scn.GetDSLostPileCount();

        scn.DSPlayCard(band);
        scn.DSChooseCard(bothan);
        scn.PassAllResponses();

        assertEquals(Zone.OUT_OF_PLAY, bothan.getZone());
        // Bothan Spy forfeit 3 -> retrieve 6
        assertEquals(lostBefore - 6, scn.GetDSLostPileCount());
    }

    @Test
    public void NotPlayableWithoutYourSpyOrScoutThere() {
        var scn = GetScenario();
        var band = scn.GetDSCard("band");
        var prison = scn.GetDSCard("prison");
        var escort = scn.GetDSFiller(1);

        scn.StartGame();
        scn.MoveCardsToDSHand(band);
        scn.MoveLocationToTable(prison);
        scn.MoveCardsToLocation(prison, escort);
        scn.CaptureCardWith(escort, scn.GetLSCard("bothanspy"));
        scn.SkipToDSTurn(Phase.DEPLOY);

        assertFalse(scn.DSCardPlayAvailable(band));
    }
}
