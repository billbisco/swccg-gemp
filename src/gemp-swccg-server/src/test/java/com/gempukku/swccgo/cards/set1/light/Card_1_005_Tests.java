package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/** C-3PO (See-Threepio) */
public class Card_1_005_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "1_5"); // C-3PO (See-Threepio)
                    put("artoo", "2_14"); // R2-D2 (Artoo-Detoo)
                    put("rebel", "1_28"); // Rebel Trooper
                    put("rebel2", "1_28"); // Rebel Trooper
                    put("lin", "1_18"); // LIN-V8K (Elleyein-Veeatekay)
                }},
                new HashMap<>() {{
                    put("trooper", "1_194"); // Stormtrooper
                    put("r1", "1_192"); // R1-G4 (Arone-Geefour)
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void C3POStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("C-3PO (See-Threepio)", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DROID);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
        add(Persona.C3PO);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
        add(ModelType.PROTOCOL);
        }});
    }

    /** Total Light Side power in a battle at the Dark Side starting location with the given Light Side cards. */
    private int GetTotalPower(String... cards) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        for (String name : cards)
            scn.MoveCardsToLocation(site, scn.GetLSCard(name));
        scn.MoveCardsToLocation(site, scn.GetDSCard("trooper"), scn.GetDSCard("r1"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureLSForcePile(2);
        scn.LSInitiateBattle(site);
        scn.PassAllResponses();
        return scn.GetLSTotalPower();
    }

    @Test
    public void C3POAddsTwoToTotalPowerForEachOfYourDroidAndRebelPairsPresent() {
        //test1: one pair; test2: one droid with two Rebels is one pair; test3: two pairs; test4: two droids with one Rebel is one pair
        assertEquals(1 + 1 + 2, GetTotalPower("card", "rebel")); //test1
        assertEquals(1 + 1 + 1 + 2, GetTotalPower("card", "rebel", "rebel2")); //test2
        assertEquals(1 + 0 + 1 + 1 + 4, GetTotalPower("card", "lin", "rebel", "rebel2")); //test3
        assertEquals(1 + 0 + 1 + 2, GetTotalPower("card", "lin", "rebel")); //test4
    }

    @Test

    public void C3POMakesR2D2ForfeitPlusTwoOnlyWhenPresent() {

        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"), scn.GetLSCard("lin"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("artoo"));
        assertEquals(4, scn.GetForfeit(scn.GetLSCard("artoo")));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("artoo"));
        assertEquals(4 + 2, scn.GetForfeit(scn.GetLSCard("artoo")));
        assertEquals(4, scn.GetForfeit(scn.GetLSCard("lin")));
    }
}
