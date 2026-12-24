package com.gempukku.swccgo.cards.set219.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

public class Card_219_037_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("mandalore", "219_37");
                    put("bokatan", "217_30"); // Bo-Katan (a Mandalorian)
                    put("han", "1_11");
                    put("xwing", "1_146"); // X-wing
                    put("falcon", "1_143"); // Millennium Falcon
                    put("falcon2", "1_146"); // X-wing
                }},
                new HashMap<>() {{
                    put("darksaber", "214_3"); // Darksaber
                    put("gideon", "212_2"); // Moff Gideon
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void MandaloreStatsAreCorrect() {
        /**
         * Title: Mandalore
         * Side: Light
         * Type: Location
         * Subtype: System
         * Uniqueness: UNIQUE
         * Parsec: 4
         * Icons: Dark Force x1, Light Force x2, Planet, Virtual Set 19
         * Set: Virtual Set 19
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("mandalore").getBlueprint();

        assertEquals("Mandalore", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.SYSTEM, card.getCardSubtype());
        assertEquals(4, card.getParsec(), scn.epsilon);
        assertEquals(1, scn.GetIconCount(scn.GetLSCard("mandalore"), Icon.DARK_FORCE));
        assertEquals(2, scn.GetIconCount(scn.GetLSCard("mandalore"), Icon.LIGHT_FORCE));
        assertEquals(ExpansionSet.SET_19, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.LIGHT_FORCE);
            add(Icon.PLANET);
            add(Icon.VIRTUAL_SET_19);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario Table(String pilot) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("mandalore"));
        scn.MoveCardsToLocation(scn.GetLSCard("mandalore"), scn.GetLSCard("falcon"));
        scn.BoardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard("han"));
        if (pilot != null) scn.BoardAsPassenger(scn.GetLSCard("falcon"), scn.GetLSCard(pilot));
        return scn;
    }

    private int LSDrainAmount(VirtualTableScenario scn) {
        return Math.round(scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetLSCard("mandalore"), VirtualTableScenario.LS));
    }

    @Test
    public void MandaloreLightSideAddsOneToForceDrainWithYourMandalorian() {
        int base = LSDrainAmount(Table(null));
        assertEquals(base + 1, LSDrainAmount(Table("bokatan")));
        var scn = Table(null);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("bokatan"));
        assertEquals(base, LSDrainAmount(scn));
    }

    @Test
    public void MandaloreLightSideAddsTwoOnlyIfYourMandalorianArmedWithDarksaber() {
        //test1: the Mandalorian holds it; test2: opponent's character here holds it
        int base = LSDrainAmount(Table(null));
        var scn = Table("bokatan");
        scn.AttachCardsTo(scn.GetLSCard("bokatan"), scn.GetDSCard("darksaber"));
        assertEquals(base + 2, LSDrainAmount(scn)); //test1
        scn = Table("bokatan");
        scn.MoveCardsToLocation(scn.GetLSCard("mandalore"), scn.GetDSCard("destroyer"));
        scn.BoardAsPassenger(scn.GetDSCard("destroyer"), scn.GetDSCard("gideon"));
        scn.AttachCardsTo(scn.GetDSCard("gideon"), scn.GetDSCard("darksaber"));
        assertEquals(base + 1, LSDrainAmount(scn)); //test2
    }

    private VirtualTableScenario WithDarksaber(String bearer) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("mandalore"));
        scn.MoveCardsToLocation(scn.GetLSCard("mandalore"), scn.GetLSCard("xwing"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("gideon"), scn.GetLSCard("bokatan"));
        if ("gideon".equals(bearer)) scn.AttachCardsTo(scn.GetDSCard("gideon"), scn.GetDSCard("darksaber"));
        if ("bokatan".equals(bearer)) scn.AttachCardsTo(scn.GetLSCard("bokatan"), scn.GetDSCard("darksaber"));
        scn.MoveCardsToLSHand(scn.GetLSCard("falcon2"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(5);
        return scn;
    }

    private boolean MayDeployHere(VirtualTableScenario scn) {
        scn.SkipToPhase(Phase.DEPLOY);
        return scn.LSDeployAvailable(scn.GetLSCard("falcon2"));
    }

    @Test
    public void MandaloreDarkSideStopsOpponentDeployingAndDrainingWhileCharacterArmedWithDarksaber() {
        //test1: your character armed with it; test2: nobody; test3: opponent's character
        for (String bearer : new String[]{"gideon", null, "bokatan"}) {
            var scn = WithDarksaber(bearer);
            boolean free = !"gideon".equals(bearer);
            assertEquals(free, scn.LSForceDrainAvailable(scn.GetLSCard("mandalore")));
            assertEquals(free, MayDeployHere(scn));
        }
    }
}
