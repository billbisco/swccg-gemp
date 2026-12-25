package com.gempukku.swccgo.cards.set8.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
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

public class Card_8_111_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("barich", "8_111");
                    put("avarik", "8_95");
                    put("stormtrooper", "1_194");
                    put("bike", "8_169");
                    put("walker", "8_170");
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
    public void SergeantBarichStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("barich").getBlueprint();

        assertEquals("Sergeant Barich", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.IMPERIAL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BIKER_SCOUT);
        }});
    }

    private int PowerPilotedByBarich(String name) {
        var scn = GetScenario();
        var barich = scn.GetDSCard("barich");
        var vessel = scn.GetDSCard(name);
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), vessel);
        scn.BoardAsPilot(vessel, barich);
        return scn.GetPower(vessel);
    }

    @Test
    public void SergeantBarichAddsTwoToPowerOfAnythingHePilotsOrThreeToSpeederBike() {
        // Tempest 1 has power 6, Speeder Bike power 1
        assertEquals(8, PowerPilotedByBarich("walker"));
        assertEquals(4, PowerPilotedByBarich("bike"));
    }

    /** Barich and another Imperial battle Luke, who draws 5 for battle destiny. */
    private VirtualTableScenario BattleWith(String partner) {
        var scn = GetScenario();
        var barich = scn.GetDSCard("barich");
        var luke = scn.GetLSCard("luke");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, luke, barich, scn.GetDSCard(partner));
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareLSDestiny(5);
        scn.SkipToEndOfPowerSegment(true);
        scn.PrepareDSDestiny(3);
        return scn;
    }

    @Test
    public void SergeantBarichMaySubtractDestinyFromAttritionAndTotalPowerWithOtherBikerScout() {
        var scn = BattleWith("avarik");
        var barich = scn.GetDSCard("barich");
        assertEquals(8, scn.GetLSTotalPower());
        scn.LSPass();
        scn.DSUseCardAction(barich);
        scn.PassAllResponses();
        // Dark Side's power is 4
        assertEquals(1, scn.GetUnpaidDSBattleDamage());
        assertEquals(2, scn.GetUnpaidDSAttrition());
    }

    @Test
    public void SergeantBarichDestinyDrawIsOptional() {
        var scn = BattleWith("avarik");
        var barich = scn.GetDSCard("barich");
        scn.LSPass();
        assertTrue(scn.DSCardActionAvailable(barich));
        scn.DSPass();
        scn.PassAllResponses();
        assertEquals(5, scn.GetUnpaidDSAttrition());
    }

    @Test
    public void SergeantBarichMayNotSubtractWithoutOtherBikerScout() {
        var scn = BattleWith("stormtrooper");
        var barich = scn.GetDSCard("barich");
        scn.LSPass();
        assertFalse(scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(barich));
    }
}
