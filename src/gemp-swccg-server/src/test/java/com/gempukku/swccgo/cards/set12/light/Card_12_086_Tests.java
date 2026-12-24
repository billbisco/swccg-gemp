package com.gempukku.swccgo.cards.set12.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_12_086_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("mosespa", "12_86");
                    put("luke", "1_19");
                    put("coruscantbay", "12_74");
                }},
                new HashMap<>() {{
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
        var card = scn.GetLSCard("mosespa").getBlueprint();

        assertEquals("Tatooine: Mos Espa Docking Bay", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.DARK_FORCE);
            add(Icon.LIGHT_FORCE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DOCKING_BAY);
        }});
    }

    @Test
    public void TatooineMosEspaDockingBayForceIconsAreCorrect() {
        var scn = GetScenario();
        var mosespa = scn.GetLSCard("mosespa");

        scn.StartGame();
        scn.MoveLocationToTable(mosespa);
        assertEquals(1, scn.GetLSIconsOnLocation(mosespa));
        assertEquals(1, scn.GetDSIconsOnLocation(mosespa));
    }

    /** Force used for docking bay transit from the first to the second docking bay. */
    private int TransitCost(VirtualTableScenario scn, boolean lightSide) {
        var mosespa = scn.GetLSCard("mosespa");
        var luke = scn.GetLSCard("luke");
        var coruscantbay = scn.GetLSCard("coruscantbay");
        var vader = scn.GetDSCard("vader");
        scn.StartGame();
        scn.MoveLocationToTable(mosespa);
        scn.MoveLocationToTable(coruscantbay);
        scn.MoveCardsToLocation(mosespa, luke, vader);
        scn.EnsureDSForcePile(4);
        scn.EnsureLSForcePile(4);
        if (lightSide) scn.SkipToLSTurn(Phase.MOVE);
        else scn.SkipToPhase(Phase.MOVE);
        int force = lightSide ? scn.GetLSForcePileCount() : scn.GetDSForcePileCount();
        if (lightSide) {
            scn.LSUseCardAction(mosespa, "Docking bay transit");
            scn.LSChooseCard(coruscantbay);
            scn.LSChooseCard(luke);
        } else {
            scn.DSUseCardAction(mosespa, "Docking bay transit");
            scn.DSChooseCard(coruscantbay);
            scn.DSChooseCard(vader);
        }
        scn.PassAllResponses();
        assertAtLocation(coruscantbay, lightSide ? luke : vader);
        return force - (lightSide ? scn.GetLSForcePileCount() : scn.GetDSForcePileCount());
    }

    @Test
    public void TatooineMosEspaDockingBayLightSideTransitFromHereRequiresOneForce() {
        var scn = GetScenario();
        assertEquals(1, TransitCost(scn, true));
    }

    @Test
    public void TatooineMosEspaDockingBayDarkSideTransitFromHereRequiresTwoForce() {
        var scn = GetScenario();
        assertEquals(2, TransitCost(scn, false));
    }
}
