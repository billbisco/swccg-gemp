package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.common.CardSubtype;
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

import static org.junit.Assert.assertEquals;

public class Card_3_055_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("hoth", "3_55");
                    put("corvette", "1_140");
                    put("xwing", "1_146");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("corridor", "3_146");
                    put("imperialClass", "1_302");
                    put("tie", "1_304");
                    put("vader", "1_168");
                    put("rendili", "7_287");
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
    public void HothStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("hoth").getBlueprint();

        assertEquals("Hoth", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.HOTH, card.getExpansionSet());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SYSTEM, card.getCardSubtype());
        assertEquals(5, card.getParsec());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.HOTH);
            add(Icon.LIGHT_FORCE);
            add(Icon.DARK_FORCE);
            add(Icon.PLANET);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void HothForceIconsAreCorrect() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("hoth"));
        assertEquals(2, scn.GetLSIconsOnLocation(scn.GetLSCard("hoth")));
        assertEquals(1, scn.GetDSIconsOnLocation(scn.GetLSCard("hoth")));
    }

    /**
     * Total power of the player in a battle that this player's character fights at a site, with two of the player's
     * starships at the system (or at another system), and the opponent's starship there or not.
     */
    private int TotalPower(boolean darkSide, boolean atSystem, boolean contested, boolean relatedSite) {
        var scn = GetScenario();
        scn.StartGame();
        var system = scn.GetLSCard("hoth");
        scn.MoveLocationToTable(system);
        scn.MoveLocationToTable(scn.GetDSCard("rendili"));
        if (scn.GetDSCard("corridor").getZone() != Zone.LOCATIONS)
            scn.MoveLocationToTable(scn.GetDSCard("corridor"));
        var starshipsAt = atSystem ? system : scn.GetDSCard("rendili");
        if (darkSide)
            scn.MoveCardsToLocation(starshipsAt, scn.GetDSCard("imperialClass"), scn.GetDSCard("tie"));
        else
            scn.MoveCardsToLocation(starshipsAt, scn.GetLSCard("corvette"), scn.GetLSCard("xwing"));
        if (contested)
            scn.MoveCardsToLocation(system, darkSide ? scn.GetLSCard("corvette") : scn.GetDSCard("tie"));
        var site = relatedSite ? scn.GetDSCard("corridor") : scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.SkipToEndOfPowerSegment(false);
        return darkSide ? scn.GetDSTotalPower() : scn.GetLSTotalPower();
    }

    @Test
    public void HothAddsOneToDarkSideTotalPowerForEachStarshipWhenControlled() {
        assertEquals(8, TotalPower(true, true, false, true));
        assertEquals(6, TotalPower(true, true, true, true));
        assertEquals(6, TotalPower(true, false, false, true));
        assertEquals(6, TotalPower(true, true, false, false));
    }

    @Test
    public void HothAddsOneToLightSideTotalPowerForEachStarshipWhenControlled() {
        assertEquals(5, TotalPower(false, true, false, true));
        assertEquals(3, TotalPower(false, true, true, true));
        assertEquals(3, TotalPower(false, false, false, true));
        assertEquals(3, TotalPower(false, true, false, false));
    }
}
