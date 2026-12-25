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
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_5_172_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("leia", "1_17");
                }},
                new HashMap<>() {{
                    put("tower", "5_172");
                    put("lando", "5_99");
                    put("tk", "1_194");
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
    public void CloudCitySecurityTowerStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("tower").getBlueprint();

        assertEquals("Cloud City: Security Tower", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(Rarity.C, card.getRarity());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.INTERIOR_SITE);
            add(Icon.MOBILE);
            add(Icon.SCOMP_LINK);
            add(Icon.CLOUD_CITY);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.CLOUD_CITY_LOCATION);
            add(Keyword.PRISON);
        }});
    }

    @Test
    public void CloudCitySecurityTowerTakesLandoIntoHandOncePerGame() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tower"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("lando"));
        scn.DSUseCardAction(scn.GetDSCard("tower"));
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSCard("lando"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("lando"));
        scn.SkipToDSTurn(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("tower")));
    }

    @Test
    public void CloudCitySecurityTowerReleasesOneCaptiveHereInsteadOfForceDraining() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tower"));
        scn.gameState().imprisonCharacter(scn.game(), scn.GetLSCard("leia"), scn.GetDSCard("tower"));
        scn.MoveCardsToLocation(scn.GetDSCard("tower"), scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.LSForceDrainAvailable(scn.GetDSCard("tower")));
        scn.LSUseCardAction(scn.GetDSCard("tower"), "Release");
        if (scn.LSAnyDecisionsAvailable() && scn.LSHasCardChoiceAvailable(scn.GetLSCard("leia")))
            scn.LSChooseCard(scn.GetLSCard("leia"));
        scn.PassAllResponses();
        if (scn.LSReleaseDecisionAvailable())
            scn.LSChooseRally();
        scn.PassAllResponses();
        assertFalse(scn.GetLSCard("leia").isCaptive());
        assertAtLocation(scn.GetDSCard("tower"), scn.GetLSCard("leia"));
        scn.DSPass();
        assertFalse(scn.LSForceDrainAvailable(scn.GetDSCard("tower")));
    }

    @Test
    public void CloudCitySecurityTowerRequiresControlToReleaseCaptive() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tower"));
        scn.MoveCardsToLocation(scn.GetDSCard("tower"), scn.GetDSCard("tk"), scn.GetLSCard("luke"));
        scn.CaptureCardWith(scn.GetDSCard("tk"), scn.GetLSCard("leia"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(scn.GetDSCard("tower")));
    }
}
