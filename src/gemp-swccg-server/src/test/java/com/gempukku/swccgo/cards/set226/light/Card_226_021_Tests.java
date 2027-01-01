package com.gempukku.swccgo.cards.set226.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/** Mapuzo: Mining Village */
public class Card_226_021_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "226_21"); // Mapuzo: Mining Village
                    put("miner", "224_10"); // Beilert Valance
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                    put("dooku", "213_3"); // Darth Tyranus
                    put("saber", "200_142"); // Dooku's Lightsaber
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void MapuzoMiningVillageStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Mapuzo: Mining Village", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(2, scn.GetLSIconsOnLocation(scn.GetLSCard("card")));
        assertEquals(1, scn.GetDSIconsOnLocation(scn.GetLSCard("card")));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.LIGHT_FORCE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.DARK_FORCE);
            add(Icon.VIRTUAL_SET_26);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void MapuzoMiningVillageAddsOneToPowerOfLightSidesMinersHere() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("miner"));
        int power = scn.GetPower(scn.GetLSCard("miner"));
        scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetLSCard("miner"), scn.GetLSCard("luke"));
        assertEquals(power + 1, scn.GetPower(scn.GetLSCard("miner")));
        assertEquals(3, scn.GetPower(scn.GetLSCard("luke")));
    }

    /** Total of a Dark Side Force drain here with Dooku, whose lightsaber adds 1, and Vader or not. */
    private int GetForceDrainTotal(VirtualTableScenario scn) {
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetDSCard("dooku"));
        scn.AttachCardsTo(scn.GetDSCard("dooku"), scn.GetDSCard("saber"));
        return DrainHere(scn);
    }

    private int DrainHere(VirtualTableScenario scn) {
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(scn.GetLSCard("card"));
        scn.LSPass();
        scn.DSUseCardAction(scn.GetDSCard("saber"), "Add 1 to Force drain");
        scn.PassAllResponsesUntil("Choose Force to lose");
        return scn.GetForceDrainTotal();
    }

    @Test
    public void MapuzoMiningVillageLeavesDarkSidesForceDrainBonusHereWithoutVaderOrInquisitor() {
        var scn = GetScenario();
        scn.StartGame();
        assertEquals(2 + 1, GetForceDrainTotal(scn));
    }

    @Test
    public void MapuzoMiningVillageKeepsDarkSidesForceDrainsHereFromBeingModifiedWhileVaderIsPresent() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetDSCard("vader"));
        assertEquals(2, GetForceDrainTotal(scn));
    }
}
