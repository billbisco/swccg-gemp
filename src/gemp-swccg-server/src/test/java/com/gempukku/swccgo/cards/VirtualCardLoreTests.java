package com.gempukku.swccgo.cards;

import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;

public class VirtualCardLoreTests {
    private static final Map<String, String> LIGHT_LORE = new LinkedHashMap<>() {{
        put("200_29", "The first step in removing a political opponent is to bring their reputation into question.");
        put("210_13", "Jon 'Dutch' Vander. Gold Squadron leader at Battle of Yavin. Prefers Y-wing fighters. Previously led squadron at Renforra Base. Emblem of Specter Squadron on his helmet.");
        put("217_42", "Anakin needed all the help he could get to evade Sebulba's tactics.");
        put("218_6", "A Jedi seeks nonviolent solutions to problems, but may fight to preserve the existence of life. An apprentice must learn which battles to fight and which to avoid.");
        put("218_19", "Luke had a falling out with his estranged father.");
        put("223_37", "'I don't like the look of this.'");
        put("223_40", "Wookiees are known to be fierce warriors. Combine high technology with a primitive lifestyle. Escaped Imperial slavery after the Battle of Endor.");
        put("223_44", "Passenger and cargo transport built by Gallofree Yards. Enormous cargo bays can be outfitted to safely accommodate large numbers of troops, munitions or supplies.");
        put("223_45", "'Lock S-foils in attack position.'");
        put("223_47", "A computer connection access port used mainly by droids to plug into database networks and locate information, evaluate threats, execute diagnostics or perform maintenance.");
        put("224_21", "Star Tours.");
        put("227_23", "When a Jedi dies, the spirit spreads through the Force and touches the living.");
    }};
    private static final Map<String, String> DARK_LORE = new LinkedHashMap<>() {{
        put("200_99", "'He is mired by baseless accusations of corruption.'");
        put("219_18", "Those who can use the Force are able to manipulate the objects around them to their advantage.");
        put("219_21", "The Empire's efficient, fear-driven logistical systems can quickly divert weapons and equipment from one conflict to another, focusing on regions of highest strategic priority.");
        put("220_2", "Anakin had to heed Qui-Gon's advice to avoid the rapidly approaching storm.");
        put("223_10", "Before an AT-AT's troops can disembark to engage the enemy, the walker must first destroy the Rebel traitors' defensive emplacements.");
        put("223_14", "'Evacuate? In our moment of triumph?'");
        put("223_28", "'With the blast shield down, I can't even see. How am I supposed to fight?'");
        put("224_7", "Star Tours.");
        put("227_14", "Tactical support starfighter that utilizes learning subroutines to maximize the effectiveness of droid starfighter offensive strategies.");
    }};

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    for (String id : LIGHT_LORE.keySet()) put(id, id);
                }},
                new HashMap<>() {{
                    for (String id : DARK_LORE.keySet()) put(id, id);
                }},
                20, 20, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void LightSideVirtualCardsShowTheLorePrintedOnThem() {
        var scn = GetScenario();
        LIGHT_LORE.forEach((id, lore) -> assertEquals(lore, scn.GetLSCard(id).getBlueprint().getLore()));
    }

    @Test
    public void DarkSideVirtualCardsShowTheLorePrintedOnThem() {
        var scn = GetScenario();
        DARK_LORE.forEach((id, lore) -> assertEquals(lore, scn.GetDSCard(id).getBlueprint().getLore()));
    }
}
