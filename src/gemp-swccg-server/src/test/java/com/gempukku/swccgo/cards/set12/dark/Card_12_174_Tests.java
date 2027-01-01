package com.gempukku.swccgo.cards.set12.dark;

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

import static org.junit.Assert.assertEquals;

public class Card_12_174_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("amidala", "14_25");
                }},
                new HashMap<>() {{
                    put("throne", "12_174");
                    put("gunray", "14_81");
                    put("haako", "12_117");
                    put("trooper", "1_194");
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
    public void NabooTheedPalaceThroneRoomStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("throne").getBlueprint();

        assertEquals("Naboo: Theed Palace Throne Room", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
            add(Icon.DARK_FORCE);
            add(Icon.INTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.LIGHT_FORCE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.THEED_PALACE_SITE);
        }});
        assertEquals(2, card.getIconCount(Icon.DARK_FORCE));
        assertEquals(1, card.getIconCount(Icon.LIGHT_FORCE));
    }

    private int DrainAtThroneRoom(boolean light, String character) {
        var scn = GetScenario();
        var throne = scn.GetDSCard("throne");
        scn.StartGame();
        scn.MoveLocationToTable(throne);
        scn.MoveCardsToLocation(throne, light ? scn.GetLSCard(character) : scn.GetDSCard(character));
        if (light) {
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.LSForceDrainAt(throne);
        }
        else {
            scn.SkipToPhase(Phase.CONTROL);
            scn.DSForceDrainAt(throne);
        }
        scn.PassResponses("FORCE_DRAIN_INITIATED");
        return scn.GetForceDrainTotal();
    }

    @Test
    public void NabooTheedPalaceThroneRoomLightSideForceDrainMinusOneUnlessAmidalaPresent() {
        assertEquals(1, DrainAtThroneRoom(true, "luke"));
        assertEquals(2, DrainAtThroneRoom(true, "amidala"));
    }

    @Test
    public void NabooTheedPalaceThroneRoomDarkSideForceDrainPlusOneIfHaakoOrGunrayPresent() {
        assertEquals(1, DrainAtThroneRoom(false, "trooper"));
        assertEquals(2, DrainAtThroneRoom(false, "gunray"));
        assertEquals(2, DrainAtThroneRoom(false, "haako"));
    }
}
