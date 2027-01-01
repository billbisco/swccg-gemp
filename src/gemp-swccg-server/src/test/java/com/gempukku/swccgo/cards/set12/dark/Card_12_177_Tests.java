package com.gempukku.swccgo.cards.set12.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_12_177_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("bay", "12_177");
                    put("bay94", "1_291");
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
    public void TatooineMosEspaDockingBayStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("bay").getBlueprint();

        assertEquals("Tatooine: Mos Espa Docking Bay", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(1, scn.GetLSIconsOnLocation(scn.GetDSCard("bay")));
        assertEquals(1, scn.GetDSIconsOnLocation(scn.GetDSCard("bay")));
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
            add(Icon.LIGHT_FORCE);
            add(Icon.DARK_FORCE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DOCKING_BAY);
        }});
    }

    private void PutDockingBaysOnTable(VirtualTableScenario scn, PhysicalCardImpl character) {
        var bay = scn.GetDSCard("bay");
        var bay94 = scn.GetDSCard("bay94");
        scn.StartGame();
        scn.MoveLocationToTable(bay);
        scn.MoveLocationToTable(bay94);
        scn.MoveCardsToLocation(bay, character);
        scn.DSActivateForceCheat(3);
        scn.LSActivateForceCheat(3);
    }

    @Test
    public void TatooineMosEspaDockingBayDarkSideDockingBayTransitFromHereRequiresOneForce() {
        var scn = GetScenario();
        var bay = scn.GetDSCard("bay");
        var bay94 = scn.GetDSCard("bay94");
        var vader = scn.GetDSCard("vader");

        PutDockingBaysOnTable(scn, vader);
        scn.SkipToPhase(Phase.MOVE);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(bay, "Docking bay transit");
        scn.DSChooseCard(bay94);
        scn.DSChooseCard(vader);
        scn.PassAllResponses();
        assertAtLocation(bay94, vader);
        assertEquals(force - 1, scn.GetDSForcePileCount());
    }

    @Test
    public void TatooineMosEspaDockingBayLightSideDockingBayTransitFromHereRequiresTwoForce() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var bay = scn.GetDSCard("bay");
        var bay94 = scn.GetDSCard("bay94");

        PutDockingBaysOnTable(scn, luke);
        scn.SkipToLSTurn(Phase.MOVE);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(bay, "Docking bay transit");
        scn.LSChooseCard(bay94);
        scn.LSChooseCard(luke);
        scn.PassAllResponses();
        assertAtLocation(bay94, luke);
        assertEquals(force - 2, scn.GetLSForcePileCount());
    }
}
