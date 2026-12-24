package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_7_280_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("lightroom", "1_123");
                    put("luke", "1_19");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("room", "7_280");
                    put("vader", "1_168");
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
    public void DeathStarDetentionBlockControlRoomStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("room").getBlueprint();

        assertEquals("Death Star: Detention Block Control Room", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(1, scn.GetDSIconsOnLocation(scn.GetDSCard("room")));
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.DARK_FORCE);
            add(Icon.INTERIOR_SITE);
            add(Icon.MOBILE);
            add(Icon.SCOMP_LINK);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private void ConvertLightRoom(VirtualTableScenario scn) {
        var lightroom = scn.GetLSCard("lightroom");
        var room = scn.GetDSCard("room");
        scn.StartGame();
        scn.MoveLocationToTable(lightroom);
        scn.MoveCardsToDSHand(room);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(room);
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, room);
        assertInZone(Zone.CONVERTED_LOCATIONS, lightroom);
    }

    private boolean LightMayDeployLightRoom(VirtualTableScenario scn, PhysicalCardImpl occupant) {
        var lightroom = scn.GetLSCard("lightroom");
        var room = scn.GetDSCard("room");
        scn.StartGame();
        scn.MoveLocationToTable(room);
        scn.MoveCardsToLocation(room, occupant);
        scn.MoveCardsToLSHand(lightroom);
        scn.SkipToLSTurn(Phase.DEPLOY);
        return scn.LSDeployAvailable(lightroom);
    }

    @Test
    public void DeathStarDetentionBlockControlRoomLightSideMayRaiseConvertedDetentionBlockControlRoomWhileControlling() {
        var scn = GetScenario();
        var lightroom = scn.GetLSCard("lightroom");
        var luke = scn.GetLSCard("luke");
        var room = scn.GetDSCard("room");

        ConvertLightRoom(scn);
        scn.MoveCardsToLocation(room, luke);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(room, "Raise converted");
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, lightroom);
        assertInZone(Zone.CONVERTED_LOCATIONS, room);
    }

    @Test
    public void DeathStarDetentionBlockControlRoomLightSideMayNotRaiseConvertedDetentionBlockControlRoomWithoutControl() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var room = scn.GetDSCard("room");
        var bossk = scn.GetDSCard("bossk");

        ConvertLightRoom(scn);
        scn.MoveCardsToLocation(room, luke, bossk);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardActionAvailable(room));
    }

    @Test
    public void DeathStarDetentionBlockControlRoomDarkSideHasNoRaiseAction() {
        var scn = GetScenario();
        var room = scn.GetDSCard("room");
        var bossk = scn.GetDSCard("bossk");

        ConvertLightRoom(scn);
        scn.MoveCardsToLocation(room, bossk);
        scn.SkipToDSTurn(Phase.CONTROL);
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardActionAvailable(room, "Raise"));
    }

    @Test
    public void DeathStarDetentionBlockControlRoomMayNotBeConvertedWhileYouOccupyWithImperial() {
        var scn = GetScenario();
        var vader = scn.GetDSCard("vader");

        assertFalse(LightMayDeployLightRoom(scn, vader));
    }

    @Test
    public void DeathStarDetentionBlockControlRoomMayBeConvertedWhileYouOccupyWithoutImperial() {
        var scn = GetScenario();
        var bossk = scn.GetDSCard("bossk");

        assertTrue(LightMayDeployLightRoom(scn, bossk));
    }
}
