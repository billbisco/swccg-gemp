package com.gempukku.swccgo.cards.set6.light;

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

public class Card_6_002_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("ardon", "6_2");
                    put("vaporator", "1_41");
                    put("station", "1_37");
                    put("trooper", "1_28");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("camp", "1_292");
                    put("vader", "1_168");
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
    public void ArdonVaporCrellStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("ardon").getBlueprint();

        assertEquals("Ardon \"Vapor\" Crell", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void ArdonVaporCrellDeploysFreeOnlyOnTatooine() {
        for (boolean tatooine : new boolean[]{true, false}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveCardsToLSHand(scn.GetLSCard("ardon"));
            scn.EnsureLSForcePile(4);
            scn.SkipToLSTurn(Phase.DEPLOY);
            int force = scn.GetLSForcePileCount();
            scn.LSDeployCardAndPassResponses(scn.GetLSCard("ardon"), tatooine ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation());
            assertEquals(tatooine ? force : force - 2, scn.GetLSForcePileCount());
        }
    }

    /** What Light Side's Force drain at the Jawa Camp is worth more than its icons, with these devices there. */
    private int ExtraDrain(boolean ardonOnTatooine, String... devices) {
        var scn = GetScenario();
        var camp = scn.GetDSCard("camp");
        scn.StartGame();
        scn.MoveLocationToTable(camp);
        scn.MoveCardsToLocation(camp, scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(ardonOnTatooine ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation(), scn.GetLSCard("ardon"));
        scn.SkipToLSTurn(Phase.CONTROL);
        // attached after activation, because Hydroponics Station changes the activate phase
        for (String device : devices)
            scn.AttachCardsTo(camp, scn.GetLSCard(device));
        scn.LSForceDrainAt(camp);
        scn.PassForceDrainStartResponses();
        return scn.GetForceDrainTotal() - scn.GetDSIconsOnLocation(camp);
    }

    @Test
    public void ArdonVaporCrellAddsToForceDrainsAtSitesWithVaporatorOrHydroponicsStation() {
        assertEquals(1, ExtraDrain(true, "vaporator"));
        assertEquals(1, ExtraDrain(true, "station"));
        assertEquals(2, ExtraDrain(true, "vaporator", "station"));
        assertEquals(0, ExtraDrain(true));
    }

    @Test
    public void ArdonVaporCrellDoesNotAddToForceDrainsWhileNotOnTatooine() {
        assertEquals(0, ExtraDrain(false, "vaporator", "station"));
    }

    @Test
    public void ArdonVaporCrellMakesYourCharactersPresentImmuneOnlyWithVaporator() {
        for (String device : new String[]{"vaporator", "station"}) {
            var scn = GetScenario();
            var camp = scn.GetDSCard("camp");
            int limit = device.equals("vaporator") ? 3 : 0;
            scn.StartGame();
            scn.MoveLocationToTable(camp);
            scn.AttachCardsTo(camp, scn.GetLSCard(device));
            scn.MoveCardsToLocation(camp, scn.GetLSCard("ardon"), scn.GetLSCard("trooper"), scn.GetDSCard("vader"));
            var query = scn.game().getModifiersQuerying();
            assertEquals(limit, query.getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSCard("ardon")), scn.epsilon);
            assertEquals(limit, query.getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSCard("trooper")), scn.epsilon);
            // Vader's own immunity is not changed
            assertEquals(5, query.getImmunityToAttritionLessThan(scn.gameState(), scn.GetDSCard("vader")), scn.epsilon);
        }
    }
}
