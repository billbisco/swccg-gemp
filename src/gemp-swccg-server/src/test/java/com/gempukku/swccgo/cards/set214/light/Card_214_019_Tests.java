package com.gempukku.swccgo.cards.set214.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_214_019_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>(),
                new HashMap<>() {{
                    put("stormtrooper", "1_194");
                }},
                20, 20,
                TigihWithHut(),
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void ChiefChirpasHutStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("hut").getBlueprint();

        assertEquals("Endor: Chief Chirpa's Hut", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_14, card.getExpansionSet());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(2, scn.GetLSIconsOnLocation(scn.GetLSCard("hut")));
        assertEquals(0, scn.GetDSIconsOnLocation(scn.GetLSCard("hut")));
        assertTrue(card.hasVirtualSuffix());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_14);
            add(Icon.LIGHT_FORCE);
            add(Icon.INTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.ENDOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private static StartingSetup TigihWithHut() {
        return new StartingSetup() {
            @Override
            public HashMap<String, String> Cards() {
                var cards = StartingSetup.ThereIsGoodInHimObjective.Cards();
                cards.put("hut", "214_19"); // Endor: Chief Chirpa's Hut (V)
                return cards;
            }

            @Override
            public void Setup(VirtualTableScenario scn) {
                StartingSetup.ThereIsGoodInHimObjective.Setup(scn);
            }
        };
    }

    @Test
    public void ChiefChirpasHutDeploysWithDeathStarIIObjectiveOnTable() {
        var scn = GetScenario();
        var hut = scn.GetLSCard("hut");
        var lsjk = scn.GetLSCard("lsjk");
        scn.StartGame();
        assertInZone(Zone.LOCATIONS, hut);
        assertAtLocation(hut, lsjk);
    }

    @Test
    public void ChiefChirpasHutLukeMovesToLandingPlatformForFreeDuringOpponentsTurnIfImperialThere() {
        var scn = GetScenario();
        var hut = scn.GetLSCard("hut");
        var lsjk = scn.GetLSCard("lsjk");
        var platform = scn.GetLSCard("platform");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        scn.StartGame();
        scn.MoveCardsToLocation(platform, stormtrooper);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DrainLSForcePileTo(0);
        scn.DSPass();
        scn.LSUseCardAction(hut, "Move Luke to Landing Platform");
        scn.LSChooseCard(hut);
        scn.LSChooseCard(platform);
        scn.LSChooseCard(lsjk);
        scn.PassAllResponses();
        assertFalse(scn.CardsAtLocation(hut, lsjk));
    }

    @Test
    public void ChiefChirpasHutLukeMayNotMoveWithoutImperialAtLandingPlatformOrDuringOwnTurn() {
        var scn = GetScenario();
        var hut = scn.GetLSCard("hut");
        var platform = scn.GetLSCard("platform");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        scn.StartGame();
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPass();
        assertFalse(scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(hut));

        scn.MoveCardsToLocation(platform, stormtrooper);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(hut));
    }
}
