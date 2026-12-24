package com.gempukku.swccgo.cards.set1.light;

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

public class Card_1_137_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("jungle", "1_137");
                    put("luke", "1_19");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("stormtrooper", "1_194");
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
    public void Yavin4JungleStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("jungle").getBlueprint();

        assertEquals("Yavin 4: Jungle", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(Rarity.C2, card.getRarity());
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals("A Rebel alone here battles at power +2 and is immune to attrition.", card.getLocationLightSideGameText());
        assertEquals("If you control, Force drain +1 here.", card.getLocationDarkSideGameText());
        assertEquals(1, card.getIconCount(Icon.LIGHT_FORCE));
        assertEquals(0, card.getIconCount(Icon.DARK_FORCE));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.LIGHT_FORCE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.JUNGLE);
        }});
    }

    @Test
    public void Yavin4JungleMakesRebelAloneBattleAtPowerPlusTwoImmuneToAttrition() {
        var scn = GetScenario();
        var jungle = scn.GetLSCard("jungle");
        var luke = scn.GetLSCard("luke");
        var stormtrooper = scn.GetDSCard("stormtrooper");

        scn.StartGame();
        scn.MoveLocationToTable(jungle);
        scn.MoveCardsToLocation(jungle, luke, stormtrooper);
        assertEquals(3, scn.GetPower(luke));
        assertTrue(scn.IsImmuneToAttrition(luke));
        scn.LSActivateForceCheat(1);
        scn.StartBattleAndSkipToWeaponsSegment(jungle);
        assertEquals(5, scn.GetPower(luke));
    }

    @Test
    public void Yavin4JungleDoesNothingForRebelsWhoAreNotAlone() {
        var scn = GetScenario();
        var jungle = scn.GetLSCard("jungle");
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetLSCard("trooper");
        var stormtrooper = scn.GetDSCard("stormtrooper");

        scn.StartGame();
        scn.MoveLocationToTable(jungle);
        scn.MoveCardsToLocation(jungle, luke, trooper, stormtrooper);
        assertFalse(scn.IsImmuneToAttrition(luke));
        scn.LSActivateForceCheat(1);
        scn.StartBattleAndSkipToWeaponsSegment(jungle);
        assertEquals(3, scn.GetPower(luke));
    }

    @Test
    public void Yavin4JungleAddsOneToDarkSideForceDrain() {
        var scn = GetScenario();
        var jungle = scn.GetLSCard("jungle");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        scn.MoveLocationToTable(jungle);
        scn.MoveCardsToLocation(jungle, vader);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSForceDrainAt(jungle);
        scn.PassAllResponses();
        assertEquals(1 + 1, scn.GetForceDrainRemaining());
    }
}
