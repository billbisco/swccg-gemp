package com.gempukku.swccgo.cards.set217.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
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
import static org.junit.Assert.assertTrue;

public class Card_217_015_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("ezra", "210_14");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("gateway", "217_15");
                    put("vader", "1_168");
                    put("saber", "1_324");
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
    public void SithTempleGatewayStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("gateway").getBlueprint();

        assertEquals("Malachor: Sith Temple Gateway", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_17, card.getExpansionSet());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(0, scn.GetLSIconsOnLocation(scn.GetDSCard("gateway")));
        assertEquals(1, scn.GetDSIconsOnLocation(scn.GetDSCard("gateway")));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_17);
            add(Icon.DARK_FORCE);
            add(Icon.UNDERGROUND);
            add(Icon.INTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.CLOUD_CITY);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void SithTempleGatewayOpponentsWeaponsHereMayNotTargetEzra() {
        var scn = GetScenario();
        var gateway = scn.GetDSCard("gateway");
        var vader = scn.GetDSCard("vader");
        var saber = scn.GetDSCard("saber");
        var ezra = scn.GetLSCard("ezra");
        var luke = scn.GetLSCard("luke");
        scn.StartGame();
        scn.MoveLocationToTable(gateway);
        scn.MoveCardsToLocation(gateway, vader, ezra, luke);
        scn.AttachCardsTo(vader, saber);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(gateway);
        scn.PassAllResponses();
        scn.DSUseCardAction(saber);
        assertTrue(scn.DSHasCardChoiceAvailable(luke));
        assertTrue(scn.DSHasCardChoiceNotAvailable(ezra));
    }

    @Test
    public void SithTempleGatewayOpponentsWeaponsMayTargetEzraElsewhere() {
        var scn = GetScenario();
        var vader = scn.GetDSCard("vader");
        var saber = scn.GetDSCard("saber");
        var ezra = scn.GetLSCard("ezra");
        var luke = scn.GetLSCard("luke");
        var elsewhere = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(elsewhere, vader, ezra, luke);
        scn.AttachCardsTo(vader, saber);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(elsewhere);
        scn.PassAllResponses();
        scn.DSUseCardAction(saber);
        assertTrue(scn.DSHasCardChoicesAvailable(luke, ezra));
    }
}
