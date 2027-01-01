package com.gempukku.swccgo.cards.set4.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_4_080_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("anoat", "4_80");
                    put("field", "4_81");
                    put("xwing", "1_146");
                    put("xwing2", "1_146");
                }},
                new HashMap<>() {{
                    put("ugnaught", "5_105");
                    put("cruiser", "1_302");
                    put("trooper", "1_194");
                }},
                10,
                10,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DSStartingLocation("1_282"),
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void AnoatStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("anoat").getBlueprint();

        assertEquals("Anoat", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        assertEquals(CardSubtype.SYSTEM, card.getCardSubtype());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.DARK_FORCE);
            add(Icon.LIGHT_FORCE);
            add(Icon.LIGHT_FORCE);
            add(Icon.PLANET);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        assertEquals(5, card.getParsec());
    }

    @Test
    public void AnoatDarkSideUgnaughtsDeployFreeAboardStarshipsHereAndGainForfeitWhileControlling() {
        var scn = GetScenario();
        var anoat = scn.GetLSCard("anoat");
        var xwing = scn.GetLSCard("xwing");
        var ugnaught = scn.GetDSCard("ugnaught");
        var cruiser = scn.GetDSCard("cruiser");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        scn.MoveLocationToTable(anoat);
        scn.MoveCardsToLocation(anoat, cruiser);
        scn.MoveCardsToDSHand(ugnaught, trooper);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(ugnaught);
        scn.DSChooseCard(cruiser);
        scn.PassAllResponses();
        assertTrue(scn.IsAboard(cruiser, ugnaught));
        assertEquals(force, scn.GetDSForcePileCount());
        assertEquals(4, scn.GetForfeit(ugnaught), scn.epsilon);
        scn.MoveCardsToLocation(anoat, xwing);
        assertEquals(2, scn.GetForfeit(ugnaught), scn.epsilon);
    }

    @Test
    public void AnoatLightSideStarshipMayReactFromAsteroidSectorWhenOpponentInitiatesBattle() {
        var scn = GetScenario();
        var anoat = scn.GetLSCard("anoat");
        var field = scn.GetLSCard("field");
        var xwing = scn.GetLSCard("xwing");
        var xwing2 = scn.GetLSCard("xwing2");
        var cruiser = scn.GetDSCard("cruiser");

        scn.StartGame();
        scn.MoveLocationToTable(anoat);
        scn.MoveLocationToTable(field, scn.gameState().getLocationPlacement(scn.game(), field, "Anoat", null).getFirst());
        scn.MoveCardsToLocation(anoat, cruiser, xwing);
        scn.MoveCardsToLocation(field, xwing2);
        scn.EnsureLSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(anoat);
        assertTrue(scn.LSCardActionAvailable(anoat, "Move starship away as a 'react'"));
        scn.LSUseCardAction(anoat, "Move starship as a 'react'");
        scn.LSChooseCard(xwing2);
        scn.PassAllResponses();
        assertAtLocation(anoat, xwing2);
        assertTrue(scn.IsParticipatingInBattle(xwing2));
    }

    @Test
    public void AnoatLightSideStarshipMayReactAwayToAsteroidSector() {
        var scn = GetScenario();
        var anoat = scn.GetLSCard("anoat");
        var field = scn.GetLSCard("field");
        var xwing = scn.GetLSCard("xwing");
        var cruiser = scn.GetDSCard("cruiser");

        scn.StartGame();
        scn.MoveLocationToTable(anoat);
        scn.MoveLocationToTable(field, scn.gameState().getLocationPlacement(scn.game(), field, "Anoat", null).getFirst());
        scn.MoveCardsToLocation(anoat, cruiser, xwing);
        scn.EnsureLSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(anoat);
        assertFalse(scn.LSCardActionAvailable(anoat, "Move starship as a 'react'"));
        scn.LSUseCardAction(anoat, "Move starship away as a 'react'");
        scn.LSChooseCard(xwing);
        scn.PassAllResponses();
        assertAtLocation(field, xwing);
    }

    @Test
    public void AnoatLightSideStarshipMayNotReactToBattleYouInitiated() {
        var scn = GetScenario();
        var anoat = scn.GetLSCard("anoat");
        var field = scn.GetLSCard("field");
        var xwing = scn.GetLSCard("xwing");
        var xwing2 = scn.GetLSCard("xwing2");
        var cruiser = scn.GetDSCard("cruiser");

        scn.StartGame();
        scn.MoveLocationToTable(anoat);
        scn.MoveLocationToTable(field, scn.gameState().getLocationPlacement(scn.game(), field, "Anoat", null).getFirst());
        scn.MoveCardsToLocation(anoat, cruiser, xwing);
        scn.MoveCardsToLocation(field, xwing2);
        scn.EnsureLSForcePile(3);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(anoat);
        assertTrue(scn.IsActiveBattle());
        assertFalse(scn.LSCardActionAvailable(anoat));
    }
}
