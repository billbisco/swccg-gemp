package com.gempukku.swccgo.cards.set11.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_11_046_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("quarters", "11_46");
                    put("shmi", "11_12");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("watto", "11_65");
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
    public void TatooineSlaveQuartersStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("quarters").getBlueprint();

        assertEquals("Tatooine: Slave Quarters", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.TATOOINE, card.getExpansionSet());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.TATOOINE);
            add(Icon.EPISODE_I);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.LIGHT_FORCE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void TatooineSlaveQuartersForceIconsAreCorrect() {
        var scn = GetScenario();
        var quarters = scn.GetLSCard("quarters");

        scn.StartGame();
        scn.MoveLocationToTable(quarters);
        assertEquals(2, scn.GetLSIconsOnLocation(quarters));
        assertEquals(0, scn.GetDSIconsOnLocation(quarters));
    }

    @Test
    public void TatooineSlaveQuartersLightSideMayDeployShmiHereFromReserveDeckOncePerGame() {
        var scn = GetScenario();
        var quarters = scn.GetLSCard("quarters");
        var shmi = scn.GetLSCard("shmi");
        var luke = scn.GetLSCard("luke");
        //test1: only Shmi, to here
        //test2: once per game
        scn.StartGame();
        scn.MoveLocationToTable(quarters);
        scn.MoveCardsToBottomOfLSReserveDeck(shmi, luke);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSUseCardAction(quarters, "Deploy Shmi from Reserve Deck");
        scn.PassAllResponses();
        assertTrue(Selectable(scn, VirtualTableScenario.LS, shmi));
        assertFalse(Selectable(scn, VirtualTableScenario.LS, luke));
        scn.LSChooseCard(shmi);
        scn.PassAllResponses();
        assertAtLocation(quarters, shmi); //test1
        scn.MoveCardsToBottomOfLSReserveDeck(shmi);
        scn.SkipToDSTurn();
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSCardActionAvailable(quarters, "Deploy Shmi from Reserve Deck")); //test2
    }

    /** Dark Side Force drains at Slave Quarters. */
    private int DrainTotal(VirtualTableScenario scn, boolean wattoHere) {
        var quarters = scn.GetLSCard("quarters");
        var watto = scn.GetDSCard("watto");
        var vader = scn.GetDSCard("vader");
        scn.StartGame();
        scn.MoveLocationToTable(quarters);
        scn.MoveCardsToLocation(quarters, vader);
        scn.MoveCardsToLocation(wattoHere ? quarters : scn.GetDSStartingLocation(), watto);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(quarters);
        scn.PassAllResponsesUntil("Choose Force to lose");
        return scn.GetForceDrainTotal();
    }

    @Test
    public void TatooineSlaveQuartersDarkSideForceDrainIsPlusOneIfWattoPresent() {
        var scn = GetScenario();
        //test1: Watto here
        //test2: Watto elsewhere
        assertEquals(2 + 1, DrainTotal(scn, true)); //test1
        assertEquals(2, DrainTotal(GetScenario(), false)); //test2
    }

    /** Whether the card is among those the player may choose from the cards shown. */
    private boolean Selectable(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        String[] shown = scn.GetADParam(player, "blueprintId");
        String[] selectable = scn.GetADParam(player, "selectable");
        for (int i = 0; i < shown.length; ++i) {
            if (shown[i].equals(card.getBlueprintId(true)) && selectable[i].equals("true"))
                return true;
        }
        return false;
    }
}
