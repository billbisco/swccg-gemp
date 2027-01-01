package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_7_271_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("boshek", "1_4");
                }},
                new HashMap<>() {{
                    put("room", "7_271");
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
    public void InterrogationRoomStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("room").getBlueprint();

        assertEquals("Cloud City: Interrogation Room", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(1, scn.GetDSIconsOnLocation(scn.GetDSCard("room")));
        assertEquals(1, scn.GetLSIconsOnLocation(scn.GetDSCard("room")));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.DARK_FORCE);
            add(Icon.INTERIOR_SITE);
            add(Icon.MOBILE);
            add(Icon.SCOMP_LINK);
            add(Icon.LIGHT_FORCE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.CLOUD_CITY_LOCATION);
        }});
    }

    private float DarkDrain(VirtualTableScenario scn) {
        var room = scn.GetDSCard("room");
        return scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), room, scn.DS);
    }

    @Test
    public void InterrogationRoomLightSideForceDrainIsOneMoreHere() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var room = scn.GetDSCard("room");

        scn.StartGame();
        scn.MoveLocationToTable(room);
        scn.MoveCardsToLocation(room, luke);
        assertEquals(1 + 1, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), room, scn.LS), scn.epsilon);
    }

    @Test
    public void InterrogationRoomDarkSideForceDrainIsOneMoreForEachCaptivePresentAndOneMoreIfUniqueRebel() {
        var scn = GetScenario();
        //test1: no captive: nothing
        //test2: a non-unique Rebel: +1
        //test3: and a unique Rebel: +2 more
        //test4: and a unique alien: +1 more
        var luke = scn.GetLSCard("luke");
        var boshek = scn.GetLSCard("boshek");
        var room = scn.GetDSCard("room");
        var bossk = scn.GetDSCard("bossk");

        scn.StartGame();
        var lsLocation = scn.GetLSStartingLocation();
        scn.MoveLocationToTable(room);
        scn.MoveCardsToLocation(room, bossk);
        scn.MoveCardsToLocation(lsLocation, luke, boshek, scn.GetLSFiller(1));
        assertEquals(1, DarkDrain(scn), scn.epsilon); //test1
        scn.CaptureCardWith(bossk, scn.GetLSFiller(1));
        assertEquals(1 + 1, DarkDrain(scn), scn.epsilon); //test2
        scn.CaptureCardWith(bossk, luke);
        assertEquals(1 + 1 + 2, DarkDrain(scn), scn.epsilon); //test3
        scn.CaptureCardWith(bossk, boshek);
        assertEquals(1 + 1 + 2 + 1, DarkDrain(scn), scn.epsilon); //test4
    }

    @Test
    public void InterrogationRoomDarkSideForceDrainIgnoresCaptiveAtAnotherSite() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var room = scn.GetDSCard("room");
        var bossk = scn.GetDSCard("bossk");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(room);
        scn.MoveCardsToLocation(room, scn.GetDSFiller(1));
        scn.MoveCardsToLocation(dsLocation, bossk, luke);
        scn.CaptureCardWith(bossk, luke);
        assertEquals(1, DarkDrain(scn), scn.epsilon);
    }
}
