package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_3_063_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trench", "3_63");
                    put("luke", "1_19");
                    put("blaster", "1_152");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                    put("dsBlaster", "1_317");
                    put("vader", "1_168");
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
    public void HothSnowTrench2ndMarkerStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("trench").getBlueprint();

        assertEquals("Hoth: Snow Trench (2nd Marker)", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.HOTH);
            add(Icon.DARK_FORCE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.LIGHT_FORCE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.MARKER_2);
        }});
        assertEquals(1, card.getIconCount(Icon.DARK_FORCE));
        assertEquals(1, card.getIconCount(Icon.LIGHT_FORCE));
    }

    @Test
    public void HothSnowTrench2ndMarkerAddsOneToDarkSidesForceGenerationHereIfControlled() {
        var scn = GetScenario();
        var trench = scn.GetLSCard("trench");
        var trooper = scn.GetDSCard("trooper");

        //test1: no one here; test2: Dark Side controls; test3: Light Side controls
        scn.StartGame();
        scn.MoveLocationToTable(trench);
        var modifiers = scn.game().getModifiersQuerying();
        assertEquals(1, modifiers.getForceGenerationFromLocation(scn.gameState(), trench, VirtualTableScenario.DS), scn.epsilon); //test1
        scn.MoveCardsToLocation(trench, trooper);
        assertEquals(2, modifiers.getForceGenerationFromLocation(scn.gameState(), trench, VirtualTableScenario.DS), scn.epsilon); //test2
        assertEquals(1, modifiers.getForceGenerationFromLocation(scn.gameState(), trench, VirtualTableScenario.LS), scn.epsilon); //test2
    }

    private boolean HitByDestinyOf(int destiny, boolean here) {
        var scn = GetScenario();
        var site = here ? scn.GetLSCard("trench") : scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("trench"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("blaster"));
        scn.LSActivateForceCheat(3);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.DSPass();
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(scn.GetLSCard("blaster"));
        scn.LSChooseCard(scn.GetDSCard("vader"));
        scn.PassAllResponses();
        return scn.GetDSCard("vader").isHit();
    }

    @Test
    public void HothSnowTrench2ndMarkerAddsOneToLightSidesWeaponDestinyDrawsHere() {
        //test1: elsewhere 6 is not more than 6; test2: here 6 + 1 is; test3: here 5 + 1 is not
        assertFalse(HitByDestinyOf(6, false)); //test1
        assertTrue(HitByDestinyOf(6, true)); //test2
        assertFalse(HitByDestinyOf(5, true)); //test3
    }
}
