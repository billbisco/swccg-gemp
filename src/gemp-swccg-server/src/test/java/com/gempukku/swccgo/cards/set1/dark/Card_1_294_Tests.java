package com.gempukku.swccgo.cards.set1.dark;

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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1_294_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("farm", "1_294");
                    put("warrior", "1_194");
                    put("blaster2", "12_188");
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
    public void LarsMoistureFarmStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("farm").getBlueprint();

        assertEquals("Tatooine: Lars' Moisture Farm", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(Rarity.U2, card.getRarity());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(1, scn.GetLSIconsOnLocation(scn.GetDSCard("farm")));
        assertEquals(1, scn.GetDSIconsOnLocation(scn.GetDSCard("farm")));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.LIGHT_FORCE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.SCOMP_LINK);
            add(Icon.DARK_FORCE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FARM);
        }});
    }

    private boolean HitsLukeWithDestinyThree(boolean atFarm) {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var farm = scn.GetDSCard("farm");
        scn.StartGame();
        scn.MoveLocationToTable(farm);
        var site = atFarm ? farm : scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("warrior"), luke);
        scn.AttachCardsTo(scn.GetDSCard("warrior"), scn.GetDSCard("blaster2"));
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareDSDestiny(3);
        scn.DSUseCardAction(scn.GetDSCard("blaster2"), "Fire");
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        return luke.isHit();
    }

    @Test
    public void LarsMoistureFarmAddsOneToYourWeaponDestinyHere() {
        //Naboo Blaster adds 1; Luke's defense value is 4
        assertTrue(HitsLukeWithDestinyThree(true));
        assertFalse(HitsLukeWithDestinyThree(false));
    }

    @Test
    public void LarsMoistureFarmForceDrainIsPlusOneOnlyForDarkSide() {
        var scn = GetScenario();
        var farm = scn.GetDSCard("farm");
        var warrior = scn.GetDSCard("warrior");

        scn.StartGame();
        scn.MoveLocationToTable(farm);
        scn.MoveCardsToLocation(farm, warrior);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(farm);
        scn.PassForceDrainStartResponses();
        assertEquals(2, scn.GetForceDrainTotal());
        assertEquals(1, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), farm, scn.LS), scn.epsilon);
    }
}
